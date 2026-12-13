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
- 切换背单词 / 刷词模式
- 标记 / 取消熟悉指定词
- 重置进度

当前是 BLE 协议测试界面，不是最终词书管理 UI。

## BLE UUID

- Service: `41430001-6F57-2E9B-4F1A-7C3B00005D9E`
- Command: `41430002-...`
- Response: `41430003-...`
- Progress: `41430004-...`
- Info: `41430005-...`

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
