package com.preemptive.dasho;

import com.preemptive.dasho.ComparatorIterable;
import com.preemptive.dasho.Ordering;
import com.preemptive.dasho.Preconditions;
import java.util.Comparator;
import java.util.SortedSet;

public final class OrderingEquivalences {
    /*
     * WARNING - void declaration
     * Enabled aggressive block sorting
     */
   public static boolean equivalentTo(Comparator<?> param0, Iterable<?> param1) {
      Preconditions.checkNotNull(param0);
      Preconditions.checkNotNull(param1);
      Comparator v2;
      if (param1 instanceof SortedSet) {
         v2 = orderingOf((SortedSet)param1);
      } else {
         if (!(param1 instanceof ComparatorIterable)) {
            return false;
         }

         v2 = ((ComparatorIterable)param1).comparator();
      }

      return param0.equals(v2);
   }

    @SuppressWarnings("unchecked")
    public static <E> Comparator<? super E> orderingOf(SortedSet<E> param0) {
        Comparator v1 = param0.comparator();
        if (v1 == null) {
            v1 = Ordering.natural();
        }
        return (Comparator<? super E>)v1;
    }
}

