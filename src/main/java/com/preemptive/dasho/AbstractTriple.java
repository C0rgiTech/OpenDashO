package com.preemptive.dasho;

import com.preemptive.dasho.CompareToBuilder;
import java.io.Serializable;
import java.util.Objects;

public abstract class AbstractTriple<L, M, R>
implements Comparable<AbstractTriple<L, M, R>>,
Serializable {
    private static final long serialVersionUID = 1L;
    public static final AbstractTriple<?, ?, ?>[] EMPTY_ARRAY = new NullTriple[0];

    @Override
    public int compareTo(AbstractTriple<L, M, R> param1) {
        return new CompareToBuilder().appendObject(this.getLeft(), param1.getLeft()).appendObject(this.getMiddle(), param1.getMiddle()).appendObject(this.getRight(), param1.getRight()).toComparison();
    }

    public boolean equals(Object param1) {
        if (param1 == this) {
            return true;
        }
        if (!(param1 instanceof AbstractTriple)) return false;
        AbstractTriple v2 = (AbstractTriple)param1;
        if (!Objects.equals(this.getLeft(), v2.getLeft())) return false;
        if (!Objects.equals(this.getMiddle(), v2.getMiddle())) return false;
        if (!Objects.equals(this.getRight(), v2.getRight())) return false;
        return true;
    }

    public abstract L getLeft();

    public abstract M getMiddle();

    public abstract R getRight();

    public int hashCode() {
        return Objects.hashCode(this.getLeft()) ^ Objects.hashCode(this.getMiddle()) ^ Objects.hashCode(this.getRight());
    }

    public String toString() {
        return "(" + this.getLeft() + "," + this.getMiddle() + "," + this.getRight() + ")";
    }

    private static final class NullTriple<L, M, R>
    extends AbstractTriple<L, M, R> {
        private static final long serialVersionUID = 1L;

        @Override
        public L getLeft() {
            return null;
        }

        @Override
        public M getMiddle() {
            return null;
        }

        @Override
        public R getRight() {
            return null;
        }
    }
}

