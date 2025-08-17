package com.brightcove.player.edge;

import android.text.TextUtils;
import ch.qos.logback.classic.spi.CallerData;
import com.brightcove.player.model.DeliveryType;
import com.brightcove.player.model.Source;
import com.brightcove.player.model.SourceCollection;
import com.brightcove.player.model.Video;
import com.brightcove.player.util.Objects;
import com.huawei.hms.framework.common.ContainerUtils;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

/* loaded from: classes2.dex */
final class HLSeAuthorizer implements Authorizer {
    private static final String DEFAULT_HLSE_ENCRYPTION = "aes128";

    HLSeAuthorizer() {
    }

    @Override // com.brightcove.player.edge.Authorizer
    public Video configure(Video video, String str) {
        Objects.requireNonNull(video, "Video cannot be null");
        Objects.requireNonNull(str, "The Brightcove Authorization token cannot be null");
        for (Source source : findHLSeSource(video)) {
            if (isHLSeSource(source)) {
                source.getProperties().put("url", updateAuthorizationTokenToUrl(source.getUrl(), str));
            }
        }
        return video;
    }

    @Override // com.brightcove.player.edge.Authorizer
    public String findAuthorizationToken(Video video) {
        Objects.requireNonNull(video, "Video cannot be null");
        Iterator<Source> it = findHLSeSource(video).iterator();
        String strFindBcovAuthToken = null;
        while (it.hasNext()) {
            strFindBcovAuthToken = findBcovAuthToken(it.next().getUrl());
            if (!TextUtils.isEmpty(strFindBcovAuthToken)) {
                break;
            }
        }
        return strFindBcovAuthToken;
    }

    static String updateAuthorizationTokenToUrl(String str, String str2) {
        Objects.requireNonNull(str, "The URL cannot be null");
        Objects.requireNonNull(str2, "The Brightcove Authorization token cannot be null");
        if (hasBrightcoveAuthorizationQueryParam(str)) {
            return replaceAuthorizationTokenToUrl(str, str2);
        }
        return appendAuthorizationTokenToUrl(str, str2);
    }

    private static Set<Source> findHLSeSource(Video video) {
        Objects.requireNonNull(video, "Video cannot be null");
        SourceCollection sourceCollectionByDeliveryType = video.getSourceCollectionByDeliveryType(DeliveryType.HLS);
        HashSet hashSet = new HashSet();
        if (sourceCollectionByDeliveryType != null) {
            for (Source source : sourceCollectionByDeliveryType.getSources()) {
                if (isHLSeSource(source)) {
                    hashSet.add(source);
                }
            }
        }
        return hashSet;
    }

    static boolean isHLSeSource(Source source) {
        Objects.requireNonNull(source, "Source cannot be null");
        return source.getUrl().contains("aes128") || source.getProperties().containsKey(Source.Fields.ENCRYPTION);
    }

    private static boolean hasBrightcoveAuthorizationQueryParam(String str) {
        Objects.requireNonNull(str, "The URL cannot be null");
        return str.contains(Authorizer.BRIGHTCOVE_AUTHORIZATION_QUERY_PARAM_KEY);
    }

    private static String appendAuthorizationTokenToUrl(String str, String str2) {
        Objects.requireNonNull(str, "The URL cannot be null");
        Objects.requireNonNull(str2, "The Brightcove Authorization token cannot be null");
        StringBuilder sb = new StringBuilder();
        sb.append(str);
        if (str.contains(CallerData.f197NA)) {
            sb.append(ContainerUtils.FIELD_DELIMITER);
        } else {
            sb.append(CallerData.f197NA);
        }
        return sb.append("bcov_auth=").append(str2).toString();
    }

    private static String replaceAuthorizationTokenToUrl(String str, String str2) {
        Objects.requireNonNull(str, "The URL cannot be null");
        Objects.requireNonNull(str2, "The Brightcove Authorization token cannot be null");
        StringBuilder sb = new StringBuilder();
        String[] strArrSplit = str.split("\\?");
        if (strArrSplit.length == 2) {
            sb.append(strArrSplit[0]).append(CallerData.f197NA);
            String[] strArrSplit2 = strArrSplit[1].split(ContainerUtils.FIELD_DELIMITER);
            for (int i = 0; i < strArrSplit2.length; i++) {
                if (i != 0) {
                    sb.append(ContainerUtils.FIELD_DELIMITER);
                }
                if (strArrSplit2[i].contains(Authorizer.BRIGHTCOVE_AUTHORIZATION_QUERY_PARAM_KEY)) {
                    sb.append("bcov_auth=").append(str2);
                } else {
                    sb.append(strArrSplit2[i]);
                }
            }
        }
        return sb.toString();
    }

    private static String findBcovAuthToken(String str) {
        Objects.requireNonNull(str, "The URL cannot be null");
        String[] strArrSplit = str.split("\\?");
        if (strArrSplit.length == 2) {
            for (String str2 : strArrSplit[1].split(ContainerUtils.FIELD_DELIMITER)) {
                if (str2.contains(Authorizer.BRIGHTCOVE_AUTHORIZATION_QUERY_PARAM_KEY)) {
                    return str2.split(ContainerUtils.KEY_VALUE_DELIMITER)[1];
                }
            }
        }
        return null;
    }
}
