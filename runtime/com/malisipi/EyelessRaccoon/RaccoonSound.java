package com.malisipi.EyelessRaccoon;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.MediaPlayer;

public class RaccoonSound implements RaccoonActivityOnPause, RaccoonActivityOnResume {
    private MediaPlayer mediaPlayer;
    public RaccoonSound(String filePath){
        this(filePath, false);
    }
    public RaccoonSound(String filePath, boolean startsAsPlaying){
        try {
            mediaPlayer = new MediaPlayer();
            AssetFileDescriptor assetFileDescriptor = RaccoonActivity.currentContext.getAssets().openFd(filePath);
            mediaPlayer.setDataSource(assetFileDescriptor.getFileDescriptor(), assetFileDescriptor.getStartOffset(), assetFileDescriptor.getDeclaredLength());
            assetFileDescriptor.close();
            mediaPlayer.prepare();
            if(startsAsPlaying){
                play();
            }
            RaccoonActivity.listenOnPause(this);
            RaccoonActivity.listenOnResume(this);
        } catch (Exception e){
            throw new RuntimeException(e);
        };
    }
    public void play(){
        mediaPlayer.start();
    };
    public void pause(){
        mediaPlayer.pause();
    };
    public boolean isPlaying(){
        return mediaPlayer.isPlaying();
    };
    public void setLooping(boolean isIt){
        mediaPlayer.setLooping(isIt);
    };
    public boolean isLooping(){
        return  mediaPlayer.isLooping();
    };

    boolean activityLastState = false;
    @Override
    public void activityPaused(Context context) {
        activityLastState = isPlaying();
        pause();
    }
    @Override
    public void activityResumed(Context context) {
        if(activityLastState) {
            play();
        };
    }
}
