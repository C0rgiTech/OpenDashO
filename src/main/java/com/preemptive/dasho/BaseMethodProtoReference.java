package com.preemptive.dasho;

import com.preemptive.dasho.BaseReference;
import com.preemptive.dasho.IterableComparisonUtils;
import com.preemptive.dasho.NameListComparator;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Ordering;
import com.preemptive.dasho.QualifiedName;
import com.preemptive.dasho.SmaliTypeFormatter;
import javax.annotation.Nullable;

public abstract class BaseMethodProtoReference
extends BaseReference
implements QualifiedName {
    @Override
    public int hashCode() {
        int v1 = this.getName().hashCode();
        return v1 * 31 + this.getQualifiers().hashCode();
    }

    @Override
    public boolean equals(@Nullable Object param1) {
        if (!(param1 instanceof QualifiedName)) return false;
        QualifiedName v2 = (QualifiedName)param1;
        if (!this.getName().equals(v2.getName())) return false;
        if (!NameListComparator.areSameNames(this.getQualifiers(), v2.getQualifiers())) return false;
        return true;
    }

    @Override
    public int compareTo(@NonNull QualifiedName param1) {
        int v2 = this.getName().compareTo(param1.getName());
        if (v2 != 0) {
            return v2;
        }
        return IterableComparisonUtils.compareWithComparator(Ordering.usingToString(), this.getQualifiers(), param1.getQualifiers());
    }

    public String toString() {
        return SmaliTypeFormatter.INSTANCE.formatPrototype(this);
    }
}

