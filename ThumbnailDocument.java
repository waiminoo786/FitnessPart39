package com.brightcove.player.mediacontroller;

import java.util.Collections;
import java.util.List;

/* loaded from: classes2.dex */
public interface ThumbnailDocument {
    public static final ThumbnailDocument EMPTY = new ThumbnailDocument() { // from class: com.brightcove.player.mediacontroller.ThumbnailDocument.1
        @Override // com.brightcove.player.mediacontroller.ThumbnailDocument
        public TimedThumbnail get(long j) {
            return TimedThumbnail.EMPTY;
        }

        @Override // com.brightcove.player.mediacontroller.ThumbnailDocument
        public List<TimedThumbnail> getAll() {
            return Collections.emptyList();
        }
    };

    TimedThumbnail get(long j);

    List<TimedThumbnail> getAll();
}
