package com.brightcove.player.event;

import android.util.Log;
import com.brightcove.player.util.ErrorUtil;
import java.util.concurrent.atomic.AtomicInteger;

/* loaded from: classes2.dex */
class InvocationContainer {
    private static String PROCESS_EVENT_METHOD_NAME = "processEvent";
    private static final String TAG = "com.brightcove.player.event.InvocationContainer";
    private static AtomicInteger count;

    /* renamed from: id */
    private int f234id;
    private boolean isDefault;
    private EventListener listener;
    private boolean shouldRemove;

    public InvocationContainer(EventListener eventListener, boolean z) {
        if (eventListener == null) {
            throw new IllegalArgumentException(ErrorUtil.getMessage(ErrorUtil.LISTENER_REQUIRED));
        }
        if (count == null) {
            count = new AtomicInteger();
        }
        this.f234id = count.incrementAndGet();
        this.listener = eventListener;
        this.isDefault = isDefaultListener(eventListener);
        this.shouldRemove = z;
    }

    private static boolean isDefaultListener(EventListener eventListener) {
        if (eventListener != null) {
            try {
                return eventListener.getClass().getMethod(PROCESS_EVENT_METHOD_NAME, Event.class).isAnnotationPresent(Default.class);
            } catch (NoSuchMethodException unused) {
                Log.e(TAG, PROCESS_EVENT_METHOD_NAME + " method seems to be missing from this handler!");
                return false;
            }
        }
        throw new IllegalArgumentException(ErrorUtil.getMessage(ErrorUtil.LISTENER_REQUIRED));
    }

    public int getToken() {
        return this.f234id;
    }

    public EventListener getListener() {
        return this.listener;
    }

    public boolean isDefault() {
        return this.isDefault;
    }

    public int getTotalCount() {
        return count.get();
    }

    public boolean shouldRemove() {
        return this.shouldRemove;
    }

    public String toString() {
        return "InvocationContainer (" + this.f234id + ")";
    }
}
