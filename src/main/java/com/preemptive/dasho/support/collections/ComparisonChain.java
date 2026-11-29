package com.preemptive.dasho.support.collections;

import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public abstract class ComparisonChain {
    private static final ComparisonChain ACTIVE = new ComparisonChain(){

        public ComparisonChain compare(Comparable param1, Comparable param2) {
            return this.forSign(param1.compareTo(param2));
        }

        public final ComparisonChain forSign(int param1) {
            ComparisonChain comparisonChain;
            if (param1 < 0) {
                comparisonChain = LESS;
                return comparisonChain;
            }
            if (param1 > 0) {
                comparisonChain = GREATER;
                return comparisonChain;
            }
            comparisonChain = ACTIVE;
            return comparisonChain;
        }

        @Override
        public int result() {
            return 0;
        }
    };
    private static final ComparisonChain LESS = new TerminalChain(-1);
    private static final ComparisonChain GREATER = new TerminalChain(1);

    private ComparisonChain() {
    }

    public static ComparisonChain active() {
        return ACTIVE;
    }

    public abstract ComparisonChain compare(Comparable<?> var1, Comparable<?> var2);

    public abstract int result();

    private static final class TerminalChain
    extends ComparisonChain {
        public final int ordering;

        public TerminalChain(int param1) {
            super();
            this.ordering = param1;
        }

        public ComparisonChain compare(@NullableDecl Comparable param1, @NullableDecl Comparable param2) {
            return this;
        }

        @Override
        public int result() {
            return this.ordering;
        }
    }
}
