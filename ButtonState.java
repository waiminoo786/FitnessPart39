package com.brightcove.player.mediacontroller.buttons;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.View;

/* loaded from: classes2.dex */
public class ButtonState {
    private String contentDescription;
    private String eventType;
    private View.OnClickListener handler;
    private Drawable image;
    private final int key;
    private CharSequence text;

    public ButtonState(Context context, int i, int i2, Drawable drawable, String str) {
        this(context, i, i2, drawable, str, null);
    }

    public ButtonState(Context context, int i, int i2, Drawable drawable, View.OnClickListener onClickListener) {
        this(context, i, i2, drawable, null, onClickListener);
    }

    public ButtonState(Context context, int i, int i2, Drawable drawable, String str, View.OnClickListener onClickListener) {
        this.text = context.getResources().getString(i);
        this.contentDescription = context.getResources().getString(i2);
        this.image = drawable;
        this.eventType = str;
        this.handler = onClickListener;
        this.key = i;
    }

    public Drawable getImage() {
        return this.image;
    }

    public CharSequence getText() {
        return this.text;
    }

    public String getContentDescription() {
        return this.contentDescription;
    }

    public String getEventType() {
        return this.eventType;
    }

    public View.OnClickListener getHandler() {
        return this.handler;
    }

    public int getKey() {
        return this.key;
    }
}
