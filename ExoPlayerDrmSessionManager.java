package com.brightcove.player.drm;

import android.text.TextUtils;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.drm.DefaultDrmSessionManager;
import com.google.android.exoplayer2.drm.DrmSessionManager;
import com.google.android.exoplayer2.drm.DrmSessionManagerProvider;
import com.google.android.exoplayer2.drm.DummyExoMediaDrm;
import com.google.android.exoplayer2.drm.ExoMediaDrm;
import com.google.android.exoplayer2.drm.FrameworkMediaDrm;
import com.google.android.exoplayer2.drm.MediaDrmCallback;
import com.google.android.exoplayer2.drm.UnsupportedDrmException;
import com.google.android.exoplayer2.util.Assertions;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/* loaded from: classes2.dex */
public class ExoPlayerDrmSessionManager implements DrmSession {
    private final DefaultDrmSessionManager defaultDrmSessionManager;
    private final DrmSessionManagerProvider drmSessionManagerProvider;
    private FrameworkMediaDrm fwMediaDrm;
    private final Map<String, String> sourceProperties;

    @Override // com.brightcove.player.drm.BrightcoveDrmSession
    @Deprecated
    public DrmException getDrmError() {
        return null;
    }

    @Override // com.brightcove.player.drm.BrightcoveDrmSession
    @Deprecated
    public byte[] getOfflineLicenseKeySetId() {
        return new byte[0];
    }

    @Deprecated
    public ExoPlayerDrmSessionManager(UUID uuid, ExoMediaDrm.Provider provider, MediaDrmCallback mediaDrmCallback, HashMap<String, String> map) {
        this(uuid, provider, mediaDrmCallback, map, new HashMap());
    }

    private ExoPlayerDrmSessionManager(UUID uuid, ExoMediaDrm.Provider provider, MediaDrmCallback mediaDrmCallback, HashMap<String, String> map, Map<String, String> map2) {
        this.drmSessionManagerProvider = new DrmSessionManagerProvider() { // from class: com.brightcove.player.drm.ExoPlayerDrmSessionManager.1
            @Override // com.google.android.exoplayer2.drm.DrmSessionManagerProvider
            public DrmSessionManager get(MediaItem mediaItem) {
                return ExoPlayerDrmSessionManager.this.defaultDrmSessionManager;
            }
        };
        DefaultDrmSessionManager.Builder builder = new DefaultDrmSessionManager.Builder();
        this.sourceProperties = map2;
        if (map2 != null) {
            if (!TextUtils.isEmpty(map2.get("securityLevel"))) {
                builder.setUuidAndExoMediaDrmProvider(uuid, new ExoMediaDrm.Provider() { // from class: com.brightcove.player.drm.ExoPlayerDrmSessionManager$$ExternalSyntheticLambda0
                    @Override // com.google.android.exoplayer2.drm.ExoMediaDrm.Provider
                    public final ExoMediaDrm acquireExoMediaDrm(UUID uuid2) {
                        return this.f$0.m176xfc22761c(uuid2);
                    }
                });
            }
            if (!TextUtils.isEmpty(map2.get("multiSession"))) {
                builder.setMultiSession(Boolean.parseBoolean(map2.get("multiSession")));
            }
        } else {
            builder.setUuidAndExoMediaDrmProvider(uuid, provider);
        }
        if (map != null) {
            builder.setKeyRequestParameters(map);
        }
        this.defaultDrmSessionManager = builder.build(mediaDrmCallback);
    }

    /* renamed from: lambda$new$0$com-brightcove-player-drm-ExoPlayerDrmSessionManager */
    /* synthetic */ ExoMediaDrm m176xfc22761c(UUID uuid) {
        try {
            FrameworkMediaDrm frameworkMediaDrmNewInstance = FrameworkMediaDrm.newInstance(uuid);
            this.fwMediaDrm = frameworkMediaDrmNewInstance;
            frameworkMediaDrmNewInstance.setPropertyString("securityLevel", this.sourceProperties.get("securityLevel"));
            return this.fwMediaDrm;
        } catch (UnsupportedDrmException | IllegalArgumentException e) {
            e.printStackTrace();
            return new DummyExoMediaDrm();
        }
    }

    public void setMode(int i, byte[] bArr) {
        this.defaultDrmSessionManager.setMode(i, bArr);
    }

    public DefaultDrmSessionManager getDrmSessionManager() {
        return this.defaultDrmSessionManager;
    }

    public DrmSessionManagerProvider getDrmSessionManagerProvider() {
        return this.drmSessionManagerProvider;
    }

    @Override // com.brightcove.player.drm.BrightcoveDrmSession
    @Deprecated
    public Map<String, String> queryKeyStatus() {
        return Collections.emptyMap();
    }

    @Override // com.brightcove.player.drm.BrightcoveDrmSession
    public String getPropertyString(String str) {
        FrameworkMediaDrm frameworkMediaDrm = this.fwMediaDrm;
        return frameworkMediaDrm != null ? frameworkMediaDrm.getPropertyString(str) : "";
    }

    @Override // com.brightcove.player.drm.BrightcoveDrmSession
    public byte[] getPropertyByteArray(String str) {
        FrameworkMediaDrm frameworkMediaDrm = this.fwMediaDrm;
        if (frameworkMediaDrm != null) {
            return frameworkMediaDrm.getPropertyByteArray(str);
        }
        return null;
    }

    @Override // com.brightcove.player.drm.BrightcoveDrmSession
    public void setPropertyString(String str, String str2) {
        FrameworkMediaDrm frameworkMediaDrm = this.fwMediaDrm;
        if (frameworkMediaDrm != null) {
            frameworkMediaDrm.setPropertyString(str, str2);
        }
    }

    @Override // com.brightcove.player.drm.BrightcoveDrmSession
    public void setPropertyByteArray(String str, byte[] bArr) {
        FrameworkMediaDrm frameworkMediaDrm = this.fwMediaDrm;
        if (frameworkMediaDrm != null) {
            frameworkMediaDrm.setPropertyByteArray(str, bArr);
        }
    }

    public Map<String, String> getSourceProperties() {
        return this.sourceProperties;
    }

    public static class Builder {
        private UUID uuid = null;
        private ExoMediaDrm.Provider mediaDrm = FrameworkMediaDrm.DEFAULT_PROVIDER;
        private MediaDrmCallback callback = new MediaDrmCallback() { // from class: com.brightcove.player.drm.ExoPlayerDrmSessionManager.Builder.1
            @Override // com.google.android.exoplayer2.drm.MediaDrmCallback
            public byte[] executeKeyRequest(UUID uuid, ExoMediaDrm.KeyRequest keyRequest) {
                return new byte[0];
            }

            @Override // com.google.android.exoplayer2.drm.MediaDrmCallback
            public byte[] executeProvisionRequest(UUID uuid, ExoMediaDrm.ProvisionRequest provisionRequest) {
                return new byte[0];
            }
        };
        private HashMap<String, String> optionalKeyRequestParameters = new HashMap<>();
        private Map<String, String> properties = null;

        public Builder setUuid(UUID uuid) {
            this.uuid = uuid;
            return this;
        }

        public Builder setMediaDrm(ExoMediaDrm.Provider provider) {
            this.mediaDrm = (ExoMediaDrm.Provider) Assertions.checkNotNull(provider);
            return this;
        }

        public Builder setCallback(MediaDrmCallback mediaDrmCallback) {
            this.callback = (MediaDrmCallback) Assertions.checkNotNull(mediaDrmCallback);
            return this;
        }

        public Builder setOptionalKeyRequestParameters(HashMap<String, String> map) {
            this.optionalKeyRequestParameters = map;
            return this;
        }

        public Builder setProperties(Map<String, String> map) {
            this.properties = map;
            return this;
        }

        public ExoPlayerDrmSessionManager build() {
            return new ExoPlayerDrmSessionManager(this.uuid, this.mediaDrm, this.callback, this.optionalKeyRequestParameters, this.properties);
        }
    }
}
