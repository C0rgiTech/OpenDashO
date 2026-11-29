package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.support.validation.BooleanComparison;
import com.preemptive.dasho.support.validation.Preconditions;
import java.io.Serializable;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public abstract class RangeBound<C extends Comparable>
implements Comparable<RangeBound<C>>,
Serializable {
    @NullableDecl
    public final C endpointValue;
    private static final long serialVersionUID = 0L;

    public RangeBound(@NullableDecl C param1) {
        this.endpointValue = param1;
    }

    public abstract boolean isLessThan(C var1);

    public abstract void describeAsLowerBound(StringBuilder var1);

    public abstract void describeAsUpperBound(StringBuilder var1);

    @Override
    public int compareTo(RangeBound<C> param1) {
        if (param1 == RangeBound.withUpperBound()) {
            return 1;
        }
        if (param1 == RangeBound.withLowerBound()) {
            return -1;
        }
        int v2 = Range.compare(this.endpointValue, param1.endpointValue);
        if (v2 == 0) {
            return BooleanComparison.compare(this instanceof BelowValue, param1 instanceof BelowValue);
        }
        return v2;
    }

    public boolean equals(Object param1) {
        if (!(param1 instanceof RangeBound)) return false;
        RangeBound v2 = (RangeBound)param1;
        try {
            int v3 = this.compareTo(v2);
            if (v3 != 0) return false;
            return true;
        }
        catch (ClassCastException classCastException) {}
        return false;
    }

    public abstract int hashCode();

    public static <C extends Comparable> RangeBound<C> withUpperBound() {
        return (RangeBound<C>)(RangeBound<?>)BelowAll.INSTANCE;
    }

    public static <C extends Comparable> RangeBound<C> withLowerBound() {
        return (RangeBound<C>)(RangeBound<?>)AboveAll.INSTANCE;
    }

    public static <C extends Comparable> RangeBound<C> aboveValue(C param0) {
        return new AboveValue<C>(param0);
    }

    public static <C extends Comparable> RangeBound<C> belowValue(C param0) {
        return new BelowValue<C>(param0);
    }

    private static final class BelowValue<C extends Comparable>
    extends RangeBound<C> {
        private static final long serialVersionUID = 0L;

        public BelowValue(C param1) {
            super((C)Preconditions.checkNotNull(param1));
        }

        @Override
        public final boolean isLessThan(C param1) {
            if (Range.compare(this.endpointValue, param1) >= 0) return false;
            return true;
        }

        @Override
        public final void describeAsLowerBound(StringBuilder param1) {
            param1.append('(').append(this.endpointValue);
        }

        @Override
        public final void describeAsUpperBound(StringBuilder param1) {
            param1.append(this.endpointValue).append(']');
        }

        @Override
        public int hashCode() {
            return ~this.endpointValue.hashCode();
        }

        public String toString() {
            return "/" + this.endpointValue + "\\";
        }
    }

    private static final class AboveValue<C extends Comparable>
    extends RangeBound<C> {
        private static final long serialVersionUID = 0L;

        public AboveValue(C param1) {
            super((C)Preconditions.checkNotNull(param1));
        }

        @Override
        public final boolean isLessThan(C param1) {
            if (Range.compare(this.endpointValue, param1) > 0) return false;
            return true;
        }

        @Override
        public final void describeAsLowerBound(StringBuilder param1) {
            param1.append('[').append(this.endpointValue);
        }

        @Override
        public final void describeAsUpperBound(StringBuilder param1) {
            param1.append(this.endpointValue).append(')');
        }

        @Override
        public int hashCode() {
            return this.endpointValue.hashCode();
        }

        public String toString() {
            return "\\" + this.endpointValue + "/";
        }
    }

    private static final class AboveAll
    extends RangeBound<Comparable<?>> {
        private static final AboveAll INSTANCE = new AboveAll();
        private static final long serialVersionUID = 0L;

        private AboveAll() {
            super(null);
        }

        @Override
        public final boolean isLessThan(Comparable<?> param1) {
            return false;
        }

        @Override
        public final void describeAsLowerBound(StringBuilder param1) {
            throw new AssertionError();
        }

        @Override
        public final void describeAsUpperBound(StringBuilder param1) {
            param1.append("+\u221e)");
        }

        @Override
        public int compareTo(RangeBound<Comparable<?>> param1) {
            return param1 == this ? 0 : 1;
        }

        @Override
        public int hashCode() {
            return System.identityHashCode(this);
        }

        public String toString() {
            return "+\u221e";
        }
    }

    private static final class BelowAll
    extends RangeBound<Comparable<?>> {
        private static final BelowAll INSTANCE = new BelowAll();
        private static final long serialVersionUID = 0L;

        private BelowAll() {
            super(null);
        }

        @Override
        public final boolean isLessThan(Comparable<?> param1) {
            return true;
        }

        @Override
        public final void describeAsLowerBound(StringBuilder param1) {
            param1.append("(-\u221e");
        }

        @Override
        public final void describeAsUpperBound(StringBuilder param1) {
            throw new AssertionError();
        }

        @Override
        public int compareTo(RangeBound<Comparable<?>> param1) {
            return param1 == this ? 0 : -1;
        }

        @Override
        public int hashCode() {
            return System.identityHashCode(this);
        }

        public String toString() {
            return "-\u221e";
        }
    }
}
