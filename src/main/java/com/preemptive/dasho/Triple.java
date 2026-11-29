package com.preemptive.dasho;

import com.preemptive.dasho.AbstractTriple;

public final class Triple<L, M, R>
extends AbstractTriple<L, M, R> {
    public static final Triple<?, ?, ?>[] EMPTY_ARRAY = new Triple[0];
    private static final Triple NULL_TRIPLE = Triple.createTriple(null, null, null);
    private static final long serialVersionUID = 1L;
    public final L left;
    public final M middle;
    public final R right;

    public static <L, M, R> Triple<L, M, R> createTriple(L param0, M param1, R param2) {
        return new Triple<L, M, R>(param0, param1, param2);
    }

    public Triple(L param1, M param2, R param3) {
        this.left = param1;
        this.middle = param2;
        this.right = param3;
    }

    @Override
    public L getLeft() {
        return this.left;
    }

    @Override
    public M getMiddle() {
        return this.middle;
    }

    @Override
    public R getRight() {
        return this.right;
    }
}

