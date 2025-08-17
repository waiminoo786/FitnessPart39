package com.brightcove.player.display;

import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.util.Pair;
import android.view.Surface;
import android.view.SurfaceHolder;
import com.brightcove.player.C1216C;
import com.brightcove.player.Constants;
import com.brightcove.player.analytics.Analytics;
import com.brightcove.player.captioning.BrightcoveCaptionFormat;
import com.brightcove.player.config.AllocatorConfig;
import com.brightcove.player.config.LoadControlConfig;
import com.brightcove.player.controller.ExoPlayerSourceSelector;
import com.brightcove.player.controller.NoSourceFoundException;
import com.brightcove.player.dash.BrightcoveDashManifestParser;
import com.brightcove.player.dash.OfflineDashManifestParser;
import com.brightcove.player.display.VideoDisplayComponent;
import com.brightcove.player.drm.BrightcoveDrmSession;
import com.brightcove.player.drm.BrightcoveMediaDrmCallback;
import com.brightcove.player.drm.ExoPlayerDrmSessionManager;
import com.brightcove.player.drm.WidevineMediaDrmCallback;
import com.brightcove.player.edge.BrightcoveTokenAuthorizer;
import com.brightcove.player.edge.Catalog;
import com.brightcove.player.edge.OfflineStoreManager;
import com.brightcove.player.edge.VideoListener;
import com.brightcove.player.event.AbstractEvent;
import com.brightcove.player.event.Default;
import com.brightcove.player.event.Emits;
import com.brightcove.player.event.Event;
import com.brightcove.player.event.EventEmitter;
import com.brightcove.player.event.EventListener;
import com.brightcove.player.event.EventType;
import com.brightcove.player.event.ListensFor;
import com.brightcove.player.event.RegisteringEventEmitter;
import com.brightcove.player.metadata.TextInformationFrameListener;
import com.brightcove.player.model.DeliveryType;
import com.brightcove.player.model.Source;
import com.brightcove.player.model.Video;
import com.brightcove.player.network.ConnectivityMonitor;
import com.brightcove.player.network.HttpRequestConfig;
import com.brightcove.player.network.PlayerBandwidthMeter;
import com.brightcove.player.offline.MultiDataSource;
import com.brightcove.player.render.InclusiveHEVCVideoTrackSelectionOverride;
import com.brightcove.player.render.SelectionOverrideCreator;
import com.brightcove.player.render.TrackSelectionOverrideCreator;
import com.brightcove.player.render.TrackSelectorHelper;
import com.brightcove.player.util.Convert;
import com.brightcove.player.util.EventUtil;
import com.brightcove.player.util.MediaSourceUtil;
import com.brightcove.player.util.NumberUtil;
import com.brightcove.player.util.Objects;
import com.brightcove.player.util.VideoUtil;
import com.brightcove.player.view.RenderView;
import com.google.android.exoplayer2.C2040C;
import com.google.android.exoplayer2.DefaultLoadControl;
import com.google.android.exoplayer2.DefaultRenderersFactory;
import com.google.android.exoplayer2.ExoPlaybackException;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.Format;
import com.google.android.exoplayer2.LoadControl;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.PlaybackException;
import com.google.android.exoplayer2.PlaybackParameters;
import com.google.android.exoplayer2.Player;
import com.google.android.exoplayer2.Timeline;
import com.google.android.exoplayer2.TracksInfo;
import com.google.android.exoplayer2.analytics.AnalyticsListener;
import com.google.android.exoplayer2.audio.SilenceSkippingAudioProcessor;
import com.google.android.exoplayer2.drm.DrmSessionEventListener;
import com.google.android.exoplayer2.drm.FrameworkMediaDrm;
import com.google.android.exoplayer2.metadata.Metadata;
import com.google.android.exoplayer2.metadata.id3.Id3Frame;
import com.google.android.exoplayer2.source.BehindLiveWindowException;
import com.google.android.exoplayer2.source.LoadEventInfo;
import com.google.android.exoplayer2.source.MediaLoadData;
import com.google.android.exoplayer2.source.MediaSource;
import com.google.android.exoplayer2.source.MediaSourceEventListener;
import com.google.android.exoplayer2.source.ProgressiveMediaSource;
import com.google.android.exoplayer2.source.TrackGroup;
import com.google.android.exoplayer2.source.TrackGroupArray;
import com.google.android.exoplayer2.source.dash.DashMediaSource;
import com.google.android.exoplayer2.source.dash.DefaultDashChunkSource;
import com.google.android.exoplayer2.source.dash.manifest.DashManifestParser;
import com.google.android.exoplayer2.source.hls.HlsMediaSource;
import com.google.android.exoplayer2.text.Cue;
import com.google.android.exoplayer2.trackselection.AdaptiveTrackSelection;
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector;
import com.google.android.exoplayer2.trackselection.ExoTrackSelection;
import com.google.android.exoplayer2.trackselection.MappingTrackSelector;
import com.google.android.exoplayer2.upstream.BandwidthMeter;
import com.google.android.exoplayer2.upstream.DataSource;
import com.google.android.exoplayer2.upstream.DefaultAllocator;
import com.google.android.exoplayer2.upstream.DefaultHttpDataSource;
import com.google.android.exoplayer2.upstream.DefaultLoadErrorHandlingPolicy;
import com.google.android.exoplayer2.upstream.HttpDataSource;
import com.google.android.exoplayer2.upstream.LoadErrorHandlingPolicy;
import com.google.android.exoplayer2.upstream.ParsingLoadable;
import com.google.android.exoplayer2.util.Util;
import com.google.android.exoplayer2.video.VideoSize;
import java.io.IOException;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.net.CookieHandler;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import kotlinx.serialization.json.internal.AbstractJsonLexerKt;

@Emits(events = {EventType.ADD_ANALYTICS_BASE_PARAMS, EventType.ANALYTICS_VIDEO_ENGAGEMENT, EventType.AUDIO_TRACKS, EventType.BUFFERING_COMPLETED, EventType.BUFFERING_STARTED, "caption", EventType.CAPTIONS_LANGUAGES, "error", EventType.TOGGLE_CLOSED_CAPTIONS, EventType.SEEK_TO_INCORRECT_TARGET_VALUE, ExoPlayerVideoDisplayComponent.RENDITION_CHANGED})
@ListensFor(events = {EventType.SELECT_AUDIO_TRACK, EventType.SELECT_CLOSED_CAPTION_TRACK, EventType.ON_FRAME_AVAILABLE, EventType.VIDEO_DURATION_CHANGED})
/* loaded from: classes2.dex */
public class ExoPlayerVideoDisplayComponent extends VideoDisplayComponent {
    public static final String BUFFERED_POSITION = "bufferedPosition";
    public static final String EXOPLAYER_FORMAT = "exoplayerFormat";
    private static final String EXOPLAYER_ON = "exoplayer";
    private static final String FEATURE = "feature";
    private static final int INTEGER_UNSET_VALUE = -1;
    public static final String IN_MANIFEST_CC_URI_STR = "brightcove://in-manifest";
    private static final long MINIMUM_DVR_WINDOW_POSITION = TimeUnit.MILLISECONDS.convert(36, TimeUnit.SECONDS);
    private static final long PLAY_EVENT_POLL_INTERVAL = 50;
    public static final String RENDITION_CHANGED = "renditionChanged";
    private static final String TAG = "ExoPlayer2VideoDisplay";
    public static final int TYPE_AUDIO = 1;
    public static final int TYPE_METADATA = 5;
    public static final int TYPE_TEXT = 3;
    public static final int TYPE_VIDEO = 2;
    public static final String UNKNOWN_CC = "unknownCC";
    public static ResourceBundle resourceBundle;
    private final MediaSourceEventListener adaptiveMediaSourceEventListener;
    private boolean allowHlsChunklessPreparation;
    private final AnalyticsListener analyticsListener;
    private boolean applyVideoSelectionOverride;
    private final BandwidthMeter.EventListener bandwidthMeterEventListener;
    private CaptionListener captionListener;
    private InfoListener debugListener;
    private DefaultRenderersFactory defaultRenderersFactory;
    private final DrmSessionEventListener drmEventListener;

    @Deprecated
    private BrightcoveDrmSession drmSessionManager;
    private ExoPlayer exoPlayer;
    private ExoPlayerDrmSessionManager exoPlayerDrmSessionManager;
    private final Player.Listener exoplayerEventListener;
    private boolean hasEmittedAudioTracks;
    private boolean hasEmittedCaptionsLanguages;
    private boolean hasPlaybackStarted;
    private HttpDataSource.Factory httpDataSourceFactory;
    private Id3MetadataListener id3MetadataListener;
    private boolean inErrorState;
    private InternalErrorListener internalErrorListener;
    private boolean isPlaying;
    private boolean isSeekInProgress;
    boolean isSeekable;
    private long liveStreamStartTime;
    private long liveWindowDuration;
    private LoadControlConfig mLoadControlConfig;

    @Deprecated
    private SelectionOverrideCreator mVideoSelectionOverrideCreator;
    private Handler mainHandler;
    private long maxBufferDurationToSwitchDown;
    private long maxPosition;
    private MetadataListener metadataListener;
    private final BrightcoveMetadataOutput metadataRendererListener;
    private long minBufferDurationToSwitchUp;
    private int minBufferMs;
    private long minPosition;
    private int minRebufferMs;
    private int peakBitrate;
    private Timeline.Period periodHolder;
    private final PlayerBandwidthMeter playerBandwidthMeter;
    private final Runnable playerStatePoller;
    private final AtomicBoolean prepared;
    private boolean previousPlayWhenReady;
    private int previousPlaybackState;
    private int previousState;
    private Handler progressHandler;
    private long resumePosition;
    private int resumeWindow;
    private TextInformationFrameListener textInformationFrameListener;
    private final Player.Listener textRendererListener;
    private DefaultTrackSelector trackSelector;
    private TrackSelectorHelper trackSelectorHelper;
    private Map<String, String> videoDisplayProperties;
    private Format videoFormat;
    private TrackSelectionOverrideCreator videoTrackSelectionOverrideCreator;
    private WidevineMediaDrmCallback widevineMediaDrmCallback;
    private Timeline.Window windowHolder;

    public interface CaptionListener {
        void onCues(List<Cue> list);
    }

    @Deprecated
    public interface Id3MetadataListener {
        void onId3Metadata(List<Id3Frame> list);
    }

    public interface InfoListener {
        void onAudioDecoderInitialized(AnalyticsListener.EventTime eventTime, String str, long j);

        void onAudioFormatEnabled(Format format, int i, long j);

        void onBandwidthSample(int i, long j, long j2);

        @Deprecated
        default void onDecoderInitialized(AnalyticsListener.EventTime eventTime, int i, String str, long j) {
        }

        @Deprecated
        default void onDecoderInitialized(String str, long j, long j2) {
        }

        @Deprecated
        void onDroppedFrames(int i, long j);

        void onDroppedFrames(AnalyticsListener.EventTime eventTime, int i, long j);

        void onLoadCompleted(int i, long j, int i2, int i3, Format format, long j2, long j3, long j4, long j5);

        void onLoadStarted(int i, int i2, int i3, Format format, long j, long j2);

        void onVideoDecoderInitialized(AnalyticsListener.EventTime eventTime, String str, long j);

        void onVideoFormatEnabled(Format format, int i, long j);
    }

    public interface InternalErrorListener {
        @Deprecated
        void onAudioTrackUnderrun(int i, long j, long j2);

        void onAudioTrackUnderrun(AnalyticsListener.EventTime eventTime, int i, long j, long j2);

        void onDrmSessionManagerError(Exception exc);

        void onLoadError(int i, IOException iOException);

        void onPlayerError(Exception exc);
    }

    public interface MetadataListener {
        void onMetadata(Metadata metadata);
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface TrackType {
    }

    static {
        try {
            resourceBundle = ResourceBundle.getBundle("BrightcoveExoPlayerMessages");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Deprecated
    public BrightcoveDrmSession getBrightcoveDrmSession() {
        return this.drmSessionManager;
    }

    public ExoPlayerDrmSessionManager getExoPlayerDrmSessionManager() {
        return this.exoPlayerDrmSessionManager;
    }

    public WidevineMediaDrmCallback getWidevineMediaDrmCallback() {
        WidevineMediaDrmCallback widevineMediaDrmCallback = this.widevineMediaDrmCallback;
        return widevineMediaDrmCallback != null ? widevineMediaDrmCallback : WidevineMediaDrmCallback.EMPTY;
    }

    public ExoPlayerVideoDisplayComponent(RenderView renderView, EventEmitter eventEmitter) {
        super(renderView, eventEmitter);
        this.previousState = -1;
        this.minBufferDurationToSwitchUp = 5000L;
        this.maxBufferDurationToSwitchDown = SilenceSkippingAudioProcessor.DEFAULT_PADDING_SILENCE_US;
        this.minBufferMs = DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_MS;
        this.minRebufferMs = 5000;
        this.periodHolder = new Timeline.Period();
        this.windowHolder = new Timeline.Window();
        this.liveStreamStartTime = -1L;
        this.isSeekable = false;
        this.prepared = new AtomicBoolean();
        this.textInformationFrameListener = TextInformationFrameListener.DISABLED;
        this.videoDisplayProperties = new HashMap();
        this.drmEventListener = new DrmSessionEventListener() { // from class: com.brightcove.player.display.ExoPlayerVideoDisplayComponent.1
            @Override // com.google.android.exoplayer2.drm.DrmSessionEventListener
            public void onDrmSessionAcquired(int i, MediaSource.MediaPeriodId mediaPeriodId, int i2) {
                Log.v(ExoPlayerVideoDisplayComponent.TAG, " - onDrmSessionAcquired");
            }

            @Override // com.google.android.exoplayer2.drm.DrmSessionEventListener
            public void onDrmKeysLoaded(int i, MediaSource.MediaPeriodId mediaPeriodId) {
                Log.v(ExoPlayerVideoDisplayComponent.TAG, " - onDrmKeysLoaded");
            }

            @Override // com.google.android.exoplayer2.drm.DrmSessionEventListener
            public void onDrmSessionManagerError(int i, MediaSource.MediaPeriodId mediaPeriodId, Exception exc) {
                ExoPlayerVideoDisplayComponent.this.emitErrorEvent("onDrmSessionManagerError", exc);
                if (ExoPlayerVideoDisplayComponent.this.internalErrorListener != null) {
                    ExoPlayerVideoDisplayComponent.this.internalErrorListener.onDrmSessionManagerError(exc);
                }
            }

            @Override // com.google.android.exoplayer2.drm.DrmSessionEventListener
            public void onDrmKeysRestored(int i, MediaSource.MediaPeriodId mediaPeriodId) {
                Log.v(ExoPlayerVideoDisplayComponent.TAG, " - onDrmKeysRestored");
            }

            @Override // com.google.android.exoplayer2.drm.DrmSessionEventListener
            public void onDrmKeysRemoved(int i, MediaSource.MediaPeriodId mediaPeriodId) {
                Log.v(ExoPlayerVideoDisplayComponent.TAG, " - onDrmKeysRemoved");
            }

            @Override // com.google.android.exoplayer2.drm.DrmSessionEventListener
            public void onDrmSessionReleased(int i, MediaSource.MediaPeriodId mediaPeriodId) {
                Log.v(ExoPlayerVideoDisplayComponent.TAG, " - onDrmSessionReleased");
            }
        };
        this.exoplayerEventListener = new Player.Listener() { // from class: com.brightcove.player.display.ExoPlayerVideoDisplayComponent.2
            @Override // com.google.android.exoplayer2.Player.Listener
            public void onPlaybackParametersChanged(PlaybackParameters playbackParameters) {
            }

            @Override // com.google.android.exoplayer2.Player.Listener
            public void onRepeatModeChanged(int i) {
            }

            @Override // com.google.android.exoplayer2.Player.Listener
            public void onShuffleModeEnabledChanged(boolean z) {
            }

            @Override // com.google.android.exoplayer2.Player.Listener
            public void onTimelineChanged(Timeline timeline, int i) {
                ExoPlayerVideoDisplayComponent.this.emitDurationChanged();
            }

            @Override // com.google.android.exoplayer2.Player.Listener
            public void onTracksInfoChanged(TracksInfo tracksInfo) {
                ExoPlayerVideoDisplayComponent.this.trackSelectorHelper.updateTracksGroupInfos(tracksInfo.getTrackGroupInfos());
                ExoPlayerVideoDisplayComponent.this.maybeApplyVideoSelectionOverride();
            }

            @Override // com.google.android.exoplayer2.Player.Listener
            public void onPlaybackStateChanged(int i) {
                if (ExoPlayerVideoDisplayComponent.this.fromSeekPosition != -1 && i == 3) {
                    ExoPlayerVideoDisplayComponent.this.emitDidSeekTo();
                }
                ExoPlayerVideoDisplayComponent.this.reportPlayerState();
            }

            @Override // com.google.android.exoplayer2.Player.Listener
            public void onPlayerError(PlaybackException playbackException) {
                ExoPlayerVideoDisplayComponent.this.emitErrorEvent("onPlayerError", playbackException);
                ExoPlayerVideoDisplayComponent.this.eventEmitter.emit("error", Collections.singletonMap("error", playbackException));
                ExoPlayerVideoDisplayComponent.this.inErrorState = true;
                if (ExoPlayerVideoDisplayComponent.isBehindLiveWindow((ExoPlaybackException) playbackException)) {
                    ExoPlayerVideoDisplayComponent.this.clearResumePosition();
                    Video currentVideo = ExoPlayerVideoDisplayComponent.this.getCurrentVideo();
                    Source currentSource = ExoPlayerVideoDisplayComponent.this.getCurrentSource();
                    if (currentVideo != null && currentSource != null) {
                        ExoPlayerVideoDisplayComponent.this.initializePlayer(currentVideo, currentSource);
                    }
                } else {
                    ExoPlayerVideoDisplayComponent.this.emitSourceNotPlayable(playbackException);
                }
                if (ExoPlayerVideoDisplayComponent.this.internalErrorListener != null) {
                    ExoPlayerVideoDisplayComponent.this.internalErrorListener.onPlayerError(playbackException);
                }
            }

            @Override // com.google.android.exoplayer2.Player.Listener
            public void onPositionDiscontinuity(Player.PositionInfo positionInfo, Player.PositionInfo positionInfo2, int i) {
                if (ExoPlayerVideoDisplayComponent.this.inErrorState) {
                    ExoPlayerVideoDisplayComponent.this.updateResumePosition();
                }
            }
        };
        this.analyticsListener = new AnalyticsListener() { // from class: com.brightcove.player.display.ExoPlayerVideoDisplayComponent.3
            @Override // com.google.android.exoplayer2.analytics.AnalyticsListener
            public void onAudioDecoderInitialized(AnalyticsListener.EventTime eventTime, String str, long j, long j2) {
                if (ExoPlayerVideoDisplayComponent.this.debugListener != null) {
                    ExoPlayerVideoDisplayComponent.this.debugListener.onAudioDecoderInitialized(eventTime, str, j2);
                    ExoPlayerVideoDisplayComponent.this.debugListener.onDecoderInitialized(eventTime, 0, str, j2);
                }
            }

            @Override // com.google.android.exoplayer2.analytics.AnalyticsListener
            public void onVideoDecoderInitialized(AnalyticsListener.EventTime eventTime, String str, long j, long j2) {
                if (ExoPlayerVideoDisplayComponent.this.debugListener != null) {
                    ExoPlayerVideoDisplayComponent.this.debugListener.onVideoDecoderInitialized(eventTime, str, j2);
                    ExoPlayerVideoDisplayComponent.this.debugListener.onDecoderInitialized(eventTime, 0, str, j2);
                }
            }

            @Override // com.google.android.exoplayer2.analytics.AnalyticsListener
            public void onDroppedVideoFrames(AnalyticsListener.EventTime eventTime, int i, long j) {
                Log.v(ExoPlayerVideoDisplayComponent.TAG, "onDroppedFrames: count: " + i + ", elapsed: " + j);
                if (ExoPlayerVideoDisplayComponent.this.debugListener != null) {
                    ExoPlayerVideoDisplayComponent.this.debugListener.onDroppedFrames(eventTime, i, j);
                    ExoPlayerVideoDisplayComponent.this.debugListener.onDroppedFrames(i, j);
                }
            }

            @Override // com.google.android.exoplayer2.analytics.AnalyticsListener
            public void onVideoSizeChanged(AnalyticsListener.EventTime eventTime, VideoSize videoSize) {
                Log.v(ExoPlayerVideoDisplayComponent.TAG, "onVideoSizeChanged: width: " + videoSize.width + ", height: " + videoSize.height + ", unappliedRotationDegrees = " + videoSize.unappliedRotationDegrees + ", pixelWidthHeightRatio = " + videoSize.pixelWidthHeightRatio + ", render view width = " + ExoPlayerVideoDisplayComponent.this.renderView.getWidth() + ", render view height = " + ExoPlayerVideoDisplayComponent.this.renderView.getHeight());
                if (videoSize.width > 0 && videoSize.height > 0 && (videoSize.width != ExoPlayerVideoDisplayComponent.this.renderView.getVideoWidth() || videoSize.height != ExoPlayerVideoDisplayComponent.this.renderView.getVideoHeight())) {
                    ExoPlayerVideoDisplayComponent.this.renderView.setVideoSize(videoSize.width, videoSize.height);
                    HashMap map = new HashMap();
                    map.put("width", Integer.valueOf(videoSize.width));
                    map.put("height", Integer.valueOf(videoSize.height));
                    ExoPlayerVideoDisplayComponent.this.eventEmitter.emit(EventType.VIDEO_SIZE_KNOWN, map);
                }
                Source currentSource = ExoPlayerVideoDisplayComponent.this.getCurrentSource();
                if (currentSource == null || !currentSource.getDeliveryType().equals(DeliveryType.MP4)) {
                    return;
                }
                ExoPlayerVideoDisplayComponent.this.emitDurationChanged();
            }

            @Override // com.google.android.exoplayer2.analytics.AnalyticsListener
            public void onAudioUnderrun(AnalyticsListener.EventTime eventTime, int i, long j, long j2) {
                Log.e(ExoPlayerVideoDisplayComponent.TAG, "onAudioTrackUnderrun: bufferSize = " + i + ", bufferSizeMs = " + j + ", elapsedSinceLastFeedMs = " + j2);
                if (ExoPlayerVideoDisplayComponent.this.internalErrorListener != null) {
                    ExoPlayerVideoDisplayComponent.this.internalErrorListener.onAudioTrackUnderrun(eventTime, i, j, j2);
                    ExoPlayerVideoDisplayComponent.this.internalErrorListener.onAudioTrackUnderrun(i, j, j2);
                }
            }
        };
        this.textRendererListener = new Player.Listener() { // from class: com.brightcove.player.display.ExoPlayerVideoDisplayComponent.4
            @Override // com.google.android.exoplayer2.Player.Listener
            public void onCues(List<Cue> list) {
                Log.v(ExoPlayerVideoDisplayComponent.TAG, "onCues: " + list);
                int rendererIndex = ExoPlayerVideoDisplayComponent.this.trackSelectorHelper != null ? ExoPlayerVideoDisplayComponent.this.trackSelectorHelper.getRendererIndex(3) : -1;
                boolean z = (rendererIndex == -1 || ExoPlayerVideoDisplayComponent.this.trackSelector == null || ExoPlayerVideoDisplayComponent.this.trackSelector.getParameters().getRendererDisabled(rendererIndex)) ? false : true;
                if (ExoPlayerVideoDisplayComponent.this.captionListener != null && z) {
                    ExoPlayerVideoDisplayComponent.this.captionListener.onCues(list);
                }
                ExoPlayerVideoDisplayComponent.this.maybeEmitAvailableCaptions(true);
                if (list == null || list.isEmpty()) {
                    if (z) {
                        ExoPlayerVideoDisplayComponent.this.eventEmitter.emit("caption", Collections.singletonMap("text", ""));
                        return;
                    }
                    return;
                }
                long currentPosition = ExoPlayerVideoDisplayComponent.this.exoPlayer == null ? 0L : ExoPlayerVideoDisplayComponent.this.exoPlayer.getCurrentPosition();
                for (Cue cue : list) {
                    HashMap map = new HashMap();
                    map.put("text", cue.text.toString());
                    map.put(AbstractEvent.ALIGNMENT, cue.textAlignment);
                    map.put(AbstractEvent.LINE, Float.valueOf(cue.line));
                    map.put(AbstractEvent.LINE_TYPE, Integer.valueOf(cue.lineType));
                    map.put(AbstractEvent.LINE_ANCHOR, Integer.valueOf(cue.lineAnchor));
                    map.put("position", Float.valueOf(cue.position));
                    map.put(AbstractEvent.POSITION_ANCHOR, Integer.valueOf(cue.positionAnchor));
                    map.put(AbstractEvent.SIZE, Float.valueOf(cue.size));
                    map.put(AbstractEvent.PLAYHEAD_POSITION, Integer.valueOf(NumberUtil.safeLongToInt(currentPosition)));
                    map.put(AbstractEvent.PLAYHEAD_POSITION_LONG, Long.valueOf(currentPosition));
                    ExoPlayerVideoDisplayComponent.this.eventEmitter.emit("caption", map);
                }
            }
        };
        this.metadataRendererListener = new BrightcoveMetadataOutput(this);
        BandwidthMeter.EventListener eventListener = new BandwidthMeter.EventListener() { // from class: com.brightcove.player.display.ExoPlayerVideoDisplayComponent.5
            @Override // com.google.android.exoplayer2.upstream.BandwidthMeter.EventListener
            public void onBandwidthSample(int i, long j, long j2) {
                Log.v(ExoPlayerVideoDisplayComponent.TAG, "onBandwidthSample: elapsedMs: " + i + ", bytes: " + j + ", bitrateEstimate: " + j2);
                if (ExoPlayerVideoDisplayComponent.this.debugListener != null) {
                    ExoPlayerVideoDisplayComponent.this.debugListener.onBandwidthSample(i, j, j2);
                }
            }
        };
        this.bandwidthMeterEventListener = eventListener;
        this.adaptiveMediaSourceEventListener = new MediaSourceEventListener() { // from class: com.brightcove.player.display.ExoPlayerVideoDisplayComponent.6
            @Override // com.google.android.exoplayer2.source.MediaSourceEventListener
            public void onLoadStarted(int i, MediaSource.MediaPeriodId mediaPeriodId, LoadEventInfo loadEventInfo, MediaLoadData mediaLoadData) {
                Format format = mediaLoadData.trackFormat;
                int i2 = mediaLoadData.trackType;
                int i3 = mediaLoadData.dataType;
                int i4 = mediaLoadData.trackSelectionReason;
                long j = mediaLoadData.mediaStartTimeMs;
                long j2 = mediaLoadData.mediaEndTimeMs;
                Log.v(ExoPlayerVideoDisplayComponent.TAG, "onLoadStarted: sourceId: " + i2 + ", type: " + i3 + ", trigger: " + i4 + ", bitrate: " + (format == null ? AbstractJsonLexerKt.NULL : Integer.toString(format.bitrate)) + ", mediaStartTimeMs: " + j + ", mediaEndTimeMs: " + j2);
                if (ExoPlayerVideoDisplayComponent.this.debugListener != null) {
                    ExoPlayerVideoDisplayComponent.this.debugListener.onLoadStarted(i2, i3, i4, format, j, j2);
                }
            }

            @Override // com.google.android.exoplayer2.source.MediaSourceEventListener
            public void onLoadCompleted(int i, MediaSource.MediaPeriodId mediaPeriodId, LoadEventInfo loadEventInfo, MediaLoadData mediaLoadData) {
                long j;
                long j2;
                int i2;
                Format format = mediaLoadData.trackFormat;
                int i3 = mediaLoadData.trackType;
                int i4 = mediaLoadData.dataType;
                int i5 = mediaLoadData.trackSelectionReason;
                long j3 = mediaLoadData.mediaStartTimeMs;
                long j4 = mediaLoadData.mediaEndTimeMs;
                long j5 = loadEventInfo.bytesLoaded;
                long j6 = loadEventInfo.elapsedRealtimeMs;
                long j7 = loadEventInfo.loadDurationMs;
                Log.v(ExoPlayerVideoDisplayComponent.TAG, "onLoadCompleted: sourceId: " + i3 + ", bytesLoaded: " + j5 + ", type: " + i4 + ", bitrate: " + (format == null ? AbstractJsonLexerKt.NULL : Integer.toString(format.bitrate)) + ", startTime: " + j3 + ", endTime: " + j4);
                if (ExoPlayerVideoDisplayComponent.this.debugListener != null) {
                    j = j7;
                    j2 = j5;
                    i2 = i4;
                    ExoPlayerVideoDisplayComponent.this.debugListener.onLoadCompleted(i3, j5, i4, i5, format, j3, j4, j6, j);
                } else {
                    j = j7;
                    j2 = j5;
                    i2 = i4;
                }
                if (i2 != 1 || ExoPlayerVideoDisplayComponent.this.exoPlayer == null) {
                    return;
                }
                HashMap map = new HashMap();
                map.put(ExoPlayerVideoDisplayComponent.BUFFERED_POSITION, Long.valueOf(ExoPlayerVideoDisplayComponent.this.exoPlayer.getBufferedPosition()));
                map.put(AbstractEvent.PERCENT_COMPLETE, Integer.valueOf(ExoPlayerVideoDisplayComponent.this.exoPlayer.getBufferedPercentage()));
                ExoPlayerVideoDisplayComponent.this.eventEmitter.emit(EventType.BUFFERED_UPDATE, map);
                if (j < 1000) {
                    j = 1000;
                }
                HashMap map2 = new HashMap();
                map2.put(AbstractEvent.FORWARD_BUFFER_SECONDS, Long.valueOf(ExoPlayerVideoDisplayComponent.this.exoPlayer.getBufferedPosition() / 1000));
                map2.put(AbstractEvent.MEASURED_BPS, Long.valueOf((j2 * 8) / (j / 1000)));
                map2.put(AbstractEvent.MEDIA_BYTES_TRANSFERRED, Long.valueOf(ExoPlayerVideoDisplayComponent.this.playerBandwidthMeter.getTotalBytesTransferred()));
                ExoPlayerVideoDisplayComponent.this.eventEmitter.emit(EventType.ANALYTICS_VIDEO_ENGAGEMENT, map2);
            }

            @Override // com.google.android.exoplayer2.source.MediaSourceEventListener
            public void onLoadCanceled(int i, MediaSource.MediaPeriodId mediaPeriodId, LoadEventInfo loadEventInfo, MediaLoadData mediaLoadData) {
                Log.v(ExoPlayerVideoDisplayComponent.TAG, "onLoadCanceled: trackType: " + mediaLoadData.trackType + ", bytesLoaded: " + loadEventInfo.bytesLoaded);
            }

            @Override // com.google.android.exoplayer2.source.MediaSourceEventListener
            public void onLoadError(int i, MediaSource.MediaPeriodId mediaPeriodId, LoadEventInfo loadEventInfo, MediaLoadData mediaLoadData, IOException iOException, boolean z) {
                int i2 = mediaLoadData.trackType;
                Log.e(ExoPlayerVideoDisplayComponent.TAG, "onLoadError track type:" + i2, iOException);
                ExoPlayerVideoDisplayComponent.this.emitErrorEvent("onLoadError: sourceId: " + i2, iOException);
                if (ExoPlayerVideoDisplayComponent.this.internalErrorListener != null) {
                    ExoPlayerVideoDisplayComponent.this.internalErrorListener.onLoadError(i2, iOException);
                }
                ExoPlayerVideoDisplayComponent.this.reportPlayerState();
            }

            @Override // com.google.android.exoplayer2.source.MediaSourceEventListener
            public void onUpstreamDiscarded(int i, MediaSource.MediaPeriodId mediaPeriodId, MediaLoadData mediaLoadData) {
                Log.v(ExoPlayerVideoDisplayComponent.TAG, "onUpstreamDiscarded: sourceId: " + i + ", mediaStartTimeMs: " + mediaLoadData.mediaStartTimeMs + ", mediaEndTimeMs: " + mediaLoadData.mediaEndTimeMs);
            }

            @Override // com.google.android.exoplayer2.source.MediaSourceEventListener
            public void onDownstreamFormatChanged(int i, MediaSource.MediaPeriodId mediaPeriodId, MediaLoadData mediaLoadData) {
                Format format = mediaLoadData.trackFormat;
                int i2 = mediaLoadData.trackType;
                int i3 = mediaLoadData.trackSelectionReason;
                long j = mediaLoadData.mediaStartTimeMs;
                Log.v(ExoPlayerVideoDisplayComponent.TAG, "onDownstreamFormatChanged: sourceId: " + i2 + ", bitrate: " + (format == null ? AbstractJsonLexerKt.NULL : Integer.toString(format.bitrate)) + ", trigger: " + i3 + ", mediaTimeMs: " + j);
                HashMap map = new HashMap();
                map.put("video", ExoPlayerVideoDisplayComponent.this.getCurrentVideo());
                map.put("source", ExoPlayerVideoDisplayComponent.this.getCurrentSource());
                map.put(ExoPlayerVideoDisplayComponent.EXOPLAYER_FORMAT, format);
                ExoPlayerVideoDisplayComponent.this.eventEmitter.emit(ExoPlayerVideoDisplayComponent.RENDITION_CHANGED, map);
                HashMap map2 = new HashMap();
                map2.put(AbstractEvent.RENDITION_URL, Convert.toString(format == null ? "" : MediaSourceUtil.findRenditionUrl(ExoPlayerVideoDisplayComponent.this.exoPlayer == null ? null : ExoPlayerVideoDisplayComponent.this.exoPlayer.getCurrentManifest(), i2, format)));
                map2.put(AbstractEvent.RENDITION_INDICATED_BPS, Integer.valueOf(format == null ? 0 : format.bitrate));
                map2.put(AbstractEvent.RENDITION_MIME_TYPE, format != null ? format.containerMimeType : "");
                map2.put(AbstractEvent.RENDITION_HEIGHT, Integer.valueOf(format == null ? 0 : format.height));
                map2.put(AbstractEvent.RENDITION_WIDTH, Integer.valueOf(format != null ? format.width : 0));
                map2.put(AbstractEvent.MEDIA_BYTES_TRANSFERRED, Long.valueOf(ExoPlayerVideoDisplayComponent.this.playerBandwidthMeter.getTotalBytesTransferred()));
                ExoPlayerVideoDisplayComponent.this.eventEmitter.emit(EventType.ANALYTICS_VIDEO_ENGAGEMENT, map2);
                if (ExoPlayerVideoDisplayComponent.this.debugListener == null) {
                    return;
                }
                if (i2 == 2) {
                    ExoPlayerVideoDisplayComponent.this.videoFormat = format;
                    ExoPlayerVideoDisplayComponent.this.debugListener.onVideoFormatEnabled(format, i3, j);
                } else if (i2 == 1) {
                    ExoPlayerVideoDisplayComponent.this.debugListener.onAudioFormatEnabled(format, i3, j);
                }
            }
        };
        this.playerStatePoller = new Runnable() { // from class: com.brightcove.player.display.ExoPlayerVideoDisplayComponent.7
            /* JADX WARN: Removed duplicated region for block: B:21:0x0140  */
            @Override // java.lang.Runnable
            /*
                Code decompiled incorrectly, please refer to instructions dump.
                To view partially-correct code enable 'Show inconsistent code' option in preferences
            */
            public void run() {
                /*
                    Method dump skipped, instructions count: 341
                    To view this dump change 'Code comments level' option to 'DEBUG'
                */
                throw new UnsupportedOperationException("Method not decompiled: com.brightcove.player.display.ExoPlayerVideoDisplayComponent.RunnableC12647.run():void");
            }
        };
        this.mVideoSelectionOverrideCreator = SelectionOverrideCreator.EMPTY;
        this.videoTrackSelectionOverrideCreator = InclusiveHEVCVideoTrackSelectionOverride.create(this.context);
        this.mLoadControlConfig = new LoadControlConfig.Builder().build();
        this.eventEmitter = RegisteringEventEmitter.build(super.getEventEmitter(), getClass());
        eventEmitter.mo198on(EventType.DID_SET_ANALYTICS_BASE_PARAMS, new EventListener() { // from class: com.brightcove.player.display.ExoPlayerVideoDisplayComponent$$ExternalSyntheticLambda0
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m171xe568fa59(event);
            }
        });
        addListener(EventType.SELECT_AUDIO_TRACK, new OnSelectAudioTrackListener());
        addListener(EventType.SELECT_CLOSED_CAPTION_TRACK, new OnSelectClosedCaptionTrackListener());
        this.mainHandler = new Handler();
        if (CookieHandler.getDefault() == null) {
            CookieHandler.setDefault(new CookieManager(null, CookiePolicy.ACCEPT_ALL));
        }
        PlayerBandwidthMeter playerBandwidthMeter = new PlayerBandwidthMeter(this.context, this.mainHandler, eventListener);
        this.playerBandwidthMeter = playerBandwidthMeter;
        this.httpDataSourceFactory = new DefaultHttpDataSource.Factory().setUserAgent(C1216C.HTTP_USER_AGENT).setTransferListener(playerBandwidthMeter);
        this.allowHlsChunklessPreparation = true;
    }

    /* renamed from: lambda$new$0$com-brightcove-player-display-ExoPlayerVideoDisplayComponent */
    /* synthetic */ void m171xe568fa59(Event event) {
        String str = (String) ((Map) event.properties.get(Analytics.Fields.BASE_PARAMS)).get(FEATURE);
        if (str == null || !str.equals(EXOPLAYER_ON)) {
            emitAddAnalyticsBaseParams();
        }
    }

    public DefaultTrackSelector getTrackSelector() {
        return this.trackSelector;
    }

    public TrackSelectorHelper getTrackSelectorHelper() {
        return this.trackSelectorHelper;
    }

    public void setTrackSelector(DefaultTrackSelector defaultTrackSelector) {
        this.trackSelector = defaultTrackSelector;
    }

    public DefaultRenderersFactory getDefaultRenderersFactory() {
        return this.defaultRenderersFactory;
    }

    public void setDefaultRenderersFactory(DefaultRenderersFactory defaultRenderersFactory) {
        this.defaultRenderersFactory = defaultRenderersFactory;
    }

    private void emitAddAnalyticsBaseParams() {
        HashMap map = new HashMap();
        map.put(FEATURE, EXOPLAYER_ON);
        HashMap map2 = new HashMap();
        map2.put(Analytics.Fields.BASE_PARAMS, map);
        this.eventEmitter.emit(EventType.ADD_ANALYTICS_BASE_PARAMS, map2);
    }

    @Override // com.brightcove.player.display.VideoDisplayComponent
    protected void initializeListeners() {
        addListener("play", new ExoPlayerOnPlayListener());
        addListener(EventType.SEEK_TO, new ExoPlayerOnSeekListener());
        addListener("pause", new ExoPlayerOnPauseListener());
        addListener(EventType.SET_SOURCE, new ExoPlayerOnSetSourceListener());
        addListener("stop", new ExoPlayerOnStopListener());
        addListener(EventType.PREBUFFER_NEXT_VIDEO, new ExoPlayerOnPrebufferNextVideoListener());
        addListener(EventType.COMPLETED, new ExoPlayerOnCompletedListener());
        addListener(EventType.WILL_INTERRUPT_CONTENT, new ExoPlayerOnWillInterruptContentListener());
        addListener(EventType.WILL_RESUME_CONTENT, new ExoPlayerOnWillResumeContentListener());
        addListener(EventType.SET_VOLUME, new ExoPlayerOnSetVolumeListener());
        addListener(EventType.WILL_CHANGE_VIDEO, new VideoDisplayComponent.OnWillChangeVideoListener());
        addListener(EventType.ON_FRAME_AVAILABLE, new OnFrameAvailableListener());
        addListener(EventType.DID_SEEK_TO, new EventListener() { // from class: com.brightcove.player.display.ExoPlayerVideoDisplayComponent$$ExternalSyntheticLambda1
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m169xf55c2f29(event);
            }
        });
        addListener(EventType.DID_SET_VIDEO, new EventListener() { // from class: com.brightcove.player.display.ExoPlayerVideoDisplayComponent$$ExternalSyntheticLambda2
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m170x899a9ec8(event);
            }
        });
    }

    /* renamed from: lambda$initializeListeners$1$com-brightcove-player-display-ExoPlayerVideoDisplayComponent */
    /* synthetic */ void m169xf55c2f29(Event event) {
        this.isSeekInProgress = false;
    }

    /* renamed from: lambda$initializeListeners$2$com-brightcove-player-display-ExoPlayerVideoDisplayComponent */
    /* synthetic */ void m170x899a9ec8(Event event) {
        this.isSeekInProgress = false;
    }

    @Override // com.brightcove.player.display.VideoDisplayComponent
    protected void startUpdater() {
        stopUpdater();
        this.progressHandler.post(this.playerStatePoller);
    }

    @Override // com.brightcove.player.display.VideoDisplayComponent
    protected void stopUpdater() {
        if (this.progressHandler != null) {
            Log.v(TAG, "stopUpdater: " + this.progressHandler);
            this.progressHandler.removeCallbacks(this.playerStatePoller);
        }
    }

    @Override // com.brightcove.player.display.VideoDisplayComponent
    public MediaPlayer getMediaPlayer() {
        throw new UnsupportedOperationException();
    }

    @Override // com.brightcove.player.display.VideoDisplayComponent
    public boolean hasDvr() {
        return isLive() && this.exoPlayer.isCurrentMediaItemSeekable() && this.isSeekable;
    }

    @Override // com.brightcove.player.display.VideoDisplayComponent
    public boolean isLive() {
        ExoPlayer exoPlayer = this.exoPlayer;
        return exoPlayer != null && exoPlayer.isCurrentMediaItemLive();
    }

    @Override // com.brightcove.player.display.VideoDisplayComponent
    public boolean isInLiveEdge() {
        return isLive() && getRelativeLivePlayheadPosition(this.playheadPositionLong) - getLiveEdgeLong() > -1000;
    }

    @Override // com.brightcove.player.display.VideoDisplayComponent
    public long getPlayerCurrentPosition() {
        ExoPlayer exoPlayer = this.exoPlayer;
        if (exoPlayer == null) {
            return -9223372036854775807L;
        }
        long currentPosition = exoPlayer.getCurrentPosition();
        return isLive() ? getRelativeLivePlayheadPosition(currentPosition) : currentPosition;
    }

    @Override // com.brightcove.player.display.VideoDisplayComponent
    @Deprecated
    public int getLiveEdge() {
        updateLiveWindowRange();
        return NumberUtil.safeLongToInt(this.maxPosition);
    }

    public ExoPlayer getExoPlayer() {
        return this.exoPlayer;
    }

    @Override // com.brightcove.player.display.VideoDisplayComponent
    public long getLiveEdgeLong() {
        updateLiveWindowRange();
        return this.maxPosition;
    }

    public int getPlayerState() {
        ExoPlayer exoPlayer = this.exoPlayer;
        if (exoPlayer != null) {
            return exoPlayer.getPlaybackState();
        }
        return -1;
    }

    public void setDebugListener(InfoListener infoListener) {
        this.debugListener = infoListener;
    }

    public void setCaptionListener(CaptionListener captionListener) {
        this.captionListener = captionListener;
    }

    public void setMetadataListener(MetadataListener metadataListener) {
        this.metadataListener = metadataListener;
    }

    MetadataListener getMetadataListener() {
        return this.metadataListener;
    }

    Id3MetadataListener getId3MetadataListener() {
        return this.id3MetadataListener;
    }

    public void setAllowHlsChunklessPreparation(boolean z) {
        this.allowHlsChunklessPreparation = z;
    }

    public boolean getAllowHlsChunklessPreparation() {
        return this.allowHlsChunklessPreparation;
    }

    @Deprecated
    public void setMetadataListener(Id3MetadataListener id3MetadataListener) {
        this.id3MetadataListener = id3MetadataListener;
    }

    public void setInternalErrorListener(InternalErrorListener internalErrorListener) {
        this.internalErrorListener = internalErrorListener;
    }

    @Override // com.brightcove.player.display.VideoDisplayComponent
    public void setTextInformationFrameListener(TextInformationFrameListener textInformationFrameListener) {
        this.textInformationFrameListener = (TextInformationFrameListener) Objects.requireNonNull(textInformationFrameListener, "TextInformationFrameListener cannot be null");
    }

    TextInformationFrameListener getTextInformationFrameListener() {
        return this.textInformationFrameListener;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void createPlayer(Video video, Source source) {
        Log.v(TAG, "createPlayer: " + Source.getSourceUrl(source));
        if (!VideoUtil.isManifestTtlValid(video)) {
            attemptToRefreshVideo(video);
            return;
        }
        getRenderView().setProjectionFormat(video.getProjectionFormat());
        if (this.resumePosition < 1) {
            this.playerBandwidthMeter.resetTotalBytesTransferred();
        }
        clearResumePosition();
        initializePlayer(video, source);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initializePlayer(Video video, Source source) {
        Log.v(TAG, "initializePlayer: " + Source.getSourceUrl(source));
        boolean z = this.exoPlayer == null;
        if (!VideoUtil.isManifestTtlValid(video)) {
            attemptToRefreshVideo(video);
            return;
        }
        if (z) {
            AdaptiveTrackSelection.Factory factory = new AdaptiveTrackSelection.Factory();
            if (this.trackSelector == null) {
                this.trackSelector = new OfflineTrackSelector(factory);
            }
            updateTrackSelectorPeakBitrate();
            this.exoPlayer = createExoPlayer(video, source);
            this.trackSelectorHelper = new TrackSelectorHelper(this.exoPlayer, this.trackSelector);
            this.videoFormat = null;
            reportPlayerState();
            this.playheadPosition = 0;
            this.playheadPositionLong = 0L;
            this.minPosition = -1L;
            this.maxPosition = -1L;
            this.liveWindowDuration = -1L;
            this.hasPlaybackStarted = false;
            this.hasEmittedCaptionsLanguages = false;
            this.hasEmittedAudioTracks = false;
            this.applyVideoSelectionOverride = true;
            stopUpdater();
            this.progressHandler = new Handler(Looper.getMainLooper());
            this.exoPlayer.addListener(this.exoplayerEventListener);
            this.exoPlayer.addAnalyticsListener(this.analyticsListener);
            this.exoPlayer.addListener(this.metadataRendererListener);
            this.exoPlayer.addListener(this.textRendererListener);
        }
        this.inErrorState = false;
        MediaSource mediaSource = getMediaSource();
        int i = this.resumeWindow;
        boolean z2 = i != -1;
        if (z2) {
            seekTo(i, this.resumePosition);
        }
        if (isCurrentVideo360Mode()) {
            this.prepared.set(false);
        } else {
            preparePlayer(mediaSource, !z2);
        }
    }

    @Override // com.brightcove.player.display.VideoDisplayComponent
    protected void openVideo(Video video, Source source) {
        Log.v(TAG, "openVideo: Source: " + Source.getSourceUrl(source));
        destroyPlayer();
        if (source != null && source.getProperties().containsKey("multiSession")) {
            video.getProperties().put("multiSession", source.getProperties().get("multiSession"));
        }
        if (!VideoUtil.isManifestTtlValid(video)) {
            attemptToRefreshVideo(video);
        } else {
            createPlayer(video, source);
        }
    }

    private void attemptToRefreshVideo(final Video video) {
        VideoListener videoListener = new VideoListener() { // from class: com.brightcove.player.display.ExoPlayerVideoDisplayComponent.8
            @Override // com.brightcove.player.edge.VideoListener
            public void onVideo(Video video2) {
                try {
                    video.getProperties().put(Video.Fields.MANIFEST_TIMESTAMP, Long.valueOf(System.currentTimeMillis()));
                    video.getSourceCollections().clear();
                    video.getSourceCollections().putAll(video2.getSourceCollections());
                    if (video.getProperties().containsKey(Video.Fields.PREFERRED_DELIVERY_TYPE)) {
                        Video video3 = video;
                        VideoUtil.filterSourcesOnDeliveryType(video3, (DeliveryType) video3.getProperties().get(Video.Fields.PREFERRED_DELIVERY_TYPE));
                    }
                    Source sourceSelectSource = new ExoPlayerSourceSelector().selectSource(video);
                    ExoPlayerVideoDisplayComponent.this.setVideoSource(video, sourceSelectSource);
                    ExoPlayerVideoDisplayComponent.this.createPlayer(video, sourceSelectSource);
                } catch (NoSourceFoundException unused) {
                    Log.e(ExoPlayerVideoDisplayComponent.TAG, "No source was found to play.");
                    HashMap map = new HashMap();
                    map.put("errorMessage", "No source was found to play.");
                    ExoPlayerVideoDisplayComponent.this.eventEmitter.emit("error", map);
                }
            }
        };
        Catalog catalog = Catalog.getInstance();
        HttpRequestConfig httpRequestConfig = HttpRequestConfig.getInstance();
        if (catalog == null) {
            Log.e(TAG, Constants.NULL_CATALOG_ERROR);
            HashMap map = new HashMap();
            map.put("errorMessage", Constants.NULL_CATALOG_ERROR);
            if (httpRequestConfig.equals(HttpRequestConfig.empty())) {
                Log.i(TAG, Constants.EMPTY_HTTPREQUESTCONFIG);
                map.put(AbstractEvent.ERROR_EXTRA, Constants.EMPTY_HTTPREQUESTCONFIG);
            }
            this.eventEmitter.emit("error", map);
            return;
        }
        if (!TextUtils.isEmpty(getCurrentVideo().getId())) {
            catalog.findVideoByID(getCurrentVideo().getId(), httpRequestConfig, videoListener);
            return;
        }
        if (!TextUtils.isEmpty(getCurrentVideo().getReferenceId())) {
            catalog.findVideoByReferenceID(getCurrentVideo().getReferenceId(), httpRequestConfig, videoListener);
            return;
        }
        HashMap map2 = new HashMap();
        Log.e(TAG, Constants.VIDEO_ID_OR_REFERENCE_ID_REQUIRED);
        map2.put("errorMessage", Constants.VIDEO_ID_OR_REFERENCE_ID_REQUIRED);
        this.eventEmitter.emit("error", map2);
    }

    @Override // com.brightcove.player.display.VideoDisplayComponent
    protected void destroyPlayer() {
        Log.v(TAG, "destroyPlayer: exoPlayer = " + this.exoPlayer);
        if (this.exoPlayer != null) {
            stopUpdater();
            this.playheadPosition = NumberUtil.safeLongToInt(this.exoPlayer.getCurrentPosition());
            this.playheadPositionLong = this.exoPlayer.getCurrentPosition();
            updateResumePosition();
            this.renderView.release();
            this.exoPlayer.release();
            this.exoPlayer = null;
            this.trackSelectorHelper = null;
            this.drmSessionManager = null;
            this.exoPlayerDrmSessionManager = null;
            this.fromSeekPosition = -1L;
            this.liveStreamStartTime = -1L;
            this.prepared.set(false);
        }
    }

    private class OnFrameAvailableListener implements EventListener {
        private OnFrameAvailableListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            if (ExoPlayerVideoDisplayComponent.this.prepared.get()) {
                return;
            }
            ExoPlayerVideoDisplayComponent exoPlayerVideoDisplayComponent = ExoPlayerVideoDisplayComponent.this;
            exoPlayerVideoDisplayComponent.preparePlayer(exoPlayerVideoDisplayComponent.getMediaSource(), true);
        }
    }

    private class ExoPlayerOnPlayListener implements EventListener {
        private ExoPlayerOnPlayListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            int integerProperty;
            final long longProperty;
            Log.v(ExoPlayerVideoDisplayComponent.TAG, "ExoPlayerOnPlayListener:");
            ExoPlayerVideoDisplayComponent.this.hasPlaybackStarted = false;
            if (ExoPlayerVideoDisplayComponent.this.getCurrentSource() == null) {
                Log.e(ExoPlayerVideoDisplayComponent.TAG, "Source has not been set yet.");
                return;
            }
            if (event.properties.containsKey(AbstractEvent.PLAYHEAD_POSITION_LONG) || event.properties.containsKey(AbstractEvent.PLAYHEAD_POSITION)) {
                if (event.properties.containsKey(AbstractEvent.PLAYHEAD_POSITION_LONG)) {
                    longProperty = event.getLongProperty(AbstractEvent.PLAYHEAD_POSITION_LONG);
                } else {
                    integerProperty = event.getIntegerProperty(AbstractEvent.PLAYHEAD_POSITION);
                    longProperty = integerProperty;
                }
            } else {
                Log.v(ExoPlayerVideoDisplayComponent.TAG, "ExoPlayerOnPlayListener: playheadPosition = " + ExoPlayerVideoDisplayComponent.this.playheadPositionLong);
                if (ExoPlayerVideoDisplayComponent.this.playheadPositionLong > 0) {
                    longProperty = ExoPlayerVideoDisplayComponent.this.playheadPositionLong;
                } else {
                    integerProperty = ExoPlayerVideoDisplayComponent.this.playheadPosition;
                    longProperty = integerProperty;
                }
            }
            if (ExoPlayerVideoDisplayComponent.this.exoPlayer == null) {
                ExoPlayerVideoDisplayComponent.this.eventEmitter.once(EventType.DID_SET_SOURCE, new EventListener() { // from class: com.brightcove.player.display.ExoPlayerVideoDisplayComponent.ExoPlayerOnPlayListener.1
                    @Override // com.brightcove.player.event.EventListener
                    @Default
                    public void processEvent(Event event2) {
                        if (ExoPlayerVideoDisplayComponent.this.exoPlayer != null) {
                            ExoPlayerVideoDisplayComponent.this.play(longProperty);
                        }
                    }
                });
                ExoPlayerVideoDisplayComponent.this.openCurrentVideoSource();
            } else {
                ExoPlayerVideoDisplayComponent.this.play(longProperty);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    class ExoPlayerOnSeekListener implements EventListener {
        private ExoPlayerOnSeekListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            long integerProperty;
            Log.v(ExoPlayerVideoDisplayComponent.TAG, "ExoPlayerOnSeekListener");
            if (event.properties.containsKey(AbstractEvent.SEEK_POSITION_LONG) || event.properties.containsKey(AbstractEvent.SEEK_POSITION)) {
                if (event.properties.containsKey(AbstractEvent.SEEK_POSITION_LONG)) {
                    integerProperty = event.getLongProperty(AbstractEvent.SEEK_POSITION_LONG);
                } else {
                    integerProperty = event.getIntegerProperty(AbstractEvent.SEEK_POSITION);
                }
                boolean z = true;
                ExoPlayerVideoDisplayComponent.this.isSeekInProgress = integerProperty != -1 && (event.getProperty("video") instanceof Video);
                if (ExoPlayerVideoDisplayComponent.this.exoPlayer == null || (!ExoPlayerVideoDisplayComponent.this.isLive() ? ExoPlayerVideoDisplayComponent.this.getDuration() == -1 : ExoPlayerVideoDisplayComponent.this.maxPosition == -1)) {
                    z = false;
                }
                if (z) {
                    if (integerProperty != -1) {
                        ExoPlayerVideoDisplayComponent.this.seekTo(integerProperty);
                        return;
                    } else {
                        Log.e(ExoPlayerVideoDisplayComponent.TAG, "Invalid seek position: " + integerProperty);
                        return;
                    }
                }
                ExoPlayerVideoDisplayComponent.this.eventEmitter.once(EventType.DID_SET_SOURCE, new C12691(integerProperty));
                if (ExoPlayerVideoDisplayComponent.this.getCurrentVideo() != null) {
                    ExoPlayerVideoDisplayComponent.this.openCurrentVideoSource();
                    return;
                }
                return;
            }
            Log.e(ExoPlayerVideoDisplayComponent.TAG, "Seek event must pass the seekPositionLong property.");
        }

        /* renamed from: com.brightcove.player.display.ExoPlayerVideoDisplayComponent$ExoPlayerOnSeekListener$1 */
        class C12691 implements EventListener {
            final /* synthetic */ long val$position;

            C12691(long j) {
                this.val$position = j;
            }

            @Override // com.brightcove.player.event.EventListener
            @Default
            public void processEvent(Event event) {
                if (ExoPlayerVideoDisplayComponent.this.exoPlayer != null) {
                    if (ExoPlayerVideoDisplayComponent.this.getDuration() == -1) {
                        EventEmitter eventEmitter = ExoPlayerVideoDisplayComponent.this.eventEmitter;
                        final long j = this.val$position;
                        eventEmitter.once(EventType.VIDEO_DURATION_CHANGED, new EventListener() { // from class: com.brightcove.player.display.ExoPlayerVideoDisplayComponent$ExoPlayerOnSeekListener$1$$ExternalSyntheticLambda0
                            @Override // com.brightcove.player.event.EventListener
                            public final void processEvent(Event event2) {
                                this.f$0.m172x5f081be5(j, event2);
                            }
                        });
                        return;
                    }
                    ExoPlayerVideoDisplayComponent.this.seekTo(this.val$position);
                }
            }

            /* renamed from: lambda$processEvent$0$com-brightcove-player-display-ExoPlayerVideoDisplayComponent$ExoPlayerOnSeekListener$1 */
            /* synthetic */ void m172x5f081be5(long j, Event event) {
                ExoPlayerVideoDisplayComponent.this.seekTo(j);
            }
        }
    }

    private class ExoPlayerOnPauseListener implements EventListener {
        private ExoPlayerOnPauseListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            Log.v(ExoPlayerVideoDisplayComponent.TAG, "ExoPlayerOnPauseListener");
            if (ExoPlayerVideoDisplayComponent.this.exoPlayer != null) {
                ExoPlayerVideoDisplayComponent.this.pause();
            }
        }
    }

    private class ExoPlayerOnSetSourceListener implements EventListener {
        private ExoPlayerOnSetSourceListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            Log.v(ExoPlayerVideoDisplayComponent.TAG, "ExoPlayerOnSetSourceListener");
            ExoPlayerVideoDisplayComponent.this.destroyPlayer();
            Source source = (Source) event.properties.get("source");
            ExoPlayerVideoDisplayComponent.this.setVideoSource((Video) event.properties.get("video"), source);
            if (source == null || source.getUrl() == null) {
                return;
            }
            ExoPlayerVideoDisplayComponent.this.openCurrentVideoSource();
        }
    }

    private class ExoPlayerOnStopListener implements EventListener {
        private ExoPlayerOnStopListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            Log.v(ExoPlayerVideoDisplayComponent.TAG, "ExoPlayerOnStopListener:");
            if (ExoPlayerVideoDisplayComponent.this.exoPlayer != null) {
                HashMap map = new HashMap();
                map.put(AbstractEvent.PLAYHEAD_POSITION, Integer.valueOf(NumberUtil.safeLongToInt(ExoPlayerVideoDisplayComponent.this.exoPlayer.getCurrentPosition())));
                map.put(AbstractEvent.PLAYHEAD_POSITION_LONG, Long.valueOf(ExoPlayerVideoDisplayComponent.this.exoPlayer.getCurrentPosition()));
                map.put("video", ExoPlayerVideoDisplayComponent.this.getCurrentVideo());
                ExoPlayerVideoDisplayComponent.this.eventEmitter.emit(EventType.DID_STOP, map);
            }
            ExoPlayerVideoDisplayComponent.this.destroyPlayer();
        }
    }

    private class ExoPlayerOnPrebufferNextVideoListener implements EventListener {
        private ExoPlayerOnPrebufferNextVideoListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            Log.v(ExoPlayerVideoDisplayComponent.TAG, "ExoPlayerOnPrebufferNextVideoListener:");
            ExoPlayerVideoDisplayComponent.this.nextVideo = (Video) event.properties.get("video");
            ExoPlayerVideoDisplayComponent.this.nextSource = (Source) event.properties.get("source");
        }
    }

    private class ExoPlayerOnCompletedListener implements EventListener {
        private ExoPlayerOnCompletedListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            Log.v(ExoPlayerVideoDisplayComponent.TAG, "ExoPlayerOnCompletedListener:");
            if (ExoPlayerVideoDisplayComponent.this.exoPlayer != null) {
                ExoPlayerVideoDisplayComponent.this.playheadPosition = 0;
                ExoPlayerVideoDisplayComponent.this.playheadPositionLong = 0L;
                ExoPlayerVideoDisplayComponent.this.seekTo(0L);
                ExoPlayerVideoDisplayComponent.this.pause();
            }
            if (ExoPlayerVideoDisplayComponent.this.nextSource != null) {
                final UUID uuidRandomUUID = UUID.randomUUID();
                ExoPlayerVideoDisplayComponent.this.eventEmitter.once(EventType.WILL_CHANGE_VIDEO, new EventListener() { // from class: com.brightcove.player.display.ExoPlayerVideoDisplayComponent.ExoPlayerOnCompletedListener.1
                    @Override // com.brightcove.player.event.EventListener
                    @Default
                    public void processEvent(Event event2) {
                        Log.v(ExoPlayerVideoDisplayComponent.TAG, "ExoPlayerOnCompletedListener: WILL_CHANGE_VIDEO");
                        if (uuidRandomUUID.equals(event2.properties.get("uuid"))) {
                            ExoPlayerVideoDisplayComponent.this.destroyPlayer();
                            Log.v(ExoPlayerVideoDisplayComponent.TAG, "ExoPlayerOnCompletedListener: currentSource = " + ExoPlayerVideoDisplayComponent.this.getCurrentSource() + ", nextSource = " + ExoPlayerVideoDisplayComponent.this.nextSource);
                            ExoPlayerVideoDisplayComponent.this.setVideoSource(ExoPlayerVideoDisplayComponent.this.nextVideo, ExoPlayerVideoDisplayComponent.this.nextSource);
                            ExoPlayerVideoDisplayComponent.this.nextVideo = null;
                            ExoPlayerVideoDisplayComponent.this.nextSource = null;
                            ExoPlayerVideoDisplayComponent.this.eventEmitter.once(EventType.DID_SET_SOURCE, new EventListener() { // from class: com.brightcove.player.display.ExoPlayerVideoDisplayComponent.ExoPlayerOnCompletedListener.1.1
                                @Override // com.brightcove.player.event.EventListener
                                @Default
                                public void processEvent(Event event3) {
                                    HashMap map = new HashMap();
                                    map.put("video", ExoPlayerVideoDisplayComponent.this.getCurrentVideo());
                                    ExoPlayerVideoDisplayComponent.this.eventEmitter.emit("play", map);
                                }
                            });
                            ExoPlayerVideoDisplayComponent.this.openCurrentVideoSource();
                        }
                    }
                });
                HashMap map = new HashMap();
                map.put(AbstractEvent.CURRENT_VIDEO, ExoPlayerVideoDisplayComponent.this.getCurrentVideo());
                map.put(AbstractEvent.NEXT_VIDEO, ExoPlayerVideoDisplayComponent.this.nextVideo);
                map.put("uuid", uuidRandomUUID);
                ExoPlayerVideoDisplayComponent.this.eventEmitter.emit(EventType.WILL_CHANGE_VIDEO, map);
            }
        }
    }

    private class ExoPlayerOnWillInterruptContentListener implements EventListener {
        private ExoPlayerOnWillInterruptContentListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            Log.v(ExoPlayerVideoDisplayComponent.TAG, "ExoPlayerOnWillInterruptContentListener: hasSurface = " + ExoPlayerVideoDisplayComponent.this.hasSurface + ", playheadPosition = " + ExoPlayerVideoDisplayComponent.this.playheadPositionLong);
            if (ExoPlayerVideoDisplayComponent.this.exoPlayer != null) {
                ExoPlayerVideoDisplayComponent.this.exoPlayer.removeListener(ExoPlayerVideoDisplayComponent.this.exoplayerEventListener);
                ExoPlayerVideoDisplayComponent.this.exoPlayer.setPlayWhenReady(false);
                ExoPlayerVideoDisplayComponent.this.isPlaying = false;
                ExoPlayerVideoDisplayComponent.this.stopUpdater();
            }
            if (ExoPlayerVideoDisplayComponent.this.renderView != null) {
                ExoPlayerVideoDisplayComponent.this.renderView.setVisibility(4);
            }
            ExoPlayerVideoDisplayComponent.this.eventEmitter.emit(EventType.DID_INTERRUPT_CONTENT);
        }
    }

    private class ExoPlayerOnWillResumeContentListener implements EventListener {
        private ExoPlayerOnWillResumeContentListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            Log.v(ExoPlayerVideoDisplayComponent.TAG, "ExoPlayerOnWillResumeContentListener:");
            if (ExoPlayerVideoDisplayComponent.this.renderView != null) {
                ExoPlayerVideoDisplayComponent.this.renderView.setVisibility(0);
            }
            Event event2 = (Event) event.properties.get(AbstractEvent.ORIGINAL_EVENT);
            if (event2 != null) {
                ExoPlayerVideoDisplayComponent.this.eventEmitter.emit(event2.getType(), event2.properties);
            }
            ExoPlayerVideoDisplayComponent.this.eventEmitter.emit(EventType.DID_RESUME_CONTENT);
        }
    }

    private class ExoPlayerOnSetVolumeListener implements EventListener {
        private ExoPlayerOnSetVolumeListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            Log.v(ExoPlayerVideoDisplayComponent.TAG, "ExoPlayerOnSetVolumeListener:");
            float fFloatValue = ((Float) event.properties.get("volume")).floatValue();
            if (fFloatValue < 0.0f || fFloatValue > 1.0f) {
                Log.e(ExoPlayerVideoDisplayComponent.TAG, "The volume setting is out of the legal range. (0.0f-1.0f)");
            }
            ExoPlayerVideoDisplayComponent.this.exoPlayer.setVolume(fFloatValue);
        }
    }

    private class OnSelectAudioTrackListener implements EventListener {
        private OnSelectAudioTrackListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            String str = (String) event.properties.get(AbstractEvent.SELECTED_TRACK);
            Video currentVideo = ExoPlayerVideoDisplayComponent.this.getCurrentVideo();
            if (currentVideo != null) {
                currentVideo.getProperties().put(Video.Fields.SELECTED_AUDIO_LABEL, str);
            }
            Log.d(ExoPlayerVideoDisplayComponent.TAG, "OnSelectAudioListener: track: " + str);
            if (ExoPlayerVideoDisplayComponent.this.trackSelectorHelper != null) {
                ExoPlayerVideoDisplayComponent.this.trackSelectorHelper.selectAudio(str);
            }
        }
    }

    private class OnSelectClosedCaptionTrackListener implements EventListener {
        private OnSelectClosedCaptionTrackListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            Object obj = event.properties.get(AbstractEvent.CAPTION_FORMAT);
            Object obj2 = event.properties.get(AbstractEvent.CAPTION_URI);
            Video currentVideo = ExoPlayerVideoDisplayComponent.this.getCurrentVideo();
            if ((obj instanceof BrightcoveCaptionFormat) && (obj2 instanceof Uri) && ExoPlayerVideoDisplayComponent.this.trackSelectorHelper != null) {
                BrightcoveCaptionFormat brightcoveCaptionFormat = (BrightcoveCaptionFormat) obj;
                if (obj2.toString().startsWith(ExoPlayerVideoDisplayComponent.IN_MANIFEST_CC_URI_STR) || obj2.toString().equals(Uri.EMPTY.toString())) {
                    ExoPlayerVideoDisplayComponent.this.trackSelectorHelper.enableTrack(3);
                    ExoPlayerVideoDisplayComponent.this.trackSelectorHelper.selectCaption(brightcoveCaptionFormat);
                } else {
                    ExoPlayerVideoDisplayComponent.this.trackSelectorHelper.disableTrack(3);
                }
                if (currentVideo != null) {
                    String lowerCase = brightcoveCaptionFormat.language().toLowerCase();
                    currentVideo.getProperties().put(Video.Fields.SELECTED_TEXT_LOCALE, lowerCase);
                    currentVideo.getProperties().put(Video.Fields.SELECTED_TEXT_LABEL, ExoPlayerVideoDisplayComponent.buildLanguageLabelFromLanguageCode(currentVideo, brightcoveCaptionFormat, lowerCase));
                    Log.d(ExoPlayerVideoDisplayComponent.TAG, "OnSelectClosedCaptionTrackListener: language: " + currentVideo.getProperties().get(Video.Fields.SELECTED_TEXT_LOCALE));
                    Log.d(ExoPlayerVideoDisplayComponent.TAG, "OnSelectClosedCaptionTrackListener: label: " + currentVideo.getProperties().get(Video.Fields.SELECTED_TEXT_LABEL));
                }
            }
        }
    }

    private static String buildLanguageString(Format format) {
        return (TextUtils.isEmpty(format.language) || C2040C.LANGUAGE_UNDETERMINED.equals(format.language)) ? "" : format.language;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String buildLanguageLabelFromLanguageCode(Video video, BrightcoveCaptionFormat brightcoveCaptionFormat, String str) {
        Map map = (Map) video.getProperties().get(Video.Fields.TEXT_LANGUAGES);
        if (!TextUtils.isEmpty(brightcoveCaptionFormat.label()) && !brightcoveCaptionFormat.label().equals(brightcoveCaptionFormat.language())) {
            return brightcoveCaptionFormat.label();
        }
        if (map != null && map.containsKey(str)) {
            return (String) map.get(str);
        }
        if (Util.SDK_INT >= 21) {
            return Locale.forLanguageTag(str).getDisplayLanguage();
        }
        return new Locale(str).getDisplayLanguage();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public MediaSource getMediaSource() {
        MediaSource mediaSourceCreateMediaSource;
        Log.v(TAG, "getMediaSource");
        Source currentSourceOrFail = getCurrentSourceOrFail();
        Video currentVideoOrFail = getCurrentVideoOrFail();
        DeliveryType deliveryType = currentSourceOrFail.getDeliveryType();
        HttpDataSource.Factory dataSourceFactory = getDataSourceFactory();
        Map<String, String> map = (Map) currentVideoOrFail.getProperties().get("headers");
        if (map != null && !map.isEmpty()) {
            dataSourceFactory.setDefaultRequestProperties(map);
        }
        DataSource.Factory factoryBuildDataSourceFactory = buildDataSourceFactory(dataSourceFactory, true);
        int i = C12669.$SwitchMap$com$brightcove$player$model$DeliveryType[deliveryType.ordinal()];
        if (i == 1) {
            ParsingLoadable.Parser brightcoveDashManifestParser = new BrightcoveDashManifestParser();
            if (currentSourceOrFail.isLocal()) {
                brightcoveDashManifestParser = new OfflineDashManifestParser((DashManifestParser) brightcoveDashManifestParser, this.context);
            }
            DashMediaSource.Factory fallbackTargetLiveOffsetMs = new DashMediaSource.Factory(new DefaultDashChunkSource.Factory(factoryBuildDataSourceFactory), buildDataSourceFactory(dataSourceFactory, false)).setManifestParser(brightcoveDashManifestParser).setLoadErrorHandlingPolicy((LoadErrorHandlingPolicy) new DefaultLoadErrorHandlingPolicy()).setFallbackTargetLiveOffsetMs(30000L);
            ExoPlayerDrmSessionManager exoPlayerDrmSessionManager = this.exoPlayerDrmSessionManager;
            if (exoPlayerDrmSessionManager != null) {
                fallbackTargetLiveOffsetMs.setDrmSessionManagerProvider(exoPlayerDrmSessionManager.getDrmSessionManagerProvider());
            }
            mediaSourceCreateMediaSource = fallbackTargetLiveOffsetMs.createMediaSource(MediaItem.fromUri(Uri.parse(currentSourceOrFail.getUrl())));
            mediaSourceCreateMediaSource.addDrmEventListener(this.mainHandler, this.drmEventListener);
        } else if (i == 2) {
            HlsMediaSource.Factory factory = new HlsMediaSource.Factory(factoryBuildDataSourceFactory);
            ExoPlayerDrmSessionManager exoPlayerDrmSessionManager2 = this.exoPlayerDrmSessionManager;
            if (exoPlayerDrmSessionManager2 != null) {
                factory.setDrmSessionManagerProvider(exoPlayerDrmSessionManager2.getDrmSessionManagerProvider());
            }
            if (currentSourceOrFail.getProperties().containsKey(Source.Fields.ENCRYPTION)) {
                new BrightcoveTokenAuthorizer().configure(currentVideoOrFail, HttpRequestConfig.getInstance().getBrightcoveAuthorizationToken());
            }
            if (!this.allowHlsChunklessPreparation) {
                factory.setAllowChunklessPreparation(false);
            }
            mediaSourceCreateMediaSource = factory.createMediaSource(MediaItem.fromUri(Uri.parse(currentSourceOrFail.getUrl())));
            mediaSourceCreateMediaSource.addDrmEventListener(this.mainHandler, this.drmEventListener);
        } else if (i == 3) {
            ProgressiveMediaSource.Factory factory2 = new ProgressiveMediaSource.Factory(factoryBuildDataSourceFactory);
            ExoPlayerDrmSessionManager exoPlayerDrmSessionManager3 = this.exoPlayerDrmSessionManager;
            if (exoPlayerDrmSessionManager3 != null) {
                factory2.setDrmSessionManagerProvider(exoPlayerDrmSessionManager3.getDrmSessionManagerProvider());
            }
            mediaSourceCreateMediaSource = factory2.createMediaSource(MediaItem.fromUri(Uri.parse(currentSourceOrFail.getUrl())));
            mediaSourceCreateMediaSource.addDrmEventListener(this.mainHandler, this.drmEventListener);
        } else {
            throw new IllegalStateException("Unsupported type: " + deliveryType);
        }
        mediaSourceCreateMediaSource.addEventListener(this.mainHandler, this.adaptiveMediaSourceEventListener);
        return mediaSourceCreateMediaSource;
    }

    /* renamed from: com.brightcove.player.display.ExoPlayerVideoDisplayComponent$9 */
    static /* synthetic */ class C12669 {
        static final /* synthetic */ int[] $SwitchMap$com$brightcove$player$model$DeliveryType;

        static {
            int[] iArr = new int[DeliveryType.values().length];
            $SwitchMap$com$brightcove$player$model$DeliveryType = iArr;
            try {
                iArr[DeliveryType.DASH.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$brightcove$player$model$DeliveryType[DeliveryType.HLS.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$brightcove$player$model$DeliveryType[DeliveryType.MP4.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void preparePlayer(MediaSource mediaSource, boolean z) {
        List list;
        if (mediaSource != null) {
            pushSurface();
            this.exoPlayer.setMediaSource(mediaSource, z);
            this.exoPlayer.prepare();
            this.prepared.set(true);
            Source currentSource = getCurrentSource();
            Video currentVideo = getCurrentVideo();
            if ((currentSource != null && currentSource.isLocal()) && currentVideo != null && (list = (List) currentVideo.getProperties().get(Video.Fields.CAPTION_SOURCES)) != null) {
                list.clear();
            }
            EventUtil.emit(this.eventEmitter, EventType.DID_SET_SOURCE, getCurrentVideo(), getCurrentSource());
        }
    }

    private void pushSurface() {
        Surface surface = this.hasSurface ? this.renderView.getSurface() : null;
        Log.v(TAG, "pushSurface: surface = " + surface);
        this.exoPlayer.setVideoSurface(surface);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reportPlayerState() {
        ExoPlayer exoPlayer = this.exoPlayer;
        if (exoPlayer == null) {
            return;
        }
        boolean playWhenReady = exoPlayer.getPlayWhenReady();
        int playerState = getPlayerState();
        if (this.previousPlayWhenReady != playWhenReady || this.previousPlaybackState != playerState) {
            if (playerState == 1) {
                this.previousState = playerState;
            } else if (playerState == 2) {
                this.previousState = playerState;
                HashMap map = new HashMap();
                map.put("video", getCurrentVideo());
                this.eventEmitter.emit(EventType.BUFFERING_STARTED, map);
            } else if (playerState == 3) {
                this.playheadPosition = NumberUtil.safeLongToInt(this.exoPlayer.getCurrentPosition());
                this.playheadPositionLong = this.exoPlayer.getCurrentPosition();
                int i = this.previousState;
                if (i == 3 && !playWhenReady) {
                    pause();
                } else if (i == 3) {
                    play(this.playheadPositionLong);
                } else if (i == 2) {
                    HashMap map2 = new HashMap();
                    map2.put("video", getCurrentVideo());
                    this.eventEmitter.emit(EventType.BUFFERING_COMPLETED, map2);
                }
                maybeEmitAvailableCaptions(true);
                maybeEmitAvailableAudioTracks();
                maybeApplyVideoSelectionOverride();
                this.previousState = playerState;
            } else if (playerState == 4) {
                if (playWhenReady) {
                    HashMap map3 = new HashMap();
                    map3.put(AbstractEvent.PLAYHEAD_POSITION, Integer.valueOf(NumberUtil.safeLongToInt(this.exoPlayer.getCurrentPosition())));
                    map3.put(AbstractEvent.PLAYHEAD_POSITION_LONG, Long.valueOf(this.exoPlayer.getCurrentPosition()));
                    map3.put("video", getCurrentVideo());
                    map3.put("duration", Long.valueOf(getDuration()));
                    map3.put("durationLong", Long.valueOf(getDuration()));
                    this.eventEmitter.emit(EventType.COMPLETED, map3);
                }
                this.previousState = playerState;
            }
        }
        this.previousPlayWhenReady = playWhenReady;
        this.previousPlaybackState = playerState;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void play(long j) {
        ExoPlayer exoPlayer = this.exoPlayer;
        if (exoPlayer != null) {
            exoPlayer.addListener(this.exoplayerEventListener);
        }
        if (this.fromSeekPosition != -1) {
            Log.v(TAG, "play: fromSeekPosition = " + this.fromSeekPosition);
        } else if (j >= 0 && Math.abs(j - this.playheadPositionLong) > 1000) {
            seekTo(j);
        }
        if (isLive() && !this.isPlaying && this.exoPlayer.getCurrentPosition() < 0) {
            emitDurationChanged();
            seekTo(getLiveEdgeLong());
        }
        this.exoPlayer.setPlayWhenReady(true);
        this.isPlaying = true;
        startUpdater();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void pause() {
        this.exoPlayer.removeListener(this.exoplayerEventListener);
        this.exoPlayer.setPlayWhenReady(false);
        this.isPlaying = false;
        stopUpdater();
        HashMap map = new HashMap();
        map.put(AbstractEvent.PLAYHEAD_POSITION, Integer.valueOf(NumberUtil.safeLongToInt(this.exoPlayer.getCurrentPosition())));
        map.put(AbstractEvent.PLAYHEAD_POSITION_LONG, Long.valueOf(this.exoPlayer.getCurrentPosition()));
        map.put("video", getCurrentVideo());
        this.eventEmitter.emit(EventType.DID_PAUSE, map);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void seekTo(long j) {
        if (j < 0 || (!isLive() && j > getDuration())) {
            Log.v(TAG, "Position cannot be negative nor bigger than the video duration when seeking");
            this.eventEmitter.emit(EventType.SEEK_TO_INCORRECT_TARGET_VALUE);
            return;
        }
        this.fromSeekPosition = this.playheadPositionLong;
        this.seekPosition = j;
        if (this.isSeekInProgress && this.fromSeekPosition == this.seekPosition) {
            emitDidSeekTo();
            return;
        }
        if (j > 0 && isLive()) {
            long j2 = this.maxPosition;
            if (j > j2) {
                j = j2;
            }
            j = getRealLivePlayheadPosition(j);
        }
        ExoPlayer exoPlayer = this.exoPlayer;
        if (exoPlayer != null) {
            exoPlayer.seekTo(j);
            this.seekPosition = j;
            emitDidSeekTo();
        }
    }

    private void seekTo(int i, long j) {
        if (j < 0 || (!isLive() && j > getDuration())) {
            Log.v(TAG, "Position cannot be negative nor bigger than the video duration when seeking");
            this.eventEmitter.emit(EventType.SEEK_TO_INCORRECT_TARGET_VALUE);
        } else {
            this.exoPlayer.seekTo(i, j);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void emitDidSeekTo() {
        HashMap map = new HashMap();
        map.put("video", getCurrentVideo());
        map.put("source", getCurrentSource());
        map.put(AbstractEvent.PLAYHEAD_POSITION, Integer.valueOf(NumberUtil.safeLongToInt(this.exoPlayer.getCurrentPosition())));
        map.put(AbstractEvent.PLAYHEAD_POSITION_LONG, Long.valueOf(this.exoPlayer.getCurrentPosition()));
        map.put(AbstractEvent.SEEK_POSITION, Long.valueOf(this.seekPosition));
        map.put(AbstractEvent.SEEK_POSITION_LONG, Long.valueOf(this.seekPosition));
        map.put(AbstractEvent.FROM_SEEK_POSITION, Long.valueOf(this.fromSeekPosition));
        map.put(AbstractEvent.FROM_SEEK_POSITION_LONG, Long.valueOf(this.fromSeekPosition));
        this.eventEmitter.emit(EventType.DID_SEEK_TO, map);
        this.fromSeekPosition = -1L;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public long getDuration() {
        ExoPlayer exoPlayer;
        if (isLive() || (exoPlayer = this.exoPlayer) == null) {
            return -1L;
        }
        long duration = exoPlayer.getDuration();
        long j = duration >= 0 ? duration : -1L;
        return j < 0 ? this.maxPosition : j;
    }

    public Looper getPlaybackLooper() {
        return this.exoPlayer.getPlaybackLooper();
    }

    public Handler getMainHandler() {
        return this.mainHandler;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void emitDurationChanged() {
        ExoPlayer exoPlayer = this.exoPlayer;
        if (exoPlayer == null || exoPlayer.getDuration() == -9223372036854775807L) {
            return;
        }
        HashMap map = new HashMap();
        map.put("video", getCurrentVideo());
        map.put("source", getCurrentSource());
        map.put("duration", Long.valueOf(getDuration()));
        map.put("durationLong", Long.valueOf(getDuration()));
        long currentPosition = this.exoPlayer.getCurrentPosition();
        if (isLive()) {
            currentPosition = getRelativeLivePlayheadPosition(currentPosition);
        }
        map.put(AbstractEvent.PLAYHEAD_POSITION, Integer.valueOf(NumberUtil.safeLongToInt(currentPosition)));
        map.put(AbstractEvent.PLAYHEAD_POSITION_LONG, Long.valueOf(currentPosition));
        if (isLive()) {
            updateLiveWindowRange();
            map.put(AbstractEvent.MIN_POSITION, Integer.valueOf(NumberUtil.safeLongToInt(this.minPosition)));
            map.put(AbstractEvent.MIN_POSITION_LONG, Long.valueOf(this.minPosition));
            map.put(AbstractEvent.MAX_POSITION, Integer.valueOf(NumberUtil.safeLongToInt(this.maxPosition)));
            map.put(AbstractEvent.MAX_POSITION_LONG, Long.valueOf(this.maxPosition));
            map.put(AbstractEvent.LIVE_WINDOW_DURATION, Integer.valueOf(NumberUtil.safeLongToInt(this.liveWindowDuration)));
            map.put(AbstractEvent.LIVE_WINDOW_DURATION_LONG, Long.valueOf(this.liveWindowDuration));
        }
        this.eventEmitter.emit(EventType.VIDEO_DURATION_CHANGED, map);
    }

    private void updateLiveWindowRange() {
        ExoPlayer exoPlayer = this.exoPlayer;
        Timeline currentTimeline = exoPlayer == null ? null : exoPlayer.getCurrentTimeline();
        if (!isLive() || currentTimeline == null || currentTimeline.isEmpty()) {
            return;
        }
        currentTimeline.getWindow(this.exoPlayer.getCurrentMediaItemIndex(), this.windowHolder);
        currentTimeline.getPeriod(this.exoPlayer.getCurrentPeriodIndex(), this.periodHolder);
        long defaultPositionMs = this.windowHolder.getDefaultPositionMs();
        if (this.liveStreamStartTime == -1) {
            this.liveStreamStartTime = this.windowHolder.windowStartTimeMs > 0 ? this.windowHolder.windowStartTimeMs : 0L;
        }
        this.liveWindowDuration = this.windowHolder.getDurationMs();
        long liveElapseTime = getLiveElapseTime();
        this.minPosition = liveElapseTime;
        this.maxPosition = defaultPositionMs != -9223372036854775807L ? defaultPositionMs + liveElapseTime : 0L;
        this.isSeekable = defaultPositionMs > MINIMUM_DVR_WINDOW_POSITION;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void emitSourceNotPlayable(Exception exc) {
        HashMap map = new HashMap();
        map.put("video", getCurrentVideo());
        map.put("source", getCurrentSource());
        map.put("error", exc);
        map.put("errorMessage", exc.getLocalizedMessage());
        this.eventEmitter.emit(EventType.SOURCE_NOT_PLAYABLE, map);
    }

    private void maybeEmitAvailableAudioTracks() {
        if (this.hasEmittedAudioTracks || this.trackSelectorHelper == null) {
            return;
        }
        HashMap map = new HashMap();
        if (this.trackSelectorHelper.getAvailableFormatList(1).isEmpty()) {
            return;
        }
        Source currentSource = getCurrentSource();
        ArrayList arrayList = new ArrayList(this.trackSelectorHelper.getAudioTracksIndexMap(this.context, currentSource == null ? DeliveryType.UNKNOWN : currentSource.getDeliveryType(), currentSource != null && currentSource.isLocal()).values());
        if (new HashSet(arrayList).size() < arrayList.size()) {
            map.put(AbstractEvent.TRACKS, new ArrayList(new LinkedHashSet(arrayList)));
        } else {
            map.put(AbstractEvent.TRACKS, arrayList);
        }
        String selectedAudioLanguage = this.trackSelectorHelper.getSelectedAudioLanguage();
        if (selectedAudioLanguage != null) {
            map.put(AbstractEvent.SELECTED_TRACK, selectedAudioLanguage);
        }
        this.eventEmitter.emit(EventType.AUDIO_TRACKS, map);
        this.hasEmittedAudioTracks = true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void maybeApplyVideoSelectionOverride() {
        if (!this.applyVideoSelectionOverride || this.trackSelectorHelper == null) {
            return;
        }
        if (this.mVideoSelectionOverrideCreator != SelectionOverrideCreator.EMPTY) {
            this.trackSelectorHelper.applySelectionOverride(2, this.mVideoSelectionOverrideCreator);
        } else {
            this.trackSelectorHelper.applyTrackSelectionOverrides(2, this.videoTrackSelectionOverrideCreator);
        }
        this.applyVideoSelectionOverride = false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void maybeEmitAvailableCaptions(boolean z) {
        Pair pairCreate;
        if (this.hasEmittedCaptionsLanguages || this.trackSelectorHelper == null) {
            return;
        }
        HashMap map = new HashMap();
        List<Format> availableFormatList = this.trackSelectorHelper.getAvailableFormatList(3);
        if (availableFormatList.isEmpty()) {
            return;
        }
        Video currentVideoOrFail = getCurrentVideoOrFail();
        Source currentSource = getCurrentSource();
        if (currentSource != null && currentSource.isLocal()) {
            availableFormatList = this.trackSelectorHelper.findOfflineFormatList(this.context, availableFormatList);
        }
        List arrayList = (List) currentVideoOrFail.getProperties().get(Video.Fields.CAPTION_SOURCES);
        if (arrayList == null) {
            arrayList = new ArrayList();
            currentVideoOrFail.getProperties().put(Video.Fields.CAPTION_SOURCES, arrayList);
        }
        ArrayList arrayList2 = new ArrayList();
        Uri uri = Uri.parse(IN_MANIFEST_CC_URI_STR);
        for (Format format : availableFormatList) {
            String strBuildLanguageString = buildLanguageString(format);
            String str = format.sampleMimeType;
            if (TextUtils.isEmpty(strBuildLanguageString)) {
                if (TextUtils.isEmpty(str) || !(str.contains("608") || str.contains("708"))) {
                    pairCreate = null;
                } else if (z) {
                    strBuildLanguageString = resourceBundle.getString(UNKNOWN_CC);
                    pairCreate = Pair.create(Uri.EMPTY, BrightcoveCaptionFormat.createCaptionFormat(str, resourceBundle.getString(UNKNOWN_CC)));
                } else {
                    this.trackSelectorHelper.enableTrack(3);
                    pairCreate = null;
                }
            } else {
                this.trackSelectorHelper.disableTrack(3);
                pairCreate = Pair.create(uri, BrightcoveCaptionFormat.createCaptionFormat(str, strBuildLanguageString));
            }
            Pair<Uri, BrightcoveCaptionFormat> pairFindMatchingLanguageIgnoreMimeType = pairCreate == null ? null : BrightcoveCaptionFormat.findMatchingLanguageIgnoreMimeType(arrayList, (BrightcoveCaptionFormat) pairCreate.second);
            if ((pairFindMatchingLanguageIgnoreMimeType != null ? (BrightcoveCaptionFormat) pairFindMatchingLanguageIgnoreMimeType.second : null) == null) {
                if (pairCreate != null) {
                    arrayList.add(pairCreate);
                }
                if (!TextUtils.isEmpty(strBuildLanguageString)) {
                    arrayList2.add(strBuildLanguageString);
                }
            }
        }
        if (!arrayList2.isEmpty()) {
            map.put(AbstractEvent.LANGUAGES, arrayList2);
            this.eventEmitter.emit(EventType.CAPTIONS_LANGUAGES, map);
            this.hasEmittedCaptionsLanguages = true;
        } else {
            if (arrayList.isEmpty()) {
                return;
            }
            this.hasEmittedCaptionsLanguages = true;
        }
    }

    public Format getVideoFormat() {
        return this.videoFormat;
    }

    public int getPeakBitrate() {
        return this.peakBitrate;
    }

    public void setPeakBitrate(int i) {
        this.peakBitrate = i;
        updateTrackSelectorPeakBitrate();
    }

    @Deprecated
    public void setVideoSelectionOverrideCreator(SelectionOverrideCreator selectionOverrideCreator) {
        Objects.requireNonNull(selectionOverrideCreator, "SelectionOverrideCreator cannot be null");
        this.mVideoSelectionOverrideCreator = selectionOverrideCreator;
    }

    public void setVideoTrackSelectionOverrideCreator(TrackSelectionOverrideCreator trackSelectionOverrideCreator) {
        Objects.requireNonNull(trackSelectionOverrideCreator, "TrackSelectionOverrideCreator cannot be null");
        this.mVideoSelectionOverrideCreator = SelectionOverrideCreator.EMPTY;
        this.videoTrackSelectionOverrideCreator = trackSelectionOverrideCreator;
    }

    private void updateTrackSelectorPeakBitrate() {
        int i = this.peakBitrate;
        if (i <= 0) {
            i = Integer.MAX_VALUE;
        }
        DefaultTrackSelector trackSelector = getTrackSelector();
        if (trackSelector != null) {
            trackSelector.setParameters(trackSelector.buildUponParameters().setMaxVideoBitrate(i).build());
            this.applyVideoSelectionOverride = true;
            maybeApplyVideoSelectionOverride();
        }
    }

    public BandwidthMeter getBandwidthMeter() {
        return this.playerBandwidthMeter.getDelegate();
    }

    public void setBandwidthMeter(BandwidthMeter bandwidthMeter) {
        this.playerBandwidthMeter.setDelegate(bandwidthMeter);
    }

    public HttpDataSource.Factory getDataSourceFactory() {
        return this.httpDataSourceFactory;
    }

    public void setDataSourceFactory(HttpDataSource.Factory factory) {
        this.httpDataSourceFactory = (HttpDataSource.Factory) Objects.requireNonNull(factory, "HttpDataSource.Factory must not be null");
    }

    @Deprecated
    public long getMinBufferDurationToSwitchUp() {
        return this.minBufferDurationToSwitchUp;
    }

    @Deprecated
    public void setMinBufferDurationToSwitchUp(long j) {
        this.minBufferDurationToSwitchUp = j;
    }

    @Deprecated
    public long getMaxBufferDurationToSwitchDown() {
        return this.maxBufferDurationToSwitchDown;
    }

    @Deprecated
    public void setMaxBufferDurationToSwitchDown(long j) {
        this.maxBufferDurationToSwitchDown = j;
    }

    @Deprecated
    public int getMinBufferMs() {
        return this.minBufferMs;
    }

    @Deprecated
    public void setMinBufferMs(int i) {
        this.minBufferMs = i;
    }

    @Deprecated
    public int getMinRebufferMs() {
        return this.minRebufferMs;
    }

    @Deprecated
    public void setMinRebufferMs(int i) {
        this.minRebufferMs = i;
    }

    public LoadControlConfig getLoadControlConfig() {
        return this.mLoadControlConfig;
    }

    public void setLoadControlConfig(LoadControlConfig loadControlConfig) {
        this.mLoadControlConfig = loadControlConfig;
    }

    private LoadControl createLoadControl() {
        AllocatorConfig allocatorConfig = this.mLoadControlConfig.getAllocatorConfig();
        return new DefaultLoadControl.Builder().setAllocator(new DefaultAllocator(allocatorConfig.isTrimOnReset(), allocatorConfig.getIndividualAllocationSize(), allocatorConfig.getInitialAllocationCount())).setBufferDurationsMs(this.mLoadControlConfig.getMinBufferMs(), this.mLoadControlConfig.getMaxBufferMs(), this.mLoadControlConfig.getBufferForPlaybackMs(), this.mLoadControlConfig.getBufferForPlaybackAfterRebufferMs()).setTargetBufferBytes(this.mLoadControlConfig.getTargetBufferBytes()).setPrioritizeTimeOverSizeThresholds(this.mLoadControlConfig.isPrioritizeTimeOverSizeThresholds()).build();
    }

    @Override // com.brightcove.player.display.VideoDisplayComponent
    public void surfaceCreated(SurfaceHolder surfaceHolder) {
        Log.d(TAG, "surfaceCreated");
        this.hasSurface = true;
        if (this.exoPlayer != null) {
            pushSurface();
        }
    }

    @Override // com.brightcove.player.display.VideoDisplayComponent
    public void surfaceChanged(SurfaceHolder surfaceHolder, int i, int i2, int i3) {
        Log.d(TAG, "surfaceChanged: w = " + i2 + ", h = " + i3);
    }

    @Override // com.brightcove.player.display.VideoDisplayComponent
    public void surfaceDestroyed(SurfaceHolder surfaceHolder) {
        Log.d(TAG, "surfaceDestroyed");
        this.hasSurface = false;
        if (this.exoPlayer != null) {
            pushSurface();
            pause();
        }
    }

    private ExoPlayer createExoPlayer(Video video, Source source) {
        Map<String, String> mapConvertPropertiesIntoStringProperties;
        Log.d(TAG, "createExoPlayer: source: " + source.getUrl());
        if ((source != null && source.hasKeySystem(Source.Fields.WIDEVINE_KEY_SYSTEM)) || video.getProperties().containsKey(BrightcoveMediaDrmCallback.DEFAULT_URL)) {
            if (source != null) {
                if (!source.getProperties().containsKey("multiSession") && video.getProperties().containsKey("multiSession")) {
                    source.getProperties().put("multiSession", video.getProperties().get("multiSession"));
                }
                mapConvertPropertiesIntoStringProperties = convertPropertiesIntoStringProperties(source.getProperties());
                for (Map.Entry<String, String> entry : this.videoDisplayProperties.entrySet()) {
                    mapConvertPropertiesIntoStringProperties.put(entry.getKey(), entry.getValue());
                }
            } else {
                mapConvertPropertiesIntoStringProperties = null;
            }
            this.widevineMediaDrmCallback = WidevineMediaDrmCallback.create(video.getProperties(), source == null ? new HashMap<>() : source.getProperties());
            this.exoPlayerDrmSessionManager = new ExoPlayerDrmSessionManager.Builder().setUuid(Constants.WIDEVINE_UUID).setMediaDrm(FrameworkMediaDrm.DEFAULT_PROVIDER).setCallback(this.widevineMediaDrmCallback).setProperties(mapConvertPropertiesIntoStringProperties).setOptionalKeyRequestParameters(null).build();
            byte[] offlinePlaybackLicenseKey = video.getOfflinePlaybackLicenseKey();
            if (offlinePlaybackLicenseKey != null) {
                this.exoPlayerDrmSessionManager.setMode(0, offlinePlaybackLicenseKey);
            }
            this.drmSessionManager = this.exoPlayerDrmSessionManager;
        }
        if (this.defaultRenderersFactory == null) {
            this.defaultRenderersFactory = new DefaultRenderersFactory(this.context);
        }
        return new ExoPlayer.Builder(this.context, this.defaultRenderersFactory).setTrackSelector(this.trackSelector).setLoadControl(createLoadControl()).setBandwidthMeter(this.playerBandwidthMeter).build();
    }

    private Map<String, String> convertPropertiesIntoStringProperties(Map<String, Object> map) {
        HashMap map2 = new HashMap();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (entry.getValue() instanceof String) {
                map2.put(entry.getKey(), (String) entry.getValue());
            } else if (entry.getValue() instanceof Boolean) {
                map2.put(entry.getKey(), entry.getValue().toString());
            }
        }
        return map2;
    }

    private DataSource.Factory buildDataSourceFactory(HttpDataSource.Factory factory, boolean z) {
        return new MultiDataSource.Factory(this.context, factory, z ? this.playerBandwidthMeter : null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    class OfflineTrackSelector extends DefaultTrackSelector {
        private static final int SELECTION_REASON_OFFLINE = 10001;

        public OfflineTrackSelector(ExoTrackSelection.Factory factory) {
            super(DefaultTrackSelector.Parameters.DEFAULT_WITHOUT_CONTEXT, factory);
        }

        @Override // com.google.android.exoplayer2.trackselection.DefaultTrackSelector
        protected ExoTrackSelection.Definition[] selectAllTracks(MappingTrackSelector.MappedTrackInfo mappedTrackInfo, int[][][] iArr, int[] iArr2, DefaultTrackSelector.Parameters parameters) throws ExoPlaybackException, InterruptedException {
            if (ConnectivityMonitor.getInstance(ExoPlayerVideoDisplayComponent.this.context).isConnected() || !ExoPlayerVideoDisplayComponent.this.getCurrentSourceOrFail().isLocal()) {
                return super.selectAllTracks(mappedTrackInfo, iArr, iArr2, parameters);
            }
            OfflineStoreManager offlineStoreManager = OfflineStoreManager.getInstance(ExoPlayerVideoDisplayComponent.this.context);
            final Object[] objArr = new Object[1];
            final CountDownLatch countDownLatch = new CountDownLatch(1);
            ExoPlayerVideoDisplayComponent.this.mainHandler.post(new Runnable() { // from class: com.brightcove.player.display.ExoPlayerVideoDisplayComponent$OfflineTrackSelector$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m173x8b9bcbff(objArr, countDownLatch);
                }
            });
            try {
                countDownLatch.await(1L, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Log.e(ExoPlayerVideoDisplayComponent.TAG, "Waiting to get manifest was interrupted", e);
            }
            int rendererCount = mappedTrackInfo.getRendererCount();
            ExoTrackSelection.Definition[] definitionArr = new ExoTrackSelection.Definition[rendererCount];
            TrackGroupArray[] trackGroupArrayArr = new TrackGroupArray[rendererCount];
            for (int i = 0; i < rendererCount; i++) {
                trackGroupArrayArr[i] = mappedTrackInfo.getTrackGroups(i);
            }
            for (int i2 = 0; i2 < rendererCount; i2++) {
                definitionArr[i2] = selectOfflineTrack(offlineStoreManager, objArr[0], mappedTrackInfo.getRendererType(i2), trackGroupArrayArr);
            }
            return definitionArr;
        }

        /* renamed from: lambda$selectAllTracks$0$com-brightcove-player-display-ExoPlayerVideoDisplayComponent$OfflineTrackSelector */
        /* synthetic */ void m173x8b9bcbff(Object[] objArr, CountDownLatch countDownLatch) {
            objArr[0] = ExoPlayerVideoDisplayComponent.this.exoPlayer == null ? null : ExoPlayerVideoDisplayComponent.this.exoPlayer.getCurrentManifest();
            countDownLatch.countDown();
        }

        private ExoTrackSelection.Definition selectOfflineTrack(OfflineStoreManager offlineStoreManager, Object obj, int i, TrackGroupArray[] trackGroupArrayArr) {
            int[] iArr = new int[1];
            for (TrackGroupArray trackGroupArray : trackGroupArrayArr) {
                for (int i2 = 0; i2 < trackGroupArray.length; i2++) {
                    TrackGroup trackGroup = trackGroupArray.get(i2);
                    for (int i3 = 0; i3 < trackGroup.length; i3++) {
                        Format format = trackGroup.getFormat(i3);
                        if (MediaSourceUtil.findTrackType(format) == i) {
                            String strFindRenditionUrl = MediaSourceUtil.findRenditionUrl(obj, i, format);
                            if (!TextUtils.isEmpty(strFindRenditionUrl) && offlineStoreManager.findOfflineAssetUri(Uri.parse(strFindRenditionUrl)) != null) {
                                iArr[0] = i3;
                                return new ExoTrackSelection.Definition(trackGroup, iArr, 10001);
                            }
                        }
                    }
                }
            }
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public long getRelativeLivePlayheadPosition(long j) {
        if (isLive()) {
            return j + getLiveElapseTime();
        }
        return -1L;
    }

    private long getRealLivePlayheadPosition(long j) {
        if (isLive()) {
            return j - getLiveElapseTime();
        }
        return -1L;
    }

    private long getLiveElapseTime() {
        Timeline currentTimeline = this.exoPlayer.getCurrentTimeline();
        if (currentTimeline.isEmpty() || !isLive() || this.liveStreamStartTime < 0) {
            return 0L;
        }
        currentTimeline.getWindow(this.exoPlayer.getCurrentMediaItemIndex(), this.windowHolder);
        currentTimeline.getPeriod(this.exoPlayer.getCurrentPeriodIndex(), this.periodHolder);
        Source currentSource = getCurrentSource();
        if (currentSource == null) {
            return 0L;
        }
        if (currentSource.getDeliveryType() == DeliveryType.DASH) {
            return (this.windowHolder.windowStartTimeMs != -9223372036854775807L ? this.windowHolder.windowStartTimeMs : 0L) - this.liveStreamStartTime;
        }
        return Math.abs(this.periodHolder.getPositionInWindowMs());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isBehindLiveWindow(ExoPlaybackException exoPlaybackException) {
        if (exoPlaybackException.type != 0) {
            return false;
        }
        for (Throwable sourceException = exoPlaybackException.getSourceException(); sourceException != null; sourceException = sourceException.getCause()) {
            if (sourceException instanceof BehindLiveWindowException) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateResumePosition() {
        this.resumeWindow = this.exoPlayer.getCurrentMediaItemIndex();
        this.resumePosition = Math.max(0L, this.exoPlayer.getContentPosition());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearResumePosition() {
        this.resumeWindow = -1;
        this.resumePosition = -9223372036854775807L;
    }

    public Map<String, String> getVideoDisplayProperties() {
        return this.videoDisplayProperties;
    }

    public void setVideoDisplayProperties(Map<String, String> map) {
        this.videoDisplayProperties = map;
    }
}
