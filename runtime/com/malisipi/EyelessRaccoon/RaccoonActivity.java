package com.malisipi.EyelessRaccoon;

import android.app.Activity;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

abstract public class RaccoonActivity extends Activity {
    // Singleton objects
    public static RaccoonActivity currentActivity = null;
    public static RaccoonGLRenderer currentGlRenderer = null;
    public static Context currentContext = null;

    private RaccoonGLSurfaceView glSurface;
    protected abstract RaccoonScene returnInitialScene();
    protected abstract RaccoonFont returnFont();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        currentActivity = this;
        currentContext = this.getApplicationContext();
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) { // layoutInDisplayCutoutMode is available after Android 9.0 (28) or later
            getWindow().getAttributes().layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        // TODO: Fix below 2 lines, uses or overrides a deprecated API.
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_HIDE_NAVIGATION);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
        );


        glSurface = new RaccoonGLSurfaceView(this);
        glSurface.setEGLContextClientVersion(2); // glES 2.0
        glSurface.setRenderer(new RaccoonGLRenderer(returnInitialScene()));
        currentGlRenderer.loadFont(returnFont());

        setContentView(glSurface);
    }

    private final List<WeakReference<RaccoonActivityOnPause>> onPauseListeners = new ArrayList<>();
    private final List<WeakReference<RaccoonActivityOnResume>> onResumeListeners = new ArrayList<>();

    @Override
    protected void onPause() {
        for (WeakReference<RaccoonActivityOnPause> listener : onPauseListeners){
            listener.get().activityPaused(getApplicationContext());
        }
        super.onPause();
        glSurface.onPause();
    }
    public static void listenOnPause(RaccoonActivityOnPause onPause){
        currentActivity.onPauseListeners.add(new WeakReference<>(onPause));
    }
    public static void listenOnResume(RaccoonActivityOnResume onResume){
        currentActivity.onResumeListeners.add(new WeakReference<>(onResume));
    }

    @Override
    protected void onResume() {
        for (WeakReference<RaccoonActivityOnResume> listener : onResumeListeners){
            listener.get().activityResumed(getApplicationContext());
        }
        super.onResume();
        glSurface.onResume();
    }

    @Override
    public void onConfigurationChanged(Configuration configuration){
        super.onConfigurationChanged(configuration);
    }
}