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
import com.brightcove.player.mediacontroller.BrightcoveMediaController;
import com.brightcove.player.util.NumberUtil;
import com.brightcove.player.view.BaseVideoView;

/* loaded from: classes2.dex */
public class FastForwardButtonController extends SeekButtonController {
    private EventListener didSeekHandler;

    public FastForwardButtonController(Context context, BaseVideoView baseVideoView, BrightcoveControlBar brightcoveControlBar, Typeface typeface) {
        super(context, baseVideoView, brightcoveControlBar, C1217R.id.fast_forward, typeface, EventType.FAST_FORWARD);
        this.didSeekHandler = new EventListener() { // from class: com.brightcove.player.mediacontroller.buttons.FastForwardButtonController.1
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
                if (integerProperty == FastForwardButtonController.this.seekStartPositionLong && integerProperty2 == FastForwardButtonController.this.seekTargetPositionLong) {
                    FastForwardButtonController.this.eventEmitter.emit(EventType.DID_FAST_FORWARD, event.properties);
                }
            }
        };
        this.stateList.add(new ButtonState(context, C1217R.string.brightcove_controls_fast_forward, C1217R.string.desc_fast_forward, brightcoveControlBar.getImage(BrightcoveControlBar.FAST_FORWARD), EventType.FAST_FORWARD));
    }

    @Override // com.brightcove.player.mediacontroller.buttons.SeekButtonController
    protected int computeTargetSeekPosition(int i, int i2) {
        long progressBarMax = getProgressBarMax();
        int i3 = i + i2;
        return ((long) i3) < progressBarMax ? i3 : NumberUtil.safeLongToInt(progressBarMax);
    }

    @Override // com.brightcove.player.mediacontroller.buttons.SeekButtonController
    protected long computeTargetSeekPosition(long j, long j2) {
        long progressBarMax = getProgressBarMax();
        long j3 = j + j2;
        return j3 < progressBarMax ? j3 : progressBarMax;
    }

    @Override // com.brightcove.player.mediacontroller.buttons.SeekButtonController
    public EventListener getDidSeekHandler() {
        return this.didSeekHandler;
    }

    @Override // com.brightcove.player.mediacontroller.buttons.AbstractButtonController, com.brightcove.player.mediacontroller.buttons.RemoteControlKeyState
    public boolean onFastForward(KeyEvent keyEvent) {
        if (keyEvent.getAction() == 1) {
            this.eventEmitter.emit(EventType.FAST_FORWARD);
        }
        return handleSeekEvent(keyEvent);
    }

    private long getProgressBarMax() {
        BrightcoveMediaController brightcoveMediaController = this.videoView.getBrightcoveMediaController();
        return (brightcoveMediaController == null ? null : brightcoveMediaController.getBrightcoveSeekBar()) == null ? getVideoDuration() : r0.getMax();
    }

    private long getVideoDuration() {
        if (this.videoView.getVideoDisplay().isLive()) {
            long liveEdgeLong = this.videoView.getVideoDisplay().getLiveEdgeLong();
            return liveEdgeLong < 0 ? this.seekStartPositionLong : liveEdgeLong;
        }
        return this.videoView.getDurationLong() > 0 ? this.videoView.getDurationLong() : r5.getDuration();
    }
}
