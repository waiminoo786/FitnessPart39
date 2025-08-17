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
import com.brightcove.player.view.BaseVideoView;

@ListensFor(events = {EventType.ACTIVITY_RESUMED, EventType.AUDIO_TRACKS, EventType.AUDIO_TRACKS_DIALOG_OK, EventType.AUDIO_TRACKS_DIALOG_SETTINGS, EventType.FRAGMENT_RESUMED, EventType.ENTER_TV_MODE, EventType.WILL_CHANGE_VIDEO})
/* loaded from: classes2.dex */
public class AudioTracksButtonController extends AbstractButtonController {
    private static final String TAG = "AudioTracksButtonController";
    private int activityResumedToken;
    private int audioTracksDialogOkToken;
    private int audioTracksDialogSettingsToken;
    private int fragmentResumedToken;
    private boolean hasAudioTracks;
    private EventListener showButtonListener;

    @Override // com.brightcove.player.mediacontroller.buttons.ButtonController
    public int getManagedState() {
        return 0;
    }

    public AudioTracksButtonController(Context context, BaseVideoView baseVideoView, BrightcoveControlBar brightcoveControlBar, Typeface typeface, Bundle bundle) {
        super(context, baseVideoView, brightcoveControlBar, C1217R.id.audio_tracks, typeface);
        this.showButtonListener = new EventListener() { // from class: com.brightcove.player.mediacontroller.buttons.AudioTracksButtonController.2
            @Override // com.brightcove.player.event.EventListener
            public void processEvent(Event event) {
                Object obj = event.properties.get(AbstractEvent.ANDROID_VIEW);
                if (AudioTracksButtonController.this.hasAudioTracks && (obj instanceof View)) {
                    AudioTracksButtonController.this.getStateList().get(AudioTracksButtonController.this.getManagedState()).getHandler().onClick((View) obj);
                }
            }
        };
        this.stateList.add(new ButtonState(context, C1217R.string.brightcove_controls_audio_tracks, C1217R.string.desc_audio_tracks, brightcoveControlBar.getImage(BrightcoveControlBar.AUDIO_TRACKS_IMAGE), new AudioTracksDialogLauncher()));
        addListener(EventType.AUDIO_TRACKS, new EventListener() { // from class: com.brightcove.player.mediacontroller.buttons.AudioTracksButtonController.1
            /* JADX WARN: Removed duplicated region for block: B:8:0x0018  */
            @Override // com.brightcove.player.event.EventListener
            @com.brightcove.player.event.Default
            /*
                Code decompiled incorrectly, please refer to instructions dump.
                To view partially-correct code enable 'Show inconsistent code' option in preferences
            */
            public void processEvent(com.brightcove.player.event.Event r4) {
                /*
                    r3 = this;
                    r0 = 0
                    java.util.Map<java.lang.String, java.lang.Object> r4 = r4.properties     // Catch: java.lang.ClassCastException -> L26
                    java.lang.String r1 = "tracks"
                    java.lang.Object r4 = r4.get(r1)     // Catch: java.lang.ClassCastException -> L26
                    java.util.List r4 = (java.util.List) r4     // Catch: java.lang.ClassCastException -> L26
                    com.brightcove.player.mediacontroller.buttons.AudioTracksButtonController r1 = com.brightcove.player.mediacontroller.buttons.AudioTracksButtonController.this     // Catch: java.lang.ClassCastException -> L26
                    if (r4 == 0) goto L18
                    int r4 = r4.size()     // Catch: java.lang.ClassCastException -> L26
                    r2 = 1
                    if (r4 <= r2) goto L18
                    goto L19
                L18:
                    r2 = r0
                L19:
                    com.brightcove.player.mediacontroller.buttons.AudioTracksButtonController.m6318$$Nest$fputhasAudioTracks(r1, r2)     // Catch: java.lang.ClassCastException -> L26
                    com.brightcove.player.mediacontroller.buttons.AudioTracksButtonController r4 = com.brightcove.player.mediacontroller.buttons.AudioTracksButtonController.this     // Catch: java.lang.ClassCastException -> L26
                    int r1 = r4.getVisibilityState()     // Catch: java.lang.ClassCastException -> L26
                    r4.setVisibility(r1)     // Catch: java.lang.ClassCastException -> L26
                    goto L35
                L26:
                    r4 = move-exception
                    com.brightcove.player.mediacontroller.buttons.AudioTracksButtonController r3 = com.brightcove.player.mediacontroller.buttons.AudioTracksButtonController.this
                    com.brightcove.player.mediacontroller.buttons.AudioTracksButtonController.m6318$$Nest$fputhasAudioTracks(r3, r0)
                    java.lang.String r3 = com.brightcove.player.mediacontroller.buttons.AudioTracksButtonController.m6319$$Nest$sfgetTAG()
                    java.lang.String r0 = "Wrong type of TRACKS in AudioTracks event"
                    android.util.Log.w(r3, r0, r4)
                L35:
                    return
                */
                throw new UnsupportedOperationException("Method not decompiled: com.brightcove.player.mediacontroller.buttons.AudioTracksButtonController.C13111.processEvent(com.brightcove.player.event.Event):void");
            }
        });
        this.hasAudioTracks = bundle != null && bundle.containsKey(AbstractEvent.AUDIO_TRACKS_STATE) && bundle.getBoolean(AbstractEvent.AUDIO_TRACKS_STATE);
        addListener(EventType.ENTER_TV_MODE, new EventListener() { // from class: com.brightcove.player.mediacontroller.buttons.AudioTracksButtonController$$ExternalSyntheticLambda0
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m225x9727ba7e(event);
            }
        });
        addListener(EventType.WILL_CHANGE_VIDEO, new EventListener() { // from class: com.brightcove.player.mediacontroller.buttons.AudioTracksButtonController$$ExternalSyntheticLambda1
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m226xcad5e53f(event);
            }
        });
    }

    /* renamed from: lambda$new$0$com-brightcove-player-mediacontroller-buttons-AudioTracksButtonController */
    /* synthetic */ void m225x9727ba7e(Event event) {
        addListener(EventType.SHOW_PLAYER_OPTIONS, this.showButtonListener);
    }

    /* renamed from: lambda$new$1$com-brightcove-player-mediacontroller-buttons-AudioTracksButtonController */
    /* synthetic */ void m226xcad5e53f(Event event) {
        this.hasAudioTracks = false;
    }

    @Override // com.brightcove.player.mediacontroller.buttons.AbstractButtonController, com.brightcove.player.mediacontroller.buttons.ButtonController
    public int getVisibilityState() {
        return this.hasAudioTracks ? 0 : 8;
    }

    /* JADX INFO: Access modifiers changed from: private */
    class AudioTracksDialogLauncher implements View.OnClickListener {
        private AudioTracksDialogLauncher() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            Log.d(AudioTracksButtonController.TAG, "Showing the audio tracks dialog.");
            if (AudioTracksButtonController.this.videoView.isPlaying()) {
                AudioTracksButtonController.this.videoView.pause();
                AudioTracksButtonController audioTracksButtonController = AudioTracksButtonController.this;
                audioTracksButtonController.audioTracksDialogOkToken = audioTracksButtonController.eventEmitter.once(EventType.AUDIO_TRACKS_DIALOG_OK, new EventListener() { // from class: com.brightcove.player.mediacontroller.buttons.AudioTracksButtonController$AudioTracksDialogLauncher$$ExternalSyntheticLambda0
                    @Override // com.brightcove.player.event.EventListener
                    public final void processEvent(Event event) {
                        this.f$0.m227x9025b2e9(event);
                    }
                });
                AudioTracksButtonController audioTracksButtonController2 = AudioTracksButtonController.this;
                audioTracksButtonController2.audioTracksDialogSettingsToken = audioTracksButtonController2.eventEmitter.once(EventType.AUDIO_TRACKS_DIALOG_SETTINGS, new EventListener() { // from class: com.brightcove.player.mediacontroller.buttons.AudioTracksButtonController$AudioTracksDialogLauncher$$ExternalSyntheticLambda1
                    @Override // com.brightcove.player.event.EventListener
                    public final void processEvent(Event event) {
                        this.f$0.m230x9b47956c(event);
                    }
                });
            }
            AudioTracksButtonController.this.videoView.getAudioTracksController().showAudioTracksDialog();
        }

        /* renamed from: lambda$onClick$0$com-brightcove-player-mediacontroller-buttons-AudioTracksButtonController$AudioTracksDialogLauncher */
        /* synthetic */ void m227x9025b2e9(Event event) {
            AudioTracksButtonController.this.videoView.start();
            AudioTracksButtonController.this.eventEmitter.off(EventType.AUDIO_TRACKS_DIALOG_SETTINGS, AudioTracksButtonController.this.audioTracksDialogSettingsToken);
        }

        /* renamed from: lambda$onClick$3$com-brightcove-player-mediacontroller-buttons-AudioTracksButtonController$AudioTracksDialogLauncher */
        /* synthetic */ void m230x9b47956c(Event event) {
            AudioTracksButtonController audioTracksButtonController = AudioTracksButtonController.this;
            audioTracksButtonController.activityResumedToken = audioTracksButtonController.eventEmitter.once(EventType.ACTIVITY_RESUMED, new EventListener() { // from class: com.brightcove.player.mediacontroller.buttons.AudioTracksButtonController$AudioTracksDialogLauncher$$ExternalSyntheticLambda2
                @Override // com.brightcove.player.event.EventListener
                public final void processEvent(Event event2) {
                    this.f$0.m228xe930fe6a(event2);
                }
            });
            AudioTracksButtonController audioTracksButtonController2 = AudioTracksButtonController.this;
            audioTracksButtonController2.fragmentResumedToken = audioTracksButtonController2.eventEmitter.once(EventType.FRAGMENT_RESUMED, new EventListener() { // from class: com.brightcove.player.mediacontroller.buttons.AudioTracksButtonController$AudioTracksDialogLauncher$$ExternalSyntheticLambda3
                @Override // com.brightcove.player.event.EventListener
                public final void processEvent(Event event2) {
                    this.f$0.m229x423c49eb(event2);
                }
            });
            AudioTracksButtonController.this.eventEmitter.off(EventType.AUDIO_TRACKS_DIALOG_OK, AudioTracksButtonController.this.audioTracksDialogOkToken);
        }

        /* renamed from: lambda$onClick$1$com-brightcove-player-mediacontroller-buttons-AudioTracksButtonController$AudioTracksDialogLauncher */
        /* synthetic */ void m228xe930fe6a(Event event) {
            AudioTracksButtonController.this.videoView.start();
            AudioTracksButtonController.this.eventEmitter.off(EventType.FRAGMENT_RESUMED, AudioTracksButtonController.this.fragmentResumedToken);
        }

        /* renamed from: lambda$onClick$2$com-brightcove-player-mediacontroller-buttons-AudioTracksButtonController$AudioTracksDialogLauncher */
        /* synthetic */ void m229x423c49eb(Event event) {
            AudioTracksButtonController.this.videoView.start();
            AudioTracksButtonController.this.eventEmitter.off(EventType.ACTIVITY_RESUMED, AudioTracksButtonController.this.activityResumedToken);
        }
    }
}
