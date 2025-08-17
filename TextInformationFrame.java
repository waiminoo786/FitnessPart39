package com.brightcove.player.metadata;

import android.os.Parcel;
import android.os.Parcelable;
import com.brightcove.player.util.Objects;

/* loaded from: classes2.dex */
public final class TextInformationFrame implements Parcelable {
    public static final Parcelable.Creator<TextInformationFrame> CREATOR = new Parcelable.Creator<TextInformationFrame>() { // from class: com.brightcove.player.metadata.TextInformationFrame.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public TextInformationFrame createFromParcel(Parcel parcel) {
            return new TextInformationFrame(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public TextInformationFrame[] newArray(int i) {
            return new TextInformationFrame[i];
        }
    };
    public final String description;

    /* renamed from: id */
    public final String f237id;
    public final String value;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    TextInformationFrame(String str, String str2, String str3) {
        this.f237id = (String) Objects.requireNonNull(str, "Id cannot be null");
        this.description = (String) Objects.requireNonNull(str2, "description cannot be null");
        this.value = (String) Objects.requireNonNull(str3, "value cannot be null");
    }

    TextInformationFrame(Parcel parcel) {
        String string = parcel.readString();
        String string2 = parcel.readString();
        String string3 = parcel.readString();
        this.f237id = string == null ? "" : string;
        this.description = string2 == null ? "" : string2;
        this.value = string3 == null ? "" : string3;
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        TextInformationFrame textInformationFrame = (TextInformationFrame) obj;
        if (this.f237id.equals(textInformationFrame.f237id) && this.description.equals(textInformationFrame.description)) {
            return this.value.equals(textInformationFrame.value);
        }
        return false;
    }

    public int hashCode() {
        return ((((527 + this.f237id.hashCode()) * 31) + this.description.hashCode()) * 31) + this.value.hashCode();
    }

    public String toString() {
        return this.f237id + ": value=" + this.value;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(this.f237id);
        parcel.writeString(this.description);
        parcel.writeString(this.value);
    }
}
