package com.brightcove.player.drm;

import android.util.Log;
import com.brightcove.player.model.Video;
import com.brightcove.player.util.Objects;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/* loaded from: classes2.dex */
public class BrightcoveMediaDrmCallback {
    protected static final String BRIGHTCOVE_BASE_URL = "https://wvlic.brightcove.com/proxy/";
    public static final String DEFAULT_URL = "defaultUrl";
    protected static final Map<String, String> REQUEST_HEADERS = Collections.singletonMap("Content-Type", "application/octet-stream");
    private static final String TAG = "BrightcoveMediaDrmCallback";
    protected final String defaultUrl;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    private Map<String, String> optionalHeaders = new ConcurrentHashMap();

    protected BrightcoveMediaDrmCallback(String str) {
        this.defaultUrl = str;
    }

    public Map<String, String> getOptionalHeaders() {
        this.lock.readLock().lock();
        try {
            return this.optionalHeaders;
        } finally {
            this.lock.readLock().unlock();
        }
    }

    public void setOptionalHeaders(Map<String, String> map) {
        this.lock.writeLock().lock();
        try {
            this.optionalHeaders = new ConcurrentHashMap(map);
        } finally {
            this.lock.writeLock().unlock();
        }
    }

    public void addOptionalHeaders(Map<String, String> map) {
        this.optionalHeaders.putAll((Map) Objects.requireNonNull(map, "optionalHeaders cannot be null"));
    }

    @Deprecated
    protected void setVideoHeaders(Map<String, Object> map) {
        setLicenseRequestHeaders(map);
    }

    protected void setLicenseRequestHeaders(Map<String, Object> map) {
        HashMap map2 = new HashMap();
        try {
            Object obj = map.get(Video.Fields.WIDEVINE_HEADERS);
            if (obj != null && (obj instanceof Map)) {
                Map map3 = (Map) obj;
                Log.i("DRM", "Adding headers for license request: " + map3);
                for (Map.Entry entry : map3.entrySet()) {
                    map2.put((String) entry.getKey(), (String) entry.getValue());
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "Failed to find license request headers.", e);
        }
        setOptionalHeaders(map2);
    }
}
