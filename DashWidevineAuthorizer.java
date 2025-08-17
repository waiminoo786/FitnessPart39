package com.brightcove.player.edge;

import com.brightcove.player.model.SourceCollection;
import com.brightcove.player.model.Video;
import com.brightcove.player.util.Objects;
import java.util.HashMap;
import java.util.Map;

@Deprecated
/* loaded from: classes2.dex */
final class DashWidevineAuthorizer extends WidevineAuthorizer {
    DashWidevineAuthorizer() {
    }

    @Override // com.brightcove.player.edge.WidevineAuthorizer, com.brightcove.player.edge.Authorizer
    public Video configure(Video video, String str) {
        Map map;
        Objects.requireNonNull(video, "Video cannot be null");
        Objects.requireNonNull(str, "The Brightcove Authorization token cannot be null");
        for (SourceCollection sourceCollection : video.getSourceCollections().values()) {
            if (sourceCollection != null && hasWidevineKeySystems(sourceCollection)) {
                Map<String, Object> properties = video.getProperties();
                Object obj = properties.get(Video.Fields.WIDEVINE_HEADERS);
                if (obj instanceof Map) {
                    map = (Map) obj;
                } else {
                    map = new HashMap();
                    properties.put(Video.Fields.WIDEVINE_HEADERS, map);
                }
                map.put(Authorizer.BRIGHTCOVE_AUTHORIZATION_HEADER_KEY, str);
            }
        }
        return video;
    }
}
