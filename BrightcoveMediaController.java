package com.brightcove.player.mediacontroller;

import android.app.UiModeManager;
import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.util.SparseArray;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityManager;
import android.widget.TextView;
import androidx.core.view.InputDeviceCompat;
import com.brightcove.player.C1217R;
import com.brightcove.player.controller.BrightcovePlayerOptionsManager;
import com.brightcove.player.event.AbstractComponent;
import com.brightcove.player.event.AbstractEvent;
import com.brightcove.player.event.Default;
import com.brightcove.player.event.Event;
import com.brightcove.player.event.EventListener;
import com.brightcove.player.event.EventType;
import com.brightcove.player.mediacontroller.buttons.AudioTracksButtonController;
import com.brightcove.player.mediacontroller.buttons.ButtonController;
import com.brightcove.player.mediacontroller.buttons.CaptionsButtonController;
import com.brightcove.player.mediacontroller.buttons.CloseButtonController;
import com.brightcove.player.mediacontroller.buttons.FastForwardButtonController;
import com.brightcove.player.mediacontroller.buttons.FullScreenButtonController;
import com.brightcove.player.mediacontroller.buttons.LiveButtonController;
import com.brightcove.player.mediacontroller.buttons.PictureInPictureButtonController;
import com.brightcove.player.mediacontroller.buttons.PlayButtonController;
import com.brightcove.player.mediacontroller.buttons.PlayerOptionsButtonController;
import com.brightcove.player.mediacontroller.buttons.RemoteControlKeyState;
import com.brightcove.player.mediacontroller.buttons.RewindButtonController;
import com.brightcove.player.mediacontroller.buttons.VRButtonController;
import com.brightcove.player.model.CuePoint;
import com.brightcove.player.pictureinpicture.PictureInPictureManager;
import com.brightcove.player.util.NumberUtil;
import com.brightcove.player.util.StringUtil;
import com.brightcove.player.view.BaseVideoView;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/* loaded from: classes2.dex */
public class BrightcoveMediaController extends AbstractComponent implements ShowHideController {
    public static final String CONTROL_BAR_CREATED = "controlBarCreated";
    public static final int DEFAULT_TIMEOUT = 3000;
    public static final String DURATION = "duration";
    public static final String MARKER_LIST = "markerList";
    public static final String PROGRESS = "progress";
    public static final String SEEK_BAR_MAX = "seekBarMax";
    public static final String SEEK_BAR_PROGRESS = "seekBarProgress";
    public static final String SET_MARKERS = "setMarkers";
    private static final String TAG = "BrightcoveMediaController";
    private static final String WAS_MEDIA_CONTROLLER_VISIBLE = "wasMediaControllerVisible";
    private BrightcoveControlBar controlBar;
    private boolean cuePointMarkersState;
    private RemoteControlKeyState currentKeyState;
    private TextView currentTime;
    private RemoteControlKeyState defaultKeyState;
    private TextView endTime;
    private RemoteControlKeyState fastForwardKeyController;
    private boolean isAccessibilityEnabled;
    private boolean isAdPlaying;
    private boolean isDVRControllerEnabled;
    public final boolean isTvMode;
    private int layout;
    private AccessibilityManager.AccessibilityStateChangeListener mAccessibilityStateChangeListener;
    private MediaControllerKeyDispatcher mMediaControllerKeyDispatcher;
    private BrightcoveMediaControlRegistry mediaControlRegistry;
    private RemoteControlKeyState nextKeyState;
    private Bundle onChangedBundle;
    private RemoteControlKeyState rewindKeyController;
    private BrightcoveSeekBar seekBar;
    private BrightcoveSeekBarController seekBarController;
    private boolean showControlsWhenAdIsPlaying;
    private BrightcoveShowHideController showHideController;
    private int showHideTimeout;
    private BaseVideoView videoView;

    enum AnimationStyle {
        FADE,
        SLIDE
    }

    public BrightcoveMediaController(BaseVideoView baseVideoView) {
        this(baseVideoView, 0);
    }

    public BrightcoveMediaController(BaseVideoView baseVideoView, int i) {
        super(baseVideoView.getEventEmitter());
        this.cuePointMarkersState = true;
        this.onChangedBundle = new Bundle();
        this.isDVRControllerEnabled = true;
        this.mAccessibilityStateChangeListener = new AccessibilityManager.AccessibilityStateChangeListener() { // from class: com.brightcove.player.mediacontroller.BrightcoveMediaController$$ExternalSyntheticLambda2
            @Override // android.view.accessibility.AccessibilityManager.AccessibilityStateChangeListener
            public final void onAccessibilityStateChanged(boolean z) {
                this.f$0.enableAccessibility(z);
            }
        };
        boolean z = !baseVideoView.isInEditMode() && checkTvMode(baseVideoView.getContext());
        this.isTvMode = z;
        init(baseVideoView, i);
        if (z) {
            this.eventEmitter.emit(EventType.ENTER_TV_MODE);
            this.eventEmitter.emit(EventType.ENTER_FULL_SCREEN);
        }
    }

    protected void init(BaseVideoView baseVideoView, int i) {
        this.videoView = baseVideoView;
        if (i == 0) {
            this.layout = C1217R.layout.default_media_controller;
        } else {
            this.layout = i;
        }
        this.mediaControlRegistry = new BrightcoveMediaControlRegistryImpl();
        initEventListeners();
        initializeControlBar(null);
        baseVideoView.setMediaController(this);
        RemoteControlKeyState remoteControlKeyState = (RemoteControlKeyState) this.mediaControlRegistry.getButtonController(PlayButtonController.DEFAULT_PLAY_BUTTON_ID);
        this.currentKeyState = remoteControlKeyState;
        this.defaultKeyState = remoteControlKeyState;
        this.fastForwardKeyController = (RemoteControlKeyState) this.mediaControlRegistry.getButtonController(FastForwardButtonController.DEFAULT_FAST_FORWARD_BUTTON_ID);
        this.rewindKeyController = (RemoteControlKeyState) this.mediaControlRegistry.getButtonController(RewindButtonController.DEFAULT_REWIND_BUTTON_ID);
        EventListener eventListener = new EventListener() { // from class: com.brightcove.player.mediacontroller.BrightcoveMediaController$$ExternalSyntheticLambda3
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m212x3501d593(event);
            }
        };
        addListener(EventType.AD_BREAK_STARTED, eventListener);
        addListener(EventType.AD_BREAK_COMPLETED, eventListener);
        PictureInPictureHandler pictureInPictureHandler = new PictureInPictureHandler();
        addListener(EventType.DID_ENTER_PICTURE_IN_PICTURE_MODE, pictureInPictureHandler);
        addListener(EventType.DID_EXIT_PICTURE_IN_PICTURE_MODE, pictureInPictureHandler);
        MediaControllerConfigHandler mediaControllerConfigHandler = new MediaControllerConfigHandler();
        addListener(EventType.SET_MEDIA_CONTROLLER_CONFIG, mediaControllerConfigHandler);
        addListener(EventType.RESTORE_DEFAULT_MEDIA_CONTROLLER, mediaControllerConfigHandler);
        addListener(EventType.ACTIVITY_DESTROYED, new EventListener() { // from class: com.brightcove.player.mediacontroller.BrightcoveMediaController$$ExternalSyntheticLambda4
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m213x82c14d94(event);
            }
        });
        addListener(EventType.FRAGMENT_DESTROYED, new EventListener() { // from class: com.brightcove.player.mediacontroller.BrightcoveMediaController$$ExternalSyntheticLambda5
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m214xd080c595(event);
            }
        });
    }

    /* renamed from: lambda$init$0$com-brightcove-player-mediacontroller-BrightcoveMediaController */
    /* synthetic */ void m212x3501d593(Event event) {
        this.isAdPlaying = event.getType().equals(EventType.AD_BREAK_STARTED);
    }

    /* renamed from: lambda$init$1$com-brightcove-player-mediacontroller-BrightcoveMediaController */
    /* synthetic */ void m213x82c14d94(Event event) {
        removeListeners();
    }

    /* renamed from: lambda$init$2$com-brightcove-player-mediacontroller-BrightcoveMediaController */
    /* synthetic */ void m214xd080c595(Event event) {
        removeListeners();
    }

    public BrightcoveControlBar getBrightcoveControlBar() {
        return this.controlBar;
    }

    public BrightcoveSeekBar getBrightcoveSeekBar() {
        return this.seekBar;
    }

    @Deprecated
    public int getSeekBarOffset() {
        BrightcoveSeekBarController brightcoveSeekBarController = this.seekBarController;
        if (brightcoveSeekBarController == null) {
            return 0;
        }
        return brightcoveSeekBarController.getSeekBarOffset();
    }

    public long getSeekBarOffsetLong() {
        BrightcoveSeekBarController brightcoveSeekBarController = this.seekBarController;
        if (brightcoveSeekBarController == null) {
            return 0L;
        }
        return brightcoveSeekBarController.getSeekBarOffsetLong();
    }

    public BrightcoveMediaControlRegistry getMediaControlRegistry() {
        return this.mediaControlRegistry;
    }

    public boolean isDVRControllerEnabled() {
        return this.isDVRControllerEnabled;
    }

    public void setDVRControllerEnabled(boolean z) {
        this.isDVRControllerEnabled = z;
    }

    public boolean isDragging() {
        BrightcoveSeekBarController brightcoveSeekBarController = this.seekBarController;
        return brightcoveSeekBarController != null && brightcoveSeekBarController.isDragging();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isSeekInProgress() {
        BrightcoveSeekBarController brightcoveSeekBarController = this.seekBarController;
        return brightcoveSeekBarController != null && brightcoveSeekBarController.isSeekInProgress();
    }

    public void setCuePointMarkersEnabled(boolean z) {
        this.cuePointMarkersState = z;
    }

    @Override // com.brightcove.player.mediacontroller.ShowHideController
    public void hide() {
        BrightcoveShowHideController brightcoveShowHideController = this.showHideController;
        if (brightcoveShowHideController != null) {
            brightcoveShowHideController.hide();
        }
    }

    @Override // com.brightcove.player.mediacontroller.ShowHideController
    public boolean isShowing() {
        BrightcoveShowHideController brightcoveShowHideController = this.showHideController;
        return brightcoveShowHideController != null && brightcoveShowHideController.isShowing();
    }

    public boolean isShowControllerEnable() {
        BrightcoveShowHideController brightcoveShowHideController = this.showHideController;
        return brightcoveShowHideController != null && brightcoveShowHideController.isShowControllerEnable();
    }

    public boolean isHideControllerEnable() {
        BrightcoveShowHideController brightcoveShowHideController = this.showHideController;
        return brightcoveShowHideController != null && brightcoveShowHideController.isHideControllerEnable();
    }

    public void setShowControllerEnable(boolean z) {
        BrightcoveShowHideController brightcoveShowHideController = this.showHideController;
        if (brightcoveShowHideController != null) {
            brightcoveShowHideController.setShowControllerEnable(z);
        }
    }

    public void setHideControllerEnable(boolean z) {
        BrightcoveShowHideController brightcoveShowHideController = this.showHideController;
        if (brightcoveShowHideController != null) {
            brightcoveShowHideController.setHideControllerEnable(z);
        }
    }

    public void setShowHideAnimationStyle(AnimationStyle animationStyle) {
        BrightcoveShowHideController brightcoveShowHideController = this.showHideController;
        if (brightcoveShowHideController != null) {
            brightcoveShowHideController.setShowHideAnimationStyle(animationStyle);
        }
    }

    public void setShowHideTimeout(int i) {
        BrightcoveShowHideController brightcoveShowHideController = this.showHideController;
        if (brightcoveShowHideController != null) {
            brightcoveShowHideController.setShowHideTimeout(i);
        }
    }

    BrightcoveShowHideController getShowHideController() {
        return this.showHideController;
    }

    @Override // com.brightcove.player.mediacontroller.ShowHideController
    public void show() {
        if (this.showHideController == null || !isAllowedToShow()) {
            return;
        }
        if (!this.showHideController.isShowing()) {
            setMediaControlsVisibility();
            resetKeyStates();
        }
        this.showHideController.show();
    }

    private boolean isAllowedToShow() {
        return !this.isAdPlaying || this.showControlsWhenAdIsPlaying;
    }

    public static boolean checkTvMode(Context context) {
        UiModeManager uiModeManager;
        return (context == null || (uiModeManager = (UiModeManager) context.getSystemService("uimode")) == null || uiModeManager.getCurrentModeType() != 4) ? false : true;
    }

    private AnimationStyle getAnimationStyle(String str) {
        AnimationStyle animationStyle = AnimationStyle.FADE;
        try {
            return AnimationStyle.valueOf(str.toUpperCase(Locale.US));
        } catch (IllegalArgumentException unused) {
            Log.w(TAG, String.format(Locale.getDefault(), "Invalid animation style: %s.", str));
            return animationStyle;
        }
    }

    private SparseArray<String> getStandardMediaControls() {
        SparseArray<String> sparseArray = new SparseArray<>();
        sparseArray.put(C1217R.id.play, "Play");
        sparseArray.put(C1217R.id.rewind, "Rewind");
        sparseArray.put(C1217R.id.fast_forward, "FastForward");
        sparseArray.put(C1217R.id.current_time, "ProgressTime");
        sparseArray.put(C1217R.id.time_separator, "TimeSeparator");
        sparseArray.put(C1217R.id.end_time, "DurationTime");
        sparseArray.put(C1217R.id.seek_bar, "SeekBar");
        sparseArray.put(C1217R.id.one_line_spacer, "OneLineSpacer");
        sparseArray.put(C1217R.id.two_line_spacer, "TwoLineSpacer");
        sparseArray.put(C1217R.id.complete_video_view_spacer, "CompleteVideoViewSpacer");
        sparseArray.put(C1217R.id.live, "Live");
        sparseArray.put(C1217R.id.audio_tracks, "Audio Tracks");
        sparseArray.put(C1217R.id.captions, "Captions");
        sparseArray.put(C1217R.id.picture_in_picture, "PictureInPicture");
        sparseArray.put(C1217R.id.close, "Close");
        sparseArray.put(C1217R.id.full_screen, "FullScreen");
        sparseArray.put(C1217R.id.player_options, "PlayerOptions");
        sparseArray.put(C1217R.id.vr_mode, "VR Mode");
        return sparseArray;
    }

    private TextView getTextView(int i) {
        View viewFindViewById = this.controlBar.findViewById(i);
        if (viewFindViewById instanceof TextView) {
            return (TextView) viewFindViewById;
        }
        return null;
    }

    private String getTimeValue(int i) {
        TextView textView = getTextView(i);
        return textView != null ? textView.getText().toString() : "";
    }

    private int getVisibilityState(int i) {
        ButtonController buttonController = this.mediaControlRegistry.getButtonController(i);
        if (buttonController != null) {
            return buttonController.getVisibilityState();
        }
        return 8;
    }

    private void initEventListeners() {
        this.videoView.setOnTouchListener(new TouchHandler());
        addListener(EventType.DID_SET_VIDEO, new DidSetVideoHandler());
        addListener(EventType.CONFIGURATION_CHANGED, new ConfigurationChangedHandler());
        addListener(EventType.ACTIVITY_CREATED, new ActivityCreatedHandler());
        addListener(EventType.ACTIVITY_SAVE_INSTANCE_STATE, new ActivitySaveInstanceStateHandler());
        addListener(EventType.VIDEO_DURATION_CHANGED, new VideoDurationChangedHandler());
        addListener(EventType.REMOVE_CUE_POINT, new OnRemoveCuePointListener());
        ProgressHandler progressHandler = new ProgressHandler();
        addListener("progress", progressHandler);
        addListener(EventType.AD_PROGRESS, progressHandler);
        addListener(EventType.COMPLETED, progressHandler);
        addListener(EventType.BUFFERED_UPDATE, new BufferedUpdateHandler());
        addListener(EventType.SET_CUE_POINT, new SetCuePointHandler());
        addListener(EventType.SET_CUE_POINTS, new SetCuePointListHandler());
        addListener(EventType.SEEK_TO, new SeekToHandler());
        addListener(EventType.SEEKBAR_DRAGGING_PROGRESS, new DraggingHandler());
        addListener(EventType.WILL_CHANGE_VIDEO, new EventListener() { // from class: com.brightcove.player.mediacontroller.BrightcoveMediaController$$ExternalSyntheticLambda0
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m216x1e1a867c(event);
            }
        });
    }

    /* renamed from: lambda$initEventListeners$4$com-brightcove-player-mediacontroller-BrightcoveMediaController */
    /* synthetic */ void m216x1e1a867c(Event event) {
        setMediaControlsVisibility();
        addOnceListener(EventType.VIDEO_SIZE_KNOWN, new EventListener() { // from class: com.brightcove.player.mediacontroller.BrightcoveMediaController$$ExternalSyntheticLambda1
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event2) {
                this.f$0.m215xd05b0e7b(event2);
            }
        });
    }

    /* renamed from: lambda$initEventListeners$3$com-brightcove-player-mediacontroller-BrightcoveMediaController */
    /* synthetic */ void m215xd05b0e7b(Event event) {
        show();
    }

    private void initializeButtons(BrightcoveControlBar brightcoveControlBar, Bundle bundle) {
        Context context = this.videoView.getContext();
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(context.getAssets(), "fontawesome-webfont.ttf");
        register(isEnabled(BrightcoveControlBar.PLAY) ? new PlayButtonController(context, this.videoView, brightcoveControlBar, typefaceCreateFromAsset) : null);
        register(isEnabled(BrightcoveControlBar.AUDIO_TRACKS) ? new AudioTracksButtonController(context, this.videoView, brightcoveControlBar, typefaceCreateFromAsset, bundle) : null);
        register(isEnabled(BrightcoveControlBar.CLOSED_CAPTIONS) ? new CaptionsButtonController(context, this.videoView, brightcoveControlBar, typefaceCreateFromAsset, bundle) : null);
        register(isEnabled(BrightcoveControlBar.FULL_SCREEN) ? new FullScreenButtonController(context, this.videoView, brightcoveControlBar, typefaceCreateFromAsset) : null);
        register(isEnabled(BrightcoveControlBar.LIVE) ? new LiveButtonController(context, this.videoView, brightcoveControlBar, typefaceCreateFromAsset, bundle) : null);
        register(isEnabled(BrightcoveControlBar.REWIND) ? new RewindButtonController(context, this.videoView, brightcoveControlBar, typefaceCreateFromAsset) : null);
        register(isEnabled(BrightcoveControlBar.FAST_FORWARD) ? new FastForwardButtonController(context, this.videoView, brightcoveControlBar, typefaceCreateFromAsset) : null);
        register(isEnabled(BrightcoveControlBar.PLAYER_OPTIONS) ? new PlayerOptionsButtonController(context, this.videoView, brightcoveControlBar, typefaceCreateFromAsset, bundle) : null);
        register(isEnabled(BrightcoveControlBar.VR_MODE) ? new VRButtonController(context, this.videoView, brightcoveControlBar, typefaceCreateFromAsset) : null);
        register(isEnabled(BrightcoveControlBar.CLOSE) ? new CloseButtonController(context, this.videoView, brightcoveControlBar, typefaceCreateFromAsset) : null);
        if (PictureInPictureManager.getInstance().isPictureInPictureEnabled()) {
            register(isEnabled(BrightcoveControlBar.PICTURE_IN_PICTURE) ? new PictureInPictureButtonController(context, this.videoView, brightcoveControlBar, typefaceCreateFromAsset, bundle) : null);
        }
        View view = this.mediaControlRegistry.getView(PlayButtonController.DEFAULT_PLAY_BUTTON_ID);
        if (view != null) {
            resetKeyStates();
            view.requestFocus();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initializeControlBar(Bundle bundle) {
        initializeControlBar(bundle, this.layout);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initializeControlBar(Bundle bundle, int i) {
        Log.d(TAG, "Initializing the control bar...");
        this.mediaControlRegistry.clear();
        View viewFindViewById = this.videoView.findViewById(C1217R.id.brightcove_control_bar);
        if (viewFindViewById != null) {
            this.videoView.removeView(viewFindViewById);
        }
        BrightcoveControlBar brightcoveControlBar = (BrightcoveControlBar) ((LayoutInflater) this.videoView.getContext().getSystemService("layout_inflater")).inflate(i, (ViewGroup) this.videoView, true).findViewById(C1217R.id.brightcove_control_bar);
        this.controlBar = brightcoveControlBar;
        brightcoveControlBar.setVideoView(this.videoView);
        this.mediaControlRegistry.register(this.controlBar);
        BrightcoveShowHideController brightcoveShowHideController = this.showHideController;
        if (brightcoveShowHideController == null) {
            this.showHideController = new BrightcoveShowHideController(this.controlBar, this.videoView);
        } else {
            brightcoveShowHideController.setBrightcoveControlBar(this.controlBar);
        }
        this.showHideController.initializeListeners();
        initializeButtons(this.controlBar, bundle);
        this.currentTime = setupTimeValue(C1217R.id.current_time, "progress", bundle);
        this.endTime = setupTimeValue(C1217R.id.end_time, "duration", bundle);
        if (isEnabled(BrightcoveControlBar.SEEK_BAR)) {
            initializeSeekBar(bundle);
        } else {
            this.seekBar = null;
            this.seekBarController = null;
        }
        processAttributes();
        setMediaControlsVisibility();
        removeAccessibilityListener();
        setupAccessibilityListener();
        HashMap map = new HashMap();
        map.put(AbstractEvent.BRIGHTCOVE_MEDIA_CONTROLLER, this);
        map.put(AbstractEvent.BRIGHTCOVE_CONTROL_BAR, this.controlBar);
        this.eventEmitter.emit(CONTROL_BAR_CREATED, map);
        restoreMediaControllerVisibility(bundle);
    }

    private void initializeSeekBar(Bundle bundle) {
        Log.d(TAG, "Initializing the seek bar...");
        this.seekBar = (BrightcoveSeekBar) this.controlBar.findViewById(C1217R.id.seek_bar);
        this.seekBarController = new BrightcoveSeekBarController(this.seekBar, this.videoView);
        restoreSeekBarState(bundle);
    }

    private boolean isEnabled(int i) {
        return this.controlBar.getBooleanResource(i);
    }

    private void processAttributes() {
        if (this.showHideController != null) {
            this.showHideController.setShowHideAnimationStyle(getAnimationStyle(this.controlBar.getStringResource(C1217R.styleable.BrightcoveMediaController_brightcove_animation_style, ShowHideController.ANIMATION_STYLE_FADE)));
            int integerResource = this.controlBar.getIntegerResource(C1217R.styleable.BrightcoveMediaController_brightcove_timeout, 3000);
            this.showHideTimeout = integerResource;
            this.showHideController.setShowHideTimeout(integerResource);
        }
        BrightcoveSeekBar brightcoveSeekBar = this.seekBar;
        if (brightcoveSeekBar != null) {
            brightcoveSeekBar.setMarkerColor(this.controlBar.getColorResource(C1217R.styleable.BrightcoveMediaController_brightcove_marker_color, this.isTvMode ? InputDeviceCompat.SOURCE_ANY : -1));
            this.seekBar.setMarkerWidth(this.controlBar.getFloatResource(C1217R.styleable.BrightcoveMediaController_brightcove_marker_width, 5.0f));
        }
    }

    private void register(ButtonController buttonController) {
        if (buttonController != null) {
            this.mediaControlRegistry.register(buttonController);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void restoreSeekBarState(Bundle bundle) {
        int[] intArray;
        if (bundle == null || bundle.size() <= 0 || this.seekBar == null) {
            return;
        }
        if (bundle.containsKey(SEEK_BAR_MAX)) {
            this.seekBar.setMax(bundle.getInt(SEEK_BAR_MAX));
        }
        if (bundle.containsKey(SEEK_BAR_PROGRESS)) {
            int i = bundle.getInt(SEEK_BAR_PROGRESS);
            Log.d(TAG, String.format(Locale.getDefault(), "Setting seekbar progress to %s.", Integer.valueOf(i)));
            this.seekBar.setProgress(i);
        }
        if (!bundle.containsKey(MARKER_LIST) || (intArray = bundle.getIntArray(MARKER_LIST)) == null) {
            return;
        }
        for (int i2 : intArray) {
            this.seekBar.addMarker(i2);
        }
    }

    private void restoreMediaControllerVisibility(Bundle bundle) {
        if (bundle == null || !bundle.getBoolean(WAS_MEDIA_CONTROLLER_VISIBLE)) {
            return;
        }
        show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveControlBarInstanceState(Event event) {
        Log.d(TAG, "Saving control bar instance state...");
        Object obj = event.properties.get(AbstractEvent.INSTANCE_STATE);
        Bundle controlBarBundle = getControlBarBundle(obj instanceof Bundle ? (Bundle) obj : new Bundle());
        controlBarBundle.putString("progress", getTimeValue(C1217R.id.current_time));
        controlBarBundle.putString("duration", getTimeValue(C1217R.id.end_time));
        ButtonController buttonController = this.mediaControlRegistry.getButtonController(C1217R.id.live);
        if (this.videoView.getVideoDisplay().isLive() && (buttonController instanceof LiveButtonController)) {
            controlBarBundle.putBoolean(LiveButtonController.LIVE_EDGE_STATE, ((LiveButtonController) buttonController).isLiveEdgeState());
        }
        event.properties.put(AbstractEvent.INSTANCE_STATE, controlBarBundle);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveSeekBarInstanceState(Event event) {
        if (this.seekBar != null) {
            Log.d(TAG, "Saving seek bar instance state...");
            Object obj = event.properties.get(AbstractEvent.INSTANCE_STATE);
            Bundle seekBarBundle = getSeekBarBundle(obj instanceof Bundle ? (Bundle) obj : new Bundle());
            seekBarBundle.putBoolean(WAS_MEDIA_CONTROLLER_VISIBLE, isShowing());
            event.properties.put(AbstractEvent.INSTANCE_STATE, seekBarBundle);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Bundle getControlBarBundle(Bundle bundle) {
        bundle.putString("progress", getTimeValue(C1217R.id.current_time));
        bundle.putString("duration", getTimeValue(C1217R.id.end_time));
        if (this.isTvMode) {
            bundle.putBoolean(AbstractEvent.AUDIO_TRACKS_STATE, (getVisibilityState(C1217R.id.player_options) == 0 ? Boolean.TRUE : Boolean.FALSE).booleanValue());
            bundle.putBoolean(AbstractEvent.CAPTIONS_STATE, (getVisibilityState(C1217R.id.player_options) == 0 ? Boolean.TRUE : Boolean.FALSE).booleanValue());
        } else {
            bundle.putBoolean(AbstractEvent.AUDIO_TRACKS_STATE, (getVisibilityState(C1217R.id.audio_tracks) == 0 ? Boolean.TRUE : Boolean.FALSE).booleanValue());
            bundle.putBoolean(AbstractEvent.CAPTIONS_STATE, (getVisibilityState(C1217R.id.captions) == 0 ? Boolean.TRUE : Boolean.FALSE).booleanValue());
        }
        bundle.putBoolean(AbstractEvent.PICTURE_IN_PICTURE_STATE, (getVisibilityState(C1217R.id.picture_in_picture) == 0 ? Boolean.TRUE : Boolean.FALSE).booleanValue());
        return bundle;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Bundle getSeekBarBundle(Bundle bundle) {
        BrightcoveSeekBar brightcoveSeekBar = this.seekBar;
        if (brightcoveSeekBar != null) {
            bundle.putInt(SEEK_BAR_MAX, brightcoveSeekBar.getMax());
            bundle.putInt(SEEK_BAR_PROGRESS, this.seekBar.getProgress());
            List<Integer> markers = this.seekBar.getMarkers();
            int[] iArr = new int[markers.size()];
            for (int i = 0; i < markers.size(); i++) {
                iArr[i] = markers.get(i).intValue();
            }
            bundle.putIntArray(MARKER_LIST, iArr);
        }
        return bundle;
    }

    private TextView setupTimeValue(int i, String str, Bundle bundle) {
        TextView textView = (TextView) this.controlBar.findViewById(i);
        if (textView != null && bundle != null) {
            textView.setText((str == null || !bundle.containsKey(str)) ? "0:00" : bundle.getString(str));
        }
        return textView;
    }

    /* JADX WARN: Removed duplicated region for block: B:26:0x007d  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private void setMediaControlsVisibility() {
        /*
            Method dump skipped, instructions count: 230
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.brightcove.player.mediacontroller.BrightcoveMediaController.setMediaControlsVisibility():void");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateDuration(long j) {
        TextView textView;
        if (j == -1 || this.videoView.getVideoDisplay().isLive() || (textView = this.endTime) == null) {
            return;
        }
        textView.setText(StringUtil.stringForTime(j));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateProgress(long j) {
        TextView textView = this.currentTime;
        if (textView == null || j < 0) {
            return;
        }
        textView.setText(StringUtil.stringForTime(j));
    }

    private class PictureInPictureHandler implements EventListener {
        int savedControlBarId;

        private PictureInPictureHandler() {
        }

        @Override // com.brightcove.player.event.EventListener
        public void processEvent(Event event) {
            String type = event.getType();
            type.hashCode();
            if (type.equals(EventType.DID_EXIT_PICTURE_IN_PICTURE_MODE)) {
                BrightcoveMediaController.this.removeControllerListeners();
                BrightcoveMediaController.this.videoView.removeView(BrightcoveMediaController.this.controlBar);
                BrightcoveMediaController.this.layout = this.savedControlBarId;
                BrightcoveMediaController brightcoveMediaController = BrightcoveMediaController.this;
                brightcoveMediaController.initializeControlBar(brightcoveMediaController.onChangedBundle);
                return;
            }
            if (type.equals(EventType.DID_ENTER_PICTURE_IN_PICTURE_MODE)) {
                BrightcoveMediaController.this.onChangedBundle.clear();
                BrightcoveMediaController.this.removeControllerListeners();
                Bundle bundle = BrightcoveMediaController.this.onChangedBundle;
                BrightcoveMediaController brightcoveMediaController2 = BrightcoveMediaController.this;
                bundle.putAll(brightcoveMediaController2.getControlBarBundle(brightcoveMediaController2.onChangedBundle));
                Bundle bundle2 = BrightcoveMediaController.this.onChangedBundle;
                BrightcoveMediaController brightcoveMediaController3 = BrightcoveMediaController.this;
                bundle2.putAll(brightcoveMediaController3.getSeekBarBundle(brightcoveMediaController3.onChangedBundle));
                BrightcoveMediaController.this.videoView.removeView(BrightcoveMediaController.this.controlBar);
                this.savedControlBarId = BrightcoveMediaController.this.layout;
            }
        }
    }

    private class MediaControllerConfigHandler implements EventListener {
        int savedControlBarId;

        private MediaControllerConfigHandler() {
            this.savedControlBarId = -1;
        }

        @Override // com.brightcove.player.event.EventListener
        public void processEvent(Event event) {
            String type = event.getType();
            type.hashCode();
            if (type.equals(EventType.SET_MEDIA_CONTROLLER_CONFIG)) {
                switchMediaController(event);
            } else if (type.equals(EventType.RESTORE_DEFAULT_MEDIA_CONTROLLER)) {
                restoreMediaController(event);
            }
        }

        private void switchMediaController(Event event) {
            MediaControllerConfig mediaControllerConfig = (MediaControllerConfig) event.getProperty(AbstractEvent.MEDIA_CONTROLLER_CONFIG, MediaControllerConfig.class);
            if (mediaControllerConfig != null) {
                int layoutId = mediaControllerConfig.getLayoutId();
                if (layoutId != -1 && this.savedControlBarId == -1) {
                    BrightcoveMediaController.this.onChangedBundle.clear();
                    BrightcoveMediaController.this.removeControllerListeners();
                    Bundle bundle = BrightcoveMediaController.this.onChangedBundle;
                    BrightcoveMediaController brightcoveMediaController = BrightcoveMediaController.this;
                    bundle.putAll(brightcoveMediaController.getControlBarBundle(brightcoveMediaController.onChangedBundle));
                    Bundle bundle2 = BrightcoveMediaController.this.onChangedBundle;
                    BrightcoveMediaController brightcoveMediaController2 = BrightcoveMediaController.this;
                    bundle2.putAll(brightcoveMediaController2.getSeekBarBundle(brightcoveMediaController2.onChangedBundle));
                    BrightcoveMediaController.this.videoView.removeView(BrightcoveMediaController.this.controlBar);
                    this.savedControlBarId = BrightcoveMediaController.this.layout;
                    BrightcoveMediaController.this.layout = layoutId;
                    BrightcoveMediaController.this.initializeControlBar(null, layoutId);
                    View.OnTouchListener onTouchListener = mediaControllerConfig.getOnTouchListener();
                    if (onTouchListener != null) {
                        BrightcoveMediaController.this.videoView.setOnTouchListener(onTouchListener);
                    }
                    attemptSettingDuration(mediaControllerConfig);
                    attemptSettingPlayhead(mediaControllerConfig);
                    if (mediaControllerConfig.isShowControlsOnCreation()) {
                        BrightcoveMediaController.this.eventEmitter.emit(ShowHideController.SHOW_MEDIA_CONTROLS);
                    }
                    BrightcoveMediaController.this.showControlsWhenAdIsPlaying = mediaControllerConfig.isShowControlsWhenAdIsPlaying();
                }
                BrightcoveMediaController.this.mMediaControllerKeyDispatcher = mediaControllerConfig.getMediaControllerKeyDispatcher();
            }
        }

        private void restoreMediaController(Event event) {
            if (this.savedControlBarId != -1) {
                BrightcoveMediaController.this.removeControllerListeners();
                BrightcoveMediaController.this.videoView.removeView(BrightcoveMediaController.this.controlBar);
                BrightcoveMediaController.this.layout = this.savedControlBarId;
                BrightcoveMediaController brightcoveMediaController = BrightcoveMediaController.this;
                brightcoveMediaController.initializeControlBar(brightcoveMediaController.onChangedBundle);
                this.savedControlBarId = -1;
                BrightcoveMediaController.this.videoView.setOnTouchListener(new TouchHandler());
                Object obj = event.getProperties().get(AbstractEvent.MEDIA_CONTROLLER_CONFIG);
                if (obj instanceof MediaControllerConfig) {
                    MediaControllerConfig mediaControllerConfig = (MediaControllerConfig) obj;
                    attemptSettingDuration(mediaControllerConfig);
                    attemptSettingPlayhead(mediaControllerConfig);
                    if (mediaControllerConfig.isShowControlsOnCreation()) {
                        BrightcoveMediaController.this.eventEmitter.emit(ShowHideController.SHOW_MEDIA_CONTROLS);
                    }
                    BrightcoveMediaController.this.showControlsWhenAdIsPlaying = mediaControllerConfig.isShowControlsWhenAdIsPlaying();
                }
            }
            BrightcoveMediaController.this.mMediaControllerKeyDispatcher = null;
        }

        private void attemptSettingDuration(MediaControllerConfig mediaControllerConfig) {
            long initialDurationLong = mediaControllerConfig.getInitialDurationLong();
            if (initialDurationLong != -1) {
                BrightcoveMediaController.this.updateDuration(initialDurationLong);
                if (BrightcoveMediaController.this.seekBar != null) {
                    BrightcoveMediaController.this.seekBar.setMax(NumberUtil.safeLongToInt(initialDurationLong));
                }
            }
        }

        private void attemptSettingPlayhead(MediaControllerConfig mediaControllerConfig) {
            long initialPlayheadPositionLong = mediaControllerConfig.getInitialPlayheadPositionLong();
            if (initialPlayheadPositionLong != -1) {
                BrightcoveMediaController.this.updateProgress(initialPlayheadPositionLong);
                if (BrightcoveMediaController.this.seekBar != null) {
                    BrightcoveMediaController.this.seekBar.setProgress(NumberUtil.safeLongToInt(initialPlayheadPositionLong));
                }
            }
        }
    }

    private class ActivityCreatedHandler implements EventListener {
        private ActivityCreatedHandler() {
        }

        @Override // com.brightcove.player.event.EventListener
        public void processEvent(Event event) {
            Log.d(BrightcoveMediaController.TAG, "Processing the activity created event...");
            Object obj = event.properties.get(AbstractEvent.INSTANCE_STATE);
            if (obj instanceof Bundle) {
                Bundle bundle = (Bundle) obj;
                if (bundle.size() > 0) {
                    BrightcoveMediaController.this.restoreSeekBarState(bundle);
                }
            }
        }
    }

    private class ActivitySaveInstanceStateHandler implements EventListener {
        private ActivitySaveInstanceStateHandler() {
        }

        @Override // com.brightcove.player.event.EventListener
        public void processEvent(Event event) {
            BrightcoveMediaController.this.saveControlBarInstanceState(event);
            BrightcoveMediaController.this.saveSeekBarInstanceState(event);
        }
    }

    private class ConfigurationChangedHandler implements EventListener {
        private ConfigurationChangedHandler() {
        }

        @Override // com.brightcove.player.event.EventListener
        public void processEvent(Event event) {
            Log.d(BrightcoveMediaController.TAG, String.format(Locale.getDefault(), "Processing a %s event...", event.getType()));
            BrightcoveMediaController.this.removeControllerListeners();
            BrightcoveMediaController.this.saveControlBarInstanceState(event);
            BrightcoveMediaController.this.saveSeekBarInstanceState(event);
            BrightcoveMediaController.this.videoView.removeView(BrightcoveMediaController.this.controlBar);
            Object obj = event.properties.get(AbstractEvent.INSTANCE_STATE);
            Bundle bundle = obj instanceof Bundle ? (Bundle) obj : null;
            if (PictureInPictureManager.getInstance().isInPictureInPictureMode()) {
                return;
            }
            BrightcoveMediaController.this.initializeControlBar(bundle);
        }
    }

    private class ProgressHandler implements EventListener {
        private ProgressHandler() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            long integerProperty;
            long integerProperty2;
            if (!BrightcoveMediaController.this.isDragging() && !BrightcoveMediaController.this.isSeekInProgress()) {
                BrightcoveMediaController.this.updateSeekBar(event);
                if (event.properties.containsKey(AbstractEvent.PROGRESS_BAR_PLAYHEAD_POSITION_LONG)) {
                    integerProperty = event.getLongProperty(AbstractEvent.PROGRESS_BAR_PLAYHEAD_POSITION_LONG);
                } else {
                    integerProperty = event.getIntegerProperty(AbstractEvent.PROGRESS_BAR_PLAYHEAD_POSITION);
                }
                if (integerProperty == -1) {
                    if (event.properties.containsKey(AbstractEvent.PLAYHEAD_POSITION_LONG)) {
                        integerProperty = event.getLongProperty(AbstractEvent.PLAYHEAD_POSITION_LONG);
                    } else {
                        integerProperty = event.getIntegerProperty(AbstractEvent.PLAYHEAD_POSITION);
                    }
                }
                BrightcoveMediaController.this.updateProgress(integerProperty);
                if (event.properties.containsKey("durationLong")) {
                    integerProperty2 = event.getLongProperty("durationLong");
                } else {
                    integerProperty2 = event.getIntegerProperty("duration");
                }
                BrightcoveMediaController.this.updateDuration(integerProperty2);
                return;
            }
            Log.d(BrightcoveMediaController.TAG, "The seek bar is being dragged.  No progress updates are being applied.");
        }
    }

    private class SeekToHandler implements EventListener {
        private SeekToHandler() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            int integerProperty;
            long longProperty;
            if (!BrightcoveMediaController.this.isDragging()) {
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
                BrightcoveMediaController.this.updateProgress(longProperty);
                return;
            }
            Log.d(BrightcoveMediaController.TAG, "The seek bar is being dragged.  No SEEK_TO updates are being applied.");
        }
    }

    private class DraggingHandler implements EventListener {
        private DraggingHandler() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            long integerProperty;
            if (event.getType().equals(EventType.SEEKBAR_DRAGGING_PROGRESS) && BrightcoveMediaController.this.isDragging()) {
                if (event.properties.containsKey(AbstractEvent.SEEK_PROGRESS_LONG)) {
                    integerProperty = event.getLongProperty(AbstractEvent.SEEK_PROGRESS_LONG);
                } else {
                    integerProperty = event.getIntegerProperty(AbstractEvent.SEEK_PROGRESS);
                }
                BrightcoveMediaController brightcoveMediaController = BrightcoveMediaController.this;
                brightcoveMediaController.updateProgress(integerProperty + brightcoveMediaController.getSeekBarOffsetLong());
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
            if (integerProperty == -1 || BrightcoveMediaController.this.seekBar == null) {
                return;
            }
            BrightcoveMediaController.this.seekBar.setSecondaryProgress((BrightcoveMediaController.this.seekBar.getMax() * integerProperty) / 100);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    class DidSetVideoHandler implements EventListener {
        private DidSetVideoHandler() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            Log.d(BrightcoveMediaController.TAG, String.format(Locale.getDefault(), "Processing event: %1$s...", event.getType()));
            BrightcoveMediaController.this.eventEmitter.once(EventType.BUFFERED_UPDATE, new EventListener() { // from class: com.brightcove.player.mediacontroller.BrightcoveMediaController$DidSetVideoHandler$$ExternalSyntheticLambda0
                @Override // com.brightcove.player.event.EventListener
                public final void processEvent(Event event2) {
                    this.f$0.m217xae154ba8(event2);
                }
            });
        }

        /* renamed from: lambda$processEvent$0$com-brightcove-player-mediacontroller-BrightcoveMediaController$DidSetVideoHandler */
        /* synthetic */ void m217xae154ba8(Event event) {
            boolean zIsLive = BrightcoveMediaController.this.videoView.getVideoDisplay().isLive();
            boolean z = BrightcoveMediaController.this.videoView.getVideoDisplay().hasDvr() && BrightcoveMediaController.this.isDVRControllerEnabled;
            if (zIsLive && !z) {
                BrightcoveMediaController.this.setControlBarViewVisibility(C1217R.id.one_line_spacer, 0);
                BrightcoveMediaController.this.setControlBarViewVisibility(C1217R.id.current_time, 8);
                BrightcoveMediaController.this.setControlBarViewVisibility(C1217R.id.seek_bar, 8);
                BrightcoveMediaController.this.setControlBarViewVisibility(C1217R.id.rewind, 8);
            } else {
                BrightcoveMediaController.this.setControlBarViewVisibility(C1217R.id.one_line_spacer, 8);
            }
            if (zIsLive) {
                BrightcoveMediaController.this.setControlBarViewVisibility(C1217R.id.live, 0);
                BrightcoveMediaController.this.setControlBarViewVisibility(C1217R.id.time_separator, 8);
                BrightcoveMediaController.this.setControlBarViewVisibility(C1217R.id.end_time, 8);
            } else {
                BrightcoveMediaController.this.setControlBarViewVisibility(C1217R.id.live, 8);
                BrightcoveMediaController.this.setControlBarViewVisibility(C1217R.id.time_separator, 0);
                BrightcoveMediaController.this.setControlBarViewVisibility(C1217R.id.end_time, 0);
            }
            BrightcoveMediaController.this.requestFocus(PlayButtonController.DEFAULT_PLAY_BUTTON_ID);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setControlBarViewVisibility(int i, int i2) {
        View viewFindViewById = this.controlBar.findViewById(i);
        if (viewFindViewById != null) {
            viewFindViewById.setVisibility(i2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void requestFocus(int i) {
        View viewFindViewById = this.controlBar.findViewById(i);
        if (viewFindViewById != null) {
            viewFindViewById.requestFocus();
        }
    }

    private class SetCuePointHandler implements EventListener {
        private SetCuePointHandler() {
        }

        @Override // com.brightcove.player.event.EventListener
        public void processEvent(Event event) {
            if (BrightcoveMediaController.this.cuePointMarkersState) {
                Object obj = event.properties.get(AbstractEvent.CUE_POINT);
                if (!(obj instanceof CuePoint)) {
                    String str = BrightcoveMediaController.TAG;
                    Locale locale = Locale.getDefault();
                    Object[] objArr = new Object[1];
                    objArr[0] = obj != null ? obj.getClass() : null;
                    Log.e(str, String.format(locale, "Invalid cue point {%s} found in the event payload.", objArr));
                    return;
                }
                if (BrightcoveMediaController.this.seekBar == null) {
                    return;
                }
                CuePoint cuePoint = (CuePoint) obj;
                if (cuePoint.getPositionType() == CuePoint.PositionType.POINT_IN_TIME) {
                    BrightcoveMediaController.this.seekBar.addMarker(cuePoint.getPositionLong());
                }
            }
        }
    }

    private class SetCuePointListHandler implements EventListener {
        private SetCuePointListHandler() {
        }

        @Override // com.brightcove.player.event.EventListener
        public void processEvent(Event event) {
            if (BrightcoveMediaController.this.cuePointMarkersState) {
                Object obj = event.properties.get(AbstractEvent.CUE_POINTS);
                if (!(obj instanceof List)) {
                    String str = BrightcoveMediaController.TAG;
                    Locale locale = Locale.getDefault();
                    Object[] objArr = new Object[1];
                    objArr[0] = obj != null ? obj.getClass().getSimpleName() : null;
                    Log.e(str, String.format(locale, "Invalid cue point list {%s} found in the event payload.", objArr));
                    return;
                }
                if (BrightcoveMediaController.this.seekBar == null) {
                    return;
                }
                for (CuePoint cuePoint : (List) obj) {
                    if (cuePoint.getPositionType() == CuePoint.PositionType.POINT_IN_TIME) {
                        BrightcoveMediaController.this.seekBar.addMarker(cuePoint.getPositionLong());
                    }
                }
            }
        }
    }

    private class VideoDurationChangedHandler implements EventListener {
        private VideoDurationChangedHandler() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            long integerProperty;
            BrightcoveMediaController.this.setSeekBarMax(event);
            if (event.properties.containsKey("durationLong")) {
                integerProperty = event.getLongProperty("durationLong");
            } else {
                integerProperty = event.getIntegerProperty("video");
            }
            BrightcoveMediaController.this.updateDuration(integerProperty);
        }
    }

    private class OnRemoveCuePointListener implements EventListener {
        private OnRemoveCuePointListener() {
        }

        @Override // com.brightcove.player.event.EventListener
        @Default
        public void processEvent(Event event) {
            Object obj = event.properties.get(AbstractEvent.CUE_POINT);
            if (obj instanceof CuePoint) {
                CuePoint cuePoint = (CuePoint) obj;
                if (BrightcoveMediaController.this.seekBar != null) {
                    if (BrightcoveMediaController.this.seekBar.getMarkersLong().size() > 0) {
                        for (Long l : BrightcoveMediaController.this.seekBar.getMarkersLong()) {
                            if (cuePoint.getPositionType() == CuePoint.PositionType.POINT_IN_TIME && cuePoint.getPositionLong() == l.longValue()) {
                                BrightcoveMediaController.this.seekBar.removeMarker(l);
                                return;
                            }
                        }
                        return;
                    }
                    for (Integer num : BrightcoveMediaController.this.seekBar.getMarkers()) {
                        if (cuePoint.getPositionType() == CuePoint.PositionType.POINT_IN_TIME && cuePoint.getPosition() == num.intValue()) {
                            BrightcoveMediaController.this.seekBar.removeMarker(num);
                            return;
                        }
                    }
                }
            }
        }
    }

    private class TouchHandler implements View.OnTouchListener {
        private TouchHandler() {
        }

        @Override // android.view.View.OnTouchListener
        public boolean onTouch(View view, MotionEvent motionEvent) {
            Log.d(BrightcoveMediaController.TAG, String.format(Locale.getDefault(), "Processing onTouch for view: %s, with event: %s.", view, motionEvent));
            if (motionEvent.getAction() == 0) {
                if (BrightcoveMediaController.this.isShowing()) {
                    Log.d(BrightcoveMediaController.TAG, "The control bar is showing, hide the media controls...");
                    BrightcoveMediaController.this.eventEmitter.emit(ShowHideController.HIDE_MEDIA_CONTROLS);
                } else {
                    Log.d(BrightcoveMediaController.TAG, "The control bar is hidden, show the media controls...");
                    BrightcoveMediaController.this.eventEmitter.emit(ShowHideController.SHOW_MEDIA_CONTROLS);
                }
            }
            return false;
        }
    }

    public boolean dispatchKeyEvent(KeyEvent keyEvent) {
        MediaControllerKeyDispatcher mediaControllerKeyDispatcher = this.mMediaControllerKeyDispatcher;
        if (mediaControllerKeyDispatcher != null && mediaControllerKeyDispatcher.dispatchKeyEvent(keyEvent)) {
            return true;
        }
        updateKeyStates(keyEvent);
        RemoteControlKeyState remoteControlKeyState = this.currentKeyState;
        if (remoteControlKeyState == null) {
            return false;
        }
        int keyCode = keyEvent.getKeyCode();
        boolean zIsShowing = isShowing();
        boolean zIsPlayerOptionsVisible = BrightcovePlayerOptionsManager.getInstance().isPlayerOptionsVisible();
        if (!this.isAdPlaying && !zIsPlayerOptionsVisible && keyEvent.getAction() == 1) {
            show();
        }
        if (!this.isAdPlaying && !zIsPlayerOptionsVisible && !zIsShowing && MediaControllerKeyDispatcher.isDirectionalPadKeyCode(keyCode)) {
            return true;
        }
        if (keyCode == 4 && zIsPlayerOptionsVisible) {
            if (keyEvent.getAction() == 1) {
                this.eventEmitter.emit(EventType.HIDE_PLAYER_OPTIONS);
            }
            return true;
        }
        if (keyCode == 4) {
            return remoteControlKeyState.onBack(keyEvent);
        }
        if (keyCode == 85) {
            RemoteControlKeyState remoteControlKeyState2 = this.defaultKeyState;
            return remoteControlKeyState2 != null && remoteControlKeyState2.onPlayPause(keyEvent);
        }
        if (keyCode == 89) {
            RemoteControlKeyState remoteControlKeyState3 = this.rewindKeyController;
            return remoteControlKeyState3 != null && remoteControlKeyState3.onRewind(keyEvent);
        }
        if (keyCode == 90) {
            RemoteControlKeyState remoteControlKeyState4 = this.fastForwardKeyController;
            return remoteControlKeyState4 != null && remoteControlKeyState4.onFastForward(keyEvent);
        }
        switch (keyCode) {
            case 19:
                return remoteControlKeyState.onDpadUp(keyEvent);
            case 20:
                return remoteControlKeyState.onDpadDown(keyEvent);
            case 21:
                return remoteControlKeyState.onDpadLeft(keyEvent);
            case 22:
                return remoteControlKeyState.onDpadRight(keyEvent);
            case 23:
                return remoteControlKeyState.onDpadCenter(keyEvent);
            default:
                return false;
        }
    }

    protected void updateKeyStates(KeyEvent keyEvent) {
        View viewFindFocusedView = findFocusedView(this.controlBar);
        if (this.mediaControlRegistry == null || keyEvent.getAction() != 0) {
            return;
        }
        changeState((RemoteControlKeyState) (viewFindFocusedView != null ? this.mediaControlRegistry.getButtonController(viewFindFocusedView.getId()) : null));
    }

    private void resetKeyStates() {
        this.currentKeyState = this.defaultKeyState;
        this.nextKeyState = null;
    }

    private void changeState(RemoteControlKeyState remoteControlKeyState) {
        RemoteControlKeyState remoteControlKeyState2 = this.nextKeyState;
        if (remoteControlKeyState2 == null) {
            remoteControlKeyState2 = this.defaultKeyState;
        }
        this.currentKeyState = remoteControlKeyState2;
        this.nextKeyState = remoteControlKeyState;
    }

    private View findFocusedView(View view) {
        return view instanceof ViewGroup ? findFocusedView(((ViewGroup) view).getFocusedChild()) : view;
    }

    @Override // com.brightcove.player.event.AbstractComponent
    public void removeListeners() {
        removeControllerListeners();
        removeAccessibilityListener();
        super.removeListeners();
    }

    private void setupAccessibilityListener() {
        AccessibilityManager accessibilityManager = (AccessibilityManager) this.videoView.getContext().getSystemService("accessibility");
        if (accessibilityManager != null) {
            enableAccessibility(accessibilityManager.isEnabled());
            accessibilityManager.addAccessibilityStateChangeListener(this.mAccessibilityStateChangeListener);
        }
    }

    private void removeAccessibilityListener() {
        AccessibilityManager accessibilityManager = (AccessibilityManager) this.videoView.getContext().getSystemService("accessibility");
        if (accessibilityManager != null) {
            accessibilityManager.removeAccessibilityStateChangeListener(this.mAccessibilityStateChangeListener);
        }
    }

    void enableAccessibility(boolean z) {
        this.isAccessibilityEnabled = z;
        Iterator<ButtonController> it = this.mediaControlRegistry.getButtonControllers().iterator();
        while (it.hasNext()) {
            it.next().onAccessibilityStateChanged(z);
        }
        BrightcoveSeekBarController brightcoveSeekBarController = this.seekBarController;
        if (brightcoveSeekBarController != null) {
            brightcoveSeekBarController.onAccessibilityStateChanged(z);
        }
        BrightcoveShowHideController brightcoveShowHideController = this.showHideController;
        if (brightcoveShowHideController != null) {
            if (z) {
                this.showHideTimeout = brightcoveShowHideController.getShowHideTimeout();
                this.showHideController.setShowHideTimeout(0);
            } else {
                brightcoveShowHideController.setShowHideTimeout(this.showHideTimeout);
            }
        }
        setMediaControlsVisibility();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removeControllerListeners() {
        BrightcoveShowHideController brightcoveShowHideController = this.showHideController;
        if (brightcoveShowHideController != null) {
            brightcoveShowHideController.removeListeners();
        }
        BrightcoveSeekBarController brightcoveSeekBarController = this.seekBarController;
        if (brightcoveSeekBarController != null) {
            brightcoveSeekBarController.removeListeners();
        }
        Iterator<ButtonController> it = this.mediaControlRegistry.getButtonControllers().iterator();
        while (it.hasNext()) {
            it.next().removeListeners();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSeekBar(Event event) {
        setSeekBarMax(event);
        setSeekBarProgress(event);
    }

    private void setSeekBarProgress(Event event) {
        long integerProperty;
        long integerProperty2;
        if (event.properties.containsKey(AbstractEvent.PROGRESS_BAR_PLAYHEAD_POSITION_LONG)) {
            integerProperty = event.getLongProperty(AbstractEvent.PROGRESS_BAR_PLAYHEAD_POSITION_LONG);
        } else {
            integerProperty = event.getIntegerProperty(AbstractEvent.PROGRESS_BAR_PLAYHEAD_POSITION);
        }
        if (integerProperty == -1) {
            if (event.properties.containsKey(AbstractEvent.PLAYHEAD_POSITION_LONG)) {
                integerProperty = event.getLongProperty(AbstractEvent.PLAYHEAD_POSITION_LONG);
            } else {
                integerProperty = event.getIntegerProperty(AbstractEvent.PLAYHEAD_POSITION);
            }
        }
        if (integerProperty == -1 || this.seekBarController == null) {
            return;
        }
        if (this.videoView.getVideoDisplay().isLive()) {
            integerProperty -= getSeekBarOffsetLong();
            if (event.properties.containsKey(AbstractEvent.MAX_POSITION_LONG)) {
                integerProperty2 = event.getLongProperty(AbstractEvent.MAX_POSITION_LONG);
            } else {
                integerProperty2 = event.getIntegerProperty(AbstractEvent.MAX_POSITION);
            }
            if (integerProperty2 > 0 && integerProperty > integerProperty2) {
                integerProperty = integerProperty2;
            }
        }
        this.seekBarController.setSeekBarProgress(NumberUtil.safeLongToInt(integerProperty));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setSeekBarMax(Event event) {
        long longProperty;
        long integerProperty;
        long integerProperty2;
        boolean zIsLive = this.videoView.getVideoDisplay().isLive();
        if (zIsLive) {
            if (event.properties.containsKey(AbstractEvent.MAX_POSITION_LONG)) {
                longProperty = event.getLongProperty(AbstractEvent.MAX_POSITION_LONG);
            } else {
                longProperty = event.getIntegerProperty(AbstractEvent.MAX_POSITION);
            }
        } else if (event.properties.containsKey("durationLong")) {
            longProperty = event.getLongProperty("durationLong");
        } else {
            longProperty = event.getLongProperty("duration");
        }
        if (longProperty == -1 || this.seekBarController == null) {
            return;
        }
        long j = 0;
        if (zIsLive) {
            if (event.properties.containsKey(AbstractEvent.MAX_POSITION_LONG)) {
                integerProperty = event.getLongProperty(AbstractEvent.MAX_POSITION_LONG);
            } else {
                integerProperty = event.getIntegerProperty(AbstractEvent.MAX_POSITION);
            }
            if (event.properties.containsKey(AbstractEvent.MIN_POSITION_LONG)) {
                integerProperty2 = event.getLongProperty(AbstractEvent.MIN_POSITION_LONG);
            } else {
                integerProperty2 = event.getIntegerProperty(AbstractEvent.MIN_POSITION);
            }
            if (integerProperty > 0 && integerProperty2 >= 0) {
                longProperty = integerProperty - integerProperty2;
                j = integerProperty2;
            }
        }
        this.seekBarController.setSeekBarOffset(j);
        this.seekBarController.setSeekBarMax(NumberUtil.safeLongToInt(longProperty));
    }
}
