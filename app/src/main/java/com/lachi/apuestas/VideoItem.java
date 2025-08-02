package com.lachi.apuestas;

public class VideoItem {
    private final int videoResId;
    private final int imageResId;

    public VideoItem(int videoResId, int imageResId) {
        this.videoResId = videoResId;
        this.imageResId = imageResId;
    }

    public int getVideoResId() {
        return videoResId;
    }

    public int getImageResId() {
        return imageResId;
    }
}
