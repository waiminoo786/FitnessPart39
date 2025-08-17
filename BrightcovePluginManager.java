package com.brightcove.player.management;

import android.util.Log;
import com.brightcove.player.BuildConfig;
import com.brightcove.player.event.AbstractComponent;
import com.brightcove.player.event.AbstractEvent;
import com.brightcove.player.event.Default;
import com.brightcove.player.event.Emits;
import com.brightcove.player.event.Event;
import com.brightcove.player.event.EventEmitter;
import com.brightcove.player.event.EventListener;
import com.brightcove.player.event.EventType;
import com.brightcove.player.event.ListensFor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Emits(events = {"version"})
@ListensFor(events = {EventType.REGISTER_PLUGIN})
/* loaded from: classes2.dex */
public class BrightcovePluginManager extends AbstractComponent {
    private static final String CRASHLYTICS_LOG = "log";
    private static final String TAG = "BrightcovePluginManager";
    private Class<?> crashlyticsClass;
    private Method crashlyticsLogMethod;
    private boolean isCrashlyticsAvailable;
    OnRegisterPluginListener onRegisterPluginListener;
    private List<String> pluginsInUse;

    public String getCommitIdentifier() {
        return BuildConfig.COMMIT_ID;
    }

    public String getReleaseIdentifier() {
        return BuildConfig.RELEASE_ID;
    }

    public BrightcovePluginManager(EventEmitter eventEmitter) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        super(eventEmitter, BrightcovePluginManager.class);
        this.pluginsInUse = new ArrayList();
        initializeListeners();
        checkForCrashlytics();
        generateCrashlyticsMethods();
        crashlyticsLog("Git Commit SHA: 6e2d44825d5508771f17394bd10e115bb4910acd");
        crashlyticsLog("Release Number: 7.1.4");
        HashMap map = new HashMap();
        map.put(AbstractEvent.BUILD_VERSION, BuildConfig.RELEASE_ID);
        getEventEmitter().emit("version", map);
    }

    protected void initializeListeners() {
        OnRegisterPluginListener onRegisterPluginListener = new OnRegisterPluginListener();
        this.onRegisterPluginListener = onRegisterPluginListener;
        addListener(EventType.REGISTER_PLUGIN, onRegisterPluginListener);
    }

    protected void checkForCrashlytics() {
        try {
            this.crashlyticsClass = Class.forName("com.crashlytics.android.Crashlytics");
            this.isCrashlyticsAvailable = true;
        } catch (ClassNotFoundException unused) {
            Log.i(TAG, "Crashlytics was not found. Logging to console only.");
            this.isCrashlyticsAvailable = false;
        }
    }

    protected void generateCrashlyticsMethods() {
        if (this.isCrashlyticsAvailable) {
            try {
                this.crashlyticsLogMethod = this.crashlyticsClass.getMethod("log", String.class);
            } catch (NoSuchMethodException unused) {
                Log.i(TAG, "Failed to wrap crashlytics methods.");
            }
        }
    }

    protected class OnRegisterPluginListener implements EventListener {
        protected OnRegisterPluginListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            if (event.properties.containsKey(AbstractEvent.PLUGIN_NAME)) {
                String str = (String) event.properties.get(AbstractEvent.PLUGIN_NAME);
                Log.v(BrightcovePluginManager.TAG, "OnRegisterPluginListener: plugin: " + str);
                if (BrightcovePluginManager.this.pluginsInUse.contains(str)) {
                    return;
                }
                BrightcovePluginManager.this.pluginsInUse.add(str);
            }
        }
    }

    public void crashlyticsLog(String str) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        Method method;
        Log.d(TAG, "crashlyticsLog: " + str);
        if (!this.isCrashlyticsAvailable || (method = this.crashlyticsLogMethod) == null) {
            return;
        }
        try {
            method.invoke(null, str);
        } catch (IllegalAccessException unused) {
            Log.i(TAG, "crashlyticsLog: Illegal access exception occurred.");
        } catch (IllegalArgumentException unused2) {
            Log.i(TAG, "crashlyticsLog: Illegal argument exception occurred.");
        } catch (InvocationTargetException unused3) {
            Log.i(TAG, "crashlyticsLog: Invocation target exception occurred.");
        }
    }

    public List<String> getPluginsInUse() {
        return this.pluginsInUse;
    }
}
