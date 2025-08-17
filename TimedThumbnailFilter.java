package com.brightcove.player.mediacontroller;

import java.util.List;

/* loaded from: classes2.dex */
public interface TimedThumbnailFilter {
    public static final TimedThumbnailFilter NO_FILTER = new TimedThumbnailFilter() { // from class: com.brightcove.player.mediacontroller.TimedThumbnailFilter$$ExternalSyntheticLambda0
        @Override // com.brightcove.player.mediacontroller.TimedThumbnailFilter
        public final List filter(List list) {
            return TimedThumbnailFilter.lambda$static$0(list);
        }
    };

    static /* synthetic */ List lambda$static$0(List list) {
        return list;
    }

    List<TimedThumbnail> filter(List<TimedThumbnail> list);
}
