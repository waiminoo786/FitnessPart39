package com.brightcove.player.mediacontroller.buttons;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.ColorFilter;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import com.brightcove.player.C1217R;
import com.brightcove.player.event.AbstractEvent;
import com.brightcove.player.event.Default;
import com.brightcove.player.event.Event;
import com.brightcove.player.event.EventListener;
import com.brightcove.player.event.EventType;
import com.brightcove.player.mediacontroller.BrightcoveMediaController;
import com.brightcove.player.view.BaseVideoView;
import java.util.Locale;

/* loaded from: classes2.dex */
public class LiveButtonController extends AbstractButtonController {
    public static final String LIVE_EDGE_STATE = "liveEdgeState";
    private static final float LIVE_SHADOW_RADIUS = 8.0f;
    private static final String TAG = "LiveButtonController";
    private boolean isTvMode;
    private ColorFilter liveColorFilter;
    private boolean liveEdgeState;
    private int liveForegroundColor;
    private boolean liveListenersSet;
    private ColorFilter nonLiveColorFilter;
    private int nonLiveForegroundColor;
    private boolean seekingToLiveEdge;

    @Override // com.brightcove.player.mediacontroller.buttons.ButtonController
    public int getManagedState() {
        return 0;
    }

    public LiveButtonController(Context context, BaseVideoView baseVideoView, View view, Typeface typeface, Bundle bundle) {
        super(context, baseVideoView, view, C1217R.id.live, typeface);
        byte b = 0;
        byte b2 = 0;
        this.stateList.add(new ButtonState(context, C1217R.string.brightcove_controls_live, C1217R.string.desc_live, (Drawable) null, new LiveButtonHandler()));
        this.liveForegroundColor = getColor(C1217R.color.bmc_live, -16711936);
        this.nonLiveForegroundColor = getColor(C1217R.color.bmc_not_live, -1);
        this.liveEdgeState = bundle != null && bundle.containsKey(LIVE_EDGE_STATE) && bundle.getBoolean(LIVE_EDGE_STATE);
        addListener(EventType.ENTER_TV_MODE, new EventListener() { // from class: com.brightcove.player.mediacontroller.buttons.LiveButtonController$$ExternalSyntheticLambda0
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m241x8a20fc27(event);
            }
        });
        LiveEventHandlerSetter liveEventHandlerSetter = new LiveEventHandlerSetter();
        addOnceListener(EventType.VIDEO_SIZE_KNOWN, liveEventHandlerSetter);
        addOnceListener(BrightcoveMediaController.CONTROL_BAR_CREATED, liveEventHandlerSetter);
        LiveUpdateHandler liveUpdateHandler = new LiveUpdateHandler();
        addListener(EventType.DID_PAUSE, liveUpdateHandler);
        addListener(EventType.SEEK_TO, liveUpdateHandler);
        addListener(EventType.DID_PLAY, liveUpdateHandler);
        addListener("play", liveUpdateHandler);
    }

    /* renamed from: lambda$new$1$com-brightcove-player-mediacontroller-buttons-LiveButtonController */
    /* synthetic */ void m241x8a20fc27(Event event) {
        this.isTvMode = true;
        this.liveColorFilter = new PorterDuffColorFilter(this.liveForegroundColor, PorterDuff.Mode.MULTIPLY);
        this.nonLiveColorFilter = new PorterDuffColorFilter(this.nonLiveForegroundColor, PorterDuff.Mode.MULTIPLY);
        if (getButton() != null) {
            getButton().setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.brightcove.player.mediacontroller.buttons.LiveButtonController$$ExternalSyntheticLambda1
                @Override // android.view.View.OnFocusChangeListener
                public final void onFocusChange(View view, boolean z) {
                    this.f$0.m240xedb2ffc8(view, z);
                }
            });
        }
    }

    /* renamed from: lambda$new$0$com-brightcove-player-mediacontroller-buttons-LiveButtonController */
    /* synthetic */ void m240xedb2ffc8(View view, boolean z) {
        ((Button) view).setShadowLayer(z ? 8.0f : 0.0f, 0.0f, 0.0f, this.nonLiveForegroundColor);
    }

    public boolean isLiveEdgeState() {
        return this.liveEdgeState;
    }

    private int getColor(int i, int i2) {
        try {
            return getColor(i);
        } catch (Resources.NotFoundException unused) {
            Log.w(TAG, String.format(Locale.getDefault(), "The resource with id (%1$x) cannot be found.  Going with the default.", Integer.valueOf(i)));
            return i2;
        }
    }

    private int getColor(int i) {
        return this.videoView.getResources().getColor(i, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addLiveEventHandlers() {
        Log.v(TAG, "addLiveEventHandlers");
        addListener(EventType.HIDE_SEEK_CONTROLS, new HideSeekControlsHandler());
        addListener(EventType.SHOW_SEEK_CONTROLS, new ShowSeekControlsHandler());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removeLiveEventHandlers() {
        Log.v(TAG, "removeLiveEventHandlers");
        removeListener(EventType.BUFFERING_COMPLETED);
        removeListener(EventType.HIDE_SEEK_CONTROLS);
        removeListener(EventType.SHOW_SEEK_CONTROLS);
    }

    @Override // com.brightcove.player.mediacontroller.buttons.AbstractButtonController, com.brightcove.player.mediacontroller.buttons.ButtonController
    public int getVisibilityState() {
        Log.v(TAG, "getVisibilityState: isLive = " + this.videoView.getVideoDisplay().isLive());
        return this.videoView.getVideoDisplay().isLive() ? 0 : 8;
    }

    private class HideSeekControlsHandler implements EventListener {
        private HideSeekControlsHandler() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            LiveButtonController.this.setVisibility(4);
        }
    }

    private class LiveButtonHandler implements View.OnClickListener {
        private LiveButtonHandler() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            Log.d(LiveButtonController.TAG, "Returning to live video...");
            LiveButtonController.this.seekToLiveEdge();
        }
    }

    private class LiveDidPlayHandler implements EventListener {
        private LiveDidPlayHandler() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            Log.d(LiveButtonController.TAG, String.format(Locale.getDefault(), "Processing event: %s.", event.getType()));
            LiveButtonController.this.videoView.seekToLive();
        }
    }

    private class ShowSeekControlsHandler implements EventListener {
        private ShowSeekControlsHandler() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            LiveButtonController.this.setVisibility(0);
        }
    }

    private class LiveEventHandlerSetter implements EventListener {
        private LiveEventHandlerSetter() {
        }

        @Override // com.brightcove.player.event.EventListener
        public void processEvent(Event event) {
            if (LiveButtonController.this.liveListenersSet || !LiveButtonController.this.videoView.getVideoDisplay().isLive()) {
                return;
            }
            LiveButtonController.this.removeLiveEventHandlers();
            if (EventType.VIDEO_SIZE_KNOWN.equals(event.getType()) && !LiveButtonController.this.videoView.isPlaying()) {
                LiveButtonController.this.eventEmitter.once(EventType.DID_PLAY, new LiveDidPlayHandler());
            }
            if (LiveButtonController.this.videoView.isPlaying()) {
                LiveButtonController.this.updateLiveState(LiveButtonController.this.liveEdgeState || LiveButtonController.this.videoView.getVideoDisplay().isInLiveEdge());
            }
            LiveButtonController.this.addLiveEventHandlers();
            LiveButtonController.this.liveListenersSet = true;
        }
    }

    private class LiveUpdateHandler implements EventListener {
        private LiveUpdateHandler() {
        }

        @Override // com.brightcove.player.event.EventListener
        public void processEvent(Event event) {
            long integerProperty;
            if (LiveButtonController.this.videoView.getVideoDisplay().isLive()) {
                String type = event.getType();
                type.hashCode();
                switch (type) {
                    case "seekTo":
                        if (event.properties.containsKey(AbstractEvent.SEEK_POSITION_LONG)) {
                            integerProperty = event.getLongProperty(AbstractEvent.SEEK_POSITION_LONG);
                        } else {
                            integerProperty = event.getIntegerProperty(AbstractEvent.SEEK_POSITION);
                        }
                        boolean z = integerProperty >= LiveButtonController.this.videoView.getVideoDisplay().getLiveEdgeLong() && LiveButtonController.this.videoView.isPlaying();
                        if (!LiveButtonController.this.seekingToLiveEdge) {
                            LiveButtonController.this.updateLiveState(z);
                        }
                        LiveButtonController.this.seekingToLiveEdge = false;
                        break;
                    case "didPause":
                        LiveButtonController.this.updateLiveState(false);
                        break;
                    case "play":
                        BrightcoveMediaController brightcoveMediaController = LiveButtonController.this.videoView.getBrightcoveMediaController();
                        if (brightcoveMediaController != null && !brightcoveMediaController.isDVRControllerEnabled()) {
                            LiveButtonController.this.seekToLiveEdge();
                            break;
                        }
                        break;
                    case "didPlay":
                        if (!LiveButtonController.this.seekingToLiveEdge) {
                            LiveButtonController liveButtonController = LiveButtonController.this;
                            liveButtonController.updateLiveState(liveButtonController.videoView.getVideoDisplay().isInLiveEdge());
                        }
                        LiveButtonController.this.seekingToLiveEdge = false;
                        break;
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateLiveState(boolean z) {
        this.liveEdgeState = z;
        if (this.isTvMode) {
            setDrawableFilter(z ? this.liveColorFilter : this.nonLiveColorFilter);
            return;
        }
        int i = z ? this.liveForegroundColor : this.nonLiveForegroundColor;
        if (getButton() != null) {
            getButton().setTextColor(i);
        }
    }

    private void setDrawableFilter(ColorFilter colorFilter) {
        Drawable drawable;
        if (getButton() != null) {
            Drawable[] compoundDrawables = getButton().getCompoundDrawables();
            if (compoundDrawables.length <= 0 || (drawable = compoundDrawables[0]) == null) {
                return;
            }
            drawable.setColorFilter(colorFilter);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void seekToLiveEdge() {
        if (this.liveEdgeState) {
            return;
        }
        updateLiveState(true);
        this.seekingToLiveEdge = true;
        this.videoView.seekToLive();
        if (this.videoView.isPlaying()) {
            return;
        }
        this.videoView.start();
    }
}
