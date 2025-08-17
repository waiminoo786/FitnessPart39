package com.brightcove.player.event;

import java.util.Map;

/* loaded from: classes2.dex */
public interface EventEmitter {
    void disable();

    void emit(String str);

    void emit(String str, Map<String, Object> map);

    void enable();

    void off();

    void off(String str, int i);

    /* renamed from: on */
    int mo198on(String str, EventListener eventListener);

    int once(String str, EventListener eventListener);

    void request(String str, EventListener eventListener);

    void request(String str, Map<String, Object> map, EventListener eventListener);

    void respond(Event event);

    void respond(Map<String, Object> map);
}
