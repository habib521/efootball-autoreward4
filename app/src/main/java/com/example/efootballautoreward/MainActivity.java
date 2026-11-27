package com.example.efootballautoreward;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.accessibility.AccessibilityManager;
import android.content.Context;
import android.widget.Button;
import android.widget.TextView;

public class MainActivity extends Activity {
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        status = findViewById(R.id.status);

        Button accessibility = findViewById(R.id.accessibility);
        Button check = findViewById(R.id.check);

        accessibility.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        check.setOnClickListener(v -> updateStatus());
        updateStatus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStatus();
    }

    private void updateStatus() {
        AccessibilityManager manager =
                (AccessibilityManager) getSystemService(Context.ACCESSIBILITY_SERVICE);
        boolean enabled = manager != null && manager.isEnabled();
        status.setText(enabled ? "خدمة إمكانية الوصول مفعّلة" : "الخدمة غير مفعّلة");
        status.setTextColor(getResources().getColor(
                enabled ? android.R.color.holo_green_dark : android.R.color.holo_orange_dark));
    }
}
