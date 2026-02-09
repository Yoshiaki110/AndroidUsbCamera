package com.gmail.yoshiaki110.androidusbcamera;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.SurfaceTexture;
import android.hardware.usb.UsbManager;
import android.os.Bundle;
import android.view.TextureView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

// 2.6.6 (extra-sources)
import com.pedro.extrasources.CameraUvcSource;

// TextureViewのリスナーを実装します
public class MainActivity extends AppCompatActivity implements TextureView.SurfaceTextureListener {

    private TextureView mTextureView;
    private CameraUvcSource cameraUvcSource;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mTextureView = findViewById(R.id.textureView);
        // リスナーをセット（画面の準備ができたら通知をもらう）
        mTextureView.setSurfaceTextureListener(this);

        // 初期化
        cameraUvcSource = new CameraUvcSource();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, 200);
        }
        // TextureViewの場合は、onResumeでstartせず、
        // 下の onSurfaceTextureAvailable で開始するのが作法です
    }

    // 画面(SurfaceTexture)の準備ができた時に呼ばれる
    @Override
    public void onSurfaceTextureAvailable(@NonNull SurfaceTexture surface, int width, int height) {
        startUsbPreview(surface);
    }

    private void startUsbPreview(SurfaceTexture surfaceTexture) {
        if (cameraUvcSource == null || cameraUvcSource.isRunning()) return;

        try {
            // ★ここが修正ポイント
            // エラーになっていた start に、正しい型(SurfaceTexture)を渡します
            cameraUvcSource.start(surfaceTexture);

            Toast.makeText(this, "USB Camera Started", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onPause() {
        if (cameraUvcSource != null && cameraUvcSource.isRunning()) {
            cameraUvcSource.stop();
        }
        super.onPause();
    }

    // TextureView.SurfaceTextureListener の必須メソッド（空でOK）
    @Override
    public void onSurfaceTextureSizeChanged(@NonNull SurfaceTexture surface, int width, int height) {}

    @Override
    public boolean onSurfaceTextureDestroyed(@NonNull SurfaceTexture surface) {
        if (cameraUvcSource != null && cameraUvcSource.isRunning()) {
            cameraUvcSource.stop();
        }
        return true;
    }

    @Override
    public void onSurfaceTextureUpdated(@NonNull SurfaceTexture surface) {}
}