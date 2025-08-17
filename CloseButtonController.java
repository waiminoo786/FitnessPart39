package com.brightcove.player.mediacontroller.buttons;

import android.content.Context;
import android.graphics.Typeface;
import android.view.View;
import com.brightcove.player.C1217R;
import com.brightcove.player.mediacontroller.BrightcoveControlBar;
import com.brightcove.player.mediacontroller.ShowHideController;
import com.brightcove.player.view.BaseVideoView;

/* loaded from: classes2.dex */
public class CloseButtonController extends AbstractButtonController {
    @Override // com.brightcove.player.mediacontroller.buttons.ButtonController
    public int getManagedState() {
        return 0;
    }

    public CloseButtonController(Context context, BaseVideoView baseVideoView, BrightcoveControlBar brightcoveControlBar, Typeface typeface) {
        super(context, baseVideoView, brightcoveControlBar, C1217R.id.close, typeface);
        this.stateList.add(new ButtonState(context, C1217R.string.brightcove_controls_close, C1217R.string.desc_close, brightcoveControlBar.getImage(BrightcoveControlBar.CLOSE_IMAGE), new View.OnClickListener() { // from class: com.brightcove.player.mediacontroller.buttons.CloseButtonController$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m237xe9a739f8(view);
            }
        }));
        syncStates();
    }

    /* renamed from: lambda$new$0$com-brightcove-player-mediacontroller-buttons-CloseButtonController */
    /* synthetic */ void m237xe9a739f8(View view) {
        this.eventEmitter.emit(ShowHideController.HIDE_MEDIA_CONTROLS);
    }

    @Override // com.brightcove.player.mediacontroller.buttons.AbstractButtonController, com.brightcove.player.mediacontroller.buttons.ButtonController
    public int getVisibilityState() {
        return isAccessibilityEnabled() ? 0 : 8;
    }
}
