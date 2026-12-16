# WordCard Android App

Minimal Android BLE test app for the WordCard nRF52832 firmware.

- Package: `com.wordcard.app`
- Min SDK: 26
- Build: Android Studio / Gradle 9.1.0 / AGP 9.0.1
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`

## 功能（v2.9 参考视频交互改版）

- 商用化界面（v2.0）：顶部品牌栏 + 状态胶囊，底部四 Tab（设备 / 词书 / 屏保 / 更多），卡片式分组布局，统一配色和圆角按钮；原始日志与 Read Info/Progress、标记熟悉等调试工具收起到「更多 → 调试与日志」默认折叠面板
- 参考视频改版（v2.2；v2.3 修复连接后页面切换线程问题；v2.4 修复抽屉容器布局导致选项面板不可见）：
  - 取消设备绑定操作，不再需要绑定；打开 APP 即自动搜索附近名称包含 `WordCard` 的设备
  - 搜索页为整屏界面（雷达动画 +「正在搜索附近的 WordCard 设备…」）；发现设备后切到整屏确认页：中央产品大图 + 设备名/BLE 地址/信号 + 下方「连接」「重新搜索」按钮，不自动连接
  - 连接成功后进入整屏设备页面，顶部为汉堡菜单 + WordCard 品牌栏；内容为横向滑动页面（底部圆点指示）：
    1. 设备主页：顶部设备名 + 右上角「进入屏保」按钮（设备处于屏保状态时按钮变灰且不可点击，退出屏保后自动恢复）、产品大图、BLE 地址；下方两个卡片：学习进度卡片（进度信息 + 刷新进度/重置进度）、固件升级 OTA 卡片（选择 wordcard.bin / 读取固件版本）
    2. 词书：以云端词书为主，按分类（四级单词/六级单词/八级单词/初中单词/高中单词/日常英语/大词书示例）展示卡片网格（每类先显示 2 行 3 列，超过 6 本可「查看全部」展开/收起），点击封面下载并上传到设备；已移除刷新按钮，在页面顶部继续下拉拉出加载圆环后松开即可刷新，圆环持续旋转直到加载完成；词书封面优先加载服务端 `image_url`/固件返回的图片 URL，无 URL 或加载失败时回退为渐变色卡片；页面右上角有「设备词书」按钮打开设备词书页面（渐变色/网络封面卡片网格）：长按词书进入编辑模式，每张卡片右下角出现勾选框，底部出现「删除所选」按钮，勾选后自动按顺序批量删除；「导入本地词书」按钮常驻（可选 JSON / CSV）；服务器地址设置移到抽屉「调试与日志」内
    3. 屏保：自动屏保开关/超时 + 自定义屏保图片/涂鸦画板/恢复默认；未选择图片或未涂鸦时隐藏预览画布，生成图片/涂鸦后才显示预览
  - 取消底部「更多」Tab；左上角汉堡按钮滑出侧边选项抽屉（参考视频）：APP 更新（当前版本、检查更新、下载并安装）、重新搜索设备、调试与日志（高级控制 + 运行日志）
  - 设备断开/点击断开后自动回到搜索页重新扫描；OTA 升级完成后的设备重启仍保持自动重连流程
  - 本机设备数据仍按 BLE 地址保存到 `wordcard_devices`（不再显示绑定卡片，也不要求绑定）
- 扫描并自动连接 `WordCard`，发现自定义服务并订阅 Response / Progress 通知
- 连接后自动刷新设备状态、屏保配置、固件版本（`GET_FW_VERSION 0x18`）和词书列表，实时显示词数、进度、熟悉数、模式
- 词书管理：
  - 已移除设备词书页的「下载示例词书」按钮及代码内置示例词书，词书统一来自云端或本地导入
  - 导入 JSON / CSV 词书文件并下载到设备（自动生成 16×16 中文字形；已取消单本
    32 词 / 256 字形 / 16 KB 限制，支持大词书流式上传；当前固件上限总词数 8192、
    不同字形 2048，单词/音标/释义按字节上限 63/63/255 自动截断）
  - 附带 `samples/sample_large_320.json`（320 词）用于测试大词书导入
  - 获取词书列表：支持动态数量词书的分页列表（`LIST_BOOKS(offset)`）并按标题显示
    （通过 `GET_BOOK_TITLE(id)` 分片读取），删除所选词书
  - 所有已下载词书在固件端自动合并参与学习；排除词书需通过 APP 删除
  - 显示设备文件系统容量（`GET_STORAGE 0x17`：总容量/已用/可用）；每次下载词书前
    先实时查询容量并比较词书包大小，空间不足直接提示并拒绝发送；固件端在开始上传时
    再次检查容量（double check）。BEGIN_UPLOAD 使用 u32 长度，支持大包上传并每 4KB 输出日志
  - 适配新协议：Progress/Info 版本 2（词数/序号/熟悉数均为 u16），词书列表每条
    16 位 ID + 16 位词数（每页最多 3 条）
- 云端词书（v1.6 新增，当前对接本机 FastAPI mock 后端，见 `..\backend`）：
  - 无需账号/登录；云端地址输入框位于抽屉「调试与日志」页面，可编辑并保存到 SharedPreferences，默认
    `http://192.168.1.40:8000`，后续直接改为阿里云 IP 或域名，无需重编译
  - 下拉刷新云端词书：`GET /api/books` 获取云端词书列表（标题/分类/UID/`image_url`/词数/大小）
  - 「下载到设备」：下载所选词书 JSON `GET /api/books/{id}`，复用 JSON 导入流程生成
    WCB v3 包（title + uid + image_url + 16×16 中文字形）并自动通过 BLE 下载到当前设备
  - 词书元数据 v2.9 新增：每本词书携带唯一 UID 字符串与封面图片 URL 字符串；服务端 JSON 与设备端
    WCB v3 二进制格式均保存这两个字段。固件新增 `GET_BOOK_META(0x19)` 分片读取 UID/图片 URL，
    APP 读取设备词书时同时获取标题、UID 和封面 URL，因此设备已存词书也能用 URL 拉取封面
  - 本地自定义 JSON/CSV 词书缺少 UID/`image_url` 时，APP 在上传为固件格式时自动生成随机 UID
    并填入默认封面 URL `/covers/default.jpg`（服务端提供默认图片）；若云端或设备词书实在没有
    URL 或下载失败，APP 使用原有渐变色卡片作为封面
  - 固件端需同步升级到 1.5.0+ 才支持 WCB v3 与 `GET_BOOK_META`
  - 学习进度、模式等仍保存在手机本地并按设备 BLE 地址区分，不上传云端
  - 支持 HTTP 明文访问（AndroidManifest `usesCleartextTraffic=true`），后续域名启用 HTTPS
- 本机设备记录（v1.9 新增）：
  - 通过 SharedPreferences 文件 `wordcard_devices` 以 `device_<BLE MAC>` 为 key 保存每台设备最近一次数据：
    固件版本/OTA 上限、词数、当前词序号、模式、熟悉数、屏保状态、词书数量/总词数、存储容量、最后同步时间
  - 连接、进度通知、GET_INFO、固件版本、GET_STORAGE、LIST_BOOKS 时自动更新对应记录
  - 「本机设备记录」区域支持下拉查看每台设备的本地数据摘要，以及刷新/删除所选本地记录；
    删除只清手机本地记录，不影响设备本身
  - 不做“恢复下发到设备”，也不上传云端，仅作为本地多设备数据管理与查看
- APP 远程更新（v1.8 新增，复用同一云端地址）：
  - 「检查 APP 更新」：`GET /api/app/latest` 获取 version_code / version_name / size / sha256 / notes，
    与当前安装包的 versionCode 比较
  - 「下载并安装」：使用系统 DownloadManager 从 `download_url` 下载 APK 到应用专属目录，
    下载完成后调起系统安装界面（`application/vnd.android.package-archive`）
  - 首次点击下载时若未授权，会跳转系统「安装未知应用」设置页，授权返回后自动开始下载；
    下载完成若仍未授权，则授权返回后自动打开安装界面
  - AndroidManifest 增加 `REQUEST_INSTALL_PACKAGES` 权限
- 设备控制：刷新进度、重置进度、立即进入屏保、配置屏保开关和超时
- 自定义屏保图片（两种生成方式）：
  - 从相册选择常规图片，自动居中裁剪/缩放为 152×152 单色位图，支持 Floyd–Steinberg
    抖动或阈值处理，APP 内预览后上传到设备
  - 涂鸦画板：类似 Windows 画图，支持自由涂画、画笔粗细调节、撤销/清空、添加文字，
    完成后生成普通图片并转换为 152×152 单色屏保图片，预览后上传到设备
  - 支持「恢复默认」：删除设备 SPI Flash 中的自定义图片，屏保回退到固件内置默认图片
- 固件升级（OTA，v1.4 新增）：
  - 显示当前设备固件版本与设备报告的最大 OTA 字节数（160 KB）
  - 选择固件工程生成的 `wordcard.bin`，APP 计算标准 CRC32 并弹窗确认大小/CRC 后开始升级
  - 发送 `OTA_BEGIN(0x30, size, crc32)`，通过 Data 特征流式发送固件（40 ms 间隔，每 4 KB 日志进度），
    完成后发送 `OTA_END(0x31)`；设备校验 CRC32 后写入备用 Bank 并自动重启，由 Bootloader
    复制到运行区；APP 等待设备重启断开旧连接后约 2 秒自动重连并读取新固件版本（失败自动重试最多 3 次）
  - 新协议响应：`0x98` 固件版本、`0xB0` OTA 开始、`0xB1` OTA 结束、`0xB2` OTA 中止；
    旧版固件不支持时自动降级忽略
  - 升级失败、断开或设备拒绝时自动提示并发送 `OTA_ABORT(0x32)`，不影响旧固件运行
- 高级/调试控制（默认折叠）：读取 Info / Progress 特征、标记/取消熟悉指定词
- 按钮交互（v2.8）：
  - 所有按钮统一为带边框的高对比样式（主按钮深蓝边框、次按钮白底+深灰边框、危险按钮红边框、屏保入口浅蓝+蓝边框）；DrawActivity 涂鸦画板按钮同步统一
  - 点击时带缩放回弹动效（抽屉菜单项、返回图标、分页圆点、词书卡片也有按压缩放反馈）
  - 涉及 BLE 通信的按钮（连接、进入屏保、刷新/重置进度、读取固件版本、OTA 升级、设置/读取屏保、上传屏保、恢复默认、设备词书刷新、导入本地词书、批量删除、调试 Info/Progress/熟悉标记）在通信期间隐藏文字并在按钮中间显示动态加载圆圈，同时禁止再次点击；收到设备响应或超时后恢复，避免短时间重复触发 BLE 通信
- 命令写入改为串行队列 + GATT 忙自动重试，避免在通知回调中紧接着写命令时偶发 `writeCharacteristic=false` 导致上传卡住
- 日志框支持 Copy log / Clear log，每行带时间戳，日志区独立上下滚动
- 固件版本号 `APP_VERSION = "2.9"`，`versionCode = 29`
- 修复 OTA 后自动重连：等待旧连接真正断开（设备重启后由 Android 触发 DISCONNECTED）后再延迟重连，避免在旧连接监督超时前关闭/重建 GATT 导致重复连接回调和 `status=8` 超时；自动重连失败时最多重试 3 次，仍失败则提示手动“扫描并连接”
- 连接期间保持屏幕常亮并请求高优先级连接

模式切换已移到设备端（长按 × 3 秒），APP 不再发送模式命令。备忘录功能已按需求移除。

### JSON 词书格式

```json
{
  "title": "四级核心词汇",
  "uid": "wb-0123456789abcdef0123456789abcdef",
  "image_url": "/covers/cet4.jpg",
  "words": [
    {"word": "apple", "phonetic": "/ˈæpl/", "meaning": "n. 苹果"}
  ]
}
```

`uid` 与 `image_url` 为可选字段：本地自定义 JSON/CSV 未提供时 APP 会自动生成随机 UID 并
使用默认封面 URL `/covers/default.jpg`；云端词书由服务端文件携带。`image_url` 可为相对
路径（相对 APP 当前云端地址解析）或完整 `http(s)://` URL。
也支持省略 `title`（使用文件名）、顶层为词条数组，以及每项为
`["word", "phonetic", "meaning"]` 或 `["word", "meaning"]` 的数组形式；
`meaning` 中的汉字会自动生成中文字形。

### CSV 词书格式

```csv
word,phonetic,meaning
apple,/ˈæpl/,n. 苹果
book,/bʊk/,n. 书；书籍
```

支持 UTF-8（可带 BOM）、RFC4180 引号字段、逗号分隔；表头可省略（默认按
`word,phonetic,meaning` 或两列 `word,meaning` 解析），也识别常见中文表头
`单词/音标/释义`。词书标题取文件名（去掉扩展名）。

词书下载走 `Data` 特征 `41430006-...`，MTU 协商后每次最多 240 字节、write with response、
40 ms 间隔；上传包为 WCB 版本 3（头部后依次为 UTF-8 标题、UID、封面图片 URL），
格式见固件仓库 `software/README.md`。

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
