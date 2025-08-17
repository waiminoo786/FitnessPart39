package com.brightcove.player.mediacontroller.buttons;

import android.util.Log;
import android.view.View;
import android.widget.Button;
import com.brightcove.player.mediacontroller.ShowHideController;
import java.util.List;
import java.util.Locale;

/* loaded from: classes2.dex */
class ButtonActionHandler implements View.OnClickListener {
    private static final int INVALID_RESOURCE = -1;
    private static final String TAG = "ButtonActionHandler";
    private ButtonController controller;

    ButtonActionHandler(ButtonController buttonController) {
        this.controller = buttonController;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        Log.d(TAG, "Processing a media controls button click...");
        int id = this.controller.getId();
        if (id != -1 && (view instanceof Button)) {
            this.controller.getEventEmitter().emit(ShowHideController.SHOW_MEDIA_CONTROLS);
            Button button = (Button) view;
            List<ButtonState> stateList = this.controller.getStateList();
            int i = 0;
            if (stateList != null && stateList.size() == 1) {
                processButtonState(id, stateList.get(0), 0, view);
                return;
            }
            for (ButtonState buttonState : stateList) {
                if (buttonState.getKey() == ((Integer) button.getTag()).intValue()) {
                    processButtonState(id, buttonState, i, view);
                    return;
                }
                i++;
            }
        }
    }

    private void processButtonState(int i, ButtonState buttonState, int i2, View view) {
        String str = TAG;
        Log.d(str, "processButtonState...");
        int managedState = this.controller.getManagedState();
        if (managedState == i2) {
            String eventType = buttonState.getEventType();
            if (eventType != null) {
                emitButtonEvent(i, managedState, eventType);
                return;
            }
            View.OnClickListener handler = buttonState.getHandler();
            if (handler != null) {
                handler.onClick(view);
                return;
            } else {
                Log.wtf(str, String.format(Locale.getDefault(), "No handler to invoke or event type to emit for button with id: %d.", Integer.valueOf(i)));
                return;
            }
        }
        Log.w(str, String.format(Locale.getDefault(), "The managed state (%d) is out of sync with the button state for the button with id: %d.", Integer.valueOf(managedState), Integer.valueOf(i)));
        this.controller.syncStates();
    }

    private void emitButtonEvent(int i, int i2, String str) {
        if (this.controller.getManagedState() == i2) {
            Log.v(TAG, String.format(Locale.getDefault(), "Emitting event: %s", str));
            this.controller.getEventEmitter().emit(str, this.controller.getProperties());
        } else {
            Log.wtf(TAG, "The button glyph and video view states are out of sync!  A re-sync will be attempted.");
            this.controller.syncStates();
        }
    }
}
