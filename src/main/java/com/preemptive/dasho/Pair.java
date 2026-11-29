package com.preemptive.dasho;

import com.preemptive.dasho.CompareToBuilder;
import com.preemptive.dasho.ImmutableEntry;
import java.io.Serializable;
import java.util.Map;
import java.util.Objects;

public abstract class Pair<L, R>
implements Map.Entry<L, R>,
Comparable<Pair<L, R>>,
Serializable {
    private static final long serialVersionUID = 4954918890077093841L;
    public static final Pair<?, ?>[] EMPTY_ARRAY = new EmptyPair[0];

    public static <L, R> Pair<L, R> createc9y(L param0, R param1) {
        return ImmutableEntry.createEntry(param0, param1);
    }

    @Override
    public int compareTo(Pair<L, R> param1) {
        return new CompareToBuilder().appendObject(this.getLeft(), param1.getLeft()).appendObject(this.getRight(), param1.getRight()).toComparison();
    }

    @Override
    public boolean equals(Object param1) {
        if (param1 == this) {
            return true;
        }
        if (!(param1 instanceof Map.Entry)) return false;
        Map.Entry v2 = (Map.Entry)param1;
        if (!Objects.equals(this.getKey(), v2.getKey())) return false;
        if (!Objects.equals(this.getValue(), v2.getValue())) return false;
        return true;
    }

    @Override
    public final L getKey() {
        return this.getLeft();
    }

    public abstract L getLeft();

    public abstract R getRight();

    @Override
    public R getValue() {
        return this.getRight();
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(this.getKey()) ^ Objects.hashCode(this.getValue());
    }

    public String toString() {
        return "(" + this.getLeft() + ',' + this.getRight() + ')';
    }

    private static final class EmptyPair<L, R>
    extends Pair<L, R> {
        private static final long serialVersionUID = 1L;

        @Override
        public L getLeft() {
            return null;
        }

        @Override
        public R getRight() {
            return null;
        }

        @Override
        public R setValue(R param1) {
            return null;
        }
    }
}

