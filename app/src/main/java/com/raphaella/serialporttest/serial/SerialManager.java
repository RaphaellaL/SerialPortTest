package com.raphaella.serialporttest.serial;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbManager;
import android.widget.Toast;

import com.hoho.android.usbserial.driver.UsbSerialDriver;
import com.hoho.android.usbserial.driver.UsbSerialPort;
import com.hoho.android.usbserial.driver.UsbSerialProber;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class SerialManager {

    private UsbSerialPort serialPort;
    private final Context context;

    public SerialManager(Context context) {
        this.context = context;
    }

    public boolean conectar() {

        UsbManager usbManager =
                (UsbManager) context.getSystemService(Context.USB_SERVICE);

        List<UsbSerialDriver> drivers =
                UsbSerialProber.getDefaultProber()
                        .findAllDrivers(usbManager);

        if (drivers.isEmpty()) {
            Toast.makeText(context,
                    "Nenhum dispositivo USB encontrado",
                    Toast.LENGTH_LONG).show();
            return false;
        }

        UsbSerialDriver driver = drivers.get(0);
        UsbDevice device = driver.getDevice();

        // 🔥 PEDIR PERMISSÃO PRIMEIRO
        if (!usbManager.hasPermission(device)) {

            PendingIntent permissionIntent =
                    PendingIntent.getBroadcast(
                            context,
                            0,
                            new Intent("USB_PERMISSION"),
                            PendingIntent.FLAG_IMMUTABLE
                    );

            usbManager.requestPermission(device, permissionIntent);

            Toast.makeText(context,
                    "Solicitando permissão USB",
                    Toast.LENGTH_LONG).show();

            return false;
        }

        UsbDeviceConnection connection =
                usbManager.openDevice(device);

        if (connection == null) {
            Toast.makeText(context,
                    "Falha ao abrir USB",
                    Toast.LENGTH_LONG).show();
            return false;
        }

        serialPort = driver.getPorts().get(0);

        try {
            serialPort.open(connection);

            serialPort.setParameters(
                    9600,
                    8,
                    UsbSerialPort.STOPBITS_1,
                    UsbSerialPort.PARITY_NONE
            );

            serialPort.setDTR(true);
            serialPort.setRTS(true);

            Toast.makeText(context,
                    "Serial conectada",
                    Toast.LENGTH_LONG).show();

            return true;

        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public void enviar(String comando) {

        try {
            //trasformei o comando em bytes ,pois o 22222222 em bytes são outros carcteres
            comando.getBytes(StandardCharsets.UTF_8);
            byte[] data = comando.getBytes(StandardCharsets.UTF_8);

            serialPort.write(data, 1000);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void abrirEntrada() {
        enviar("22222222");
    }

    public void abrirSaida() {
        enviar("33333333");
    }

    public void fechar() {
        if (serialPort != null) {
            try {
                serialPort.close();
            } catch (IOException ignored) {}
        }
    }

    public void onUsbPermissionResult(boolean granted, UsbDevice device) {

        if (granted) {
            conectar(); // reconecta após permissão
        }
    }
}