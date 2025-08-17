package com.brightcove.player.drm;

import android.net.Uri;
import com.brightcove.player.C1216C;
import com.google.android.exoplayer2.upstream.DataSourceInputStream;
import com.google.android.exoplayer2.upstream.DataSpec;
import com.google.android.exoplayer2.upstream.DefaultHttpDataSource;
import com.google.android.exoplayer2.upstream.HttpDataSource;
import com.google.android.exoplayer2.util.Util;
import java.io.IOException;
import java.util.Map;

/* loaded from: classes2.dex */
public final class DrmUtil extends BrightcoveDrmUtil {
    public static HttpDataSource createHttpDataSource(Map<String, String> map) {
        DefaultHttpDataSource defaultHttpDataSourceCreateDataSource = new DefaultHttpDataSource.Factory().setUserAgent(C1216C.HTTP_USER_AGENT).createDataSource();
        if (map != null) {
            for (Map.Entry<String, String> entry : map.entrySet()) {
                defaultHttpDataSourceCreateDataSource.setRequestProperty(entry.getKey(), entry.getValue());
            }
        }
        return defaultHttpDataSourceCreateDataSource;
    }

    public static HttpDataSource createHttpDataSource() {
        return createHttpDataSource(null);
    }

    public static byte[] executePost(String str, byte[] bArr, Map<String, String> map) throws IOException {
        HttpDataSource httpDataSourceCreateHttpDataSource = createHttpDataSource(map);
        if (bArr == null) {
            bArr = new byte[0];
        }
        DataSourceInputStream dataSourceInputStream = new DataSourceInputStream(httpDataSourceCreateHttpDataSource, new DataSpec.Builder().setUri(Uri.parse(str)).setHttpMethod(bArr != null ? 2 : 1).setHttpBody(bArr).setPosition(0L).setLength(-1L).setFlags(1).build());
        try {
            return Util.toByteArray(dataSourceInputStream);
        } finally {
            Util.closeQuietly(dataSourceInputStream);
        }
    }
}
