
package com.tom.phonemonitor;

import android.app.ActivityOptions;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Collections;
import java.util.List;

public class OverlayService extends Service {

    private static final String CHANNEL_ID = "phone_monitor_overlay";
    private static final int NOTIFICATION_ID = 1001;

    private WindowManager windowManager;
    private View handle;
    private View panel;
    private WindowManager.LayoutParams handleParams;

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
    }

    private void startNotification() {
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

        Intent openIntent = new Intent(this, MainActivity.class);

        PendingIntent pendingIntent = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT |
            PendingIntent.FLAG_IMMUTABLE
        );

        Notification notification = new Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("Phone Monitor ativo")
            .setContentText("Atalho flutuante disponível")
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

    private GradientDrawable roundedBackground(
        int color,
        int strokeColor
    ) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(dp(18));

        if (strokeColor != 0) {
            background.setStroke(dp(1), strokeColor);
        }

        return background;
    }

    private TextView makeText(
        String value,
        int size,
        int color
    ) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        return text;
    }

    private void createHandle() {
        if (handle != null) return;

        handle = new View(this);

        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.rgb(45, 174, 255));
        shape.setCornerRadius(dp(20));

        handle.setBackground(shape);

        handleParams = new WindowManager.LayoutParams(
            dp(5),
            dp(38),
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

    private void addAppRow(
        LinearLayout list,
        ApplicationInfo app,
        PackageManager pm
    ) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(10), dp(9), dp(10), dp(9));
        row.setBackground(roundedBackground(
            Color.rgb(22, 39, 61),
            Color.rgb(35, 65, 95)
        ));

        LinearLayout.LayoutParams rowParams =
            new LinearLayout.LayoutParams(
                -1,
                dp(58)
            );

        rowParams.bottomMargin = dp(7);

        ImageView icon = new ImageView(this);

        try {
            icon.setImageDrawable(pm.getApplicationIcon(app));
        } catch (Exception ignored) {
            icon.setImageResource(android.R.drawable.sym_def_app_icon);
        }

        row.addView(icon, new LinearLayout.LayoutParams(dp(36), dp(36)));

        TextView name = makeText(
            pm.getApplicationLabel(app).toString(),
            14,
            Color.WHITE
        );

        name.setSingleLine(true);

        LinearLayout.LayoutParams nameParams =
            new LinearLayout.LayoutParams(0, -2, 1);

        nameParams.leftMargin = dp(12);
        row.addView(name, nameParams);

        TextView arrow = makeText("↗", 19, Color.rgb(45, 174, 255));
        row.addView(arrow);

        String packageName = app.packageName;

        row.setOnClickListener(v -> openAppWindow(packageName));

        list.addView(row, rowParams);
    }

    private void openAppWindow(String packageName) {
        try {
            PackageManager pm = getPackageManager();

            Intent launchIntent = pm.getLaunchIntentForPackage(packageName);

            if (launchIntent == null) return;

            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            hidePanel();

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                DisplayMetrics metrics = getResources().getDisplayMetrics();

                int width = metrics.widthPixels;
                int height = metrics.heightPixels;

                Rect bounds = new Rect(
                    width / 10,
                    height / 10,
                    width * 8 / 10,
                    height * 8 / 10
                );

                ActivityOptions options = ActivityOptions.makeBasic();
                options.setLaunchBounds(bounds);

                startActivity(launchIntent, options.toBundle());
            } else {
                startActivity(launchIntent);
            }

        } catch (Exception error) {
            android.util.Log.e(
                "PhoneMonitor",
                "Erro ao abrir aplicativo",
                error
            );
        }
    }

    private void hidePanel() {
        if (panel != null) {
            windowManager.removeView(panel);
            panel = null;
        }
    }

    private void showPanel() {
        if (panel != null) {
            hidePanel();
            return;
        }

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(16), dp(16), dp(12));

        box.setBackground(roundedBackground(
            Color.rgb(10, 20, 35),
            Color.rgb(45, 174, 255)
        ));

        TextView title = makeText(
            "PHONE MONITOR",
            17,
            Color.WHITE
        );

        title.setPadding(0, 0, 0, dp(5));
        box.addView(title);

        TextView subtitle = makeText(
            "ABRIR APLICATIVO EM JANELA",
            11,
            Color.rgb(45, 174, 255)
        );

        subtitle.setPadding(0, 0, 0, dp(12));
        box.addView(subtitle);

        ScrollView scroll = new ScrollView(this);

        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);

        scroll.addView(list);

        box.addView(
            scroll,
            new LinearLayout.LayoutParams(-1, 0, 1)
        );

        PackageManager pm = getPackageManager();

        List<ApplicationInfo> installed =
            pm.getInstalledApplications(PackageManager.GET_META_DATA);

        Collections.sort(installed, (a, b) ->
            pm.getApplicationLabel(a).toString().compareToIgnoreCase(
                pm.getApplicationLabel(b).toString()
            )
        );

        int count = 0;

        for (ApplicationInfo app : installed) {
            if (app.packageName.equals(getPackageName())) continue;

            Intent launchIntent = pm.getLaunchIntentForPackage(app.packageName);

            if (launchIntent == null) continue;

            addAppRow(list, app, pm);
            count++;
        }

        if (count == 0) {
            TextView empty = makeText(
                "Nenhum aplicativo encontrado.",
                13,
                Color.LTGRAY
            );

            list.addView(empty);
        }

        TextView close = makeText(
            "FECHAR PAINEL",
            13,
            Color.rgb(45, 174, 255)
        );

        close.setGravity(Gravity.CENTER);
        close.setPadding(0, dp(14), 0, dp(4));

        close.setOnClickListener(v -> hidePanel());

        box.addView(close);

        panel = box;

        WindowManager.LayoutParams params =
            new WindowManager.LayoutParams(
                dp(320),
                dp(440),
                overlayType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
            );

        params.gravity = Gravity.CENTER;

        try {
            windowManager.addView(panel, params);
        } catch (Exception error) {
            panel = null;
            android.util.Log.e("PhoneMonitor", "Erro ao exibir painel", error);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        startNotification();
        createHandle();
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        hidePanel();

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
