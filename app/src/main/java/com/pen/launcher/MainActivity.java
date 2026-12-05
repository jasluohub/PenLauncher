package com.pen.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import java.io.File;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        // 进主页即确保悬浮角区在跑；开机自启也走这里
        startService(new Intent(this, FloatService.class));
    }

    public void openAlreader(View v) {
        launch("com.neverland.alreader");
    }

    public void openLxreader(View v) {
        launch("io.gitlab.coolreader_ng.lxreader.fdroid");
    }

    public void openFiles(View v) {
        launch("me.zhanghai.android.files");
    }

    public void openSettings(View v) {
        try {
            Intent i = new Intent(android.provider.Settings.ACTION_SETTINGS);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (Exception e) {
            Toast.makeText(this, "打不开设置：" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public void openSearch(View v) {
        try {
            startActivity(new Intent(this, SearchActivity.class));
        } catch (Exception e) {
            Toast.makeText(this, "搜索页启动失败", Toast.LENGTH_SHORT).show();
        }
    }

    public void goHome(View v) {
        try {
            Intent i = new Intent(Intent.ACTION_MAIN);
            i.addCategory(Intent.CATEGORY_HOME);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (Exception e) {
            Toast.makeText(this, "回不去桌面，可用紧急退出", Toast.LENGTH_SHORT).show();
        }
    }

    /** 安装 APK：优先交给系统安装器，装不了就退回文件管理器，绝不崩 */
    public void installApk(View v) {
        final EditText et = new EditText(this);
        et.setText("/sdcard/Download/app.apk");
        et.setTextSize(20f);
        et.setSingleLine(true);

        AlertDialog.Builder b = new AlertDialog.Builder(this);
        b.setTitle("安装 APK（填设备内路径）");
        b.setView(et);
        b.setNegativeButton("取消", null);
        b.setPositiveButton("安装", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface d, int which) {
                String path = et.getText().toString().trim();
                if (path.length() == 0) {
                    Toast.makeText(MainActivity.this, "路径为空", Toast.LENGTH_SHORT).show();
                    return;
                }
                try {
                    Intent i = new Intent(Intent.ACTION_VIEW);
                    i.setDataAndType(Uri.fromFile(new File(path)),
                            "application/vnd.android.package-archive");
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                } catch (Exception e) {
                    // 系统安装器被裁时，退回 Material Files 手动点
                    Toast.makeText(MainActivity.this,
                            "系统安装器不可用，已打开文件管理器，请手动点 APK",
                            Toast.LENGTH_LONG).show();
                    openFiles(null);
                }
            }
        });
        b.show();
    }

    /** 快速锁屏：真锁 + 可解除黑遮罩，双重保险，永远能退出来 */
    public void quickLock(View v) {
        try {
            startService(new Intent(this, FloatService.class)
                    .setAction(FloatService.ACTION_LOCK));
            Toast.makeText(this, "已锁屏，点屏中央「解除锁屏」恢复", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "锁屏失败，其他功能不受影响", Toast.LENGTH_SHORT).show();
        }
    }

    /** 紧急退出：移除全部悬浮层并停服务，恢复出厂前也能随时脱身 */
    public void emergencyExit(View v) {
        try {
            stopService(new Intent(this, FloatService.class));
        } catch (Exception ignored) {
        }
        Toast.makeText(this, "已停用悬浮层。恢复：am start -n com.pen.launcher/.MainActivity",
                Toast.LENGTH_LONG).show();
        finish();
    }

    private void launch(String pkg) {
        try {
            Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
            if (i == null) {
                Toast.makeText(this, "没装 " + pkg, Toast.LENGTH_SHORT).show();
                return;
            }
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (Exception e) {
            Toast.makeText(this, "启动失败：" + pkg, Toast.LENGTH_SHORT).show();
        }
    }
}
