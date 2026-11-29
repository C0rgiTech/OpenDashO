package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.support.io.PathSpec2;
import java.util.Objects;

public abstract class AbstractDebugItemView
implements PathSpec2 {
    @Override
    public int compareTo(PathSpec2 param1) {
        int v2 = this.getGroup().ordinal() - param1.getGroup().ordinal();
        if (v2 != 0) {
            return v2;
        }
        v2 = param1.getMatcherIndex() - this.getMatcherIndex();
        if (v2 != 0) {
            return v2;
        }
        v2 = this.getDeclaration().compareTo(param1.getDeclaration());
        if (v2 == 0) {
            return this.getClass().getName().compareTo(param1.getClass().getName());
        }
        return v2;
    }

    public final boolean equals(Object param1) {
        if (this == param1) {
            return true;
        }
        if (param1 == null) {
            return false;
        }
        if (this.getClass() != param1.getClass()) {
            return false;
        }
        if (this.compareTo((AbstractDebugItemView)param1) != 0) return false;
        return true;
    }

    public final int hashCode() {
        return Objects.hash(this.getGroup().ordinal(), this.getMatcherIndex(), this.getDeclaration(), this.getClass().getName());
    }

    public String toString() {
        return String.format("%s@%s{%s}", this.getClass().getSimpleName(), Integer.toHexString(this.hashCode()), this.getDeclaration());
    }
}
