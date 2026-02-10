package com.gmail.yoshiaki110.androidusbcamera;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.SurfaceTexture;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.Bundle;
import android.view.TextureView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.pedro.extrasources.CameraUvcSource;
import com.pedro.encoder.input.sources.video.Camera2Source;
import com.pedro.encoder.input.video.CameraHelper;

import java.util.HashMap;

public class MainActivity extends AppCompatActivity implements TextureView.SurfaceTextureListener {

    private TextureView mTextureView;

    // USBカメラ用
    private CameraUvcSource cameraUvcSource;
    // ★内蔵カメラ用
    private Camera2Source camera2Source;

    private boolean isUsbConnected = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mTextureView = findViewById(R.id.textureView);
        mTextureView.setSurfaceTextureListener(this);

        // ★USBデバイスが接続されているか簡易チェック
        isUsbConnected = checkUsbDeviceConnected();

        if (isUsbConnected) {
            // USBカメラの初期化
            cameraUvcSource = new CameraUvcSource();
        } else {
            // 内蔵カメラの初期化
            Context context = getApplicationContext();
            camera2Source = new Camera2Source(context);
        }
    }

    // ★USBデバイス接続チェック
    private boolean checkUsbDeviceConnected() {
        UsbManager usbManager = (UsbManager) getSystemService(Context.USB_SERVICE);
        HashMap<String, UsbDevice> deviceList = usbManager.getDeviceList();
        // デバイスリストが空でなければUSB機器ありとみなす
        return !deviceList.isEmpty();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // カメラ権限のチェック
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, 1);
            return;
        }
    }

    @Override
    public void onSurfaceTextureAvailable(@NonNull SurfaceTexture surface, int width, int height) {
        // 画面の準備ができたらカメラを開始
        if (isUsbConnected) {
            startUsbCamera(surface);
        } else {
            startBuiltInCamera(surface, width, height);
        }
    }

    // USBカメラを開始
    private void startUsbCamera(SurfaceTexture surface) {
        if (cameraUvcSource == null || cameraUvcSource.isRunning()) return;
        try {
            cameraUvcSource.start(surface);
            Toast.makeText(this, "USB Camera Started", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "USB Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            // USB起動失敗時に内蔵に切り替えるならここで startBuiltInCamera を呼ぶことも可能
        }
    }

    // ★内蔵カメラを開始
    private void startBuiltInCamera(SurfaceTexture surface, int width, int height) {
        if (camera2Source == null || camera2Source.isRunning()) return;

        try {
            // エラーの指示通り、引数を surface だけにします
            camera2Source.start(surface);
            Toast.makeText(this, "Built-in Camera Started", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to start Built-in Camera: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // USBカメラ停止
        if (cameraUvcSource != null && cameraUvcSource.isRunning()) {
            cameraUvcSource.stop();
        }
        // ★内蔵カメラ停止
        if (camera2Source != null && camera2Source.isRunning()) {
            camera2Source.stop();
            // camera2Source.closeCamera(); // ← この行を削除
        }
    }

    @Override
    public void onSurfaceTextureSizeChanged(@NonNull SurfaceTexture surface, int width, int height) {}

    @Override
    public boolean onSurfaceTextureDestroyed(@NonNull SurfaceTexture surface) {
        if (cameraUvcSource != null && cameraUvcSource.isRunning()) cameraUvcSource.stop();
        if (camera2Source != null && camera2Source.isRunning()) {
            camera2Source.stop();
            // camera2Source.closeCamera(); // ← この行を削除
        }
        return true;
    }

    @Override
    public void onSurfaceTextureUpdated(@NonNull SurfaceTexture surface) {}
}