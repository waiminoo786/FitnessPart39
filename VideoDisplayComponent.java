package com.brightcove.player.display;

import android.content.Context;
import android.graphics.SurfaceTexture;
import android.media.MediaPlayer;
import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.View;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import com.brightcove.player.analytics.Analytics;
import com.brightcove.player.event.AbstractComponent;
import com.brightcove.player.event.AbstractEvent;
import com.brightcove.player.event.Default;
import com.brightcove.player.event.Emits;
import com.brightcove.player.event.Event;
import com.brightcove.player.event.EventEmitter;
import com.brightcove.player.event.EventListener;
import com.brightcove.player.event.EventType;
import com.brightcove.player.event.ListensFor;
import com.brightcove.player.metadata.TextInformationFrameListener;
import com.brightcove.player.model.DeliveryType;
import com.brightcove.player.model.RendererConfig;
import com.brightcove.player.model.Source;
import com.brightcove.player.model.Video;
import com.brightcove.player.util.Convert;
import com.brightcove.player.util.ErrorUtil;
import com.brightcove.player.util.EventUtil;
import com.brightcove.player.util.NumberUtil;
import com.brightcove.player.view.RenderView;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

@Emits(events = {EventType.BUFFERED_UPDATE, EventType.COMPLETED, EventType.DID_INTERRUPT_CONTENT, EventType.DID_PAUSE, EventType.DID_PLAY, EventType.DID_RESUME_CONTENT, EventType.DID_SEEK_TO, EventType.DID_SET_SOURCE, EventType.DID_STOP, "error", "pause", "play", "progress", EventType.SOURCE_NOT_PLAYABLE, "stop", EventType.VIDEO_DURATION_CHANGED, EventType.VIDEO_SIZE_KNOWN, EventType.WILL_CHANGE_VIDEO, EventType.READY_TO_PLAY})
@ListensFor(events = {EventType.COMPLETED, EventType.DID_SET_SOURCE, "pause", "play", EventType.PREBUFFER_NEXT_VIDEO, EventType.SEEK_TO, EventType.SET_SOURCE, "stop", EventType.VIDEO_DURATION_CHANGED, EventType.WILL_CHANGE_VIDEO, EventType.WILL_INTERRUPT_CONTENT, EventType.WILL_RESUME_CONTENT, EventType.READY_TO_PLAY, EventType.SET_VOLUME, EventType.DID_SET_VIDEO, EventType.ON_FRAME_AVAILABLE, EventType.DID_SEEK_TO})
/* loaded from: classes2.dex */
public class VideoDisplayComponent extends AbstractComponent {
    private static final int DEFAULT_PROGRESS_INTERVAL = 500;
    private static final String EMITTED_DID_SET_SOURCE = "emittedDidSetSource";
    private static final ScheduledExecutorService EXECUTOR = Executors.newScheduledThreadPool(1);
    protected static final int ON_PLAY_SEEK_THRESHOLD = 1000;
    private static final int PLAYER_STATE_CREATED = 2;
    private static final int PLAYER_STATE_IDLE = 1;
    private static final int PLAYER_STATE_PREPARED = 3;
    private static final String TAG = "VideoDisplayComponent";
    private Analytics analytics;
    protected String captionsPath;
    protected Context context;
    private Source currentSource;
    private Video currentVideo;
    protected long fromSeekPosition;
    private boolean hasErrored;
    private boolean hasPlaybackStarted;
    private boolean hasPrepared;
    protected boolean hasSurface;
    protected boolean isFrameAvailable;
    protected RendererConfig mRendererConfig;
    private MediaPlayer mediaPlayer;
    protected Source nextSource;
    protected Video nextVideo;
    final MediaPlayer.OnBufferingUpdateListener onBufferingUpdateListener;
    OnCompletedListener onCompletedListener;
    final MediaPlayer.OnCompletionListener onCompletionListener;
    final MediaPlayer.OnErrorListener onErrorListener;
    final MediaPlayer.OnInfoListener onInfoListener;
    OnPauseListener onPauseListener;
    OnPlayListener onPlayListener;
    OnPrebufferNextVideoListener onPrebufferNextVideoListener;
    final MediaPlayer.OnPreparedListener onPreparedListener;
    final MediaPlayer.OnSeekCompleteListener onSeekCompleteListener;
    OnSeekListener onSeekListener;
    OnSetSourceListener onSetSourceListener;
    OnSetVolumeListener onSetVolumeListener;
    OnStopListener onStopListener;
    final MediaPlayer.OnVideoSizeChangedListener onVideoSizeChangedListener;
    OnWillInterruptContentListener onWillInterruptContentListener;
    OnWillResumeContentListener onWillResumeContentListener;
    private int playerState;

    @Deprecated
    protected int playheadPosition;
    protected long playheadPositionLong;
    protected int progressInterval;
    protected RenderView renderView;
    protected boolean reseeking;
    protected long seekPosition;
    protected ScheduledFuture<?> updater;

    @Deprecated
    public int getLiveEdge() {
        return 0;
    }

    public long getLiveEdgeLong() {
        return 0L;
    }

    public boolean hasDvr() {
        return false;
    }

    public boolean isInLiveEdge() {
        return false;
    }

    public boolean isLive() {
        return false;
    }

    public void onSurfaceTextureSizeChanged(SurfaceTexture surfaceTexture, int i, int i2) {
    }

    public void onSurfaceTextureUpdated(SurfaceTexture surfaceTexture) {
    }

    /* JADX WARN: Multi-variable type inference failed */
    public VideoDisplayComponent(RenderView renderView, EventEmitter eventEmitter) {
        super(eventEmitter, VideoDisplayComponent.class);
        this.playerState = 1;
        this.fromSeekPosition = -1L;
        this.progressInterval = 500;
        this.onBufferingUpdateListener = new MediaPlayer.OnBufferingUpdateListener() { // from class: com.brightcove.player.display.VideoDisplayComponent$$ExternalSyntheticLambda0
            @Override // android.media.MediaPlayer.OnBufferingUpdateListener
            public final void onBufferingUpdate(MediaPlayer mediaPlayer, int i) {
                this.f$0.m6215lambda$new$2$combrightcoveplayerdisplayVideoDisplayComponent(mediaPlayer, i);
            }
        };
        this.onCompletionListener = new MediaPlayer.OnCompletionListener() { // from class: com.brightcove.player.display.VideoDisplayComponent.2
            @Override // android.media.MediaPlayer.OnCompletionListener
            public void onCompletion(MediaPlayer mediaPlayer) {
                if (!VideoDisplayComponent.this.hasErrored) {
                    HashMap map = new HashMap();
                    if (mediaPlayer != null && VideoDisplayComponent.this.hasPrepared && VideoDisplayComponent.this.hasSurface) {
                        map.put(AbstractEvent.PLAYHEAD_POSITION, Integer.valueOf(mediaPlayer.getDuration()));
                        map.put(AbstractEvent.PLAYHEAD_POSITION_LONG, Integer.valueOf(mediaPlayer.getDuration()));
                        map.put("duration", Integer.valueOf(mediaPlayer.getDuration()));
                        map.put("durationLong", Integer.valueOf(mediaPlayer.getDuration()));
                    }
                    map.put("video", VideoDisplayComponent.this.currentVideo);
                    VideoDisplayComponent.this.eventEmitter.emit(EventType.COMPLETED, map);
                }
                if (VideoDisplayComponent.this.currentSource == null || VideoDisplayComponent.this.currentSource.getDeliveryType() != DeliveryType.HLS) {
                    return;
                }
                VideoDisplayComponent.this.destroyPlayer();
            }
        };
        this.onSeekCompleteListener = new MediaPlayer.OnSeekCompleteListener() { // from class: com.brightcove.player.display.VideoDisplayComponent.3
            @Override // android.media.MediaPlayer.OnSeekCompleteListener
            public void onSeekComplete(MediaPlayer mediaPlayer) throws IllegalStateException {
                Log.v(VideoDisplayComponent.TAG, "onSeekComplete: fromSeekPosition = " + VideoDisplayComponent.this.fromSeekPosition + ", seekPosition = " + VideoDisplayComponent.this.seekPosition);
                if (VideoDisplayComponent.this.hasSurface && mediaPlayer.getCurrentPosition() < VideoDisplayComponent.this.seekPosition && !VideoDisplayComponent.this.reseeking) {
                    mediaPlayer.seekTo(NumberUtil.safeLongToInt(VideoDisplayComponent.this.seekPosition));
                    VideoDisplayComponent.this.reseeking = true;
                    return;
                }
                if (VideoDisplayComponent.this.fromSeekPosition != -1) {
                    HashMap map = new HashMap();
                    if (VideoDisplayComponent.this.hasSurface) {
                        map.put(AbstractEvent.PLAYHEAD_POSITION, Integer.valueOf(mediaPlayer.getCurrentPosition()));
                        map.put(AbstractEvent.PLAYHEAD_POSITION_LONG, Integer.valueOf(mediaPlayer.getCurrentPosition()));
                    }
                    map.put(AbstractEvent.SEEK_POSITION, Long.valueOf(VideoDisplayComponent.this.seekPosition));
                    map.put(AbstractEvent.SEEK_POSITION_LONG, Long.valueOf(VideoDisplayComponent.this.seekPosition));
                    map.put(AbstractEvent.FROM_SEEK_POSITION, Long.valueOf(VideoDisplayComponent.this.fromSeekPosition));
                    map.put(AbstractEvent.FROM_SEEK_POSITION_LONG, Long.valueOf(VideoDisplayComponent.this.fromSeekPosition));
                    map.put("video", VideoDisplayComponent.this.currentVideo);
                    VideoDisplayComponent.this.eventEmitter.emit(EventType.DID_SEEK_TO, map);
                    VideoDisplayComponent.this.fromSeekPosition = -1L;
                    VideoDisplayComponent.this.reseeking = false;
                }
            }
        };
        this.onPreparedListener = new MediaPlayer.OnPreparedListener() { // from class: com.brightcove.player.display.VideoDisplayComponent.4
            static final /* synthetic */ boolean $assertionsDisabled = false;

            @Override // android.media.MediaPlayer.OnPreparedListener
            public void onPrepared(MediaPlayer mediaPlayer) {
                if (VideoDisplayComponent.this.hasErrored) {
                    return;
                }
                VideoDisplayComponent.this.hasPrepared = true;
                if (VideoDisplayComponent.this.currentSource.getProperties().get(VideoDisplayComponent.EMITTED_DID_SET_SOURCE) == null) {
                    EventUtil.emit(VideoDisplayComponent.this.eventEmitter, EventType.DID_SET_SOURCE, VideoDisplayComponent.this.currentVideo, VideoDisplayComponent.this.currentSource);
                }
                VideoDisplayComponent.this.emitVideoSize(mediaPlayer.getVideoWidth(), mediaPlayer.getVideoHeight());
                HashMap map = new HashMap();
                map.put("video", VideoDisplayComponent.this.currentVideo);
                map.put("source", VideoDisplayComponent.this.currentSource);
                map.put("duration", Integer.valueOf(mediaPlayer.getDuration()));
                map.put("durationLong", Integer.valueOf(mediaPlayer.getDuration()));
                VideoDisplayComponent.this.eventEmitter.emit(EventType.VIDEO_DURATION_CHANGED, map);
                VideoDisplayComponent.this.playerState = 3;
            }
        };
        this.onVideoSizeChangedListener = new MediaPlayer.OnVideoSizeChangedListener() { // from class: com.brightcove.player.display.VideoDisplayComponent$$ExternalSyntheticLambda1
            @Override // android.media.MediaPlayer.OnVideoSizeChangedListener
            public final void onVideoSizeChanged(MediaPlayer mediaPlayer, int i, int i2) {
                this.f$0.m6216lambda$new$3$combrightcoveplayerdisplayVideoDisplayComponent(mediaPlayer, i, i2);
            }
        };
        this.onErrorListener = new MediaPlayer.OnErrorListener() { // from class: com.brightcove.player.display.VideoDisplayComponent$$ExternalSyntheticLambda2
            @Override // android.media.MediaPlayer.OnErrorListener
            public final boolean onError(MediaPlayer mediaPlayer, int i, int i2) {
                return this.f$0.m6217lambda$new$4$combrightcoveplayerdisplayVideoDisplayComponent(mediaPlayer, i, i2);
            }
        };
        this.onInfoListener = new MediaPlayer.OnInfoListener() { // from class: com.brightcove.player.display.VideoDisplayComponent$$ExternalSyntheticLambda3
            @Override // android.media.MediaPlayer.OnInfoListener
            public final boolean onInfo(MediaPlayer mediaPlayer, int i, int i2) {
                return VideoDisplayComponent.lambda$new$5(mediaPlayer, i, i2);
            }
        };
        if (renderView == 0 || eventEmitter == null) {
            throw new IllegalArgumentException(ErrorUtil.getMessage(ErrorUtil.RENDER_VIEW_AND_EVENT_EMITTER_REQUIRED));
        }
        if (!(renderView instanceof View ? ((View) renderView).isInEditMode() : false)) {
            this.analytics = new Analytics(eventEmitter, renderView.getContext());
        }
        this.renderView = renderView;
        this.context = renderView.getContext();
        initializeListeners();
    }

    protected void setVideoSource(Video video, Source source) throws NumberFormatException {
        this.currentVideo = video;
        this.currentSource = source;
        if (video == null || video.getProperties().containsKey("durationLong") || video.getProperties().containsKey("duration")) {
            return;
        }
        if (source != null && source.getProperties().containsKey("duration")) {
            String str = (String) source.getProperties().get("duration");
            if (TextUtils.isEmpty(str)) {
                return;
            }
            try {
                long j = Long.parseLong(str);
                video.getProperties().put("durationLong", Long.valueOf(j));
                video.getProperties().put("duration", Long.valueOf(j));
                return;
            } catch (NumberFormatException unused) {
                Log.e(TAG, "Could not parse source duration to a Long value");
                return;
            }
        }
        video.getProperties().put("durationLong", 0L);
        video.getProperties().put("duration", 0);
    }

    public Video getCurrentVideo() {
        return this.currentVideo;
    }

    public Source getCurrentSource() {
        return this.currentSource;
    }

    public Video getCurrentVideoOrFail() {
        Video video = this.currentVideo;
        if (video != null) {
            return video;
        }
        throw new IllegalStateException("Video is null");
    }

    public Source getCurrentSourceOrFail() {
        Source source = this.currentSource;
        if (source != null) {
            return source;
        }
        throw new IllegalStateException("Source is null");
    }

    public void setRendererConfig(RendererConfig rendererConfig) {
        this.mRendererConfig = rendererConfig;
    }

    public long getPlayerCurrentPosition() {
        long currentPosition = this.mediaPlayer == null ? -9223372036854775807L : r6.getCurrentPosition();
        if (currentPosition < 0) {
            return -9223372036854775807L;
        }
        return currentPosition;
    }

    public void setProgressInterval(int i) {
        if (i > 500) {
            throw new IllegalArgumentException("The PROGRESS event needs to be emitted at least every 500 milliseconds. Please call setProgressInterval with a number less than or equal to 500.");
        }
        if (i < 50) {
            throw new IllegalArgumentException("Emitting the PROGRESS event more rapidly than every 50 milliseconds is detrimental to performance. Please call setProgressInterval with a number greater than 50.");
        }
        this.progressInterval = i;
    }

    protected void initializeListeners() {
        this.onSetSourceListener = new OnSetSourceListener();
        this.onPlayListener = new OnPlayListener();
        this.onPauseListener = new OnPauseListener();
        this.onSeekListener = new OnSeekListener();
        this.onStopListener = new OnStopListener();
        this.onPrebufferNextVideoListener = new OnPrebufferNextVideoListener();
        this.onCompletedListener = new OnCompletedListener();
        this.onWillInterruptContentListener = new OnWillInterruptContentListener();
        this.onWillResumeContentListener = new OnWillResumeContentListener();
        this.onSetVolumeListener = new OnSetVolumeListener();
        addListener(EventType.SET_SOURCE, this.onSetSourceListener);
        addListener("play", this.onPlayListener);
        addListener(EventType.SEEK_TO, this.onSeekListener);
        addListener("pause", this.onPauseListener);
        addListener("stop", this.onStopListener);
        addListener(EventType.PREBUFFER_NEXT_VIDEO, this.onPrebufferNextVideoListener);
        addListener(EventType.COMPLETED, this.onCompletedListener);
        addListener(EventType.WILL_INTERRUPT_CONTENT, this.onWillInterruptContentListener);
        addListener(EventType.WILL_RESUME_CONTENT, this.onWillResumeContentListener);
        addListener(EventType.SET_VOLUME, this.onSetVolumeListener);
        addListener(EventType.WILL_CHANGE_VIDEO, new OnWillChangeVideoListener());
        addListener(EventType.ON_FRAME_AVAILABLE, new OnFrameAvailableListener());
    }

    protected void startUpdater() {
        if (this.updater != null) {
            return;
        }
        Log.v(TAG, "startUpdater");
        this.updater = EXECUTOR.scheduleAtFixedRate(new Runnable() { // from class: com.brightcove.player.display.VideoDisplayComponent$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.m175x902d6937();
            }
        }, 0L, this.progressInterval, TimeUnit.MILLISECONDS);
    }

    /* renamed from: lambda$startUpdater$0$com-brightcove-player-display-VideoDisplayComponent */
    /* synthetic */ void m175x902d6937() {
        try {
            MediaPlayer mediaPlayer = this.mediaPlayer;
            if (mediaPlayer != null && this.hasPrepared && this.hasSurface && mediaPlayer.isPlaying() && this.mediaPlayer.getCurrentPosition() >= 0) {
                HashMap map = new HashMap(4);
                map.put("video", this.currentVideo);
                map.put("source", this.currentSource);
                long currentPosition = this.mediaPlayer.getCurrentPosition();
                this.playheadPositionLong = currentPosition;
                int iSafeLongToInt = NumberUtil.safeLongToInt(currentPosition);
                this.playheadPosition = iSafeLongToInt;
                map.put(AbstractEvent.PLAYHEAD_POSITION, Integer.valueOf(iSafeLongToInt));
                map.put(AbstractEvent.PLAYHEAD_POSITION_LONG, Long.valueOf(this.playheadPositionLong));
                map.put("duration", Integer.valueOf(this.mediaPlayer.getDuration()));
                map.put("durationLong", Integer.valueOf(this.mediaPlayer.getDuration()));
                if ((this.playheadPositionLong > 0 && !this.hasPlaybackStarted) || (this.playheadPosition > 0 && !this.hasPlaybackStarted)) {
                    this.eventEmitter.emit(EventType.DID_PLAY, map);
                    this.hasPlaybackStarted = true;
                }
                this.eventEmitter.emit("progress", map);
            }
        } catch (IllegalStateException e) {
            destroyPlayer();
            Log.e(TAG, "Media player position sampled when it was in an invalid state: " + e.getMessage(), e);
            this.eventEmitter.emit("error", Collections.singletonMap("error", e));
        } catch (Exception e2) {
            destroyPlayer();
            Log.e(TAG, "Error monitoring playback progress" + e2.getMessage(), e2);
            this.eventEmitter.emit("error", Collections.singletonMap("error", e2));
        }
    }

    protected void stopUpdater() {
        Log.v(TAG, "stopUpdater: " + this.updater);
        ScheduledFuture<?> scheduledFuture = this.updater;
        if (scheduledFuture != null) {
            scheduledFuture.cancel(false);
            this.updater = null;
        }
    }

    public Analytics getAnalytics() {
        return this.analytics;
    }

    public RenderView getRenderView() {
        return this.renderView;
    }

    public MediaPlayer getMediaPlayer() {
        return this.mediaPlayer;
    }

    protected void openCurrentVideoSource() throws IllegalStateException, SecurityException, IllegalArgumentException {
        Video video = this.currentVideo;
        if (video == null) {
            emitErrorEvent("Current video is null");
        } else {
            openVideo(video, this.currentSource);
        }
    }

    protected void openVideo(final Video video, final Source source) throws IllegalStateException, SecurityException, IllegalArgumentException {
        if (!TextUtils.isEmpty(Convert.toString(Source.getSourceUrl(source)).trim())) {
            this.renderView.setProjectionFormat(video.getProjectionFormat());
            destroyPlayer();
            this.hasPlaybackStarted = false;
            String str = TAG;
            Log.v(str, "openVideo: hasSurface = " + this.hasSurface);
            if (this.hasSurface) {
                if (!isCurrentVideo360Mode() || this.isFrameAvailable) {
                    if (this.renderView.getSurface() != null) {
                        createPlayer(video, source);
                        return;
                    } else {
                        Log.e(str, "openVideo: null surface");
                        return;
                    }
                }
                return;
            }
            this.eventEmitter.once(EventType.READY_TO_PLAY, new EventListener() { // from class: com.brightcove.player.display.VideoDisplayComponent$$ExternalSyntheticLambda5
                @Override // com.brightcove.player.event.EventListener
                public final void processEvent(Event event) throws IllegalStateException, SecurityException, IllegalArgumentException {
                    this.f$0.m174xfc12fea8(video, source, event);
                }
            });
            return;
        }
        throw new IllegalArgumentException(ErrorUtil.getMessage(ErrorUtil.INVALID_URL));
    }

    /* renamed from: lambda$openVideo$1$com-brightcove-player-display-VideoDisplayComponent */
    /* synthetic */ void m174xfc12fea8(Video video, Source source, Event event) throws IllegalStateException, SecurityException, IllegalArgumentException {
        createPlayer(video, source);
    }

    protected static Map<String, String> getHeaders(Video video, Source source) {
        Map<String, String> map;
        try {
            map = (Map) video.getProperties().get("headers");
        } catch (Exception e) {
            Log.e(TAG, "Failed to use Video headers.", e);
            map = null;
        }
        try {
            Map<? extends String, ? extends String> map2 = (Map) source.getProperties().get("headers");
            if (map2 != null) {
                if (map != null) {
                    map.putAll(map2);
                } else {
                    map = map2;
                }
            }
        } catch (Exception e2) {
            Log.e(TAG, "Failed to use Source headers.", e2);
        }
        Log.v(TAG, "headers = " + map);
        return map;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void createPlayer(Video video, Source source) throws IllegalStateException, SecurityException, IllegalArgumentException {
        Log.v(TAG, "createPlayer");
        SurfaceHolder holder = this.renderView.getHolder();
        try {
            MediaPlayer mediaPlayer = new MediaPlayer();
            this.mediaPlayer = mediaPlayer;
            if (holder != null) {
                mediaPlayer.setDisplay(holder);
            } else {
                setSurface(mediaPlayer, this.renderView.getSurface());
            }
            this.mediaPlayer.setOnPreparedListener(this.onPreparedListener);
            this.mediaPlayer.setOnVideoSizeChangedListener(this.onVideoSizeChangedListener);
            this.mediaPlayer.setOnCompletionListener(this.onCompletionListener);
            this.mediaPlayer.setOnSeekCompleteListener(this.onSeekCompleteListener);
            this.mediaPlayer.setOnBufferingUpdateListener(this.onBufferingUpdateListener);
            this.mediaPlayer.setOnErrorListener(this.onErrorListener);
            this.mediaPlayer.setOnInfoListener(this.onInfoListener);
            this.mediaPlayer.setScreenOnWhilePlaying(true);
            setDataSource(this.mediaPlayer, this.context, Uri.parse(source.getUrl()), getHeaders(video, source));
            this.mediaPlayer.prepareAsync();
            this.playheadPosition = 0;
            this.playheadPositionLong = 0L;
            this.playerState = 2;
        } catch (IOException e) {
            Log.e(TAG, "IOException trying to play video", e);
            this.eventEmitter.emit("error", Collections.singletonMap("error", e));
        }
    }

    private void setDataSource(MediaPlayer mediaPlayer, Context context, Uri uri, Map<String, String> map) throws IllegalStateException, IOException, SecurityException, IllegalArgumentException {
        mediaPlayer.setDataSource(context, uri, map);
    }

    protected void destroyPlayer() {
        stopUpdater();
        Source source = this.currentSource;
        if (source != null) {
            source.getProperties().remove(EMITTED_DID_SET_SOURCE);
        }
        if (this.mediaPlayer != null) {
            Log.i(TAG, "Shutting down current MediaPlayer");
            this.renderView.release();
            this.mediaPlayer.release();
            this.mediaPlayer = null;
            this.hasPrepared = false;
            this.hasErrored = false;
        }
        this.playerState = 1;
        this.isFrameAvailable = false;
    }

    private class OnFrameAvailableListener implements EventListener {
        private OnFrameAvailableListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) throws IllegalStateException, SecurityException, IllegalArgumentException {
            VideoDisplayComponent.this.isFrameAvailable = true;
            if (VideoDisplayComponent.this.playerState == 1) {
                VideoDisplayComponent videoDisplayComponent = VideoDisplayComponent.this;
                videoDisplayComponent.createPlayer(videoDisplayComponent.currentVideo, VideoDisplayComponent.this.currentSource);
            }
        }
    }

    protected class OnSetSourceListener implements EventListener {
        protected OnSetSourceListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) throws IllegalStateException, SecurityException, IllegalArgumentException {
            Log.v(VideoDisplayComponent.TAG, "OnSetSourceListener");
            VideoDisplayComponent.this.destroyPlayer();
            VideoDisplayComponent.this.currentVideo = (Video) event.properties.get("video");
            VideoDisplayComponent.this.currentSource = (Source) event.properties.get("source");
            if (VideoDisplayComponent.this.currentSource == null || VideoDisplayComponent.this.currentSource.getUrl() == null) {
                return;
            }
            if (VideoDisplayComponent.this.currentSource.getDeliveryType() != DeliveryType.HLS && VideoDisplayComponent.this.currentSource.getDeliveryType() != DeliveryType.WVM) {
                VideoDisplayComponent.this.openCurrentVideoSource();
            } else {
                VideoDisplayComponent.this.currentSource.getProperties().put(VideoDisplayComponent.EMITTED_DID_SET_SOURCE, true);
                EventUtil.emit(VideoDisplayComponent.this.eventEmitter, EventType.DID_SET_SOURCE, VideoDisplayComponent.this.currentVideo, VideoDisplayComponent.this.currentSource);
            }
        }
    }

    private class OnPlayListener implements EventListener {
        private OnPlayListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) throws IllegalStateException, SecurityException, IllegalArgumentException {
            final long integerProperty;
            Log.v(VideoDisplayComponent.TAG, "OnPlayListener: mediaPlayer = " + VideoDisplayComponent.this.mediaPlayer + ", hasPrepared = " + VideoDisplayComponent.this.hasPrepared + ", hasSurface = " + VideoDisplayComponent.this.hasSurface);
            VideoDisplayComponent.this.hasPlaybackStarted = false;
            if (VideoDisplayComponent.this.currentSource != null) {
                if (event.properties.containsKey(AbstractEvent.PLAYHEAD_POSITION_LONG) || event.properties.containsKey(AbstractEvent.PLAYHEAD_POSITION)) {
                    if (event.properties.containsKey(AbstractEvent.PLAYHEAD_POSITION_LONG)) {
                        integerProperty = event.getLongProperty(AbstractEvent.PLAYHEAD_POSITION_LONG);
                    } else {
                        integerProperty = event.getIntegerProperty(AbstractEvent.PLAYHEAD_POSITION);
                    }
                } else {
                    integerProperty = VideoDisplayComponent.this.playheadPositionLong > 0 ? VideoDisplayComponent.this.playheadPositionLong : VideoDisplayComponent.this.playheadPosition;
                    Log.v(VideoDisplayComponent.TAG, "OnPlayListener: playheadPosition = " + integerProperty);
                }
                if (VideoDisplayComponent.this.mediaPlayer != null) {
                    if (VideoDisplayComponent.this.hasPrepared) {
                        if (VideoDisplayComponent.this.hasSurface) {
                            if (!VideoDisplayComponent.this.mediaPlayer.isPlaying()) {
                                VideoDisplayComponent.this.play(integerProperty);
                                return;
                            } else {
                                Log.w(VideoDisplayComponent.TAG, "Already playing.");
                                return;
                            }
                        }
                        Log.v(VideoDisplayComponent.TAG, "OnPlayListener: Surface is not available yet.");
                        VideoDisplayComponent.this.eventEmitter.once(EventType.READY_TO_PLAY, new EventListener() { // from class: com.brightcove.player.display.VideoDisplayComponent.OnPlayListener.1
                            @Override // com.brightcove.player.event.EventListener
                            @Default
                            public void processEvent(Event event2) throws IllegalStateException {
                                VideoDisplayComponent.this.play(integerProperty);
                            }
                        });
                        return;
                    }
                    Log.v(VideoDisplayComponent.TAG, "OnPlayListener: MediaPlayer has not been prepared yet.");
                    VideoDisplayComponent.this.eventEmitter.once(EventType.DID_SET_SOURCE, new EventListener() { // from class: com.brightcove.player.display.VideoDisplayComponent.OnPlayListener.2
                        @Override // com.brightcove.player.event.EventListener
                        @Default
                        public void processEvent(Event event2) throws IllegalStateException {
                            VideoDisplayComponent.this.play(integerProperty);
                        }
                    });
                    return;
                }
                VideoDisplayComponent.this.playheadPosition = 0;
                VideoDisplayComponent.this.playheadPositionLong = 0L;
                Log.v(VideoDisplayComponent.TAG, "OnPlayListener: MediaPlayer was null - creating a new one.");
                VideoDisplayComponent.this.eventEmitter.once(EventType.VIDEO_DURATION_CHANGED, new EventListener() { // from class: com.brightcove.player.display.VideoDisplayComponent.OnPlayListener.3
                    @Override // com.brightcove.player.event.EventListener
                    @Default
                    public void processEvent(Event event2) throws IllegalStateException {
                        VideoDisplayComponent.this.play(integerProperty);
                    }
                });
                VideoDisplayComponent.this.openCurrentVideoSource();
                return;
            }
            Log.e(VideoDisplayComponent.TAG, "Source has not been set yet.");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void play(final long j) throws IllegalStateException {
        String str = TAG;
        StringBuilder sbAppend = new StringBuilder("play: position = ").append(j).append(", playheadPosition = ");
        long j2 = this.playheadPositionLong;
        if (j2 <= 0) {
            j2 = this.playheadPosition;
        }
        Log.v(str, sbAppend.append(j2).toString());
        if (this.hasSurface) {
            SurfaceHolder holder = this.renderView.getHolder();
            if (holder != null) {
                this.mediaPlayer.setDisplay(holder);
            } else {
                setSurface(this.mediaPlayer, this.renderView.getSurface());
            }
            if (this.fromSeekPosition == -1) {
                long j3 = this.playheadPositionLong;
                if (j3 <= 0) {
                    j3 = this.playheadPosition;
                }
                if (j >= 0 && Math.abs(j - j3) > 1000) {
                    this.seekPosition = j;
                    this.mediaPlayer.seekTo(NumberUtil.safeLongToInt(j));
                }
            } else {
                Log.v(str, "play: fromSeekPosition = " + this.fromSeekPosition);
            }
            if (this.updater == null) {
                startUpdater();
            }
            this.mediaPlayer.start();
            return;
        }
        Log.v(str, "play: Surface is not available yet.");
        this.eventEmitter.once(EventType.READY_TO_PLAY, new EventListener() { // from class: com.brightcove.player.display.VideoDisplayComponent.1
            @Override // com.brightcove.player.event.EventListener
            @Default
            public void processEvent(Event event) throws IllegalStateException {
                VideoDisplayComponent.this.play(j);
            }
        });
    }

    private void setSurface(MediaPlayer mediaPlayer, Surface surface) {
        mediaPlayer.setSurface(surface);
    }

    private class OnSeekListener implements EventListener {
        private OnSeekListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) throws IllegalStateException, SecurityException, IllegalArgumentException {
            final long integerProperty;
            Log.v(VideoDisplayComponent.TAG, "OnSeekListener: mediaPlayer = " + VideoDisplayComponent.this.mediaPlayer);
            if (event.properties.containsKey(AbstractEvent.SEEK_POSITION) || event.properties.containsKey(AbstractEvent.SEEK_POSITION_LONG)) {
                if (event.properties.containsKey(AbstractEvent.SEEK_POSITION_LONG)) {
                    integerProperty = event.getLongProperty(AbstractEvent.SEEK_POSITION_LONG);
                } else {
                    integerProperty = event.getIntegerProperty(AbstractEvent.SEEK_POSITION);
                }
                Log.v(VideoDisplayComponent.TAG, "OnSeekListener: position = " + integerProperty);
                if (VideoDisplayComponent.this.mediaPlayer == null || !VideoDisplayComponent.this.hasPrepared || !VideoDisplayComponent.this.hasSurface) {
                    VideoDisplayComponent.this.eventEmitter.once(EventType.VIDEO_DURATION_CHANGED, new EventListener() { // from class: com.brightcove.player.display.VideoDisplayComponent.OnSeekListener.1
                        @Override // com.brightcove.player.event.EventListener
                        @Default
                        public void processEvent(Event event2) throws IllegalStateException {
                            VideoDisplayComponent.this.mediaPlayer.seekTo(NumberUtil.safeLongToInt(integerProperty));
                        }
                    });
                    VideoDisplayComponent.this.openCurrentVideoSource();
                    return;
                } else {
                    VideoDisplayComponent videoDisplayComponent = VideoDisplayComponent.this;
                    videoDisplayComponent.fromSeekPosition = videoDisplayComponent.playheadPositionLong > 0 ? VideoDisplayComponent.this.playheadPositionLong : VideoDisplayComponent.this.playheadPosition;
                    VideoDisplayComponent.this.seekPosition = integerProperty;
                    VideoDisplayComponent.this.mediaPlayer.seekTo(NumberUtil.safeLongToInt(integerProperty));
                    return;
                }
            }
            Log.e(VideoDisplayComponent.TAG, "Seek event must pass the seekPositionLong property.");
        }
    }

    private class OnPauseListener implements EventListener {
        private OnPauseListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) throws IllegalStateException {
            Log.v(VideoDisplayComponent.TAG, "OnPauseListener");
            if (VideoDisplayComponent.this.mediaPlayer != null && VideoDisplayComponent.this.hasPrepared && VideoDisplayComponent.this.hasSurface && VideoDisplayComponent.this.mediaPlayer.isPlaying()) {
                VideoDisplayComponent.this.mediaPlayer.pause();
                HashMap map = new HashMap();
                map.put(AbstractEvent.PLAYHEAD_POSITION, Integer.valueOf(VideoDisplayComponent.this.mediaPlayer.getCurrentPosition()));
                map.put(AbstractEvent.PLAYHEAD_POSITION_LONG, Integer.valueOf(VideoDisplayComponent.this.mediaPlayer.getCurrentPosition()));
                map.put("video", VideoDisplayComponent.this.currentVideo);
                VideoDisplayComponent.this.eventEmitter.emit(EventType.DID_PAUSE, map);
            }
        }
    }

    private class OnStopListener implements EventListener {
        private OnStopListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            Log.v(VideoDisplayComponent.TAG, "OnStopListener");
            if (VideoDisplayComponent.this.mediaPlayer != null) {
                HashMap map = new HashMap();
                map.put(AbstractEvent.PLAYHEAD_POSITION, Integer.valueOf(VideoDisplayComponent.this.mediaPlayer.getCurrentPosition()));
                map.put(AbstractEvent.PLAYHEAD_POSITION_LONG, Integer.valueOf(VideoDisplayComponent.this.mediaPlayer.getCurrentPosition()));
                map.put("video", VideoDisplayComponent.this.currentVideo);
                VideoDisplayComponent.this.eventEmitter.emit(EventType.DID_STOP, map);
            }
            VideoDisplayComponent.this.destroyPlayer();
        }
    }

    private class OnPrebufferNextVideoListener implements EventListener {
        private OnPrebufferNextVideoListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            VideoDisplayComponent.this.nextVideo = (Video) event.properties.get("video");
            VideoDisplayComponent.this.nextSource = (Source) event.properties.get("source");
        }
    }

    private class OnCompletedListener implements EventListener {
        private OnCompletedListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            if (VideoDisplayComponent.this.nextSource != null) {
                final UUID uuidRandomUUID = UUID.randomUUID();
                VideoDisplayComponent.this.eventEmitter.once(EventType.WILL_CHANGE_VIDEO, new EventListener() { // from class: com.brightcove.player.display.VideoDisplayComponent.OnCompletedListener.1
                    @Override // com.brightcove.player.event.EventListener
                    @Default
                    public void processEvent(Event event2) throws IllegalStateException, SecurityException, IllegalArgumentException {
                        Log.v(VideoDisplayComponent.TAG, "OnCompletedListener: WILL_CHANGE_VIDEO");
                        if (event2.properties.get("uuid").equals(uuidRandomUUID)) {
                            VideoDisplayComponent.this.destroyPlayer();
                            Log.v(VideoDisplayComponent.TAG, "OnCompletedListener: currentSource = " + VideoDisplayComponent.this.currentSource + ", nextSource = " + VideoDisplayComponent.this.nextSource);
                            VideoDisplayComponent.this.setVideoSource(VideoDisplayComponent.this.nextVideo, VideoDisplayComponent.this.nextSource);
                            VideoDisplayComponent.this.nextVideo = null;
                            VideoDisplayComponent.this.nextSource = null;
                            VideoDisplayComponent.this.eventEmitter.once(EventType.DID_SET_SOURCE, new EventListener() { // from class: com.brightcove.player.display.VideoDisplayComponent.OnCompletedListener.1.1
                                @Override // com.brightcove.player.event.EventListener
                                @Default
                                public void processEvent(Event event3) {
                                    HashMap map = new HashMap();
                                    map.put("video", VideoDisplayComponent.this.currentVideo);
                                    VideoDisplayComponent.this.eventEmitter.emit("play", map);
                                }
                            });
                            VideoDisplayComponent.this.openCurrentVideoSource();
                        }
                    }
                });
                HashMap map = new HashMap();
                map.put(AbstractEvent.CURRENT_VIDEO, VideoDisplayComponent.this.currentVideo);
                map.put(AbstractEvent.NEXT_VIDEO, VideoDisplayComponent.this.nextVideo);
                map.put("uuid", uuidRandomUUID);
                VideoDisplayComponent.this.eventEmitter.emit(EventType.WILL_CHANGE_VIDEO, map);
            }
        }
    }

    private class OnWillResumeContentListener implements EventListener {
        private OnWillResumeContentListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            VideoDisplayComponent.this.renderView.setVisibility(0);
            Event event2 = (Event) event.properties.get(AbstractEvent.ORIGINAL_EVENT);
            Log.v(VideoDisplayComponent.TAG, "OnWillResumeContentListener: originalEvent = " + event2);
            if (event2 != null) {
                VideoDisplayComponent.this.eventEmitter.emit(event2.getType(), event2.properties);
            }
            VideoDisplayComponent.this.eventEmitter.emit(EventType.DID_RESUME_CONTENT);
        }
    }

    private class OnWillInterruptContentListener implements EventListener {
        private OnWillInterruptContentListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) throws IllegalStateException {
            Log.v(VideoDisplayComponent.TAG, "OnWillInterruptContentListener: mediaPlayer = " + VideoDisplayComponent.this.mediaPlayer + ", hasPrepared = " + VideoDisplayComponent.this.hasPrepared + ", hasSurface = " + VideoDisplayComponent.this.hasSurface + ", currentSource = " + VideoDisplayComponent.this.currentSource);
            if (VideoDisplayComponent.this.mediaPlayer != null && VideoDisplayComponent.this.hasPrepared && VideoDisplayComponent.this.hasSurface && VideoDisplayComponent.this.mediaPlayer.isPlaying()) {
                Log.v(VideoDisplayComponent.TAG, "OnWillInterruptContentListener: isPlaying");
                if (VideoDisplayComponent.this.currentSource != null && VideoDisplayComponent.this.currentSource.getDeliveryType() != DeliveryType.HLS) {
                    VideoDisplayComponent.this.mediaPlayer.pause();
                } else {
                    long j = VideoDisplayComponent.this.playheadPositionLong;
                    int i = VideoDisplayComponent.this.playheadPosition;
                    VideoDisplayComponent.this.destroyPlayer();
                    VideoDisplayComponent.this.playheadPositionLong = j;
                    VideoDisplayComponent.this.playheadPosition = i;
                }
            }
            VideoDisplayComponent.this.renderView.setVisibility(4);
            VideoDisplayComponent.this.eventEmitter.emit(EventType.DID_INTERRUPT_CONTENT);
        }
    }

    private class OnSetVolumeListener implements EventListener {
        private OnSetVolumeListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            Log.v(VideoDisplayComponent.TAG, "OnSetVolumeListener: mediaPlayer = " + VideoDisplayComponent.this.mediaPlayer);
            if (!event.properties.containsKey(AbstractEvent.LEFT_VOLUME) || !event.properties.containsKey(AbstractEvent.RIGHT_VOLUME)) {
                Log.e(VideoDisplayComponent.TAG, "SET_VOLUME requires LEFT_VOLUME and RIGHT_VOLUME properties.");
                return;
            }
            float fFloatValue = ((Float) event.properties.get(AbstractEvent.LEFT_VOLUME)).floatValue();
            float fFloatValue2 = ((Float) event.properties.get(AbstractEvent.RIGHT_VOLUME)).floatValue();
            Log.v(VideoDisplayComponent.TAG, "OnSetVolumeListener: leftVolume = " + fFloatValue + " rightVolume = " + fFloatValue2);
            if (fFloatValue < 0.0f || fFloatValue > 1.0f || fFloatValue2 < 0.0f || fFloatValue2 > 1.0f) {
                Log.e(VideoDisplayComponent.TAG, "LEFT_VOLUME and RIGHT_VOLUME must be between 0.0f and 1.0f: " + fFloatValue + ", " + fFloatValue2);
            } else {
                VideoDisplayComponent.this.mediaPlayer.setVolume(fFloatValue, fFloatValue2);
            }
        }
    }

    protected class OnWillChangeVideoListener implements EventListener {
        protected OnWillChangeVideoListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            VideoDisplayComponent.this.playheadPosition = 0;
            VideoDisplayComponent.this.playheadPositionLong = 0L;
        }
    }

    protected void emitVideoSize(int i, int i2) {
        Log.v(TAG, "emitVideoSize: " + i + ", " + i2 + ", " + this.renderView.getWidth() + ", " + this.renderView.getHeight());
        if (i <= 0 || i2 <= 0) {
            return;
        }
        if (i == this.renderView.getVideoWidth() && i2 == this.renderView.getVideoHeight()) {
            return;
        }
        this.renderView.setVideoSize(i, i2);
        HashMap map = new HashMap();
        map.put("width", Integer.valueOf(i));
        map.put("height", Integer.valueOf(i2));
        this.eventEmitter.emit(EventType.VIDEO_SIZE_KNOWN, map);
    }

    public void surfaceCreated(SurfaceHolder surfaceHolder) {
        Log.d(TAG, "surfaceCreated");
        this.hasSurface = true;
    }

    public void surfaceChanged(SurfaceHolder surfaceHolder, int i, int i2, int i3) {
        String str = TAG;
        Log.d(str, "surfaceChanged");
        if (this.mediaPlayer != null && surfaceHolder != null && !isCurrentVideo360Mode()) {
            if (surfaceHolder.getSurface() != null) {
                this.mediaPlayer.setDisplay(surfaceHolder);
            } else {
                String message = ErrorUtil.getMessage(ErrorUtil.INVALID_SURFACE);
                Log.e(str, "surfaceChanged: " + message);
                this.eventEmitter.emit("error", Collections.singletonMap("errorMessage", message));
            }
        }
        this.hasSurface = true;
    }

    public void surfaceDestroyed(SurfaceHolder surfaceHolder) throws IllegalStateException {
        Log.d(TAG, "surfaceDestroyed");
        if (this.mediaPlayer != null) {
            if (Boolean.valueOf(System.getProperty("releaseWhenSurfaceDestroyed")).booleanValue()) {
                destroyPlayer();
            } else if (this.mediaPlayer.isPlaying()) {
                Source source = this.currentSource;
                if (source != null && source.getDeliveryType() != DeliveryType.HLS) {
                    this.mediaPlayer.pause();
                } else {
                    destroyPlayer();
                }
            }
        }
        this.hasSurface = false;
    }

    public void onSurfaceTextureAvailable(SurfaceTexture surfaceTexture, int i, int i2) {
        surfaceCreated(null);
    }

    public void onSurfaceTextureDestroyed(SurfaceTexture surfaceTexture) throws IllegalStateException {
        surfaceDestroyed(null);
    }

    /* renamed from: lambda$new$2$com-brightcove-player-display-VideoDisplayComponent, reason: not valid java name */
    /* synthetic */ void m6215lambda$new$2$combrightcoveplayerdisplayVideoDisplayComponent(MediaPlayer mediaPlayer, int i) {
        HashMap map = new HashMap();
        map.put(AbstractEvent.PERCENT_COMPLETE, Integer.valueOf(i));
        this.eventEmitter.emit(EventType.BUFFERED_UPDATE, map);
    }

    /* renamed from: lambda$new$3$com-brightcove-player-display-VideoDisplayComponent, reason: not valid java name */
    /* synthetic */ void m6216lambda$new$3$combrightcoveplayerdisplayVideoDisplayComponent(MediaPlayer mediaPlayer, int i, int i2) {
        if (i == 0 || i2 == 0) {
            return;
        }
        emitVideoSize(i, i2);
    }

    /* renamed from: lambda$new$4$com-brightcove-player-display-VideoDisplayComponent, reason: not valid java name */
    /* synthetic */ boolean m6217lambda$new$4$combrightcoveplayerdisplayVideoDisplayComponent(MediaPlayer mediaPlayer, int i, int i2) {
        if (i != 1) {
            if (i == 100) {
                return false;
            }
            error(i, i2);
            return false;
        }
        switch (i2) {
            case -1014:
            case -1013:
            case -1012:
                break;
            default:
                error(i, i2);
                break;
        }
        return false;
    }

    private void error(int i, int i2) {
        this.hasErrored = true;
        HashMap map = new HashMap();
        map.put("video", this.currentVideo);
        map.put("source", this.currentSource);
        map.put("errorCode", Integer.valueOf(i));
        map.put(AbstractEvent.ERROR_EXTRA, Integer.valueOf(i2));
        map.put("errorMessage", "MediaPlayer " + ErrorUtil.getMessage("error"));
        this.eventEmitter.emit(EventType.SOURCE_NOT_PLAYABLE, map);
    }

    static /* synthetic */ boolean lambda$new$5(MediaPlayer mediaPlayer, int i, int i2) {
        if (i == 1) {
            Log.i(TAG, "MEDIA_INFO_UNKNOWN");
        } else if (i == 3) {
            Log.i(TAG, "MEDIA_INFO_VIDEO_RENDERING_START");
        } else if (i != 900) {
            switch (i) {
                case 700:
                    Log.i(TAG, "MEDIA_INFO_VIDEO_TRACK_LAGGING");
                    break;
                case TypedValues.TransitionType.TYPE_FROM /* 701 */:
                    Log.i(TAG, "MEDIA_INFO_BUFFERING_START");
                    break;
                case TypedValues.TransitionType.TYPE_TO /* 702 */:
                    Log.i(TAG, "MEDIA_INFO_BUFFERING_END");
                    break;
                case 703:
                    Log.i(TAG, "MEDIA_INFO_NETWORK_BANDWIDTH");
                    break;
                default:
                    switch (i) {
                        case EMERGENCY_VALUE:
                            Log.i(TAG, "MEDIA_INFO_BAD_INTERLEAVING");
                            break;
                        case 801:
                            Log.i(TAG, "MEDIA_INFO_NOT_SEEKABLE");
                            break;
                        case 802:
                            Log.i(TAG, "MEDIA_INFO_METADATA_UPDATE");
                            break;
                        default:
                            Log.i(TAG, "unknown MediaPlayer info: what = " + i);
                            break;
                    }
            }
        } else {
            Log.i(TAG, "MEDIA_INFO_TIMED_TEXT_ERROR");
        }
        return true;
    }

    protected void emitErrorEvent(String str) {
        Log.e(TAG, str);
        HashMap map = new HashMap();
        map.put("errorMessage", str);
        map.put("video", this.currentVideo);
        map.put("source", this.currentSource);
        this.eventEmitter.emit("error", map);
    }

    protected void emitErrorEvent(String str, Exception exc) {
        Log.e(TAG, str, exc);
        HashMap map = new HashMap();
        map.put("video", this.currentVideo);
        map.put("source", this.currentSource);
        map.put("error", exc);
        map.put("errorMessage", str);
        this.eventEmitter.emit("error", map);
    }

    public boolean isCurrentVideo360Mode() {
        Video video = this.currentVideo;
        return (video == null || video.getProjectionFormat() == Video.ProjectionFormat.NORMAL) ? false : true;
    }

    public void setTextInformationFrameListener(TextInformationFrameListener textInformationFrameListener) {
        Log.w(TAG, "TextInformationFrameListener not supported");
    }
}
