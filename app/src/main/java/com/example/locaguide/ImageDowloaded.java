package com.example.locaguide;

import android.graphics.Bitmap;

import java.util.concurrent.atomic.AtomicReference;

public interface ImageDowloaded {

    void onImageDownloaded(int position, AtomicReference<Bitmap> bitmap);
}
