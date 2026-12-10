package com.example.karakter;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

public class MainActivity extends Activity {

    private SharedPreferences sp;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        sp = getSharedPreferences("ayar", MODE_PRIVATE);

        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);

        Button izin = new Button(this);
        izin.setText("1) Üstte gösterme iznini ver");
        izin.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName())));
            }
        });
        root.addView(izin);

        Button baslat = new Button(this);
        baslat.setText("2) Başlat");
        baslat.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName())));
                return;
            }
            if (Build.VERSION.SDK_INT >= 33) {
                requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
            }
            startForegroundService(new Intent(this, OverlayService.class));
        });
        root.addView(baslat);

        Button durdur = new Button(this);
        durdur.setText("Durdur");
        durdur.setOnClickListener(v -> stopService(new Intent(this, OverlayService.class)));
        root.addView(durdur);

        // boyut: 20..200 dp, x: 0..300 dp, y: -50..100 dp
        addSlider(root, "Boyut", "size", 70, 20, 200);
        addSlider(root, "Sağdan uzaklık (sola kaydır)", "x", 40, 0, 300);
        addSlider(root, "Yukarıdan uzaklık", "y", 0, -50, 100);

        setContentView(root);
    }

    private void addSlider(LinearLayout root, String baslik, String key, int def, int min, int max) {
        TextView tv = new TextView(this);
        int cur = sp.getInt(key, def);
        tv.setText(baslik + ": " + cur);
        tv.setPadding(0, 32, 0, 0);
        root.addView(tv);

        SeekBar sb = new SeekBar(this);
        sb.setMax(max - min);
        sb.setProgress(cur - min);
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                int val = p + min;
                tv.setText(baslik + ": " + val);
                sp.edit().putInt(key, val).apply();
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        root.addView(sb);
    }
}
