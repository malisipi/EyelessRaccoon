package com.malisipi.EyelessRaccoon;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLES20;
import android.opengl.GLUtils;

import java.io.InputStream;

public class RaccoonGLTexture implements AutoCloseable {
    private int texturePtr;
    private String texturePath = null;
    private int lastSessionWhenLoaded = -1;
    public RaccoonGLTexture(String file){
        texturePath = file;
        if(Thread.currentThread() == RaccoonGLRenderer.thread){ // Textures must be loaded inside glRenderer.thread. The textures that tried to loaded outside of GL thread will be inaccessible.
            loadGLTexture();
        };
    }

    int getTexturePtr(){
        loadGLTexture();
        return texturePtr;
    }

    void loadGLTexture(){
        if(lastSessionWhenLoaded >= RaccoonGLRenderer.session) return;
        lastSessionWhenLoaded = RaccoonGLRenderer.session;
        final int[] textureHandle = new int[1];
        GLES20.glGenTextures(1, textureHandle, 0);

        try {
            InputStream is = RaccoonActivity.currentContext.getAssets().open(texturePath);
            Bitmap bitmap = BitmapFactory.decodeStream(is);
            if (bitmap == null) {
                throw new RuntimeException("Bitmap decoding failed");
            }
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureHandle[0]);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
            GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0);
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, 0);

            if (textureHandle[0] == 0) {
                throw new RuntimeException("Texture loading failed");
            }
            bitmap.recycle();
            texturePtr = textureHandle[0];
        } catch(Exception e) {
            android.util.Log.d("EyelessRaccoon", "Failed:" + e);
            texturePtr = 0;
        };
    }

    @Override
    public void close() {
        final int[] textureHandle = {texturePtr};
        GLES20.glDeleteTextures(1, textureHandle, 0);
    }

    @Override
    protected void finalize() throws Throwable {
        close();
    }
}
