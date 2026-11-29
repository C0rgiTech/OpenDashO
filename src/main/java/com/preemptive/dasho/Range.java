package com.preemptive.dasho;

import com.preemptive.dasho.ComparisonChain;
import com.preemptive.dasho.Function;
import com.preemptive.dasho.Ordering;
import com.preemptive.dasho.Preconditions;
import com.preemptive.dasho.Predicate;
import com.preemptive.dasho.RangeBound;
import com.preemptive.dasho.SerializableRange;
import java.io.Serializable;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public final class Range<C extends Comparable>
extends SerializableRange
implements Predicate<C>,
Serializable {
    private static final Range<Comparable> ALL = new Range(RangeBound.withUpperBound(), RangeBound.withLowerBound());
    public final RangeBound<C> lowerBound;
    public final RangeBound<C> upperBound;
    private static final long serialVersionUID = 0L;

    public static <C extends Comparable<?>> Function<Range<C>, RangeBound<C>> lowerBoundFn() {
        return (Function<Range<C>, RangeBound<C>>)(Function<?, ?>)LowerBoundFunction.INSTANCE;
    }

    public static <C extends Comparable<?>> Ordering<Range<C>> upperBoundFn() {
        return (Ordering<Range<C>>)(Ordering<?>)UpperBoundFunction.INSTANCE;
    }

    public static <C extends Comparable<?>> Range<C> create(RangeBound<C> param0, RangeBound<C> param1) {
        return new Range<C>(param0, param1);
    }

    public static <C extends Comparable<?>> Range<C> closed(C param0, C param1) {
        return Range.create(RangeBound.aboveValue(param0), RangeBound.belowValue(param1));
    }

    public static <C extends Comparable<?>> Range<C> open(C param0, C param1) {
        return Range.create(RangeBound.belowValue(param0), RangeBound.belowValue(param1));
    }

    public static <C extends Comparable<?>> Range<C> upTo(C param0) {
        return Range.create(RangeBound.withUpperBound(), RangeBound.belowValue(param0));
    }

    public static <C extends Comparable<?>> Range<C> downTo(C param0) {
        return Range.create(RangeBound.aboveValue(param0), RangeBound.withLowerBound());
    }

    public static <C extends Comparable<?>> Range<C> all() {
        return (Range<C>)(Range<?>)ALL;
    }

    private Range(RangeBound<C> param1, RangeBound<C> param2) {
        this.lowerBound = Preconditions.checkNotNull(param1);
        this.upperBound = Preconditions.checkNotNull(param2);
        if (param1.compareTo(param2) > 0 || param1 == RangeBound.withLowerBound() || param2 == RangeBound.withUpperBound()) {
            throw new IllegalArgumentException("Invalid range: " + Range.toString(param1, param2));
        }
    }

    public boolean isEmpty() {
        return this.lowerBound.equals(this.upperBound);
    }

    public boolean encloses(C param1) {
        Preconditions.checkNotNull(param1);
        return this.lowerBound.isLessThan(param1) && !this.upperBound.isLessThan(param1);
    }

    @Deprecated
    public boolean contains(C param1) {
        return this.encloses(param1);
    }

    @Override
   public boolean test(C param1) {
      return this.contains(param1);
   }

   public boolean isConnected(Range<C> param1) {
        if (this.lowerBound.compareTo(param1.upperBound) > 0) return false;
        if (param1.lowerBound.compareTo(this.upperBound) > 0) return false;
        return true;
    }

    public Range<C> intersection(Range<C> param1) {
        int v2 = this.lowerBound.compareTo(param1.lowerBound);
        int v3 = this.upperBound.compareTo(param1.upperBound);
        if (v2 >= 0 && v3 <= 0) {
            return this;
        }
        if (v2 <= 0 && v3 >= 0) {
            return param1;
        }
        RangeBound<C> v4 = v2 >= 0 ? this.lowerBound : param1.lowerBound;
        RangeBound<C> v5 = v3 <= 0 ? this.upperBound : param1.upperBound;
        return Range.create(v4, v5);
    }

    @Override
    public boolean equals(@NullableDecl Object param1) {
        if (!(param1 instanceof Range)) return false;
        Range v2 = (Range)param1;
        if (!this.lowerBound.equals(v2.lowerBound)) return false;
        if (!this.upperBound.equals(v2.upperBound)) return false;
        return true;
    }

    public int hashCode() {
        return this.lowerBound.hashCode() * 31 + this.upperBound.hashCode();
    }

    public String toString() {
        return Range.toString(this.lowerBound, this.upperBound);
    }

    private static String toString(RangeBound<?> param0, RangeBound<?> param1) {
        StringBuilder v2 = new StringBuilder(16);
        param0.describeAsLowerBound(v2);
        v2.append("..");
        param1.describeAsUpperBound(v2);
        return v2.toString();
    }

    public final Object readResolve() {
        if (this.equals(ALL)) {
            return Range.all();
        }
        return this;
    }

    public static int compare(Comparable param0, Comparable param1) {
        return param0.compareTo(param1);
    }

    private static class UpperBoundFunction
    extends Ordering<Range<?>>
    implements Serializable {
        public static final Ordering<Range<?>> INSTANCE = new UpperBoundFunction();
        private static final long serialVersionUID = 0L;

        private UpperBoundFunction() {
        }

        @Override
        public int compare(Range<?> param1, Range<?> param2) {
            return ComparisonChain.active().compare(param1.lowerBound, param2.lowerBound).compare(param1.upperBound, param2.upperBound).result();
        }
    }

    public static class LowerBoundFunction
    implements Function<Range, RangeBound> {
        public static final LowerBoundFunction INSTANCE = new LowerBoundFunction();

        public RangeBound apply(Range param1) {
            return param1.lowerBound;
        }
    }
}

