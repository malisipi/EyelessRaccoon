package com.malisipi.EyelessRaccoon;

public class RaccoonObject implements RaccoonCoreNode {
    public boolean enabled = true;
    public String name;
    public float[] size = {100.f, 100.f}; // vec2float
    public float[] position = {100.f, 100.f}; // vec2float
    public float rotation = 0;
    public float[] scale = {1.f, 1.f}; // vec2float
    public boolean visible = true;
    public float[] materialColor = {1.0f, 1.0f, 1.0f, 1.0f};
    public float[] flip = {0.f, 0.f}; // vec2bool, uniforms accents vecXfloat
    public long zIndex = 0;
    public RaccoonGLTexture texture = null;
    public float[] textureMap = {0.f, 0.f, 1.f, 1.f};
    public boolean interactionsEnabled = false;
    public void touchStart(long ms, int id, float x, float y){}; // Relative to screen
    public void touchEnd(long ms, int id, float x, float y){}; // Relative to screen
    public void touchMotion(long ms, int id, float x, float y){}; // Relative to screen
    public void click(long ms, float x, float y){}; // Relative to object
    public boolean textEnabled = false;
    public String text = "";
    public int textSize = 16;
    public float[] textColor = {1.0f, 1.0f, 1.0f, 1.0f};
    public float[] textPadding = {0.f, 0.f};
    public int[] textAlign = {0,0}; // -1: left/top, 0: center, 1: right/bottom

    public RaccoonObject(String name){
        this.name = name;
    }

    @Override
    public boolean isScene(){
        return false;
    }
}
