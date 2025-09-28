package com.malisipi.EyelessRaccoon;

import static com.malisipi.EyelessRaccoon.RaccoonActivity.currentContext;
import static com.malisipi.EyelessRaccoon.RaccoonActivity.currentGlRenderer;

import android.util.SparseArray;

import java.io.IOException;
import java.io.InputStream;
import java.util.Scanner;

public class RaccoonFont {
    public RaccoonObject object; // To store texture and pass to glRenderer->drawObject
    public SparseArray<short[]> fontData = null;
    final String fontInfoPath;
    final String pagePath;
    boolean isInitialized;
    float fontScale = 0;
    float fontLineHeight = 0;
    // Those variables are for mostly internal sizing of font.
    float _fontBase = 0;
    float _fontSize = 0;
    public RaccoonFont(String fontInfoPath, String pagePath) {
        this.fontInfoPath = fontInfoPath;
        this.pagePath = pagePath;
    };

    public void initialize(){
        try {
            if(isInitialized) throw new RuntimeException("This font is already initialized");
            isInitialized = true;
            object = new RaccoonObject("__raccoon_text_renderer__");
            object.texture = new RaccoonGLTexture(pagePath);
            object.position = new float[]{0, 0};
            object.size = new float[]{0, 0};

            //long prev = System.nanoTime();

            InputStream fontInfoIS = currentContext.getAssets().open(fontInfoPath);
            Scanner fontInfoScanner = new Scanner(fontInfoIS).useDelimiter("\r\n");
            short[][] preCreatedArrays = null;

            boolean isLoadedFontData = false;
            int fontInfoLineIndex=0;
            while(fontInfoScanner.hasNext()){
                String theLine = fontInfoScanner.next();
                if(theLine.startsWith("char ")) { // example: `char id=13   x=1021  y=567   width=1     height=80    xoffset=0     yoffset=0     xadvance=13    page=0  chnl=15`
                    if(!isLoadedFontData) throw new RuntimeException("Font' missing `chars count=??`");
                    String[] splitLine = theLine.split("\\s+");
                    preCreatedArrays[fontInfoLineIndex][0] = Short.parseShort(splitLine[2].replace("x=", ""));
                    preCreatedArrays[fontInfoLineIndex][1] = Short.parseShort(splitLine[3].replace("y=", ""));
                    preCreatedArrays[fontInfoLineIndex][2] = Short.parseShort(splitLine[4].replace("width=", ""));
                    preCreatedArrays[fontInfoLineIndex][3] = Short.parseShort(splitLine[5].replace("height=", ""));

                    fontData.put(Integer.parseInt(splitLine[1].replace("id=", "")), preCreatedArrays[fontInfoLineIndex]);
                    fontInfoLineIndex++;
                } else if(theLine.startsWith("kern")) { // example: `kernings count=409`
                    break;
                } else if(theLine.startsWith("chars count=")){ // example: `chars count=485`
                    int charCount = Integer.parseInt(theLine.replace("chars count=", ""));
                    fontData = new SparseArray<>(charCount);
                    preCreatedArrays = new short[charCount][4];
                    isLoadedFontData = true;
                } else if(theLine.startsWith("common ")){ // example: `common lineHeight=80 base=57 scaleW=1024 scaleH=1024 pages=1 packed=0 alphaChnl=0 redChnl=4 greenChnl=4 blueChnl=4`
                    String[] splitLine = theLine.split("\\s+");
                    this.fontLineHeight = Integer.parseInt(splitLine[1].replace("lineHeight=", ""));
                    this._fontBase = Integer.parseInt(splitLine[2].replace("base=", ""));
                    if(this._fontSize == 0) this._fontSize = this._fontBase;
                    float scaleW = Integer.parseInt(splitLine[3].replace("scaleW=", ""));
                    float scaleH = Integer.parseInt(splitLine[4].replace("scaleH=", ""));
                    if(scaleW != scaleH) throw new RuntimeException("Font' page width and height should be same");
                    this.fontScale = scaleH;
                } else if(theLine.startsWith("info ")){ // example: `info face="FontFace" size=-32 bold=0 italic=0 charset="" unicode=1 stretchH=100 smooth=1 aa=4 padding=0,0,0,0 spacing=1,1 outline=0`
                    String[] splitLine = theLine.split("\\s+");
                    for(String item:splitLine){
                        if(item.startsWith("size=")){
                            this._fontSize = Math.abs(Integer.parseInt(item.replace("size=", "")));
                        }
                    }
                }
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    void renderText(float bx, float by, float bw, float bh, float lineHeight, float[] padding, int[] alignment, float[] color, String text){
        lineHeight *= fontLineHeight/(_fontBase-2*(_fontBase-_fontSize));
        // It's approximate solution that i found to map line height of fnt file to expected size.
        // It may a little problematic in some fonts, however it shouldn't so bad since most fonts have similar sizes.

        if(text.length() == 0) return;

        // Apply padding
        bx += padding[0];
        bw -= padding[0]*2;
        by += padding[1];
        bh -= padding[1]*2;

        short[][] textData = new short[text.length()][];
        char[] letters = text.toCharArray();
        float maxWidth = 0;
        float targetWidth = 0;
        final float targetHeight;
        int line_count = 1;
        for (int index=0; index < letters.length; index++){
            int letter = letters[index];
            if(letter != 32 && letter != 10){ // If it's not space
                textData[index] = fontData.get(letter);
                targetWidth += textData[index][2];
            } else if(letter == 32){ // If space
                textData[index] = null;
                targetWidth += this.fontLineHeight / 4.f;
            } else {
                textData[index] = null;
                line_count += 1;
                if(maxWidth<targetWidth) maxWidth = targetWidth;
                targetWidth = 0;
            };
        };
        if(maxWidth>targetWidth) targetWidth = maxWidth;
        targetHeight = textData[0][3]*line_count;

        float scale = lineHeight / targetHeight * line_count;
        // Apply auto-fitting content
        if(scale*targetWidth>bw) scale = bw/targetWidth;
        if(scale*targetHeight>bh) scale = bh/targetHeight;

        object.size[1] = targetHeight * scale / line_count;
        object.textureMap[3] = targetHeight / line_count / this.fontScale;

        final float init_top;
        final float init_left;
        if(alignment[0] < 0){
            init_left = bx;
        } else if(alignment[0] > 0){
            init_left = bx + bw - targetWidth * scale;
        } else {
            init_left = bx + (bw - targetWidth * scale)/2;
        };
        if(alignment[1] < 0){
            init_top = by;
        } else if(alignment[1] > 0){
            init_top = by + bh - targetHeight * scale;
        } else {
            init_top = by + (bh - targetHeight * scale)/2;
        };
        float top = init_top;
        float left = init_left;

        object.materialColor = color;

        for(int index=0; index < letters.length; index++){
            short[] targetData = textData[index];
            if(targetData != null) { // If it's not a space or newline
                object.size[0] = targetData[2] * scale;
                // Don't change object.size[1] since all char must have same height
                object.textureMap[0] = targetData[0] / this.fontScale;
                object.textureMap[1] = targetData[1] / this.fontScale;
                object.textureMap[2] = targetData[2] / this.fontScale;
                // Don't change object.textureMap[3] since all char must have same height
                object.position[0] = left;
                object.position[1] = top;
                currentGlRenderer.renderObject(object, 0, 0); // Offset already applied inside object, DON'T RE-APPLY AGAIN!
                left += scale * targetData[2];
            } else {
                if(text.codePointAt(index) == 32) { // if space
                    left += (this.fontLineHeight / 4.0f) * scale;
                } else { // if newline
                    top += targetHeight / line_count * scale;
                    left = init_left;
                }
            }
        };
    }
}
