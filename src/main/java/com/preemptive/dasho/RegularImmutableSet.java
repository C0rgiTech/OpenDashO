package com.preemptive.dasho;

import com.preemptive.dasho.HashMixers;
import com.preemptive.dasho.ImmutableHashSet;
import com.preemptive.dasho.ImmutableList;
import com.preemptive.dasho.UnmodifiableIterator;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public final class RegularImmutableSet<E>
extends ImmutableHashSet<E> {
    public static final RegularImmutableSet<Object> EMPTY = new RegularImmutableSet(new Object[0], 0, null, 0, 0);
    public final transient Object[] elements;
    public final transient Object[] table;
    private final transient int mask;
    private final transient int hashCode;
    private final transient int size;

    public RegularImmutableSet(Object[] param1, int param2, Object[] param3, int param4, int param5) {
        this.elements = param1;
        this.table = param3;
        this.mask = param4;
        this.hashCode = param2;
        this.size = param5;
    }

    @Override
    public boolean contains(@NullableDecl Object param1) {
        Object v4;
        Object[] v2 = this.table;
        if (param1 == null) return false;
        if (v2 == null) {
            return false;
        }
        int v3 = HashMixers.hash(param1);
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v3;
            }
            if ((v4 = v2[v3 &= this.mask]) != null) continue;
            return false;
        } while (!v4.equals(param1));
        return true;
    }

    @Override
    public int size() {
        return this.size;
    }

    @Override
    public UnmodifiableIterator<E> iterator() {
        return this.asList().iterator();
    }

    @Override
    public final Object[] toArray2() {
        return this.elements;
    }

    @Override
    public final int getOffset() {
        return 0;
    }

    @Override
    public final int hashCode2() {
        return this.size;
    }

    @Override
    public final int copyInto(Object[] param1, int param2) {
        System.arraycopy(this.elements, 0, param1, param2, this.size);
        return param2 + this.size;
    }

    @Override
    public final boolean isEmpty() {
        return false;
    }

    @Override
    public int hashCode() {
        return this.hashCode;
    }

    @Override
    public final boolean isHashCodeFast() {
        return true;
    }
}

