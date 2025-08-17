package com.brightcove.player.edge;

import android.content.Context;
import com.brightcove.player.OfflinePlaybackPlugin;
import com.brightcove.player.edge.AbstractOfflineCatalog;
import com.brightcove.player.edge.Catalog;
import com.brightcove.player.event.EventEmitter;
import com.brightcove.player.model.DeliveryType;
import com.brightcove.player.offline.DaggerOfflinePlaybackSupport;
import com.brightcove.player.offline.DashDownloadable;
import com.brightcove.player.offline.DownloadFileCreator;
import com.brightcove.player.offline.MediaDownloadable;
import java.util.Map;

/* loaded from: classes2.dex */
public class OfflineCatalog extends AbstractOfflineCatalog {
    static {
        MediaDownloadable.registerDownloadable(DeliveryType.DASH, DashDownloadable.class);
        OfflinePlaybackPlugin.getInstance().initialize(DaggerOfflinePlaybackSupport.create());
    }

    @Deprecated
    public OfflineCatalog(Context context, EventEmitter eventEmitter, String str) {
        super(context, eventEmitter, str, "", Catalog.DEFAULT_EPA_BASE_URL);
    }

    @Deprecated
    public OfflineCatalog(Context context, EventEmitter eventEmitter, String str, String str2) {
        super(context, eventEmitter, str, str2, Catalog.DEFAULT_EDGE_BASE_URL);
    }

    @Deprecated
    public OfflineCatalog(Context context, EventEmitter eventEmitter, String str, String str2, String str3) {
        super(context, eventEmitter, str, str2, str3);
    }

    @Deprecated
    public OfflineCatalog(Context context, EventEmitter eventEmitter, String str, String str2, String str3, DownloadFileCreator downloadFileCreator) {
        super(context, eventEmitter, str, str2, str3, downloadFileCreator);
    }

    private OfflineCatalog(Builder builder) {
        super(builder);
    }

    public static class Builder extends AbstractOfflineCatalog.Builder<Builder> {
        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.brightcove.player.edge.AbstractOfflineCatalog.Builder, com.brightcove.player.edge.Catalog.AbstractBuilder
        public Builder self() {
            return this;
        }

        @Override // com.brightcove.player.edge.Catalog.AbstractBuilder
        public /* bridge */ /* synthetic */ Catalog.AbstractBuilder setBaseURL(String str) {
            return super.setBaseURL(str);
        }

        @Override // com.brightcove.player.edge.AbstractOfflineCatalog.Builder
        public /* bridge */ /* synthetic */ AbstractOfflineCatalog.Builder setDownloadFileCreator(DownloadFileCreator downloadFileCreator) {
            return super.setDownloadFileCreator(downloadFileCreator);
        }

        @Override // com.brightcove.player.edge.Catalog.AbstractBuilder
        public /* bridge */ /* synthetic */ Catalog.AbstractBuilder setPolicy(String str) {
            return super.setPolicy(str);
        }

        @Override // com.brightcove.player.edge.Catalog.AbstractBuilder
        public /* bridge */ /* synthetic */ Catalog.AbstractBuilder setProperties(Map map) {
            return super.setProperties(map);
        }

        public Builder(Context context, EventEmitter eventEmitter, String str) {
            super(context, eventEmitter, str);
        }

        @Override // com.brightcove.player.edge.Catalog.AbstractBuilder
        public OfflineCatalog build() {
            return new OfflineCatalog(this);
        }
    }
}
