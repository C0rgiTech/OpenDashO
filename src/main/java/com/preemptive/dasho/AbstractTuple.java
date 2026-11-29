package com.preemptive.dasho;

import com.preemptive.dasho.BaseReference;
import com.preemptive.dasho.DiagnosticLocation;
import com.preemptive.dasho.SmaliTypeFormatter;

public abstract class AbstractTuple
extends BaseReference
implements DiagnosticLocation {
    @Override
    public int hashCode() {
        int v1 = this.getCode().hashCode();
        v1 = v1 * 31 + this.getSeverity().hashCode();
        v1 = v1 * 31 + this.getDescriptor().hashCode();
        v1 = v1 * 31 + this.getLocation().hashCode();
        v1 = v1 * 31 + this.getEntryList().hashCode();
        return v1;
    }

    @Override
    public boolean equals(Object param1) {
        if (param1 == null) return false;
        if (!(param1 instanceof DiagnosticLocation)) return false;
        DiagnosticLocation v2 = (DiagnosticLocation)param1;
        if (!this.getSeverity().equals(v2.getSeverity())) return false;
        if (!this.getDescriptor().equals(v2.getDescriptor())) return false;
        if (!this.getLocation().equals(v2.getLocation())) return false;
        if (!this.getEntryList().equals(v2.getEntryList())) return false;
        return true;
    }

    public String toString() {
        return SmaliTypeFormatter.INSTANCE.formatMethodHandle(this);
    }
}

