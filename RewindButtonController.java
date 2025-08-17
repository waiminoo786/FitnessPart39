package com.brightcove.player.mediacontroller.buttons;

import android.content.Context;
import android.graphics.Typeface;
import android.view.KeyEvent;
import com.brightcove.player.C1217R;
import com.brightcove.player.event.AbstractEvent;
import com.brightcove.player.event.Default;
import com.brightcove.player.event.Event;
import com.brightcove.player.event.EventListener;
import com.brightcove.player.event.EventType;
import com.brightcove.player.mediacontroller.BrightcoveControlBar;
import com.brightcove.player.view.BaseVideoView;

/* loaded from: classes2.dex */
public class RewindButtonController extends SeekButtonController {
    private EventListener didSeekHandler;

    @Override // com.brightcove.player.mediacontroller.buttons.SeekButtonController
    protected int computeTargetSeekPosition(int i, int i2) {
        int i3 = i - i2;
        if (i3 > 0) {
            return i3;
        }
        return 0;
    }

    @Override // com.brightcove.player.mediacontroller.buttons.SeekButtonController
    protected long computeTargetSeekPosition(long j, long j2) {
        long j3 = j - j2;
        if (j3 > 0) {
            return j3;
        }
        return 0L;
    }

    public RewindButtonController(Context context, BaseVideoView baseVideoView, BrightcoveControlBar brightcoveControlBar, Typeface typeface) {
        super(context, baseVideoView, brightcoveControlBar, C1217R.id.rewind, typeface, EventType.REWIND);
        this.didSeekHandler = new EventListener() { // from class: com.brightcove.player.mediacontroller.buttons.RewindButtonController.1
            @Override // com.brightcove.player.event.EventListener
            @Default
            public void processEvent(Event event) {
                long integerProperty;
                long integerProperty2;
                if (event.properties.containsKey(AbstractEvent.FROM_SEEK_POSITION_LONG)) {
                    integerProperty = event.getLongProperty(AbstractEvent.FROM_SEEK_POSITION_LONG);
                } else {
                    integerProperty = event.getIntegerProperty(AbstractEvent.FROM_SEEK_POSITION);
                }
                if (event.properties.containsKey(AbstractEvent.SEEK_POSITION_LONG)) {
                    integerProperty2 = event.getLongProperty(AbstractEvent.SEEK_POSITION_LONG);
                } else {
                    integerProperty2 = event.getIntegerProperty(AbstractEvent.SEEK_POSITION);
                }
                if (integerProperty == RewindButtonController.this.seekStartPositionLong && integerProperty2 == RewindButtonController.this.seekTargetPositionLong) {
                    RewindButtonController.this.eventEmitter.emit(EventType.DID_REWIND, event.properties);
                }
            }
        };
        this.stateList.add(new ButtonState(context, C1217R.string.brightcove_controls_rewind, C1217R.string.desc_rewind, brightcoveControlBar.getImage(BrightcoveControlBar.REWIND_IMAGE), EventType.REWIND));
    }

    @Override // com.brightcove.player.mediacontroller.buttons.SeekButtonController
    public EventListener getDidSeekHandler() {
        return this.didSeekHandler;
    }

    @Override // com.brightcove.player.mediacontroller.buttons.AbstractButtonController, com.brightcove.player.mediacontroller.buttons.RemoteControlKeyState
    public boolean onRewind(KeyEvent keyEvent) {
        if (keyEvent.getAction() == 1) {
            this.eventEmitter.emit(EventType.REWIND);
        }
        return handleSeekEvent(keyEvent);
    }
}
