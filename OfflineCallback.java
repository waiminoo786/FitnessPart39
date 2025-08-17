package com.brightcove.player.edge;

/* loaded from: classes2.dex */
public interface OfflineCallback<R> {
    void onFailure(Throwable th);

    void onSuccess(R r);
}
