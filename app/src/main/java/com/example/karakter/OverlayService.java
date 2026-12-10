package com.example.karakter;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.ImageView;

public class OverlayService extends Service {

    private WindowManager wm;
    private ImageView iv;
    private WindowManager.LayoutParams lp;
    private SharedPreferences sp;

    private final SharedPreferences.OnSharedPreferenceChangeListener listener =
            (p, k) -> applyPrefs();

    @Override
    public void onCreate() {
        super.onCreate();
        sp = getSharedPreferences("ayar", MODE_PRIVATE);

        String ch = "karakter_kanal";
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel(ch, "Karakter Overlay",
                NotificationManager.IMPORTANCE_MIN));
        Notification n = new Notification.Builder(this, ch)
                .setContentTitle("Karakter Overlay çalışıyor")
                .setSmallIcon(android.R.drawable.sym_def_app_icon)
                .build();
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(1, n, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(1, n);
        }

        wm = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        iv = new ImageView(this);
        iv.setImageResource(R.drawable.karakter);
        iv.setAdjustViewBounds(true);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);

        lp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.END;

        applyPrefs();
        wm.addView(iv, lp);
        sp.registerOnSharedPreferenceChangeListener(listener);
    }

    private void applyPrefs() {
        float d = getResources().getDisplayMetrics().density;
        int size = sp.getInt("size", 70);
        int x = sp.getInt("x", 40);
        int y = sp.getInt("y", 0);
        lp.width = (int) (size * d);
        lp.x = (int) (x * d);
        lp.y = (int) (y * d);
        if (iv != null && iv.isAttachedToWindow()) {
            wm.updateViewLayout(iv, lp);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        sp.unregisterOnSharedPreferenceChangeListener(listener);
        if (iv != null && iv.isAttachedToWindow()) wm.removeView(iv);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
