package com.wordcard.app;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.DownloadManager;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanRecord;
import android.bluetooth.le.ScanResult;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.provider.Settings;
import android.text.InputType;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.OvershootInterpolator;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.zip.CRC32;

public class MainActivity extends Activity {

    private static final String DEVICE_NAME = "WordCard";
    private static final UUID SERVICE_UUID = UUID.fromString("41430001-6f57-2e9b-4f1a-7c3b00005d9e");
    private static final UUID CMD_UUID = UUID.fromString("41430002-6f57-2e9b-4f1a-7c3b00005d9e");
    private static final UUID RSP_UUID = UUID.fromString("41430003-6f57-2e9b-4f1a-7c3b00005d9e");
    private static final UUID PROGRESS_UUID = UUID.fromString("41430004-6f57-2e9b-4f1a-7c3b00005d9e");
    private static final UUID INFO_UUID = UUID.fromString("41430005-6f57-2e9b-4f1a-7c3b00005d9e");
    private static final UUID DATA_UUID = UUID.fromString("41430006-6f57-2e9b-4f1a-7c3b00005d9e");
    private static final UUID CCCD_UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb");
    private static final UUID BATTERY_SERVICE_UUID = UUID.fromString("0000180f-0000-1000-8000-00805f9b34fb");
    private static final UUID BATTERY_LEVEL_UUID = UUID.fromString("00002a19-0000-1000-8000-00805f9b34fb");

    private static final int REQ_PERMISSIONS = 100;
    private static final int REQ_PICK_JSON = 201;
    private static final int REQ_PICK_CSV = 202;
    private static final int REQ_PICK_SCREEN_IMAGE = 203;
    private static final int REQ_DRAW_SCREEN_IMAGE = 204;
    private static final String APP_VERSION = "2.19";
    private static final int OTA_MAX_SIZE_DEFAULT = 160 * 1024;
    private static final String PREFS_NAME = "wordcard_prefs";
    private static final String PREF_CLOUD_BASE_URL = "cloud_base_url";
    private static final String DEFAULT_CLOUD_BASE_URL = "http://112.74.97.147:8000/wordcard";
    private static final String DEVICE_PREFS_NAME = "wordcard_devices";
    private static final String DEVICE_KEY_PREFIX = "device_";

    private static final int COLOR_BG = 0xFFF4F6FA;
    private static final int COLOR_CARD = 0xFFFFFFFF;
    private static final int COLOR_TEXT = 0xFF111827;
    private static final int COLOR_MUTED = 0xFF6B7280;
    private static final int COLOR_BORDER = 0xFFE5E7EB;
    private static final int COLOR_PRIMARY = 0xFF2563EB;
    private static final int COLOR_PRIMARY_SOFT = 0xFFEFF6FF;
    private static final int COLOR_SURFACE = 0xFFF3F4F6;
    private static final int COLOR_DANGER = 0xFFDC2626;
    private static final int COLOR_DANGER_SOFT = 0xFFFEF2F2;
    private static final int COLOR_DANGER_BORDER = 0xFFFECACA;
    private static final int BUTTON_PRIMARY = LoadingButton.STYLE_PRIMARY;
    private static final int BUTTON_SECONDARY = LoadingButton.STYLE_SECONDARY;
    private static final int BUTTON_DANGER = LoadingButton.STYLE_DANGER;
    private static final int BUTTON_SOFT = LoadingButton.STYLE_SOFT;
    private static final int BLE_ACTION_NONE = 0;
    private static final int BLE_ACTION_FW_VERSION = 3;
    private static final int BLE_ACTION_ENTER_SCREENSAVER = 4;
    private static final int BLE_ACTION_SET_SCREENSAVER = 5;
    private static final int BLE_ACTION_GET_SCREENSAVER = 6;
    private static final int BLE_ACTION_UPLOAD_SCREENSAVER = 7;
    private static final int BLE_ACTION_DELETE_SCREENSAVER = 8;
    private static final int BLE_ACTION_READ_INFO = 9;
    private static final int BLE_ACTION_READ_PROGRESS = 10;
    private static final int BLE_ACTION_BOOK_REFRESH = 12;
    private static final int BLE_ACTION_BOOK_UPLOAD = 13;
    private static final int BLE_ACTION_BOOK_DELETE = 14;
    private static final int BLE_ACTION_OTA = 15;
    private static final int BLE_ACTION_CONNECT = 16;
    private static final int CLOUD_HTTP_TIMEOUT_MS = 8000;
    private static final int CLOUD_MAX_RESPONSE_BYTES = 4 * 1024 * 1024;

    private static final int MAX_TOTAL_WORDS = 8192;
    private static final int MAX_TOTAL_GLYPHS = 2048;
    private static final int MAX_WORD_BYTES = 63;
    private static final int MAX_PHONETIC_BYTES = 63;
    private static final int MAX_MEANING_BYTES = 255;
    private static final int MAX_BOOK_UID_BYTES = 63;
    private static final int MAX_BOOK_IMAGE_URL_BYTES = 255;
    private static final String DEFAULT_BOOK_IMAGE_URL = "/covers/default.jpg";
    private static final int BOOK_META_UID = 1;
    private static final int BOOK_META_IMAGE_URL = 2;
    private static final int COVER_MAX_BYTES = 1024 * 1024;
    private static final int COVER_CACHE_LIMIT = 64;

    private static final int MEDIA_WIDTH = 152;
    private static final int MEDIA_HEIGHT = 152;
    private static final int MEDIA_PAGE_BYTES = (MEDIA_WIDTH * MEDIA_HEIGHT) / 8;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private LoadingButton activeBleButton;
    private int activeBleKind = BLE_ACTION_NONE;
    private final Runnable bleActionTimeout = this::onBleActionTimeout;
    private final ExecutorService cloudExecutor = Executors.newSingleThreadExecutor();
    private final ExecutorService coverExecutor = Executors.newFixedThreadPool(3);
    private final Map<String, Bitmap> coverCache = new HashMap<>();
    private final Set<String> coverFailed = new HashSet<>();
    private final Set<String> coverLoading = new HashSet<>();
    private final Map<String, List<CoverTarget>> coverWaiters = new HashMap<>();
    private final ArrayDeque<BluetoothGattCharacteristic> descriptorQueue = new ArrayDeque<>();
    private final ArrayDeque<byte[]> commandQueue = new ArrayDeque<>();
    private boolean commandWriteInFlight;

    private BluetoothAdapter adapter;
    private BluetoothLeScanner scanner;
    private BluetoothDevice target;
    private BluetoothGatt gatt;
    private BluetoothGattCharacteristic cmdChar;
    private BluetoothGattCharacteristic rspChar;
    private BluetoothGattCharacteristic progressChar;
    private BluetoothGattCharacteristic infoChar;
    private BluetoothGattCharacteristic dataChar;
    private BluetoothGattCharacteristic batteryChar;
    private int batteryLevel = -1;
    private int batteryReadAttempts;
    private BatteryIconView batteryIconView;
    private TextView batteryPercentView;

    private boolean scanning;
    private TextView statusView;
    private LinearLayout scanPage;
    private LinearLayout foundPage;
    private LinearLayout connectedContainer;
    private ScanRadarView radarView;
    private TextView scanStatusText;
    private TextView scanPageHint;
    private ImageView foundHeroImage;
    private TextView foundNameView;
    private TextView foundAddressView;
    private TextView foundStatusText;
    private LoadingButton foundConnectButton;
    private LoadingButton enterScreensaverButton;
    private LoadingButton otaUpgradeButton;
    private LoadingButton readFwButton;
    private PullRefreshLayout cloudPullRefresh;
    private volatile boolean deviceScreensaverActive;
    private LoadingButton refreshBooksButton;
    private LoadingButton importBookButton;
    private LoadingButton setScreensaverButton;
    private LoadingButton readScreensaverButton;
    private LoadingButton uploadScreensaverButton;
    private LoadingButton deleteScreenImageButton;
    private LoadingButton readInfoButton;
    private LoadingButton readProgressButton;
    private SwipePager connectedPager;
    private TextView[] pageDots;
    private TextView deviceTitleView;
    private TextView connectedAddressView;
    private FrameLayout drawerLayer;
    private View drawerScrim;
    private LinearLayout drawerPanel;
    private LinearLayout appUpdateOverlay;
    private LinearLayout debugOverlay;
    private LinearLayout deviceBooksOverlay;
    private LinearLayout usageGuideOverlay;
    private LinearLayout deviceBookGridContainer;
    private TextView deviceBooksEditHint;
    private LinearLayout deviceBooksEditRow;
    private LoadingButton deviceBooksDeleteButton;
    private LoadingButton deviceBooksCancelButton;
    private final Set<Integer> deviceBookSelectedIds = new LinkedHashSet<>();
    private final List<Integer> pendingDeleteBookIds = new ArrayList<>();
    private boolean deviceBookEditMode;
    private boolean batchDeleting;
    private int currentBatchDeleteId = -1;
    private ScanDevice pendingScanDevice;
    private boolean pendingStartScan;
    private String connectedDeviceAddress;
    private String connectedDeviceName = DEVICE_NAME;
    private int scanGeneration;
    private TextView bookSummaryView;
    private TextView storageSummaryView;
    private EditText cloudUrlView;
    private TextView cloudSummaryView;
    private LinearLayout cloudCategoryContainer;
    private final List<CloudBook> cloudBooks = new ArrayList<>();
    private final List<String> cloudCategories = new ArrayList<>();
    private final Set<String> expandedCloudCategories = new HashSet<>();
    private boolean cloudBusy;
    private final Set<String> deviceBookUids = new HashSet<>();
    private FrameLayout cloudBookDialogOverlay;
    private FrameLayout cloudBookDialogCoverHolder;
    private TextView cloudBookDialogTitle;
    private TextView cloudBookDialogInfo;
    private TextView cloudBookDialogStatus;
    private LinearLayout cloudBookDialogProgressRow;
    private ProgressBar cloudBookDialogProgressBar;
    private TextView cloudBookDialogPercent;
    private LoadingButton cloudBookDialogDownloadButton;
    private LoadingButton cloudBookDialogBackButton;
    private CloudBook cloudBookDialogBook;
    private int cloudBookDialogColorIndex;
    private boolean otaQueryBusy;
    private volatile int otaDialogToken;
    private int otaBasePercent;
    private volatile int cloudBookDialogToken;
    private volatile int cloudBookDialogProgressSent;
    private volatile boolean cloudBookDownloading;
    private volatile boolean cloudBookDialogFinishing;
    private String cloudBookDownloadUid = "";
    private FrameLayout otaProgressOverlay;
    private ProgressBar otaProgressBar;
    private TextView otaProgressPercentView;
    private TextView otaProgressStatusView;
    private int lastOtaProgressPercent = -1;
    private TextView appUpdateSummaryView;
    private boolean appUpdateBusy;
    private String availableUpdateUrl = "";
    private String availableUpdateVersion = "";
    private int availableUpdateCode;
    private long availableUpdateSize;
    private String availableUpdateSha256 = "";
    private String availableUpdateNotes = "";
    private long appUpdateDownloadId = -1;
    private boolean downloadReceiverRegistered;
    private BroadcastReceiver downloadReceiver;
    private Uri pendingInstallUri;
    private boolean pendingAppUpdateDownload;
    private TextView otaSummaryView;
    private TextView logView;
    private ScrollView logScrollView;
    private final List<Integer> bookIds = new ArrayList<>();
    private final Map<Integer, Integer> bookCounts = new HashMap<>();
    private final Map<Integer, String> bookTitles = new HashMap<>();
    private final Map<Integer, String> bookUids = new HashMap<>();
    private final Map<Integer, String> bookImageUrls = new HashMap<>();
    private int metaSlot = -1;
    private int metaField = 0;
    private int metaOffset;
    private int metaTotal;
    private ByteArrayOutputStream metaBytes;
    private volatile boolean bookListLoaded;
    private volatile boolean listFetchActive;
    private final List<Integer> pageBookIds = new ArrayList<>();
    private final Map<Integer, Integer> pageBookCounts = new HashMap<>();
    private long storageTotal;
    private long storageUsed;
    private long storageFree;
    private boolean storageKnown;
    private boolean storageThenList;
    private PendingUpload pendingUpload;
    private CheckBox screensaverEnabledView;
    private EditText screensaverTimeoutView;
    private final SimpleDateFormat logTimeFormat =
            new SimpleDateFormat("HH:mm:ss.SSS", Locale.US);

    private static final int UPLOAD_IDLE = 0;
    private static final int UPLOAD_WAIT_BEGIN = 1;
    private static final int UPLOAD_SENDING = 2;
    private static final int UPLOAD_WAIT_END = 3;
    private byte[] uploadPackage;
    private int uploadOffset;
    private int uploadChunkLength;
    private int uploadState = UPLOAD_IDLE;
    private boolean uploadChunkInFlight;
    private boolean uploadBeginWritten;
    private boolean uploadBeginResponse;
    private int currentMtu = 23;
    private boolean servicesRequested;

    private final ArrayDeque<Integer> titleQueue = new ArrayDeque<>();
    private int titleSlot = -1;
    private int titleTotal;
    private int titleOffset;
    private ByteArrayOutputStream titleBytes;
    private boolean autoRefreshStarted;
    private int connectRefreshStep;

    private ImageView screenPreviewView;
    private CheckBox screenDitherView;
    private Bitmap pendingScreenSource;
    private byte[] pendingScreenBytes;

    private static final int MEDIA_IDLE = 0;
    private static final int MEDIA_WAIT_BEGIN = 1;
    private static final int MEDIA_SENDING = 2;
    private static final int MEDIA_WAIT_END = 3;

    private int mediaState = MEDIA_IDLE;
    private byte[] mediaPayload;
    private int mediaOffset;
    private int mediaChunkLength;
    private boolean mediaChunkInFlight;
    private boolean mediaBeginWritten;
    private boolean mediaBeginResponse;

    private static final int OTA_IDLE = 0;
    private static final int OTA_WAIT_BEGIN = 1;
    private static final int OTA_SENDING = 2;
    private static final int OTA_WAIT_END = 3;
    private static final int OTA_WAITING_REBOOT = 4;

    private int otaState = OTA_IDLE;
    private byte[] otaPayload;
    private String otaFileName = "";
    private long otaCrc;
    private int otaOffset;
    private int otaChunkLength;
    private boolean otaChunkInFlight;
    private boolean otaBeginWritten;
    private boolean otaBeginResponse;
    private boolean otaReconnectPending;
    private int otaReconnectAttempts;
    private int otaReconnectGeneration;
    private String deviceFwVersion = "";
    private int otaMaxSize = OTA_MAX_SIZE_DEFAULT;

    private static class ImportedBook {
        String title;
        String uid;
        String imageUrl;
        final List<String[]> words = new ArrayList<>();
    }

    private static class PendingUpload {
        String title;
        int wordCount;
        byte[] data;
    }

    private static class CloudBook {
        String id;
        String uid;
        String title;
        String category;
        String imageUrl;
        int wordCount;
        long sizeBytes;
        String downloadUrl;
    }

    private static class CoverTarget {
        ImageView image;
        TextView fallback;
    }

    private static class AppUpdateInfo {
        int versionCode;
        String versionName;
        long sizeBytes;
        String sha256;
        String notes;
        String downloadUrl;
    }

    private static class FirmwareInfo {
        String version;
        long sizeBytes;
        String sha256;
        String notes;
        String downloadUrl;
    }

    private static class ScanDevice {
        String name;
        String address;
        int rssi;
    }

    private final ScanCallback deviceScanCallback = new ScanCallback() {
        @Override
        public void onScanResult(int callbackType, ScanResult result) {
            ScanRecord record = result.getScanRecord();
            String name = record != null ? record.getDeviceName() : null;
            if (name == null) {
                try {
                    name = result.getDevice().getName();
                } catch (SecurityException ignored) {
                }
            }
            if (name == null || name.trim().isEmpty()) {
                return;
            }
            final String deviceName = name.trim();
            if (!deviceName.toLowerCase(Locale.ROOT).contains("wordcard")) {
                return;
            }
            final String address;
            try {
                address = result.getDevice().getAddress();
            } catch (SecurityException e) {
                return;
            }
            final int rssi = result.getRssi();
            handler.post(() -> onScanDiscovery(deviceName, address, rssi));
        }

        @Override
        public void onScanFailed(int errorCode) {
            handler.post(() -> {
                scanning = false;
                if (radarView != null) {
                    radarView.setScanning(false);
                }
                if (scanStatusText != null) {
                    scanStatusText.setText("扫描失败，请点击“重新搜索”");
                }
                setStatus("扫描失败: " + errorCode);
            });
        }
    };

    private final BluetoothGattCallback gattCallback = new BluetoothGattCallback() {
        @Override
        public void onConnectionStateChange(BluetoothGatt g, int status, int newState) {
            if (g != gatt) {
                return;
            }
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                if (servicesRequested) {
                    appendLog("duplicate connected callback ignored");
                    return;
                }
                setStatus("Connected, discovering services...");
                appendLog("GATT connected, status=" + status);
                currentMtu = 23;
                servicesRequested = true;
                updateOtaSummary(true);
                String address = null;
                String deviceName = null;
                try {
                    address = g.getDevice().getAddress();
                    deviceName = g.getDevice().getName();
                } catch (Exception ignored) {
                }
                connectedDeviceAddress = address;
                if (address != null) {
                    rememberDeviceName(deviceName, address);
                }
                persistDeviceConnection();
                handler.post(MainActivity.this::showConnectedPages);
                try {
                    g.discoverServices();
                } catch (SecurityException e) {
                    appendLog("discoverServices: " + e);
                }
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                boolean otaRebootWait = otaReconnectPending &&
                        (otaState == OTA_WAITING_REBOOT);
                boolean otaRetry = otaReconnectPending && !otaRebootWait;
                if ((otaState != OTA_IDLE) && (otaState != OTA_WAITING_REBOOT)) {
                    appendLog("OTA interrupted by disconnect");
                }
                setStatus("Disconnected, status=" + status);
                appendLog("GATT disconnected, status=" + status);
                closeGatt();
                if (otaRebootWait) {
                    appendLog("device rebooted, scheduling reconnect");
                    setStatus("设备已重启，正在重新连接...");
                    updateOtaProgressDialog(100, "设备已重启，正在重新连接...");
                    otaReconnectAttempts = 0;
                    scheduleOtaReconnect(2000);
                } else if (otaRetry) {
                    otaReconnectAttempts++;
                    if (otaReconnectAttempts >= 3) {
                        appendLog("OTA reconnect failed after retries");
                        cancelOtaReconnect();
                        hideOtaProgressDialog();
                        setStatus("自动重连失败，请重新搜索设备");
                        showScanningPageAndStart();
                    } else {
                        appendLog("OTA reconnect failed, retry "
                                + otaReconnectAttempts);
                        setStatus("重新连接失败，正在重试...");
                        updateOtaProgressDialog(100, "设备已重启，正在重新连接（重试 "
                                + otaReconnectAttempts + "）...");
                        scheduleOtaReconnect(2500);
                    }
                } else {
                    appendLog("device disconnected, starting scan");
                    hideOtaProgressDialog();
                    setStatus("设备已断开，正在重新搜索...");
                    showScanningPageAndStart();
                }
            }
        }

        @Override
        public void onMtuChanged(BluetoothGatt g, int mtu, int status) {
            if (g != gatt) {
                return;
            }
            currentMtu = (status == BluetoothGatt.GATT_SUCCESS) ? mtu : 23;
            appendLog("MTU=" + mtu + " status=" + status);
        }

        @Override
        public void onServicesDiscovered(BluetoothGatt g, int status) {
            if (g != gatt) {
                return;
            }
            servicesRequested = true;
            if (status != BluetoothGatt.GATT_SUCCESS) {
                setStatus("Service discovery failed: " + status);
                if (otaReconnectPending) {
                    onOtaReconnectFailed("service discovery status=" + status);
                }
                return;
            }
            BluetoothGattService service = g.getService(SERVICE_UUID);
            if (service == null) {
                setStatus("WordCard service not found");
                appendLog("service missing: " + SERVICE_UUID);
                if (otaReconnectPending) {
                    onOtaReconnectFailed("service missing");
                }
                return;
            }
            cmdChar = service.getCharacteristic(CMD_UUID);
            rspChar = service.getCharacteristic(RSP_UUID);
            progressChar = service.getCharacteristic(PROGRESS_UUID);
            infoChar = service.getCharacteristic(INFO_UUID);
            dataChar = service.getCharacteristic(DATA_UUID);
            appendLog("service found, chars=" + service.getCharacteristics().size());
            BluetoothGattService batteryService = g.getService(BATTERY_SERVICE_UUID);
            batteryChar = (batteryService != null)
                    ? batteryService.getCharacteristic(BATTERY_LEVEL_UUID) : null;
            appendLog("battery service=" + (batteryService != null)
                    + " level char=" + (batteryChar != null));
            if ((cmdChar == null) || (rspChar == null) || (progressChar == null) ||
                    (infoChar == null) || (dataChar == null)) {
                setStatus("Missing characteristic");
                if (otaReconnectPending) {
                    onOtaReconnectFailed("missing characteristic");
                }
                return;
            }
            appendLog("data props=0x" + Integer.toHexString(dataChar.getProperties())
                    + " cmd props=0x" + Integer.toHexString(cmdChar.getProperties()));
            try {
                g.requestConnectionPriority(BluetoothGatt.CONNECTION_PRIORITY_HIGH);
            } catch (SecurityException e) {
                appendLog("requestConnectionPriority: " + e);
            }
            setStatus("Enabling notifications...");
            descriptorQueue.clear();
            descriptorQueue.add(rspChar);
            descriptorQueue.add(progressChar);
            writeNextDescriptor();
        }

        @Override
        public void onDescriptorWrite(BluetoothGatt g, BluetoothGattDescriptor descriptor, int status) {
            if (g != gatt) {
                return;
            }
            appendLog("descriptor write status=" + status);
            if (status == BluetoothGatt.GATT_SUCCESS) {
                writeNextDescriptor();
            } else if (otaReconnectPending) {
                onOtaReconnectFailed("descriptor write status=" + status);
            }
        }

        @Override
        public void onCharacteristicChanged(BluetoothGatt g, BluetoothGattCharacteristic ch, byte[] value) {
            if (g != gatt) {
                return;
            }
            appendLog("notify " + shortUuid(ch.getUuid()) + ": " + hex(value));
            if (RSP_UUID.equals(ch.getUuid())) {
                handleResponse(value);
            } else if (PROGRESS_UUID.equals(ch.getUuid())) {
                handleProgress(value);
            }
        }

        @Override
        @SuppressWarnings("deprecation")
        public void onCharacteristicChanged(BluetoothGatt g, BluetoothGattCharacteristic ch) {
            onCharacteristicChanged(g, ch, ch.getValue());
        }

        @Override
        public void onCharacteristicRead(BluetoothGatt g, BluetoothGattCharacteristic ch, byte[] value, int status) {
            if (g != gatt) {
                return;
            }
            appendLog("read " + shortUuid(ch.getUuid()) + " status=" + status + ": " + hex(value));
            if (BATTERY_LEVEL_UUID.equals(ch.getUuid())) {
                handleBatteryLevel(value, status);
            } else if (INFO_UUID.equals(ch.getUuid())) {
                finishBleAction(BLE_ACTION_READ_INFO);
            } else if (PROGRESS_UUID.equals(ch.getUuid())) {
                finishBleAction(BLE_ACTION_READ_PROGRESS);
            }
        }

        @Override
        @SuppressWarnings("deprecation")
        public void onCharacteristicRead(BluetoothGatt g, BluetoothGattCharacteristic ch, int status) {
            onCharacteristicRead(g, ch, ch.getValue(), status);
        }

        @Override
        public void onCharacteristicWrite(BluetoothGatt g, BluetoothGattCharacteristic ch, int status) {
            if (g != gatt) {
                return;
            }
            appendLog("write " + shortUuid(ch.getUuid()) + " status=" + status);
            if (DATA_UUID.equals(ch.getUuid())) {
                if ((otaState == OTA_SENDING) && otaChunkInFlight) {
                    handleOtaDataWrite(status);
                } else if ((mediaState == MEDIA_SENDING) && mediaChunkInFlight) {
                    handleMediaDataWrite(status);
                } else {
                    handleDataWrite(status);
                }
                handler.postDelayed(MainActivity.this::pumpCommandQueue, 10);
            } else if (CMD_UUID.equals(ch.getUuid())) {
                commandWriteInFlight = false;
                if (otaState == OTA_WAIT_BEGIN) {
                    if (status == BluetoothGatt.GATT_SUCCESS) {
                        otaBeginWritten = true;
                        if (otaBeginResponse) {
                            otaState = OTA_SENDING;
                            handler.postDelayed(MainActivity.this::sendNextOtaChunk, 30);
                        }
                    } else {
                        failOta("begin write status=" + status);
                    }
                }
                if (uploadState == UPLOAD_WAIT_BEGIN) {
                    if (status == BluetoothGatt.GATT_SUCCESS) {
                        uploadBeginWritten = true;
                        if (uploadBeginResponse) {
                            uploadState = UPLOAD_SENDING;
                            handler.postDelayed(MainActivity.this::sendNextUploadChunk, 30);
                        }
                    } else {
                        abortUpload("begin write status=" + status);
                    }
                }
                if (mediaState == MEDIA_WAIT_BEGIN) {
                    if (status == BluetoothGatt.GATT_SUCCESS) {
                        mediaBeginWritten = true;
                        if (mediaBeginResponse) {
                            mediaState = MEDIA_SENDING;
                            handler.postDelayed(MainActivity.this::sendNextMediaChunk, 30);
                        }
                    } else {
                        failMedia("begin write status=" + status);
                    }
                }
                handler.postDelayed(MainActivity.this::pumpCommandQueue, 20);
            }
        }
    };

    private void writeNextDescriptor() {
        BluetoothGattCharacteristic ch = descriptorQueue.poll();
        if (ch == null) {
            setStatus("Ready: notifications enabled");
            appendLog("READY");
            if (otaReconnectPending) {
                appendLog("OTA reconnect complete");
                cancelOtaReconnect();
                hideOtaProgressDialog();
                setStatus("固件升级完成，设备已重新连接");
            }
            if (gatt != null) {
                try {
                    boolean requested = gatt.requestMtu(247);
                    appendLog("requestMtu(247)=" + requested);
                } catch (SecurityException e) {
                    appendLog("requestMtu: " + e);
                }
            }
            if (batteryChar != null) {
                batteryLevel = -1;
                batteryReadAttempts = 0;
                updateBatteryDisplay();
                handler.postDelayed(this::readBatteryLevel, 350);
                handler.postDelayed(this::startAutoRefresh, 650);
            } else {
                handler.postDelayed(this::startAutoRefresh, 300);
            }
            return;
        }
        if (gatt == null) {
            return;
        }
        try {
            gatt.setCharacteristicNotification(ch, true);
        } catch (SecurityException e) {
            appendLog("setCharacteristicNotification: " + e);
            if (otaReconnectPending) {
                onOtaReconnectFailed("set notification failed");
            }
            return;
        }
        BluetoothGattDescriptor cccd = ch.getDescriptor(CCCD_UUID);
        if (cccd == null) {
            appendLog("CCCD missing for " + shortUuid(ch.getUuid()));
            writeNextDescriptor();
            return;
        }
        cccd.setValue(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE);
        try {
            if (!gatt.writeDescriptor(cccd)) {
                appendLog("writeDescriptor returned false");
            }
        } catch (SecurityException e) {
            appendLog("writeDescriptor: " + e);
        }
    }

    private void startAutoRefresh() {
        if (autoRefreshStarted || (gatt == null) || (cmdChar == null) ||
                isTransferBusy()) {
            return;
        }
        autoRefreshStarted = true;
        connectRefreshStep = 1;
        writeCommand(new byte[]{0x02});
    }

    private void readBatteryLevel() {
        if ((gatt == null) || (batteryChar == null)) {
            return;
        }
        batteryReadAttempts++;
        try {
            boolean requested = gatt.readCharacteristic(batteryChar);
            appendLog("read battery attempt " + batteryReadAttempts
                    + " requested=" + requested);
            if (!requested) {
                scheduleBatteryRetry();
            }
        } catch (SecurityException e) {
            appendLog("read battery: " + e);
            scheduleBatteryRetry();
        }
    }

    private void scheduleBatteryRetry() {
        if ((gatt != null) && (batteryChar != null) &&
                (batteryLevel < 0) && (batteryReadAttempts < 5)) {
            handler.postDelayed(this::readBatteryLevel, 800);
        }
    }

    private void handleBatteryLevel(byte[] value, int status) {
        if ((status == BluetoothGatt.GATT_SUCCESS) && (value != null) &&
                (value.length >= 1)) {
            int level = value[0] & 0xFF;
            if (level <= 100) {
                batteryLevel = level;
                updateBatteryDisplay();
                appendLog("battery level " + level + "%");
                return;
            }
        }
        appendLog("battery read failed status=" + status);
        scheduleBatteryRetry();
    }

    private void updateBatteryDisplay() {
        runOnUiThread(() -> {
            if (batteryPercentView != null) {
                batteryPercentView.setText((batteryLevel >= 0)
                        ? (batteryLevel + "%") : "--%");
            }
            if (batteryIconView != null) {
                batteryIconView.setLevel(Math.max(0, batteryLevel));
            }
        });
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        buildUi();
        if (cloudUrlView != null) {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            cloudUrlView.setText(prefs.getString(PREF_CLOUD_BASE_URL,
                    DEFAULT_CLOUD_BASE_URL));
        }
        appendLog("app version " + APP_VERSION);

        BluetoothManager manager = (BluetoothManager) getSystemService(Context.BLUETOOTH_SERVICE);
        adapter = manager != null ? manager.getAdapter() : null;

        if (!hasPermissions()) {
            pendingStartScan = true;
            requestPermissions(requiredPermissions(), REQ_PERMISSIONS);
        } else {
            setStatus("准备搜索设备...");
            handler.post(this::showScanningPageAndStart);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (pendingAppUpdateDownload) {
            if (canInstallPackages()) {
                pendingAppUpdateDownload = false;
                downloadAndInstallAppUpdate();
            }
        } else if ((pendingInstallUri != null) && canInstallPackages()) {
            Uri uri = pendingInstallUri;
            pendingInstallUri = null;
            launchApkInstall(uri);
        }
    }

    @Override
    protected void onDestroy() {
        cancelOtaReconnect();
        if (downloadReceiverRegistered && (downloadReceiver != null)) {
            try {
                unregisterReceiver(downloadReceiver);
            } catch (Exception ignored) {
            }
            downloadReceiverRegistered = false;
        }
        cloudExecutor.shutdownNow();
        coverExecutor.shutdownNow();
        handler.removeCallbacksAndMessages(null);
        stopScan();
        closeGatt();
        super.onDestroy();
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void buildUi() {
        FrameLayout rootScreen = new FrameLayout(this);
        rootScreen.setBackgroundColor(COLOR_BG);
        setContentView(rootScreen);

        // Main container
        LinearLayout mainScreen = new LinearLayout(this);
        mainScreen.setOrientation(LinearLayout.VERTICAL);
        mainScreen.setBackgroundColor(COLOR_BG);
        rootScreen.addView(mainScreen, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        // Top brand bar: hamburger menu + WordCard logo
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setBackgroundColor(COLOR_CARD);
        header.setPadding(dp(8), dp(6), dp(12), dp(6));
        header.setElevation(dp(1));
        mainScreen.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(titleRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        ImageView menuButton = new ImageView(this);
        menuButton.setImageResource(R.drawable.ic_menu);
        menuButton.setColorFilter(COLOR_TEXT);
        menuButton.setPadding(dp(10), dp(10), dp(10), dp(10));
        menuButton.setBackground(roundedBackground(0x00000000, 12f, 0));
        menuButton.setOnClickListener(v -> openDrawer());
        addPressScale(menuButton);
        titleRow.addView(menuButton, new LinearLayout.LayoutParams(dp(44), dp(44)));

        TextView brandTitle = new TextView(this);
        brandTitle.setText("WordCard");
        brandTitle.setTextSize(24);
        brandTitle.setTypeface(Typeface.DEFAULT_BOLD);
        brandTitle.setTextColor(COLOR_TEXT);
        LinearLayout.LayoutParams brandLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        brandLp.leftMargin = dp(4);
        titleRow.addView(brandTitle, brandLp);

        statusView = new TextView(this);
        statusView.setText("Starting...");
        statusView.setTextSize(11);
        statusView.setTextColor(COLOR_MUTED);
        statusView.setPadding(dp(12), dp(2), dp(8), dp(4));
        statusView.setSingleLine(true);
        statusView.setEllipsize(android.text.TextUtils.TruncateAt.END);
        header.addView(statusView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        // Content area: scanning / found / connected pages
        FrameLayout contentArea = new FrameLayout(this);
        mainScreen.addView(contentArea, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // -------- Scanning page --------
        scanPage = new LinearLayout(this);
        scanPage.setOrientation(LinearLayout.VERTICAL);
        scanPage.setGravity(Gravity.CENTER_HORIZONTAL);
        scanPage.setBackgroundColor(COLOR_CARD);
        scanPage.setPadding(dp(24), dp(12), dp(24), dp(24));
        contentArea.addView(scanPage, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        View scanTopSpacer = new View(this);
        scanPage.addView(scanTopSpacer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        radarView = new ScanRadarView(this);
        LinearLayout.LayoutParams radarLp = new LinearLayout.LayoutParams(
                dp(156), dp(156));
        radarLp.topMargin = dp(20);
        scanPage.addView(radarView, radarLp);

        scanStatusText = new TextView(this);
        scanStatusText.setText("正在搜索附近的 WordCard 设备…");
        scanStatusText.setTextSize(15);
        scanStatusText.setTextColor(COLOR_TEXT);
        scanStatusText.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams scanTextLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        scanTextLp.topMargin = dp(24);
        scanPage.addView(scanStatusText, scanTextLp);

        scanPageHint = new TextView(this);
        scanPageHint.setText("请确保设备已开机并靠近手机");
        scanPageHint.setTextSize(12);
        scanPageHint.setTextColor(COLOR_MUTED);
        scanPageHint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams scanHintLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        scanHintLp.topMargin = dp(8);
        scanPage.addView(scanPageHint, scanHintLp);

        LoadingButton scanRetryButton = createButton("重新搜索", BUTTON_SECONDARY,
                v -> showScanningPageAndStart());
        LinearLayout.LayoutParams scanRetryLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        scanRetryLp.topMargin = dp(20);
        scanPage.addView(scanRetryButton, scanRetryLp);

        View scanBottomSpacer = new View(this);
        scanPage.addView(scanBottomSpacer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // -------- Found device confirmation page --------
        foundPage = new LinearLayout(this);
        foundPage.setOrientation(LinearLayout.VERTICAL);
        foundPage.setGravity(Gravity.CENTER_HORIZONTAL);
        foundPage.setBackgroundColor(COLOR_CARD);
        foundPage.setPadding(dp(28), dp(20), dp(28), dp(28));
        foundPage.setVisibility(View.GONE);
        contentArea.addView(foundPage, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        View foundTopSpacer = new View(this);
        foundPage.addView(foundTopSpacer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 0.7f));

        foundHeroImage = new ImageView(this);
        foundHeroImage.setImageResource(R.drawable.ic_device_demo);
        foundHeroImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
        foundPage.addView(foundHeroImage, new LinearLayout.LayoutParams(
                dp(210), dp(210)));

        foundNameView = new TextView(this);
        foundNameView.setText(DEVICE_NAME);
        foundNameView.setTextSize(23);
        foundNameView.setTypeface(Typeface.DEFAULT_BOLD);
        foundNameView.setTextColor(COLOR_TEXT);
        foundNameView.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams foundNameLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        foundNameLp.topMargin = dp(18);
        foundPage.addView(foundNameView, foundNameLp);

        foundAddressView = new TextView(this);
        foundAddressView.setText("BLE: --");
        foundAddressView.setTextSize(12);
        foundAddressView.setTextColor(COLOR_MUTED);
        foundAddressView.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams foundAddrLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        foundAddrLp.topMargin = dp(6);
        foundPage.addView(foundAddressView, foundAddrLp);

        foundStatusText = new TextView(this);
        foundStatusText.setText("发现设备，是否连接？");
        foundStatusText.setTextSize(13);
        foundStatusText.setTextColor(COLOR_MUTED);
        foundStatusText.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams foundStatusLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        foundStatusLp.topMargin = dp(16);
        foundPage.addView(foundStatusText, foundStatusLp);

        foundConnectButton = createButton("连接", BUTTON_PRIMARY,
                v -> connectFoundDevice());
        foundConnectButton.setTextSize(15);
        LinearLayout.LayoutParams foundConnectLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(50));
        foundConnectLp.topMargin = dp(26);
        foundPage.addView(foundConnectButton, foundConnectLp);

        LoadingButton foundRescanButton = createButton("重新搜索", BUTTON_SECONDARY,
                v -> restartScanFromFound());
        foundRescanButton.setTextSize(15);
        LinearLayout.LayoutParams foundRescanLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(50));
        foundRescanLp.topMargin = dp(10);
        foundPage.addView(foundRescanButton, foundRescanLp);

        View foundBottomSpacer = new View(this);
        foundPage.addView(foundBottomSpacer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // -------- Connected pages (horizontal swipe) --------
        connectedContainer = new LinearLayout(this);
        connectedContainer.setOrientation(LinearLayout.VERTICAL);
        connectedContainer.setBackgroundColor(COLOR_BG);
        connectedContainer.setVisibility(View.GONE);
        contentArea.addView(connectedContainer, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        connectedPager = new SwipePager(this);
        connectedContainer.addView(connectedPager, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Page 0: device home (overview + OTA)
        LinearLayout devicePageRoot = createConnectedPage(connectedPager);
        {
            FrameLayout pageHeader = new FrameLayout(this);
            LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(44));
            devicePageRoot.addView(pageHeader, headerLp);

            LinearLayout batteryBox = new LinearLayout(this);
            batteryBox.setOrientation(LinearLayout.HORIZONTAL);
            batteryBox.setGravity(Gravity.CENTER_VERTICAL);
            batteryBox.setContentDescription("设备电量");
            batteryIconView = new BatteryIconView(this);
            batteryBox.addView(batteryIconView, new LinearLayout.LayoutParams(
                    dp(28), dp(14)));
            batteryPercentView = new TextView(this);
            batteryPercentView.setText("--%");
            batteryPercentView.setTextSize(12);
            batteryPercentView.setTypeface(Typeface.DEFAULT_BOLD);
            batteryPercentView.setTextColor(COLOR_TEXT);
            LinearLayout.LayoutParams batteryTextLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            batteryTextLp.leftMargin = dp(4);
            batteryBox.addView(batteryPercentView, batteryTextLp);
            FrameLayout.LayoutParams batteryLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            batteryLp.gravity = Gravity.START | Gravity.CENTER_VERTICAL;
            pageHeader.addView(batteryBox, batteryLp);

            deviceTitleView = new TextView(this);
            deviceTitleView.setText("我的设备");
            deviceTitleView.setTextSize(20);
            deviceTitleView.setTypeface(Typeface.create(Typeface.DEFAULT,
                    Typeface.BOLD_ITALIC));
            deviceTitleView.setTextColor(COLOR_TEXT);
            deviceTitleView.setGravity(Gravity.CENTER);
            deviceTitleView.setPadding(dp(86), 0, dp(86), 0);
            FrameLayout.LayoutParams titleLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            titleLp.gravity = Gravity.CENTER;
            pageHeader.addView(deviceTitleView, titleLp);

            LoadingButton guideButton = createButton("使用说明", BUTTON_SOFT,
                    v -> showUsageGuideOverlay());
            guideButton.setTextSize(12);
            guideButton.setMinHeight(dp(36));
            guideButton.setMinimumHeight(dp(36));
            guideButton.setPadding(dp(10), dp(5), dp(10), dp(5));
            guideButton.setCornerRadius(18f);
            FrameLayout.LayoutParams guideLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            guideLp.gravity = Gravity.END | Gravity.CENTER_VERTICAL;
            pageHeader.addView(guideButton, guideLp);

            ImageView hero = new ImageView(this);
            hero.setImageResource(R.drawable.ic_device_demo);
            hero.setScaleType(ImageView.ScaleType.FIT_CENTER);
            LinearLayout.LayoutParams heroLp = new LinearLayout.LayoutParams(
                    dp(200), dp(200));
            heroLp.gravity = Gravity.CENTER_HORIZONTAL;
            heroLp.topMargin = dp(8);
            heroLp.bottomMargin = dp(4);
            devicePageRoot.addView(hero, heroLp);

            connectedAddressView = new TextView(this);
            connectedAddressView.setText("BLE: --");
            connectedAddressView.setTextSize(12);
            connectedAddressView.setTextColor(COLOR_MUTED);
            connectedAddressView.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams addressLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            addressLp.bottomMargin = dp(6);
            devicePageRoot.addView(connectedAddressView, addressLp);

            LinearLayout otaCard = addCard(devicePageRoot);
            addCardTitle(otaCard, "固件升级 (OTA)");
            otaSummaryView = createValueView("设备固件：未连接");
            otaSummaryView.setTextSize(13);
            otaSummaryView.setTextColor(COLOR_TEXT);
            otaCard.addView(otaSummaryView);
            addHint(otaCard, "从云端查询最新固件并升级（最大 160 KB）：先下载到手机本地并校验，"
                    + "再通过 BLE 写入设备备用 Bank，由 Bootloader 校验并重启；"
                    + "失败或断电保留原固件。");
            LinearLayout otaRow = addButtonRow(otaCard);
            otaUpgradeButton = addRowButton(otaRow, "查询固件升级",
                    BUTTON_PRIMARY, v -> queryFirmwareUpgrade());
            readFwButton = addRowButton(otaRow, "读取固件版本",
                    BUTTON_SECONDARY, v -> readFirmwareVersion());
        }

        // Page 1: cloud wordbooks by category (pull down to refresh)
        LinearLayout booksPageRoot = createRefreshableConnectedPage(connectedPager);
        {
            LinearLayout cloudHeader = new LinearLayout(this);
            cloudHeader.setOrientation(LinearLayout.HORIZONTAL);
            cloudHeader.setGravity(Gravity.CENTER_VERTICAL);
            booksPageRoot.addView(cloudHeader, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            TextView cloudPageTitle = new TextView(this);
            cloudPageTitle.setText("云端词书");
            cloudPageTitle.setTextSize(20);
            cloudPageTitle.setTypeface(Typeface.DEFAULT_BOLD);
            cloudPageTitle.setTextColor(COLOR_TEXT);
            cloudHeader.addView(cloudPageTitle, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            LoadingButton deviceBooksButton = createButton("设备词书",
                    BUTTON_SECONDARY, v -> showDeviceBooksOverlay());
            deviceBooksButton.setTextSize(12);
            deviceBooksButton.setMinHeight(dp(38));
            deviceBooksButton.setMinimumHeight(dp(38));
            deviceBooksButton.setPadding(dp(12), dp(6), dp(12), dp(6));
            cloudHeader.addView(deviceBooksButton, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            cloudSummaryView = createValueView("正在获取云端词书列表...");
            cloudSummaryView.setTextSize(12);
            cloudSummaryView.setTextColor(COLOR_MUTED);
            LinearLayout.LayoutParams cloudSummaryLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            cloudSummaryLp.topMargin = dp(2);
            cloudSummaryLp.bottomMargin = dp(8);
            booksPageRoot.addView(cloudSummaryView, cloudSummaryLp);

            cloudCategoryContainer = new LinearLayout(this);
            cloudCategoryContainer.setOrientation(LinearLayout.VERTICAL);
            booksPageRoot.addView(cloudCategoryContainer, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        // Page 2: screensaver
        LinearLayout saverPageRoot = createConnectedPage(connectedPager);
        {
            addPageTitle(saverPageRoot, "屏保");

            enterScreensaverButton = createButton("进入屏保", BUTTON_SOFT,
                    v -> enterScreensaver());
            enterScreensaverButton.setTextSize(15);
            enterScreensaverButton.setMinHeight(dp(46));
            enterScreensaverButton.setMinimumHeight(dp(46));
            enterScreensaverButton.setPadding(dp(14), dp(8), dp(14), dp(8));
            enterScreensaverButton.setCornerRadius(14f);
            LinearLayout.LayoutParams enterLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            enterLp.bottomMargin = dp(12);
            saverPageRoot.addView(enterScreensaverButton, enterLp);

            LinearLayout card = addCard(saverPageRoot);
            addCardTitle(card, "自动屏保");
            LinearLayout saverRow = new LinearLayout(this);
            saverRow.setOrientation(LinearLayout.HORIZONTAL);
            saverRow.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams saverRowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            saverRowLp.topMargin = dp(4);
            card.addView(saverRow, saverRowLp);

            screensaverEnabledView = new CheckBox(this);
            screensaverEnabledView.setText("开启自动屏保");
            screensaverEnabledView.setTextSize(13);
            screensaverEnabledView.setTextColor(COLOR_TEXT);
            screensaverEnabledView.setChecked(true);
            saverRow.addView(screensaverEnabledView);

            screensaverTimeoutView = new EditText(this);
            styleEditText(screensaverTimeoutView, "超时（秒）",
                    InputType.TYPE_CLASS_NUMBER);
            LinearLayout.LayoutParams timeoutParams = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            timeoutParams.leftMargin = dp(8);
            saverRow.addView(screensaverTimeoutView, timeoutParams);

            LinearLayout saverButtons = addButtonRow(card);
            setScreensaverButton = addRowButton(saverButtons, "设置屏保",
                    BUTTON_PRIMARY, v -> writeScreensaverConfig(setScreensaverButton));
            readScreensaverButton = addRowButton(saverButtons, "读取屏保配置",
                    BUTTON_SECONDARY, v -> readScreensaverConfig());

            LinearLayout imageCard = addCard(saverPageRoot);
            addCardTitle(imageCard, "自定义屏保图片");
            addHint(imageCard, "152×152 单色，进入屏保时全刷显示；可从相册选择图片，"
                    + "或用涂鸦画板自由绘制/添加文字。");
            screenPreviewView = new ImageView(this);
            screenPreviewView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            screenPreviewView.setBackground(roundedBackground(COLOR_SURFACE, 12f, COLOR_BORDER));
            screenPreviewView.setPadding(dp(8), dp(8), dp(8), dp(8));
            screenPreviewView.setClipToOutline(true);
            screenPreviewView.setVisibility(View.GONE);
            LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
                    dp(172), dp(172));
            previewParams.gravity = Gravity.CENTER_HORIZONTAL;
            previewParams.topMargin = dp(10);
            previewParams.bottomMargin = dp(8);
            imageCard.addView(screenPreviewView, previewParams);

            screenDitherView = new CheckBox(this);
            screenDitherView.setText("抖动处理（照片推荐）");
            screenDitherView.setTextSize(13);
            screenDitherView.setTextColor(COLOR_TEXT);
            screenDitherView.setChecked(true);
            screenDitherView.setOnCheckedChangeListener((buttonView, isChecked) ->
                    updateScreenPreview());
            imageCard.addView(screenDitherView);

            LinearLayout screenButtons1 = addButtonRow(imageCard);
            addRowButton(screenButtons1, "选择图片", BUTTON_SECONDARY,
                    v -> pickScreenImage());
            addRowButton(screenButtons1, "涂鸦画板", BUTTON_SECONDARY,
                    v -> openDrawActivity());

            LinearLayout screenButtons2 = addButtonRow(imageCard);
            uploadScreensaverButton = addRowButton(screenButtons2, "上传屏保",
                    BUTTON_PRIMARY, v -> uploadScreenImage());
            deleteScreenImageButton = addRowButton(screenButtons2, "恢复默认",
                    BUTTON_SECONDARY, v -> deleteScreenImage());
        }

        connectedPager.setOnPageChangeListener(page -> {
            updatePageDots(page);
            if ((page == 1) && !cloudBusy && cloudBooks.isEmpty()) {
                refreshCloudBooks();
            }
        });

        LinearLayout dotsRow = new LinearLayout(this);
        dotsRow.setOrientation(LinearLayout.HORIZONTAL);
        dotsRow.setGravity(Gravity.CENTER);
        dotsRow.setPadding(0, dp(4), 0, dp(10));
        connectedContainer.addView(dotsRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        pageDots = new TextView[3];
        for (int i = 0; i < 3; i++) {
            final int page = i;
            TextView dot = new TextView(this);
            dot.setText("●");
            dot.setTextSize(13);
            dot.setPadding(dp(7), 0, dp(7), 0);
            dot.setOnClickListener(v -> connectedPager.setCurrentPage(page));
            addPressScale(dot);
            dotsRow.addView(dot);
            pageDots[i] = dot;
        }
        updatePageDots(0);
        connectedContainer.setVisibility(View.GONE);

        // Drawer + overlays
        buildDrawerLayer(rootScreen);
        buildAppUpdateOverlay(rootScreen);
        buildDebugOverlay(rootScreen);
        buildDeviceBooksOverlay(rootScreen);
        buildUsageGuideOverlay(rootScreen);
        buildCloudBookDialogOverlay(rootScreen);
        buildOtaProgressOverlay(rootScreen);
    }

    private LinearLayout createConnectedPage(SwipePager pager) {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(12), dp(16), dp(18));
        scroll.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        pager.addView(scroll);
        return root;
    }

    private LinearLayout createRefreshableConnectedPage(SwipePager pager) {
        cloudPullRefresh = new PullRefreshLayout(this);
        cloudPullRefresh.setOnRefreshListener(this::refreshCloudBooks);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(12), dp(16), dp(18));
        scroll.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        cloudPullRefresh.addView(scroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        cloudPullRefresh.setScrollView(scroll);
        pager.addView(cloudPullRefresh);
        return root;
    }

    private void addPageTitle(LinearLayout parent, String text) {
        TextView title = new TextView(this);
        title.setText(text);
        title.setTextSize(20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(COLOR_TEXT);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(2);
        lp.bottomMargin = dp(12);
        parent.addView(title, lp);
    }

    private void updatePageDots(int page) {
        if (pageDots == null) {
            return;
        }
        for (int i = 0; i < pageDots.length; i++) {
            if (pageDots[i] != null) {
                pageDots[i].setTextColor(i == page ? COLOR_TEXT : 0xFFD1D5DB);
            }
        }
    }

    private void buildDrawerLayer(FrameLayout rootScreen) {
        drawerLayer = new FrameLayout(this);
        drawerLayer.setVisibility(View.GONE);
        rootScreen.addView(drawerLayer, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        drawerScrim = new View(this);
        drawerScrim.setBackgroundColor(0x99000000);
        drawerScrim.setOnClickListener(v -> closeDrawer());
        drawerLayer.addView(drawerScrim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        drawerPanel = new LinearLayout(this);
        drawerPanel.setOrientation(LinearLayout.VERTICAL);
        drawerPanel.setBackgroundColor(COLOR_CARD);
        drawerPanel.setClickable(true);
        drawerPanel.setElevation(dp(8));
        int panelWidth = Math.min(dp(320),
                getResources().getDisplayMetrics().widthPixels - dp(56));
        FrameLayout.LayoutParams panelLp = new FrameLayout.LayoutParams(
                panelWidth, ViewGroup.LayoutParams.MATCH_PARENT);
        drawerLayer.addView(drawerPanel, panelLp);

        TextView drawerTitle = new TextView(this);
        drawerTitle.setText("WordCard");
        drawerTitle.setTextSize(25);
        drawerTitle.setTypeface(Typeface.DEFAULT_BOLD);
        drawerTitle.setTextColor(COLOR_TEXT);
        drawerTitle.setPadding(dp(20), dp(30), dp(20), dp(2));
        drawerPanel.addView(drawerTitle);

        TextView drawerSubtitle = new TextView(this);
        drawerSubtitle.setText("智能单词卡 · v" + APP_VERSION);
        drawerSubtitle.setTextSize(12);
        drawerSubtitle.setTextColor(COLOR_MUTED);
        drawerSubtitle.setPadding(dp(20), 0, dp(20), dp(16));
        drawerPanel.addView(drawerSubtitle);

        View divider = new View(this);
        divider.setBackgroundColor(COLOR_BORDER);
        LinearLayout.LayoutParams dividerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(0.5f)));
        dividerLp.leftMargin = dp(16);
        dividerLp.rightMargin = dp(16);
        drawerPanel.addView(divider, dividerLp);

        addDrawerItem(drawerPanel, R.drawable.ic_download, "APP 更新",
                "当前版本 v" + APP_VERSION + " · 检查并下载新版本",
                v -> {
                    closeDrawer();
                    showAppUpdateOverlay();
                });

        addDrawerItem(drawerPanel, R.drawable.ic_search, "重新搜索设备",
                "断开当前连接并扫描附近设备",
                v -> {
                    closeDrawer();
                    rescanFromMenu();
                });

        addDrawerItem(drawerPanel, R.drawable.ic_tune, "调试与日志",
                "高级控制与运行日志",
                v -> {
                    closeDrawer();
                    showDebugOverlay();
                });

        View spacer = new View(this);
        drawerPanel.addView(spacer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView footer = new TextView(this);
        footer.setText("设备数据保存在手机本地\n按 BLE 地址区分");
        footer.setTextSize(11);
        footer.setTextColor(COLOR_MUTED);
        footer.setLineSpacing(0f, 1.25f);
        footer.setPadding(dp(20), dp(12), dp(20), dp(24));
        drawerPanel.addView(footer);
    }

    private void addDrawerItem(LinearLayout parent, int iconRes, String title,
                               String subtitle, View.OnClickListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(20), dp(14), dp(20), dp(14));
        row.setClickable(true);
        row.setBackground(roundedBackground(0x00000000, 0f, 0));
        row.setOnClickListener(listener);
        addPressScale(row);
        parent.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        ImageView icon = new ImageView(this);
        icon.setImageResource(iconRes);
        icon.setColorFilter(COLOR_TEXT);
        row.addView(icon, new LinearLayout.LayoutParams(dp(24), dp(24)));

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textLp.leftMargin = dp(16);
        row.addView(textCol, textLp);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(15);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(COLOR_TEXT);
        textCol.addView(titleView);

        TextView subtitleView = new TextView(this);
        subtitleView.setText(subtitle);
        subtitleView.setTextSize(11);
        subtitleView.setTextColor(COLOR_MUTED);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = dp(2);
        textCol.addView(subtitleView, subLp);
    }

    private void addOverlayHeader(LinearLayout parent, String title) {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setBackgroundColor(COLOR_CARD);
        header.setPadding(dp(8), dp(6), dp(16), dp(6));
        header.setElevation(dp(1));
        parent.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        ImageView back = new ImageView(this);
        back.setImageResource(R.drawable.ic_back);
        back.setColorFilter(COLOR_TEXT);
        back.setPadding(dp(10), dp(10), dp(10), dp(10));
        back.setOnClickListener(v -> hideOverlays());
        addPressScale(back);
        header.addView(back, new LinearLayout.LayoutParams(dp(44), dp(44)));

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(19);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(COLOR_TEXT);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleLp.leftMargin = dp(4);
        header.addView(titleView, titleLp);
    }

    private void buildAppUpdateOverlay(FrameLayout rootScreen) {
        appUpdateOverlay = new LinearLayout(this);
        appUpdateOverlay.setOrientation(LinearLayout.VERTICAL);
        appUpdateOverlay.setBackgroundColor(COLOR_BG);
        appUpdateOverlay.setVisibility(View.GONE);
        rootScreen.addView(appUpdateOverlay, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        addOverlayHeader(appUpdateOverlay, "APP 更新");

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        appUpdateOverlay.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(14), dp(16), dp(18));
        scroll.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout card = addCard(root);
        addCardTitle(card, "APP 更新");
        appUpdateSummaryView = createValueView("当前版本 v" + APP_VERSION
                + " · 尚未检查更新");
        appUpdateSummaryView.setTextSize(13);
        appUpdateSummaryView.setTextColor(COLOR_MUTED);
        card.addView(appUpdateSummaryView);
        addHint(card, "从云端地址的 /api/app/latest 检查版本并下载 APK；"
                + "首次安装需要允许“安装未知应用”。");
        LinearLayout row = addButtonRow(card);
        addRowButton(row, "检查 APP 更新", BUTTON_PRIMARY,
                v -> checkAppUpdate());
        addRowButton(row, "下载并安装", BUTTON_SECONDARY,
                v -> downloadAndInstallAppUpdate());
        addHint(root, "云端地址可在抽屉“调试与日志”中修改。");
    }

    private void buildDebugOverlay(FrameLayout rootScreen) {
        debugOverlay = new LinearLayout(this);
        debugOverlay.setOrientation(LinearLayout.VERTICAL);
        debugOverlay.setBackgroundColor(COLOR_BG);
        debugOverlay.setVisibility(View.GONE);
        rootScreen.addView(debugOverlay, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        addOverlayHeader(debugOverlay, "调试与日志");

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        debugOverlay.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(14), dp(16), dp(18));
        scroll.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout serverCard = addCard(root);
        addCardTitle(serverCard, "云端服务器地址");
        cloudUrlView = new EditText(this);
        styleEditText(cloudUrlView, "云端地址，例如 http://112.74.97.147:8000/wordcard",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        LinearLayout.LayoutParams serverUrlLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        serverUrlLp.topMargin = dp(6);
        serverCard.addView(cloudUrlView, serverUrlLp);
        LinearLayout serverRow = addButtonRow(serverCard);
        addRowButton(serverRow, "保存云端地址", BUTTON_PRIMARY,
                v -> saveCloudUrlOnly());
        addHint(serverCard, "用于词书云下载和 APP 更新检查；修改后点击保存即可生效。");

        LinearLayout controlCard = addCard(root);
        addCardTitle(controlCard, "高级控制");
        LinearLayout readRow = addButtonRow(controlCard);
        readInfoButton = addRowButton(readRow, "读取 Info", BUTTON_SECONDARY,
                v -> readCharacteristic(infoChar, readInfoButton,
                        BLE_ACTION_READ_INFO));
        readProgressButton = addRowButton(readRow, "读取状态", BUTTON_SECONDARY,
                v -> readCharacteristic(progressChar, readProgressButton,
                        BLE_ACTION_READ_PROGRESS));

        LinearLayout logCard = addCard(root);
        addCardTitle(logCard, "运行日志");
        logScrollView = new ScrollView(this);
        logScrollView.setBackground(roundedBackground(COLOR_SURFACE, 8f, COLOR_BORDER));
        logView = new TextView(this);
        logView.setTextSize(10);
        logView.setTypeface(Typeface.MONOSPACE);
        logView.setTextColor(COLOR_TEXT);
        logView.setTextIsSelectable(true);
        logView.setPadding(dp(10), dp(8), dp(10), dp(8));
        logScrollView.addView(logView, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        logCard.addView(logScrollView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(300)));

        LinearLayout logButtons = addButtonRow(logCard);
        addRowButton(logButtons, "复制日志", BUTTON_SECONDARY,
                v -> copyLog());
        addRowButton(logButtons, "清空日志", BUTTON_SECONDARY,
                v -> logView.setText(""));
    }

    private void buildCloudBookDialogOverlay(FrameLayout rootScreen) {
        cloudBookDialogOverlay = new FrameLayout(this);
        cloudBookDialogOverlay.setBackgroundColor(0xB3000000);
        cloudBookDialogOverlay.setClickable(true);
        cloudBookDialogOverlay.setFocusable(true);
        cloudBookDialogOverlay.setVisibility(View.GONE);
        cloudBookDialogOverlay.setOnClickListener(v -> {
            /* Modal dialog: taps outside the card are consumed. */
        });
        rootScreen.addView(cloudBookDialogOverlay, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(roundedBackground(COLOR_CARD, 16f, COLOR_BORDER));
        card.setPadding(dp(18), dp(16), dp(18), dp(14));
        card.setElevation(dp(8));
        card.setClickable(true);
        FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.gravity = Gravity.CENTER;
        cardLp.leftMargin = dp(26);
        cardLp.rightMargin = dp(26);
        cloudBookDialogOverlay.addView(card, cardLp);

        cloudBookDialogCoverHolder = new FrameLayout(this);
        card.addView(cloudBookDialogCoverHolder, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(156)));

        cloudBookDialogTitle = new TextView(this);
        cloudBookDialogTitle.setTextSize(18);
        cloudBookDialogTitle.setTypeface(Typeface.DEFAULT_BOLD);
        cloudBookDialogTitle.setTextColor(COLOR_TEXT);
        cloudBookDialogTitle.setGravity(Gravity.CENTER);
        cloudBookDialogTitle.setMaxLines(2);
        cloudBookDialogTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.topMargin = dp(12);
        card.addView(cloudBookDialogTitle, titleLp);

        cloudBookDialogInfo = new TextView(this);
        cloudBookDialogInfo.setTextSize(13);
        cloudBookDialogInfo.setTextColor(COLOR_MUTED);
        cloudBookDialogInfo.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        infoLp.topMargin = dp(6);
        card.addView(cloudBookDialogInfo, infoLp);

        cloudBookDialogStatus = new TextView(this);
        cloudBookDialogStatus.setTextSize(12);
        cloudBookDialogStatus.setTextColor(COLOR_MUTED);
        cloudBookDialogStatus.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        statusLp.topMargin = dp(8);
        card.addView(cloudBookDialogStatus, statusLp);

        cloudBookDialogProgressRow = new LinearLayout(this);
        cloudBookDialogProgressRow.setOrientation(LinearLayout.HORIZONTAL);
        cloudBookDialogProgressRow.setGravity(Gravity.CENTER_VERTICAL);
        cloudBookDialogProgressRow.setVisibility(View.GONE);
        LinearLayout.LayoutParams progressRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        progressRowLp.topMargin = dp(10);
        card.addView(cloudBookDialogProgressRow, progressRowLp);

        cloudBookDialogProgressBar = new ProgressBar(this, null,
                android.R.attr.progressBarStyleHorizontal);
        cloudBookDialogProgressBar.setIndeterminate(false);
        cloudBookDialogProgressBar.setMax(100);
        cloudBookDialogProgressBar.setProgress(0);
        cloudBookDialogProgressBar.setProgressTintList(
                android.content.res.ColorStateList.valueOf(COLOR_PRIMARY));
        cloudBookDialogProgressBar.setProgressBackgroundTintList(
                android.content.res.ColorStateList.valueOf(0xFFE5E7EB));
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                0, dp(8), 1f);
        cloudBookDialogProgressRow.addView(cloudBookDialogProgressBar, barLp);

        cloudBookDialogPercent = new TextView(this);
        cloudBookDialogPercent.setText("0%");
        cloudBookDialogPercent.setTextSize(13);
        cloudBookDialogPercent.setTypeface(Typeface.DEFAULT_BOLD);
        cloudBookDialogPercent.setTextColor(COLOR_PRIMARY);
        cloudBookDialogPercent.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams pctLp = new LinearLayout.LayoutParams(
                dp(52), ViewGroup.LayoutParams.WRAP_CONTENT);
        pctLp.leftMargin = dp(8);
        cloudBookDialogProgressRow.addView(cloudBookDialogPercent, pctLp);

        LinearLayout buttonRow = addButtonRow(card);
        cloudBookDialogDownloadButton = addRowButton(buttonRow, "下载词书",
                BUTTON_PRIMARY, v -> startCloudBookDownloadFromDialog());
        cloudBookDialogBackButton = addRowButton(buttonRow, "返回",
                BUTTON_SECONDARY, v -> closeCloudBookDialog());
    }

    private void buildOtaProgressOverlay(FrameLayout rootScreen) {
        otaProgressOverlay = new FrameLayout(this);
        otaProgressOverlay.setBackgroundColor(0xB3000000);
        otaProgressOverlay.setClickable(true);
        otaProgressOverlay.setFocusable(true);
        otaProgressOverlay.setVisibility(View.GONE);
        otaProgressOverlay.setOnClickListener(v -> {
            /* Consume clicks so underlying controls stay frozen during OTA. */
        });
        rootScreen.addView(otaProgressOverlay, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(roundedBackground(COLOR_CARD, 16f, COLOR_BORDER));
        card.setPadding(dp(20), dp(20), dp(20), dp(18));
        card.setElevation(dp(8));
        FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.gravity = Gravity.CENTER;
        cardLp.leftMargin = dp(28);
        cardLp.rightMargin = dp(28);
        otaProgressOverlay.addView(card, cardLp);

        TextView title = new TextView(this);
        title.setText("固件升级中");
        title.setTextSize(19);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(COLOR_TEXT);
        title.setGravity(Gravity.CENTER);
        card.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        otaProgressStatusView = new TextView(this);
        otaProgressStatusView.setText("正在准备固件升级...");
        otaProgressStatusView.setTextSize(13);
        otaProgressStatusView.setTextColor(COLOR_MUTED);
        otaProgressStatusView.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        statusLp.topMargin = dp(10);
        card.addView(otaProgressStatusView, statusLp);

        otaProgressBar = new ProgressBar(this, null,
                android.R.attr.progressBarStyleHorizontal);
        otaProgressBar.setIndeterminate(false);
        otaProgressBar.setMax(100);
        otaProgressBar.setProgress(0);
        otaProgressBar.setProgressTintList(
                android.content.res.ColorStateList.valueOf(COLOR_PRIMARY));
        otaProgressBar.setProgressBackgroundTintList(
                android.content.res.ColorStateList.valueOf(0xFFE5E7EB));
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(10));
        barLp.topMargin = dp(16);
        card.addView(otaProgressBar, barLp);

        otaProgressPercentView = new TextView(this);
        otaProgressPercentView.setText("0%");
        otaProgressPercentView.setTextSize(26);
        otaProgressPercentView.setTypeface(Typeface.DEFAULT_BOLD);
        otaProgressPercentView.setTextColor(COLOR_PRIMARY);
        otaProgressPercentView.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams percentLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        percentLp.topMargin = dp(10);
        card.addView(otaProgressPercentView, percentLp);

        TextView hint = new TextView(this);
        hint.setText("升级期间请保持手机靠近设备，不要操作其他功能");
        hint.setTextSize(11);
        hint.setTextColor(COLOR_MUTED);
        hint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        hintLp.topMargin = dp(8);
        card.addView(hint, hintLp);
    }

    private int showOtaProgressDialog(String status) {
        otaDialogToken++;
        final int token = otaDialogToken;
        lastOtaProgressPercent = 0;
        otaBasePercent = 0;
        runOnUiThread(() -> {
            if (otaProgressOverlay == null) {
                return;
            }
            otaProgressOverlay.setVisibility(View.VISIBLE);
            otaProgressOverlay.bringToFront();
            otaProgressOverlay.requestFocus();
            if (otaProgressBar != null) {
                otaProgressBar.setProgress(0);
            }
            if (otaProgressPercentView != null) {
                otaProgressPercentView.setText("0%");
            }
            if (otaProgressStatusView != null) {
                otaProgressStatusView.setText(status);
            }
        });
        return token;
    }

    private void updateOtaProgressDialog(int percent, String status) {
        final int clamped = Math.max(0, Math.min(100, percent));
        runOnUiThread(() -> {
            if ((otaProgressOverlay == null) ||
                    (otaProgressOverlay.getVisibility() != View.VISIBLE)) {
                return;
            }
            if (otaProgressBar != null) {
                otaProgressBar.setProgress(clamped);
            }
            if (otaProgressPercentView != null) {
                otaProgressPercentView.setText(clamped + "%");
            }
            if ((status != null) && (otaProgressStatusView != null)) {
                otaProgressStatusView.setText(status);
            }
        });
    }

    private void hideOtaProgressDialog() {
        otaDialogToken++;
        lastOtaProgressPercent = -1;
        otaBasePercent = 0;
        runOnUiThread(() -> {
            if (otaProgressOverlay != null) {
                otaProgressOverlay.setVisibility(View.GONE);
            }
        });
    }

    private void buildUsageGuideOverlay(FrameLayout rootScreen) {
        usageGuideOverlay = new LinearLayout(this);
        usageGuideOverlay.setOrientation(LinearLayout.VERTICAL);
        usageGuideOverlay.setBackgroundColor(COLOR_BG);
        usageGuideOverlay.setVisibility(View.GONE);
        rootScreen.addView(usageGuideOverlay, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        addOverlayHeader(usageGuideOverlay, "使用说明");

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        usageGuideOverlay.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(14), dp(16), dp(18));
        scroll.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        addUsageGuideSection(root, "按键与基本操作",
                "• 设备只有一种浏览模式，不再区分背单词/刷词，也不再记录熟悉度或学习进度。",
                "• 右键（原 ✓ 按键，SW1）；左键（原 × 按键，SW2）。",
                "• 屏幕左上角显示电池电量图标，右上角显示当前词序（如 1/3000）。",
                "• 不支持双击操作；按键指引不在设备屏幕显示，统一在本页面查看。");
        addUsageGuideSection(root, "浏览单词：右键 / 左键",
                "• 屏幕显示“单词 + 音标”时，短按右键或左键：显示当前单词的中文释义。",
                "• 中文释义显示后，短按右键：进入下一个单词并显示“单词 + 音标”。",
                "• 中文释义显示后，短按左键：进入上一个单词并显示“单词 + 音标”。",
                "• 循环浏览：在第一个单词按右键可前进，在最后一个单词按左键可后退，首尾相接循环。");
        addUsageGuideSection(root, "快速前进 / 快速后退",
                "• 单独长按右键约 3 秒：进入快进模式，屏幕中间显示当前浏览位置，例如 400/3000。",
                "• 保持按住右键：位置持续递增，超过最后一个后从 1 继续递增；保持按住左键：位置持续递减，低于第 1 个后从最后一个继续递减。",
                "• 松开按键后，设备立即跳转到屏幕显示的对应位置并显示该单词 + 音标。",
                "• 快进/快退时屏幕中间快速变化的数字只用于定位，真正的浏览进度以松开后实际显示的单词为准。");
        addUsageGuideSection(root, "屏保",
                "• 无操作时间达到设定超时后自动进入屏保；默认 120 秒。",
                "• 同时长按左键 + 右键约 3 秒（两键按下时间差小于 0.3 秒）：立即进入屏保，每次按住只触发一次。",
                "• 屏保状态下按任意键（左键或右键）退出屏保；唤醒按键仅用于退出，不会翻词或显示释义。",
                "• 屏保开关、超时秒数、自定义屏保图片、涂鸦画板和恢复默认，请在 APP「屏保」页面设置。");
        addUsageGuideSection(root, "浏览进度保存",
                "• 浏览位置只在设备本地掉电保存，用于重新上电后继续查看，不与 APP 同步，也不在 APP 中显示。",
                "• 与上次保存位置相差超过 200 个单词时立即保存；相差不超过 200 个单词且超过 4 小时未保存时，自动保存一次以减少 Flash 写入。",
                "• 设备中没有任何词书时，屏幕显示“暂无词书 / 请在APP下载词书”。");
        addUsageGuideSection(root, "APP 配合使用",
                "• 连接设备后，APP 设备页左上角显示设备电池图标与电量百分比；可查看使用说明、查询并升级固件。",
                "• 在 APP「云端词书」页下拉刷新云端词书，点击词书卡片查看详情并下载到设备；右上角「设备词书」可管理设备内词书。");
    }

    private void addUsageGuideSection(LinearLayout parent, String title,
                                      String... lines) {
        LinearLayout card = addCard(parent);
        addCardTitle(card, title);
        for (String line : lines) {
            TextView view = new TextView(this);
            view.setText(line);
            view.setTextSize(13);
            view.setTextColor(COLOR_TEXT);
            view.setLineSpacing(0f, 1.2f);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(4);
            card.addView(view, lp);
        }
    }

    private void showUsageGuideOverlay() {
        if (usageGuideOverlay == null) {
            return;
        }
        if (appUpdateOverlay != null) {
            appUpdateOverlay.setVisibility(View.GONE);
        }
        if (debugOverlay != null) {
            debugOverlay.setVisibility(View.GONE);
        }
        if (deviceBooksOverlay != null) {
            deviceBooksOverlay.setVisibility(View.GONE);
        }
        usageGuideOverlay.setVisibility(View.VISIBLE);
    }

    private void buildDeviceBooksOverlay(FrameLayout rootScreen) {
        deviceBooksOverlay = new LinearLayout(this);
        deviceBooksOverlay.setOrientation(LinearLayout.VERTICAL);
        deviceBooksOverlay.setBackgroundColor(COLOR_BG);
        deviceBooksOverlay.setVisibility(View.GONE);
        rootScreen.addView(deviceBooksOverlay, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        addOverlayHeader(deviceBooksOverlay, "设备词书");

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        deviceBooksOverlay.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(14), dp(16), dp(18));
        scroll.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout importRow = addButtonRow(root);
        importBookButton = addRowButton(importRow, "导入本地词书",
                BUTTON_PRIMARY, v -> chooseLocalBookImport());
        refreshBooksButton = addRowButton(importRow, "刷新词书列表",
                BUTTON_SECONDARY, v -> refreshDeviceBookList());

        LinearLayout summaryCard = addCard(root);
        addCardTitle(summaryCard, "设备已存词书");
        bookSummaryView = createValueView("连接后自动获取词书列表");
        summaryCard.addView(bookSummaryView);
        storageSummaryView = createValueView("存储空间：未知");
        storageSummaryView.setTextSize(12);
        storageSummaryView.setTextColor(COLOR_MUTED);
        LinearLayout.LayoutParams storageLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        storageLp.topMargin = dp(2);
        summaryCard.addView(storageSummaryView, storageLp);

        deviceBooksEditHint = new TextView(this);
        deviceBooksEditHint.setText("长按词书可进入编辑模式，勾选后批量删除");
        deviceBooksEditHint.setTextSize(11);
        deviceBooksEditHint.setTextColor(COLOR_MUTED);
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        hintLp.topMargin = dp(6);
        summaryCard.addView(deviceBooksEditHint, hintLp);

        deviceBooksEditRow = new LinearLayout(this);
        deviceBooksEditRow.setOrientation(LinearLayout.HORIZONTAL);
        deviceBooksEditRow.setGravity(Gravity.CENTER_VERTICAL);
        deviceBooksEditRow.setVisibility(View.GONE);
        LinearLayout.LayoutParams editRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        editRowLp.topMargin = dp(6);
        summaryCard.addView(deviceBooksEditRow, editRowLp);

        deviceBooksCancelButton = createButton("取消", BUTTON_SECONDARY,
                v -> exitDeviceBookEditMode());
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        cancelLp.leftMargin = dp(3);
        cancelLp.rightMargin = dp(3);
        deviceBooksEditRow.addView(deviceBooksCancelButton, cancelLp);

        deviceBooksDeleteButton = createButton("删除所选 (0)", BUTTON_DANGER,
                v -> startBatchDeleteSelected());
        LinearLayout.LayoutParams deleteLp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        deleteLp.leftMargin = dp(3);
        deleteLp.rightMargin = dp(3);
        deviceBooksEditRow.addView(deviceBooksDeleteButton, deleteLp);

        LinearLayout gridCard = addCard(root);
        addCardTitle(gridCard, "词书");
        deviceBookGridContainer = new LinearLayout(this);
        deviceBookGridContainer.setOrientation(LinearLayout.VERTICAL);
        gridCard.addView(deviceBookGridContainer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void chooseLocalBookImport() {
        new AlertDialog.Builder(this)
                .setTitle("导入本地词书")
                .setItems(new String[]{"导入 JSON 文件", "导入 CSV 文件"}, (dialog, which) ->
                        pickImportFile(which == 0))
                .setNegativeButton("取消", null)
                .show();
    }

    private void showDeviceBooksOverlay() {
        if (deviceBooksOverlay == null) {
            return;
        }
        if (appUpdateOverlay != null) {
            appUpdateOverlay.setVisibility(View.GONE);
        }
        if (debugOverlay != null) {
            debugOverlay.setVisibility(View.GONE);
        }
        deviceBookEditMode = false;
        deviceBookSelectedIds.clear();
        coverFailed.clear();
        updateDeviceBooksEditUi();
        deviceBooksOverlay.setVisibility(View.VISIBLE);
        rebuildDeviceBookCards();
        if ((gatt != null) && (cmdChar != null)) {
            if (bookSummaryView != null) {
                bookSummaryView.setText("正在读取设备词书...");
            }
            beginBleAction(refreshBooksButton, BLE_ACTION_BOOK_REFRESH, 20000L);
            requestStorageInfo(false);
            requestBookList(0);
        } else if (bookSummaryView != null) {
            bookSummaryView.setText("设备未连接");
        }
    }

    private void rebuildDeviceBookCards() {
        if (deviceBookGridContainer == null) {
            return;
        }
        deviceBookGridContainer.removeAllViews();
        if (bookIds.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("暂无设备词书，点击上方「导入本地词书」添加");
            empty.setTextSize(13);
            empty.setTextColor(COLOR_MUTED);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(12), dp(28), dp(12), dp(28));
            deviceBookGridContainer.addView(empty, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            updateDeviceBooksEditUi();
            return;
        }
        for (int i = 0; i < bookIds.size(); i += 3) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) {
                rowLp.topMargin = dp(10);
            }
            deviceBookGridContainer.addView(row, rowLp);
            for (int j = 0; j < 3; j++) {
                LinearLayout.LayoutParams cellLp = new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                cellLp.leftMargin = dp(4);
                cellLp.rightMargin = dp(4);
                int index = i + j;
                if (index < bookIds.size()) {
                    int id = bookIds.get(index);
                    String title = bookTitles.get(id);
                    if ((title == null) || title.trim().isEmpty()) {
                        title = "词书 #" + id;
                    }
                    int words = bookCounts.containsKey(id) ? bookCounts.get(id) : 0;
                    row.addView(createDeviceBookCell(id, title, words), cellLp);
                } else {
                    View spacer = new View(this);
                    row.addView(spacer, cellLp);
                }
            }
        }
        updateDeviceBooksEditUi();
    }

    private LinearLayout createDeviceBookCell(final int id, String title, int words) {
        LinearLayout cell = new LinearLayout(this);
        cell.setOrientation(LinearLayout.VERTICAL);
        cell.setClickable(true);
        cell.setOnClickListener(v -> {
            if (batchDeleting) {
                return;
            }
            if (deviceBookEditMode) {
                if (deviceBookSelectedIds.contains(id)) {
                    deviceBookSelectedIds.remove(id);
                } else {
                    deviceBookSelectedIds.add(id);
                }
                rebuildDeviceBookCards();
            }
        });
        cell.setOnLongClickListener(v -> {
            if (batchDeleting) {
                return true;
            }
            if (!deviceBookEditMode) {
                deviceBookEditMode = true;
                deviceBookSelectedIds.clear();
                updateDeviceBooksEditUi();
                rebuildDeviceBookCards();
            }
            return true;
        });
        addPressScale(cell);

        int colorSeed = Math.floorMod(id * 31 + title.hashCode(), 8);
        FrameLayout coverBox = createBookCoverView(title, colorSeed,
                bookImageUrls.get(id));
        cell.addView(coverBox, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(132)));

        CheckBox checkBox = new CheckBox(this);
        checkBox.setChecked(deviceBookSelectedIds.contains(id));
        checkBox.setClickable(false);
        checkBox.setFocusable(false);
        checkBox.setVisibility(deviceBookEditMode ? View.VISIBLE : View.GONE);
        checkBox.setButtonTintList(android.content.res.ColorStateList.valueOf(Color.WHITE));
        checkBox.setBackground(roundedBackground(0x66000000, 6f, 0));
        checkBox.setPadding(dp(2), dp(2), dp(2), dp(2));
        FrameLayout.LayoutParams checkLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        checkLp.gravity = Gravity.END | Gravity.BOTTOM;
        checkLp.setMargins(0, 0, dp(4), dp(4));
        coverBox.addView(checkBox, checkLp);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(12);
        titleView.setTextColor(COLOR_TEXT);
        titleView.setMaxLines(1);
        titleView.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.topMargin = dp(6);
        cell.addView(titleView, titleLp);

        TextView wordsView = new TextView(this);
        wordsView.setText(words + " 词");
        wordsView.setTextSize(10);
        wordsView.setTextColor(COLOR_MUTED);
        cell.addView(wordsView);
        return cell;
    }

    private void updateDeviceBooksEditUi() {
        if (deviceBooksEditRow != null) {
            deviceBooksEditRow.setVisibility(
                    (deviceBookEditMode || batchDeleting) ? View.VISIBLE : View.GONE);
        }
        if (deviceBooksDeleteButton != null) {
            int count = deviceBookSelectedIds.size();
            deviceBooksDeleteButton.setText("删除所选 (" + count + ")");
            deviceBooksDeleteButton.setLoading(batchDeleting);
            boolean enabled = (count > 0) && !batchDeleting;
            deviceBooksDeleteButton.setEnabled(enabled);
        }
        if (deviceBooksCancelButton != null) {
            deviceBooksCancelButton.setEnabled(!batchDeleting);
        }
        if (deviceBooksEditHint != null) {
            if (batchDeleting) {
                deviceBooksEditHint.setText("正在批量删除所选词书...");
            } else if (deviceBookEditMode) {
                deviceBooksEditHint.setText("请勾选要删除的词书，然后点击“删除所选”");
            } else {
                deviceBooksEditHint.setText("长按词书可进入编辑模式，勾选后批量删除");
            }
        }
    }

    private void exitDeviceBookEditMode() {
        if (batchDeleting) {
            return;
        }
        deviceBookEditMode = false;
        deviceBookSelectedIds.clear();
        updateDeviceBooksEditUi();
        rebuildDeviceBookCards();
    }

    private void startBatchDeleteSelected() {
        if (batchDeleting || deviceBookSelectedIds.isEmpty()) {
            return;
        }
        List<Integer> ids = new ArrayList<>();
        for (Integer id : bookIds) {
            if (deviceBookSelectedIds.contains(id)) {
                ids.add(id);
            }
        }
        if (ids.isEmpty()) {
            return;
        }
        if (!beginBleAction(deviceBooksDeleteButton,
                BLE_ACTION_BOOK_DELETE, 20000L)) {
            return;
        }
        pendingDeleteBookIds.clear();
        pendingDeleteBookIds.addAll(ids);
        deviceBookSelectedIds.clear();
        deviceBookEditMode = false;
        batchDeleting = true;
        updateDeviceBooksEditUi();
        rebuildDeviceBookCards();
        appendLog("batch delete start count=" + ids.size());
        sendNextBatchDelete();
    }

    private void sendNextBatchDelete() {
        if (!batchDeleting) {
            return;
        }
        if (pendingDeleteBookIds.isEmpty()) {
            batchDeleting = false;
            currentBatchDeleteId = -1;
            finishBleAction(BLE_ACTION_BOOK_DELETE);
            updateDeviceBooksEditUi();
            appendLog("batch delete complete");
            setStatus("所选词书已删除");
            requestStorageInfo(false);
            requestBookList(0);
            return;
        }
        currentBatchDeleteId = pendingDeleteBookIds.remove(0);
        appendLog("batch delete book id " + currentBatchDeleteId
                + " remaining=" + pendingDeleteBookIds.size());
        setStatus("正在删除词书...");
        int id = currentBatchDeleteId;
        writeCommand(new byte[]{0x15, (byte) (id & 0xFF),
                (byte) ((id >> 8) & 0xFF)});
    }

    private void saveCloudUrlOnly() {
        String url = getCloudBaseUrl();
        if (url != null) {
            appendLog("cloud base url saved: " + url);
            setStatus("云端地址已保存");
        }
    }

    private void openDrawer() {
        if (drawerLayer == null) {
            return;
        }
        drawerLayer.setVisibility(View.VISIBLE);
        drawerScrim.setAlpha(0f);
        drawerPanel.post(() -> {
            if (drawerLayer == null) {
                return;
            }
            drawerPanel.setTranslationX(-drawerPanel.getWidth());
            drawerPanel.animate().translationX(0f).setDuration(220).start();
            drawerScrim.animate().alpha(1f).setDuration(220).start();
        });
    }

    private void closeDrawer() {
        if ((drawerLayer == null) || (drawerLayer.getVisibility() != View.VISIBLE)) {
            return;
        }
        drawerPanel.animate().translationX(-drawerPanel.getWidth())
                .setDuration(180)
                .withEndAction(() -> {
                    if (drawerLayer != null) {
                        drawerLayer.setVisibility(View.GONE);
                    }
                }).start();
        drawerScrim.animate().alpha(0f).setDuration(180).start();
    }

    private void showAppUpdateOverlay() {
        if (debugOverlay != null) {
            debugOverlay.setVisibility(View.GONE);
        }
        if (deviceBooksOverlay != null) {
            deviceBooksOverlay.setVisibility(View.GONE);
        }
        if (appUpdateOverlay != null) {
            appUpdateOverlay.setVisibility(View.VISIBLE);
        }
    }

    private void showDebugOverlay() {
        if (appUpdateOverlay != null) {
            appUpdateOverlay.setVisibility(View.GONE);
        }
        if (deviceBooksOverlay != null) {
            deviceBooksOverlay.setVisibility(View.GONE);
        }
        if (debugOverlay != null) {
            debugOverlay.setVisibility(View.VISIBLE);
        }
    }

    private void hideOverlays() {
        if (batchDeleting && (deviceBooksOverlay != null) &&
                (deviceBooksOverlay.getVisibility() == View.VISIBLE)) {
            setStatus("正在删除词书，请稍候");
            return;
        }
        if (appUpdateOverlay != null) {
            appUpdateOverlay.setVisibility(View.GONE);
        }
        if (debugOverlay != null) {
            debugOverlay.setVisibility(View.GONE);
        }
        if (deviceBooksOverlay != null) {
            deviceBooksOverlay.setVisibility(View.GONE);
        }
        if (usageGuideOverlay != null) {
            usageGuideOverlay.setVisibility(View.GONE);
        }
    }

    private void selectTab(ScrollView[] scrolls, TextView[] buttons, int selected) {
        for (int i = 0; i < scrolls.length; i++) {
            boolean active = (i == selected);
            scrolls[i].setVisibility(active ? View.VISIBLE : View.GONE);
            if (buttons[i] != null) {
                buttons[i].setBackground(roundedBackground(
                        active ? COLOR_PRIMARY_SOFT : Color.TRANSPARENT, 12f, 0));
                buttons[i].setTextColor(active ? COLOR_PRIMARY : COLOR_MUTED);
                buttons[i].setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            }
        }
    }

    private void addPressScale(View view) {
        view.setOnTouchListener((v, event) -> {
            if (!v.isEnabled()) {
                return false;
            }
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                v.animate().cancel();
                v.animate().scaleX(0.96f).scaleY(0.96f)
                        .setDuration(70)
                        .start();
            } else if ((action == MotionEvent.ACTION_UP) ||
                    (action == MotionEvent.ACTION_CANCEL)) {
                v.animate().cancel();
                v.animate().scaleX(1f).scaleY(1f)
                        .setDuration(140)
                        .setInterpolator(new OvershootInterpolator(1.8f))
                        .start();
            }
            return false;
        });
    }

    private GradientDrawable roundedBackground(int color, float radiusDp, int strokeColor) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radiusDp));
        if (strokeColor != 0) {
            drawable.setStroke(Math.max(1, dp(1)), strokeColor);
        }
        return drawable;
    }

    private LinearLayout addCard(LinearLayout parent) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(roundedBackground(COLOR_CARD, 16f, COLOR_BORDER));
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setElevation(dp(1));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(12);
        parent.addView(card, params);
        return card;
    }

    private void addCardTitle(LinearLayout card, String text) {
        TextView title = new TextView(this);
        title.setText(text);
        title.setTextSize(15);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(COLOR_TEXT);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(4);
        card.addView(title, params);
    }

    private TextView createValueView(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(14);
        view.setTextColor(COLOR_TEXT);
        view.setLineSpacing(0f, 1.15f);
        view.setPadding(0, dp(4), 0, dp(4));
        return view;
    }

    private void addHint(LinearLayout parent, String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(11);
        view.setTextColor(COLOR_MUTED);
        view.setLineSpacing(0f, 1.15f);
        view.setPadding(0, dp(2), 0, dp(2));
        parent.addView(view, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void styleEditText(EditText edit, String hint, int inputType) {
        edit.setHint(hint);
        edit.setHintTextColor(COLOR_MUTED);
        edit.setTextColor(COLOR_TEXT);
        edit.setTextSize(13);
        edit.setInputType(inputType);
        edit.setSingleLine(true);
        edit.setBackground(roundedBackground(COLOR_BG, 10f, COLOR_BORDER));
        edit.setPadding(dp(12), dp(10), dp(12), dp(10));
    }

    private LoadingButton createButton(String text, int style,
                                       View.OnClickListener listener) {
        LoadingButton button = new LoadingButton(this, text, style);
        button.setOnClickListener(listener);
        return button;
    }

    private LinearLayout addButtonRow(LinearLayout parent) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(8);
        parent.addView(row, params);
        return row;
    }

    private LoadingButton addRowButton(LinearLayout row, String text, int style,
                                       View.OnClickListener listener) {
        LoadingButton button = createButton(text, style, listener);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        params.leftMargin = dp(3);
        params.rightMargin = dp(3);
        row.addView(button, params);
        return button;
    }

    private String[] requiredPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return new String[]{Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_CONNECT};
        }
        return new String[]{Manifest.permission.ACCESS_FINE_LOCATION};
    }

    private boolean hasPermissions() {
        for (String permission : requiredPermissions()) {
            if (checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_PERMISSIONS) {
            boolean all = grantResults.length > 0;
            for (int result : grantResults) {
                all &= result == PackageManager.PERMISSION_GRANTED;
            }
            setStatus(all ? "Ready" : "BLE permissions denied");
            if (all) {
                pendingStartScan = false;
                handler.post(this::showScanningPageAndStart);
            } else {
                pendingStartScan = false;
                if (scanStatusText != null) {
                    scanStatusText.setText("需要蓝牙权限才能搜索设备");
                }
            }
        }
    }

    private void startScan() {
        showScanningPageAndStart();
    }

    private void showScanningPageAndStart() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            runOnUiThread(this::showScanningPageAndStart);
            return;
        }
        if (scanPage == null) {
            return;
        }
        if (foundConnectButton != null) {
            foundConnectButton.setLoading(false);
            foundConnectButton.setEnabled(true);
        }
        scanPage.setVisibility(View.VISIBLE);
        if (foundPage != null) {
            foundPage.setVisibility(View.GONE);
        }
        if (connectedContainer != null) {
            connectedContainer.setVisibility(View.GONE);
        }
        pendingScanDevice = null;
        if (!hasPermissions()) {
            pendingStartScan = true;
            requestPermissions(requiredPermissions(), REQ_PERMISSIONS);
            return;
        }
        if ((adapter == null) || !adapter.isEnabled()) {
            if (radarView != null) {
                radarView.setScanning(false);
            }
            if (scanStatusText != null) {
                scanStatusText.setText("请先开启手机蓝牙");
            }
            if (scanPageHint != null) {
                scanPageHint.setText("开启蓝牙后点击下方“重新搜索”");
            }
            setStatus("请开启手机蓝牙");
            return;
        }
        startBleScan();
    }

    private void startBleScan() {
        if (!hasPermissions()) {
            return;
        }
        if ((adapter == null) || !adapter.isEnabled()) {
            if (radarView != null) {
                radarView.setScanning(false);
            }
            if (scanStatusText != null) {
                scanStatusText.setText("请先开启手机蓝牙");
            }
            return;
        }
        stopScan();
        scanner = adapter.getBluetoothLeScanner();
        if (scanner == null) {
            if (radarView != null) {
                radarView.setScanning(false);
            }
            if (scanStatusText != null) {
                scanStatusText.setText("蓝牙扫描不可用");
            }
            return;
        }
        pendingScanDevice = null;
        if (scanPage != null) {
            scanPage.setVisibility(View.VISIBLE);
        }
        if (foundPage != null) {
            foundPage.setVisibility(View.GONE);
        }
        if (connectedContainer != null) {
            connectedContainer.setVisibility(View.GONE);
        }
        if (foundConnectButton != null) {
            foundConnectButton.setLoading(false);
            foundConnectButton.setEnabled(true);
        }
        if (radarView != null) {
            radarView.setScanning(true);
        }
        if (scanStatusText != null) {
            scanStatusText.setText("正在搜索附近的 WordCard 设备…");
        }
        if (scanPageHint != null) {
            scanPageHint.setText("请确保设备已开机并靠近手机");
        }
        setStatus("正在搜索附近的 WordCard 设备...");
        scanning = true;
        final int generation = ++scanGeneration;
        try {
            scanner.startScan(deviceScanCallback);
            appendLog("scan start");
            handler.postDelayed(() -> {
                if ((generation == scanGeneration) && scanning) {
                    stopScan();
                    if (scanStatusText != null) {
                        scanStatusText.setText("未找到任何 WordCard 设备");
                    }
                    if (scanPageHint != null) {
                        scanPageHint.setText("请确认设备已开机并靠近手机，然后点击“重新搜索”");
                    }
                    setStatus("未找到附近设备");
                    appendLog("scan timeout: no device");
                }
            }, 15000);
        } catch (SecurityException e) {
            scanning = false;
            if (radarView != null) {
                radarView.setScanning(false);
            }
            if (scanStatusText != null) {
                scanStatusText.setText("扫描权限被拒绝");
            }
        }
    }

    private void stopScan() {
        scanGeneration++;
        if (radarView != null) {
            radarView.setScanning(false);
        }
        if (!scanning || (scanner == null)) {
            scanning = false;
            return;
        }
        scanning = false;
        try {
            scanner.stopScan(deviceScanCallback);
        } catch (SecurityException ignored) {
        }
    }

    private void onScanDiscovery(String name, String address, int rssi) {
        if (!scanning || (scanPage == null) || (scanPage.getVisibility() != View.VISIBLE)) {
            return;
        }
        if ((foundPage != null) && (foundPage.getVisibility() == View.VISIBLE)) {
            return;
        }
        if ((connectedContainer != null) &&
                (connectedContainer.getVisibility() == View.VISIBLE)) {
            return;
        }
        stopScan();
        pendingScanDevice = new ScanDevice();
        pendingScanDevice.name = name;
        pendingScanDevice.address = address;
        pendingScanDevice.rssi = rssi;
        appendLog("found " + name + " " + address + " rssi=" + rssi);
        if (foundNameView != null) {
            foundNameView.setText(name);
        }
        if (foundAddressView != null) {
            foundAddressView.setText("BLE: " + address + " · 信号 " + rssi + " dBm");
        }
        if (foundStatusText != null) {
            foundStatusText.setText("发现设备，是否连接？");
        }
        if (foundConnectButton != null) {
            foundConnectButton.setLoading(false);
            foundConnectButton.setEnabled(true);
        }
        scanPage.setVisibility(View.GONE);
        foundPage.setVisibility(View.VISIBLE);
        setStatus("发现设备 " + name);
    }

    private void restartScanFromFound() {
        if (foundConnectButton != null) {
            foundConnectButton.setLoading(false);
            foundConnectButton.setEnabled(true);
        }
        pendingScanDevice = null;
        showScanningPageAndStart();
    }

    private void connectFoundDevice() {
        if (pendingScanDevice == null) {
            return;
        }
        if (!hasPermissions()) {
            pendingStartScan = true;
            requestPermissions(requiredPermissions(), REQ_PERMISSIONS);
            return;
        }
        if ((adapter == null) || !adapter.isEnabled()) {
            if (foundStatusText != null) {
                foundStatusText.setText("请先开启手机蓝牙");
            }
            setStatus("请先开启手机蓝牙");
            return;
        }
        if (!beginBleAction(foundConnectButton, BLE_ACTION_CONNECT, 15000L)) {
            return;
        }
        cancelOtaReconnect();
        stopScan();
        final ScanDevice device = pendingScanDevice;
        try {
            target = adapter.getRemoteDevice(device.address);
        } catch (Exception e) {
            appendLog("select device failed: " + e);
            if (foundStatusText != null) {
                foundStatusText.setText("无法连接所选设备");
            }
            finishBleAction(BLE_ACTION_CONNECT);
            return;
        }
        connectedDeviceName = device.name;
        if (foundStatusText != null) {
            foundStatusText.setText("正在连接 " + device.name + "…");
        }
        appendLog("connect selected: " + device.name + " " + device.address
                + " rssi=" + device.rssi);
        setStatus("正在连接 " + device.name + "...");
        connect();
    }

    private void connect() {
        if (target == null) {
            setStatus("请先搜索并选择设备");
            return;
        }
        if (!hasPermissions()) {
            pendingStartScan = true;
            requestPermissions(requiredPermissions(), REQ_PERMISSIONS);
            return;
        }
        closeGatt(false);
        try {
            setStatus("Connecting to " + target.getAddress() + "...");
            gatt = target.connectGatt(this, false, gattCallback, BluetoothDevice.TRANSPORT_LE);
            appendLog("connectGatt " + target.getAddress());
        } catch (SecurityException e) {
            setStatus("Connect permission denied");
            finishBleAction(BLE_ACTION_CONNECT);
            if (otaReconnectPending) {
                onOtaReconnectFailed("connect permission denied");
            }
        }
    }

    private void showConnectedPages() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            runOnUiThread(this::showConnectedPages);
            return;
        }
        if (scanPage != null) {
            scanPage.setVisibility(View.GONE);
        }
        if (foundPage != null) {
            foundPage.setVisibility(View.GONE);
        }
        if (connectedContainer != null) {
            connectedContainer.setVisibility(View.VISIBLE);
        }
        if (radarView != null) {
            radarView.setScanning(false);
        }
        String name = (connectedDeviceName == null || connectedDeviceName.isEmpty())
                ? DEVICE_NAME : connectedDeviceName;
        if (deviceTitleView != null) {
            deviceTitleView.setText(name);
        }
        if (connectedAddressView != null) {
            connectedAddressView.setText("BLE: " + (connectedDeviceAddress == null
                    ? "--" : connectedDeviceAddress));
        }
        if (connectedPager != null) {
            connectedPager.setCurrentPage(0, false);
        }
        updatePageDots(0);
        updateEnterScreensaverButtonState();
        finishBleAction(BLE_ACTION_CONNECT);
    }

    private void disconnectDevice() {
        cancelOtaReconnect();
        stopScan();
        closeGatt();
        setStatus("已断开连接");
        showScanningPageAndStart();
    }

    private void rescanFromMenu() {
        cancelOtaReconnect();
        stopScan();
        if (gatt != null) {
            closeGatt();
        }
        pendingScanDevice = null;
        hideOverlays();
        setStatus("重新搜索设备...");
        showScanningPageAndStart();
    }

    private void closeGatt() {
        closeGatt(true);
    }

    private void closeGatt(boolean finishActions) {
        connectedDeviceAddress = null;
        if (gatt != null) {
            try {
                gatt.disconnect();
            } catch (SecurityException ignored) {
            }
            gatt.close();
            gatt = null;
        }
        cmdChar = null;
        rspChar = null;
        progressChar = null;
        infoChar = null;
        dataChar = null;
        batteryChar = null;
        batteryLevel = -1;
        batteryReadAttempts = 0;
        updateBatteryDisplay();
        descriptorQueue.clear();
        commandQueue.clear();
        commandWriteInFlight = false;
        uploadState = UPLOAD_IDLE;
        uploadChunkInFlight = false;
        uploadBeginWritten = false;
        uploadBeginResponse = false;
        currentMtu = 23;
        servicesRequested = false;
        mediaState = MEDIA_IDLE;
        mediaPayload = null;
        mediaOffset = 0;
        mediaChunkLength = 0;
        mediaChunkInFlight = false;
        mediaBeginWritten = false;
        mediaBeginResponse = false;
        resetOtaState();
        deviceFwVersion = "";
        otaMaxSize = OTA_MAX_SIZE_DEFAULT;
        bookListLoaded = false;
        listFetchActive = false;
        pageBookIds.clear();
        pageBookCounts.clear();
        pendingUpload = null;
        storageThenList = false;
        storageKnown = false;
        autoRefreshStarted = false;
        connectRefreshStep = 0;
        clearTitleFetch();
        bookTitles.clear();
        bookUids.clear();
        bookImageUrls.clear();
        bookCounts.clear();
        bookIds.clear();
        runOnUiThread(() -> {
            if (finishActions) {
                finishAllBleActionsOnMain();
                if (foundConnectButton != null) {
                    foundConnectButton.setEnabled(true);
                }
            }
            deviceScreensaverActive = false;
            updateEnterScreensaverButtonState();
            forceCloseCloudBookDialog();
            deviceBookUids.clear();
            if (bookSummaryView != null) {
                bookSummaryView.setText("连接后自动获取词书列表");
            }
            if (storageSummaryView != null) {
                storageSummaryView.setText("存储空间：未知");
            }
            if (otaSummaryView != null) {
                otaSummaryView.setText("设备固件：未连接");
            }
            if (deviceBooksOverlay != null) {
                deviceBooksOverlay.setVisibility(View.GONE);
            }
            deviceBookEditMode = false;
            deviceBookSelectedIds.clear();
            pendingDeleteBookIds.clear();
            batchDeleting = false;
            currentBatchDeleteId = -1;
            rebuildDeviceBookCards();
        });
    }

    private void clearTitleFetch() {
        titleQueue.clear();
        titleSlot = -1;
        titleTotal = 0;
        titleOffset = 0;
        titleBytes = null;
        metaSlot = -1;
        metaField = 0;
        metaOffset = 0;
        metaTotal = 0;
        metaBytes = null;
    }

    private void readCharacteristic(BluetoothGattCharacteristic ch,
                                    LoadingButton button, int kind) {
        if ((gatt == null) || (ch == null)) {
            setStatus("未连接或特征不存在");
            return;
        }
        if (!beginBleAction(button, kind, 6000L)) {
            return;
        }
        try {
            if (!gatt.readCharacteristic(ch)) {
                appendLog("read returned false");
                finishBleAction(kind);
                setStatus("读取失败");
            }
        } catch (SecurityException e) {
            appendLog("read: " + e);
            finishBleAction(kind);
        }
    }

    private void writeScreensaverConfig(LoadingButton button) {
        int timeout;
        try {
            timeout = Integer.parseInt(screensaverTimeoutView.getText().toString().trim());
        } catch (Exception e) {
            setStatus("请输入屏保超时秒数");
            return;
        }
        if (timeout < 10 || timeout > 86400) {
            setStatus("屏保超时需在 10~86400 秒之间");
            return;
        }
        if (!beginBleAction(button, BLE_ACTION_SET_SCREENSAVER, 6000L)) {
            return;
        }
        byte lo = (byte) (timeout & 0xFF);
        byte hi = (byte) ((timeout >> 8) & 0xFF);
        writeCommand(new byte[]{0x08, (byte) (screensaverEnabledView.isChecked() ? 1 : 0),
                lo, hi});
    }

    private void enterScreensaver() {
        if (!beginBleAction(enterScreensaverButton,
                BLE_ACTION_ENTER_SCREENSAVER, 6000L)) {
            return;
        }
        writeCommand(new byte[]{0x06});
    }

    private void readFirmwareVersion() {
        if (!beginBleAction(readFwButton, BLE_ACTION_FW_VERSION, 6000L)) {
            return;
        }
        writeCommand(new byte[]{0x18});
    }

    private void readScreensaverConfig() {
        if (!beginBleAction(readScreensaverButton,
                BLE_ACTION_GET_SCREENSAVER, 6000L)) {
            return;
        }
        writeCommand(new byte[]{0x07});
    }

    private void refreshDeviceBookList() {
        if ((gatt == null) || (cmdChar == null)) {
            setStatus("请先连接设备");
            return;
        }
        if (!beginBleAction(refreshBooksButton, BLE_ACTION_BOOK_REFRESH, 20000L)) {
            return;
        }
        requestBookList(0);
    }

    private boolean beginBleAction(LoadingButton button, int kind, long timeoutMs) {
        if (activeBleKind != BLE_ACTION_NONE) {
            setStatus("正在与设备通信，请稍候");
            return false;
        }
        if ((kind != BLE_ACTION_CONNECT) &&
                ((gatt == null) || (cmdChar == null))) {
            setStatus("请先连接设备");
            return false;
        }
        if ((kind != BLE_ACTION_CONNECT) && (connectRefreshStep != 0)) {
            setStatus("正在读取设备状态，请稍候");
            return false;
        }
        activeBleKind = kind;
        activeBleButton = button;
        if (button != null) {
            button.setLoading(true);
        }
        handler.removeCallbacks(bleActionTimeout);
        handler.postDelayed(bleActionTimeout, timeoutMs);
        return true;
    }

    private void finishBleAction(int kind) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            finishBleActionOnMain(kind);
        } else {
            handler.post(() -> finishBleActionOnMain(kind));
        }
    }

    private void finishBleActionOnMain(int kind) {
        if (activeBleKind != kind) {
            return;
        }
        handler.removeCallbacks(bleActionTimeout);
        LoadingButton button = activeBleButton;
        activeBleButton = null;
        activeBleKind = BLE_ACTION_NONE;
        if (button != null) {
            button.setLoading(false);
        }
    }

    private void finishAllBleActionsOnMain() {
        handler.removeCallbacks(bleActionTimeout);
        LoadingButton button = activeBleButton;
        activeBleButton = null;
        activeBleKind = BLE_ACTION_NONE;
        if (button != null) {
            button.setLoading(false);
        }
    }

    private void rearmBleActionTimeout(int kind, long timeoutMs) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            if (activeBleKind == kind) {
                handler.removeCallbacks(bleActionTimeout);
                handler.postDelayed(bleActionTimeout, timeoutMs);
            }
        } else {
            handler.post(() -> {
                if (activeBleKind == kind) {
                    handler.removeCallbacks(bleActionTimeout);
                    handler.postDelayed(bleActionTimeout, timeoutMs);
                }
            });
        }
    }

    private void onBleActionTimeout() {
        int kind = activeBleKind;
        if (kind == BLE_ACTION_NONE) {
            return;
        }
        appendLog("BLE action timeout kind=" + kind);
        switch (kind) {
            case BLE_ACTION_BOOK_UPLOAD:
                pendingUpload = null;
                if (cloudBookDownloading) {
                    failCloudBookDownload(cloudBookDialogToken, "下载超时，请重试");
                }
                abortUpload("设备响应超时");
                setStatus("词书上传超时，请重试");
                break;
            case BLE_ACTION_OTA:
                failOta("设备响应超时");
                break;
            case BLE_ACTION_UPLOAD_SCREENSAVER:
                failMedia("设备响应超时");
                break;
            case BLE_ACTION_BOOK_DELETE:
                batchDeleting = false;
                pendingDeleteBookIds.clear();
                currentBatchDeleteId = -1;
                updateDeviceBooksEditUi();
                rebuildDeviceBookCards();
                setStatus("批量删除超时，请重试");
                break;
            case BLE_ACTION_BOOK_REFRESH:
                listFetchActive = false;
                clearTitleFetch();
                setStatus("读取词书列表超时，请重试");
                break;
            case BLE_ACTION_CONNECT:
                setStatus("连接超时，请重新搜索设备");
                finishAllBleActionsOnMain();
                closeGatt();
                showScanningPageAndStart();
                return;
            default:
                setStatus("设备响应超时，请重试");
                break;
        }
        finishBleActionOnMain(kind);
    }

    private void writeCommand(byte[] data) {
        if ((gatt == null) || (cmdChar == null)) {
            setStatus("Not connected");
            return;
        }
        final byte[] copy = data.clone();
        handler.post(() -> {
            commandQueue.addLast(copy);
            pumpCommandQueue();
        });
    }

    private void pumpCommandQueue() {
        if (commandWriteInFlight || commandQueue.isEmpty()) {
            return;
        }
        if ((gatt == null) || (cmdChar == null)) {
            commandQueue.clear();
            commandWriteInFlight = false;
            return;
        }
        if (otaState == OTA_SENDING) {
            if (!commandQueue.isEmpty()) {
                handler.postDelayed(this::pumpCommandQueue, 50);
            }
            return;
        }
        if (((uploadState == UPLOAD_SENDING) && uploadChunkInFlight) ||
                ((mediaState == MEDIA_SENDING) && mediaChunkInFlight) ||
                ((otaState == OTA_SENDING) && otaChunkInFlight)) {
            handler.postDelayed(this::pumpCommandQueue, 30);
            return;
        }
        byte[] data = commandQueue.peekFirst();
        if (data == null) {
            return;
        }
        try {
            cmdChar.setWriteType(BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT);
            cmdChar.setValue(data);
            if (!gatt.writeCharacteristic(cmdChar)) {
                handler.postDelayed(this::pumpCommandQueue, 30);
                return;
            }
            commandQueue.pollFirst();
            commandWriteInFlight = true;
            appendLog("write cmd: " + hex(data));
        } catch (SecurityException e) {
            commandQueue.clear();
            appendLog("write: " + e);
        }
    }

    private void setStatus(String text) {
        runOnUiThread(() -> {
            if (statusView != null) {
                statusView.setText(text);
            }
        });
    }

    private void setDeviceScreensaverActive(boolean active) {
        deviceScreensaverActive = active;
        runOnUiThread(this::updateEnterScreensaverButtonState);
    }

    private void updateEnterScreensaverButtonState() {
        if (enterScreensaverButton == null) {
            return;
        }
        enterScreensaverButton.setEnabled(!deviceScreensaverActive);
    }

    private String currentDeviceAddress() {
        if ((connectedDeviceAddress != null) && !connectedDeviceAddress.isEmpty()) {
            return connectedDeviceAddress;
        }
        if (gatt != null) {
            try {
                BluetoothDevice device = gatt.getDevice();
                if (device != null) {
                    return device.getAddress();
                }
            } catch (Exception ignored) {
            }
        }
        return (target != null) ? target.getAddress() : null;
    }

    private JSONObject loadDeviceRecord(String address) {
        JSONObject record = new JSONObject();
        SharedPreferences prefs = getSharedPreferences(DEVICE_PREFS_NAME, MODE_PRIVATE);
        String raw = prefs.getString(DEVICE_KEY_PREFIX + address, null);
        if (raw != null) {
            try {
                record = new JSONObject(raw);
            } catch (Exception ignored) {
            }
        }
        try {
            record.put("address", address);
        } catch (Exception ignored) {
        }
        return record;
    }

    private void saveDeviceRecord(String address, JSONObject record) {
        try {
            record.put("address", address);
            record.put("last_seen", System.currentTimeMillis());
        } catch (Exception ignored) {
        }
        SharedPreferences prefs = getSharedPreferences(DEVICE_PREFS_NAME, MODE_PRIVATE);
        prefs.edit().putString(DEVICE_KEY_PREFIX + address, record.toString()).apply();
    }

    private void rememberDeviceName(String name, String address) {
        if ((address == null) || address.isEmpty()) {
            return;
        }
        JSONObject record = loadDeviceRecord(address);
        try {
            String currentName = record.optString("device_name", "").trim();
            if (currentName.isEmpty()) {
                String safeName = (name == null || name.trim().isEmpty())
                        ? DEVICE_NAME : name.trim();
                record.put("device_name", safeName);
            }
        } catch (Exception ignored) {
        }
        saveDeviceRecord(address, record);
    }

    private void persistDeviceConnection() {
        String address = currentDeviceAddress();
        if (address == null) {
            return;
        }
        saveDeviceRecord(address, loadDeviceRecord(address));
    }

    private void persistDeviceFirmware(String version, int maxOtaSize) {
        String address = currentDeviceAddress();
        if (address == null) {
            return;
        }
        JSONObject record = loadDeviceRecord(address);
        try {
            record.put("fw_version", version == null ? "" : version);
            record.put("ota_max", maxOtaSize);
        } catch (Exception ignored) {
        }
        saveDeviceRecord(address, record);
    }

    private void persistDeviceStorage() {
        String address = currentDeviceAddress();
        if (address == null) {
            return;
        }
        JSONObject record = loadDeviceRecord(address);
        try {
            record.put("storage_total", storageTotal);
            record.put("storage_used", storageUsed);
            record.put("storage_free", storageFree);
        } catch (Exception ignored) {
        }
        saveDeviceRecord(address, record);
    }

    private void persistDeviceBooks(int bookCount, int totalWords) {
        String address = currentDeviceAddress();
        if (address == null) {
            return;
        }
        JSONObject record = loadDeviceRecord(address);
        try {
            record.put("book_count", bookCount);
            record.put("book_words", totalWords);
        } catch (Exception ignored) {
        }
        saveDeviceRecord(address, record);
    }

    private static int readU16(byte[] value, int offset) {
        return (value[offset] & 0xFF) | ((value[offset + 1] & 0xFF) << 8);
    }

    private void handleProgress(byte[] value) {
        if ((value == null) || (value.length < 2)) {
            return;
        }
        int version = value[0] & 0xFF;
        if (version == 3) {
            int flags = value[1] & 0xFF;
            setDeviceScreensaverActive((flags & 0x01) != 0);
        } else if ((version == 2) && (value.length >= 10)) {
            /* Backward compatible status-only handling for firmware 1.6.x. */
            int status = value[8] & 0xFF;
            setDeviceScreensaverActive((status & 0x01) != 0);
        }
    }

    private boolean isTransferBusy() {
        return (uploadState != UPLOAD_IDLE) || (mediaState != MEDIA_IDLE) ||
                (otaState != OTA_IDLE) || (pendingUpload != null) || cloudBusy;
    }

    private void resetMediaState() {
        mediaState = MEDIA_IDLE;
        mediaPayload = null;
        mediaOffset = 0;
        mediaChunkLength = 0;
        mediaChunkInFlight = false;
        mediaBeginWritten = false;
        mediaBeginResponse = false;
    }

    private void failMedia(String reason) {
        resetMediaState();
        finishBleAction(BLE_ACTION_UPLOAD_SCREENSAVER);
        appendLog("media transfer failed: " + reason);
        setStatus("传输失败: " + reason);
        if ((gatt != null) && (cmdChar != null)) {
            writeCommand(new byte[]{0x26});
        }
    }

    private void resetOtaState() {
        otaState = OTA_IDLE;
        otaPayload = null;
        otaFileName = "";
        otaCrc = 0;
        otaOffset = 0;
        otaChunkLength = 0;
        otaChunkInFlight = false;
        otaBeginWritten = false;
        otaBeginResponse = false;
    }

    private void updateOtaSummary(boolean connected) {
        final String text;
        if (!connected) {
            text = "设备固件：未连接";
        } else {
            String version = (deviceFwVersion == null || deviceFwVersion.isEmpty())
                    ? "未读取" : ("v" + deviceFwVersion);
            text = "设备固件：" + version + " · OTA 最大 " + formatBytes(otaMaxSize);
        }
        runOnUiThread(() -> {
            if (otaSummaryView != null) {
                otaSummaryView.setText(text);
            }
        });
    }

    private void failOta(String reason) {
        boolean wasActive = (otaState != OTA_IDLE) && (otaState != OTA_WAITING_REBOOT);
        resetOtaState();
        hideOtaProgressDialog();
        finishBleAction(BLE_ACTION_OTA);
        appendLog("OTA aborted: " + reason);
        setStatus("固件升级失败: " + reason);
        if (wasActive && (gatt != null) && (cmdChar != null)) {
            writeCommand(new byte[]{0x32});
        }
    }

    private void cancelOtaReconnect() {
        otaReconnectPending = false;
        otaReconnectAttempts = 0;
        otaReconnectGeneration++;
    }

    private void scheduleOtaReconnect(long delayMs) {
        if (!otaReconnectPending) {
            return;
        }
        final int generation = ++otaReconnectGeneration;
        handler.postDelayed(() -> {
            if (generation != otaReconnectGeneration || !otaReconnectPending) {
                return;
            }
            reconnectAfterOta();
        }, delayMs);
    }

    private void reconnectAfterOta() {
        if (!otaReconnectPending) {
            return;
        }
        if (target == null) {
            cancelOtaReconnect();
            hideOtaProgressDialog();
            setStatus("无法重连设备，请重新搜索设备");
            showScanningPageAndStart();
            return;
        }
        if (gatt != null) {
            appendLog("closing old link before OTA reconnect");
            closeGatt();
        }
        appendLog("reconnect after OTA reboot");
        setStatus("正在重新连接升级后的设备...");
        final int generation = otaReconnectGeneration;
        connect();
        handler.postDelayed(() -> {
            if (!otaReconnectPending || (otaReconnectGeneration != generation)) {
                return;
            }
            appendLog("OTA reconnect timeout");
            otaReconnectAttempts++;
            if (otaReconnectAttempts >= 3) {
                appendLog("OTA reconnect failed after retries");
                onOtaReconnectFailed("timeout");
            } else {
                if (gatt != null) {
                    closeGatt();
                }
                setStatus("重新连接失败，正在重试...");
                updateOtaProgressDialog(100, "设备已重启，正在重新连接（重试 "
                        + otaReconnectAttempts + "）...");
                scheduleOtaReconnect(2500);
            }
        }, 12000L);
    }

    private void onOtaReconnectFailed(String reason) {
        if (!otaReconnectPending) {
            return;
        }
        appendLog("OTA reconnect failed: " + reason);
        cancelOtaReconnect();
        hideOtaProgressDialog();
        setStatus("自动重连失败，请重新搜索设备");
        if (gatt != null) {
            closeGatt();
        }
        showScanningPageAndStart();
    }

    private static int versionPart(String[] parts, int index) {
        if ((parts == null) || (index >= parts.length)) {
            return 0;
        }
        String value = parts[index].trim().replaceAll("[^0-9]", "");
        if (value.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return 0;
        }
    }

    private static int compareFirmwareVersions(String left, String right) {
        String[] lp = (left == null ? "" : left.trim()).split("\\.");
        String[] rp = (right == null ? "" : right.trim()).split("\\.");
        for (int i = 0; i < 3; i++) {
            int l = versionPart(lp, i);
            int r = versionPart(rp, i);
            if (l != r) {
                return (l < r) ? -1 : 1;
            }
        }
        return 0;
    }

    private static FirmwareInfo parseFirmwareInfo(String jsonText) throws Exception {
        JSONObject obj = new JSONObject(jsonText);
        FirmwareInfo info = new FirmwareInfo();
        info.version = obj.optString("version", "").trim();
        if (!info.version.matches("^\\d+\\.\\d+\\.\\d+$")) {
            throw new IllegalArgumentException("响应缺少有效的固件版本号");
        }
        info.sizeBytes = obj.optLong("size_bytes", 0L);
        info.sha256 = obj.optString("sha256", "").trim();
        info.notes = obj.optString("notes", "").trim();
        info.downloadUrl = obj.optString("download_url", "").trim();
        if (info.downloadUrl.isEmpty()) {
            throw new IllegalArgumentException("响应缺少 download_url");
        }
        return info;
    }

    private static String sha256Hex(byte[] data) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(data);
        StringBuilder builder = new StringBuilder(hash.length * 2);
        for (byte b : hash) {
            builder.append(String.format(Locale.US, "%02x", b & 0xFF));
        }
        return builder.toString();
    }

    private void queryFirmwareUpgrade() {
        if (otaQueryBusy) {
            setStatus("正在查询固件升级，请稍候");
            return;
        }
        if ((gatt == null) || (cmdChar == null) || (dataChar == null)) {
            setStatus("请先连接设备");
            return;
        }
        if (isTransferBusy() || (activeBleKind != BLE_ACTION_NONE)) {
            setStatus("正在与设备通信，请稍候");
            return;
        }
        if ((deviceFwVersion == null) || deviceFwVersion.isEmpty()) {
            setStatus("尚未读取设备固件版本，请稍候重试");
            return;
        }
        final String base = getCloudBaseUrl();
        if (base == null) {
            return;
        }
        otaQueryBusy = true;
        if (otaUpgradeButton != null) {
            otaUpgradeButton.setLoading(true);
        }
        setStatus("正在查询固件升级...");
        final String checkUrl = resolveCloudUrl(base, "/api/firmware/latest");
        appendLog("firmware update check: GET " + checkUrl);
        cloudExecutor.execute(() -> {
            try {
                byte[] body = httpGetBytes(checkUrl, 64 * 1024);
                final FirmwareInfo info = parseFirmwareInfo(
                        new String(body, StandardCharsets.UTF_8));
                handler.post(() -> {
                    if (isDestroyed()) {
                        return;
                    }
                    otaQueryBusy = false;
                    if (otaUpgradeButton != null) {
                        otaUpgradeButton.setLoading(false);
                    }
                    if ((gatt == null) || (cmdChar == null) || (dataChar == null)) {
                        setStatus("设备已断开");
                        return;
                    }
                    String current = deviceFwVersion;
                    if (compareFirmwareVersions(info.version, current) > 0) {
                        appendLog("firmware update available: latest=" + info.version
                                + " current=" + current + " size=" + info.sizeBytes
                                + " sha256=" + info.sha256);
                        setStatus("发现新固件 v" + info.version + "，确认后开始升级");
                        showFirmwareUpdateConfirmDialog(info, current);
                    } else {
                        appendLog("firmware already latest: current=" + current
                                + " latest=" + info.version);
                        setStatus("当前固件已是最新版本 v" + current);
                        new AlertDialog.Builder(this)
                                .setTitle("固件已是最新")
                                .setMessage("设备当前固件：v" + current
                                        + "\n云端最新固件：v" + info.version
                                        + "\n无需升级。")
                                .setPositiveButton("知道了", null)
                                .show();
                    }
                });
            } catch (Exception e) {
                final String message = (e.getMessage() != null)
                        ? e.getMessage() : e.toString();
                handler.post(() -> {
                    if (isDestroyed()) {
                        return;
                    }
                    otaQueryBusy = false;
                    if (otaUpgradeButton != null) {
                        otaUpgradeButton.setLoading(false);
                    }
                    appendLog("firmware update check failed: " + message);
                    setStatus("查询固件升级失败: " + message);
                    new AlertDialog.Builder(this)
                            .setTitle("查询固件升级失败")
                            .setMessage(message)
                            .setPositiveButton("知道了", null)
                            .show();
                });
            }
        });
    }

    private void showFirmwareUpdateConfirmDialog(final FirmwareInfo info,
                                                 String currentVersion) {
        StringBuilder message = new StringBuilder();
        message.append("设备当前版本：v").append(currentVersion)
                .append("\n云端最新版本：v").append(info.version);
        if (info.sizeBytes > 0) {
            message.append("\n固件大小：").append(formatBytes(info.sizeBytes));
        }
        if (!info.notes.isEmpty()) {
            message.append("\n更新说明：").append(info.notes);
        }
        message.append("\n\n点击“开始升级”后，会先把固件从云端下载到手机本地并校验，"
                + "再通过 BLE 写入设备。升级期间请保持手机靠近设备，不要断开连接或断电，"
                + "完成后设备自动重启并重连。");
        new AlertDialog.Builder(this)
                .setTitle("发现新固件")
                .setMessage(message.toString())
                .setPositiveButton("开始升级", (dialog, which) ->
                        beginFirmwareServerUpgrade(info))
                .setNegativeButton("取消", null)
                .show();
    }

    private void beginFirmwareServerUpgrade(final FirmwareInfo info) {
        if ((gatt == null) || (cmdChar == null) || (dataChar == null)) {
            setStatus("请先连接设备");
            return;
        }
        if (isTransferBusy() || (activeBleKind != BLE_ACTION_NONE)) {
            setStatus("正在与设备通信，请稍候");
            return;
        }
        final String base = getCloudBaseUrl();
        if (base == null) {
            return;
        }
        if ((info.sizeBytes > 0) && (info.sizeBytes > otaMaxSize)) {
            new AlertDialog.Builder(this)
                    .setTitle("固件文件过大")
                    .setMessage("云端固件大小 " + formatBytes(info.sizeBytes)
                            + " 超过设备允许的最大 OTA 大小 " + formatBytes(otaMaxSize)
                            + "，无法升级。")
                    .setPositiveButton("知道了", null)
                    .show();
            return;
        }
        final String url = resolveCloudUrl(base, info.downloadUrl);
        final int dialogToken = showOtaProgressDialog("正在从服务器下载固件...");
        otaBasePercent = 0;
        final int maxSize = otaMaxSize;
        appendLog("firmware download: GET " + url + " size=" + info.sizeBytes
                + " sha256=" + info.sha256);
        cloudExecutor.execute(() -> {
            final File target = new File(getCacheDir(), "wordcard-firmware-update.bin");
            try {
                final byte[] data = downloadFirmwareToFile(url, target, info,
                        dialogToken, maxSize);
                handler.post(() -> {
                    if (isDestroyed()) {
                        return;
                    }
                    if (dialogToken != otaDialogToken) {
                        return;
                    }
                    if ((gatt == null) || (cmdChar == null) || (dataChar == null)) {
                        hideOtaProgressDialog();
                        setStatus("设备已断开，升级已取消");
                        return;
                    }
                    CRC32 crc = new CRC32();
                    crc.update(data);
                    final long crcValue = crc.getValue() & 0xFFFFFFFFL;
                    final String crcText = String.format(Locale.US, "%08X", crcValue);
                    appendLog("firmware downloaded: file=" + target.getAbsolutePath()
                            + " bytes=" + data.length + " crc32=" + crcText);
                    updateOtaProgressDialog(28, "固件下载完成，正在准备升级...");
                    otaBasePercent = 30;
                    startOtaUpload("wordcard-" + info.version + ".bin", data, crcValue);
                });
            } catch (Exception e) {
                final String message = (e.getMessage() != null)
                        ? e.getMessage() : e.toString();
                handler.post(() -> {
                    if (isDestroyed()) {
                        return;
                    }
                    if (dialogToken != otaDialogToken) {
                        return;
                    }
                    hideOtaProgressDialog();
                    appendLog("firmware download failed: " + message);
                    setStatus("固件下载失败: " + message);
                    new AlertDialog.Builder(this)
                            .setTitle("固件下载失败")
                            .setMessage(message)
                            .setPositiveButton("知道了", null)
                            .show();
                });
            }
        });
    }

    private byte[] downloadFirmwareToFile(String url, File target,
                                          FirmwareInfo info, int dialogToken,
                                          int maxSize) throws Exception {
        HttpURLConnection conn = null;
        InputStream stream = null;
        FileOutputStream fileOut = null;
        try {
            conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setConnectTimeout(CLOUD_HTTP_TIMEOUT_MS);
            conn.setReadTimeout(30000);
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/octet-stream");
            conn.setUseCaches(false);
            int code = conn.getResponseCode();
            if ((code < 200) || (code >= 300)) {
                stream = conn.getErrorStream();
                byte[] errBody = readStreamBounded(stream, 4096);
                String text = new String(errBody, StandardCharsets.UTF_8).trim();
                if (text.length() > 160) {
                    text = text.substring(0, 160);
                }
                throw new IllegalStateException("HTTP " + code
                        + (text.isEmpty() ? "" : (": " + text)));
            }
            long contentLength = conn.getContentLengthLong();
            long total = (contentLength > 0) ? contentLength : info.sizeBytes;
            if ((total > 0) && (total > maxSize)) {
                throw new IllegalArgumentException("固件超过设备最大 OTA 大小 "
                        + formatBytes(maxSize));
            }
            stream = conn.getInputStream();
            fileOut = new FileOutputStream(target, false);
            ByteArrayOutputStream dataOut = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            int totalRead = 0;
            int lastPercent = -1;
            while ((read = stream.read(buffer)) > 0) {
                if (dialogToken != otaDialogToken) {
                    throw new IllegalStateException("升级已取消");
                }
                if ((totalRead + read) > maxSize) {
                    throw new IllegalArgumentException("固件超过设备最大 OTA 大小 "
                            + formatBytes(maxSize));
                }
                dataOut.write(buffer, 0, read);
                fileOut.write(buffer, 0, read);
                totalRead += read;
                if (total > 0) {
                    int percent = (int) Math.min(25L,
                            ((long) totalRead * 25L) / total);
                    if (percent != lastPercent) {
                        lastPercent = percent;
                        updateOtaProgressDialog(percent, "正在从服务器下载固件...");
                    }
                }
            }
            fileOut.flush();
            if ((contentLength > 0) && (totalRead != contentLength)) {
                throw new IllegalStateException("固件下载不完整");
            }
            if ((info.sizeBytes > 0) && (totalRead != info.sizeBytes)) {
                throw new IllegalStateException("固件大小与服务器不一致");
            }
            byte[] data = dataOut.toByteArray();
            if (data.length < 64) {
                throw new IllegalArgumentException("固件文件过小");
            }
            if (info.sha256.matches("^[0-9a-fA-F]{64}$")) {
                String actual = sha256Hex(data);
                if (!actual.equalsIgnoreCase(info.sha256)) {
                    throw new IllegalStateException("固件 SHA256 校验失败");
                }
            }
            if (dialogToken != otaDialogToken) {
                throw new IllegalStateException("升级已取消");
            }
            updateOtaProgressDialog(25, "固件下载完成，正在校验...");
            return data;
        } finally {
            if (fileOut != null) {
                try {
                    fileOut.close();
                } catch (Exception ignored) {
                }
            }
            if (stream != null) {
                try {
                    stream.close();
                } catch (Exception ignored) {
                }
            }
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private void startOtaUpload(String fileName, byte[] payload, long crcValue) {
        if ((gatt == null) || (dataChar == null) || (cmdChar == null)) {
            failOta("设备已断开");
            return;
        }
        if (isTransferBusy()) {
            failOta("正在传输中，请稍候");
            return;
        }
        if ((payload == null) || (payload.length < 64) ||
                (payload.length > otaMaxSize)) {
            failOta("固件文件大小无效");
            return;
        }
        if (!beginBleAction(otaUpgradeButton, BLE_ACTION_OTA, 60000L)) {
            failOta("设备正忙，请稍候重试");
            return;
        }
        otaPayload = payload;
        otaFileName = (fileName == null) ? "" : fileName;
        otaCrc = crcValue & 0xFFFFFFFFL;
        otaOffset = 0;
        otaChunkLength = 0;
        otaChunkInFlight = false;
        otaBeginWritten = false;
        otaBeginResponse = false;
        otaState = OTA_WAIT_BEGIN;
        appendLog("OTA download: file=" + otaFileName + " bytes=" + payload.length
                + " crc32=" + String.format(Locale.US, "%08X", otaCrc));
        setStatus("正在准备固件升级（擦除备用区）...");
        lastOtaProgressPercent = otaBasePercent;
        updateOtaProgressDialog(otaBasePercent, "正在准备固件升级（擦除备用区）...");
        writeCommand(new byte[]{0x30,
                (byte) (payload.length & 0xFF),
                (byte) ((payload.length >> 8) & 0xFF),
                (byte) ((payload.length >> 16) & 0xFF),
                (byte) ((payload.length >> 24) & 0xFF),
                (byte) (otaCrc & 0xFF),
                (byte) ((otaCrc >> 8) & 0xFF),
                (byte) ((otaCrc >> 16) & 0xFF),
                (byte) ((otaCrc >> 24) & 0xFF)});
    }

    private void sendNextOtaChunk() {
        if (otaState != OTA_SENDING) {
            return;
        }
        if ((otaPayload == null) || (otaOffset >= otaPayload.length)) {
            otaState = OTA_WAIT_END;
            handler.postDelayed(() -> {
                if ((gatt != null) && (otaState == OTA_WAIT_END)) {
                    writeCommand(new byte[]{0x31});
                }
            }, 50);
            return;
        }
        int length = Math.min(Math.min(currentMtu - 3, 240),
                otaPayload.length - otaOffset);
        byte[] chunk = Arrays.copyOfRange(otaPayload, otaOffset,
                otaOffset + length);
        otaChunkLength = length;
        otaChunkInFlight = true;
        dataChar.setWriteType(BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT);
        dataChar.setValue(chunk);
        try {
            if (!gatt.writeCharacteristic(dataChar)) {
                otaChunkInFlight = false;
                failOta("data write returned false");
            }
        } catch (SecurityException e) {
            otaChunkInFlight = false;
            failOta("data write exception");
        }
    }

    private void handleOtaDataWrite(int status) {
        if ((otaState != OTA_SENDING) || !otaChunkInFlight) {
            return;
        }
        if (status != BluetoothGatt.GATT_SUCCESS) {
            otaChunkInFlight = false;
            failOta("data write status=" + status);
            return;
        }
        int previousOffset = otaOffset;
        otaOffset += otaChunkLength;
        otaChunkInFlight = false;
        if (otaPayload != null) {
            int span = Math.max(1, 99 - otaBasePercent);
            int percent = otaBasePercent + (int) Math.min((long) span,
                    ((long) otaOffset * span) / otaPayload.length);
            if (percent != lastOtaProgressPercent) {
                lastOtaProgressPercent = percent;
                updateOtaProgressDialog(percent, "正在传输固件...");
            }
        }
        if (((otaOffset / 4096) != (previousOffset / 4096)) ||
                (otaOffset >= otaPayload.length)) {
            appendLog("OTA uploaded " + otaOffset + "/" + otaPayload.length);
            rearmBleActionTimeout(BLE_ACTION_OTA, 20000L);
        }
        handler.postDelayed(this::sendNextOtaChunk, 40);
    }

    private void uploadScreenImage() {
        if ((gatt == null) || (cmdChar == null) || (dataChar == null)) {
            setStatus("Not connected");
            return;
        }
        if (isTransferBusy()) {
            setStatus("正在传输中，请稍候");
            return;
        }
        if ((pendingScreenBytes == null) ||
                (pendingScreenBytes.length != MEDIA_PAGE_BYTES)) {
            setStatus("请先选择图片或使用涂鸦画板生成图片");
            return;
        }
        if (!beginBleAction(uploadScreensaverButton,
                BLE_ACTION_UPLOAD_SCREENSAVER, 60000L)) {
            return;
        }
        mediaState = MEDIA_WAIT_BEGIN;
        mediaPayload = pendingScreenBytes;
        mediaOffset = 0;
        mediaChunkLength = 0;
        mediaChunkInFlight = false;
        mediaBeginWritten = false;
        mediaBeginResponse = false;
        appendLog("upload screensaver image: " + MEDIA_PAGE_BYTES + " bytes");
        setStatus("正在上传屏保图片...");
        writeCommand(new byte[]{0x20,
                (byte) (MEDIA_PAGE_BYTES & 0xFF),
                (byte) ((MEDIA_PAGE_BYTES >> 8) & 0xFF)});
    }

    private void deleteScreenImage() {
        if ((gatt == null) || (cmdChar == null)) {
            setStatus("Not connected");
            return;
        }
        if (isTransferBusy()) {
            setStatus("正在传输中，请稍候");
            return;
        }
        if (!beginBleAction(deleteScreenImageButton,
                BLE_ACTION_DELETE_SCREENSAVER, 8000L)) {
            return;
        }
        appendLog("delete custom screensaver image");
        setStatus("正在恢复默认屏保...");
        writeCommand(new byte[]{0x22});
    }

    private void sendNextMediaChunk() {
        if (mediaState != MEDIA_SENDING) {
            return;
        }
        if ((mediaPayload == null) || (mediaOffset >= mediaPayload.length)) {
            mediaState = MEDIA_WAIT_END;
            handler.postDelayed(() -> {
                if ((gatt != null) && (mediaState == MEDIA_WAIT_END)) {
                    writeCommand(new byte[]{0x21});
                }
            }, 50);
            return;
        }
        int length = Math.min(Math.min(currentMtu - 3, 240),
                mediaPayload.length - mediaOffset);
        byte[] chunk = Arrays.copyOfRange(mediaPayload, mediaOffset,
                mediaOffset + length);
        mediaChunkLength = length;
        mediaChunkInFlight = true;
        dataChar.setWriteType(BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT);
        dataChar.setValue(chunk);
        try {
            if (!gatt.writeCharacteristic(dataChar)) {
                mediaChunkInFlight = false;
                failMedia("data write returned false");
            }
        } catch (SecurityException e) {
            mediaChunkInFlight = false;
            failMedia("data write exception");
        }
    }

    private void handleMediaDataWrite(int status) {
        if ((mediaState != MEDIA_SENDING) || !mediaChunkInFlight) {
            return;
        }
        if (status != BluetoothGatt.GATT_SUCCESS) {
            mediaChunkInFlight = false;
            failMedia("data write status=" + status);
            return;
        }
        mediaOffset += mediaChunkLength;
        mediaChunkInFlight = false;
        if (((mediaOffset % 240) == 0) ||
                (mediaOffset >= mediaPayload.length)) {
            rearmBleActionTimeout(BLE_ACTION_UPLOAD_SCREENSAVER, 15000L);
        }
        if (((mediaOffset % 200) == 0) ||
                (mediaOffset >= mediaPayload.length)) {
            appendLog("uploaded " + mediaOffset + "/" + mediaPayload.length);
        }
        handler.postDelayed(this::sendNextMediaChunk, 40);
    }

    private void pickScreenImage() {
        if (isTransferBusy()) {
            setStatus("正在传输中，请稍候");
            return;
        }
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        try {
            startActivityForResult(intent, REQ_PICK_SCREEN_IMAGE);
        } catch (Exception e) {
            appendLog("open image picker failed: " + e);
            setStatus("无法打开图片选择器");
        }
    }

    @SuppressWarnings("deprecation")
    private void openDrawActivity() {
        if (isTransferBusy()) {
            setStatus("正在传输中，请稍候");
            return;
        }
        Intent intent = new Intent(this, DrawActivity.class);
        try {
            startActivityForResult(intent, REQ_DRAW_SCREEN_IMAGE);
        } catch (Exception e) {
            appendLog("open drawing board failed: " + e);
            setStatus("无法打开涂鸦画板");
        }
    }

    private Bitmap decodeSquareBitmap(Uri uri, int size) throws Exception {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream input = getContentResolver().openInputStream(uri)) {
            if (input == null) {
                throw new IllegalStateException("无法读取图片");
            }
            BitmapFactory.decodeStream(input, null, bounds);
        }
        if ((bounds.outWidth <= 0) || (bounds.outHeight <= 0)) {
            throw new IllegalArgumentException("无法解码图片");
        }
        int minSide = Math.min(bounds.outWidth, bounds.outHeight);
        int sample = 1;
        while ((minSide / (sample * 2)) >= size) {
            sample *= 2;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sample;
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        Bitmap decoded;
        try (InputStream input = getContentResolver().openInputStream(uri)) {
            if (input == null) {
                throw new IllegalStateException("无法读取图片");
            }
            decoded = BitmapFactory.decodeStream(input, null, options);
        }
        if (decoded == null) {
            throw new IllegalArgumentException("无法解码图片");
        }
        int side = Math.min(decoded.getWidth(), decoded.getHeight());
        int x = (decoded.getWidth() - side) / 2;
        int y = (decoded.getHeight() - side) / 2;
        Bitmap cropped = Bitmap.createBitmap(decoded, x, y, side, side);
        if (cropped != decoded) {
            decoded.recycle();
        }
        Bitmap scaled = Bitmap.createScaledBitmap(cropped, size, size, true);
        if (scaled != cropped) {
            cropped.recycle();
        }
        return scaled;
    }

    private void updateScreenPreview() {
        if (screenPreviewView == null) {
            return;
        }
        if (pendingScreenSource == null) {
            pendingScreenBytes = null;
            runOnUiThread(() -> {
                screenPreviewView.setImageDrawable(null);
                screenPreviewView.setVisibility(View.GONE);
            });
            return;
        }
        boolean dither = (screenDitherView == null) || screenDitherView.isChecked();
        Bitmap mono = makeMonochromeBitmap(pendingScreenSource, dither);
        pendingScreenBytes = packMonochrome(mono);
        Bitmap preview = Bitmap.createScaledBitmap(mono,
                MEDIA_WIDTH * 2, MEDIA_HEIGHT * 2, false);
        mono.recycle();
        runOnUiThread(() -> {
            screenPreviewView.setImageBitmap(preview);
            screenPreviewView.setVisibility(View.VISIBLE);
        });
    }

    private Bitmap makeMonochromeBitmap(Bitmap source, boolean dither) {
        Bitmap src = source;
        if ((source.getWidth() != MEDIA_WIDTH) ||
                (source.getHeight() != MEDIA_HEIGHT)) {
            src = Bitmap.createScaledBitmap(source, MEDIA_WIDTH, MEDIA_HEIGHT, true);
        }
        int width = MEDIA_WIDTH;
        int height = MEDIA_HEIGHT;
        int[] pixels = new int[width * height];
        src.getPixels(pixels, 0, width, 0, 0, width, height);
        if (src != source) {
            src.recycle();
        }
        double[] gray = new double[width * height];
        for (int i = 0; i < gray.length; i++) {
            int p = pixels[i];
            int r = (p >> 16) & 0xFF;
            int g = (p >> 8) & 0xFF;
            int b = p & 0xFF;
            gray[i] = 0.299 * r + 0.587 * g + 0.114 * b;
        }
        int[] outPixels = new int[width * height];
        if (dither) {
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int idx = y * width + x;
                    double old = gray[idx];
                    boolean black = old < 128.0;
                    double newValue = black ? 0.0 : 255.0;
                    double error = old - newValue;
                    outPixels[idx] = black ? Color.BLACK : Color.WHITE;
                    if (x + 1 < width) {
                        gray[idx + 1] += error * 7.0 / 16.0;
                    }
                    if (y + 1 < height) {
                        if (x > 0) {
                            gray[idx + width - 1] += error * 3.0 / 16.0;
                        }
                        gray[idx + width] += error * 5.0 / 16.0;
                        if (x + 1 < width) {
                            gray[idx + width + 1] += error * 1.0 / 16.0;
                        }
                    }
                }
            }
        } else {
            for (int i = 0; i < outPixels.length; i++) {
                outPixels[i] = (gray[i] < 128.0) ? Color.BLACK : Color.WHITE;
            }
        }
        Bitmap output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        output.setPixels(outPixels, 0, width, 0, 0, width, height);
        return output;
    }

    private byte[] packMonochrome(Bitmap bitmap) {
        int width = MEDIA_WIDTH;
        int height = MEDIA_HEIGHT;
        int[] pixels = new int[width * height];
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);
        byte[] packed = new byte[MEDIA_PAGE_BYTES];
        int rowBytes = width / 8;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int p = pixels[y * width + x];
                int r = (p >> 16) & 0xFF;
                int g = (p >> 8) & 0xFF;
                int b = p & 0xFF;
                int luminance = (299 * r + 587 * g + 114 * b) / 1000;
                if (luminance < 128) {
                    packed[y * rowBytes + (x / 8)] |=
                            (byte) (0x80 >> (x % 8));
                }
            }
        }
        return packed;
    }

    private void failBookUpload(String message) {
        setStatus(message);
        if (cloudBookDownloading) {
            failCloudBookDownload(cloudBookDialogToken, message);
        }
    }

    private void startBookUpload(ImportedBook book, LoadingButton actionButton) {
        if (book == null) {
            failBookUpload("没有词书数据");
            return;
        }
        if ((gatt == null) || (dataChar == null) || (cmdChar == null)) {
            failBookUpload("设备已断开，无法下载词书");
            return;
        }
        if (isTransferBusy()) {
            failBookUpload("正在传输中，请稍候");
            return;
        }
        byte[] data;
        try {
            data = buildBookPackage(book.title, book.words, book.uid, book.imageUrl);
        } catch (Exception e) {
            String message = (e.getMessage() != null) ? e.getMessage() : e.toString();
            appendLog("build package failed: " + message);
            failBookUpload("无法下载: " + message);
            return;
        }
        if (!beginBleAction(actionButton, BLE_ACTION_BOOK_UPLOAD, 60000L)) {
            failBookUpload("正在与设备通信，请稍候");
            return;
        }
        if (cloudBookDownloading) {
            updateCloudBookDialogProgress(cloudBookDialogToken, 5,
                    "正在检查设备存储空间...");
        }
        pendingUpload = new PendingUpload();
        pendingUpload.title = book.title;
        pendingUpload.wordCount = book.words.size();
        pendingUpload.data = data;
        appendLog("checking storage: package=" + data.length + " bytes");
        setStatus("正在检查存储空间...");
        requestStorageInfo(false);
    }

    private void beginUploadFromPending(PendingUpload pending) {
        clearTitleFetch();
        uploadPackage = pending.data;
        uploadOffset = 0;
        uploadChunkInFlight = false;
        uploadBeginWritten = false;
        uploadBeginResponse = false;
        uploadState = UPLOAD_WAIT_BEGIN;
        appendLog("download package: title=" + pending.title + " words="
                + pending.wordCount + " bytes=" + pending.data.length);
        setStatus("正在下载词书...");
        writeCommand(new byte[]{0x10,
                (byte) (pending.data.length & 0xFF),
                (byte) ((pending.data.length >> 8) & 0xFF),
                (byte) ((pending.data.length >> 16) & 0xFF),
                (byte) ((pending.data.length >> 24) & 0xFF)});
    }

    private static long readU32(byte[] value, int offset) {
        return ((long) (value[offset] & 0xFF))
                | ((long) (value[offset + 1] & 0xFF) << 8)
                | ((long) (value[offset + 2] & 0xFF) << 16)
                | ((long) (value[offset + 3] & 0xFF) << 24);
    }

    private static String formatBytes(long bytes) {
        if (bytes >= 1024L * 1024L) {
            return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
        }
        if (bytes >= 1024L) {
            return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        }
        return bytes + " B";
    }

    private void requestStorageInfo(boolean thenList) {
        if ((gatt == null) || (cmdChar == null)) {
            return;
        }
        storageThenList = thenList;
        writeCommand(new byte[]{0x17});
    }

    private void handleStorageInfo(int status, byte[] value) {
        if ((status != 0) || (value.length < 14)) {
            appendLog("storage info failed status=" + status);
            if (pendingUpload != null) {
                pendingUpload = null;
                if (cloudBookDownloading) {
                    setStatus("获取存储容量失败");
                    failCloudBookDownload(cloudBookDialogToken, "获取设备存储容量失败");
                } else {
                    setStatus("获取存储容量失败");
                    finishBleAction(BLE_ACTION_BOOK_UPLOAD);
                }
                return;
            }
            if (storageThenList) {
                storageThenList = false;
                requestBookList(0);
            }
            return;
        }
        storageTotal = readU32(value, 2);
        storageUsed = readU32(value, 6);
        storageFree = readU32(value, 10);
        storageKnown = true;
        persistDeviceStorage();
        final String summary = "存储空间：可用 " + formatBytes(storageFree)
                + " / 总计 " + formatBytes(storageTotal)
                + "（已用 " + formatBytes(storageUsed) + "）";
        runOnUiThread(() -> {
            if (storageSummaryView != null) {
                storageSummaryView.setText(summary);
            }
        });
        appendLog("storage: total=" + storageTotal + " used=" + storageUsed
                + " free=" + storageFree);
        if (pendingUpload != null) {
            PendingUpload pending = pendingUpload;
            pendingUpload = null;
            if (pending.data.length <= storageFree) {
                beginUploadFromPending(pending);
            } else {
                appendLog("storage insufficient: need=" + pending.data.length
                        + " free=" + storageFree);
                setStatus("存储空间不足：需要 " + pending.data.length
                        + " 字节，可用 " + storageFree + " 字节");
                if (cloudBookDownloading) {
                    failCloudBookDownload(cloudBookDialogToken,
                            "存储空间不足，请删除其他词书后重试", true,
                            pending.data.length, storageFree);
                } else {
                    finishBleAction(BLE_ACTION_BOOK_UPLOAD);
                }
            }
            return;
        }
        if (storageThenList) {
            storageThenList = false;
            handler.post(() -> {
                if (gatt != null) {
                    requestBookList(0);
                }
            });
        }
    }

    private void requestBookList(int offset) {
        if ((gatt == null) || (cmdChar == null)) {
            return;
        }
        if (offset == 0) {
            listFetchActive = true;
            pageBookIds.clear();
            pageBookCounts.clear();
            clearTitleFetch();
        }
        writeCommand(new byte[]{0x13,
                (byte) (offset & 0xFF), (byte) ((offset >> 8) & 0xFF)});
    }

    private void handleResponse(byte[] value) {
        if ((value == null) || (value.length < 2)) {
            return;
        }
        int command = value[0] & 0xFF;
        int status = value[1] & 0xFF;

        if ((command == 0x81) && (status == 0) && (value.length >= 7) &&
                ((value[2] & 0xFF) == 3)) {
            int count = readU16(value, 3);
            int flashKb = readU16(value, 5);
            appendLog("device info: words=" + count + " flash=" + flashKb + " KB");
            setStatus("词书 " + count + " 词 · Flash " + flashKb + " KB");
            finishBleAction(BLE_ACTION_READ_INFO);
            return;
        }

        if (command == 0x82) {
            if (connectRefreshStep == 1) {
                connectRefreshStep = 2;
                handler.post(() -> {
                    if (gatt != null) {
                        writeCommand(new byte[]{0x07});
                    }
                });
            }
            return;
        }

        if (command == 0x86) {
            appendLog("enter screensaver status=" + status);
            setStatus(status == 0 ? "已进入屏保" : "屏保命令失败");
            if (status == 0) {
                setDeviceScreensaverActive(true);
            }
            finishBleAction(BLE_ACTION_ENTER_SCREENSAVER);
            return;
        }

        if (command == 0x87) {
            if ((status == 0) && (value.length >= 5)) {
                boolean enabled = (value[2] & 0xFF) != 0;
                int timeout = (value[3] & 0xFF) | ((value[4] & 0xFF) << 8);
                runOnUiThread(() -> {
                    screensaverEnabledView.setChecked(enabled);
                    screensaverTimeoutView.setText(String.valueOf(timeout));
                });
                appendLog("screensaver: enabled=" + enabled + " timeout=" + timeout + "s");
                if (connectRefreshStep == 2) {
                    connectRefreshStep = 3;
                    handler.post(() -> {
                        if (gatt != null) {
                            writeCommand(new byte[]{0x18});
                        }
                    });
                } else {
                    setStatus("已读取屏保配置");
                }
            } else {
                appendLog("screensaver read failed status=" + status);
                setStatus("读取屏保配置失败");
            }
            finishBleAction(BLE_ACTION_GET_SCREENSAVER);
            return;
        }

        if (command == 0x88) {
            appendLog("screensaver set status=" + status);
            setStatus(status == 0 ? "屏保配置已保存" : "屏保配置无效");
            finishBleAction(BLE_ACTION_SET_SCREENSAVER);
            return;
        }

        if (command == 0x93) {
            if (value.length >= 7) {
                handleBookList(value);
            } else {
                listFetchActive = false;
                appendLog("book list response too short");
                setStatus("获取词书列表失败");
                finishBleAction(BLE_ACTION_BOOK_REFRESH);
            }
            return;
        }

        if (command == 0x95) {
            if (batchDeleting) {
                if (status == 0) {
                    rearmBleActionTimeout(BLE_ACTION_BOOK_DELETE, 10000L);
                    final int deletedId = currentBatchDeleteId;
                    appendLog("book delete complete id=" + deletedId);
                    runOnUiThread(() -> {
                        bookIds.remove(Integer.valueOf(deletedId));
                        bookCounts.remove(deletedId);
                        bookTitles.remove(deletedId);
                        rebuildDeviceBookCards();
                    });
                    handler.postDelayed(this::sendNextBatchDelete, 100);
                } else {
                    appendLog("book delete rejected id=" + currentBatchDeleteId
                            + " status=" + status);
                    setStatus("批量删除失败");
                    batchDeleting = false;
                    pendingDeleteBookIds.clear();
                    currentBatchDeleteId = -1;
                    finishBleAction(BLE_ACTION_BOOK_DELETE);
                    runOnUiThread(this::updateDeviceBooksEditUi);
                    requestBookList(0);
                }
                return;
            }
            if (status == 0) {
                appendLog("book delete complete");
                setStatus("词书已删除");
                handler.postDelayed(() -> requestStorageInfo(true), 700);
            } else {
                appendLog("book delete rejected");
                setStatus("删除失败");
                bookListLoaded = true;
            }
            return;
        }

        if (command == 0x96) {
            handleTitleResponse(value);
            return;
        }

        if (command == 0x99) {
            handleMetaResponse(value);
            return;
        }

        if (command == 0x97) {
            handleStorageInfo(status, value);
            return;
        }

        if (command == 0x98) {
            if ((status == 0) && (value.length >= 9)) {
                int major = value[2] & 0xFF;
                int minor = value[3] & 0xFF;
                int patch = value[4] & 0xFF;
                long maxSize = readU32(value, 5);
                deviceFwVersion = major + "." + minor + "." + patch;
                if ((maxSize >= 1024) && (maxSize <= 1024L * 1024L)) {
                    otaMaxSize = (int) maxSize;
                }
                appendLog("firmware version " + deviceFwVersion
                        + " otaMax=" + otaMaxSize);
                persistDeviceFirmware(deviceFwVersion, otaMaxSize);
            } else {
                appendLog("firmware version query failed status=" + status);
            }
            updateOtaSummary(true);
            if (connectRefreshStep == 3) {
                connectRefreshStep = 0;
                handler.post(() -> {
                    if (gatt != null) {
                        requestStorageInfo(true);
                    }
                });
            } else {
                setStatus(status == 0 ? "已读取固件版本" : "读取固件版本失败");
            }
            finishBleAction(BLE_ACTION_FW_VERSION);
            return;
        }

        if ((uploadState == UPLOAD_WAIT_BEGIN) && (command == 0x90)) {
            if (status == 0) {
                uploadBeginResponse = true;
                if (uploadBeginWritten) {
                    uploadState = UPLOAD_SENDING;
                    handler.postDelayed(this::sendNextUploadChunk, 30);
                }
            } else {
                setStatus("下载被拒绝（空间不足或数据错误）");
                abortUpload("begin rejected: no space");
            }
            return;
        }

        if ((uploadState == UPLOAD_WAIT_END) && (command == 0x91)) {
            uploadState = UPLOAD_IDLE;
            uploadChunkInFlight = false;
            final boolean cloudDownload = cloudBookDownloading;
            final int dialogToken = cloudBookDialogToken;
            if (status == 0) {
                setStatus("词书下载完成");
                appendLog("wordbook upload complete");
                if (cloudDownload) {
                    completeCloudBookDownload(dialogToken);
                }
                handler.postDelayed(() -> requestStorageInfo(true), 700);
            } else {
                setStatus("下载被拒绝（合并空间或数据错误）");
                appendLog("wordbook upload rejected");
                if (cloudDownload) {
                    failCloudBookDownload(dialogToken,
                            "下载被拒绝（合并空间或数据错误）");
                }
            }
            finishBleAction(BLE_ACTION_BOOK_UPLOAD);
            return;
        }

        if (command == 0x92) {
            appendLog("upload abort ack status=" + status);
            return;
        }

        if (command == 0xA0) {
            if (mediaState != MEDIA_WAIT_BEGIN) {
                return;
            }
            if (status == 0) {
                mediaBeginResponse = true;
                if (mediaBeginWritten) {
                    mediaState = MEDIA_SENDING;
                    handler.postDelayed(this::sendNextMediaChunk, 30);
                }
            } else {
                failMedia("begin rejected status=" + status);
            }
            return;
        }

        if (command == 0xA1) {
            if (mediaState != MEDIA_WAIT_END) {
                return;
            }
            resetMediaState();
            finishBleAction(BLE_ACTION_UPLOAD_SCREENSAVER);
            if (status == 0) {
                appendLog("screensaver image uploaded");
                setStatus("屏保图片已保存");
                handler.postDelayed(() -> {
                    if (gatt != null) {
                        requestStorageInfo(false);
                    }
                }, 100);
            } else {
                appendLog("screensaver image rejected status=" + status);
                setStatus("上传被拒绝");
            }
            return;
        }

        if (command == 0xA2) {
            appendLog("screensaver image delete status=" + status);
            setStatus(status == 0 ? "已恢复默认屏保" : "删除屏保图片失败");
            finishBleAction(BLE_ACTION_DELETE_SCREENSAVER);
            if (status == 0) {
                runOnUiThread(() -> {
                    pendingScreenSource = null;
                    updateScreenPreview();
                });
                handler.postDelayed(() -> {
                    if (gatt != null) {
                        requestStorageInfo(false);
                    }
                }, 100);
            }
            return;
        }

        if (command == 0xA6) {
            appendLog("media abort ack status=" + status);
            return;
        }

        if (command == 0xB0) {
            if (otaState != OTA_WAIT_BEGIN) {
                return;
            }
            if (status == 0) {
                otaBeginResponse = true;
                if (otaBeginWritten) {
                    otaState = OTA_SENDING;
                    handler.postDelayed(this::sendNextOtaChunk, 30);
                }
            } else {
                failOta("begin rejected status=" + status);
            }
            return;
        }

        if (command == 0xB1) {
            if (otaState != OTA_WAIT_END) {
                return;
            }
            if (status == 0) {
                otaState = OTA_WAITING_REBOOT;
                otaChunkInFlight = false;
                otaPayload = null;
                appendLog("OTA upload complete, device rebooting");
                setStatus("固件升级完成，等待设备重启...");
                lastOtaProgressPercent = 100;
                updateOtaProgressDialog(100, "升级完成，正在等待设备重启...");
                cancelOtaReconnect();
                otaReconnectPending = true;
                otaReconnectAttempts = 0;
                finishBleAction(BLE_ACTION_OTA);
                // Fallback if Android does not deliver the old link's
                // supervision-timeout disconnect event.
                scheduleOtaReconnect(8000);
            } else {
                failOta("device rejected firmware status=" + status);
            }
            return;
        }

        if (command == 0xB2) {
            appendLog("OTA abort ack status=" + status);
            return;
        }
    }

    private void handleBookList(byte[] value) {
        int status = value[1] & 0xFF;
        if (status != 0) {
            listFetchActive = false;
            appendLog("book list failed status=" + status);
            setStatus("获取词书列表失败");
            finishBleAction(BLE_ACTION_BOOK_REFRESH);
            return;
        }
        int total = (value[2] & 0xFF) | ((value[3] & 0xFF) << 8);
        int offset = (value[4] & 0xFF) | ((value[5] & 0xFF) << 8);
        int pageCount = value[6] & 0xFF;
        if (value.length < (7 + pageCount * 4)) {
            listFetchActive = false;
            finishBleAction(BLE_ACTION_BOOK_REFRESH);
            return;
        }
        if (!listFetchActive || (offset == 0)) {
            pageBookIds.clear();
            pageBookCounts.clear();
            listFetchActive = true;
        }
        for (int i = 0; i < pageCount; i++) {
            int base = 7 + i * 4;
            int id = readU16(value, base);
            int words = readU16(value, base + 2);
            if (!pageBookIds.contains(id)) {
                pageBookIds.add(id);
                pageBookCounts.put(id, words);
            }
        }
        int next = offset + pageCount;
        if ((next < total) && (pageCount > 0)) {
            requestBookList(next);
            return;
        }

        listFetchActive = false;
        bookIds.clear();
        bookIds.addAll(pageBookIds);
        bookCounts.clear();
        bookCounts.putAll(pageBookCounts);
        bookTitles.clear();
        bookUids.clear();
        bookImageUrls.clear();
        StringBuilder summary = new StringBuilder();
        int totalWords = 0;
        for (int id : bookIds) {
            int words = bookCounts.containsKey(id) ? bookCounts.get(id) : 0;
            totalWords += words;
            if (summary.length() > 0) {
                summary.append(", ");
            }
            summary.append("id ").append(id).append("=").append(words).append("词");
        }
        bookListLoaded = true;
        final int bookCount = bookIds.size();
        final int totalWordCount = totalWords;
        persistDeviceBooks(bookCount, totalWordCount);
        final String listSummary = summary.toString();
        runOnUiThread(() -> {
            rebuildDeviceBookCards();
            if (bookSummaryView != null) {
                bookSummaryView.setText(bookCount == 0
                        ? "暂无设备词书"
                        : ("共 " + bookCount + " 本词书 · 合计 " + totalWordCount + " 词"));
            }
            setStatus(bookCount == 0 ? "没有已下载的词书" : "词书列表已更新");
        });
        appendLog("book list total=" + total
                + (listSummary.isEmpty() ? " empty" : " [" + listSummary + "]"));

        clearTitleFetch();
        titleQueue.addAll(bookIds);
        requestNextTitle();
        if (titleQueue.isEmpty() && (titleSlot < 0) && (metaSlot < 0)) {
            commitDeviceBookUidsFromCache();
            finishBleAction(BLE_ACTION_BOOK_REFRESH);
        }
    }

    private void commitDeviceBookUidsFromCache() {
        final Set<String> newUids = new HashSet<>();
        for (String uid : bookUids.values()) {
            if (uid == null) {
                continue;
            }
            String value = uid.trim();
            if (!value.isEmpty()) {
                newUids.add(value);
            }
        }
        runOnUiThread(() -> {
            deviceBookUids.clear();
            deviceBookUids.addAll(newUids);
            if (!cloudBooks.isEmpty()) {
                rebuildCloudBookSections();
            }
        });
    }

    private void syncDeviceBookUidsForCloud() {
        if ((gatt == null) || (cmdChar == null)) {
            return;
        }
        if (isTransferBusy() || (activeBleKind != BLE_ACTION_NONE)) {
            return;
        }
        if (beginBleAction(null, BLE_ACTION_BOOK_REFRESH, 20000L)) {
            requestBookList(0);
        }
    }

    private void requestNextTitle() {
        if ((gatt == null) || (cmdChar == null) || (titleSlot >= 0)) {
            return;
        }
        Integer slot = titleQueue.poll();
        if (slot == null) {
            return;
        }
        titleSlot = slot;
        titleTotal = 0;
        titleOffset = 0;
        titleBytes = new ByteArrayOutputStream();
        handler.post(() -> {
            if ((gatt != null) && (titleSlot == (int) slot)) {
                writeCommand(new byte[]{0x16,
                        (byte) ((int) slot & 0xFF),
                        (byte) (((int) slot >> 8) & 0xFF), 0});
            }
        });
    }

    private void handleTitleResponse(byte[] value) {
        if (titleSlot < 0) {
            return;
        }
        if (value.length < 2) {
            finishTitle("");
            return;
        }
        int status = value[1] & 0xFF;
        if ((status != 0) || (value.length < 4)) {
            finishTitle("");
            return;
        }
        int total = value[2] & 0xFF;
        int offset = value[3] & 0xFF;
        int chunkLen = value.length - 4;
        if ((offset != titleOffset) || (titleBytes == null)) {
            finishTitle("");
            return;
        }
        titleTotal = total;
        if (chunkLen > 0) {
            titleBytes.write(value, 4, chunkLen);
        }
        titleOffset += chunkLen;
        if ((titleOffset >= titleTotal) || (chunkLen == 0)) {
            String title = new String(titleBytes.toByteArray(), StandardCharsets.UTF_8).trim();
            finishTitle(title);
        } else {
            final int slot = titleSlot;
            final int nextOffset = titleOffset;
            handler.post(() -> {
                if ((gatt != null) && (titleSlot == slot) &&
                        (titleOffset == nextOffset)) {
                    writeCommand(new byte[]{0x16,
                            (byte) (slot & 0xFF),
                            (byte) ((slot >> 8) & 0xFF),
                            (byte) nextOffset});
                }
            });
        }
    }

    private void finishTitle(String title) {
        int slot = titleSlot;
        titleSlot = -1;
        titleTotal = 0;
        titleOffset = 0;
        titleBytes = null;
        if (slot >= 0) {
            bookTitles.put(slot, title);
            appendLog("book title id " + slot + ": "
                    + (title.isEmpty() ? "(无标题)" : title));
            runOnUiThread(this::rebuildDeviceBookCards);
            rearmBleActionTimeout(BLE_ACTION_BOOK_REFRESH, 10000L);
            requestBookMeta(slot, BOOK_META_UID);
            return;
        }
        requestNextTitle();
        if (titleQueue.isEmpty() && (titleSlot < 0) && (metaSlot < 0)) {
            finishBleAction(BLE_ACTION_BOOK_REFRESH);
        }
    }

    private void requestBookMeta(int id, int field) {
        if ((gatt == null) || (cmdChar == null)) {
            return;
        }
        metaSlot = id;
        metaField = field;
        metaOffset = 0;
        metaTotal = 0;
        metaBytes = new ByteArrayOutputStream();
        final int offset = 0;
        handler.post(() -> {
            if ((gatt != null) && (metaSlot == id) && (metaField == field) &&
                    (metaOffset == offset)) {
                writeCommand(new byte[]{0x19,
                        (byte) (id & 0xFF),
                        (byte) ((id >> 8) & 0xFF),
                        (byte) field,
                        (byte) (offset & 0xFF),
                        (byte) ((offset >> 8) & 0xFF)});
            }
        });
    }

    private void handleMetaResponse(byte[] value) {
        if (metaSlot < 0) {
            return;
        }
        if ((value.length < 6) || ((value[1] & 0xFF) != 0)) {
            finishBookMetaField("");
            return;
        }
        int total = readU16(value, 2);
        int offset = readU16(value, 4);
        int chunkLen = value.length - 6;
        if (offset != metaOffset) {
            finishBookMetaField("");
            return;
        }
        metaTotal = total;
        if ((chunkLen > 0) && (metaBytes != null)) {
            metaBytes.write(value, 6, chunkLen);
        }
        metaOffset += Math.max(0, chunkLen);
        if ((metaOffset >= metaTotal) || (chunkLen <= 0)) {
            String text = (metaBytes == null) ? ""
                    : new String(metaBytes.toByteArray(), StandardCharsets.UTF_8).trim();
            finishBookMetaField(text);
        } else {
            final int id = metaSlot;
            final int field = metaField;
            final int nextOffset = metaOffset;
            handler.post(() -> {
                if ((gatt != null) && (metaSlot == id) && (metaField == field) &&
                        (metaOffset == nextOffset)) {
                    writeCommand(new byte[]{0x19,
                            (byte) (id & 0xFF),
                            (byte) ((id >> 8) & 0xFF),
                            (byte) field,
                            (byte) (nextOffset & 0xFF),
                            (byte) ((nextOffset >> 8) & 0xFF)});
                }
            });
        }
    }

    private void finishBookMetaField(String text) {
        int slot = metaSlot;
        int field = metaField;
        if (slot < 0) {
            return;
        }
        rearmBleActionTimeout(BLE_ACTION_BOOK_REFRESH, 10000L);
        metaOffset = 0;
        metaTotal = 0;
        metaBytes = null;
        if (field == BOOK_META_UID) {
            if (!text.isEmpty()) {
                bookUids.put(slot, text);
            }
            appendLog("book uid id " + slot + ": "
                    + (text.isEmpty() ? "(无)" : text));
            requestBookMeta(slot, BOOK_META_IMAGE_URL);
            return;
        }
        if (!text.isEmpty()) {
            bookImageUrls.put(slot, text);
        }
        appendLog("book cover id " + slot + ": "
                + (text.isEmpty() ? "(无)" : text));
        metaSlot = -1;
        metaField = 0;
        runOnUiThread(this::rebuildDeviceBookCards);
        requestNextTitle();
        if (titleQueue.isEmpty() && (titleSlot < 0) && (metaSlot < 0)) {
            commitDeviceBookUidsFromCache();
            finishBleAction(BLE_ACTION_BOOK_REFRESH);
        }
    }

    private void sendNextUploadChunk() {
        if (uploadState != UPLOAD_SENDING) {
            return;
        }
        if (uploadOffset >= uploadPackage.length) {
            uploadState = UPLOAD_WAIT_END;
            handler.postDelayed(() -> writeCommand(new byte[]{0x11}), 50);
            return;
        }

        int length = Math.min(Math.min(currentMtu - 3, 240),
                uploadPackage.length - uploadOffset);
        byte[] chunk = Arrays.copyOfRange(uploadPackage, uploadOffset,
                uploadOffset + length);
        uploadChunkLength = length;
        uploadChunkInFlight = true;
        dataChar.setWriteType(BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT);
        dataChar.setValue(chunk);
        try {
            if (!gatt.writeCharacteristic(dataChar)) {
                uploadChunkInFlight = false;
                abortUpload("data write returned false");
            }
        } catch (SecurityException e) {
            uploadChunkInFlight = false;
            abortUpload("data write exception");
        }
    }

    private void handleDataWrite(int status) {
        if ((uploadState != UPLOAD_SENDING) || !uploadChunkInFlight) {
            return;
        }
        if (status != BluetoothGatt.GATT_SUCCESS) {
            uploadChunkInFlight = false;
            abortUpload("data write status=" + status);
            return;
        }
        int previousOffset = uploadOffset;
        uploadOffset += uploadChunkLength;
        uploadChunkInFlight = false;
        if (cloudBookDownloading && (uploadPackage != null) &&
                (uploadPackage.length > 0)) {
            int percent = 5 + (int) Math.min(95L,
                    ((long) uploadOffset * 95L) / uploadPackage.length);
            if (percent > cloudBookDialogProgressSent) {
                updateCloudBookDialogProgress(cloudBookDialogToken, percent,
                        "正在下载词书...");
            }
        }
        if (((uploadOffset / 4096) != (previousOffset / 4096)) ||
                (uploadOffset >= uploadPackage.length)) {
            appendLog("uploaded " + uploadOffset + "/" + uploadPackage.length);
            rearmBleActionTimeout(BLE_ACTION_BOOK_UPLOAD, 15000L);
        }
        handler.postDelayed(this::sendNextUploadChunk, 40);
    }

    private void abortUpload(String reason) {
        final boolean cloudDownload = cloudBookDownloading;
        final int token = cloudBookDialogToken;
        if (uploadState == UPLOAD_IDLE) {
            finishBleAction(BLE_ACTION_BOOK_UPLOAD);
            if (cloudDownload) {
                failCloudBookDownload(token, "词书下载中断，请重试");
            }
            return;
        }
        uploadState = UPLOAD_IDLE;
        uploadChunkInFlight = false;
        uploadBeginWritten = false;
        uploadBeginResponse = false;
        appendLog("upload aborted: " + reason);
        finishBleAction(BLE_ACTION_BOOK_UPLOAD);
        if (cloudDownload) {
            failCloudBookDownload(token, "词书下载中断，请重试");
        }
        if ((gatt != null) && (cmdChar != null)) {
            writeCommand(new byte[]{0x12});
        }
    }

    private static String randomBookUid() {
        return "local-" + UUID.randomUUID().toString().replace("-", "");
    }

    private static String normalizeBookUid(String value) {
        String uid = (value == null) ? "" : value.replace("\u0000", "").trim();
        uid = truncateUtf8(uid, MAX_BOOK_UID_BYTES);
        if (uid.isEmpty()) {
            uid = randomBookUid();
        }
        return uid;
    }

    private static String normalizeBookImageUrl(String value) {
        String url = (value == null) ? "" : value.replace("\u0000", "").trim();
        if (url.isEmpty()) {
            url = DEFAULT_BOOK_IMAGE_URL;
        }
        return truncateUtf8(url, MAX_BOOK_IMAGE_URL_BYTES);
    }

    private byte[] buildBookPackage(String title, List<String[]> words,
                                    String uid, String imageUrl) {
        if (words == null || words.isEmpty()) {
            throw new IllegalArgumentException("没有词条");
        }
        if (words.size() > 65535) {
            throw new IllegalArgumentException("词条数量超过 65535");
        }
        if (words.size() > MAX_TOTAL_WORDS) {
            throw new IllegalArgumentException("词条数 " + words.size()
                    + " 超过固件当前总词数上限 " + MAX_TOTAL_WORDS);
        }
        String bookTitle = truncateUtf8((title == null) ? "" : title.trim(), 48);
        String bookUid = normalizeBookUid(uid);
        String bookImageUrl = normalizeBookImageUrl(imageUrl);

        List<String[]> normalized = new ArrayList<>(words.size());
        TreeSet<Integer> codepoints = new TreeSet<>();
        for (String[] word : words) {
            if ((word == null) || (word.length < 3) ||
                    word[0].trim().isEmpty() || word[2].trim().isEmpty()) {
                throw new IllegalArgumentException("存在缺少单词或释义的词条");
            }
            String text = truncateUtf8(word[0].trim(), MAX_WORD_BYTES);
            String phonetic = truncateUtf8(word[1].trim(), MAX_PHONETIC_BYTES);
            String meaning = truncateUtf8(word[2].trim(), MAX_MEANING_BYTES);
            if (text.isEmpty() || meaning.isEmpty()) {
                throw new IllegalArgumentException("存在缺少单词或释义的词条");
            }
            normalized.add(new String[]{text, phonetic, meaning});
            String all = text + phonetic + meaning;
            for (int i = 0; i < all.length(); ) {
                int cp = all.codePointAt(i);
                if (cp >= 0x2E80) {
                    codepoints.add(cp);
                }
                i += Character.charCount(cp);
            }
        }
        if (codepoints.size() > 65535) {
            throw new IllegalArgumentException("字形数量超过 65535");
        }
        if (codepoints.size() > MAX_TOTAL_GLYPHS) {
            throw new IllegalArgumentException("中文字形过多（" + codepoints.size()
                    + " 个），固件当前最多支持 " + MAX_TOTAL_GLYPHS + " 个不同字形");
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write('W');
        out.write('C');
        out.write('B');
        out.write('1');
        writeU16(out, 3); /* version 3: title + uid + image_url after header */
        writeU16(out, normalized.size());
        writeU16(out, codepoints.size());
        writeU16(out, 0);
        writeUtf8(out, bookTitle);
        writeUtf8(out, bookUid);
        writeUtf8(out, bookImageUrl);

        for (String[] word : normalized) {
            writeUtf8(out, word[0]);
            writeUtf8(out, word[1]);
            writeUtf8(out, word[2]);
        }

        for (int cp : codepoints) {
            writeU32(out, cp);
            out.write(16);
            out.write(16);
            out.write(16);
            out.write(0);
            byte[] bitmap = renderGlyph(cp);
            out.write(bitmap, 0, bitmap.length);
        }

        byte[] data = out.toByteArray();
        appendLog("package: title=" + bookTitle + " uid=" + bookUid
                + " cover=" + bookImageUrl + " words=" + normalized.size()
                + " glyphs=" + codepoints.size() + " bytes=" + data.length);
        return data;
    }

    private static String truncateUtf8(String text, int maxBytes) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        if (text.getBytes(StandardCharsets.UTF_8).length <= maxBytes) {
            return text;
        }
        int usedBytes = 0;
        int index = 0;
        while (index < text.length()) {
            int cp = text.codePointAt(index);
            int charCount = Character.charCount(cp);
            String piece = text.substring(index, index + charCount);
            int pieceBytes = piece.getBytes(StandardCharsets.UTF_8).length;
            if (usedBytes + pieceBytes > maxBytes) {
                break;
            }
            usedBytes += pieceBytes;
            index += charCount;
        }
        return text.substring(0, index);
    }

    private byte[] renderGlyph(int codepoint) {
        Bitmap bitmap = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.BLACK);
        paint.setTextSize(15f);
        paint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(new String(Character.toChars(codepoint)), 8f, 13f, paint);

        byte[] packed = new byte[32];
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int pixel = bitmap.getPixel(x, y);
                if (Color.alpha(pixel) > 80) {
                    packed[y * 2 + (x / 8)] |= (byte) (0x80 >> (x % 8));
                }
            }
        }
        bitmap.recycle();
        return packed;
    }

    private static void writeUtf8(ByteArrayOutputStream out, String text) {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        out.write(bytes, 0, bytes.length);
        out.write(0);
    }

    private static void writeU16(ByteArrayOutputStream out, int value) {
        out.write(value & 0xFF);
        out.write((value >> 8) & 0xFF);
    }

    private static void writeU32(ByteArrayOutputStream out, int value) {
        out.write(value & 0xFF);
        out.write((value >> 8) & 0xFF);
        out.write((value >> 16) & 0xFF);
        out.write((value >> 24) & 0xFF);
    }

    private void pickImportFile(boolean json) {
        if ((gatt == null) || (dataChar == null) || (cmdChar == null)) {
            setStatus("请先连接设备");
            return;
        }
        if (isTransferBusy()) {
            setStatus("正在传输中，请稍候");
            return;
        }
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                "application/json", "text/csv", "text/comma-separated-values",
                "text/plain", "application/octet-stream"});
        try {
            startActivityForResult(intent, json ? REQ_PICK_JSON : REQ_PICK_CSV);
        } catch (Exception e) {
            appendLog("open picker failed: " + e);
            setStatus("无法打开文件选择器");
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if ((resultCode != RESULT_OK) || (data == null)) {
            return;
        }
        if (requestCode == REQ_DRAW_SCREEN_IMAGE) {
            Bitmap bitmap = data.getParcelableExtra("image");
            if (bitmap == null) {
                setStatus("涂鸦结果为空");
                return;
            }
            pendingScreenSource = bitmap;
            if (screenDitherView != null) {
                screenDitherView.setChecked(false);
            }
            updateScreenPreview();
            appendLog("drawn image selected");
            setStatus("已生成涂鸦屏保图片，可点击上传屏保");
            return;
        }
        if (data.getData() == null) {
            return;
        }
        Uri uri = data.getData();
        if (requestCode == REQ_PICK_SCREEN_IMAGE) {
            try {
                pendingScreenSource = decodeSquareBitmap(uri, MEDIA_WIDTH);
                updateScreenPreview();
                appendLog("screensaver image selected");
                setStatus("已选择屏保图片，点击上传屏保");
            } catch (Exception e) {
                String message = (e.getMessage() != null) ? e.getMessage() : e.toString();
                appendLog("load image failed: " + message);
                setStatus("加载图片失败: " + message);
            }
            return;
        }
        if ((requestCode != REQ_PICK_JSON) && (requestCode != REQ_PICK_CSV)) {
            return;
        }
        String fileName = getDisplayName(uri);
        String fallbackTitle = titleFromFilename(fileName);
        try {
            String text = readTextFromUri(uri);
            ImportedBook book = (requestCode == REQ_PICK_JSON)
                    ? parseJsonBook(text, fallbackTitle)
                    : parseCsvBook(text, fallbackTitle);
            appendLog("import " + (requestCode == REQ_PICK_JSON ? "JSON" : "CSV")
                    + ": title=" + book.title + " uid=" + book.uid
                    + " words=" + book.words.size());
            startBookUpload(book, importBookButton);
        } catch (Exception e) {
            String message = (e.getMessage() != null) ? e.getMessage() : e.toString();
            appendLog("import failed: " + message);
            setStatus("导入失败: " + message);
        }
    }

    private String getDisplayName(Uri uri) {
        String name = null;
        try (Cursor cursor = getContentResolver().query(uri,
                new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if ((cursor != null) && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (index >= 0) {
                    name = cursor.getString(index);
                }
            }
        } catch (Exception ignored) {
        }
        if ((name == null) || name.trim().isEmpty()) {
            name = uri.getLastPathSegment();
        }
        return (name == null || name.trim().isEmpty()) ? "导入词书" : name.trim();
    }

    private static String titleFromFilename(String fileName) {
        if (fileName == null) {
            return "导入词书";
        }
        String name = fileName.trim();
        int slash = Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\'));
        if (slash >= 0 && slash + 1 < name.length()) {
            name = name.substring(slash + 1);
        }
        int dot = name.lastIndexOf('.');
        if (dot > 0) {
            name = name.substring(0, dot);
        }
        name = name.trim();
        return name.isEmpty() ? "导入词书" : name;
    }

    private String readTextFromUri(Uri uri) throws Exception {
        try (InputStream input = getContentResolver().openInputStream(uri)) {
            if (input == null) {
                throw new IllegalStateException("无法读取文件");
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = input.read(buffer)) > 0) {
                out.write(buffer, 0, read);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private byte[] readBytesFromUri(Uri uri, int maxBytes) throws Exception {
        try (InputStream input = getContentResolver().openInputStream(uri)) {
            if (input == null) {
                throw new IllegalStateException("无法读取文件");
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            int total = 0;
            while ((read = input.read(buffer)) > 0) {
                total += read;
                if (total > maxBytes) {
                    throw new IllegalArgumentException("固件文件过大（最大 "
                            + maxBytes + " 字节）");
                }
                out.write(buffer, 0, read);
            }
            return out.toByteArray();
        }
    }

    private String getCloudBaseUrl() {
        String url = (cloudUrlView == null) ? "" : cloudUrlView.getText().toString().trim();
        if (url.isEmpty()) {
            url = DEFAULT_CLOUD_BASE_URL;
        }
        while (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            setStatus("云端地址需以 http:// 或 https:// 开头");
            return null;
        }
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit().putString(PREF_CLOUD_BASE_URL, url).apply();
        return url;
    }

    private static String resolveCloudUrl(String base, String path) {
        if (path == null || path.isEmpty()) {
            return base;
        }
        if (path.startsWith("http://") || path.startsWith("https://")) {
            return path;
        }
        return base + (path.startsWith("/") ? path : ("/" + path));
    }

    private static byte[] readStreamBounded(InputStream input, int maxBytes)
            throws Exception {
        if (input == null) {
            return new byte[0];
        }
        try (InputStream in = input) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            int total = 0;
            while ((read = in.read(buffer)) > 0) {
                total += read;
                if (total > maxBytes) {
                    throw new IllegalArgumentException("响应数据过大");
                }
                out.write(buffer, 0, read);
            }
            return out.toByteArray();
        }
    }

    private static byte[] httpGetBytes(String urlText, int maxBytes) throws Exception {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(urlText).openConnection();
            conn.setConnectTimeout(CLOUD_HTTP_TIMEOUT_MS);
            conn.setReadTimeout(CLOUD_HTTP_TIMEOUT_MS);
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");
            conn.setUseCaches(false);
            int code = conn.getResponseCode();
            InputStream stream = (code >= 200 && code < 300)
                    ? conn.getInputStream() : conn.getErrorStream();
            byte[] body = readStreamBounded(stream, maxBytes);
            if (code < 200 || code >= 300) {
                String text = new String(body, StandardCharsets.UTF_8).trim();
                if (text.length() > 160) {
                    text = text.substring(0, 160);
                }
                throw new IllegalStateException("HTTP " + code
                        + (text.isEmpty() ? "" : (": " + text)));
            }
            return body;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private static List<CloudBook> parseCloudBookList(String jsonText) throws Exception {
        JSONObject root = new JSONObject(jsonText);
        JSONArray array = root.optJSONArray("books");
        if (array == null) {
            throw new IllegalArgumentException("响应缺少 books 数组");
        }
        List<CloudBook> books = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = array.optJSONObject(i);
            if (obj == null) {
                continue;
            }
            String id = obj.optString("id", "").trim();
            if (id.isEmpty()) {
                continue;
            }
            CloudBook book = new CloudBook();
            book.id = id;
            book.uid = obj.optString("uid", "").trim();
            book.title = obj.optString("title", id).trim();
            if (book.title.isEmpty()) {
                book.title = id;
            }
            book.category = obj.optString("category", "未分类").trim();
            if (book.category.isEmpty()) {
                book.category = "未分类";
            }
            book.imageUrl = obj.optString("image_url", "").trim();
            book.wordCount = obj.optInt("word_count", 0);
            book.sizeBytes = obj.optLong("size_bytes", 0L);
            String downloadUrl = obj.optString("download_url", "").trim();
            book.downloadUrl = downloadUrl.isEmpty()
                    ? ("/api/books/" + id) : downloadUrl;
            books.add(book);
        }
        return books;
    }

    private static List<String> parseCloudCategoryList(String jsonText) throws Exception {
        JSONObject root = new JSONObject(jsonText);
        JSONArray array = root.optJSONArray("categories");
        List<String> result = new ArrayList<>();
        if (array == null) {
            return result;
        }
        for (int i = 0; i < array.length(); i++) {
            Object item = array.opt(i);
            String name = null;
            if (item instanceof JSONObject) {
                name = ((JSONObject) item).optString("name", "");
            } else if (item instanceof String) {
                name = (String) item;
            }
            if (name == null) {
                continue;
            }
            name = name.trim();
            if (!name.isEmpty() && !result.contains(name)) {
                result.add(name);
            }
        }
        return result;
    }

    private void applyCloudBooks(List<CloudBook> books, List<String> categories) {
        if (cloudPullRefresh != null) {
            cloudPullRefresh.setRefreshing(false);
        }
        coverFailed.clear();
        cloudBooks.clear();
        cloudBooks.addAll(books);
        cloudCategories.clear();
        if (categories != null) {
            for (String category : categories) {
                String name = (category == null) ? "" : category.trim();
                if (!name.isEmpty() && !cloudCategories.contains(name)) {
                    cloudCategories.add(name);
                }
            }
        }
        for (CloudBook book : cloudBooks) {
            if (!cloudCategories.contains(book.category)) {
                cloudCategories.add(book.category);
            }
        }
        expandedCloudCategories.clear();
        if (cloudCategoryContainer != null) {
            rebuildCloudBookSections();
        }
        if (cloudBooks.isEmpty()) {
            if (cloudSummaryView != null) {
                cloudSummaryView.setText("云端暂无词书，下拉页面刷新重试");
            }
        } else {
            if (cloudSummaryView != null) {
                cloudSummaryView.setText("共 " + cloudBooks.size() + " 本词书 · "
                        + cloudCategories.size() + " 个分类 · 下拉顶部刷新 · 点击封面下载到设备");
            }
        }
        StringBuilder detail = new StringBuilder();
        for (CloudBook book : cloudBooks) {
            if (detail.length() > 0) {
                detail.append(", ");
            }
            detail.append(book.id).append("=").append(book.wordCount).append("词");
        }
        appendLog("cloud books: " + (detail.length() == 0 ? "empty" : detail.toString()));
        setStatus("云端词书列表已更新");
    }

    private void rebuildCloudBookSections() {
        if (cloudCategoryContainer == null) {
            return;
        }
        cloudCategoryContainer.removeAllViews();
        if (cloudBooks.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("暂无云端词书，请检查云端地址后在页面顶部下拉刷新");
            empty.setTextSize(13);
            empty.setTextColor(COLOR_MUTED);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(12), dp(36), dp(12), dp(36));
            cloudCategoryContainer.addView(empty, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            return;
        }
        Map<String, List<CloudBook>> grouped = new LinkedHashMap<>();
        for (String category : cloudCategories) {
            grouped.put(category, new ArrayList<>());
        }
        for (CloudBook book : cloudBooks) {
            List<CloudBook> list = grouped.get(book.category);
            if (list == null) {
                list = new ArrayList<>();
                grouped.put(book.category, list);
            }
            list.add(book);
        }
        int colorIndex = 0;
        for (Map.Entry<String, List<CloudBook>> entry : grouped.entrySet()) {
            createCloudCategorySection(entry.getKey(), entry.getValue(), colorIndex++);
        }
    }

    private void createCloudCategorySection(String category, List<CloudBook> books,
                                            int colorIndex) {
        LinearLayout section = addCard(cloudCategoryContainer);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        section.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView title = new TextView(this);
        title.setText(category);
        title.setTextSize(18);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(COLOR_TEXT);
        header.addView(title, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView count = new TextView(this);
        count.setText(books.size() + " 本");
        count.setTextSize(11);
        count.setTextColor(COLOR_MUTED);
        header.addView(count);

        if (books.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("该分类暂无词书");
            empty.setTextSize(12);
            empty.setTextColor(COLOR_MUTED);
            LinearLayout.LayoutParams emptyLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            emptyLp.topMargin = dp(8);
            section.addView(empty, emptyLp);
            return;
        }

        boolean expanded = expandedCloudCategories.contains(category);
        int limit = expanded ? books.size() : Math.min(6, books.size());
        for (int i = 0; i < limit; i += 3) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            rowLp.topMargin = dp(10);
            section.addView(row, rowLp);
            for (int j = 0; j < 3; j++) {
                LinearLayout.LayoutParams cellLp = new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                cellLp.leftMargin = dp(4);
                cellLp.rightMargin = dp(4);
                int index = i + j;
                if (index < limit) {
                    row.addView(createCloudBookCell(books.get(index), colorIndex), cellLp);
                } else {
                    View spacer = new View(this);
                    row.addView(spacer, cellLp);
                }
            }
        }

        if (books.size() > 6) {
            LoadingButton toggle = createButton(expanded ? "收起" : "查看全部",
                    BUTTON_SECONDARY, v -> {
                        if (expandedCloudCategories.contains(category)) {
                            expandedCloudCategories.remove(category);
                        } else {
                            expandedCloudCategories.add(category);
                        }
                        rebuildCloudBookSections();
                    });
            LinearLayout.LayoutParams toggleLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            toggleLp.topMargin = dp(12);
            section.addView(toggle, toggleLp);
        }
    }

    private LinearLayout createCloudBookCell(CloudBook book, int colorIndex) {
        LinearLayout cell = new LinearLayout(this);
        cell.setOrientation(LinearLayout.VERTICAL);
        cell.setClickable(true);
        addPressScale(cell);

        final FrameLayout cover = createBookCoverView(book.title, colorIndex,
                book.imageUrl);
        cell.setOnClickListener(v -> onCloudBookCardClicked(book, colorIndex));
        cell.addView(cover, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(132)));
        if (isCloudBookDownloaded(book)) {
            TextView tag = new TextView(this);
            tag.setText("已下载");
            tag.setTextSize(10);
            tag.setTypeface(Typeface.DEFAULT_BOLD);
            tag.setTextColor(Color.WHITE);
            tag.setPadding(dp(6), dp(2), dp(6), dp(2));
            tag.setBackground(roundedBackground(0xFF16A34A, 8f, 0));
            FrameLayout.LayoutParams tagLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            tagLp.gravity = Gravity.END | Gravity.BOTTOM;
            tagLp.setMargins(0, 0, dp(4), dp(4));
            cover.addView(tag, tagLp);
        }

        TextView title = new TextView(this);
        title.setText(book.title);
        title.setTextSize(12);
        title.setTextColor(COLOR_TEXT);
        title.setMaxLines(1);
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.topMargin = dp(6);
        cell.addView(title, titleLp);

        TextView words = new TextView(this);
        words.setText(book.wordCount + " 词");
        words.setTextSize(10);
        words.setTextColor(COLOR_MUTED);
        cell.addView(words);
        return cell;
    }

    private GradientDrawable bookCoverBackground(int colorIndex) {
        int[] palette = {
                0xFF2563EB, 0xFF0F766E, 0xFF7C3AED, 0xFFDC2626,
                0xFFEA580C, 0xFF0891B2, 0xFF4F46E5, 0xFFBE185D
        };
        int base = palette[Math.floorMod(colorIndex, palette.length)];
        int light = blendColor(base, Color.WHITE, 0.28f);
        int dark = blendColor(base, Color.BLACK, 0.22f);
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{light, dark});
        drawable.setCornerRadius(dp(10));
        return drawable;
    }

    private FrameLayout createBookCoverView(String title, int colorIndex,
                                            String imageUrl) {
        FrameLayout box = new FrameLayout(this);
        box.setBackground(bookCoverBackground(colorIndex));
        box.setClipToOutline(true);

        TextView fallback = new TextView(this);
        fallback.setText(title);
        fallback.setTextSize(13);
        fallback.setTypeface(Typeface.DEFAULT_BOLD);
        fallback.setTextColor(Color.WHITE);
        fallback.setGravity(Gravity.CENTER);
        fallback.setMaxLines(3);
        fallback.setEllipsize(android.text.TextUtils.TruncateAt.END);
        fallback.setPadding(dp(8), dp(8), dp(8), dp(8));
        box.addView(fallback, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setVisibility(View.GONE);
        box.addView(image, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        loadBookCover(image, fallback, imageUrl);
        return box;
    }

    private String getCoverBaseUrl() {
        String url = (cloudUrlView == null) ? ""
                : cloudUrlView.getText().toString().trim();
        if (url.isEmpty()) {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            url = prefs.getString(PREF_CLOUD_BASE_URL, DEFAULT_CLOUD_BASE_URL);
        }
        while (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            return null;
        }
        return url;
    }

    private String resolveBookCoverUrl(String imageUrl) {
        String url = (imageUrl == null) ? "" : imageUrl.trim();
        if (url.isEmpty()) {
            return "";
        }
        if (url.startsWith("http://") || url.startsWith("https://")) {
            return url;
        }
        String base = getCoverBaseUrl();
        if (base == null) {
            return "";
        }
        return base + (url.startsWith("/") ? url : ("/" + url));
    }

    private void showCoverFallback(ImageView image, TextView fallback) {
        image.setVisibility(View.GONE);
        image.setImageDrawable(null);
        fallback.setVisibility(View.VISIBLE);
    }

    private boolean isCloudBookDownloaded(CloudBook book) {
        if ((book == null) || (book.uid == null)) {
            return false;
        }
        String uid = book.uid.trim();
        return !uid.isEmpty() && deviceBookUids.contains(uid);
    }

    private void onCloudBookCardClicked(CloudBook book, int colorIndex) {
        if (isCloudBookDownloaded(book)) {
            new AlertDialog.Builder(this)
                    .setTitle("已下载")
                    .setMessage("《" + book.title + "》已经下载到设备，无需重复下载。")
                    .setPositiveButton("知道了", null)
                    .show();
            return;
        }
        showCloudBookDialog(book, colorIndex);
    }

    private void showCloudBookDialog(CloudBook book, int colorIndex) {
        if ((book == null) || (cloudBookDialogOverlay == null)) {
            return;
        }
        cloudBookDialogToken++;
        cloudBookDownloading = false;
        cloudBookDialogFinishing = false;
        cloudBookDownloadUid = "";
        cloudBookDialogBook = book;
        cloudBookDialogColorIndex = colorIndex;
        cloudBookDialogCoverHolder.removeAllViews();
        FrameLayout cover = createBookCoverView(book.title, colorIndex, book.imageUrl);
        FrameLayout.LayoutParams coverLp = new FrameLayout.LayoutParams(
                dp(112), dp(150));
        coverLp.gravity = Gravity.CENTER;
        cloudBookDialogCoverHolder.addView(cover, coverLp);
        cloudBookDialogTitle.setText(book.title);
        String category = (book.category == null) ? "" : book.category.trim();
        String info = (category.isEmpty() ? "" : (category + " · "))
                + "共 " + book.wordCount + " 个单词";
        cloudBookDialogInfo.setText(info);
        cloudBookDialogStatus.setTextColor(COLOR_MUTED);
        cloudBookDialogStatus.setText("点击“下载词书”保存到设备");
        cloudBookDialogProgressBar.setProgress(0);
        cloudBookDialogPercent.setText("0%");
        cloudBookDialogProgressSent = 0;
        cloudBookDialogProgressRow.setVisibility(View.GONE);
        cloudBookDialogDownloadButton.setText("下载词书");
        cloudBookDialogDownloadButton.setLoading(false);
        cloudBookDialogDownloadButton.setEnabled(true);
        cloudBookDialogBackButton.setEnabled(true);
        cloudBookDialogOverlay.setVisibility(View.VISIBLE);
        cloudBookDialogOverlay.bringToFront();
        cloudBookDialogOverlay.requestFocus();
    }

    private void hideCloudBookDialogInternal() {
        cloudBookDialogToken++;
        cloudBookDownloading = false;
        cloudBookDialogFinishing = false;
        cloudBookDownloadUid = "";
        cloudBookDialogBook = null;
        if (cloudBookDialogOverlay != null) {
            cloudBookDialogOverlay.setVisibility(View.GONE);
        }
    }

    private void closeCloudBookDialog() {
        if (cloudBookDownloading || cloudBookDialogFinishing) {
            return;
        }
        hideCloudBookDialogInternal();
    }

    private void forceCloseCloudBookDialog() {
        hideCloudBookDialogInternal();
    }

    private void setCloudBookDialogStatus(final String text, final int color) {
        if (cloudBookDialogStatus == null) {
            return;
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            cloudBookDialogStatus.setTextColor(color);
            cloudBookDialogStatus.setText(text);
        } else {
            runOnUiThread(() -> {
                if (cloudBookDialogStatus != null) {
                    cloudBookDialogStatus.setTextColor(color);
                    cloudBookDialogStatus.setText(text);
                }
            });
        }
    }

    private void updateCloudBookDialogProgress(final int token, final int percent,
                                               final String status) {
        if ((token != cloudBookDialogToken) || !cloudBookDownloading) {
            return;
        }
        final int clamped = Math.max(0, Math.min(100, percent));
        cloudBookDialogProgressSent = clamped;
        runOnUiThread(() -> {
            if ((token != cloudBookDialogToken) || !cloudBookDownloading) {
                return;
            }
            cloudBookDialogProgressRow.setVisibility(View.VISIBLE);
            cloudBookDialogProgressBar.setProgress(clamped);
            cloudBookDialogPercent.setText(clamped + "%");
            if ((status != null) && (cloudBookDialogStatus != null)) {
                cloudBookDialogStatus.setTextColor(COLOR_MUTED);
                cloudBookDialogStatus.setText(status);
            }
        });
    }

    private void showStorageInsufficientDialog(long needed, long free) {
        if (isDestroyed()) {
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("存储空间不足")
                .setMessage("下载该词书需要 " + formatBytes(needed)
                        + "，设备当前可用 " + formatBytes(free)
                        + "。\n请先在“设备词书”中删除其他词书后重试。")
                .setPositiveButton("知道了", null)
                .show();
    }

    private void failCloudBookDownload(final int token, final String message) {
        failCloudBookDownload(token, message, false, 0L, 0L);
    }

    private void failCloudBookDownload(final int token, final String message,
                                       final boolean storageFull,
                                       final long needed, final long free) {
        if ((token != cloudBookDialogToken) || !cloudBookDownloading) {
            return;
        }
        cloudBookDownloading = false;
        cloudBookDialogFinishing = false;
        finishBleAction(BLE_ACTION_BOOK_UPLOAD);
        runOnUiThread(() -> {
            if (token != cloudBookDialogToken) {
                return;
            }
            cloudBookDialogDownloadButton.setLoading(false);
            cloudBookDialogDownloadButton.setText("下载词书");
            cloudBookDialogDownloadButton.setEnabled(true);
            cloudBookDialogBackButton.setEnabled(true);
            cloudBookDialogProgressRow.setVisibility(View.GONE);
            cloudBookDialogStatus.setTextColor(COLOR_DANGER);
            cloudBookDialogStatus.setText(message);
            if (storageFull) {
                showStorageInsufficientDialog(needed, free);
            }
        });
    }

    private void completeCloudBookDownload(final int token) {
        if ((token != cloudBookDialogToken) || !cloudBookDownloading) {
            return;
        }
        final String uid = cloudBookDownloadUid;
        cloudBookDownloading = false;
        cloudBookDialogFinishing = true;
        runOnUiThread(() -> {
            if (token != cloudBookDialogToken) {
                return;
            }
            cloudBookDialogProgressRow.setVisibility(View.VISIBLE);
            cloudBookDialogProgressBar.setProgress(100);
            cloudBookDialogPercent.setText("100%");
            cloudBookDialogStatus.setTextColor(0xFF16A34A);
            cloudBookDialogStatus.setText("下载完成");
            cloudBookDialogDownloadButton.setLoading(false);
            cloudBookDialogDownloadButton.setText("下载完成");
            cloudBookDialogDownloadButton.setEnabled(false);
            cloudBookDialogBackButton.setEnabled(false);
            if ((uid != null) && !uid.isEmpty()) {
                deviceBookUids.add(uid.trim());
            }
            rebuildCloudBookSections();
            handler.postDelayed(() -> {
                if ((token == cloudBookDialogToken) && cloudBookDialogFinishing) {
                    hideCloudBookDialogInternal();
                }
            }, 900L);
        });
    }

    private void startCloudBookDownloadFromDialog() {
        if (cloudBookDownloading || cloudBookDialogFinishing ||
                (cloudBookDialogBook == null)) {
            return;
        }
        if (isCloudBookDownloaded(cloudBookDialogBook)) {
            setCloudBookDialogStatus("该词书已下载，不能重复下载", COLOR_DANGER);
            return;
        }
        if ((gatt == null) || (cmdChar == null) || (dataChar == null)) {
            setCloudBookDialogStatus("请先连接设备", COLOR_DANGER);
            return;
        }
        if (isTransferBusy() || (activeBleKind != BLE_ACTION_NONE)) {
            setCloudBookDialogStatus("正在与设备通信，请稍候", COLOR_DANGER);
            return;
        }
        final String base = getCloudBaseUrl();
        if (base == null) {
            setCloudBookDialogStatus("云端地址无效，请到调试与日志中修改", COLOR_DANGER);
            return;
        }
        final CloudBook selected = cloudBookDialogBook;
        final int token = cloudBookDialogToken;
        cloudBookDownloading = true;
        cloudBookDialogFinishing = false;
        cloudBookDialogProgressSent = 0;
        cloudBookDownloadUid = "";
        cloudBookDialogDownloadButton.setLoading(true);
        cloudBookDialogBackButton.setEnabled(false);
        cloudBookDialogProgressRow.setVisibility(View.VISIBLE);
        cloudBookDialogProgressBar.setProgress(0);
        cloudBookDialogPercent.setText("0%");
        cloudBookDialogStatus.setTextColor(COLOR_MUTED);
        cloudBookDialogStatus.setText("正在获取云端词书...");
        final String url = resolveCloudUrl(base, selected.downloadUrl);
        cloudBusy = true;
        setStatus("正在下载云端词书: " + selected.title);
        appendLog("cloud download: GET " + url);
        cloudExecutor.execute(() -> {
            try {
                byte[] body = httpGetBytes(url, CLOUD_MAX_RESPONSE_BYTES);
                String text = new String(body, StandardCharsets.UTF_8);
                final ImportedBook book = parseJsonBook(text, selected.title);
                handler.post(() -> {
                    if (isDestroyed()) {
                        return;
                    }
                    cloudBusy = false;
                    if ((token != cloudBookDialogToken) || !cloudBookDownloading) {
                        return;
                    }
                    cloudBookDownloadUid = book.uid;
                    appendLog("cloud book ready: title=" + book.title
                            + " uid=" + book.uid + " words=" + book.words.size());
                    if ((gatt == null) || (cmdChar == null) || (dataChar == null)) {
                        failCloudBookDownload(token, "设备已断开，无法上传云端词书");
                        return;
                    }
                    updateCloudBookDialogProgress(token, 3, "正在生成词书数据...");
                    startBookUpload(book, null);
                });
            } catch (Exception e) {
                final String message = (e.getMessage() != null)
                        ? e.getMessage() : e.toString();
                handler.post(() -> {
                    if (isDestroyed()) {
                        return;
                    }
                    cloudBusy = false;
                    appendLog("cloud download failed: " + message);
                    setStatus("云端下载失败: " + message);
                    failCloudBookDownload(token, "云端下载失败: " + message);
                });
            }
        });
    }

    private void loadBookCover(ImageView image, TextView fallback,
                               String imageUrl) {
        final String resolved = resolveBookCoverUrl(imageUrl);
        if (resolved.isEmpty()) {
            showCoverFallback(image, fallback);
            return;
        }
        Bitmap cached = coverCache.get(resolved);
        if (cached != null) {
            image.setImageBitmap(cached);
            image.setVisibility(View.VISIBLE);
            fallback.setVisibility(View.INVISIBLE);
            return;
        }
        showCoverFallback(image, fallback);
        if (coverFailed.contains(resolved)) {
            return;
        }
        CoverTarget target = new CoverTarget();
        target.image = image;
        target.fallback = fallback;
        List<CoverTarget> waiters = coverWaiters.get(resolved);
        if (waiters != null) {
            waiters.add(target);
            return;
        }
        waiters = new ArrayList<>();
        waiters.add(target);
        coverWaiters.put(resolved, waiters);
        coverLoading.add(resolved);
        coverExecutor.execute(() -> {
            try {
                byte[] bytes = httpGetBytes(resolved, COVER_MAX_BYTES);
                final Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                if (bitmap == null) {
                    throw new IllegalArgumentException("无法解码封面图片");
                }
                handler.post(() -> {
                    if (isDestroyed()) {
                        return;
                    }
                    if (coverCache.size() >= COVER_CACHE_LIMIT) {
                        coverCache.clear();
                    }
                    coverCache.put(resolved, bitmap);
                    coverLoading.remove(resolved);
                    coverFailed.remove(resolved);
                    List<CoverTarget> targets = coverWaiters.remove(resolved);
                    if (targets != null) {
                        for (CoverTarget item : targets) {
                            item.image.setImageBitmap(bitmap);
                            item.image.setVisibility(View.VISIBLE);
                            item.fallback.setVisibility(View.INVISIBLE);
                        }
                    }
                });
            } catch (Exception e) {
                handler.post(() -> {
                    coverLoading.remove(resolved);
                    coverFailed.add(resolved);
                    List<CoverTarget> targets = coverWaiters.remove(resolved);
                    if (targets != null) {
                        for (CoverTarget item : targets) {
                            showCoverFallback(item.image, item.fallback);
                        }
                    }
                });
            }
        });
    }

    private static int blendColor(int color, int target, float ratio) {
        int r = Math.round(Color.red(color) + (Color.red(target) - Color.red(color)) * ratio);
        int g = Math.round(Color.green(color) + (Color.green(target) - Color.green(color)) * ratio);
        int b = Math.round(Color.blue(color) + (Color.blue(target) - Color.blue(color)) * ratio);
        return Color.rgb(r, g, b);
    }

    private void refreshCloudBooks() {
        if (cloudBusy) {
            if (cloudPullRefresh != null) {
                cloudPullRefresh.setRefreshing(false);
            }
            setStatus("正在与云端通信，请稍候");
            return;
        }
        final String base = getCloudBaseUrl();
        if (base == null) {
            if (cloudPullRefresh != null) {
                cloudPullRefresh.setRefreshing(false);
            }
            return;
        }
        syncDeviceBookUidsForCloud();
        cloudBusy = true;
        if (cloudPullRefresh != null) {
            cloudPullRefresh.setRefreshing(true);
        }
        setStatus("正在获取云端词书列表...");
        if (cloudSummaryView != null) {
            cloudSummaryView.setText("正在获取云端词书列表...");
        }
        appendLog("cloud list: GET " + base + "/api/categories + /api/books");
        cloudExecutor.execute(() -> {
            try {
                List<String> categories = new ArrayList<>();
                try {
                    byte[] categoryBody = httpGetBytes(base + "/api/categories", 64 * 1024);
                    categories = parseCloudCategoryList(
                            new String(categoryBody, StandardCharsets.UTF_8));
                    appendLog("cloud categories: " + categories.size());
                } catch (Exception categoryError) {
                    appendLog("cloud categories failed: " + categoryError.getMessage());
                }
                byte[] body = httpGetBytes(base + "/api/books", CLOUD_MAX_RESPONSE_BYTES);
                final List<CloudBook> books = parseCloudBookList(
                        new String(body, StandardCharsets.UTF_8));
                final List<String> serverCategories = categories;
                handler.post(() -> {
                    if (isDestroyed()) {
                        return;
                    }
                    cloudBusy = false;
                    applyCloudBooks(books, serverCategories);
                });
            } catch (Exception e) {
                final String message = (e.getMessage() != null)
                        ? e.getMessage() : e.toString();
                handler.post(() -> {
                    if (isDestroyed()) {
                        return;
                    }
                    cloudBusy = false;
                    if (cloudPullRefresh != null) {
                        cloudPullRefresh.setRefreshing(false);
                    }
                    appendLog("cloud list failed: " + message);
                    setStatus("获取云端词书失败: " + message);
                    if (cloudSummaryView != null) {
                        cloudSummaryView.setText("云端获取失败: " + message);
                    }
                    if (cloudCategoryContainer != null) {
                        cloudCategoryContainer.removeAllViews();
                    }
                });
            }
        });
    }

    @Override
    public void onBackPressed() {
        if ((otaProgressOverlay != null) &&
                (otaProgressOverlay.getVisibility() == View.VISIBLE)) {
            return;
        }
        if ((cloudBookDialogOverlay != null) &&
                (cloudBookDialogOverlay.getVisibility() == View.VISIBLE)) {
            if (!cloudBookDownloading && !cloudBookDialogFinishing) {
                closeCloudBookDialog();
            }
            return;
        }
        if ((usageGuideOverlay != null) &&
                (usageGuideOverlay.getVisibility() == View.VISIBLE)) {
            hideOverlays();
            return;
        }
        if ((deviceBooksOverlay != null) &&
                (deviceBooksOverlay.getVisibility() == View.VISIBLE)) {
            hideOverlays();
            return;
        }
        if ((debugOverlay != null) && (debugOverlay.getVisibility() == View.VISIBLE)) {
            hideOverlays();
            return;
        }
        if ((appUpdateOverlay != null) &&
                (appUpdateOverlay.getVisibility() == View.VISIBLE)) {
            hideOverlays();
            return;
        }
        if ((drawerLayer != null) && (drawerLayer.getVisibility() == View.VISIBLE)) {
            closeDrawer();
            return;
        }
        super.onBackPressed();
    }

    private int getCurrentVersionCode() {
        try {
            PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                return (int) info.getLongVersionCode();
            }
            return info.versionCode;
        } catch (Exception e) {
            return 0;
        }
    }

    private boolean canInstallPackages() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                return getPackageManager().canRequestPackageInstalls();
            } catch (Exception e) {
                return false;
            }
        }
        return true;
    }

    private void openInstallPermissionSettings() {
        try {
            Intent intent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        } catch (Exception e) {
            appendLog("open install settings failed: " + e);
            setStatus("请到系统设置中允许本应用安装未知应用");
        }
    }

    private void launchApkInstall(Uri uri) {
        if (uri == null) {
            setStatus("更新文件不存在");
            return;
        }
        Intent install = new Intent(Intent.ACTION_VIEW);
        install.setDataAndType(uri, "application/vnd.android.package-archive");
        install.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(install);
            appendLog("app update installer launched");
            setStatus("已打开安装界面，请确认安装");
        } catch (Exception e) {
            appendLog("launch installer failed: " + e);
            setStatus("无法启动安装界面: " + e);
        }
    }

    private void clearAvailableAppUpdate() {
        availableUpdateUrl = "";
        availableUpdateVersion = "";
        availableUpdateCode = 0;
        availableUpdateSize = 0;
        availableUpdateSha256 = "";
        availableUpdateNotes = "";
    }

    private static AppUpdateInfo parseAppUpdateInfo(String jsonText) throws Exception {
        JSONObject obj = new JSONObject(jsonText);
        AppUpdateInfo info = new AppUpdateInfo();
        info.versionCode = obj.getInt("version_code");
        info.versionName = obj.optString("version_name", "").trim();
        if (info.versionName.isEmpty()) {
            throw new IllegalArgumentException("响应缺少 version_name");
        }
        info.sizeBytes = obj.optLong("size_bytes", 0L);
        info.sha256 = obj.optString("sha256", "").trim();
        info.notes = obj.optString("notes", "").trim();
        info.downloadUrl = obj.optString("download_url", "").trim();
        if (info.downloadUrl.isEmpty()) {
            throw new IllegalArgumentException("响应缺少 download_url");
        }
        return info;
    }

    private void checkAppUpdate() {
        if (appUpdateBusy) {
            setStatus("正在检查更新，请稍候");
            return;
        }
        final String base = getCloudBaseUrl();
        if (base == null) {
            return;
        }
        final int currentCode = getCurrentVersionCode();
        appUpdateBusy = true;
        setStatus("正在检查 APP 更新...");
        final String checkUrl = resolveCloudUrl(base, "/api/app/latest");
        appendLog("app update check: GET " + checkUrl);
        cloudExecutor.execute(() -> {
            try {
                byte[] body = httpGetBytes(checkUrl, 64 * 1024);
                final AppUpdateInfo info = parseAppUpdateInfo(
                        new String(body, StandardCharsets.UTF_8));
                handler.post(() -> {
                    if (isDestroyed()) {
                        return;
                    }
                    appUpdateBusy = false;
                    if (info.versionCode > currentCode) {
                        availableUpdateUrl = resolveCloudUrl(base, info.downloadUrl);
                        availableUpdateVersion = info.versionName;
                        availableUpdateCode = info.versionCode;
                        availableUpdateSize = info.sizeBytes;
                        availableUpdateSha256 = info.sha256;
                        availableUpdateNotes = info.notes;
                        String summary = "当前 v" + APP_VERSION + " · 发现新版本 v"
                                + info.versionName
                                + (info.sizeBytes > 0
                                ? ("（" + formatBytes(info.sizeBytes) + "）") : "");
                        if (!info.notes.isEmpty()) {
                            summary += " · " + info.notes;
                        }
                        appUpdateSummaryView.setText(summary);
                        appendLog("app update available: v" + info.versionName
                                + " code=" + info.versionCode
                                + " size=" + info.sizeBytes
                                + " sha256=" + info.sha256);
                        setStatus("发现新版本 v" + info.versionName
                                + "，点击“下载并安装”");
                    } else {
                        clearAvailableAppUpdate();
                        appUpdateSummaryView.setText("当前版本 v" + APP_VERSION
                                + " · 已是最新");
                        appendLog("app update: already latest (remote v"
                                + info.versionName + " code=" + info.versionCode + ")");
                        setStatus("当前已是最新版本");
                    }
                });
            } catch (Exception e) {
                final String message = (e.getMessage() != null)
                        ? e.getMessage() : e.toString();
                handler.post(() -> {
                    if (isDestroyed()) {
                        return;
                    }
                    appUpdateBusy = false;
                    appendLog("app update check failed: " + message);
                    setStatus("检查更新失败: " + message);
                    if (appUpdateSummaryView != null) {
                        appUpdateSummaryView.setText("检查更新失败: " + message);
                    }
                });
            }
        });
    }

    private void registerDownloadReceiverIfNeeded() {
        if (downloadReceiverRegistered) {
            return;
        }
        downloadReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                handleAppUpdateDownloadComplete(intent);
            }
        };
        IntentFilter filter = new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(downloadReceiver, filter, Context.RECEIVER_EXPORTED);
        } else {
            registerReceiver(downloadReceiver, filter);
        }
        downloadReceiverRegistered = true;
    }

    private void downloadAndInstallAppUpdate() {
        if ((availableUpdateUrl == null) || availableUpdateUrl.isEmpty()) {
            setStatus("请先检查 APP 更新");
            return;
        }
        if (appUpdateDownloadId >= 0) {
            setStatus("正在下载更新，请稍候");
            return;
        }
        if (!canInstallPackages()) {
            pendingAppUpdateDownload = true;
            appendLog("app update: install unknown apps permission required");
            setStatus("请允许本应用安装未知应用，返回后将自动开始下载");
            openInstallPermissionSettings();
            return;
        }
        registerDownloadReceiverIfNeeded();
        DownloadManager manager = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
        if (manager == null) {
            setStatus("系统下载服务不可用");
            return;
        }
        try {
            DownloadManager.Request request = new DownloadManager.Request(
                    Uri.parse(availableUpdateUrl));
            request.setTitle("WordCard v" + availableUpdateVersion);
            request.setDescription("正在下载 APP 更新");
            request.setMimeType("application/vnd.android.package-archive");
            request.setNotificationVisibility(
                    DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            request.setDestinationInExternalFilesDir(this, Environment.DIRECTORY_DOWNLOADS,
                    "wordcard-" + availableUpdateVersion + ".apk");
            request.setAllowedOverMetered(true);
            request.setAllowedOverRoaming(false);
            appUpdateDownloadId = manager.enqueue(request);
            appendLog("app update download started id=" + appUpdateDownloadId
                    + " version=" + availableUpdateVersion
                    + " size=" + availableUpdateSize);
            setStatus("正在下载新版本 v" + availableUpdateVersion + "...");
        } catch (Exception e) {
            appendLog("app update download start failed: " + e);
            setStatus("下载更新失败: " + e);
        }
    }

    private void handleAppUpdateDownloadComplete(Intent intent) {
        long id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L);
        if ((id < 0) || (id != appUpdateDownloadId)) {
            return;
        }
        DownloadManager manager = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
        if (manager == null) {
            appUpdateDownloadId = -1;
            setStatus("系统下载服务不可用");
            return;
        }
        DownloadManager.Query query = new DownloadManager.Query().setFilterById(id);
        try (Cursor cursor = manager.query(query)) {
            if ((cursor == null) || !cursor.moveToFirst()) {
                appUpdateDownloadId = -1;
                setStatus("更新下载状态不可用");
                return;
            }
            int status = cursor.getInt(
                    cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
            if (status == DownloadManager.STATUS_SUCCESSFUL) {
                appUpdateDownloadId = -1;
                Uri uri = manager.getUriForDownloadedFile(id);
                appendLog("app update download complete");
                if (uri == null) {
                    setStatus("更新文件不存在");
                    return;
                }
                if (!canInstallPackages()) {
                    pendingInstallUri = uri;
                    appendLog("app update: install unknown apps permission required");
                    setStatus("请允许本应用安装未知应用，返回后自动打开安装");
                    openInstallPermissionSettings();
                    return;
                }
                launchApkInstall(uri);
            } else {
                int reason = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON));
                appUpdateDownloadId = -1;
                appendLog("app update download failed status=" + status
                        + " reason=" + reason);
                setStatus("更新下载失败: status=" + status + " reason=" + reason);
            }
        } catch (Exception e) {
            appUpdateDownloadId = -1;
            appendLog("app update download query failed: " + e);
            setStatus("读取下载结果失败: " + e);
        }
    }

    private static String firstJsonString(JSONObject obj, String... keys) {
        for (String key : keys) {
            if (obj.has(key) && !obj.isNull(key)) {
                Object value = obj.opt(key);
                if (value != null) {
                    String text = String.valueOf(value).trim();
                    if (!text.isEmpty()) {
                        return text;
                    }
                }
            }
        }
        return "";
    }

    private static String jsonArrayString(JSONArray array, int index) {
        if ((index < 0) || (index >= array.length()) || array.isNull(index)) {
            return "";
        }
        Object value = array.opt(index);
        return (value == null) ? "" : String.valueOf(value).trim();
    }

    private ImportedBook parseJsonBook(String text, String fallbackTitle) throws Exception {
        if (text != null && text.startsWith("\uFEFF")) {
            text = text.substring(1);
        }
        String trimmed = (text == null) ? "" : text.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("JSON 文件为空");
        }
        ImportedBook book = new ImportedBook();
        JSONArray array;
        String title = fallbackTitle;
        String uid = "";
        String imageUrl = "";
        if (trimmed.startsWith("[")) {
            array = new JSONArray(trimmed);
        } else {
            JSONObject root = new JSONObject(trimmed);
            String rootTitle = firstJsonString(root, "title", "name");
            if (!rootTitle.isEmpty()) {
                title = rootTitle;
            }
            uid = firstJsonString(root, "uid", "book_uid");
            imageUrl = firstJsonString(root, "image_url", "cover_url");
            array = root.optJSONArray("words");
            if (array == null) {
                array = root.optJSONArray("items");
            }
            if (array == null) {
                throw new IllegalArgumentException("JSON 缺少 words 数组");
            }
        }
        book.title = (title == null || title.trim().isEmpty()) ? fallbackTitle : title.trim();
        book.uid = normalizeBookUid(uid);
        book.imageUrl = normalizeBookImageUrl(imageUrl);
        for (int i = 0; i < array.length(); i++) {
            Object item = array.get(i);
            String word = "";
            String phonetic = "";
            String meaning = "";
            if (item instanceof JSONObject) {
                JSONObject obj = (JSONObject) item;
                word = firstJsonString(obj, "word", "text", "单词");
                phonetic = firstJsonString(obj, "phonetic", "音标");
                meaning = firstJsonString(obj, "meaning", "definition", "释义");
            } else if (item instanceof JSONArray) {
                JSONArray row = (JSONArray) item;
                if (row.length() >= 2) {
                    word = jsonArrayString(row, 0);
                    if (row.length() >= 3) {
                        phonetic = jsonArrayString(row, 1);
                        meaning = jsonArrayString(row, 2);
                    } else {
                        meaning = jsonArrayString(row, 1);
                    }
                }
            } else if (item instanceof String) {
                word = ((String) item).trim();
            }
            word = word.trim();
            phonetic = phonetic.trim();
            meaning = meaning.trim();
            if (word.isEmpty() && phonetic.isEmpty() && meaning.isEmpty()) {
                continue;
            }
            if (word.isEmpty() || meaning.isEmpty()) {
                throw new IllegalArgumentException("第 " + (i + 1) + " 个词条缺少 word 或 meaning");
            }
            book.words.add(new String[]{word, phonetic, meaning});
        }
        if (book.words.isEmpty()) {
            throw new IllegalArgumentException("JSON 中没有有效词条");
        }
        return book;
    }

    private List<List<String>> parseCsvRecords(String text) {
        if (text != null && text.startsWith("\uFEFF")) {
            text = text.substring(1);
        }
        List<List<String>> records = new ArrayList<>();
        List<String> record = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        if (text != null) {
            for (int i = 0; i < text.length(); i++) {
                char c = text.charAt(i);
                if (inQuotes) {
                    if (c == '"') {
                        if ((i + 1 < text.length()) && (text.charAt(i + 1) == '"')) {
                            field.append('"');
                            i++;
                        } else {
                            inQuotes = false;
                        }
                    } else {
                        field.append(c);
                    }
                } else if ((c == '"') && (field.length() == 0)) {
                    inQuotes = true;
                } else if (c == ',') {
                    record.add(field.toString());
                    field.setLength(0);
                } else if (c == '\r') {
                    /* ignore CR, handle CRLF/LF below */
                } else if (c == '\n') {
                    record.add(field.toString());
                    field.setLength(0);
                    records.add(record);
                    record = new ArrayList<>();
                } else {
                    field.append(c);
                }
            }
        }
        if (inQuotes) {
            throw new IllegalArgumentException("CSV 引号未闭合");
        }
        if ((field.length() > 0) || !record.isEmpty()) {
            record.add(field.toString());
            records.add(record);
        }
        List<List<String>> cleaned = new ArrayList<>();
        for (List<String> rec : records) {
            boolean any = false;
            for (String cell : rec) {
                if (cell != null && !cell.trim().isEmpty()) {
                    any = true;
                    break;
                }
            }
            if (any) {
                cleaned.add(rec);
            }
        }
        return cleaned;
    }

    private static String normalizeHeader(String value) {
        if (value == null) {
            return "";
        }
        String text = value.trim().toLowerCase(Locale.ROOT);
        if (text.startsWith("\uFEFF")) {
            text = text.substring(1).trim();
        }
        return text;
    }

    private static String getCell(List<String> record, int index) {
        if ((record == null) || (index < 0) || (index >= record.size())) {
            return "";
        }
        String value = record.get(index);
        return value == null ? "" : value;
    }

    private ImportedBook parseCsvBook(String text, String fallbackTitle) {
        List<List<String>> records = parseCsvRecords(text);
        if (records.isEmpty()) {
            throw new IllegalArgumentException("CSV 文件为空");
        }
        List<String> first = records.get(0);
        boolean header = false;
        for (String cell : first) {
            String h = normalizeHeader(cell);
            if (h.equals("word") || h.equals("english") || h.equals("单词")
                    || h.equals("phonetic") || h.equals("ipa") || h.equals("音标")
                    || h.equals("meaning") || h.equals("definition")
                    || h.equals("translation") || h.equals("释义")
                    || h.equals("中文")) {
                header = true;
                break;
            }
        }
        int wordCol = 0;
        int phoneticCol = -1;
        int meaningCol = -1;
        int startRow = 0;
        if (header) {
            wordCol = -1;
            phoneticCol = -1;
            meaningCol = -1;
            for (int i = 0; i < first.size(); i++) {
                String h = normalizeHeader(first.get(i));
                if (h.equals("word") || h.equals("english") || h.equals("单词")) {
                    wordCol = i;
                } else if (h.equals("phonetic") || h.equals("ipa") || h.equals("音标")) {
                    phoneticCol = i;
                } else if (h.equals("meaning") || h.equals("definition")
                        || h.equals("translation") || h.equals("释义")
                        || h.equals("中文")) {
                    meaningCol = i;
                }
            }
            if ((wordCol < 0) || (meaningCol < 0)) {
                throw new IllegalArgumentException("CSV 表头缺少 word/meaning 列");
            }
            startRow = 1;
        } else {
            if (first.size() < 2) {
                throw new IllegalArgumentException("CSV 至少需要 word,meaning 两列");
            }
            if (first.size() == 2) {
                wordCol = 0;
                phoneticCol = -1;
                meaningCol = 1;
            } else {
                wordCol = 0;
                phoneticCol = 1;
                meaningCol = 2;
            }
        }

        ImportedBook book = new ImportedBook();
        String title = (fallbackTitle == null || fallbackTitle.trim().isEmpty())
                ? "导入词书" : fallbackTitle.trim();
        book.title = title;
        book.uid = normalizeBookUid("");
        book.imageUrl = normalizeBookImageUrl("");
        for (int r = startRow; r < records.size(); r++) {
            List<String> rec = records.get(r);
            String word = getCell(rec, wordCol).trim();
            String phonetic = getCell(rec, phoneticCol).trim();
            String meaning = getCell(rec, meaningCol).trim();
            if (word.isEmpty() && phonetic.isEmpty() && meaning.isEmpty()) {
                continue;
            }
            if (word.isEmpty() || meaning.isEmpty()) {
                throw new IllegalArgumentException("CSV 第 " + (r + 1) + " 行缺少单词或释义");
            }
            book.words.add(new String[]{word, phonetic, meaning});
        }
        if (book.words.isEmpty()) {
            throw new IllegalArgumentException("CSV 中没有有效词条");
        }
        return book;
    }

    private void copyLog() {
        ClipboardManager manager = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (manager != null) {
            manager.setPrimaryClip(ClipData.newPlainText("WordCard log", logView.getText()));
            Toast.makeText(this, "Log copied", Toast.LENGTH_SHORT).show();
        }
    }

    private void appendLog(String text) {
        runOnUiThread(() -> {
            String line = logTimeFormat.format(new Date()) + "  " + text;
            logView.append(line + "\n");
            int lines = logView.getLineCount();
            if (lines > 400) {
                CharSequence content = logView.getText();
                logView.setText(content.subSequence(content.length() / 2, content.length()));
            }
            if (logScrollView != null) {
                logScrollView.post(() -> logScrollView.fullScroll(View.FOCUS_DOWN));
            }
        });
    }

    private static String shortUuid(UUID uuid) {
        String value = uuid.toString();
        return value.substring(4, 8);
    }

    private static String hex(byte[] data) {
        if (data == null) {
            return "(null)";
        }
        StringBuilder builder = new StringBuilder();
        for (byte b : data) {
            builder.append(String.format(Locale.US, "%02X ", b & 0xFF));
        }
        return builder.toString().trim();
    }
}
