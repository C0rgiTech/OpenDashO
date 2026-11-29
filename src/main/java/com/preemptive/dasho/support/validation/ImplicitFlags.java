package com.preemptive.dasho.support.validation;

public class ImplicitFlags {
    private final boolean firstImplicit;
    private final boolean secondImplicit;

    public ImplicitFlags(boolean param1, boolean param2) {
        this.firstImplicit = param1;
        this.secondImplicit = param2;
    }

    public boolean isFirstImplicit() {
        return this.firstImplicit;
    }

    public String toString() {
        return "implicit=[" + this.firstImplicit + ", " + this.secondImplicit + "]";
    }
}
