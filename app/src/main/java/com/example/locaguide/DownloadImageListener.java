package com.example.locaguide;

import android.graphics.Bitmap;

public interface DownloadImageListener {
    void onImageDownloaded(Bitmap bitmap);
    void onDownloadFailed(Exception exception);
}
