package com.brightcove.player.mediacontroller.buttons;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import com.brightcove.player.C1217R;
import com.brightcove.player.event.AbstractEvent;
import com.brightcove.player.event.Event;
import com.brightcove.player.event.EventListener;
import com.brightcove.player.event.EventType;
import com.brightcove.player.event.ListensFor;
import com.brightcove.player.mediacontroller.BrightcoveControlBar;
import com.brightcove.player.mediacontroller.BrightcoveMediaController;
import com.brightcove.player.view.BaseVideoView;
import java.util.List;

@ListensFor(events = {EventType.ACTIVITY_RESUMED, EventType.CAPTIONS_DIALOG_OK, EventType.CAPTIONS_DIALOG_SETTINGS, EventType.FRAGMENT_RESUMED, EventType.ENTER_TV_MODE, EventType.WILL_CHANGE_VIDEO, EventType.AD_BREAK_STARTED, EventType.AD_BREAK_COMPLETED, EventType.AD_PROGRESS})
/* loaded from: classes2.dex */
public class CaptionsButtonController extends AbstractButtonController {
    private static final String TAG = "CaptionsButtonController";
    private int activityResumedToken;
    private int captionsDialogOkToken;
    private int captionsDialogSettingsToken;
    private boolean captionsState;
    private int fragmentResumedToken;
    private boolean isPlayingAds;
    private boolean isTvMode;
    private EventListener showButtonListener;

    @Override // com.brightcove.player.mediacontroller.buttons.ButtonController
    public int getManagedState() {
        return 0;
    }

    public CaptionsButtonController(Context context, BaseVideoView baseVideoView, BrightcoveControlBar brightcoveControlBar, Typeface typeface, Bundle bundle) {
        super(context, baseVideoView, brightcoveControlBar, C1217R.id.captions, typeface);
        this.showButtonListener = new EventListener() { // from class: com.brightcove.player.mediacontroller.buttons.CaptionsButtonController.1
            @Override // com.brightcove.player.event.EventListener
            public void processEvent(Event event) {
                Object obj = event.properties.get(AbstractEvent.ANDROID_VIEW);
                if (CaptionsButtonController.this.captionsState && (obj instanceof View)) {
                    CaptionsButtonController.this.getStateList().get(CaptionsButtonController.this.getManagedState()).getHandler().onClick((View) obj);
                }
            }
        };
        this.stateList.add(new ButtonState(context, C1217R.string.brightcove_controls_captions, C1217R.string.desc_captions, brightcoveControlBar.getImage(BrightcoveControlBar.CLOSED_CAPTIONS_IMAGE), new CaptionsDialogLauncher()));
        addListener(EventType.CAPTIONS_LANGUAGES, new CaptionsStateCapture());
        addListener(EventType.ENTER_TV_MODE, new EventListener() { // from class: com.brightcove.player.mediacontroller.buttons.CaptionsButtonController$$ExternalSyntheticLambda0
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m231xbd4f3929(event);
            }
        });
        addListener(EventType.WILL_CHANGE_VIDEO, new EventListener() { // from class: com.brightcove.player.mediacontroller.buttons.CaptionsButtonController$$ExternalSyntheticLambda1
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m232x3f99ee08(event);
            }
        });
        AdBreakListener adBreakListener = new AdBreakListener();
        addListener(EventType.AD_BREAK_STARTED, adBreakListener);
        addListener(EventType.AD_BREAK_COMPLETED, adBreakListener);
        addListener(EventType.AD_PROGRESS, adBreakListener);
        this.captionsState = bundle != null && bundle.containsKey(AbstractEvent.CAPTIONS_STATE) && bundle.getBoolean(AbstractEvent.CAPTIONS_STATE);
        this.isTvMode = !baseVideoView.isInEditMode() && BrightcoveMediaController.checkTvMode(baseVideoView.getContext());
    }

    /* renamed from: lambda$new$0$com-brightcove-player-mediacontroller-buttons-CaptionsButtonController */
    /* synthetic */ void m231xbd4f3929(Event event) {
        addListener(EventType.SHOW_PLAYER_OPTIONS, this.showButtonListener);
    }

    /* renamed from: lambda$new$1$com-brightcove-player-mediacontroller-buttons-CaptionsButtonController */
    /* synthetic */ void m232x3f99ee08(Event event) {
        this.captionsState = false;
    }

    @Override // com.brightcove.player.mediacontroller.buttons.AbstractButtonController, com.brightcove.player.mediacontroller.buttons.ButtonController
    public int getVisibilityState() {
        return !this.isPlayingAds && this.captionsState ? 0 : 8;
    }

    /* JADX INFO: Access modifiers changed from: private */
    class CaptionsDialogLauncher implements View.OnClickListener {
        private CaptionsDialogLauncher() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            Log.d(CaptionsButtonController.TAG, "Showing the captions dialog.");
            if (CaptionsButtonController.this.videoView.isPlaying()) {
                CaptionsButtonController.this.videoView.pause();
                CaptionsButtonController captionsButtonController = CaptionsButtonController.this;
                captionsButtonController.captionsDialogOkToken = captionsButtonController.eventEmitter.once(EventType.CAPTIONS_DIALOG_OK, new EventListener() { // from class: com.brightcove.player.mediacontroller.buttons.CaptionsButtonController$CaptionsDialogLauncher$$ExternalSyntheticLambda0
                    @Override // com.brightcove.player.event.EventListener
                    public final void processEvent(Event event) {
                        this.f$0.m233x2f3ccb79(event);
                    }
                });
                CaptionsButtonController captionsButtonController2 = CaptionsButtonController.this;
                captionsButtonController2.captionsDialogSettingsToken = captionsButtonController2.eventEmitter.once(EventType.CAPTIONS_DIALOG_SETTINGS, new EventListener() { // from class: com.brightcove.player.mediacontroller.buttons.CaptionsButtonController$CaptionsDialogLauncher$$ExternalSyntheticLambda1
                    @Override // com.brightcove.player.event.EventListener
                    public final void processEvent(Event event) {
                        this.f$0.m236xa80f8c3c(event);
                    }
                });
            }
            CaptionsButtonController.this.videoView.getClosedCaptioningController().showCaptionsDialog();
        }

        /* renamed from: lambda$onClick$0$com-brightcove-player-mediacontroller-buttons-CaptionsButtonController$CaptionsDialogLauncher */
        /* synthetic */ void m233x2f3ccb79(Event event) {
            CaptionsButtonController.this.videoView.start();
            CaptionsButtonController.this.eventEmitter.off(EventType.CAPTIONS_DIALOG_SETTINGS, CaptionsButtonController.this.captionsDialogSettingsToken);
        }

        /* renamed from: lambda$onClick$3$com-brightcove-player-mediacontroller-buttons-CaptionsButtonController$CaptionsDialogLauncher */
        /* synthetic */ void m236xa80f8c3c(Event event) {
            CaptionsButtonController captionsButtonController = CaptionsButtonController.this;
            captionsButtonController.activityResumedToken = captionsButtonController.eventEmitter.once(EventType.ACTIVITY_RESUMED, new EventListener() { // from class: com.brightcove.player.mediacontroller.buttons.CaptionsButtonController$CaptionsDialogLauncher$$ExternalSyntheticLambda2
                @Override // com.brightcove.player.event.EventListener
                public final void processEvent(Event event2) {
                    this.f$0.m234x57830bba(event2);
                }
            });
            CaptionsButtonController captionsButtonController2 = CaptionsButtonController.this;
            captionsButtonController2.fragmentResumedToken = captionsButtonController2.eventEmitter.once(EventType.FRAGMENT_RESUMED, new EventListener() { // from class: com.brightcove.player.mediacontroller.buttons.CaptionsButtonController$CaptionsDialogLauncher$$ExternalSyntheticLambda3
                @Override // com.brightcove.player.event.EventListener
                public final void processEvent(Event event2) {
                    this.f$0.m235x7fc94bfb(event2);
                }
            });
            CaptionsButtonController.this.eventEmitter.off(EventType.CAPTIONS_DIALOG_OK, CaptionsButtonController.this.captionsDialogOkToken);
        }

        /* renamed from: lambda$onClick$1$com-brightcove-player-mediacontroller-buttons-CaptionsButtonController$CaptionsDialogLauncher */
        /* synthetic */ void m234x57830bba(Event event) {
            CaptionsButtonController.this.videoView.start();
            CaptionsButtonController.this.eventEmitter.off(EventType.FRAGMENT_RESUMED, CaptionsButtonController.this.fragmentResumedToken);
        }

        /* renamed from: lambda$onClick$2$com-brightcove-player-mediacontroller-buttons-CaptionsButtonController$CaptionsDialogLauncher */
        /* synthetic */ void m235x7fc94bfb(Event event) {
            CaptionsButtonController.this.videoView.start();
            CaptionsButtonController.this.eventEmitter.off(EventType.ACTIVITY_RESUMED, CaptionsButtonController.this.activityResumedToken);
        }
    }

    private class CaptionsStateCapture implements EventListener {
        private CaptionsStateCapture() {
        }

        @Override // com.brightcove.player.event.EventListener
        public void processEvent(Event event) {
            List list = (List) event.properties.get(AbstractEvent.LANGUAGES);
            CaptionsButtonController.this.captionsState = (list == null || list.isEmpty()) ? false : true;
            CaptionsButtonController captionsButtonController = CaptionsButtonController.this;
            captionsButtonController.setVisibility(captionsButtonController.getVisibilityState());
        }
    }

    private class AdBreakListener implements EventListener {
        private AdBreakListener() {
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // com.brightcove.player.event.EventListener
        public void processEvent(Event event) {
            boolean z;
            String type = event.getType();
            type.hashCode();
            z = false;
            switch (type) {
                case "adBreakCompleted":
                    CaptionsButtonController.this.isPlayingAds = false;
                    z = true;
                    break;
                case "adBreakStarted":
                    CaptionsButtonController.this.isPlayingAds = true;
                    z = true;
                    break;
                case "adProgress":
                    if (!CaptionsButtonController.this.isPlayingAds) {
                        CaptionsButtonController.this.isPlayingAds = true;
                        z = true;
                        break;
                    }
                    break;
                default:
                    z = true;
                    break;
            }
            if (z) {
                CaptionsButtonController captionsButtonController = CaptionsButtonController.this;
                captionsButtonController.setVisibility(captionsButtonController.getVisibilityState());
            }
        }
    }
}
