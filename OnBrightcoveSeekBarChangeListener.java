package com.brightcove.player.mediacontroller;

import android.widget.SeekBar;

/* loaded from: classes2.dex */
interface OnBrightcoveSeekBarChangeListener {
    void onBrightcoveProgressChanged(SeekBar seekBar, int i, boolean z);

    void onBrightcoveStartTrackingTouch(SeekBar seekBar);

    void onBrightcoveStopTrackingTouch(SeekBar seekBar);
}
