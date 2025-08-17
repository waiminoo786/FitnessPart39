package com.brightcove.player.mediacontroller;

import android.net.Uri;
import java.util.Objects;

/* loaded from: classes2.dex */
public class TimedThumbnail {
    public static final TimedThumbnail EMPTY = new TimedThumbnail(-1, -1, Uri.EMPTY);
    private final long endTime;
    private final long startTime;
    private final Uri thumbnailUri;

    public TimedThumbnail(long j, long j2, Uri uri) {
        this.startTime = j;
        this.endTime = j2;
        this.thumbnailUri = (Uri) Objects.requireNonNull(uri);
    }

    public long getStartTime() {
        return this.startTime;
    }

    public long getEndTime() {
        return this.endTime;
    }

    public Uri getThumbnailUri() {
        return this.thumbnailUri;
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        TimedThumbnail timedThumbnail = (TimedThumbnail) obj;
        return this.startTime == timedThumbnail.startTime && this.endTime == timedThumbnail.endTime && Objects.equals(this.thumbnailUri, timedThumbnail.thumbnailUri);
    }

    public int hashCode() {
        return Objects.hash(Long.valueOf(this.startTime), Long.valueOf(this.endTime), this.thumbnailUri);
    }
}
