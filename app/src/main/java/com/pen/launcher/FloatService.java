package com.pen.launcher;

import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;

public class FloatService extends Service {

    public static final String ACTION_LOCK = "com.pen.launcher.LOCK";
    public static final String ACTION_UNLOCK = "com.pen.launcher.UNLOCK";

    private WindowManager wm;
    private final CornerTapView[] taps = new CornerTapView[4];
    private boolean tapsAdded = false;
    private FrameLayout blackout = null;

    @Override
    public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        addTaps();

        Intent ni = new Intent(this, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(this, 0, ni,
                PendingIntent.FLAG_UPDATE_CURRENT);
        Notification n = new Notification.Builder(this)
                .setSmallIcon(android.R.drawable.ic_menu_compass)
                .setContentTitle("PenLauncher")
                .setContentText("四角暗语已就绪")
                .setContentIntent(pi)
                .setOngoing(true)
                .build();
        startForeground(1001, n);
    }

    /** 只占四个小角，中间屏幕事件全部透传，不影响原有任何操作 */
    private void addTaps() {
        if (tapsAdded || wm == null) return;
        DisplayMetrics dm = new DisplayMetrics();
        wm.getDefaultDisplay().getMetrics(dm);
        int sw = dm.widthPixels;
        int sh = dm.heightPixels;
        int cw = Math.max((int) (sw * 0.14f), 120);
        int ch = Math.max((int) (sh * 0.14f), 100);

        for (int id = 0; id < 4; id++) {
            CornerTapView v = new CornerTapView(this, id);
            taps[id] = v;

            int gravity;
            if (id == 0) gravity = Gravity.TOP | Gravity.START;
            else if (id == 1) gravity = Gravity.TOP | Gravity.END;
            else if (id == 2) gravity = Gravity.BOTTOM | Gravity.END;
            else gravity = Gravity.BOTTOM | Gravity.START;

            WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                    cw, ch,
                    WindowManager.LayoutParams.TYPE_SYSTEM_ALERT,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                            | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                            | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    PixelFormat.TRANSLUCENT);
            lp.gravity = gravity;
            lp.x = 0;
            lp.y = 0;

            try {
                wm.addView(v, lp);
            } catch (Exception ignored) {
            }
        }
        tapsAdded = true;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            String a = intent.getAction();
            if (ACTION_LOCK.equals(a)) {
                doLock();
            } else if (ACTION_UNLOCK.equals(a)) {
                hideBlackout();
            }
        }
        return START_STICKY;
    }

    private void doLock() {
        // 固定命令串，不拼接任何用户输入
        try {
            Runtime.getRuntime().exec(new String[]{"sh", "-c", "input keyevent 26"});
        } catch (Throwable ignored) {
        }
        showBlackout();
    }

    /** 全屏黑遮罩：自带「解除」按钮，保证任何情况下都能退出来 */
    private void showBlackout() {
        if (blackout != null || wm == null) return;

        FrameLayout fl = new FrameLayout(this);
        fl.setBackgroundColor(0xFF000000);

        Button unlock = new Button(this);
        unlock.setText("解除锁屏 / 返回");
        unlock.setTextSize(24f);
        unlock.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideBlackout();
            }
        });
        FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER);
        fl.addView(unlock, blp);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_SYSTEM_ALERT,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.OPAQUE);
        try {
            wm.addView(fl, lp);
            blackout = fl;
        } catch (Exception ignored) {
        }
    }

    private void hideBlackout() {
        if (blackout != null && wm != null) {
            try {
                wm.removeView(blackout);
            } catch (Exception ignored) {
            }
            blackout = null;
        }
    }

    @Override
    public void onDestroy() {
        hideBlackout();
        if (tapsAdded && wm != null) {
            for (int i = 0; i < taps.length; i++) {
                if (taps[i] != null) {
                    try {
                        wm.removeView(taps[i]);
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        tapsAdded = false;
        stopForeground(true);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
