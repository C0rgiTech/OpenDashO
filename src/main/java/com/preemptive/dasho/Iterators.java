package com.preemptive.dasho;

import com.preemptive.dasho.AbstractIterator;
import com.preemptive.dasho.Function;
import com.preemptive.dasho.HashHelper;
import com.preemptive.dasho.ImmutableListIterator;
import com.preemptive.dasho.ObjectEquality;
import com.preemptive.dasho.PeekableIterator;
import com.preemptive.dasho.Preconditions;
import com.preemptive.dasho.Preconditions5;
import com.preemptive.dasho.Predicate;
import com.preemptive.dasho.SubListView2;
import com.preemptive.dasho.TransformingIterator;
import com.preemptive.dasho.UnmodifiableIterator;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Comparator;
import java.util.Deque;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.PriorityQueue;
import java.util.Queue;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public final class Iterators {
    public static <T> UnmodifiableIterator<T> emptyIterator() {
        return Iterators.emptyListIterator();
    }

    public static <T> ImmutableListIterator<T> emptyListIterator() {
        return (ImmutableListIterator<T>)(ImmutableListIterator<?>)ArrayItr.listIterator;
    }

    public static int size(Iterator<?> param0) {
        long v1 = 0L;
        while (param0.hasNext()) {
            param0.next();
            ++v1;
        }
        return HashHelper.hashLong(v1);
    }

    public static boolean elementsEqual(Iterator<?> param0, Iterator<?> param1) {
        while (param0.hasNext()) {
            Object v3;
            if (!param1.hasNext()) {
                return false;
            }
            var v2 = param0.next();
            if (ObjectEquality.equal(v2, v3 = param1.next())) continue;
            return false;
        }
        if (param1.hasNext()) return false;
        return true;
    }

    public static String toString(Iterator<?> param0) {
        StringBuilder v1 = new StringBuilder().append('[');
        boolean v2 = true;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                v2 = false;
                v1.append(param0.next());
            }
            if (!param0.hasNext()) {
                return v1.append(']').toString();
            }
            if (v2) continue;
            v1.append(", ");
        }
    }

    public static <T> boolean addAll(Collection<T> param0, Iterator<? extends T> param1) {
        Preconditions.checkNotNull(param0);
        Preconditions.checkNotNull(param1);
        boolean v2 = false;
        while (param1.hasNext()) {
            v2 |= param0.add(param1.next());
        }
        return v2;
    }

    public static <T> Iterator<T> cycle(Iterator<? extends Iterator<? extends T>> param0) {
        return new ConcatenatedIterator(param0);
    }

    public static <T> UnmodifiableIterator<T> filter(final Iterator<T> param0, final Predicate<? super T> param1) {
        Preconditions.checkNotNull(param0);
        Preconditions.checkNotNull(param1);
        return new AbstractIterator<T>(){

            @Override
            public T computeNext() {
                while (param0.hasNext()) {
                    var v1 = param0.next();
                    if (!param1.test(v1)) continue;
                    return v1;
                }
                return this.endOfData();
            }
        };
    }

    public static <T> boolean anyMatch(Iterator<T> param0, Predicate<? super T> param1) {
        if (Iterators.indexOf(param0, param1) == -1) return false;
        return true;
    }

    public static <T> int indexOf(Iterator<T> param0, Predicate<? super T> param1) {
        Preconditions.checkNotNullWithMessage(param1, "predicate");
        int v2 = 0;
        while (param0.hasNext()) {
            T v3 = param0.next();
            if (param1.test(v3)) {
                return v2;
            }
            ++v2;
        }
        return -1;
    }

    public static <F, T> Iterator<T> transform(Iterator<F> param0, final Function<? super F, ? extends T> param1) {
        Preconditions.checkNotNull(param1);
        return new TransformingIterator<F, T>(param0){

            @Override
            public final T apply(F param12) {
                return param1.apply(param12);
            }
        };
    }

    @NullableDecl
    public static <T> T getNextOrDefault(Iterator<? extends T> param0, @NullableDecl T param1) {
        T t;
        if (param0.hasNext()) {
            t = param0.next();
            return t;
        }
        t = param1;
        return t;
    }

    public static <T> T getOnlyElement(Iterator<T> param0) {
        T v1;
        do {
            v1 = param0.next();
        } while (param0.hasNext());
        return v1;
    }

    public static <T> Iterator<T> limit(final Iterator<T> param0, final int param1) {
        Preconditions.checkNotNull(param0);
        Preconditions.checkStateWithError(param1 >= 0, "limit is negative");
        return new Iterator<T>(){
            private int index;

            @Override
            public boolean hasNext() {
                return this.index < param1 && param0.hasNext();
            }

            @Override
            public T next() {
                if (!this.hasNext()) {
                    throw new NoSuchElementException();
                }
                ++this.index;
                return param0.next();
            }

            @Override
            public void remove() {
                param0.remove();
            }
        };
    }

    public static <T> UnmodifiableIterator<T> singletonIterator(final @NullableDecl T param0) {
        return new UnmodifiableIterator<T>(){
            public boolean done;

            @Override
            public boolean hasNext() {
                if (this.done) return false;
                return true;
            }

            @Override
            public T next() {
                if (this.done) {
                    throw new NoSuchElementException();
                }
                this.done = true;
                return param0;
            }
        };
    }

    public static <T> PeekableIterator<T> peekingIterator(Iterator<? extends T> param0) {
        if (param0 instanceof PeekingIteratorImpl) {
            PeekingIteratorImpl v1 = (PeekingIteratorImpl)param0;
            return v1;
        }
        return new PeekingIteratorImpl<T>(param0);
    }

    public static <T> UnmodifiableIterator<T> mergeSorted(Iterable<? extends Iterator<? extends T>> param0, Comparator<? super T> param1) {
        Preconditions.checkNotNullWithMessage(param0, "iterators");
        Preconditions.checkNotNullWithMessage(param1, "comparator");
        return new MergedIterator<T>(param0, param1);
    }

    public static <T> ListIterator<T> toListIterator(Iterator<T> param0) {
        return (ListIterator)param0;
    }

    private static class ConcatenatedIterator<T>
    implements Iterator<T> {
        @NullableDecl
        private Iterator<? extends T> metaIterator;
        private Iterator<? extends T> currentIterator = Iterators.emptyIterator();
        private Iterator<? extends Iterator<? extends T>> topIterator;
        @NullableDecl
        private Deque<Iterator<? extends Iterator<? extends T>>> stack;

        public ConcatenatedIterator(Iterator<? extends Iterator<? extends T>> param1) {
            this.topIterator = Preconditions.checkNotNull(param1);
        }

        @NullableDecl
        private final Iterator<? extends Iterator<? extends T>> nextIterator() {
            while (true) {
                if (this.topIterator == null || !this.topIterator.hasNext()) {
                    if (this.stack == null || this.stack.isEmpty()) {
                        return null;
                    }
                } else {
                    return this.topIterator;
                }
                this.topIterator = this.stack.removeFirst();
            }
        }

        @Override
        public boolean hasNext() {
            while (!Preconditions.checkNotNull(this.currentIterator).hasNext()) {
                this.topIterator = this.nextIterator();
                if (this.topIterator == null) {
                    return false;
                }
                this.currentIterator = this.topIterator.next();
                if (!(this.currentIterator instanceof ConcatenatedIterator)) continue;
                ConcatenatedIterator v1 = (ConcatenatedIterator)this.currentIterator;
                this.currentIterator = v1.currentIterator;
                if (this.stack == null) {
                    this.stack = new ArrayDeque<Iterator<? extends Iterator<? extends T>>>();
                }
                this.stack.addFirst(this.topIterator);
                if (v1.stack != null) {
                    while (!v1.stack.isEmpty()) {
                        this.stack.addFirst((Iterator<? extends Iterator<? extends T>>)v1.stack.removeLast());
                    }
                }
                this.topIterator = v1.topIterator;
            }
            return true;
        }

        @Override
        public T next() {
            if (this.hasNext()) {
                this.metaIterator = this.currentIterator;
                return this.currentIterator.next();
            }
            throw new NoSuchElementException();
        }

        @Override
        public void remove() {
            Preconditions5.checkState(this.metaIterator != null);
            this.metaIterator.remove();
            this.metaIterator = null;
        }
    }

    private static class MergedIterator<T>
    extends UnmodifiableIterator<T> {
        public final Queue<PeekableIterator<T>> queue;

        public MergedIterator(Iterable<? extends Iterator<? extends T>> param1, final Comparator<? super T> param2) {
            Comparator v3 = new Comparator<PeekableIterator<T>>(){

                @Override
                public int compare(PeekableIterator<T> param1, PeekableIterator<T> param22) {
                    return param2.compare(param1.peek(), param22.peek());
                }
            };
            this.queue = new PriorityQueue<PeekableIterator<T>>(2, v3);
            for (Iterator<? extends T> v5 : param1) {
                if (!v5.hasNext()) continue;
                this.queue.add(Iterators.peekingIterator(v5));
            }
        }

        @Override
        public boolean hasNext() {
            if (this.queue.isEmpty()) return false;
            return true;
        }

        @Override
        public T next() {
            PeekableIterator<T> v1 = this.queue.remove();
            T v2 = v1.next();
            if (v1.hasNext()) {
                this.queue.add(v1);
            }
            return v2;
        }
    }

    private static class PeekingIteratorImpl<E>
    implements PeekableIterator<E> {
        private final Iterator<? extends E> iterator;
        private boolean peeked;
        @NullableDecl
        private E top;

        public PeekingIteratorImpl(Iterator<? extends E> param1) {
            this.iterator = Preconditions.checkNotNull(param1);
        }

        @Override
        public boolean hasNext() {
            if (this.peeked) return true;
            if (!this.iterator.hasNext()) return false;
            return true;
        }

        @Override
        public E next() {
            if (!this.peeked) {
                return this.iterator.next();
            }
            E v1 = this.top;
            this.peeked = false;
            this.top = null;
            return v1;
        }

        @Override
        public void remove() {
            Preconditions.checkArgumentWithError(!this.peeked, "Can't remove after you've peeked at next");
            this.iterator.remove();
        }

        @Override
        public E peek() {
            if (!this.peeked) {
                this.top = this.iterator.next();
                this.peeked = true;
            }
            return this.top;
        }
    }

    private static final class ArrayItr<T>
    extends SubListView2<T> {
        public static final ImmutableListIterator<Object> listIterator = new ArrayItr<Object>(new Object[0], 0, 0, 0);
        private final T[] array;
        private final int position;

        public ArrayItr(T[] param1, int param2, int param3, int param4) {
            super(param3, param4);
            this.array = param1;
            this.position = param2;
        }

        public T get(int param1) {
            return this.array[this.position + param1];
        }
    }
}

