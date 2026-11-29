package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.support.collections.ContiguousSet;
import com.preemptive.dasho.support.collections.Ordering;
import com.preemptive.dasho.support.collections.OrderingEquivalences;
import com.preemptive.dasho.support.validation.Preconditions;
import com.preemptive.dasho.support.collections.UniqueCollection;
import com.preemptive.dasho.support.collections.UnmodifiableIterator;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public final class ImmutableSortedList<E>
extends ContiguousSet<E> {
    public static final ImmutableSortedList<Comparable> EMPTY = new ImmutableSortedList(ImmutableList.asList2(), Ordering.natural());
    public final transient ImmutableList<E> comparator;

    public ImmutableSortedList(ImmutableList<E> param1, Comparator<? super E> param2) {
        super(param2);
        this.comparator = param1;
    }

    @Override
    public final Object[] toArray2() {
        return this.comparator.toArray2();
    }

    @Override
    public final int getOffset() {
        return this.comparator.getOffset();
    }

    @Override
    public final int hashCode2() {
        return this.comparator.hashCode2();
    }

    @Override
    public UnmodifiableIterator<E> iterator() {
        return this.comparator.iterator();
    }

    @Override
    public UnmodifiableIterator<E> descendingIterator() {
        return this.comparator.reverse().iterator();
    }

    @Override
    public int size() {
        return this.comparator.size();
    }

    @Override
    public boolean contains(@NullableDecl Object param1) {
        boolean bl;
        try {
            bl = param1 != null && this.indexOf(param1) >= 0;
        }
        catch (ClassCastException classCastException) {
            return false;
        }
        return bl;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
   public boolean containsAll(Collection<?> param1) {
      if (param1 instanceof UniqueCollection) {
         param1 = ((UniqueCollection)param1).asSet();
      }

      if (OrderingEquivalences.equivalentTo(this.comparator(), param1) && param1.size() > 1) {
         var v2 = this.iterator();
         var v3 = param1.iterator();
         if (!v2.hasNext()) {
            return false;
         } else {
            var v4 = v3.next();
            var v5 = v2.next();

            try {
               while (true) {
                  int v6 = ContiguousSet.compareWith(this.comparator(), v5, v4);
                  if (v6 < 0) {
                     if (!v2.hasNext()) {
                        return false;
                     }

                     v5 = v2.next();
                  } else if (v6 == 0) {
                     if (!v3.hasNext()) {
                        return true;
                     }

                     v4 = v3.next();
                  } else if (v6 > 0) {
                     return false;
                  }
               }
            } catch (ClassCastException | NullPointerException var7) {
               return false;
            }
         }
      } else {
         return super.containsAll(param1);
      }
   }

    private final int indexOf(Object param1) throws ClassCastException {
        return Collections.binarySearch(this.comparator, param1, this.comparator());
    }

    @Override
    public final boolean isEmpty() {
        return this.comparator.isEmpty();
    }

    @Override
    public final int copyInto(Object[] param1, int param2) {
        return this.comparator.copyInto(param1, param2);
    }

    @Override
    public boolean equals(@NullableDecl Object param1) {
        if (param1 == this) {
            return true;
        }
        if (!(param1 instanceof Set)) {
            return false;
        }
        Set v2 = (Set)param1;
        if (this.size() != v2.size()) {
            return false;
        }
        if (this.isEmpty()) {
            return true;
        }
        if (!OrderingEquivalences.equivalentTo(this.comparator(), v2)) return this.containsAll(v2);
        Iterator v3 = v2.iterator();
        try {
            Object v6;
            Object v5;
            Iterator v4 = this.iterator();
            do {
                if (!v4.hasNext()) return true;
                v5 = v4.next();
                v6 = v3.next();
                if (v6 == null) return false;
            } while (ContiguousSet.compareWith(this.comparator(), v5, v6) == 0);
            return false;
        }
        catch (NoSuchElementException runtimeException) {
            return false;
        }
        catch (ClassCastException runtimeException) {
            // empty catch block
        }
        return false;
    }

    @Override
    public E first() {
        if (this.isEmpty()) {
            throw new NoSuchElementException();
        }
        return this.comparator.get(0);
    }

    @Override
    public E last() {
        if (this.isEmpty()) {
            throw new NoSuchElementException();
        }
        return this.comparator.get(this.size() - 1);
    }

    @Override
    public E lower(E param1) {
        E e;
        int v2 = this.countOf(param1, false) - 1;
        if (v2 == -1) {
            e = null;
            return e;
        }
        e = this.comparator.get(v2);
        return e;
    }

    @Override
    public E floor(E param1) {
        E e;
        int v2 = this.countOf(param1, true) - 1;
        if (v2 == -1) {
            e = null;
            return e;
        }
        e = this.comparator.get(v2);
        return e;
    }

    @Override
    public E ceiling(E param1) {
        E e;
        int v2 = this.binarySearch(param1, true);
        if (v2 == this.size()) {
            e = null;
            return e;
        }
        e = this.comparator.get(v2);
        return e;
    }

    @Override
    public E higher(E param1) {
        E e;
        int v2 = this.binarySearch(param1, false);
        if (v2 == this.size()) {
            e = null;
            return e;
        }
        e = this.comparator.get(v2);
        return e;
    }

    @Override
    public final ContiguousSet<E> headSet2(E param1, boolean param2) {
        return this.subList(0, this.countOf(param1, param2));
    }

    public final int countOf(E param1, boolean param2) {
        int v3 = Collections.binarySearch(this.comparator, Preconditions.checkNotNull(param1), this.comparator());
        if (v3 >= 0) {
        } else {
            return ~v3;
        }
        return param2 ? v3 + 1 : v3;
    }

    @Override
    public final ContiguousSet<E> addRange(E param1, boolean param2, E param3, boolean param4) {
        return this.tailSet2(param1, param2).headSet2(param3, param4);
    }

    @Override
    public final ContiguousSet<E> tailSet2(E param1, boolean param2) {
        return this.subList(this.binarySearch(param1, param2), this.size());
    }

    public final int binarySearch(E param1, boolean param2) {
        int n;
        int v3 = Collections.binarySearch(this.comparator, Preconditions.checkNotNull(param1), this.comparator());
        if (v3 < 0) return ~v3;
        if (param2) {
            n = v3;
            return n;
        }
        n = v3 + 1;
        return n;
    }

    @Override
    public final Comparator<Object> comparator() {
        return (Comparator<Object>)super.comparator;
    }

    public final ImmutableSortedList<E> subList(int param1, int param2) {
        if (param1 == 0 && param2 == this.size()) {
            return this;
        }
        if (param1 < param2) {
            return new ImmutableSortedList<E>(this.comparator.subList(param1, param2), super.comparator);
        }
        return ImmutableSortedList.createDescendingSet((Comparator)this.comparator);
    }

    public final int indexOfElement(@NullableDecl Object param1) {
        int v2;
        if (param1 == null) {
            return -1;
        }
        try {
            v2 = Collections.binarySearch(this.comparator, param1, this.comparator());
        }
        catch (ClassCastException classCastException) {
            return -1;
        }
        if (v2 < 0) return -1;
        int n = v2;
        return n;
    }

    @Override
    public ImmutableList<E> asList() {
        return this.comparator;
    }

    @Override
    public final ContiguousSet<E> createEmpty() {
        ImmutableSortedList immutableSortedList;
        Comparator v1 = Collections.reverseOrder(this.comparator());
        if (this.isEmpty()) {
            immutableSortedList = ImmutableSortedList.createDescendingSet(v1);
            return immutableSortedList;
        }
        immutableSortedList = new ImmutableSortedList<E>(this.comparator.reverse(), v1);
        return immutableSortedList;
    }
}
