package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.support.collections.ArrayBackedList;
import com.preemptive.dasho.support.collections.Iterables;
import com.preemptive.dasho.support.collections.Lists;
import com.preemptive.dasho.support.validation.Preconditions;
import com.preemptive.dasho.support.validation.Preconditions4;
import com.preemptive.dasho.support.collections.SubListView2;
import com.preemptive.dasho.support.collections.UnmodifiableIterator;
import java.io.Serializable;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.RandomAccess;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public abstract class ImmutableList<E>
extends ImmutableCollection<E>
implements List<E>,
RandomAccess {
    private static final ImmutableListIterator<Object> EMPTY = new ListIterator<Object>(ArrayBackedList.EMPTY_INSTANCE, 0);

    public static <E> ImmutableList<E> asList2() {
        return (ImmutableList<E>)(ImmutableList<?>)ArrayBackedList.EMPTY_INSTANCE;
    }

    public static <E> ImmutableList<E> ofOne(E param0) {
        return ImmutableList.asImmutableList(param0);
    }

    public static <E> ImmutableList<E> ofTwo(E param0, E param1) {
        return ImmutableList.asImmutableList(param0, param1);
    }

    public static <E> ImmutableList<E> copyOfCollection(Collection<? extends E> param0) {
        ImmutableList immutableList;
        if (!(param0 instanceof ImmutableCollection)) return ImmutableList.asImmutableList(param0.toArray());
        ImmutableList v1 = ((ImmutableCollection)param0).asList();
        if (v1.isEmpty()) {
            immutableList = ImmutableList.constructList(v1.toArray());
            return immutableList;
        }
        immutableList = v1;
        return immutableList;
    }

    public static <E> ImmutableList<E> copyOfIterator(Iterator<? extends E> param0) {
        if (!param0.hasNext()) {
            return ImmutableList.asList2();
        }
        E v1 = param0.next();
        if (param0.hasNext()) {
            return ((Builder)((Builder)new Builder().add((Object)v1)).addAllIterator(param0)).build();
        }
        return ImmutableList.ofOne(v1);
    }

    public static <E> ImmutableList<E> copyOfArray(E[] param0) {
        ImmutableList<E> immutableList;
        if (param0.length == 0) {
            immutableList = ImmutableList.asList2();
            return immutableList;
        }
        immutableList = ImmutableList.asImmutableList((Object[])param0.clone());
        return immutableList;
    }

    public static <E> ImmutableList<E> sortedCopyOf(Comparator<? super E> param0, Iterable<? extends E> param1) {
        Preconditions.checkNotNull(param0);
        Object[] v2 = Iterables.toArray(param1);
        Preconditions4.checkVarargs(v2);
        Arrays.sort(v2, 0, v2.length, (Comparator)param0);
        return ImmutableList.constructList(v2);
    }

    private static <E> ImmutableList<E> asImmutableList(Object ... param0) {
        return ImmutableList.constructList(Preconditions4.checkVarargs(param0));
    }

    public static <E> ImmutableList<E> constructList(Object[] param0) {
        return ImmutableList.copyOfArrayRange(param0, param0.length);
    }

    public static <E> ImmutableList<E> copyOfArrayRange(Object[] param0, int param1) {
        if (param1 == 0) {
            return ImmutableList.asList2();
        }
        return new ArrayBackedList(param0, param1);
    }

    @Override
    public UnmodifiableIterator<E> iterator() {
        return this.listIterator();
    }

    @Override
    public ImmutableListIterator<E> listIterator() {
        return this.listIterator(0);
    }

    @Override
    public ImmutableListIterator<E> listIterator(int param1) {
        Preconditions.checkPositionIndex(param1, this.size());
        if (this.isEmpty()) {
            return (ImmutableListIterator<E>)EMPTY;
        }
        return new ListIterator(this, param1);
    }

    @Override
    public int indexOf(@NullableDecl Object param1) {
        if (param1 == null) {
            return -1;
        }
        int n = Lists.indexOf(this, param1);
        return n;
    }

    @Override
    public int lastIndexOf(@NullableDecl Object param1) {
        if (param1 == null) {
            return -1;
        }
        int n = Lists.indexOfPredicate(this, param1);
        return n;
    }

    @Override
    public boolean contains(@NullableDecl Object param1) {
        if (this.indexOf(param1) < 0) return false;
        return true;
    }

    @Override
    public ImmutableList<E> subList(int param1, int param2) {
        Preconditions.checkPositionIndexes(param1, param2, this.size());
        int v3 = param2 - param1;
        if (v3 == this.size()) {
            return this;
        }
        if (v3 == 0) {
            return ImmutableList.asList2();
        }
        return this.subList2(param1, param2);
    }

    public final ImmutableList<E> subList2(int param1, int param2) {
        return new SubListView(param1, param2 - param1);
    }

    @Override
    @Deprecated
    public final boolean addAll(int param1, Collection<? extends E> param2) {
        throw new UnsupportedOperationException();
    }

    @Override
    @Deprecated
    public final E set(int param1, E param2) {
        throw new UnsupportedOperationException();
    }

    @Override
    @Deprecated
    public final void add(int param1, E param2) {
        throw new UnsupportedOperationException();
    }

    @Override
    @Deprecated
    public final E remove(int param1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public final ImmutableList<E> asList() {
        return this;
    }

    @Override
    public int copyInto(Object[] param1, int param2) {
        int v3 = this.size();
        int v4 = 0;
        while (v4 < v3) {
            param1[param2 + v4] = this.get(v4);
            ++v4;
        }
        return param2 + v3;
    }

    public ImmutableList<E> reverse() {
        ImmutableList immutableList;
        if (this.size() <= 1) {
            immutableList = this;
            return immutableList;
        }
        immutableList = new ReverseImmutableList(this);
        return immutableList;
    }

    @Override
    public boolean equals(@NullableDecl Object param1) {
        return Lists.containsReference(this, param1);
    }

    @Override
    public int hashCode() {
        int v1 = 1;
        int v2 = this.size();
        int v3 = 0;
        while (v3 < v2) {
            v1 = 31 * v1 + this.get(v3).hashCode();
            v1 = ~(~v1);
            ++v3;
        }
        return v1;
    }

    @Override
    public final Object writeReplace() {
        return new ListSerialForm(this.toArray());
    }

    public static final class Builder<E>
    extends ImmutableCollection.ArrayCollectionBuilder<E> {
        public Builder() {
            this(4);
        }

        public Builder(int param1) {
            super(param1);
        }

        public Builder<E> add(E param1) {
            super.add(param1);
            return this;
        }

        public Builder<E> addAllArray(E ... param1) {
            super.addAll(param1);
            return this;
        }

        @Override
        public Builder<E> addAllIterator(Iterator<? extends E> param1) {
            super.addAllIterator(param1);
            return this;
        }

        public ImmutableList<E> build() {
            this.forceCopy = true;
            return ImmutableList.copyOfArrayRange(this.contents, this.size);
        }
    }

    public static class ListSerialForm
    implements Serializable {
        public final Object[] contents;
        private static final long serialVersionUID = 0L;

        public ListSerialForm(Object[] param1) {
            this.contents = param1;
        }

        public final Object readResolve() {
            return ImmutableList.copyOfArray(this.contents);
        }
    }

    private static class ReverseImmutableList<E>
    extends ImmutableList<E> {
        private final transient ImmutableList<E> forwardList;

        public ReverseImmutableList(ImmutableList<E> param1) {
            this.forwardList = param1;
        }

        private final int reverseIndex(int param1) {
            return this.size() - 1 - param1;
        }

        private final int reversePosition(int param1) {
            return this.size() - param1;
        }

        @Override
        public ImmutableList<E> reverse() {
            return this.forwardList;
        }

        @Override
        public boolean contains(@NullableDecl Object param1) {
            return this.forwardList.contains(param1);
        }

        @Override
        public int indexOf(@NullableDecl Object param1) {
            int v2 = this.forwardList.lastIndexOf(param1);
            if (v2 < 0) return -1;
            int n = this.reverseIndex(v2);
            return n;
        }

        @Override
        public int lastIndexOf(@NullableDecl Object param1) {
            int v2 = this.forwardList.indexOf(param1);
            return v2 >= 0 ? this.reverseIndex(v2) : -1;
        }

        @Override
        public ImmutableList<E> subList(int param1, int param2) {
            Preconditions.checkPositionIndexes(param1, param2, this.size());
            return ((ImmutableList)this.forwardList.subList(this.reversePosition(param2), this.reversePosition(param1))).reverse();
        }

        public E get(int param1) {
            Preconditions.checkElementIndex(param1, this.size());
            return this.forwardList.get(this.reverseIndex(param1));
        }

        @Override
        public int size() {
            return this.forwardList.size();
        }

        @Override
        public final boolean isEmpty() {
            return this.forwardList.isEmpty();
        }
    }

    public class SubListView
    extends ImmutableList<E> {
        public final transient int offset;
        public final transient int size;

        public SubListView(int param2, int param3) {
            this.offset = param2;
            this.size = param3;
        }

        @Override
        public int size() {
            return this.size;
        }

        @Override
        public final Object[] toArray2() {
            return ImmutableList.this.toArray2();
        }

        @Override
        public final int getOffset() {
            return ImmutableList.this.getOffset() + this.offset;
        }

        @Override
        public final int hashCode2() {
            return ImmutableList.this.getOffset() + this.offset + this.size;
        }

        public E get(int param1) {
            Preconditions.checkElementIndex(param1, this.size);
            return ImmutableList.this.get(param1 + this.offset);
        }

        @Override
        public ImmutableList<E> subList(int param1, int param2) {
            Preconditions.checkPositionIndexes(param1, param2, this.size);
            return ImmutableList.this.subList(param1 + this.offset, param2 + this.offset);
        }

        @Override
        public final boolean isEmpty() {
            return true;
        }
    }

    public static class ListIterator<E>
    extends SubListView2<E> {
        private final ImmutableList<E> list;

        public ListIterator(ImmutableList<E> param1, int param2) {
            super(param1.size(), param2);
            this.list = param1;
        }

        public E get(int param1) {
            return this.list.get(param1);
        }
    }
}
