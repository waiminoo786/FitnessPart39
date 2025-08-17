package com.brightcove.player.mediacontroller.buttons;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import com.brightcove.player.C1217R;
import com.brightcove.player.event.AbstractEvent;
import com.brightcove.player.event.Event;
import com.brightcove.player.event.EventListener;
import com.brightcove.player.event.EventType;
import com.brightcove.player.mediacontroller.BrightcoveControlBar;
import com.brightcove.player.pictureinpicture.PictureInPictureManager;
import com.brightcove.player.view.BaseVideoView;

/* loaded from: classes2.dex */
public class PictureInPictureButtonController extends AbstractButtonController {
    private boolean shouldBeVisible;

    public PictureInPictureButtonController(Context context, BaseVideoView baseVideoView, BrightcoveControlBar brightcoveControlBar, Typeface typeface, Bundle bundle) {
        super(context, baseVideoView, brightcoveControlBar, C1217R.id.picture_in_picture, typeface);
        Drawable image = brightcoveControlBar.getImage(BrightcoveControlBar.PICTURE_IN_PICTURE_ON_IMAGE);
        Drawable image2 = brightcoveControlBar.getImage(BrightcoveControlBar.PICTURE_IN_PICTURE_OFF_IMAGE);
        View.OnClickListener onClickListener = new View.OnClickListener() { // from class: com.brightcove.player.mediacontroller.buttons.PictureInPictureButtonController$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m242x3e991097(view);
            }
        };
        this.stateList.add(new ButtonState(context, C1217R.string.brightcove_picture_in_picture_on, C1217R.string.desc_picture_in_picture, image, EventType.ENTER_PICTURE_IN_PICTURE_MODE));
        this.stateList.add(new ButtonState(context, C1217R.string.brightcove_picture_in_picture_off, C1217R.string.desc_picture_in_picture, image2, onClickListener));
        PipHandler pipHandler = new PipHandler();
        addListener(EventType.DID_ENTER_PICTURE_IN_PICTURE_MODE, pipHandler);
        addListener(EventType.DID_EXIT_PICTURE_IN_PICTURE_MODE, pipHandler);
        syncStates();
        addListener(EventType.DID_SET_VIDEO, new EventListener() { // from class: com.brightcove.player.mediacontroller.buttons.PictureInPictureButtonController$$ExternalSyntheticLambda1
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m243x1c8c7676(event);
            }
        });
        this.shouldBeVisible = bundle != null && bundle.containsKey(AbstractEvent.PICTURE_IN_PICTURE_STATE) && bundle.getBoolean(AbstractEvent.PICTURE_IN_PICTURE_STATE);
    }

    /* renamed from: lambda$new$0$com-brightcove-player-mediacontroller-buttons-PictureInPictureButtonController */
    /* synthetic */ void m242x3e991097(View view) {
        this.eventEmitter.emit(EventType.EXIT_PICTURE_IN_PICTURE_MODE);
    }

    /* renamed from: lambda$new$1$com-brightcove-player-mediacontroller-buttons-PictureInPictureButtonController */
    /* synthetic */ void m243x1c8c7676(Event event) {
        this.shouldBeVisible = true;
        setVisibility(getVisibilityState());
    }

    @Override // com.brightcove.player.mediacontroller.buttons.ButtonController
    public int getManagedState() {
        return this.videoView.getPictureInPictureManager().isInPictureInPictureMode() ? 1 : 0;
    }

    @Override // com.brightcove.player.mediacontroller.buttons.AbstractButtonController, com.brightcove.player.mediacontroller.buttons.ButtonController
    public int getVisibilityState() {
        return (PictureInPictureManager.getInstance().isPictureInPictureEnabled() && this.shouldBeVisible) ? 0 : 8;
    }

    private class PipHandler implements EventListener {
        private PipHandler() {
        }

        @Override // com.brightcove.player.event.EventListener
        public void processEvent(Event event) {
            PictureInPictureButtonController.this.syncStates();
        }
    }
}
