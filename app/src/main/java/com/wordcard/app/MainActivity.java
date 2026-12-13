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
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.text.method.ScrollingMovementMethod;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class MainActivity extends Activity {

    private static final String DEVICE_NAME = "WordCard";
    private static final UUID SERVICE_UUID = UUID.fromString("41430001-6f57-2e9b-4f1a-7c3b00005d9e");
    private static final UUID CMD_UUID = UUID.fromString("41430002-6f57-2e9b-4f1a-7c3b00005d9e");
    private static final UUID RSP_UUID = UUID.fromString("41430003-6f57-2e9b-4f1a-7c3b00005d9e");
    private static final UUID PROGRESS_UUID = UUID.fromString("41430004-6f57-2e9b-4f1a-7c3b00005d9e");
    private static final UUID INFO_UUID = UUID.fromString("41430005-6f57-2e9b-4f1a-7c3b00005d9e");
    private static final UUID CCCD_UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb");

    private static final int REQ_PERMISSIONS = 100;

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

    private boolean scanning;
    private TextView statusView;
    private TextView logView;
    private EditText indexView;
    private CheckBox screensaverEnabledView;
    private EditText screensaverTimeoutView;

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
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                setStatus("Connected, discovering services...");
                appendLog("GATT connected, status=" + status);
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
        public void onServicesDiscovered(BluetoothGatt g, int status) {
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
            appendLog("service found, chars=" + service.getCharacteristics().size());
            if ((cmdChar == null) || (rspChar == null) || (progressChar == null) || (infoChar == null)) {
                setStatus("Missing characteristic");
                return;
            }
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
            appendLog("descriptor write status=" + status);
            if (status == BluetoothGatt.GATT_SUCCESS) {
                writeNextDescriptor();
            }
        }

        @Override
        public void onCharacteristicChanged(BluetoothGatt g, BluetoothGattCharacteristic ch, byte[] value) {
            appendLog("notify " + shortUuid(ch.getUuid()) + ": " + hex(value));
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
            appendLog("write " + shortUuid(ch.getUuid()) + " status=" + status);
        }
    };

    private void writeNextDescriptor() {
        BluetoothGattCharacteristic ch = descriptorQueue.poll();
        if (ch == null) {
            setStatus("Ready: notifications enabled");
            appendLog("READY");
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
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 24, 28, 28);
        scroll.addView(root, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(scroll);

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

        LinearLayout logRow = new LinearLayout(this);
        logRow.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(logRow);
        addWeightedButton(logRow, "Copy log", v -> copyLog());
        addWeightedButton(logRow, "Clear log", v -> logView.setText(""));

        logView = new TextView(this);
        logView.setTextSize(11);
        logView.setTypeface(android.graphics.Typeface.MONOSPACE);
        logView.setTextIsSelectable(true);
        logView.setMovementMethod(new ScrollingMovementMethod());
        logView.setBackgroundColor(Color.rgb(245, 245, 245));
        logView.setPadding(16, 12, 16, 12);
        LinearLayout.LayoutParams logParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 420);
        root.addView(logView, logParams);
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
        descriptorQueue.clear();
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

    private void setStatus(String text) {
        runOnUiThread(() -> statusView.setText(text));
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
            logView.append(text + "\n");
            int lines = logView.getLineCount();
            if (lines > 400) {
                CharSequence content = logView.getText();
                logView.setText(content.subSequence(content.length() / 2, content.length()));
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
