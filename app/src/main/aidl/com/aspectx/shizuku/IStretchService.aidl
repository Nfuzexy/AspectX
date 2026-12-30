package com.aspectx.shizuku;
import android.view.Surface;
import android.view.MotionEvent;

interface IStretchService {
    void destroy() = 16777114;
    int start(in Surface surface, int width, int height, int dpi, String component) = 1;
    boolean isOnDisplay(String packageName) = 2;
    oneway void touch(in MotionEvent event) = 3;
    void setSurface(in Surface surface) = 4;
    String stats() = 5;
}
