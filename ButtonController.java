package com.brightcove.player.mediacontroller.buttons;

import android.widget.Button;
import com.brightcove.player.accessibility.AccessibilityListener;
import com.brightcove.player.event.EventEmitter;
import java.util.List;
import java.util.Map;

/* loaded from: classes2.dex */
public interface ButtonController extends AccessibilityListener {
    Button getButton();

    EventEmitter getEventEmitter();

    int getId();

    int getManagedState();

    Map<String, Object> getProperties();

    List<ButtonState> getStateList();

    int getVisibilityState();

    void removeListeners();

    void syncStates();
}
