package com.brightcove.player.mediacontroller;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.util.Log;
import android.util.SparseArray;
import android.util.TypedValue;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import com.brightcove.player.C1217R;
import com.brightcove.player.view.BaseVideoView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/* loaded from: classes2.dex */
public class BrightcoveControlBar extends LinearLayout {
    private boolean align;
    private List<TypedValue> attributeValues;
    private SparseArray<Drawable> imageMap;
    private BaseVideoView videoView;
    public static final int AUDIO_TRACKS = C1217R.styleable.BrightcoveMediaController_brightcove_audio_tracks;
    public static final int AUDIO_TRACKS_IMAGE = C1217R.styleable.BrightcoveMediaController_brightcove_audio_tracks_image;
    public static final int CLOSED_CAPTIONS = C1217R.styleable.BrightcoveMediaController_brightcove_closed_captions;
    public static final int CLOSED_CAPTIONS_IMAGE = C1217R.styleable.BrightcoveMediaController_brightcove_closed_captions_image;
    public static final int ENTER_FULL_SCREEN_IMAGE = C1217R.styleable.BrightcoveMediaController_brightcove_enter_full_screen_image;
    public static final int EXIT_FULL_SCREEN_IMAGE = C1217R.styleable.BrightcoveMediaController_brightcove_exit_full_screen_image;
    public static final int FULL_SCREEN = C1217R.styleable.BrightcoveMediaController_brightcove_full_screen;
    public static final int LIVE = C1217R.styleable.BrightcoveMediaController_brightcove_live;
    public static final int PLAY = C1217R.styleable.BrightcoveMediaController_brightcove_play;
    public static final int PLAY_IMAGE = C1217R.styleable.BrightcoveMediaController_brightcove_play_image;
    public static final int PAUSE_IMAGE = C1217R.styleable.BrightcoveMediaController_brightcove_pause_image;
    public static final int REWIND = C1217R.styleable.BrightcoveMediaController_brightcove_rewind;
    public static final int FAST_FORWARD = C1217R.styleable.BrightcoveMediaController_brightcove_fast_forward;
    public static final int SEEK_BAR = C1217R.styleable.BrightcoveMediaController_brightcove_seekbar;
    public static final int REWIND_IMAGE = C1217R.styleable.BrightcoveMediaController_brightcove_pause_image;
    public static final int PLAYER_OPTIONS = C1217R.styleable.BrightcoveMediaController_brightcove_player_options;
    public static final int PLAYER_OPTIONS_IMAGE = C1217R.styleable.BrightcoveMediaController_brightcove_player_options_image;
    public static final int PICTURE_IN_PICTURE = C1217R.styleable.BrightcoveMediaController_brightcove_picture_in_picture;
    public static final int PICTURE_IN_PICTURE_ON_IMAGE = C1217R.styleable.BrightcoveMediaController_brightcove_picture_in_picture_on_image;
    public static final int PICTURE_IN_PICTURE_OFF_IMAGE = C1217R.styleable.f228x6ce61e7;
    public static final int CLOSE = C1217R.styleable.BrightcoveMediaController_brightcove_close;
    public static final int CLOSE_IMAGE = C1217R.styleable.BrightcoveMediaController_brightcove_close_image;
    public static final int VR_MODE = C1217R.styleable.BrightcoveMediaController_brightcove_vr_mode;
    public static final int VR_MODE_IMAGE = C1217R.styleable.BrightcoveMediaController_brightcove_vr_mode_image;
    private static final String TAG = "BrightcoveControlBar";

    public BrightcoveControlBar(Context context) {
        super(context);
        this.attributeValues = new ArrayList();
        this.imageMap = new SparseArray<>();
    }

    public BrightcoveControlBar(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public BrightcoveControlBar(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.attributeValues = new ArrayList();
        this.imageMap = new SparseArray<>();
        if (isInEditMode()) {
            return;
        }
        init(context, attributeSet, i);
    }

    public boolean getBooleanResource(int i) {
        if (i > -1 && i < this.attributeValues.size()) {
            TypedValue typedValue = this.attributeValues.get(i);
            if (typedValue == null || typedValue.type != 18) {
                return false;
            }
            return typedValue.data != 0;
        }
        Log.e(TAG, String.format(Locale.getDefault(), "The index %1$d is not valid.", Integer.valueOf(i)));
        return false;
    }

    public int getColorResource(int i, int i2) {
        if (i > -1 && i < this.attributeValues.size()) {
            TypedValue typedValue = this.attributeValues.get(i);
            return (typedValue == null || typedValue.type != 28) ? i2 : typedValue.data;
        }
        Log.e(TAG, String.format(Locale.getDefault(), "The index %1$d is not valid.", Integer.valueOf(i)));
        return i2;
    }

    public Drawable getImage(int i) {
        return this.imageMap.get(i);
    }

    public int getResourceId(int i) {
        if (i > -1 && i < this.attributeValues.size()) {
            TypedValue typedValue = this.attributeValues.get(i);
            if (typedValue == null || typedValue.type != 1) {
                return -1;
            }
            return typedValue.data;
        }
        Log.e(TAG, String.format(Locale.getDefault(), "The index %1$d is not valid.", Integer.valueOf(i)));
        return -1;
    }

    public float getFloatResource(int i, float f) {
        if (i > -1 && i < this.attributeValues.size()) {
            TypedValue typedValue = this.attributeValues.get(i);
            return (typedValue == null || typedValue.type != 4) ? f : typedValue.getFloat();
        }
        Log.e(TAG, String.format(Locale.getDefault(), "The index %1$d is not valid.", Integer.valueOf(i)));
        return f;
    }

    public int getIntegerResource(int i, int i2) {
        if (i > -1 && i < this.attributeValues.size()) {
            TypedValue typedValue = this.attributeValues.get(i);
            return typedValue != null ? (typedValue.type == 16 || typedValue.type == 17) ? typedValue.data : i2 : i2;
        }
        Log.e(TAG, String.format(Locale.getDefault(), "The index %1$d is not valid.", Integer.valueOf(i)));
        return i2;
    }

    public String getStringResource(int i, String str) {
        if (i > -1 && i < this.attributeValues.size()) {
            TypedValue typedValue = this.attributeValues.get(i);
            return (typedValue == null || typedValue.type != 3) ? str : (String) typedValue.string;
        }
        Log.e(TAG, String.format(Locale.getDefault(), "The index %1$d is not valid.", Integer.valueOf(i)));
        return str;
    }

    void setVideoView(BaseVideoView baseVideoView) {
        this.videoView = baseVideoView;
        baseVideoView.addOnVideoViewSizeChangedListener(new BaseVideoView.OnVideoViewSizeChangedListener() { // from class: com.brightcove.player.mediacontroller.BrightcoveControlBar$$ExternalSyntheticLambda0
            @Override // com.brightcove.player.view.BaseVideoView.OnVideoViewSizeChangedListener
            public final void onVideoViewSizeChange(int i, int i2, int i3, int i4) {
                this.f$0.m210xce5a0ff5(i, i2, i3, i4);
            }
        });
        baseVideoView.getStillView().addOnLayoutChangeListener(new View.OnLayoutChangeListener() { // from class: com.brightcove.player.mediacontroller.BrightcoveControlBar$$ExternalSyntheticLambda1
            @Override // android.view.View.OnLayoutChangeListener
            public final void onLayoutChange(View view, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
                this.f$0.m211xd45ddb54(view, i, i2, i3, i4, i5, i6, i7, i8);
            }
        });
        updateMargins();
    }

    /* renamed from: lambda$setVideoView$0$com-brightcove-player-mediacontroller-BrightcoveControlBar */
    /* synthetic */ void m210xce5a0ff5(int i, int i2, int i3, int i4) {
        updateMargins();
    }

    /* renamed from: lambda$setVideoView$1$com-brightcove-player-mediacontroller-BrightcoveControlBar */
    /* synthetic */ void m211xd45ddb54(View view, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        updateMargins();
    }

    @Override // android.view.View
    public void setVisibility(int i) {
        super.setVisibility(i);
        updateMargins();
    }

    private void updateMargins() {
        BaseVideoView baseVideoView = this.videoView;
        if (baseVideoView == null || !this.align) {
            return;
        }
        int height = (baseVideoView.getHeight() - this.videoView.getMeasuredVideoHeight()) / 2;
        if (height == 0) {
            height = (this.videoView.getHeight() - this.videoView.getStillView().getMeasuredHeight()) / 2;
        }
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) getLayoutParams();
        if (height == layoutParams.bottomMargin && height == layoutParams.topMargin) {
            return;
        }
        layoutParams.setMargins(0, height, 0, height);
        setLayoutParams(layoutParams);
        this.videoView.requestLayout();
    }

    private void init(Context context, AttributeSet attributeSet, int i) {
        Drawable drawable;
        String str = TAG;
        Locale locale = Locale.getDefault();
        Object[] objArr = new Object[1];
        objArr[0] = Integer.valueOf(attributeSet == null ? -1 : attributeSet.getAttributeCount());
        Log.d(str, String.format(locale, "The attribute set contains %1$d attributes.", objArr));
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, C1217R.styleable.BrightcoveMediaController, i, C1217R.style.BrightcoveControlBar);
        for (int i2 = 0; i2 < typedArrayObtainStyledAttributes.length(); i2++) {
            TypedValue typedValue = new TypedValue();
            typedArrayObtainStyledAttributes.getValue(i2, typedValue);
            this.attributeValues.add(typedValue);
            if ((i2 == C1217R.styleable.BrightcoveMediaController_brightcove_chrome_cast_image || i2 == C1217R.styleable.BrightcoveMediaController_brightcove_audio_tracks_image || i2 == C1217R.styleable.BrightcoveMediaController_brightcove_closed_captions_image || i2 == C1217R.styleable.BrightcoveMediaController_brightcove_enter_full_screen_image || i2 == C1217R.styleable.BrightcoveMediaController_brightcove_exit_full_screen_image || i2 == C1217R.styleable.BrightcoveMediaController_brightcove_pause_image || i2 == C1217R.styleable.BrightcoveMediaController_brightcove_play_image || i2 == C1217R.styleable.BrightcoveMediaController_brightcove_rewind_image || i2 == C1217R.styleable.BrightcoveMediaController_brightcove_close || i2 == C1217R.styleable.BrightcoveMediaController_brightcove_picture_in_picture_on_image || i2 == C1217R.styleable.BrightcoveMediaController_brightcove_vr_mode_image) && typedValue.type == 3 && (drawable = typedArrayObtainStyledAttributes.getDrawable(i2)) != null) {
                this.imageMap.put(i2, drawable);
            }
            if (i2 == C1217R.styleable.BrightcoveMediaController_brightcove_align) {
                setAlign(typedArrayObtainStyledAttributes.getBoolean(i2, true));
            }
        }
        typedArrayObtainStyledAttributes.recycle();
    }

    public void setAlign(boolean z) {
        this.align = z;
    }
}
