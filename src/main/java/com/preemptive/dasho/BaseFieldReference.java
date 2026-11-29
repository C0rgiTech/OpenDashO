package com.preemptive.dasho;

import com.preemptive.dasho.BaseReference;
import com.preemptive.dasho.FieldReference2;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.SmaliTypeFormatter;
import javax.annotation.Nullable;

public abstract class BaseFieldReference
extends BaseReference
implements FieldReference2 {
    @Override
    public int hashCode() {
        int v1 = this.getDefiningClass().hashCode();
        v1 = v1 * 31 + this.getName().hashCode();
        return v1 * 31 + this.getType().hashCode();
    }

    @Override
    public boolean equals(@Nullable Object param1) {
        if (!(param1 instanceof FieldReference2)) return false;
        FieldReference2 v2 = (FieldReference2)param1;
        if (!this.getDefiningClass().equals(v2.getDefiningClass())) return false;
        if (!this.getName().equals(v2.getName())) return false;
        if (!this.getType().equals(v2.getType())) return false;
        return true;
    }

    @Override
    public int compareTo(@NonNull FieldReference2 param1) {
        int v2 = this.getDefiningClass().compareTo(param1.getDefiningClass());
        if (v2 != 0) {
            return v2;
        }
        v2 = this.getName().compareTo(param1.getName());
        if (v2 == 0) {
            return this.getType().compareTo(param1.getType());
        }
        return v2;
    }

    public String toString() {
        return SmaliTypeFormatter.INSTANCE.formatFieldReference(this);
    }
}

