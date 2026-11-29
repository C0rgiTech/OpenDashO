package com.preemptive.dasho;

import com.google.errorprone.annotations.concurrent.LazyInit;
import com.preemptive.dasho.ComparatorIterable;
import com.preemptive.dasho.ImmutableHashSet;
import com.preemptive.dasho.ImmutableList;
import com.preemptive.dasho.ImmutableSet;
import com.preemptive.dasho.ImmutableSortedList;
import com.preemptive.dasho.Iterables;
import com.preemptive.dasho.Iterators;
import com.preemptive.dasho.Ordering;
import com.preemptive.dasho.OrderingEquivalences;
import com.preemptive.dasho.Preconditions;
import com.preemptive.dasho.Preconditions4;
import com.preemptive.dasho.UnmodifiableIterator;
import java.io.Serializable;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.NavigableSet;

public abstract class ContiguousSet<E>
extends ImmutableSet<E>
implements NavigableSet<E>,
ComparatorIterable<E> {
    public final transient Comparator<? super E> comparator;
    @LazyInit
    public transient ContiguousSet<E> emptySet;

    public static <E> ImmutableSortedList<E> createDescendingSet(Comparator<? super E> param0) {
        if (Ordering.natural().equals(param0)) {
            return (ImmutableSortedList<E>)(ImmutableSortedList)ImmutableSortedList.EMPTY;
        }
        return new ImmutableSortedList<E>(ImmutableList.asList2(), param0);
    }

    public static <E> ContiguousSet<E> copyOfSorted(Iterable<? extends E> param0) {
        Ordering v1 = Ordering.natural();
        return ContiguousSet.copyOfSortedIterable(v1, param0);
    }

    public static <E> ContiguousSet<E> copyOfCollection(Collection<? extends E> param0) {
        Ordering v1 = Ordering.natural();
        return ContiguousSet.copyOfRange(v1, param0);
    }

    public static <E> ContiguousSet<E> copyOfSortedIterable(Comparator<? super E> param0, Iterable<? extends E> param1) {
        Preconditions.checkNotNull(param0);
        boolean v2 = OrderingEquivalences.equivalentTo(param0, param1);
        if (v2 && param1 instanceof ContiguousSet) {
            ContiguousSet<E> v3 = (ContiguousSet<E>)(ContiguousSet)param1;
            if (!v3.isEmpty()) {
                return v3;
            }
        }
        Object[] v4 = Iterables.toArray(param1);
        return ContiguousSet.fromArray(param0, v4.length, (E[])v4);
    }

    public static <E> ContiguousSet<E> copyOfRange(Comparator<? super E> param0, Collection<? extends E> param1) {
        return ContiguousSet.copyOfSortedIterable(param0, param1);
    }

    public static <E> ContiguousSet<E> fromArray(Comparator<? super E> param0, int param1, E ... param2) {
        if (param1 == 0) {
            return ContiguousSet.createDescendingSet(param0);
        }
        Preconditions4.checkElements(param2, param1);
        Arrays.sort(param2, 0, param1, param0);
        int v3 = 1;
        int v4 = 1;
        while (true) {
            if (v4 >= param1) {
                Arrays.fill(param2, v3, param1, null);
                if (v3 >= param2.length / 2) return new ImmutableSortedList(ImmutableList.copyOfArrayRange(param2, v3), param0);
                param2 = Arrays.copyOf(param2, v3);
                return new ImmutableSortedList(ImmutableList.copyOfArrayRange(param2, v3), param0);
            }
            E v5 = param2[v4];
            E v6 = param2[v3 - 1];
            if (param0.compare(v5, v6) != 0) {
                param2[v3++] = v5;
            }
            ++v4;
        }
    }

    public final int compareElements(Object param1, Object param2) {
        return ContiguousSet.compareWith(this.comparator, param1, param2);
    }

    public static int compareWith(Comparator param0, Object param1, Object param2) {
        return param0.compare(param1, param2);
    }

    public ContiguousSet(Comparator<? super E> param1) {
        this.comparator = param1;
    }

    @Override
    public Comparator<? super E> comparator() {
        return this.comparator;
    }

    @Override
    public abstract UnmodifiableIterator<E> iterator();

    @Override
    public ContiguousSet<E> headSet(E param1) {
        return this.headSet(param1, false);
    }

    @Override
    public ContiguousSet<E> headSet(E param1, boolean param2) {
        return this.headSet2(Preconditions.checkNotNull(param1), param2);
    }

    @Override
    public ContiguousSet<E> subSet(E param1, E param2) {
        return this.subSet(param1, true, param2, false);
    }

    @Override
    public ContiguousSet<E> subSet(E param1, boolean param2, E param3, boolean param4) {
        Preconditions.checkNotNull(param1);
        Preconditions.checkNotNull(param3);
        Preconditions.checkArgument(this.comparator.compare(param1, param3) <= 0);
        return this.addRange(param1, param2, param3, param4);
    }

    @Override
    public ContiguousSet<E> tailSet(E param1) {
        return this.tailSet(param1, true);
    }

    @Override
    public ContiguousSet<E> tailSet(E param1, boolean param2) {
        return this.tailSet2(Preconditions.checkNotNull(param1), param2);
    }

    public abstract ContiguousSet<E> headSet2(E var1, boolean var2);

    public abstract ContiguousSet<E> addRange(E var1, boolean var2, E var3, boolean var4);

    public abstract ContiguousSet<E> tailSet2(E var1, boolean var2);

    @Override
    public E lower(E param1) {
        return Iterators.getNextOrDefault(this.headSet(param1, false).descendingIterator(), null);
    }

    @Override
    public E floor(E param1) {
        return Iterators.getNextOrDefault(this.headSet(param1, true).descendingIterator(), null);
    }

    @Override
    public E ceiling(E param1) {
        return Iterables.getLastOrDefault(this.tailSet(param1, true), null);
    }

    @Override
    public E higher(E param1) {
        return Iterables.getLastOrDefault(this.tailSet(param1, false), null);
    }

    @Override
    public E first() {
        return this.iterator().next();
    }

    @Override
    public E last() {
        return this.descendingIterator().next();
    }

    @Override
    @Deprecated
    public final E pollFirst() {
        throw new UnsupportedOperationException();
    }

    @Override
    @Deprecated
    public final E pollLast() {
        throw new UnsupportedOperationException();
    }

    @Override
    public ContiguousSet<E> descendingSet() {
        ContiguousSet<E> v1 = this.emptySet;
        if (v1 == null) {
            v1 = this.emptySet = this.createEmpty();
            v1.emptySet = this;
        }
        return v1;
    }

    public abstract ContiguousSet<E> createEmpty();

    @Override
    public abstract UnmodifiableIterator<E> descendingIterator();

    @Override
    public final Object writeReplace() {
        return new SerializedForm<E>(this.comparator, this.toArray());
    }

    private static class SerializedForm<E>
    implements Serializable {
        public final Comparator<? super E> comparator;
        public final Object[] elements;
        private static final long serialVersionUID = 0L;

        public SerializedForm(Comparator<? super E> param1, Object[] param2) {
            this.comparator = param1;
            this.elements = param2;
        }

        public final Object readResolve() {
            return new Builder<E>(this.comparator).addAll((E[])this.elements).build();
        }
    }

    public static final class Builder<E>
    extends ImmutableHashSet.Builder<E> {
        private final Comparator<? super E> comparator;

        public Builder(Comparator<? super E> param1) {
            this.comparator = Preconditions.checkNotNull(param1);
        }

        @Override
        public ContiguousSet.Builder<E> add(E param1) {
            super.add(param1);
            return this;
        }

        @Override
        public Builder<E> addAll(E ... param1) {
            super.addAll(param1);
            return this;
        }

        @Override
        public Builder<E> addAllIterator(Iterator<? extends E> param1) {
            super.addAllIterator(param1);
            return this;
        }

        @Override
        public ContiguousSet<E> build() {
            ImmutableCollection.ArrayCollectionBuilder<E> v0 = this;
            Object[] v1 = v0.contents;
            ContiguousSet<E> v2 = ContiguousSet.fromArray(this.comparator, v0.size, (E[])v1);
            v0.size = v2.size();
            v0.forceCopy = true;
            return v2;
        }
    }
}

