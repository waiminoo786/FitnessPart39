package com.brightcove.player.drm;

/* loaded from: classes2.dex */
public final class CustomerRightsTokenConfig {
    private final OutputProtection outputProtection;

    public static CustomerRightsTokenConfig empty() {
        return new Builder().build();
    }

    private CustomerRightsTokenConfig(OutputProtection outputProtection) {
        this.outputProtection = outputProtection;
    }

    public static class Builder {
        private OutputProtection outputProtection = null;

        public Builder setOutputProtection(OutputProtection outputProtection) {
            this.outputProtection = outputProtection;
            return this;
        }

        public CustomerRightsTokenConfig build() {
            return new CustomerRightsTokenConfig(this.outputProtection);
        }
    }

    public OutputProtection getOutputProtection() {
        return this.outputProtection;
    }
}
