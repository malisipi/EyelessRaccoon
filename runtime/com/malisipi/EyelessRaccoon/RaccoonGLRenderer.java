package com.malisipi.EyelessRaccoon;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class RaccoonGLRenderer implements GLSurfaceView.Renderer {
    private FloatBuffer vertexBuffer;
    private int rendererProgram;

    static int session = 0;

    private long now = -1;

    public static Thread thread = null;
    public static RaccoonScene activeScene = null;
    private RaccoonFont font = null;
    public void loadFont(RaccoonFont font){
        this.font = font;
    }

    public float[] screenSize = null;


    private final String shaderVertexCode =
            "precision lowp float;" +
            "attribute vec4 position;" +
            "attribute vec2 uv;" +
            "varying lowp vec2 _uv;" +
            "uniform vec4 erPos;" +
            "uniform vec2 erFlip;" + // (flipX, flipY)
            "uniform vec4 erRotationMatrix;" +
            "uniform float erScreenAspectRatio; " +
            "void main(){" +
                    "mat2 rotMat = mat2(" +
                    "    erRotationMatrix.x, erRotationMatrix.z," +  // cos, -sin
                    "    erRotationMatrix.y, erRotationMatrix.w" +  // sin,  cos
                    ");" +

                    "vec2 halfSize = erPos.zw * 0.5;" +
                    "halfSize.x *= erScreenAspectRatio;" +
                    "vec2 center = vec2(erPos.x*erScreenAspectRatio, erPos.y) + halfSize;" +

                    "vec2 localPos = position.xy * halfSize;" +
                    "vec2 rotated = rotMat * localPos;" +
                    "vec2 screenPos = center + rotated;" +
                    "screenPos.x /= erScreenAspectRatio;" +

                    "gl_Position = vec4(" +
                    "    screenPos.x * 2.0 - 1.0," +
                    "    -(screenPos.y * 2.0 - 1.0)," +
                    "    0.0," +
                    "    1.0" +
                    ");" +
            "    _uv = abs(erFlip - uv);" +
            "}";

    private final String shaderFragmentCode =
            "precision lowp float;" +
            "varying lowp vec2 _uv;" +
            "uniform vec4 erColor;" +
            "uniform sampler2D erTexture;" +
            "uniform vec4 erTextureMap;" +
            "uniform int erHasTexture;" +
            "void main(){" +
            "      vec4 frag_color = vec4(_uv.x, _uv.y, 0.0, 1.0);" +
            "      if(erHasTexture == 0){" +
            "          gl_FragColor = erColor;" +
            "      } else {" +
            "          gl_FragColor = texture2D(erTexture, _uv*erTextureMap.zw+erTextureMap.xy) * erColor;" +
            "      }" +
            "}";


    private  final float[] quadVertex = {
            -1.f, -1.f,  0.f, 0.f,
             1.f, -1.f,  1.f, 0.f,
            -1.f,  1.f,  0.f, 1.f,
             1.f,  1.f,  1.f, 1.f
    };

    public RaccoonGLRenderer(RaccoonScene scene) {
        activeScene = scene;

        ByteBuffer bb = ByteBuffer.allocateDirect(quadVertex.length * 4 /*sizeof(float)*/);
        bb.order(ByteOrder.nativeOrder());
        vertexBuffer = bb.asFloatBuffer();
        vertexBuffer.put(quadVertex);
        vertexBuffer.position(0);
    }

    boolean is_initialized_previously = false;


    int erColorHandle;
    int erRotationMatrix;
    int erFlipHandle;
    int erScreenAspectRatioHandle;
    int erPosHandle;
    int erTextureMapHandle;
    int mTextureHandle;
    int erHasTextureHandle;
    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        thread = Thread.currentThread();
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);

        int vertexShader = loadShader(GLES20.GL_VERTEX_SHADER, shaderVertexCode);
        int fragmentShader = loadShader(GLES20.GL_FRAGMENT_SHADER, shaderFragmentCode);

        rendererProgram = GLES20.glCreateProgram();
        GLES20.glAttachShader(rendererProgram, vertexShader);
        GLES20.glAttachShader(rendererProgram, fragmentShader);
        GLES20.glLinkProgram(rendererProgram);

        int[] linkStatus = new int[1];
        GLES20.glGetProgramiv(rendererProgram, GLES20.GL_LINK_STATUS, linkStatus, 0);
        if (linkStatus[0] != GLES20.GL_TRUE) {
            String error = GLES20.glGetProgramInfoLog(rendererProgram);
            throw new RuntimeException("Program linking failed: " + error);
        }

        erColorHandle = GLES20.glGetUniformLocation(rendererProgram, "erColor");
        erRotationMatrix = GLES20.glGetUniformLocation(rendererProgram, "erRotationMatrix");
        erFlipHandle = GLES20.glGetUniformLocation(rendererProgram, "erFlip");
        erScreenAspectRatioHandle = GLES20.glGetUniformLocation(rendererProgram, "erScreenAspectRatio");
        erPosHandle = GLES20.glGetUniformLocation(rendererProgram, "erPos");
        erTextureMapHandle = GLES20.glGetUniformLocation(rendererProgram, "erTextureMap");
        mTextureHandle = GLES20.glGetUniformLocation(rendererProgram, "erTexture");
        erHasTextureHandle = GLES20.glGetUniformLocation(rendererProgram, "erHasTexture");

        if(!is_initialized_previously) {
            activeScene.initialize();
            font.initialize();
            is_initialized_previously = true;
        } else {
            session++;
        };
    }

    int fpsFrames = 0;
    double fpsElapsed = 0;
    double fps;
    public static boolean fpsEnabled = false;
    float fpsLastUpdated = 0;
    public static final float[] clearColor = new float[]{0f, 0f, 0f, 1f};
    @Override
    public void onDrawFrame(GL10 gl) {
        GLES20.glClearColor(clearColor[0], clearColor[1], clearColor[2], clearColor[3]);
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);

        // Disable bunch of features to accelerate more than
        GLES20.glDisable(GLES20.GL_DEPTH_TEST);
        GLES20.glDepthMask(false);
        GLES20.glDisable(GLES20.GL_STENCIL_TEST);
        GLES20.glDisable(GLES20.GL_CULL_FACE);
        GLES20.glDisable(GLES20.GL_POLYGON_OFFSET_FILL);
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
        GLES20.glEnable(GLES20.GL_SCISSOR_TEST);

        GLES20.glUseProgram(rendererProgram);

        GLES20.glEnableVertexAttribArray(0);
        GLES20.glVertexAttribPointer(0, 2,  GLES20.GL_FLOAT, false, 4 /*posx,posy,uvx,uvy*/ * 4 /*sizeof(float)*/, vertexBuffer);
        GLES20.glEnableVertexAttribArray(1);
        GLES20.glVertexAttribPointer(1, 2,  GLES20.GL_FLOAT, false, 4 /*posx,posy,uvx,uvy*/ * 4 /*sizeof(float)*/,  vertexBuffer.slice().position(2).limit(4));

        if(now == -1){
            activeScene.update(0.0166); // ~60 FPS for startup
            now = System.nanoTime();
            fps = 1;
        } else {
            long newNow = System.nanoTime();
            double deltaTime = (newNow - now) * 1e-9;
            activeScene.update(deltaTime);
            now = newNow;

            if(fpsEnabled) {
                fpsElapsed += deltaTime;
                fpsFrames++;
                if (now - fpsLastUpdated > 1e9 /* a sec */) {
                    fps = ((deltaTime > 0) ? 1.0 / (fpsElapsed / fpsFrames) : 0);
                    fps = (double)Math.round(fps * 10)/10;
                    fpsFrames = 0;
                    fpsElapsed = 0;
                    fpsLastUpdated = now;
                }
            }
        };
        activeScene.renderIterate(RaccoonActivity.currentContext, this, 0, 0);

        if(fpsEnabled) font.renderText(0, 0, 1520, 720, 30, new float[]{10f, 10f}, new int[]{-1, -1}, new float[]{1f,0f,0f,1f}, "FPS: " + fps);
        GLES20.glDisable(GLES20.GL_BLEND);
        GLES20.glDisable(GLES20.GL_SCISSOR_TEST);
    }

    float screenAspectRatio = 1;
    public void renderObject(RaccoonObject object, float offsetX, float offsetY){
        final float screenMappedWidth;
        final float screenMappedHeight;
        final float screenMappedXOffset;
        final float screenMappedYOffset;
        if (screenAspectRatio >= 16.f/9.f){ // >= 1280x720 (max allowed size: 1520x720)
            float screenMapMultiplier = 720/screenSize[1];
            screenMappedWidth = screenSize[0] * screenMapMultiplier;
            screenMappedHeight = screenSize[1] * screenMapMultiplier;
            screenMappedXOffset = (screenMappedWidth - 1520) / 2;
            screenMappedYOffset = 0;
        } else { // < 1280x720
            float screenMapMultiplier = 1280/screenSize[0];
            screenMappedWidth = screenSize[0] * screenMapMultiplier;
            screenMappedHeight = screenSize[1] * screenMapMultiplier;
            screenMappedXOffset = -(1520.f-1280.f)/2;
            screenMappedYOffset = (screenMappedHeight - 720) / 2;
        };

        GLES20.glUniform4fv(erColorHandle, 1, object.materialColor, 0);

        final float cosAngle;
        final float sinAngle;
        if(object.rotation != 0) {
            float angle = object.rotation / 180 * (float)Math.PI;
            cosAngle = (float)Math.cos(angle);
            sinAngle = (float)Math.sin(angle);
        } else {
            cosAngle = 1.f;
            sinAngle = 0.f;
        };
        GLES20.glUniform4f(erRotationMatrix, cosAngle, -sinAngle, sinAngle, cosAngle);

        GLES20.glUniform2fv(erFlipHandle, 1, object.flip, 0);

        GLES20.glUniform1f(erScreenAspectRatioHandle, screenAspectRatio);

        //GLES20.glUniform4f(erPosHandle, (object.position[0] + screenMappedXOffset)/screenMappedWidth, (object.position[1] + screenMappedYOffset)/screenMappedHeight, object.size[0]/screenMappedWidth, object.size[1]/screenMappedHeight); // {posX, posY, sizeW, sizeH}
        GLES20.glUniform4f(erPosHandle, (object.position[0] + offsetX + screenMappedXOffset)/screenMappedWidth, (object.position[1] + offsetY + screenMappedYOffset)/screenMappedHeight, object.size[0]/screenMappedWidth, object.size[1]/screenMappedHeight); // {posX, posY, sizeW, sizeH}
        GLES20.glScissor(
            (int)((0 + screenMappedXOffset)/screenMappedWidth*screenSize[0]),
            (int)((0 + screenMappedYOffset)/screenMappedHeight*screenSize[1]),
            (int)(1520/screenMappedWidth*screenSize[0]),
            (int)(720/screenMappedHeight*screenSize[1])
        );

        if(object.enabled && object.visible) {
            //float erTextureMap[] = {342.f/512.f, 64.f/512.f, 17.f/512.f, 32.f/512.f}; // {posX, posY, sizeW, sizeH}
            //float[] erTextureMap = {0.f, 0.f, 1.f, 1.f}; // {posX, posY, sizeW, sizeH}
            GLES20.glUniform4fv(erTextureMapHandle, 1, object.textureMap, 0);

            GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
            if (object.texture != null) {
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, object.texture.getTexturePtr());
                GLES20.glUniform1i(erHasTextureHandle, 1);
            } else {
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, 0);
                GLES20.glUniform1i(erHasTextureHandle, 0);
            };

            GLES20.glUniform1i(mTextureHandle, 0);

            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
        };
        if(object.enabled && object.textEnabled && !object.text.isEmpty()){
            font.renderText(object.position[0] + offsetX, object.position[1] + offsetY, object.size[0], object.size[1], object.textSize, object.textPadding, object.textAlign, object.textColor, object.text);
        };
    };

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        GLES20.glViewport(0, 0, width, height);
        screenSize = new float[]{width, height};
        screenAspectRatio = screenSize[0]/screenSize[1];
    }

    public void processTouchStart(long ms, int id, float x0, float y0){
        final float screenMappedWidth;
        final float screenMappedHeight;
        final float screenMappedXOffset;
        final float screenMappedYOffset;
        final float x;
        final float y;
        if (screenAspectRatio >= 16.f/9.f){ // >= 1280x720 (max allowed size: 1520x720)
            float screenMapMultiplier = 720/screenSize[1];
            screenMappedWidth = screenSize[0] * screenMapMultiplier;
            screenMappedHeight = screenSize[1] * screenMapMultiplier;
            screenMappedXOffset = (screenMappedWidth - 1520) / 2;
            screenMappedYOffset = 0;
        } else { // < 1280x720
            float screenMapMultiplier = 1280/screenSize[0];
            screenMappedWidth = screenSize[0] * screenMapMultiplier;
            screenMappedHeight = screenSize[1] * screenMapMultiplier;
            screenMappedXOffset = -(1520.f-1280.f)/2;
            screenMappedYOffset = (screenMappedHeight - 720) / 2;
        };
        x = (x0 * screenMappedWidth - screenMappedXOffset)/screenMappedWidth;
        y = (y0 * screenMappedHeight - screenMappedYOffset)/screenMappedHeight;
        activeScene.processTouchStart(ms, id, x, y, 0, 0);
    }
    public void processTouchMotion(long ms, int id, float x0, float y0){
        final float screenMappedWidth;
        final float screenMappedHeight;
        final float screenMappedXOffset;
        final float screenMappedYOffset;
        final float x;
        final float y;
        if (screenAspectRatio >= 16.f/9.f){ // >= 1280x720 (max allowed size: 1520x720)
            float screenMapMultiplier = 720/screenSize[1];
            screenMappedWidth = screenSize[0] * screenMapMultiplier;
            screenMappedHeight = screenSize[1] * screenMapMultiplier;
            screenMappedXOffset = (screenMappedWidth - 1520) / 2;
            screenMappedYOffset = 0;
        } else { // < 1280x720
            float screenMapMultiplier = 1280/screenSize[0];
            screenMappedWidth = screenSize[0] * screenMapMultiplier;
            screenMappedHeight = screenSize[1] * screenMapMultiplier;
            screenMappedXOffset = -(1520.f-1280.f)/2;
            screenMappedYOffset = (screenMappedHeight - 720) / 2;
        };
        x = (x0 * screenMappedWidth - screenMappedXOffset)/screenMappedWidth;
        y = (y0 * screenMappedHeight - screenMappedYOffset)/screenMappedHeight;
        activeScene.processTouchMotion(ms, id, x, y);
    }
    public void processTouchEnd(long ms, int id, float x0, float y0){
        final float screenMappedWidth;
        final float screenMappedHeight;
        final float screenMappedXOffset;
        final float screenMappedYOffset;
        final float x;
        final float y;
        if (screenAspectRatio >= 16.f/9.f){ // >= 1280x720 (max allowed size: 1520x720)
            float screenMapMultiplier = 720/screenSize[1];
            screenMappedWidth = screenSize[0] * screenMapMultiplier;
            screenMappedHeight = screenSize[1] * screenMapMultiplier;
            screenMappedXOffset = (screenMappedWidth - 1520) / 2;
            screenMappedYOffset = 0;
        } else { // < 1280x720
            float screenMapMultiplier = 1280/screenSize[0];
            screenMappedWidth = screenSize[0] * screenMapMultiplier;
            screenMappedHeight = screenSize[1] * screenMapMultiplier;
            screenMappedXOffset = -(1520.f-1280.f)/2;
            screenMappedYOffset = (screenMappedHeight - 720) / 2;
        };
        x = (x0 * screenMappedWidth - screenMappedXOffset)/screenMappedWidth;
        y = (y0 * screenMappedHeight - screenMappedYOffset)/screenMappedHeight;

        activeScene.processTouchEnd(ms, id, x, y);
    }

    public int loadShader(int type, String shaderCode) {
        int shader = GLES20.glCreateShader(type);
        GLES20.glShaderSource(shader, shaderCode);
        GLES20.glCompileShader(shader);

        int[] compiled = new int[1];
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, compiled, 0);
        if (compiled[0] == 0) {
            String error = GLES20.glGetShaderInfoLog(shader);
            throw new RuntimeException("Shader compilation failed: " + error);
        };

        return shader;
    }
}
