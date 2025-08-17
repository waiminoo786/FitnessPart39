package com.brightcove.player.edge;

import android.text.TextUtils;
import com.brightcove.player.model.BrightcoveError;
import com.brightcove.player.util.Objects;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

/* loaded from: classes2.dex */
public final class CatalogError implements BrightcoveError {
    private static final String EMPTY = "";

    @SerializedName(BrightcoveError.ERROR_CODE)
    @Expose
    private final String mCatalogErrorCode;

    @SerializedName(BrightcoveError.ERROR_SUBCODE)
    @Expose
    private final String mCatalogErrorSubcode;
    private final Throwable mError;

    @SerializedName("message")
    @Expose
    private final String mMessage;

    private CatalogError() {
        this(new Builder());
    }

    private CatalogError(Builder builder) {
        this.mError = builder.error;
        this.mCatalogErrorCode = builder.catalogErrorCode;
        this.mCatalogErrorSubcode = builder.catalogErrorSubcode;
        this.mMessage = builder.message;
    }

    static class Builder {
        private String catalogErrorCode = "";
        private String catalogErrorSubcode = "";
        private String message = "";
        private Throwable error = null;

        Builder() {
        }

        Builder setCatalogErrorCode(String str) {
            this.catalogErrorCode = (String) Objects.requireNonNull(str, "Catalog error code cannot be null");
            return this;
        }

        Builder setCatalogErrorSubcode(String str) {
            this.catalogErrorSubcode = (String) Objects.requireNonNull(str, "Catalog error subcode cannot be null");
            return this;
        }

        Builder setMessage(String str) {
            this.message = (String) Objects.requireNonNull(str, "Message cannot be null");
            return this;
        }

        Builder setError(Throwable th) {
            this.error = th;
            return this;
        }

        CatalogError build() {
            Throwable th;
            if (TextUtils.isEmpty(this.message) && (th = this.error) != null && th.getLocalizedMessage() != null) {
                this.message = this.error.getLocalizedMessage();
            }
            return new CatalogError(this);
        }
    }

    @Override // com.brightcove.player.model.BrightcoveError
    public BrightcoveError.ErrorCode getErrorCode() {
        return BrightcoveError.ErrorCode.CATALOG_ERROR;
    }

    @Override // com.brightcove.player.model.BrightcoveError
    public String getMessage() {
        return this.mMessage;
    }

    @Override // com.brightcove.player.model.BrightcoveError
    public Throwable getThrowable() {
        return this.mError;
    }

    public String getCatalogErrorCode() {
        return this.mCatalogErrorCode;
    }

    public String getCatalogErrorSubcode() {
        return this.mCatalogErrorSubcode;
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        CatalogError catalogError = (CatalogError) obj;
        return this.mCatalogErrorCode.equals(catalogError.mCatalogErrorCode) && this.mCatalogErrorSubcode.equals(catalogError.mCatalogErrorSubcode) && this.mMessage.equals(catalogError.mMessage) && java.util.Objects.equals(this.mError, catalogError.mError);
    }

    public int hashCode() {
        return java.util.Objects.hash(this.mCatalogErrorCode, this.mCatalogErrorSubcode, this.mMessage, this.mError);
    }

    public String toString() {
        return "CatalogError{CatalogErrorCode='" + this.mCatalogErrorCode + "', CatalogErrorSubcode='" + this.mCatalogErrorSubcode + "', Message='" + this.mMessage + "', Throwable=" + this.mError + '}';
    }
}
