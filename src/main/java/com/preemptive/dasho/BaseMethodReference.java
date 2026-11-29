package com.preemptive.dasho;

import com.preemptive.dasho.BaseReference;
import com.preemptive.dasho.DiagnosticMessage2;
import com.preemptive.dasho.IterableComparisonUtils;
import com.preemptive.dasho.NameListComparator;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Ordering;
import com.preemptive.dasho.SmaliTypeFormatter;
import javax.annotation.Nullable;

public abstract class BaseMethodReference
extends BaseReference
implements DiagnosticMessage2 {
    @Override
    public int hashCode() {
        int v1 = this.getDeclaringClass().hashCode();
        v1 = v1 * 31 + this.getArtifactId().hashCode();
        v1 = v1 * 31 + this.getSeverityName().hashCode();
        return v1 * 31 + this.getParameterTypes().hashCode();
    }

    @Override
    public boolean equals(@Nullable Object param1) {
        DiagnosticMessage2 v2;
        if (param1 != null && param1 instanceof DiagnosticMessage2) {
            v2 = (DiagnosticMessage2)param1;
        } else {
            return false;
        }
        return this.getDeclaringClass().equals(v2.getDeclaringClass()) && this.getArtifactId().equals(v2.getArtifactId()) && this.getSeverityName().equals(v2.getSeverityName()) && NameListComparator.areSameNames(this.getParameterTypes(), v2.getParameterTypes());
    }

    @Override
    public int compareTo(@NonNull DiagnosticMessage2 param1) {
        int v2 = this.getDeclaringClass().compareTo(param1.getDeclaringClass());
        if (v2 != 0) {
            return v2;
        }
        v2 = this.getArtifactId().compareTo(param1.getArtifactId());
        if (v2 != 0) {
            return v2;
        }
        v2 = this.getSeverityName().compareTo(param1.getSeverityName());
        if (v2 == 0) {
            return IterableComparisonUtils.compareWithComparator(Ordering.usingToString(), this.getParameterTypes(), param1.getParameterTypes());
        }
        return v2;
    }

    public String toString() {
        return SmaliTypeFormatter.INSTANCE.formatMethodReference(this);
    }
}

