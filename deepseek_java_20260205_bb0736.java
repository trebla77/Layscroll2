package com.delay.scrollcontrol;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.provider.Settings;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.Toast;

public class OverlayService extends Service {
    
    public static boolean isRunning = false;
    private WindowManager windowManager;
    private View overlayView;
    private float delaySeconds = 2.0f;
    private boolean scrollLocked = false;
    private Handler handler = new Handler();
    
    @Override
    public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
    }
    
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.hasExtra("delay")) {
            delaySeconds = intent.getFloatExtra("delay", 2.0f);
        }
        
        if (!isRunning) {
            showOverlay();
            isRunning = true;
        }
        
        return START_STICKY;
    }
    
    private void showOverlay() {
        LayoutInflater inflater = (LayoutInflater) getSystemService(LAYOUT_INFLATER_SERVICE);
        overlayView = inflater.inflate(R.layout.overlay_layout, null);
        
        int layoutType;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            layoutType = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        } else {
            layoutType = WindowManager.LayoutParams.TYPE_PHONE;
        }
        
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        );
        
        params.gravity = Gravity.TOP | Gravity.END;
        params.x = 20;
        params.y = 100;
        
        Button overlayButton = overlayView.findViewById(R.id.overlayButton);
        overlayButton.setText(String.format("D:%.1fs", delaySeconds));
        
        overlayButton.setOnTouchListener(new View.OnTouchListener() {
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
                        params.x = initialX + (int) (initialTouchX - event.getRawX());
                        params.y = initialY + (int) (event.getRawY() - initialTouchY);
                        windowManager.updateViewLayout(overlayView, params);
                        return true;
                        
                    case MotionEvent.ACTION_UP:
                        // Si se hizo clic (no arrastre)
                        if (Math.abs(initialTouchX - event.getRawX()) < 10 && 
                            Math.abs(initialTouchY - event.getRawY()) < 10) {
                            toggleScrollLock();
                        }
                        return true;
                }
                return false;
            }
        });
        
        windowManager.addView(overlayView, params);
        Toast.makeText(this, "Overlay activado - Delay: " + delaySeconds + "s", 
            Toast.LENGTH_SHORT).show();
    }
    
    private void toggleScrollLock() {
        scrollLocked = !scrollLocked;
        Button overlayButton = overlayView.findViewById(R.id.overlayButton);
        
        if (scrollLocked) {
            overlayButton.setBackgroundColor(getResources().getColor(android.R.color.holo_red_light));
            overlayButton.setText("🔒 " + delaySeconds + "s");
            Toast.makeText(this, "Scroll bloqueado por " + delaySeconds + " segundos", 
                Toast.LENGTH_SHORT).show();
            
            // Desbloquear después del delay
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (scrollLocked) {
                        scrollLocked = false;
                        overlayButton.setBackgroundColor(
                            getResources().getColor(android.R.color.holo_green_light));
                        overlayButton.setText(String.format("D:%.1fs", delaySeconds));
                        Toast.makeText(OverlayService.this, "Scroll desbloqueado", 
                            Toast.LENGTH_SHORT).show();
                    }
                }
            }, (long)(delaySeconds * 1000));
            
        } else {
            overlayButton.setBackgroundColor(getResources().getColor(android.R.color.holo_green_light));
            overlayButton.setText(String.format("D:%.1fs", delaySeconds));
        }
    }
    
    @Override
    public void onDestroy() {
        super.onDestroy();
        if (overlayView != null) {
            windowManager.removeView(overlayView);
        }
        isRunning = false;
        Toast.makeText(this, "Overlay desactivado", Toast.LENGTH_SHORT).show();
    }
    
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}