
package com.tom.phonemonitor;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Environment;
import android.os.StatFs;
import android.provider.Settings;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

import java.io.RandomAccessFile;

@CapacitorPlugin(name = "Hardware")
public class HardwarePlugin extends Plugin {

    @PluginMethod
    public void getInfo(PluginCall call) {
        try {
            ActivityManager manager =
                (ActivityManager) getContext().getSystemService(Context.ACTIVITY_SERVICE);

            ActivityManager.MemoryInfo memory = new ActivityManager.MemoryInfo();
            manager.getMemoryInfo(memory);

            long totalRam = memory.totalMem;
            long availableRam = memory.availMem;

            StatFs stat = new StatFs(Environment.getDataDirectory().getPath());

            Intent batteryIntent = getContext().registerReceiver(
                null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            );

            int battery = -1;

            if (batteryIntent != null) {
                int level = batteryIntent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                int scale = batteryIntent.getIntExtra(BatteryManager.EXTRA_SCALE, -1);

                if (level >= 0 && scale > 0) {
                    battery = Math.round(level * 100f / scale);
                }
            }

            JSObject result = new JSObject();

            result.put("manufacturer", Build.MANUFACTURER);
            result.put("model", Build.MODEL);
            result.put("androidVersion", Build.VERSION.RELEASE);
            result.put("sdkVersion", Build.VERSION.SDK_INT);
            result.put("processors", Runtime.getRuntime().availableProcessors());

            result.put("ramTotal", totalRam);
            result.put("ramAvailable", availableRam);
            result.put("ramUsed", totalRam - availableRam);

            result.put("storageTotal", stat.getTotalBytes());
            result.put("storageFree", stat.getAvailableBytes());
            result.put("storageUsed", stat.getTotalBytes() - stat.getAvailableBytes());

            result.put("battery", battery);

            call.resolve(result);

        } catch (Exception error) {
            call.reject("Erro ao consultar hardware", error);
        }
    }

    @PluginMethod
    public void getCpuInfo(PluginCall call) {
        JSObject result = new JSObject();

        try {
            result.put("cores", Runtime.getRuntime().availableProcessors());

            String model = "Indisponível";

            try (RandomAccessFile file =
                new RandomAccessFile("/proc/cpuinfo", "r")) {

                String line;

                while ((line = file.readLine()) != null) {
                    if (line.toLowerCase().startsWith("model name")
                        || line.toLowerCase().startsWith("hardware")) {

                        String[] parts = line.split(":", 2);

                        if (parts.length > 1) {
                            model = parts[1].trim();
                            break;
                        }
                    }
                }
            } catch (Exception ignored) {}

            result.put("model", model);
            call.resolve(result);

        } catch (Exception error) {
            call.reject("Erro ao consultar CPU", error);
        }
    }

    @PluginMethod
    public void startOverlay(PluginCall call) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                && !Settings.canDrawOverlays(getContext())) {

                Intent settingsIntent = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getContext().getPackageName())
                );

                getActivity().startActivity(settingsIntent);

                JSObject result = new JSObject();
                result.put("permissionRequired", true);
                call.resolve(result);
                return;
            }

            Intent serviceIntent = new Intent(getContext(), OverlayService.class);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                getContext().startForegroundService(serviceIntent);
            } else {
                getContext().startService(serviceIntent);
            }

            JSObject result = new JSObject();
            result.put("started", true);
            call.resolve(result);

        } catch (Exception error) {
            call.reject("Não foi possível iniciar a janela flutuante", error);
        }
    }

    @PluginMethod
    public void stopOverlay(PluginCall call) {
        try {
            Intent serviceIntent = new Intent(getContext(), OverlayService.class);
            getContext().stopService(serviceIntent);

            JSObject result = new JSObject();
            result.put("stopped", true);
            call.resolve(result);

        } catch (Exception error) {
            call.reject("Não foi possível fechar a janela flutuante", error);
        }
    }
}
