package com.brightcove.player.edge;

import android.util.Log;
import java.util.List;

/* loaded from: classes2.dex */
public abstract class ErrorListener {
    private final String TAG = getClass().getSimpleName();

    @Deprecated
    public void onError(String str) {
    }

    public void onError(List<CatalogError> list) {
        Log.e(this.TAG, list.toString());
    }
}
