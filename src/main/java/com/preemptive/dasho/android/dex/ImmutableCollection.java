package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.support.collections.ArrayAllocator;
import com.preemptive.dasho.support.validation.Preconditions;
import com.preemptive.dasho.support.validation.Preconditions4;
import com.preemptive.dasho.support.validation.Preconditions5;
import com.preemptive.dasho.support.collections.UnmodifiableIterator;
import java.io.Serializable;
import java.util.AbstractCollection;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public abstract class ImmutableCollection<E>
extends AbstractCollection<E>
implements Serializable {
    private static final Object[] EMPTY_ARRAY = new Object[0];

    @Override
    public abstract UnmodifiableIterator<E> iterator();

    @Override
    public final Object[] toArray() {
        return this.toArray(EMPTY_ARRAY);
    }

    @Override
    public final <T> T[] toArray(T[] param1) {
        Preconditions.checkNotNull(param1);
        int v2 = this.size();
        if (param1.length < v2) {
            Object[] v3 = this.toArray2();
            if (v3 != null) {
                return ArrayAllocator.copyOfRange(v3, this.getOffset(), this.hashCode2(), param1);
            }
            param1 = Preconditions4.checkElementsNotNull(param1, v2);
        } else if (param1.length > v2) {
            param1[v2] = null;
        }
        this.copyInto(param1, 0);
        return param1;
    }

    public Object[] toArray2() {
        return null;
    }

    public int getOffset() {
        throw new UnsupportedOperationException();
    }

    public int hashCode2() {
        throw new UnsupportedOperationException();
    }

    @Override
    public abstract boolean contains(@NullableDecl Object var1);

    @Override
    @Deprecated
    public final boolean add(E param1) {
        throw new UnsupportedOperationException();
    }

    @Override
    @Deprecated
    public final boolean remove(Object param1) {
        throw new UnsupportedOperationException();
    }

    @Override
    @Deprecated
    public final boolean addAll(Collection<? extends E> param1) {
        throw new UnsupportedOperationException();
    }

    @Override
    @Deprecated
    public final boolean removeAll(Collection<?> param1) {
        throw new UnsupportedOperationException();
    }

    @Override
    @Deprecated
    public final boolean retainAll(Collection<?> param1) {
        throw new UnsupportedOperationException();
    }

    @Override
    @Deprecated
    public final void clear() {
        throw new UnsupportedOperationException();
    }

    public ImmutableList<E> asList() {
        ImmutableList immutableList;
        if (this.isEmpty()) {
            immutableList = ImmutableList.asList2();
            return immutableList;
        }
        immutableList = ImmutableList.constructList(this.toArray());
        return immutableList;
    }

    @Override
    public abstract boolean isEmpty();

    public int copyInto(Object[] param1, int param2) {
        Iterator v3 = this.iterator();
        while (v3.hasNext()) {
            var v4 = v3.next();
            param1[param2++] = v4;
        }
        return param2;
    }

    public Object writeReplace() {
        return new ImmutableList.ListSerialForm(this.toArray());
    }

    public static abstract class ArrayCollectionBuilder<E>
    extends Builder<E> {
        public Object[] contents;
        public int size;
        public boolean forceCopy;

        public ArrayCollectionBuilder(int param1) {
            Preconditions5.checkNonnegative(param1, "initialCapacity");
            this.contents = new Object[param1];
            this.size = 0;
        }

        private final void ensureCapacity(int param1) {
            if (this.contents.length < param1) {
                this.contents = Arrays.copyOf(this.contents, ArrayCollectionBuilder.expandedCapacity((int)this.contents.length, (int)param1));
                this.forceCopy = false;
            } else if (this.forceCopy) {
                this.contents = (Object[])this.contents.clone();
                this.forceCopy = false;
            }
        }

        public ArrayCollectionBuilder<E> add(E param1) {
            Preconditions.checkNotNull(param1);
            this.ensureCapacity(this.size + 1);
            this.contents[this.size++] = param1;
            return this;
        }

        public Builder<E> addAll(E ... param1) {
            Preconditions4.checkVarargs(param1);
            this.ensureCapacity(this.size + param1.length);
            System.arraycopy(param1, 0, this.contents, this.size, param1.length);
            this.size += param1.length;
            return this;
        }
    }

    public static abstract class Builder<E> {
        public static int expandedCapacity(int param0, int param1) {
            if (param1 < 0) {
                throw new AssertionError((Object)"cannot store more than MAX_VALUE elements");
            }
            int v2 = param0 + (param0 >> 1) + 1;
            if (v2 < param1) {
                v2 = Integer.highestOneBit(param1 - 1) << 1;
            }
            if (v2 >= 0) return v2;
            return Integer.MAX_VALUE;
        }

        public abstract Builder<E> add(E var1);

        public Builder<E> addAllIterator(Iterator<? extends E> param1) {
            while (param1.hasNext()) {
                this.add(param1.next());
            }
            return this;
        }
    }
}
