package com.example.autobrightnessapp;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private Switch swAutoBrightness;
    private TextView tvStatus;

    private static final String BRIGHTNESS_MODE_KEY = Settings.System.SCREEN_BRIGHTNESS_MODE;
    private static final int MODE_MANUAL = Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL;
    private static final int MODE_AUTO = Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        swAutoBrightness = findViewById(R.id.swAutoBrightness);
        tvStatus = findViewById(R.id.tvStatus);

        updateUI();

        swAutoBrightness.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (Settings.System.canWrite(this)) {
                setAutoBrightness(isChecked);
                updateUI();
            } else {
                Toast.makeText(this, "You need to grant WRITE_SETTINGS permission", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUI() {
        boolean hasPermission = Settings.System.canWrite(this);

        if (!hasPermission) {
            tvStatus.setText("The WRITE_SETTINGS permission has not been granted");
            swAutoBrightness.setEnabled(false);
            return;
        }

        swAutoBrightness.setEnabled(true);
        boolean isAuto = isAutoBrightnessEnabled(this);
        swAutoBrightness.setChecked(isAuto);
        tvStatus.setText("Auto Brightness: " + (isAuto ? "On" : "Off"));
    }

    private boolean isAutoBrightnessEnabled(Context context) {
        try {
            int mode = Settings.System.getInt(context.getContentResolver(), BRIGHTNESS_MODE_KEY);
            return mode == MODE_AUTO;
        } catch (Settings.SettingNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void setAutoBrightness(boolean enabled) {
        Settings.System.putInt(getContentResolver(),
                BRIGHTNESS_MODE_KEY,
                enabled ? MODE_AUTO : MODE_MANUAL);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateUI();
    }
}
