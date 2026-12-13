# WordCard Android App

Minimal Android BLE test app for the WordCard nRF52832 firmware.

- Package: `com.wordcard.app`
- Min SDK: 26
- Build: Android Studio / Gradle 9.1.0 / AGP 9.0.1
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`

## 功能

- 扫描并连接 `WordCard`
- 发现自定义服务并订阅 Response / Progress 通知
- 读取 Info / Progress
- 发送 `GET_INFO`、`GET_PROGRESS`
- 标记 / 取消熟悉指定词
- 重置进度
- 配置屏保开关和超时（`GET/SET_SCREENSAVER`）
- 立即进入屏保（`ENTER_SCREENSAVER`）
- 上传内置 8 词示例词书（含 APP 生成的 16×16 中文字库）
- 4 个词书 slot 的上传、`LIST_BOOKS`、`SELECT_BOOK`、`DELETE_BOOK`
- 日志框支持 Copy log / Clear log，每行带时间戳，日志区独立上下滚动
- 连接期间保持屏幕常亮并请求高优先级连接

模式切换已移到设备端（长按 × 3 秒），APP 不再发送模式命令。

词书上传走 `Data` 特征 `41430006-...`，每次 20 字节、write without response、
40 ms 间隔；上传包格式见固件仓库 `software/README.md`。当前是 BLE 协议测试界面，
不是最终词书管理 UI。

## BLE UUID

- Service: `41430001-6F57-2E9B-4F1A-7C3B00005D9E`
- Command: `41430002-...`
- Response: `41430003-...`
- Progress: `41430004-...`
- Info: `41430005-...`
- Data: `41430006-...`

命令定义见固件仓库 `software/README.md`。

## 构建

```powershell
$env:JAVA_HOME = "D:\android-studio\jbr"
.\gradlew.bat :app:assembleDebug
```

安装到手机：

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

手机需要 Android 12+ 的蓝牙扫描/连接权限；首次启动会请求权限。
