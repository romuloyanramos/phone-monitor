
package com.tom.phonemonitor;

import android.app.ActivityOptions;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Rect;
import android.util.DisplayMetrics;

import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

import java.util.List;

@CapacitorPlugin(name = "AppWindow")
public class AppWindowPlugin extends Plugin {

    @PluginMethod
    public void getApps(PluginCall call) {
        try {
            PackageManager pm = getContext().getPackageManager();
            List<ApplicationInfo> installed = pm.getInstalledApplications(0);

            JSArray apps = new JSArray();

            for (ApplicationInfo app : installed) {
                if (pm.getLaunchIntentForPackage(app.packageName) == null) {
                    continue;
                }

                if (app.packageName.equals(getContext().getPackageName())) {
                    continue;
                }

                if ((app.flags & ApplicationInfo.FLAG_SYSTEM) != 0) {
                    continue;
                }

                JSObject item = new JSObject();
                item.put("name", pm.getApplicationLabel(app).toString());
                item.put("packageName", app.packageName);

                apps.put(item);
            }

            JSObject result = new JSObject();
            result.put("apps", apps);
            call.resolve(result);

        } catch (Exception error) {
            call.reject("Não foi possível listar os aplicativos", error);
        }
    }

    @PluginMethod
    public void openApp(PluginCall call) {
        String packageName = call.getString("packageName");

        if (packageName == null || packageName.trim().isEmpty()) {
            call.reject("Nome do pacote não informado");
            return;
        }

        try {
            PackageManager pm = getContext().getPackageManager();
            Intent launchIntent = pm.getLaunchIntentForPackage(packageName);

            if (launchIntent == null) {
                call.reject("Esse aplicativo não pode ser aberto");
                return;
            }

            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            DisplayMetrics metrics = new DisplayMetrics();
            getActivity().getWindowManager()
                .getDefaultDisplay()
                .getRealMetrics(metrics);

            int width = metrics.widthPixels;
            int height = metrics.heightPixels;

            Rect bounds = new Rect(
                width / 10,
                height / 10,
                width * 8 / 10,
                height * 8 / 10
            );

            ActivityOptions options = ActivityOptions.makeBasic();
            options.setLaunchBounds(bounds);

            getContext().startActivity(
                launchIntent,
                options.toBundle()
            );

            JSObject result = new JSObject();
            result.put("attempted", true);
            result.put("message", "Solicitação de abertura enviada ao Android");

            call.resolve(result);

        } catch (Exception error) {
            call.reject("Não foi possível abrir esse aplicativo em janela", error);
        }
    }
}
