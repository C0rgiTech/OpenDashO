package com.preemptive.dasho;

import com.preemptive.dasho.BaseReference;
import com.preemptive.dasho.DexReference;
import com.preemptive.dasho.DiagnosticMessage2;
import com.preemptive.dasho.FieldReference2;
import com.preemptive.dasho.HashHelper;
import com.preemptive.dasho.IndexedTypeItem;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.SmaliTypeFormatter;

public abstract class BaseMethodHandleReference
extends BaseReference
implements IndexedTypeItem {
    @Override
    public int hashCode() {
        int v1 = this.getMethodHandleType();
        v1 = v1 * 31 + this.getMemberReference().hashCode();
        return v1;
    }

    @Override
    public boolean equals(Object param1) {
        if (param1 != null && param1 instanceof IndexedTypeItem) {
            IndexedTypeItem v2 = (IndexedTypeItem)param1;
            return this.getMethodHandleType() == v2.getMethodHandleType() && this.getMemberReference().equals(v2.getMemberReference());
        }
        return false;
    }

    @Override
    public int compareTo(@NonNull IndexedTypeItem param1) {
        int v2 = HashHelper.compareInts(this.getMethodHandleType(), param1.getMethodHandleType());
        if (v2 != 0) {
            return v2;
        }
        DexReference v3 = this.getMemberReference();
        if (v3 instanceof FieldReference2) {
            if (!(param1.getMemberReference() instanceof FieldReference2)) {
                return -1;
            }
        } else {
            if (!(param1.getMemberReference() instanceof DiagnosticMessage2)) {
                return 1;
            }
            return ((DiagnosticMessage2)v3).compareTo((DiagnosticMessage2)param1.getMemberReference());
        }
        return ((FieldReference2)v3).compareTo((FieldReference2)param1.getMemberReference());
    }

    public String toString() {
        return SmaliTypeFormatter.INSTANCE.formatCallSite(this);
    }
}

