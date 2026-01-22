package com.see.insight;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.FrameLayout;

import androidx.core.app.NotificationCompat;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.nio.ByteBuffer;
import android.content.pm.ServiceInfo;

import android.graphics.Bitmap;

public class FloatingService extends Service {
    private WindowManager windowManager;
    private View floatingView;
    private MediaProjectionManager projectionManager;
    private MediaProjection mediaProjection;
    private VirtualDisplay virtualDisplay;
    private ImageReader imageReader;
    private Handler handler;
    private TextRecognizer recognizer;
    private boolean isProcessing = false;
    private int screenWidth, screenHeight, screenDensity;

    private static final String CHANNEL_ID = "OverlayServiceChannel";

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d("FloatingService", "onCreate called"); // Add log
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        projectionManager = (MediaProjectionManager) getSystemService(MEDIA_PROJECTION_SERVICE);
        recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
        handler = new Handler(Looper.getMainLooper());

        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d("FloatingService", "onStartCommand called"); // Add log
        // Immediately start foreground to prevent ANR/Crash on O+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(1, createNotification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);
        } else {
            startForeground(1, createNotification());
        }

        if (intent == null) {
            Log.e("FloatingService", "Intent is null"); // Add log
            return START_NOT_STICKY; 
        }

        int resultCode = intent.getIntExtra("RESULT_CODE", -1);
        Intent resultData = intent.getParcelableExtra("DATA");
        
        Log.d("FloatingService", "Received resultCode: " + resultCode + ", resultData: " + (resultData != null)); // Add log

        if (resultCode == -1 && resultData != null) {
            try {
                showFloatingWindow();
                startProjection(resultCode, resultData);
            } catch (Exception e) {
                Log.e("FloatingService", "Error starting service components", e);
                stopSelf();
            }
        } else {
            Log.e("FloatingService", "Invalid code or data: resultCode=" + resultCode); 
            stopSelf();
        }

        return START_STICKY;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    CHANNEL_ID,
                    "Chat Analysis Service",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(serviceChannel);
            }
        }
    }

    private Notification createNotification() {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("See Insight 运行中")
                .setContentText("正在分析屏幕内容...")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);
        
        return builder.build();
    }

    private void showFloatingWindow() {
        Log.d("FloatingService", "showFloatingWindow called");
        try {
            floatingView = new FrameLayout(this);
            
            ImageView icon = new ImageView(this);
            // Use a generic android icon for now, ideally use R.drawable.ic_launcher
            icon.setImageResource(android.R.drawable.ic_menu_view); 
            ((FrameLayout) floatingView).addView(icon, new FrameLayout.LayoutParams(150, 150));

            final WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                    PixelFormat.TRANSLUCENT);

            params.gravity = Gravity.TOP | Gravity.START;
            params.x = 0;
            params.y = 100;

            // Simple Drag Logic
            floatingView.setOnTouchListener(new View.OnTouchListener() {
                private int initialX;
                private int initialY;
                private float initialTouchX;
                private float initialTouchY;

                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    switch (event.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            initialX = params.x;
                            initialY = params.y;
                            initialTouchX = event.getRawX();
                            initialTouchY = event.getRawY();
                            return true;
                        case MotionEvent.ACTION_MOVE:
                            params.x = initialX + (int) (event.getRawX() - initialTouchX);
                            params.y = initialY + (int) (event.getRawY() - initialTouchY);
                            windowManager.updateViewLayout(floatingView, params);
                            return true;
                    }
                    return false;
                }
            });

            windowManager.addView(floatingView, params);
            Log.d("FloatingService", "Floating window added to WindowManager");
            
        } catch (Exception e) {
            Log.e("FloatingService", "Error showing floating window", e);
            handler.post(() -> android.widget.Toast.makeText(this, "悬浮窗创建失败: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show());
        }
    }

    private void startProjection(int resultCode, Intent data) {
        mediaProjection = projectionManager.getMediaProjection(resultCode, data);
        
        // Register callback required for Android 14+
        mediaProjection.registerCallback(new MediaProjection.Callback() {
            @Override
            public void onStop() {
                super.onStop();
                if (virtualDisplay != null) virtualDisplay.release();
                if (imageReader != null) imageReader.setOnImageAvailableListener(null, null);
                if (mediaProjection != null) mediaProjection.stop();
            }
        }, handler);

        DisplayMetrics metrics = getResources().getDisplayMetrics();
        screenWidth = metrics.widthPixels;
        screenHeight = metrics.heightPixels;
        screenDensity = metrics.densityDpi;

        imageReader = ImageReader.newInstance(screenWidth, screenHeight, PixelFormat.RGBA_8888, 2);
        
        virtualDisplay = mediaProjection.createVirtualDisplay("ScreenCapture",
                screenWidth, screenHeight, screenDensity,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                imageReader.getSurface(), null, handler);

        // Start analysis loop
        handler.postDelayed(analysisRunnable, 2000); // Check every 2 seconds
    }

    private Runnable analysisRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isProcessing) {
                captureAndAnalyze();
            }
            handler.postDelayed(this, 2000);
        }
    };

    private void captureAndAnalyze() {
        Image image = imageReader.acquireLatestImage();
        if (image != null) {
            isProcessing = true;
            try {
                // Convert Image (RGBA_8888) to Bitmap
                Image.Plane[] planes = image.getPlanes();
                ByteBuffer buffer = planes[0].getBuffer();
                int pixelStride = planes[0].getPixelStride();
                int rowStride = planes[0].getRowStride();
                int rowPadding = rowStride - pixelStride * screenWidth;
                
                // Create bitmap
                Bitmap bitmap = Bitmap.createBitmap(screenWidth + rowPadding / pixelStride, 
                        screenHeight, Bitmap.Config.ARGB_8888);
                bitmap.copyPixelsFromBuffer(buffer);
                
                // Crop if there is padding
                if (rowPadding > 0) {
                   Bitmap croppedBitmap = Bitmap.createBitmap(bitmap, 0, 0, screenWidth, screenHeight);
                   bitmap = croppedBitmap;
                }

                InputImage inputImage = InputImage.fromBitmap(bitmap, 0);
                
                recognizer.process(inputImage)
                        .addOnSuccessListener(new OnSuccessListener<Text>() {
                            @Override
                            public void onSuccess(Text text) {
                                Log.d("SeeInsight", "Text detected: " + text.getText());
                                isProcessing = false;
                            }
                        })
                        .addOnFailureListener(e -> {
                            Log.e("SeeInsight", "OCR Failed", e);
                            isProcessing = false;
                        });
            } catch (Exception e) {
                Log.e("SeeInsight", "Image processing failed", e);
                isProcessing = false;
            } finally {
                image.close();
            }
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (floatingView != null) windowManager.removeView(floatingView);
        if (mediaProjection != null) mediaProjection.stop();
        if (virtualDisplay != null) virtualDisplay.release();
        handler.removeCallbacks(analysisRunnable);
    }
}
