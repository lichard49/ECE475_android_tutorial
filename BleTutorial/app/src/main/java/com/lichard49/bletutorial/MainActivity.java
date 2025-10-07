package com.lichard49.bletutorial;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanResult;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class MainActivity extends AppCompatActivity {
    private static final String TARGET_DEVICE = "Adafruit Bluefruit LE";

    public static final UUID UUID_SERVICE = UUID.fromString("6E400001-B5A3-F393-E0A9-E50E24DCCA9E");
    public static final UUID UUID_TX_CHAR = UUID.fromString("6E400002-B5A3-F393-E0A9-E50E24DCCA9E");

    private BluetoothLeScanner bleScanner;
    private BluetoothGatt bluetoothGatt;

    private ScanCallback scanCallback = new ScanCallback() {
        @Override
        public void onScanResult(int callbackType, ScanResult result) {
            super.onScanResult(callbackType, result);

            if (TARGET_DEVICE.equals(result.getDevice().getName())) {
                textView.setText("Connecting to: " + TARGET_DEVICE);

                bleScanner.stopScan(scanCallback);

                result.getDevice().connectGatt(getApplicationContext(), false, new BluetoothGattCallback() {
                    @Override
                    public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
                        runOnUiThread(() -> {
                            textView.setText("Connected to: " + TARGET_DEVICE);
                        });

                        bluetoothGatt = gatt;
                        bluetoothGatt.discoverServices();
                    }
                });
            }
        }
    };

    private TextView textView;
    private boolean ledState = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.BLUETOOTH_CONNECT
            }, 1);
        }

        BluetoothManager bluetoothManager = (BluetoothManager) getSystemService(BLUETOOTH_SERVICE);
        BluetoothAdapter bluetoothAdapter = bluetoothManager.getAdapter();
        bleScanner = bluetoothAdapter.getBluetoothLeScanner();

        textView = findViewById(R.id.text);
        Button connectButton = findViewById(R.id.connect);
        Button sendButton = findViewById(R.id.send);

        connectButton.setOnClickListener(v -> {
            textView.setText("Scanning devices");
            bleScanner.startScan(scanCallback);
        });

        sendButton.setOnClickListener(v -> {
            // decide what to send
            String text;
            if (ledState) {
                text = "1";
            } else {
                text = "0";
            }
            ledState = !ledState;

            // send message
            byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
            BluetoothGattService service = bluetoothGatt.getService(UUID_SERVICE);
            BluetoothGattCharacteristic txCharacteristic = service.getCharacteristic(UUID_TX_CHAR);
            txCharacteristic.setValue(bytes);
            txCharacteristic.setWriteType(BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT);
            bluetoothGatt.writeCharacteristic(txCharacteristic);
        });
    }
}