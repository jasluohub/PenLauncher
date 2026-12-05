PenLauncher 工程说明（安卓 5.0 词典笔专用）
================================================

【这是什么】
一个极简原生 App：开机自启，屏幕四角各有一小块透明感应区，
按「左上 → 右上 → 右下 → 左下」绕一圈连点 4 下（1.5 秒内完成），
直接弹出大字体主页。四个角只占屏幕边缘一小块，中间区域完全
透传，不影响学习桌面、阅读器、文件管理器的任何正常操作。

【主页 8 个大按钮 + 1 个紧急退出】
1 打开 ALReader 阅读器   com.neverland.alreader
2 打开文件管理器         me.zhanghai.android.files
3 打开系统设置           ACTION_SETTINGS
4 安装 APK               填设备内路径，交给系统安装器；失败自动退回文件管理器
5 搜索 / 浏览器          内置 WebView，关键词走 Bing（需联网，没网只显示错误页）
6 打开 LxReader 备用      io.gitlab.coolreader_ng.lxreader.fdroid
7 快速锁屏               真锁命令 + 全屏黑遮罩，点中央「解除锁屏」即可恢复
8 回学习桌面             ACTION_MAIN + CATEGORY_HOME
★ 紧急退出               移除全部悬浮层并停服务，随时能脱身

【恢复悬浮层】
工厂测试 → 快捷操作 → Run Command 输入：
  am start -n com.pen.launcher/.MainActivity
或重启（BootReceiver 开机自启）。

【安装到笔上】
APK 改名纯英文，Push 到 /data/local/tmp/，Web ADB 黑框里：
  pm install -r -d /data/local/tmp/penlauncher.apk
  am start -n com.pen.launcher/.MainActivity

【怎么变成 APK：两条路】
A. 电脑装 Android Studio（推荐，不用敲命令）
   1 解压本文件夹，Android Studio → Open → 选 PenLauncher 目录
   2 等 Gradle sync 完成（首次会自动下 SDK，勾选 API 21 和 API 28）
   3 菜单 Build → Generate Signed Bundle / APK → APK → 新建密钥 → release → Finish
   4 输出在 app/release/app-release.apk

B. 完全不装软件：GitHub Actions 云编译
   1 GitHub 新建仓库，把本目录所有文件传上去（含 .github/workflows/build.yml）
   2 进 Actions 标签，等 Build PenLauncher APK 跑完
   3 点进本次运行 → Artifacts → 下载 PenLauncher（里面就是 APK）

【关键约束，别改】
- minSdkVersion 21 / targetSdkVersion 22（改高会触发运行时权限，笔上弹不出授权框）
- 悬浮窗用 TYPE_SYSTEM_ALERT（安卓 5 只认这个，不能用 TYPE_APPLICATION_OVERLAY）
- Java 源码全部按 Java 7 语法写，没有 String.repeat、lambda 等新语法
- 不申请设备管理器，不写系统设置，不设锁屏密码

【安全设计】
- 命令白名单：只有固定字符串「input keyevent 26」，不拼接任何用户输入
- 不调用 addJavascriptInterface，网页拿不到本地对象
- Service / 内部 Activity 不导出，BootReceiver 带签名级权限
- 锁屏黑遮罩自带解除按钮，紧急退出随时可停用，绝不会把笔卡死

【已知限制】
- 搜索功能需要笔连上 WiFi；没网只会显示错误页，不影响其他按钮
- 系统安装器若被厂商裁掉，「安装 APK」会自动退回文件管理器手动点
- 厂商省电策略可能杀后台服务：去设置 → 应用 → PenLauncher 勾「允许后台 / 无限制」
