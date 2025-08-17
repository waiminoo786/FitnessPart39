package com.brightcove.player.drm;

import android.text.TextUtils;
import android.util.Log;
import com.brightcove.player.model.Source;
import com.google.android.exoplayer2.drm.ExoMediaDrm;
import com.google.android.exoplayer2.drm.MediaDrmCallback;
import com.google.android.exoplayer2.drm.MediaDrmCallbackException;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/* loaded from: classes2.dex */
public class WidevineMediaDrmCallback extends BrightcoveMediaDrmCallback implements MediaDrmCallback {
    public static final WidevineMediaDrmCallback EMPTY = new WidevineMediaDrmCallback(null);
    private static final String TAG = "WidevineMediaDrmCallback";

    public WidevineMediaDrmCallback(String str) {
        super(str);
    }

    public static WidevineMediaDrmCallback create(Map<String, Object> map, Map<String, Object> map2) {
        Map map3;
        Map map4 = (Map) map2.get(Source.Fields.KEY_SYSTEMS);
        String str = (map4 == null || (map3 = (Map) map4.get(Source.Fields.WIDEVINE_KEY_SYSTEM)) == null) ? null : (String) map3.get(Source.Fields.LICENSE_URL);
        if (str == null) {
            str = (String) map.get(BrightcoveMediaDrmCallback.DEFAULT_URL);
        }
        if (str == null) {
            String str2 = (String) map.get("id");
            if (TextUtils.isEmpty(str2)) {
                Log.e(TAG, "Video ID required for Brightcove Widevine Modular videos.");
            } else {
                str = "https://wvlic.brightcove.com/proxy/" + str2;
            }
        }
        WidevineMediaDrmCallback widevineMediaDrmCallback = new WidevineMediaDrmCallback(str);
        widevineMediaDrmCallback.setLicenseRequestHeaders(map);
        return widevineMediaDrmCallback;
    }

    @Override // com.google.android.exoplayer2.drm.MediaDrmCallback
    public byte[] executeProvisionRequest(UUID uuid, ExoMediaDrm.ProvisionRequest provisionRequest) throws MediaDrmCallbackException {
        try {
            return executeProvisionRequest(provisionRequest.getDefaultUrl(), provisionRequest.getData());
        } catch (IOException e) {
            Log.v(TAG, e.toString());
            return null;
        }
    }

    @Override // com.google.android.exoplayer2.drm.MediaDrmCallback
    public byte[] executeKeyRequest(UUID uuid, ExoMediaDrm.KeyRequest keyRequest) throws MediaDrmCallbackException {
        try {
            return executeKeyRequest(keyRequest.getLicenseServerUrl(), keyRequest.getData());
        } catch (IOException e) {
            Log.v(TAG, e.toString());
            return null;
        }
    }

    protected byte[] executeProvisionRequest(String str, byte[] bArr) throws IOException {
        if (TextUtils.isEmpty(str)) {
            str = this.defaultUrl;
        }
        return DrmUtil.executePost(str + "&signedRequest=" + new String(bArr), null, null);
    }

    protected byte[] executeKeyRequest(String str, byte[] bArr) throws IOException {
        if (TextUtils.isEmpty(str)) {
            str = this.defaultUrl;
        }
        HashMap map = new HashMap(REQUEST_HEADERS);
        Map<String, String> optionalHeaders = getOptionalHeaders();
        if (optionalHeaders != null) {
            map.putAll(optionalHeaders);
        }
        return DrmUtil.executePost(str, bArr, map);
    }
}
