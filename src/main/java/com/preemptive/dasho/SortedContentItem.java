package com.preemptive.dasho;

import com.preemptive.dasho.AnnotatedMember;
import com.preemptive.dasho.HashHelper;
import com.preemptive.dasho.IterableComparisonUtils;
import java.util.Comparator;

public abstract class SortedContentItem
implements AnnotatedMember {
    public static final Comparator<? super AnnotatedMember> comparator = new Comparator<AnnotatedMember>(){

        @Override
        public int compare(AnnotatedMember param1, AnnotatedMember param2) {
            return param1.getTypeDescriptor().compareTo(param2.getTypeDescriptor());
        }
    };

    @Override
    public int hashCode() {
        int v1 = this.getAnnotationIndex();
        v1 = v1 * 31 + this.getTypeDescriptor().hashCode();
        return v1 * 31 + this.getElementValues().hashCode();
    }

    @Override
    public boolean equals(Object param1) {
        if (param1 instanceof AnnotatedMember) {
            AnnotatedMember v2 = (AnnotatedMember)param1;
            return this.getAnnotationIndex() == v2.getAnnotationIndex() && this.getTypeDescriptor().equals(v2.getTypeDescriptor()) && this.getElementValues().equals(v2.getElementValues());
        }
        return false;
    }

    @Override
    public int compareTo(AnnotatedMember param1) {
        int v2 = HashHelper.compareInts(this.getAnnotationIndex(), param1.getAnnotationIndex());
        if (v2 != 0) {
            return v2;
        }
        v2 = this.getTypeDescriptor().compareTo(param1.getTypeDescriptor());
        if (v2 != 0) {
            return v2;
        }
        return IterableComparisonUtils.compareSortedCollections(this.getElementValues(), param1.getElementValues());
    }
}

