package com.brightcove.player.event;

import android.os.Handler;
import android.os.Message;
import android.util.Log;
import com.brightcove.player.util.ErrorUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* loaded from: classes2.dex */
public class EventEmitterImpl implements EventEmitter {
    private static final String EVENT_KEY = "event";
    private static final String PROPERTY_PREFIX_KEY = "prop_";
    private String TAG;
    private boolean isEnabled = true;
    private List<RegistryEntry> entries = new ArrayList();
    protected Handler handler = new Handler() { // from class: com.brightcove.player.event.EventEmitterImpl.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            Map map = (Map) message.obj;
            String str = (String) map.get("event");
            Event event = new Event(str);
            EventEmitterImpl.this.unpackProperties(map, event);
            EventEmitterImpl.this.invokeListenersForEventType(event, "*");
            if (str.equals(EventType.RESPONSE)) {
                EventEmitterImpl.this.invokeResponseListener(event);
            } else {
                EventEmitterImpl.this.invokeListenersForEvent(event);
            }
        }
    };
    private Map<String, ArrayList<InvocationContainer>> listeners = new HashMap();

    public EventEmitterImpl() {
        this.TAG = "EventEmitterImpl";
        this.TAG = toString();
    }

    private RegistryEntry getEntry(String str, EventListener eventListener) {
        for (RegistryEntry registryEntry : this.entries) {
            if (registryEntry.matches(str, eventListener)) {
                return registryEntry;
            }
        }
        return null;
    }

    @Override // com.brightcove.player.event.EventEmitter
    /* renamed from: on */
    public int mo198on(String str, EventListener eventListener) {
        return m199on(str, eventListener, false);
    }

    /* renamed from: on */
    private int m199on(String str, EventListener eventListener, boolean z) {
        if (!this.isEnabled) {
            return -1;
        }
        if (str != null && eventListener != null) {
            ArrayList<InvocationContainer> invocations = getInvocations(str);
            InvocationContainer invocationContainer = new InvocationContainer(eventListener, z);
            if (invocationContainer.isDefault() || invocations.isEmpty() || !invocations.get(invocations.size() - 1).isDefault()) {
                invocations.add(invocationContainer);
            } else {
                int size = invocations.size();
                int i = 0;
                while (true) {
                    if (i >= size) {
                        break;
                    }
                    if (invocations.get(i).isDefault()) {
                        invocations.add(i, invocationContainer);
                        break;
                    }
                    i++;
                }
            }
            return invocationContainer.getToken();
        }
        Log.e(this.TAG, "Invalid input provided to on: evenType = " + str + ", listener = " + eventListener);
        throw new IllegalArgumentException(ErrorUtil.getMessage(ErrorUtil.EVENT_TYPE_AND_LISTENER_REQUIRED));
    }

    @Override // com.brightcove.player.event.EventEmitter
    public int once(String str, EventListener eventListener) {
        return m199on(str, eventListener, true);
    }

    @Override // com.brightcove.player.event.EventEmitter
    public void off() {
        this.listeners.clear();
    }

    @Override // com.brightcove.player.event.EventEmitter
    public void off(String str, int i) {
        if (i > -1) {
            ArrayList<InvocationContainer> invocations = getInvocations(str);
            int invocationContainerPositionByToken = getInvocationContainerPositionByToken(invocations, i);
            if (invocationContainerPositionByToken > -1) {
                invocations.remove(invocationContainerPositionByToken);
                return;
            }
            return;
        }
        Log.w(this.TAG, "Off attempted for invalid token of " + i);
    }

    @Override // com.brightcove.player.event.EventEmitter
    public void emit(String str) {
        emit(str, Collections.emptyMap());
    }

    @Override // com.brightcove.player.event.EventEmitter
    public void emit(String str, Map<String, Object> map) {
        if (this.isEnabled) {
            if (str != null) {
                Message messageObtain = Message.obtain();
                HashMap map2 = new HashMap();
                map2.put("event", str);
                if (!map.isEmpty()) {
                    packProperties(map, map2);
                }
                messageObtain.obj = map2;
                this.handler.sendMessage(messageObtain);
                return;
            }
            Log.e(this.TAG, "Received an emit without an EventType");
            throw new IllegalArgumentException(ErrorUtil.getMessage(ErrorUtil.INVALID_EMIT));
        }
    }

    @Override // com.brightcove.player.event.EventEmitter
    public void request(String str, EventListener eventListener) {
        request(str, new HashMap(), eventListener);
    }

    @Override // com.brightcove.player.event.EventEmitter
    public void request(String str, Map<String, Object> map, EventListener eventListener) {
        if (this.isEnabled) {
            int iOnce = once(EventType.RESPONSE, eventListener);
            if (map == null) {
                map = new HashMap<>();
            }
            try {
                map.put(AbstractEvent.REQUEST_TOKEN, Integer.valueOf(iOnce));
            } catch (UnsupportedOperationException unused) {
                HashMap map2 = new HashMap(map);
                map2.put(AbstractEvent.REQUEST_TOKEN, Integer.valueOf(iOnce));
                map = map2;
            }
            emit(str, map);
        }
    }

    @Override // com.brightcove.player.event.EventEmitter
    public void respond(Map<String, Object> map) {
        if (this.isEnabled) {
            if (map.containsKey(AbstractEvent.REQUEST_TOKEN)) {
                emit(EventType.RESPONSE, map);
            } else {
                Log.d(this.TAG, "Respond attempted without an requestToken");
            }
        }
    }

    @Override // com.brightcove.player.event.EventEmitter
    public void respond(Event event) {
        respond(event.properties);
    }

    private void packProperties(Map<String, Object> map, Map<String, Object> map2) {
        for (String str : map.keySet()) {
            map2.put(PROPERTY_PREFIX_KEY + str, map.get(str));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void unpackProperties(Map<String, Object> map, Event event) {
        for (String str : map.keySet()) {
            if (str.startsWith(PROPERTY_PREFIX_KEY)) {
                event.properties.put(str.substring(5), map.get(str));
            }
        }
    }

    private ArrayList<InvocationContainer> getInvocations(String str) {
        if (this.listeners.containsKey(str)) {
            return this.listeners.get(str);
        }
        ArrayList<InvocationContainer> arrayList = new ArrayList<>();
        this.listeners.put(str, arrayList);
        return arrayList;
    }

    protected int getInvocationContainerPositionByToken(List<InvocationContainer> list, int i) {
        int size = list.size();
        for (int i2 = 0; i2 < size; i2++) {
            if (list.get(i2).getToken() == i) {
                return i2;
            }
        }
        return -1;
    }

    protected InvocationContainer getInvocationContainerByToken(List<InvocationContainer> list, int i) {
        int invocationContainerPositionByToken = getInvocationContainerPositionByToken(list, i);
        if (invocationContainerPositionByToken >= 0) {
            return list.get(invocationContainerPositionByToken);
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void invokeResponseListener(Event event) {
        ArrayList<InvocationContainer> invocations = getInvocations(event.getType());
        int integerProperty = event.getIntegerProperty(AbstractEvent.REQUEST_TOKEN);
        InvocationContainer invocationContainerByToken = getInvocationContainerByToken(invocations, integerProperty);
        if (invocationContainerByToken != null) {
            try {
                invocationContainerByToken.getListener().processEvent(event);
            } catch (Throwable th) {
                Log.e(this.TAG, "processEvent() threw a throwable.", th);
            }
            off(event.getType(), integerProperty);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void invokeListenersForEvent(Event event) {
        invokeListenersForEventType(event, event.getType());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void invokeListenersForEventType(Event event, String str) {
        ArrayList<InvocationContainer> invocations = getInvocations(str);
        for (InvocationContainer invocationContainer : (List) invocations.clone()) {
            if ((!invocationContainer.isDefault() && !event.isStopped()) || (invocationContainer.isDefault() && !event.isPrevented())) {
                try {
                    invocationContainer.getListener().processEvent(event);
                } catch (Throwable th) {
                    Log.e(this.TAG, "processEvent() threw a throwable.", th);
                }
                if (invocationContainer.shouldRemove()) {
                    invocations.remove(invocationContainer);
                }
            }
        }
    }

    @Override // com.brightcove.player.event.EventEmitter
    public void enable() {
        this.isEnabled = true;
    }

    @Override // com.brightcove.player.event.EventEmitter
    public void disable() {
        this.isEnabled = false;
    }

    class RegistryEntry {
        private EventEmitter eventEmitter;
        private EventListener eventListener;
        private String eventType;
        private int token = -1;

        public RegistryEntry(String str, EventListener eventListener) {
            this.eventEmitter = EventEmitterImpl.this;
            this.eventType = str;
            this.eventListener = eventListener;
        }

        public int getToken() {
            return this.token;
        }

        public void setToken(int i) {
            this.token = i;
        }

        public boolean matches(String str, EventListener eventListener) {
            return this.eventEmitter == EventEmitterImpl.this && this.eventType.equals(str) && this.eventListener == eventListener;
        }
    }
}
