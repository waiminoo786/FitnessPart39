package com.brightcove.player.event;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import java.lang.Thread;
import java.lang.ref.WeakReference;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/* loaded from: classes2.dex */
public abstract class BackgroundEventListener implements EventListener {
    private static final long DELAY_INTERVAL = 500;
    private static final String TAG = "BackgroundEventListener";
    private Runnable backgroundCallback = new Runnable() { // from class: com.brightcove.player.event.BackgroundEventListener$$ExternalSyntheticLambda0
        @Override // java.lang.Runnable
        public final void run() {
            this.f$0.m6250lambda$new$0$combrightcoveplayereventBackgroundEventListener();
        }
    };
    private BackgroundHandler backgroundHandler;
    private ExecutorService executorService;

    public abstract void backgroundProcessEvent(Event event);

    public BackgroundEventListener() {
        startBackgroundThread();
    }

    /* renamed from: lambda$new$0$com-brightcove-player-event-BackgroundEventListener, reason: not valid java name */
    /* synthetic */ void m6250lambda$new$0$combrightcoveplayereventBackgroundEventListener() {
        Looper.prepare();
        this.backgroundHandler = new BackgroundHandler(this);
        Looper.loop();
    }

    @Override // com.brightcove.player.event.EventListener
    public final void processEvent(Event event) {
        sendMessageSafely(2, event);
    }

    public void destroyBackgroundThread() {
        sendMessageSafely(1, null);
    }

    private void sendMessageSafely(int i, Object obj) {
        startBackgroundThread();
        long jCurrentTimeMillis = System.currentTimeMillis();
        while (this.backgroundHandler == null && System.currentTimeMillis() - jCurrentTimeMillis < 500) {
        }
        BackgroundHandler backgroundHandler = this.backgroundHandler;
        if (backgroundHandler == null) {
            Log.w(TAG, "Unable to send message of type " + BackgroundHandler.getMessageType(i) + "(" + i + ") because there is no background handler.");
        } else {
            this.backgroundHandler.sendMessageSafely(backgroundHandler.obtainMessage(i, obj));
        }
    }

    private void startBackgroundThread() {
        ExecutorService executorService = this.executorService;
        if (executorService == null || executorService.isShutdown()) {
            ExecutorService executorServiceNewSingleThreadExecutor = Executors.newSingleThreadExecutor();
            this.executorService = executorServiceNewSingleThreadExecutor;
            executorServiceNewSingleThreadExecutor.execute(this.backgroundCallback);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopBackgroundThread() {
        ExecutorService executorService = this.executorService;
        if (executorService != null && !executorService.isShutdown()) {
            this.executorService.shutdown();
        }
        this.backgroundHandler = null;
    }

    static class BackgroundHandler extends Handler {
        public static final int MESSAGE_PROCESS_EVENT = 2;
        public static final int MESSAGE_SHUTDOWN = 1;
        private final WeakReference<BackgroundEventListener> weakReference;

        /* JADX INFO: Access modifiers changed from: private */
        public static String getMessageType(int i) {
            if (i == 1) {
                return "MESSAGE_SHUTDOWN";
            }
            if (i != 2) {
                return null;
            }
            return "MESSAGE_PROCESS_EVENT";
        }

        BackgroundHandler(BackgroundEventListener backgroundEventListener) {
            this.weakReference = new WeakReference<>(backgroundEventListener);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            BackgroundEventListener backgroundEventListener = this.weakReference.get();
            int i = message.what;
            if (i == 1) {
                getLooper().quitSafely();
                backgroundEventListener.stopBackgroundThread();
            } else {
                if (i != 2) {
                    return;
                }
                backgroundEventListener.backgroundProcessEvent((Event) message.obj);
            }
        }

        public void sendMessageSafely(Message message) {
            Looper looper = getLooper();
            if (looper == null) {
                Log.w(BackgroundEventListener.TAG, "Unable to send message of type " + getMessageType(message.what) + "(" + message.what + ") safely as looper is null");
                return;
            }
            Thread thread = looper.getThread();
            if (thread.getState() == Thread.State.RUNNABLE) {
                sendMessage(message);
            } else {
                Log.w(BackgroundEventListener.TAG, "Unable to send message of type " + getMessageType(message.what) + "(" + message.what + ") safely as thread's state is " + thread.getState());
            }
        }
    }
}
