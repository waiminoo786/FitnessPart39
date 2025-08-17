package com.brightcove.player.mediacontroller.buttons;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import com.brightcove.player.C1217R;
import com.brightcove.player.event.AbstractEvent;
import com.brightcove.player.event.Default;
import com.brightcove.player.event.Event;
import com.brightcove.player.event.EventListener;
import com.brightcove.player.event.EventType;
import com.brightcove.player.mediacontroller.BrightcoveControlBar;
import com.brightcove.player.mediacontroller.BrightcoveMediaController;
import com.brightcove.player.view.BaseVideoView;
import java.util.HashMap;
import java.util.List;

/* loaded from: classes2.dex */
public class PlayerOptionsButtonController extends AbstractButtonController {
    private static final String TAG = "PlayerOptionsButtonController";
    private boolean isAudioTracksEnabled;
    private boolean isCaptionsEnabled;
    private boolean isTvMode;
    private View.OnClickListener onClickListener;

    @Override // com.brightcove.player.mediacontroller.buttons.ButtonController
    public int getManagedState() {
        return 0;
    }

    public PlayerOptionsButtonController(Context context, BaseVideoView baseVideoView, BrightcoveControlBar brightcoveControlBar, Typeface typeface, Bundle bundle) {
        super(context, baseVideoView, brightcoveControlBar, C1217R.id.player_options, typeface);
        this.onClickListener = new View.OnClickListener() { // from class: com.brightcove.player.mediacontroller.buttons.PlayerOptionsButtonController$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m245x755e52fe(view);
            }
        };
        this.stateList.add(new ButtonState(context, C1217R.string.brightcove_controls_player_options, C1217R.string.desc_player_options, brightcoveControlBar.getImage(BrightcoveControlBar.CLOSED_CAPTIONS_IMAGE), this.onClickListener));
        addListener(EventType.AUDIO_TRACKS, new EventListener() { // from class: com.brightcove.player.mediacontroller.buttons.PlayerOptionsButtonController.1
            @Override // com.brightcove.player.event.EventListener
            @Default
            public void processEvent(Event event) {
                Object obj = event.properties.get(AbstractEvent.TRACKS);
                if (obj instanceof List) {
                    PlayerOptionsButtonController.this.isAudioTracksEnabled = ((List) obj).size() > 1;
                    PlayerOptionsButtonController.this.updateVisibility();
                }
            }
        });
        addListener(EventType.CAPTIONS_LANGUAGES, new EventListener() { // from class: com.brightcove.player.mediacontroller.buttons.PlayerOptionsButtonController$$ExternalSyntheticLambda1
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m244x748fd47d(event);
            }
        });
        this.isTvMode = !baseVideoView.isInEditMode() && BrightcoveMediaController.checkTvMode(baseVideoView.getContext());
        this.isCaptionsEnabled = bundle != null && bundle.containsKey(AbstractEvent.CAPTIONS_STATE) && bundle.getBoolean(AbstractEvent.CAPTIONS_STATE);
    }

    /* renamed from: lambda$new$0$com-brightcove-player-mediacontroller-buttons-PlayerOptionsButtonController */
    /* synthetic */ void m244x748fd47d(Event event) {
        List list = (List) event.properties.get(AbstractEvent.LANGUAGES);
        this.isCaptionsEnabled = (list == null || list.isEmpty()) ? false : true;
        updateVisibility();
    }

    @Override // com.brightcove.player.mediacontroller.buttons.AbstractButtonController, com.brightcove.player.mediacontroller.buttons.ButtonController
    public int getVisibilityState() {
        return (this.isTvMode && (this.isAudioTracksEnabled || this.isCaptionsEnabled)) ? 0 : 8;
    }

    /* renamed from: lambda$new$1$com-brightcove-player-mediacontroller-buttons-PlayerOptionsButtonController */
    /* synthetic */ void m245x755e52fe(View view) {
        HashMap map = new HashMap();
        map.put(AbstractEvent.ANDROID_VIEW, view);
        this.eventEmitter.emit(EventType.SHOW_PLAYER_OPTIONS, map);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateVisibility() {
        setVisibility(getVisibilityState());
    }
}
