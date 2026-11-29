package com.preemptive.dasho;

import com.preemptive.dasho.BaseReference;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.TypeName;
import javax.annotation.Nullable;

public abstract class BaseCharSequenceReference
extends BaseReference
implements TypeName {
    @Override
    public int hashCode() {
        return this.getClassName().hashCode();
    }

    @Override
    public boolean equals(@Nullable Object param1) {
        if (param1 != null && param1 instanceof TypeName) {
            return this.getClassName().equals(((TypeName)param1).getClassName());
        }
        return false;
    }

    @Override
    public int compareTo(@NonNull CharSequence param1) {
        return this.getClassName().compareTo(param1.toString());
    }

    @Override
    public int length() {
        return this.getClassName().length();
    }

    @Override
    public char charAt(int param1) {
        return this.getClassName().charAt(param1);
    }

    @Override
    public CharSequence subSequence(int param1, int param2) {
        return this.getClassName().subSequence(param1, param2);
    }

    @Override
    @NonNull
    public String toString() {
        return this.getClassName();
    }
}

