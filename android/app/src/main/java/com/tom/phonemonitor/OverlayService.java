
package com.tom.phonemonitor;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

public class OverlayService extends Service {

    private static final String CHANNEL_ID = "phone_monitor_overlay";
    private static final int NOTIFICATION_ID = 1001;

    private WindowManager windowManager;
    private View handle;
    private View panel;
    private WindowManager.LayoutParams handleParams;
    private WindowManager.LayoutParams panelParams;

    @Override
    public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Phone Monitor",
                NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Mantém o painel flutuante ativo");

            NotificationManager manager =
                getSystemService(NotificationManager.class);

            manager.createNotificationChannel(channel);
        }
    }

    private void startNotification() {
        createNotificationChannel();

        Intent openIntent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Notification notification = new Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("Phone Monitor ativo")
            .setContentText("O atalho flutuante está disponível.")
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setCategory(Notification.CATEGORY_SERVICE)
            .build();

        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            );
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }
    }

    private int overlayType() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        }
        return WindowManager.LayoutParams.TYPE_PHONE;
    }

    private void createHandle() {
        if (handle != null) return;

        handle = new View(this);

        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.rgb(45, 174, 255));
        shape.setCornerRadius(20);
        handle.setBackground(shape);

        handleParams = new WindowManager.LayoutParams(
            5,
            38,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        );

        handleParams.gravity = Gravity.RIGHT | Gravity.CENTER_VERTICAL;

        handle.setOnTouchListener(new View.OnTouchListener() {
            private float startX;
            private float startY;
            private int initialX;
            private int initialY;
            private boolean moved;

            @Override
            public boolean onTouch(View view, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        startX = event.getRawX();
                        startY = event.getRawY();
                        initialX = handleParams.x;
                        initialY = handleParams.y;
                        moved = false;
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        int dx = (int) (startX - event.getRawX());
                        int dy = (int) (event.getRawY() - startY);

                        if (Math.abs(dx) > 8 || Math.abs(dy) > 8) {
                            moved = true;
                        }

                        handleParams.x = Math.max(0, initialX + dx);
                        handleParams.y = initialY + dy;
                        windowManager.updateViewLayout(handle, handleParams);
                        return true;

                    case MotionEvent.ACTION_UP:
                        if (!moved) showPanel();
                        return true;
                }
                return false;
            }
        });

        windowManager.addView(handle, handleParams);
    }

    private void showPanel() {
        if (panel != null) {
            windowManager.removeView(panel);
            panel = null;
            return;
        }

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(24, 20, 24, 20);

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.rgb(12, 23, 40));
        background.setCornerRadius(24);
        background.setStroke(2, Color.rgb(45, 174, 255));
        box.setBackground(background);

        TextView title = new TextView(this);
        title.setText("PHONE MONITOR");
        title.setTextColor(Color.WHITE);
        title.setTextSize(17);
        title.setPadding(0, 0, 0, 12);
        box.addView(title);

        TextView description = new TextView(this);
        description.setText("Painel flutuante ativo");
        description.setTextColor(Color.LTGRAY);
        description.setTextSize(13);
        box.addView(description);

        TextView close = new TextView(this);
        close.setText("Fechar painel");
        close.setTextColor(Color.rgb(45, 174, 255));
        close.setTextSize(14);
        close.setPadding(0, 18, 0, 0);
        box.addView(close);

        close.setOnClickListener(v -> {
            if (panel != null) {
                windowManager.removeView(panel);
                panel = null;
            }
        });

        panel = box;

        panelParams = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        );

        panelParams.gravity = Gravity.CENTER;
        windowManager.addView(panel, panelParams);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        startNotification();
        createHandle();
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        if (panel != null) {
            windowManager.removeView(panel);
            panel = null;
        }

        if (handle != null) {
            windowManager.removeView(handle);
            handle = null;
        }

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
