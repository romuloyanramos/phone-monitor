
package com.tom.phonemonitor;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Build;
import android.os.Debug;
import android.os.StatFs;
import android.os.Environment;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

import java.io.File;
import java.io.RandomAccessFile;

@CapacitorPlugin(name = "Hardware")
public class HardwarePlugin extends Plugin {

    @PluginMethod
    public void getInfo(PluginCall call) {
        JSObject result = new JSObject();

        try {
            ActivityManager manager =
                (ActivityManager) getContext().getSystemService(Context.ACTIVITY_SERVICE);

            ActivityManager.MemoryInfo memory = new ActivityManager.MemoryInfo();
            manager.getMemoryInfo(memory);

            long totalRam = memory.totalMem;
            long availableRam = memory.availMem;
            long usedRam = totalRam - availableRam;

            StatFs stat = new StatFs(Environment.getDataDirectory().getPath());
            long totalStorage = stat.getTotalBytes();
            long freeStorage = stat.getAvailableBytes();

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

            result.put("manufacturer", Build.MANUFACTURER);
            result.put("model", Build.MODEL);
            result.put("androidVersion", Build.VERSION.RELEASE);
            result.put("sdkVersion", Build.VERSION.SDK_INT);
            result.put("processors", Runtime.getRuntime().availableProcessors());

            result.put("ramTotal", totalRam);
            result.put("ramAvailable", availableRam);
            result.put("ramUsed", usedRam);

            result.put("storageTotal", totalStorage);
            result.put("storageFree", freeStorage);
            result.put("storageUsed", totalStorage - freeStorage);

            result.put("battery", battery);

            call.resolve(result);

        } catch (Exception error) {
            call.reject("Não foi possível consultar o hardware", error);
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
}
