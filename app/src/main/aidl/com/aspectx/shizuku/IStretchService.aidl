package com.aspectx.shizuku;
import android.view.Surface;

interface IStretchService {
    void destroy() = 16777114;
    int start(in Surface surface, int width, int height) = 1;
}
