package com.brightcove.player.mediacontroller;

import android.R;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import com.brightcove.player.event.AbstractComponent;
import com.brightcove.player.event.Emits;
import com.brightcove.player.event.Event;
import com.brightcove.player.event.EventListener;
import com.brightcove.player.event.EventType;
import com.brightcove.player.event.ListensFor;
import com.brightcove.player.mediacontroller.BrightcoveMediaController;
import com.brightcove.player.mediacontroller.buttons.PlayButtonController;
import com.brightcove.player.view.BaseVideoView;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Locale;

@Emits(events = {ShowHideController.DID_SHOW_MEDIA_CONTROLS, ShowHideController.DID_HIDE_MEDIA_CONTROLS})
@ListensFor(events = {ShowHideController.SHOW_MEDIA_CONTROLS, ShowHideController.HIDE_MEDIA_CONTROLS, EventType.ENTER_FULL_SCREEN, EventType.EXIT_FULL_SCREEN, EventType.DID_ENTER_FULL_SCREEN, EventType.DID_EXIT_FULL_SCREEN})
/* loaded from: classes2.dex */
public class BrightcoveShowHideController extends AbstractComponent implements ShowHideController {
    private static final int HIDE = 1;
    private static final String TAG = "BrightcoveShowHideController";
    private int animationDuration;
    private BrightcoveMediaController.AnimationStyle animationStyle;
    private AnimationTerminator animationTerminator;
    private BrightcoveControlBar controlBar;
    private boolean hideControllerEnable;
    private float initialY;
    private MediaHandler mediaHandler;
    private boolean showControllerEnable;
    private int[] showHideResources;
    private int showHideTimeout;
    private boolean showing;

    public boolean isShowControllerEnable() {
        return this.showControllerEnable;
    }

    public boolean isHideControllerEnable() {
        return this.hideControllerEnable;
    }

    public void setShowControllerEnable(boolean z) {
        this.showControllerEnable = z;
    }

    public void setHideControllerEnable(boolean z) {
        this.hideControllerEnable = z;
    }

    public BrightcoveShowHideController(BrightcoveControlBar brightcoveControlBar, BaseVideoView baseVideoView) {
        super(baseVideoView.getEventEmitter(), BrightcoveShowHideController.class);
        this.animationDuration = 0;
        this.animationStyle = BrightcoveMediaController.AnimationStyle.FADE;
        this.showHideTimeout = 3000;
        this.showControllerEnable = true;
        this.hideControllerEnable = true;
        this.controlBar = brightcoveControlBar;
        this.animationDuration = baseVideoView.getContext().getResources().getInteger(R.integer.config_shortAnimTime);
        this.animationTerminator = new AnimationTerminator();
        this.initialY = brightcoveControlBar.getY();
        this.mediaHandler = new MediaHandler(this);
    }

    void initializeListeners() {
        removeListeners();
        EventListener eventListener = new EventListener() { // from class: com.brightcove.player.mediacontroller.BrightcoveShowHideController$$ExternalSyntheticLambda0
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m222xd142e9c3(event);
            }
        };
        addListener(ShowHideController.SHOW_MEDIA_CONTROLS, new EventListener() { // from class: com.brightcove.player.mediacontroller.BrightcoveShowHideController$$ExternalSyntheticLambda1
            @Override // com.brightcove.player.event.EventListener
            public final void processEvent(Event event) {
                this.f$0.m223x6db0e622(event);
            }
        });
        addListener(ShowHideController.HIDE_MEDIA_CONTROLS, eventListener);
        addListener(EventType.ENTER_FULL_SCREEN, eventListener);
        addListener(EventType.EXIT_FULL_SCREEN, eventListener);
        addListener(EventType.DID_ENTER_FULL_SCREEN, eventListener);
        addListener(EventType.DID_EXIT_FULL_SCREEN, eventListener);
    }

    /* renamed from: lambda$initializeListeners$0$com-brightcove-player-mediacontroller-BrightcoveShowHideController */
    /* synthetic */ void m222xd142e9c3(Event event) {
        hide();
    }

    /* renamed from: lambda$initializeListeners$1$com-brightcove-player-mediacontroller-BrightcoveShowHideController */
    /* synthetic */ void m223x6db0e622(Event event) {
        show();
    }

    @Override // com.brightcove.player.mediacontroller.ShowHideController
    public void hide() {
        if (this.hideControllerEnable) {
            this.showing = false;
            if (C13051.f235x3bb91021[this.animationStyle.ordinal()] == 1) {
                this.controlBar.animate().setInterpolator(new DecelerateInterpolator(1.0f)).setDuration(this.animationDuration).translationY(this.initialY + this.controlBar.getHeight()).setListener(this.animationTerminator);
            } else {
                this.controlBar.animate().alpha(0.0f).setDuration(this.animationDuration).setListener(this.animationTerminator);
            }
            this.eventEmitter.emit(ShowHideController.DID_HIDE_MEDIA_CONTROLS);
        }
    }

    /* renamed from: com.brightcove.player.mediacontroller.BrightcoveShowHideController$1 */
    static /* synthetic */ class C13051 {

        /* renamed from: $SwitchMap$com$brightcove$player$mediacontroller$BrightcoveMediaController$AnimationStyle */
        static final /* synthetic */ int[] f235x3bb91021;

        static {
            int[] iArr = new int[BrightcoveMediaController.AnimationStyle.values().length];
            f235x3bb91021 = iArr;
            try {
                iArr[BrightcoveMediaController.AnimationStyle.SLIDE.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                f235x3bb91021[BrightcoveMediaController.AnimationStyle.FADE.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
        }
    }

    @Override // com.brightcove.player.mediacontroller.ShowHideController
    public boolean isShowing() {
        return this.showing;
    }

    public void setShowHideAnimationStyle(BrightcoveMediaController.AnimationStyle animationStyle) {
        this.animationStyle = animationStyle;
    }

    public void setShowHideTimeout(int i) {
        this.showHideTimeout = i;
        if (i == 0) {
            this.mediaHandler.removeMessages(1);
        }
    }

    public int getShowHideTimeout() {
        return this.showHideTimeout;
    }

    public void setBrightcoveControlBar(BrightcoveControlBar brightcoveControlBar) {
        if (brightcoveControlBar != null) {
            this.controlBar = brightcoveControlBar;
            this.initialY = brightcoveControlBar.getY();
        }
    }

    @Override // com.brightcove.player.mediacontroller.ShowHideController
    public void show() {
        final Button button;
        if (this.showControllerEnable) {
            Log.d(TAG, String.format(Locale.getDefault(), "Showing the media controls.  They will be hidden in %d milliseconds using animation style: %s.", Integer.valueOf(this.showHideTimeout), this.animationStyle));
            this.controlBar.setVisibility(0);
            if (!this.showing && (button = (Button) this.controlBar.findViewById(PlayButtonController.DEFAULT_PLAY_BUTTON_ID)) != null) {
                button.postDelayed(new Runnable() { // from class: com.brightcove.player.mediacontroller.BrightcoveShowHideController$$ExternalSyntheticLambda2
                    @Override // java.lang.Runnable
                    public final void run() {
                        button.requestFocus();
                    }
                }, 100L);
            }
            this.showing = true;
            if (C13051.f235x3bb91021[this.animationStyle.ordinal()] == 1) {
                this.controlBar.animate().setInterpolator(new DecelerateInterpolator(1.0f)).setDuration(this.animationDuration).translationY(this.initialY).setListener(null);
            } else {
                this.controlBar.animate().alpha(1.0f).setDuration(this.animationDuration).setListener(null);
            }
            if (this.controlBar.getHeight() == 0) {
                new Handler().postDelayed(new Runnable() { // from class: com.brightcove.player.mediacontroller.BrightcoveShowHideController$$ExternalSyntheticLambda3
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.m224xc825b258();
                    }
                }, 150L);
            } else {
                HashMap map = new HashMap();
                map.put(ShowHideController.CONTROLS_HEIGHT, Integer.valueOf(this.controlBar.getHeight()));
                this.eventEmitter.emit(ShowHideController.DID_SHOW_MEDIA_CONTROLS, map);
            }
            this.mediaHandler.removeMessages(1);
            if (this.showHideTimeout > 0) {
                this.mediaHandler.sendMessageDelayed(this.mediaHandler.obtainMessage(1), this.showHideTimeout);
            }
        }
    }

    /* renamed from: lambda$show$3$com-brightcove-player-mediacontroller-BrightcoveShowHideController */
    /* synthetic */ void m224xc825b258() {
        HashMap map = new HashMap();
        map.put(ShowHideController.CONTROLS_HEIGHT, Integer.valueOf(this.controlBar.getHeight()));
        this.eventEmitter.emit(ShowHideController.DID_SHOW_MEDIA_CONTROLS, map);
    }

    private class AnimationTerminator extends AnimatorListenerAdapter {
        private AnimationTerminator() {
        }

        @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
        public void onAnimationEnd(Animator animator) {
            BrightcoveShowHideController.this.controlBar.setVisibility(8);
        }
    }

    static class MediaHandler extends Handler {
        private final WeakReference<BrightcoveShowHideController> controllerWeakReference;

        MediaHandler(BrightcoveShowHideController brightcoveShowHideController) {
            super(Looper.getMainLooper());
            this.controllerWeakReference = new WeakReference<>(brightcoveShowHideController);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            BrightcoveShowHideController brightcoveShowHideController;
            if (message.what != 1 || (brightcoveShowHideController = this.controllerWeakReference.get()) == null) {
                return;
            }
            brightcoveShowHideController.hide();
        }
    }
}
