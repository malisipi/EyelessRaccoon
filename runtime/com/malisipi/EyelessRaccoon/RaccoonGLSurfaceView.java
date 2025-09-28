package com.malisipi.EyelessRaccoon;

import static com.malisipi.EyelessRaccoon.RaccoonActivity.currentGlRenderer;

import android.content.Context;
import android.opengl.GLSurfaceView;
import android.view.MotionEvent;

public class RaccoonGLSurfaceView extends GLSurfaceView {
    @Override
    public boolean onTouchEvent(MotionEvent event){
        final int pointerCount = event.getPointerCount();
        final int actionIndex = event.getActionIndex();
        final int actionType = event.getActionMasked();
        final boolean isDown = actionType == MotionEvent.ACTION_DOWN || actionType == MotionEvent.ACTION_POINTER_DOWN;
        final boolean isUp = actionType == MotionEvent.ACTION_UP || actionType == MotionEvent.ACTION_POINTER_UP;
        final long eventTime = event.getEventTime();
        for (int p = 0; p < pointerCount; p++) {
            final int pointerId = event.getPointerId(p);
            final float pX = event.getX(p);
            final float pY = event.getY(p);

            // Pointer mapping to scene
            final float pXMapped;
            final float pYMapped;
            if(currentGlRenderer.screenSize[0]/ currentGlRenderer.screenSize[1] >= 16.f/9.f){ // >= 16/9
                final float imageWidth = currentGlRenderer.screenSize[1]*1520/720;
                final float pXOffset = (currentGlRenderer.screenSize[0] - imageWidth) / 2;
                pXMapped = (-pXOffset + pX)/imageWidth*1520;
                pYMapped = pY/ currentGlRenderer.screenSize[1]*720;
            } else { // < 16/9
                final float imageHeight = currentGlRenderer.screenSize[0]*720/1280;
                final float pYOffset = (currentGlRenderer.screenSize[1] - imageHeight) / 2;
                pYMapped = (-pYOffset + pY)/imageHeight*720;
                pXMapped = pX/ currentGlRenderer.screenSize[0]*1280 + (1520-1280)/2.f;
            };

            if(actionIndex == p && isDown){
                currentGlRenderer.processTouchStart(eventTime, pointerId, pXMapped, pYMapped);
            } else if(actionIndex == p && isUp){
                currentGlRenderer.processTouchEnd(eventTime, pointerId, pXMapped, pYMapped);
            } else {
                currentGlRenderer.processTouchMotion(eventTime, pointerId, pXMapped, pYMapped);
            };
        };
        return true;
    }
    public void setRenderer(RaccoonGLRenderer glRenderer){
        super.setRenderer(glRenderer);
        RaccoonActivity.currentGlRenderer = glRenderer;
    }
    public RaccoonGLSurfaceView(Context context){
        super(context);
    }
}
