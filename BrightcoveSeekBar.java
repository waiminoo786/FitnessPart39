package com.brightcove.player.mediacontroller;

import android.R;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.widget.SeekBar;
import com.brightcove.player.C1217R;
import com.brightcove.player.util.NumberUtil;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.SortedSet;
import java.util.TreeSet;

/* loaded from: classes2.dex */
public class BrightcoveSeekBar extends SeekBar implements OnBrightcoveSeekBarChangeListener {
    private static final String TAG = "BrightcoveSeekBar";
    private int markerHeight;

    @Deprecated
    private SortedSet<Integer> markers;
    private SortedSet<Long> markersLong;
    private Paint paint;
    private boolean shouldOverdrawThumb;

    @Override // com.brightcove.player.mediacontroller.OnBrightcoveSeekBarChangeListener
    public void onBrightcoveProgressChanged(SeekBar seekBar, int i, boolean z) {
    }

    @Override // com.brightcove.player.mediacontroller.OnBrightcoveSeekBarChangeListener
    public void onBrightcoveStartTrackingTouch(SeekBar seekBar) {
    }

    @Override // com.brightcove.player.mediacontroller.OnBrightcoveSeekBarChangeListener
    public void onBrightcoveStopTrackingTouch(SeekBar seekBar) {
    }

    public BrightcoveSeekBar(Context context) {
        this(context, null);
    }

    public BrightcoveSeekBar(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, R.attr.seekBarStyle);
    }

    public BrightcoveSeekBar(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.markers = new TreeSet();
        this.markersLong = new TreeSet();
        this.paint = new Paint();
        this.shouldOverdrawThumb = true;
        if (isInEditMode() || !BrightcoveMediaController.checkTvMode(context)) {
            return;
        }
        this.markerHeight = (int) getResources().getDimension(C1217R.dimen.player_seekbar_stroke_width);
    }

    @Deprecated
    public void addMarker(int i) {
        this.markers.add(Integer.valueOf(i));
        this.markersLong.add(Long.valueOf(i));
        invalidate();
    }

    public void addMarker(long j) {
        this.markers.add(Integer.valueOf(NumberUtil.safeLongToInt(j)));
        this.markersLong.add(Long.valueOf(j));
        invalidate();
    }

    @Deprecated
    public List<Integer> getMarkers() {
        ArrayList arrayList = new ArrayList();
        arrayList.addAll(this.markers);
        Log.d(TAG, String.format(Locale.getDefault(), "The markers are: {%s}.", arrayList));
        return arrayList;
    }

    public List<Long> getMarkersLong() {
        ArrayList arrayList = new ArrayList();
        arrayList.addAll(this.markersLong);
        Log.d(TAG, String.format(Locale.getDefault(), "The markers are: {%s}.", arrayList));
        return arrayList;
    }

    public void clearMarkers() {
        this.markers.clear();
        this.markersLong.clear();
    }

    public void removeMarker(Integer num) {
        this.markers.remove(num);
    }

    public void removeMarker(Long l) {
        this.markersLong.remove(l);
    }

    public String getMarkerColor() {
        return String.valueOf(this.paint.getColor());
    }

    public float getMarkerWidth() {
        return this.paint.getStrokeWidth();
    }

    public void setMarkerColor(int i) {
        this.paint.setColor(i);
    }

    public void setMarkerWidth(float f) {
        this.paint.setStrokeWidth(f);
    }

    public int getMarkerHeight() {
        return this.markerHeight;
    }

    public void setMarkerHeight(int i) {
        this.markerHeight = i;
    }

    public void setShouldMarkerOverdrawThumb(boolean z) {
        this.shouldOverdrawThumb = z;
    }

    @Override // android.widget.AbsSeekBar, android.widget.ProgressBar, android.view.View
    protected synchronized void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        drawMarkers(canvas);
    }

    private void drawMarkers(Canvas canvas) {
        if (this.markersLong.size() > 0 || this.markers.size() > 0) {
            Rect bounds = getProgressDrawable().getBounds();
            float fWidth = bounds.width();
            float f = bounds.top;
            float fHeight = bounds.height() + f;
            int i = this.markerHeight;
            if (i != 0) {
                f = ((f + fHeight) - i) / 2.0f;
                fHeight = i + f;
            }
            if (!this.markersLong.isEmpty()) {
                Iterator<Long> it = this.markersLong.iterator();
                while (it.hasNext()) {
                    float paddingLeft = bounds.left + getPaddingLeft() + ((it.next().floatValue() / getMax()) * fWidth);
                    if (!this.shouldOverdrawThumb) {
                        Rect rectCopyBounds = getThumb().copyBounds();
                        rectCopyBounds.right -= getThumbOffset();
                        if (rectCopyBounds.contains((int) paddingLeft, ((int) (f + fHeight)) / 2)) {
                        }
                    }
                    canvas.drawLine(paddingLeft, f, paddingLeft, fHeight, this.paint);
                }
                return;
            }
            Iterator<Integer> it2 = this.markers.iterator();
            while (it2.hasNext()) {
                float paddingLeft2 = bounds.left + getPaddingLeft() + ((it2.next().floatValue() / getMax()) * fWidth);
                if (!this.shouldOverdrawThumb) {
                    Rect rectCopyBounds2 = getThumb().copyBounds();
                    rectCopyBounds2.right -= getThumbOffset();
                    if (rectCopyBounds2.contains((int) paddingLeft2, ((int) (f + fHeight)) / 2)) {
                    }
                }
                canvas.drawLine(paddingLeft2, f, paddingLeft2, fHeight, this.paint);
            }
        }
    }

    @Override // android.view.View
    public void onInitializeAccessibilityEvent(AccessibilityEvent accessibilityEvent) {
        int eventType = accessibilityEvent.getEventType();
        if (eventType == 2048 || eventType == 4) {
            return;
        }
        super.onInitializeAccessibilityEvent(accessibilityEvent);
    }
}
