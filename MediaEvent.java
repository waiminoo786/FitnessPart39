package com.brightcove.player.event;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes2.dex */
public class MediaEvent extends AbstractEvent<Parcelable> implements Parcelable {
    public static Parcelable.Creator<MediaEvent> CREATOR = new Parcelable.Creator<MediaEvent>() { // from class: com.brightcove.player.event.MediaEvent.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public MediaEvent createFromParcel(Parcel parcel) {
            int i = parcel.readInt();
            if (i != 0) {
                throw new IllegalArgumentException("Unknown parcel type: " + i);
            }
            String string = parcel.readString();
            HashMap map = new HashMap();
            parcel.readMap(map, ClassLoader.getSystemClassLoader());
            return new MediaEvent(string, map);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public MediaEvent[] newArray(int i) {
            return new MediaEvent[i];
        }
    };
    public static final int PARCEL_OBJECT_TYPE = 0;
    private final Map<String, Parcelable> properties;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public MediaEvent(String str) {
        this(str, Collections.emptyMap());
    }

    public MediaEvent(String str, Map<String, Parcelable> map) {
        super(str);
        this.properties = map;
    }

    public static MediaEvent create(Event event) {
        HashMap map = new HashMap();
        for (Map.Entry<String, Object> entry : event.getProperties().entrySet()) {
            Object value = entry.getValue();
            if (value instanceof Parcelable) {
                map.put(entry.getKey(), (Parcelable) value);
            }
        }
        return new MediaEvent(event.getType(), map);
    }

    @Override // com.brightcove.player.event.AbstractEvent
    public Map<String, Parcelable> getProperties() {
        return Collections.unmodifiableMap(this.properties);
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(describeContents());
        parcel.writeString(this.type);
        parcel.writeMap(this.properties);
    }
}
