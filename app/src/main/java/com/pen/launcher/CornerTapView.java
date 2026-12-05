package com.pen.launcher;

import android.content.Context;
import android.content.Intent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;

public class CornerTapView extends View {

    /** 绕一圈：0左上 1右上 2右下 3左下 */
    private static final int[] SECRET = {0, 1, 2, 3};
    private static final long WINDOW_MS = 1500L;

    // 静态字段由 4 个角 View 共享（同一进程）
    private static int progress = 0;
    private static long lastTap = 0L;

    private final int cornerId;

    public CornerTapView(Context context, int cornerId) {
        super(context);
        this.cornerId = cornerId;
        setBackgroundColor(0x00000000);   // 完全透明，看不见
        setClickable(true);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() != MotionEvent.ACTION_DOWN) {
            return true;
        }

        long now = System.currentTimeMillis();
        if (now - lastTap > WINDOW_MS) {
            progress = 0;
        }
        lastTap = now;

        if (cornerId == SECRET[progress]) {
            progress++;
            if (progress >= SECRET.length) {
                progress = 0;
                openHome();
                return true;
            }
            // 手动拼进度点，保持 Java 7 兼容写法
            String dots = "";
            for (int i = 0; i < progress; i++) {
                dots = dots + "·";
            }
            Toast.makeText(getContext(), dots, Toast.LENGTH_SHORT).show();
        } else {
            progress = (cornerId == SECRET[0]) ? 1 : 0;
        }
        return true;
    }

    private void openHome() {
        try {
            Intent i = new Intent(getContext(), MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            getContext().startActivity(i);
            Toast.makeText(getContext(), "已进入 PenLauncher 主页", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(getContext(), "启动主页失败", Toast.LENGTH_SHORT).show();
        }
    }
}
