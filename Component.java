package com.brightcove.player.event;

import androidx.core.app.NotificationCompat;

@Emits(events = {"sample", NotificationCompat.CATEGORY_EVENT, AbstractEvent.LIST})
@ListensFor(events = {"play", "stop"})
/* loaded from: classes2.dex */
public interface Component {
}
