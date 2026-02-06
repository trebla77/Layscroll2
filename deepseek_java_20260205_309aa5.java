package com.delay.scrollcontrol;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {
    
    private static final int OVERLAY_PERMISSION_REQUEST = 1001;
    private Button toggleButton;
    private SeekBar delaySeekBar;
    private TextView delayValue, statusText;
    private float currentDelay = 2.0f;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        toggleButton = findViewById(R.id.toggleButton);
        delaySeekBar = findViewById(R.id.delaySeekBar);
        delayValue = findViewById(R.id.delayValue);
        statusText = findViewById(R.id.statusText);
        
        // Configurar SeekBar
        delaySeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                currentDelay = (progress / 10.0f) + 0.5f; // Rango: 0.5s a 5.5s
                delayValue.setText(String.format("%.1f s", currentDelay));
            }
            
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                Toast.makeText(MainActivity.this, "Delay configurado: " + currentDelay + "s", 
                    Toast.LENGTH_SHORT).show();
            }
        });
        
        toggleButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!checkOverlayPermission()) {
                    requestOverlayPermission();
                } else {
                    toggleService();
                }
            }
        });
        
        updateServiceStatus();
    }
    
    private boolean checkOverlayPermission() {
        return Settings.canDrawOverlays(this);
    }
    
    private void requestOverlayPermission() {
        Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION);
        startActivityForResult(intent, OVERLAY_PERMISSION_REQUEST);
        Toast.makeText(this, "Activa el permiso de superposición", Toast.LENGTH_LONG).show();
    }
    
    private void toggleService() {
        Intent serviceIntent = new Intent(this, OverlayService.class);
        serviceIntent.putExtra("delay", currentDelay);
        
        if (OverlayService.isRunning) {
            stopService(serviceIntent);
            statusText.setText("Estado: Inactivo");
            statusText.setTextColor(getResources().getColor(android.R.color.holo_orange_dark));
            toggleButton.setText("ACTIVAR OVERLAY");
            toggleButton.setBackgroundTintList(
                ContextCompat.getColorStateList(this, android.R.color.holo_green_dark));
        } else {
            startService(serviceIntent);
            statusText.setText("Estado: Activo - Delay: " + currentDelay + "s");
            statusText.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
            toggleButton.setText("DESACTIVAR OVERLAY");
            toggleButton.setBackgroundTintList(
                ContextCompat.getColorStateList(this, android.R.color.holo_red_dark));
        }
    }
    
    private void updateServiceStatus() {
        if (OverlayService.isRunning) {
            statusText.setText("Estado: Activo");
            toggleButton.setText("DESACTIVAR OVERLAY");
        }
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == OVERLAY_PERMISSION_REQUEST) {
            if (checkOverlayPermission()) {
                toggleService();
            }
        }
    }
}