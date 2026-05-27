package com.raphaella.serialporttest;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.raphaella.serialporttest.serial.SerialManager;

public class MainActivity extends AppCompatActivity {

    private static final String ACTION_USB_PERMISSION =
            "com.raphaella.serialporttest.USB_PERMISSION";

    private SerialManager serialManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        serialManager = new SerialManager(this);

        // 🔥 registrar receiver UMA vez só
        registerReceiver(
                usbReceiver,
                new IntentFilter(ACTION_USB_PERMISSION)
        );

        Button btnEntrada = findViewById(R.id.btnEntrada);
        Button btnSaida = findViewById(R.id.btnSaida);

        // tenta conectar (vai pedir permissão se precisar)
        serialManager.conectar();

        btnEntrada.setOnClickListener(v ->
                serialManager.abrirEntrada()
        );

        btnSaida.setOnClickListener(v ->
                serialManager.abrirSaida()
        );
    }

    // 🔥 RECEIVER CORRETO (sem duplicação)
    private final BroadcastReceiver usbReceiver =
            new BroadcastReceiver() {

                @Override
                public void onReceive(Context context, Intent intent) {

                    if (ACTION_USB_PERMISSION.equals(intent.getAction())) {

                        UsbDevice device =
                                intent.getParcelableExtra(
                                        UsbManager.EXTRA_DEVICE
                                );

                        boolean granted =
                                intent.getBooleanExtra(
                                        UsbManager.EXTRA_PERMISSION_GRANTED,
                                        false
                                );

                        if (granted && device != null) {

                            Toast.makeText(
                                    context,
                                    "Permissão USB concedida",
                                    Toast.LENGTH_SHORT
                            ).show();

                            serialManager.conectar();

                        } else {

                            Toast.makeText(
                                    context,
                                    "Permissão negada",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
                }
            };

    @Override
    protected void onDestroy() {

        super.onDestroy();

        try {
            unregisterReceiver(usbReceiver);
        } catch (Exception ignored) {}
    }
}