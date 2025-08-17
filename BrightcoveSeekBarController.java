package com.brightcove.player.mediacontroller;

import android.util.Log;
import android.widget.SeekBar;
import com.brightcove.player.accessibility.AccessibilityListener;
import com.brightcove.player.event.AbstractComponent;
import com.brightcove.player.event.AbstractEvent;
import com.brightcove.player.event.Default;
import com.brightcove.player.event.Emits;
import com.brightcove.player.event.Event;
import com.brightcove.player.event.EventListener;
import com.brightcove.player.event.EventType;
import com.brightcove.player.event.ListensFor;
import com.brightcove.player.model.CuePoint;
import com.brightcove.player.model.Video;
import com.brightcove.player.util.NumberUtil;
import com.brightcove.player.view.BaseVideoView;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Emits(events = {ShowHideController.SHOW_MEDIA_CONTROLS, EventType.SEEKBAR_DRAGGING_STOP, EventType.SEEKBAR_DRAGGING_PROGRESS, EventType.SEEKBAR_DRAGGING_START})
@ListensFor(events = {BrightcoveMediaController.SET_MARKERS, EventType.BUFFERED_UPDATE, EventType.HIDE_SEEK_CONTROLS, EventType.SHOW_SEEK_CONTROLS, EventType.SEEK_TO, EventType.DID_SEEK_TO, EventType.DID_SET_VIDEO, EventType.SEEKBAR_DRAGGING_START, EventType.SEEKBAR_DRAGGING_PROGRESS, EventType.SEEKBAR_DRAGGING_STOP, EventType.WILL_RESUME_CONTENT})
/* loaded from: classes2.dex */
public class BrightcoveSeekBarController extends AbstractComponent implements AccessibilityListener {
    private static final String TAG = "BrightcoveSeekBarController";
    private boolean dragging;
    private boolean isAccessibilityEnabled;
    private boolean isSeekInProgress;

    @Deprecated
    private int offset;
    private long offsetLong;
    private final BrightcoveSeekBar seekBar;
    private final BaseVideoView videoView;

    public BrightcoveSeekBarController(BrightcoveSeekBar brightcoveSeekBar, BaseVideoView baseVideoView) {
        super(baseVideoView.getEventEmitter(), BrightcoveSeekBarController.class);
        this.seekBar = brightcoveSeekBar;
        this.videoView = baseVideoView;
        this.offset = 0;
        this.offsetLong = 0L;
        SeekBarChangeHandler seekBarChangeHandler = new SeekBarChangeHandler();
        seekBarChangeHandler.addListener(brightcoveSeekBar);
        brightcoveSeekBar.setOnSeekBarChangeListener(seekBarChangeHandler);
        addListener(BrightcoveMediaController.SET_MARKERS, new SetMarkersHandler());
        addListener(EventType.BUFFERED_UPDATE, new BufferedUpdateHandler());
        addListener(EventType.HIDE_SEEK_CONTROLS, new HideSeekControlsHandler());
        addListener(EventType.SHOW_SEEK_CONTROLS, new ShowSeekControlsHandler());
        SeekToHandler seekToHandler = new SeekToHandler();
        addListener(EventType.SEEK_TO, seekToHandler);
        addListener(EventType.DID_SEEK_TO, seekToHandler);
        addListener(EventType.WILL_RESUME_CONTENT, new WillResumeContentHandler());
        addListener(EventType.WILL_RESUME_CONTENT, new WillResumeContentHandler());
        addListener(EventType.DID_SET_VIDEO, new EventListener() { // from class: com.brightcove.player.mediacontroller.BrightcoveSeekBarController$$ExternalSyntheticLambda0
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m218x4a0c8720(event);
            }
        });
    }

    /* renamed from: lambda$new$0$com-brightcove-player-mediacontroller-BrightcoveSeekBarController */
    /* synthetic */ void m218x4a0c8720(Event event) {
        this.isSeekInProgress = false;
    }

    public boolean isDragging() {
        return this.dragging;
    }

    boolean isSeekInProgress() {
        return this.isSeekInProgress;
    }

    public void setDragging(boolean z) {
        this.dragging = z;
    }

    void setSeekBarMax(int i) {
        if (i >= 0) {
            this.seekBar.setMax(i);
        }
    }

    void setSeekBarProgress(int i) {
        if (i == -1 || this.isSeekInProgress) {
            return;
        }
        if (i > this.seekBar.getMax()) {
            i = this.seekBar.getMax();
        }
        this.seekBar.setProgress(i);
    }

    @Deprecated
    int getSeekBarOffset() {
        return this.offset;
    }

    long getSeekBarOffsetLong() {
        return this.offsetLong;
    }

    @Deprecated
    void setSeekBarOffset(int i) {
        if (i >= 0) {
            this.offset = i;
        }
    }

    void setSeekBarOffset(long j) {
        if (j >= 0) {
            this.offsetLong = j;
        }
    }

    @Override // com.brightcove.player.accessibility.AccessibilityListener
    public void onAccessibilityStateChanged(boolean z) {
        this.isAccessibilityEnabled = z;
    }

    private class WillResumeContentHandler implements EventListener {
        private WillResumeContentHandler() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            long currentPosition;
            int duration;
            if (BrightcoveSeekBarController.this.videoView.getCurrentPositionLong() > 0) {
                currentPosition = BrightcoveSeekBarController.this.videoView.getCurrentPositionLong();
            } else {
                currentPosition = BrightcoveSeekBarController.this.videoView.getCurrentPosition();
            }
            if (currentPosition >= 0) {
                BrightcoveSeekBar brightcoveSeekBar = BrightcoveSeekBarController.this.seekBar;
                if (BrightcoveSeekBarController.this.videoView.getDurationLong() > 0) {
                    duration = NumberUtil.safeLongToInt(BrightcoveSeekBarController.this.videoView.getDurationLong());
                } else {
                    duration = BrightcoveSeekBarController.this.videoView.getDuration();
                }
                brightcoveSeekBar.setMax(duration);
                BrightcoveSeekBarController.this.seekBar.setProgress(NumberUtil.safeLongToInt(currentPosition));
            }
        }
    }

    private class BufferedUpdateHandler implements EventListener {
        private BufferedUpdateHandler() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            int integerProperty = event.getIntegerProperty(AbstractEvent.PERCENT_COMPLETE);
            if (integerProperty > -1) {
                BrightcoveSeekBarController.this.seekBar.setSecondaryProgress((BrightcoveSeekBarController.this.seekBar.getMax() * integerProperty) / 100);
            }
        }
    }

    private class HideSeekControlsHandler implements EventListener {
        private HideSeekControlsHandler() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            BrightcoveSeekBarController.this.seekBar.setVisibility(4);
        }
    }

    private class SeekToHandler implements EventListener {
        private SeekToHandler() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            if (!BrightcoveSeekBarController.this.isDragging()) {
                String type = event.getType();
                type.hashCode();
                if (type.equals(EventType.DID_SEEK_TO)) {
                    handleDidSeekToEvent();
                    return;
                } else {
                    if (type.equals(EventType.SEEK_TO)) {
                        handleSeekToEvent(event);
                        return;
                    }
                    return;
                }
            }
            Log.v(BrightcoveSeekBarController.TAG, "The seek bar is being dragged.  No SEEK_TO updates are being applied.");
        }

        private void handleSeekToEvent(Event event) {
            int integerProperty;
            long longProperty;
            if (event.properties.containsKey(AbstractEvent.ORIGINAL_SEEK_POSITION_LONG) || event.properties.containsKey(AbstractEvent.ORIGINAL_SEEK_POSITION)) {
                if (event.properties.containsKey(AbstractEvent.ORIGINAL_SEEK_POSITION_LONG)) {
                    longProperty = event.getLongProperty(AbstractEvent.ORIGINAL_SEEK_POSITION_LONG);
                } else {
                    integerProperty = event.getIntegerProperty(AbstractEvent.ORIGINAL_SEEK_POSITION);
                    longProperty = integerProperty;
                }
            } else if (event.properties.containsKey(AbstractEvent.SEEK_POSITION_LONG)) {
                longProperty = event.getLongProperty(AbstractEvent.SEEK_POSITION_LONG);
            } else {
                integerProperty = event.getIntegerProperty(AbstractEvent.SEEK_POSITION);
                longProperty = integerProperty;
            }
            if (longProperty != -1) {
                BrightcoveSeekBarController.this.isSeekInProgress = event.getProperty("video") instanceof Video;
                if (BrightcoveSeekBarController.this.videoView.getVideoDisplay().isLive()) {
                    longProperty -= BrightcoveSeekBarController.this.offsetLong;
                }
                BrightcoveSeekBarController.this.seekBar.setProgress(NumberUtil.safeLongToInt(longProperty));
            }
        }

        private void handleDidSeekToEvent() {
            BrightcoveSeekBarController.this.isSeekInProgress = false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    class SeekBarChangeHandler implements SeekBar.OnSeekBarChangeListener {
        private int lastProgress = -1;
        private int progressIncrement = 10;
        private Set<OnBrightcoveSeekBarChangeListener> listeners = new HashSet();

        SeekBarChangeHandler() {
            BrightcoveSeekBarController.this.eventEmitter.mo198on(EventType.SEEKBAR_DRAGGING_START, new EventListener() { // from class: com.brightcove.player.mediacontroller.BrightcoveSeekBarController$SeekBarChangeHandler$$ExternalSyntheticLambda0
                @Override // com.brightcove.player.event.EventListener
                public final void processEvent(Event event) {
                    this.f$0.m219x3a6889e3(event);
                }
            });
            BrightcoveSeekBarController.this.eventEmitter.mo198on(EventType.SEEKBAR_DRAGGING_PROGRESS, new EventListener() { // from class: com.brightcove.player.mediacontroller.BrightcoveSeekBarController$SeekBarChangeHandler$$ExternalSyntheticLambda1
                @Override // com.brightcove.player.event.EventListener
                public final void processEvent(Event event) {
                    this.f$0.m220x9cc3a0c2(event);
                }
            });
            BrightcoveSeekBarController.this.eventEmitter.mo198on(EventType.SEEKBAR_DRAGGING_STOP, new EventListener() { // from class: com.brightcove.player.mediacontroller.BrightcoveSeekBarController$SeekBarChangeHandler$$ExternalSyntheticLambda2
                @Override // com.brightcove.player.event.EventListener
                public final void processEvent(Event event) {
                    this.f$0.m221xff1eb7a1(event);
                }
            });
        }

        /* renamed from: lambda$new$0$com-brightcove-player-mediacontroller-BrightcoveSeekBarController$SeekBarChangeHandler */
        /* synthetic */ void m219x3a6889e3(Event event) {
            Iterator<OnBrightcoveSeekBarChangeListener> it = this.listeners.iterator();
            while (it.hasNext()) {
                it.next().onBrightcoveStartTrackingTouch(BrightcoveSeekBarController.this.seekBar);
            }
        }

        /* renamed from: lambda$new$1$com-brightcove-player-mediacontroller-BrightcoveSeekBarController$SeekBarChangeHandler */
        /* synthetic */ void m220x9cc3a0c2(Event event) {
            long integerProperty;
            if (event.properties.containsKey(AbstractEvent.SEEK_PROGRESS_LONG)) {
                integerProperty = event.getLongProperty(AbstractEvent.SEEK_PROGRESS_LONG);
            } else {
                integerProperty = event.getIntegerProperty(AbstractEvent.SEEK_PROGRESS);
            }
            Iterator<OnBrightcoveSeekBarChangeListener> it = this.listeners.iterator();
            while (it.hasNext()) {
                it.next().onBrightcoveProgressChanged(BrightcoveSeekBarController.this.seekBar, NumberUtil.safeLongToInt(integerProperty), true);
            }
            if (!BrightcoveSeekBarController.this.dragging) {
                BrightcoveSeekBarController.this.setDragging(true);
            }
            BrightcoveSeekBarController.this.eventEmitter.emit(ShowHideController.SHOW_MEDIA_CONTROLS);
            BrightcoveSeekBarController.this.seekBar.setProgress(NumberUtil.safeLongToInt(integerProperty));
        }

        /* renamed from: lambda$new$2$com-brightcove-player-mediacontroller-BrightcoveSeekBarController$SeekBarChangeHandler */
        /* synthetic */ void m221xff1eb7a1(Event event) {
            Iterator<OnBrightcoveSeekBarChangeListener> it = this.listeners.iterator();
            while (it.hasNext()) {
                it.next().onBrightcoveStopTrackingTouch(BrightcoveSeekBarController.this.seekBar);
            }
            BrightcoveSeekBarController.this.onStopDragging();
        }

        void addListener(OnBrightcoveSeekBarChangeListener onBrightcoveSeekBarChangeListener) {
            this.listeners.add(onBrightcoveSeekBarChangeListener);
        }

        boolean removeListener(OnBrightcoveSeekBarChangeListener onBrightcoveSeekBarChangeListener) {
            return this.listeners.remove(onBrightcoveSeekBarChangeListener);
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStartTrackingTouch(SeekBar seekBar) {
            BrightcoveSeekBarController.this.onStartDragging();
            this.progressIncrement = Math.round(seekBar.getMax() * 0.01f);
            BrightcoveSeekBarController.this.eventEmitter.emit(EventType.SEEKBAR_DRAGGING_START);
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onProgressChanged(SeekBar seekBar, int i, boolean z) {
            if (z) {
                int i2 = this.lastProgress;
                if (i2 == -1 || Math.abs(i - i2) > this.progressIncrement) {
                    this.lastProgress = i;
                    HashMap map = new HashMap();
                    map.put(AbstractEvent.SEEK_PROGRESS, Integer.valueOf(i));
                    map.put(AbstractEvent.SEEK_PROGRESS_LONG, Integer.valueOf(i));
                    BrightcoveSeekBarController.this.eventEmitter.emit(EventType.SEEKBAR_DRAGGING_PROGRESS, map);
                    if (BrightcoveSeekBarController.this.isAccessibilityEnabled) {
                        BrightcoveSeekBarController.this.eventEmitter.emit(EventType.SEEKBAR_DRAGGING_STOP);
                    }
                }
            }
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStopTrackingTouch(SeekBar seekBar) {
            this.lastProgress = -1;
            BrightcoveSeekBarController.this.eventEmitter.emit(EventType.SEEKBAR_DRAGGING_STOP);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onStartDragging() {
        this.eventEmitter.emit(ShowHideController.SHOW_MEDIA_CONTROLS);
        setDragging(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onStopDragging() {
        this.videoView.seekTo(this.seekBar.getProgress() + this.offsetLong);
        this.eventEmitter.emit(ShowHideController.SHOW_MEDIA_CONTROLS);
        this.isSeekInProgress = true;
        setDragging(false);
    }

    private class SetMarkersHandler implements EventListener {
        private SetMarkersHandler() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            Object obj = event.properties.get(BrightcoveMediaController.MARKER_LIST);
            if (obj instanceof int[]) {
                Log.d(BrightcoveSeekBarController.TAG, String.format(Locale.getDefault(), "tbd %s", obj));
                BrightcoveSeekBarController.this.seekBar.clearMarkers();
                for (int i : (int[]) obj) {
                    BrightcoveSeekBarController.this.seekBar.addMarker(i);
                }
                return;
            }
            if (obj instanceof List) {
                List list = (List) obj;
                if (list.isEmpty()) {
                    BrightcoveSeekBarController.this.seekBar.clearMarkers();
                }
                for (Object obj2 : list) {
                    Log.d(BrightcoveSeekBarController.TAG, String.format(Locale.getDefault(), "Processing a marker item of type {%s}.", obj2.getClass().getSimpleName()));
                    if (obj2 instanceof Long) {
                        BrightcoveSeekBarController.this.seekBar.addMarker(((Long) obj2).longValue());
                    } else if (obj2 instanceof Integer) {
                        BrightcoveSeekBarController.this.seekBar.addMarker(((Integer) obj2).intValue());
                    } else if (obj2 instanceof CuePoint) {
                        CuePoint cuePoint = (CuePoint) obj2;
                        if (cuePoint.getPositionType() == CuePoint.PositionType.POINT_IN_TIME) {
                            long positionLong = cuePoint.getPositionLong();
                            Log.d(BrightcoveSeekBarController.TAG, String.format(Locale.getDefault(), "Adding a marker at position {%d}.", Long.valueOf(positionLong)));
                            BrightcoveSeekBarController.this.seekBar.addMarker(positionLong);
                        }
                    } else {
                        Log.e(BrightcoveSeekBarController.TAG, String.format(Locale.getDefault(), "Invalid marker type {%s} encountered.", obj2.getClass().getSimpleName()));
                        return;
                    }
                }
                return;
            }
            BrightcoveSeekBarController.this.seekBar.clearMarkers();
            String str = BrightcoveSeekBarController.TAG;
            Locale locale = Locale.getDefault();
            Object[] objArr = new Object[1];
            objArr[0] = obj == null ? "" : obj.getClass().getSimpleName();
            Log.e(str, String.format(locale, "The markers payload {%s} type is invalid.  Should be either int[], List<Integer> or List<CuePoint>.", objArr));
        }
    }

    private class ShowSeekControlsHandler implements EventListener {
        private ShowSeekControlsHandler() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            BrightcoveSeekBarController.this.seekBar.setVisibility(0);
        }
    }
}
