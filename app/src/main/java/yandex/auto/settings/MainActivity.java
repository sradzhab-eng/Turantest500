package yandex.auto.settings;

import android.app.Activity;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcel;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends Activity {
    private static final String TAG = "TuranLite";
    private TextView logView;

    private void log(String s) {
        Log.i(TAG, s);
        if (logView != null) logView.append(s + "\n");
    }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(getResources().getIdentifier("activity_main", "layout", getPackageName()));
        logView = findViewById(getResources().getIdentifier("log", "id", getPackageName()));
        Button ru = findViewById(getResources().getIdentifier("btnRu", "id", getPackageName()));
        Button fb = findViewById(getResources().getIdentifier("btnFallback", "id", getPackageName()));
        log("=== Turan Lite v3 Cluster ===");
        log("package=" + getPackageName());
        ru.setOnClickListener(v -> callClusterRu());
        fb.setOnClickListener(v -> fallbackCarProperty());
    }

    private void callClusterRu() {
        log("--- Polymeric call: ability=1101 method=3402 value=23 ---");
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            Class<?> sm = Class.forName("android.os.ServiceManager");
            Method getService = sm.getDeclaredMethod("getService", String.class);
            IBinder binder = (IBinder) getService.invoke(null, "polymeric_service");
            if (binder == null) { log("FAIL: polymeric_service == null"); return; }

            data.writeInterfaceToken("com.tinnove.polymericservice.IPolymericService");
            data.writeInt(1);                // parcelable WTRequestModel present
            data.writeInt(1101);             // abilityCode VehicleCenter
            data.writeInt(3402);             // methodCode setClusterLanguage / set language value
            Map<String, Object> map = new HashMap<>();
            map.put("request_params_value", Integer.valueOf(23)); // 23 = ru
            data.writeMap(map);
            data.writeInt(1001);             // sdkVersionCode

            boolean ok = binder.transact(1, data, reply, 0); // transaction 1 = callMethod
            log("binder.transact result=" + ok);
            try { reply.readException(); log("reply: no exception"); } catch (Throwable t) { log("reply exception: " + t); }
            try { log("reply next int=" + reply.readInt()); } catch (Throwable ignored) {}
            log("Done. Смотри щиток, потом logcat -d -s TuranLite");
        } catch (Throwable t) {
            log("FAIL Polymeric: " + Log.getStackTraceString(t));
        } finally {
            reply.recycle(); data.recycle();
        }
    }

    private void fallbackCarProperty() {
        log("--- Fallback placeholder ---");
        log("Этот fallback надо оставить из v2: IP_CLUSTER_LANGUAGE_CODE=ru + sync 0→1.");
        log("Основной путь для щитка — Polymeric 1101/3402 value=23.");
    }
}
