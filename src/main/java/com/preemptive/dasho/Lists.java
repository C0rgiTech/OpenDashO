package com.preemptive.dasho;

import com.preemptive.dasho.CollectionUtils;
import com.preemptive.dasho.Function;
import com.preemptive.dasho.HashHelper;
import com.preemptive.dasho.Iterators;
import com.preemptive.dasho.ObjectEquality;
import com.preemptive.dasho.Preconditions;
import com.preemptive.dasho.Preconditions5;
import com.preemptive.dasho.TransformingListIterator;
import java.io.Serializable;
import java.util.AbstractList;
import java.util.AbstractSequentialList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.RandomAccess;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public final class Lists {
    public static <E> ArrayList<E> newArrayList() {
        return new ArrayList();
    }

    @SafeVarargs
    public static <E> ArrayList<E> newArrayListFromArray(E ... param0) {
        Preconditions.checkNotNull(param0);
        int v1 = Lists.computeCapacity(param0.length);
        ArrayList v2 = new ArrayList(v1);
        Collections.addAll(v2, param0);
        return v2;
    }

    public static <E> ArrayList<E> newArrayListFromIterable(Iterable<? extends E> param0) {
        ArrayList<E> arrayList;
        Preconditions.checkNotNull(param0);
        if (param0 instanceof Collection) {
            arrayList = new ArrayList<E>(CollectionUtils.asCollection(param0));
            return arrayList;
        }
        arrayList = Lists.newArrayListFromIterator(param0.iterator());
        return arrayList;
    }

    public static <E> ArrayList<E> newArrayListFromIterator(Iterator<? extends E> param0) {
        ArrayList<E> v1 = Lists.newArrayList();
        Iterators.addAll(v1, param0);
        return v1;
    }

    public static int computeCapacity(int param0) {
        Preconditions5.checkNonnegative(param0, "arraySize");
        return HashHelper.hashLong(5L + (long)param0 + (long)(param0 / 10));
    }

    public static <F, T> List<T> transformList(List<F> param0, Function<? super F, ? extends T> param1) {
        AbstractList abstractList;
        if (param0 instanceof RandomAccess) {
            abstractList = new TransformingRandomAccessList<F, T>(param0, param1);
            return abstractList;
        }
        abstractList = new TransformingSequentialList<F, T>(param0, param1);
        return abstractList;
    }

    public static boolean containsReference(List<?> param0, @NullableDecl Object param1) {
        if (param1 == Preconditions.checkNotNull(param0)) {
            return true;
        }
        if (!(param1 instanceof List)) {
            return false;
        }
        List v2 = (List)param1;
        int v3 = param0.size();
        if (v3 != v2.size()) {
            return false;
        }
        if (!(param0 instanceof RandomAccess) || !(v2 instanceof RandomAccess)) {
            return Iterators.elementsEqual(param0.iterator(), v2.iterator());
        }
        int v4 = 0;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v4;
            }
            if (v4 < v3) continue;
            return true;
        } while (ObjectEquality.equal(param0.get(v4), v2.get(v4)));
        return false;
    }

    public static int indexOf(List<?> param0, @NullableDecl Object param1) {
        if (param0 instanceof RandomAccess) {
            return Lists.lastIndexOf(param0, param1);
        }
        ListIterator<?> v2 = param0.listIterator();
        do {
            if (v2.hasNext()) continue;
            return -1;
        } while (!ObjectEquality.equal(param1, v2.next()));
        return v2.previousIndex();
    }

    private static int lastIndexOf(List<?> param0, @NullableDecl Object param1) {
        int v2 = param0.size();
        if (param1 == null) {
            for (int v3 = 0; v3 < v2; ++v3) {
                if (param0.get(v3) != null) continue;
                return v3;
            }
            return -1;
        }
        for (int v3 = 0; v3 < v2; ++v3) {
            if (!param1.equals(param0.get(v3))) continue;
            return v3;
        }
        return -1;
    }

    public static int indexOfPredicate(List<?> param0, @NullableDecl Object param1) {
        if (param0 instanceof RandomAccess) {
            return Lists.lastIndexOfPredicate(param0, param1);
        }
        ListIterator<?> v2 = param0.listIterator(param0.size());
        while (v2.hasPrevious()) {
            if (!ObjectEquality.equal(param1, v2.previous())) continue;
            return v2.nextIndex();
        }
        return -1;
    }

    private static int lastIndexOfPredicate(List<?> param0, @NullableDecl Object param1) {
        if (param1 != null) {
            for (int v2 = param0.size() - 1; v2 >= 0; v2 += -1) {
                if (!param1.equals(param0.get(v2))) continue;
                return v2;
            }
            return -1;
        }
        for (int v2 = param0.size() - 1; v2 >= 0; v2 += -1) {
            if (param0.get(v2) != null) continue;
            return v2;
        }
        return -1;
    }

    private static class TransformingRandomAccessList<F, T>
    extends AbstractList<T>
    implements RandomAccess,
    Serializable {
        public final List<F> fromList;
        public final Function<? super F, ? extends T> function;
        private static final long serialVersionUID = 0L;

        public TransformingRandomAccessList(List<F> param1, Function<? super F, ? extends T> param2) {
            this.fromList = Preconditions.checkNotNull(param1);
            this.function = Preconditions.checkNotNull(param2);
        }

        @Override
        public void clear() {
            this.fromList.clear();
        }

        public T get(int param1) {
            return this.function.apply(this.fromList.get(param1));
        }

        @Override
        public Iterator<T> iterator() {
            return this.listIterator();
        }

        @Override
        public ListIterator<T> listIterator(int param1) {
            return new TransformingListIterator<F, T>(this.fromList.listIterator(param1)){

                @Override
                public final T apply(F param1) {
                    return TransformingRandomAccessList.this.function.apply(param1);
                }
            };
        }

        @Override
        public boolean isEmpty() {
            return this.fromList.isEmpty();
        }

        @Override
        public T remove(int param1) {
            return this.function.apply(this.fromList.remove(param1));
        }

        @Override
        public int size() {
            return this.fromList.size();
        }
    }

    private static class TransformingSequentialList<F, T>
    extends AbstractSequentialList<T>
    implements Serializable {
        public final List<F> fromList;
        public final Function<? super F, ? extends T> function;
        private static final long serialVersionUID = 0L;

        public TransformingSequentialList(List<F> param1, Function<? super F, ? extends T> param2) {
            this.fromList = Preconditions.checkNotNull(param1);
            this.function = Preconditions.checkNotNull(param2);
        }

        @Override
        public void clear() {
            this.fromList.clear();
        }

        @Override
        public int size() {
            return this.fromList.size();
        }

        @Override
        public ListIterator<T> listIterator(int param1) {
            return new TransformingListIterator<F, T>(this.fromList.listIterator(param1)){

                @Override
                public final T apply(F param1) {
                    return TransformingSequentialList.this.function.apply(param1);
                }
            };
        }
    }
}

