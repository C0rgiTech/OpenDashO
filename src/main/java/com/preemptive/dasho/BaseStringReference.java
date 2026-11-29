package com.preemptive.dasho;

import com.preemptive.dasho.BaseReference;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PackageName;
import com.preemptive.dasho.SmaliTypeFormatter;

public abstract class BaseStringReference
extends BaseReference
implements PackageName {
    @Override
    public int hashCode() {
        return this.getName().hashCode();
    }

    @Override
    public boolean equals(Object param1) {
        if (param1 != null) {
            if (param1 instanceof PackageName) {
                return this.getName().equals(((PackageName)param1).getName());
            }
            if (param1 instanceof CharSequence) {
                return this.getName().equals(param1.toString());
            }
        }
        return false;
    }

    @Override
    public int compareTo(@NonNull CharSequence param1) {
        return this.getName().compareTo(param1.toString());
    }

    @Override
    public int length() {
        return this.getName().length();
    }

    @Override
    public char charAt(int param1) {
        return this.getName().charAt(param1);
    }

    @Override
    public CharSequence subSequence(int param1, int param2) {
        return this.getName().subSequence(param1, param2);
    }

    @Override
    @NonNull
    public String toString() {
        return SmaliTypeFormatter.INSTANCE.formatQuoted(this);
    }
}

