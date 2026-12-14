package com.wordcard.app;

import android.Manifest;
import android.app.Activity;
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
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;
import java.util.UUID;

public class MainActivity extends Activity {

    private static final String DEVICE_NAME = "WordCard";
    private static final UUID SERVICE_UUID = UUID.fromString("41430001-6f57-2e9b-4f1a-7c3b00005d9e");
    private static final UUID CMD_UUID = UUID.fromString("41430002-6f57-2e9b-4f1a-7c3b00005d9e");
    private static final UUID RSP_UUID = UUID.fromString("41430003-6f57-2e9b-4f1a-7c3b00005d9e");
    private static final UUID PROGRESS_UUID = UUID.fromString("41430004-6f57-2e9b-4f1a-7c3b00005d9e");
    private static final UUID INFO_UUID = UUID.fromString("41430005-6f57-2e9b-4f1a-7c3b00005d9e");
    private static final UUID DATA_UUID = UUID.fromString("41430006-6f57-2e9b-4f1a-7c3b00005d9e");
    private static final UUID CCCD_UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb");

    private static final int REQ_PERMISSIONS = 100;
    private static final String APP_VERSION = "0.7";

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ArrayDeque<BluetoothGattCharacteristic> descriptorQueue = new ArrayDeque<>();

    private BluetoothAdapter adapter;
    private BluetoothLeScanner scanner;
    private BluetoothDevice target;
    private BluetoothGatt gatt;
    private BluetoothGattCharacteristic cmdChar;
    private BluetoothGattCharacteristic rspChar;
    private BluetoothGattCharacteristic progressChar;
    private BluetoothGattCharacteristic infoChar;
    private BluetoothGattCharacteristic dataChar;

    private boolean scanning;
    private TextView statusView;
    private TextView logView;
    private ScrollView logScrollView;
    private EditText indexView;
    private Spinner bookSpinner;
    private ArrayAdapter<String> bookAdapter;
    private final List<Integer> bookSlots = new ArrayList<>();
    private final List<String> bookLabels = new ArrayList<>();
    private boolean bookListLoaded;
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

    private final ScanCallback scanCallback = new ScanCallback() {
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
            if (DEVICE_NAME.equals(name)) {
                target = result.getDevice();
                stopScan();
                setStatus("Found " + DEVICE_NAME + " " + target.getAddress());
                appendLog("scan: " + target.getAddress() + " rssi=" + result.getRssi());
            }
        }

        @Override
        public void onScanFailed(int errorCode) {
            scanning = false;
            setStatus("Scan failed: " + errorCode);
        }
    };

    private final BluetoothGattCallback gattCallback = new BluetoothGattCallback() {
        @Override
        public void onConnectionStateChange(BluetoothGatt g, int status, int newState) {
            if (g != gatt) {
                return;
            }
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                setStatus("Connected, discovering services...");
                appendLog("GATT connected, status=" + status);
                currentMtu = 23;
                servicesRequested = true;
                try {
                    g.discoverServices();
                } catch (SecurityException e) {
                    appendLog("discoverServices: " + e);
                }
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                setStatus("Disconnected, status=" + status);
                appendLog("GATT disconnected, status=" + status);
                closeGatt();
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
                return;
            }
            BluetoothGattService service = g.getService(SERVICE_UUID);
            if (service == null) {
                setStatus("WordCard service not found");
                appendLog("service missing: " + SERVICE_UUID);
                return;
            }
            cmdChar = service.getCharacteristic(CMD_UUID);
            rspChar = service.getCharacteristic(RSP_UUID);
            progressChar = service.getCharacteristic(PROGRESS_UUID);
            infoChar = service.getCharacteristic(INFO_UUID);
            dataChar = service.getCharacteristic(DATA_UUID);
            appendLog("service found, chars=" + service.getCharacteristics().size());
            if ((cmdChar == null) || (rspChar == null) || (progressChar == null) ||
                    (infoChar == null) || (dataChar == null)) {
                setStatus("Missing characteristic");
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
            }
        }

        @Override
        public void onCharacteristicChanged(BluetoothGatt g, BluetoothGattCharacteristic ch, byte[] value) {
            if (g != gatt) {
                return;
            }
            appendLog("notify " + shortUuid(ch.getUuid()) + ": " + hex(value));
            if (RSP_UUID.equals(ch.getUuid())) {
                handleUploadResponse(value);
            }
        }

        @Override
        @SuppressWarnings("deprecation")
        public void onCharacteristicChanged(BluetoothGatt g, BluetoothGattCharacteristic ch) {
            onCharacteristicChanged(g, ch, ch.getValue());
        }

        @Override
        public void onCharacteristicRead(BluetoothGatt g, BluetoothGattCharacteristic ch, byte[] value, int status) {
            appendLog("read " + shortUuid(ch.getUuid()) + " status=" + status + ": " + hex(value));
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
                handleDataWrite(status);
            } else if (CMD_UUID.equals(ch.getUuid()) && (uploadState == UPLOAD_WAIT_BEGIN)) {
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
        }
    };

    private void writeNextDescriptor() {
        BluetoothGattCharacteristic ch = descriptorQueue.poll();
        if (ch == null) {
            setStatus("Ready: notifications enabled");
            appendLog("READY");
            if (gatt != null) {
                try {
                    boolean requested = gatt.requestMtu(247);
                    appendLog("requestMtu(247)=" + requested);
                } catch (SecurityException e) {
                    appendLog("requestMtu: " + e);
                }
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        buildUi();
        appendLog("app version " + APP_VERSION);

        BluetoothManager manager = (BluetoothManager) getSystemService(Context.BLUETOOTH_SERVICE);
        adapter = manager != null ? manager.getAdapter() : null;

        if (!hasPermissions()) {
            requestPermissions(requiredPermissions(), REQ_PERMISSIONS);
        } else {
            setStatus("Ready");
        }
    }

    @Override
    protected void onDestroy() {
        stopScan();
        closeGatt();
        super.onDestroy();
    }

    private void buildUi() {
        LinearLayout screen = new LinearLayout(this);
        screen.setOrientation(LinearLayout.VERTICAL);
        setContentView(screen);

        ScrollView controlsScroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 24, 28, 16);
        controlsScroll.addView(root, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        screen.addView(controlsScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView title = new TextView(this);
        title.setText("WordCard BLE Test");
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER_HORIZONTAL);
        root.addView(title);

        statusView = new TextView(this);
        statusView.setText("Starting...");
        statusView.setTextSize(14);
        statusView.setPadding(0, 12, 0, 12);
        root.addView(statusView);

        addButton(root, "Scan for WordCard", v -> startScan());
        addButton(root, "Connect", v -> connect());
        addButton(root, "Disconnect", v -> closeGatt());

        LinearLayout readRow = new LinearLayout(this);
        readRow.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(readRow);
        addWeightedButton(readRow, "Read Info", v -> readCharacteristic(infoChar));
        addWeightedButton(readRow, "Read Progress", v -> readCharacteristic(progressChar));

        LinearLayout cmdRow = new LinearLayout(this);
        cmdRow.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(cmdRow);
        addWeightedButton(cmdRow, "GET_INFO", v -> writeCommand(new byte[]{0x01}));
        addWeightedButton(cmdRow, "GET_PROGRESS", v -> writeCommand(new byte[]{0x02}));

        addButton(root, "ENTER_SCREENSAVER", v -> writeCommand(new byte[]{0x06}));

        LinearLayout saverRow = new LinearLayout(this);
        saverRow.setOrientation(LinearLayout.HORIZONTAL);
        saverRow.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(saverRow);

        screensaverEnabledView = new CheckBox(this);
        screensaverEnabledView.setText("屏保");
        screensaverEnabledView.setChecked(true);
        saverRow.addView(screensaverEnabledView);

        screensaverTimeoutView = new EditText(this);
        screensaverTimeoutView.setHint("秒");
        screensaverTimeoutView.setInputType(InputType.TYPE_CLASS_NUMBER);
        LinearLayout.LayoutParams timeoutParams = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        saverRow.addView(screensaverTimeoutView, timeoutParams);

        addWeightedButton(saverRow, "SET_SCREENSAVER", v -> writeScreensaverConfig());
        addWeightedButton(saverRow, "GET_SCREENSAVER", v -> writeCommand(new byte[]{0x07}));

        LinearLayout familiarRow = new LinearLayout(this);
        familiarRow.setOrientation(LinearLayout.HORIZONTAL);
        familiarRow.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(familiarRow);

        indexView = new EditText(this);
        indexView.setHint("index");
        indexView.setInputType(InputType.TYPE_CLASS_NUMBER);
        LinearLayout.LayoutParams indexParams = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        familiarRow.addView(indexView, indexParams);

        addWeightedButton(familiarRow, "Mark", v -> writeFamiliar(true));
        addWeightedButton(familiarRow, "Unmark", v -> writeFamiliar(false));

        addButton(root, "RESET_PROGRESS", v -> writeCommand(new byte[]{0x04}));

        addButton(root, "下载示例词书", v -> startDemoUpload());
        addButton(root, "获取词书列表", v -> writeCommand(new byte[]{0x13}));

        LinearLayout bookRow = new LinearLayout(this);
        bookRow.setOrientation(LinearLayout.HORIZONTAL);
        bookRow.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(bookRow);

        bookSpinner = new Spinner(this);
        bookAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, bookLabels);
        bookAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        bookSpinner.setAdapter(bookAdapter);
        LinearLayout.LayoutParams bookParams = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        bookRow.addView(bookSpinner, bookParams);

        addWeightedButton(bookRow, "删除所选词书", v -> deleteSelectedBook());

        LinearLayout logSection = new LinearLayout(this);
        logSection.setOrientation(LinearLayout.VERTICAL);
        logSection.setPadding(28, 8, 28, 20);

        LinearLayout logRow = new LinearLayout(this);
        logRow.setOrientation(LinearLayout.HORIZONTAL);
        logSection.addView(logRow);
        addWeightedButton(logRow, "Copy log", v -> copyLog());
        addWeightedButton(logRow, "Clear log", v -> logView.setText(""));

        logScrollView = new ScrollView(this);
        logView = new TextView(this);
        logView.setTextSize(11);
        logView.setTypeface(android.graphics.Typeface.MONOSPACE);
        logView.setTextIsSelectable(true);
        logView.setBackgroundColor(Color.rgb(245, 245, 245));
        logView.setPadding(16, 12, 16, 12);
        logScrollView.addView(logView, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        int logHeight = (int) (220 * getResources().getDisplayMetrics().density);
        logSection.addView(logScrollView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, logHeight));

        screen.addView(logSection, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void addButton(LinearLayout parent, String text, View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(text);
        button.setAllCaps(false);
        button.setOnClickListener(listener);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = 8;
        parent.addView(button, params);
    }

    private void addWeightedButton(LinearLayout parent, String text, View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(text);
        button.setAllCaps(false);
        button.setOnClickListener(listener);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        params.topMargin = 8;
        params.leftMargin = 4;
        params.rightMargin = 4;
        parent.addView(button, params);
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
        }
    }

    private void startScan() {
        if (!hasPermissions()) {
            requestPermissions(requiredPermissions(), REQ_PERMISSIONS);
            return;
        }
        if (adapter == null || !adapter.isEnabled()) {
            setStatus("Bluetooth is off");
            return;
        }
        if (scanning) {
            return;
        }
        scanner = adapter.getBluetoothLeScanner();
        if (scanner == null) {
            setStatus("BLE scanner unavailable");
            return;
        }
        target = null;
        scanning = true;
        setStatus("Scanning...");
        try {
            scanner.startScan(scanCallback);
            handler.postDelayed(this::stopScan, 8000);
        } catch (SecurityException e) {
            scanning = false;
            setStatus("Scan permission denied");
        }
    }

    private void stopScan() {
        if (!scanning || scanner == null) {
            return;
        }
        scanning = false;
        try {
            scanner.stopScan(scanCallback);
        } catch (SecurityException ignored) {
        }
    }

    private void connect() {
        if (target == null) {
            setStatus("Scan first");
            return;
        }
        if (!hasPermissions()) {
            requestPermissions(requiredPermissions(), REQ_PERMISSIONS);
            return;
        }
        closeGatt();
        setStatus("Connecting to " + target.getAddress() + "...");
        try {
            gatt = target.connectGatt(this, false, gattCallback, BluetoothDevice.TRANSPORT_LE);
            appendLog("connectGatt " + target.getAddress());
        } catch (SecurityException e) {
            setStatus("Connect permission denied");
        }
    }

    private void closeGatt() {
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
        descriptorQueue.clear();
        uploadState = UPLOAD_IDLE;
        uploadChunkInFlight = false;
        uploadBeginWritten = false;
        uploadBeginResponse = false;
        currentMtu = 23;
        servicesRequested = false;
        bookListLoaded = false;
    }

    private void readCharacteristic(BluetoothGattCharacteristic ch) {
        if ((gatt == null) || (ch == null)) {
            setStatus("Not connected / characteristic missing");
            return;
        }
        try {
            if (!gatt.readCharacteristic(ch)) {
                appendLog("read returned false");
            }
        } catch (SecurityException e) {
            appendLog("read: " + e);
        }
    }

    private void writeFamiliar(boolean value) {
        int index;
        try {
            index = Integer.parseInt(indexView.getText().toString().trim());
        } catch (Exception e) {
            setStatus("Enter a word index first");
            return;
        }
        byte lo = (byte) (index & 0xFF);
        byte hi = (byte) ((index >> 8) & 0xFF);
        writeCommand(new byte[]{0x03, lo, hi, (byte) (value ? 1 : 0)});
    }

    private void writeScreensaverConfig() {
        int timeout;
        try {
            timeout = Integer.parseInt(screensaverTimeoutView.getText().toString().trim());
        } catch (Exception e) {
            setStatus("Enter screensaver timeout in seconds");
            return;
        }
        byte lo = (byte) (timeout & 0xFF);
        byte hi = (byte) ((timeout >> 8) & 0xFF);
        writeCommand(new byte[]{0x08, (byte) (screensaverEnabledView.isChecked() ? 1 : 0),
                lo, hi});
    }

    private void writeCommand(byte[] data) {
        if ((gatt == null) || (cmdChar == null)) {
            setStatus("Not connected");
            return;
        }
        try {
            cmdChar.setWriteType(BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT);
            cmdChar.setValue(data);
            if (!gatt.writeCharacteristic(cmdChar)) {
                appendLog("write returned false: " + hex(data));
            } else {
                appendLog("write cmd: " + hex(data));
            }
        } catch (SecurityException e) {
            appendLog("write: " + e);
        }
    }

    private void writeCommandNoResponse(byte[] data) {
        if ((gatt == null) || (cmdChar == null)) {
            setStatus("Not connected");
            return;
        }
        try {
            cmdChar.setWriteType(BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE);
            cmdChar.setValue(data);
            if (!gatt.writeCharacteristic(cmdChar)) {
                appendLog("write-no-rsp returned false: " + hex(data));
            } else {
                appendLog("write cmd (no response): " + hex(data));
            }
        } catch (SecurityException e) {
            appendLog("write-no-rsp: " + e);
        }
    }

    private void setStatus(String text) {
        runOnUiThread(() -> statusView.setText(text));
    }

    private void startDemoUpload() {
        if ((gatt == null) || (dataChar == null) || (cmdChar == null)) {
            setStatus("Not connected");
            return;
        }
        if (uploadState != UPLOAD_IDLE) {
            setStatus("Upload already in progress");
            return;
        }
        byte[] data;
        try {
            data = buildDemoPackage();
        } catch (Exception e) {
            appendLog("build package failed: " + e);
            return;
        }
        uploadPackage = data;
        uploadOffset = 0;
        uploadChunkInFlight = false;
        uploadBeginWritten = false;
        uploadBeginResponse = false;
        uploadState = UPLOAD_WAIT_BEGIN;
        appendLog("download package: " + data.length + " bytes");
        writeCommand(new byte[]{0x10,
                (byte) (data.length & 0xFF), (byte) ((data.length >> 8) & 0xFF)});
    }

    private void deleteSelectedBook() {
        if ((gatt == null) || (cmdChar == null)) {
            setStatus("Not connected");
            return;
        }
        if (!bookListLoaded) {
            setStatus("请先获取词书列表");
            return;
        }
        if (bookSlots.isEmpty()) {
            setStatus("没有可删除的词书");
            return;
        }
        int position = bookSpinner.getSelectedItemPosition();
        if ((position < 0) || (position >= bookSlots.size())) {
            setStatus("请选择要删除的词书");
            return;
        }
        int slot = bookSlots.get(position);
        bookListLoaded = false;
        appendLog("delete book slot " + slot);
        setStatus("Deleting book...");
        writeCommand(new byte[]{0x15, (byte) slot});
    }

    private void handleUploadResponse(byte[] value) {
        if ((value == null) || (value.length < 2)) {
            return;
        }
        int command = value[0] & 0xFF;
        int status = value[1] & 0xFF;

        if ((command == 0x93) && (value.length >= 7)) {
            int mask = value[2] & 0xFF;
            final List<Integer> slots = new ArrayList<>();
            final List<String> labels = new ArrayList<>();
            StringBuilder summary = new StringBuilder();
            for (int i = 0; i < 4; i++) {
                if ((mask & (1 << i)) != 0) {
                    int words = value[3 + i] & 0xFF;
                    slots.add(i);
                    labels.add("词书 " + (i + 1) + " · " + words + " 词");
                    if (summary.length() > 0) {
                        summary.append(", ");
                    }
                    summary.append("slot ").append(i).append("=").append(words).append("词");
                }
            }
            if (labels.isEmpty()) {
                labels.add("暂无词书");
            }
            bookSlots.clear();
            bookSlots.addAll(slots);
            bookLabels.clear();
            bookLabels.addAll(labels);
            bookListLoaded = true;
            runOnUiThread(() -> {
                bookAdapter.notifyDataSetChanged();
                bookSpinner.setSelection(0);
                setStatus(slots.isEmpty() ? "没有已下载的词书" : "词书列表已更新");
            });
            appendLog("book list mask=0x" + Integer.toHexString(mask)
                    + (summary.length() > 0 ? " [" + summary + "]" : " empty"));
            return;
        }

        if (command == 0x95) {
            if (status == 0) {
                appendLog("book delete complete");
                setStatus("词书已删除");
                handler.postDelayed(() -> writeCommand(new byte[]{0x13}), 700);
            } else {
                appendLog("book delete rejected");
                setStatus("删除失败");
                bookListLoaded = true;
            }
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
                setStatus("下载被拒绝（无可用空间）");
                abortUpload("begin rejected: no space");
            }
        } else if ((uploadState == UPLOAD_WAIT_END) && (command == 0x91)) {
            uploadState = UPLOAD_IDLE;
            uploadChunkInFlight = false;
            if (status == 0) {
                setStatus("Wordbook uploaded");
                appendLog("wordbook upload complete");
                writeCommand(new byte[]{0x01});
                handler.postDelayed(() -> writeCommand(new byte[]{0x13}), 700);
            } else {
                setStatus("下载被拒绝（空间或数据错误）");
                appendLog("wordbook upload rejected");
            }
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
        uploadOffset += uploadChunkLength;
        uploadChunkInFlight = false;
        if (((uploadOffset % 200) == 0) || (uploadOffset >= uploadPackage.length)) {
            appendLog("uploaded " + uploadOffset + "/" + uploadPackage.length);
        }
        handler.postDelayed(this::sendNextUploadChunk, 40);
    }

    private void abortUpload(String reason) {
        if (uploadState == UPLOAD_IDLE) {
            return;
        }
        uploadState = UPLOAD_IDLE;
        uploadChunkInFlight = false;
        uploadBeginWritten = false;
        uploadBeginResponse = false;
        appendLog("upload aborted: " + reason);
        if ((gatt != null) && (cmdChar != null)) {
            writeCommand(new byte[]{0x12});
        }
    }

    private byte[] buildDemoPackage() {
        String[][] words = {
                {"apple", "/ˈæpl/", "n. 苹果"},
                {"book", "/bʊk/", "n. 书；书籍"},
                {"computer", "/kəmˈpjuːtə/", "n. 电脑；计算机"},
                {"water", "/ˈwɔːtə/", "n. 水"},
                {"friend", "/frend/", "n. 朋友"},
                {"study", "/ˈstʌdi/", "v. 学习；研究"},
                {"happy", "/ˈhæpi/", "adj. 高兴的；快乐的"},
                {"music", "/ˈmjuːzɪk/", "n. 音乐"}
        };

        TreeSet<Integer> codepoints = new TreeSet<>();
        for (String[] word : words) {
            String all = word[0] + word[1] + word[2];
            for (int i = 0; i < all.length(); ) {
                int cp = all.codePointAt(i);
                if (cp >= 0x2E80) {
                    codepoints.add(cp);
                }
                i += Character.charCount(cp);
            }
        }

        if (codepoints.size() > 256) {
            throw new IllegalStateException("too many glyphs");
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write('W');
        out.write('C');
        out.write('B');
        out.write('1');
        writeU16(out, 1);
        writeU16(out, words.length);
        writeU16(out, codepoints.size());
        writeU16(out, 0);

        for (String[] word : words) {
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

        appendLog("package: words=" + words.length + " glyphs=" + codepoints.size());
        return out.toByteArray();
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
