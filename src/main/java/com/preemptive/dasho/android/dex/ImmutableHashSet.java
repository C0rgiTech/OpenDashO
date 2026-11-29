package com.preemptive.dasho.android.dex;

import com.google.errorprone.annotations.concurrent.LazyInit;
import com.preemptive.dasho.support.collections.HashMixers;
import com.preemptive.dasho.support.validation.Preconditions;
import com.preemptive.dasho.support.validation.Preconditions4;
import com.preemptive.dasho.support.collections.RegularImmutableSet;
import com.preemptive.dasho.support.collections.SetUtils;
import com.preemptive.dasho.support.collections.SingletonImmutableSet;
import com.preemptive.dasho.support.collections.UnmodifiableIterator;
import java.io.Serializable;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Set;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public abstract class ImmutableHashSet<E>
extends ImmutableCollection<E>
implements Set<E> {
    @LazyInit
    @NullableDecl
    private transient ImmutableList<E> EMPTY;

    public static <E> ImmutableHashSet<E> emptySet() {
        return (ImmutableHashSet<E>)(ImmutableHashSet<?>)RegularImmutableSet.EMPTY;
    }

    public static <E> ImmutableHashSet<E> ofSingle(E param0) {
        return new SingletonImmutableSet<E>(param0);
    }

   private static <E> ImmutableHashSet<E> constructFromArray(int param0, Object... param1) {
      switch (param0) {
         case 0:
            return emptySet();
         case 1:
            var var13 = param1[0];
            return ofSingle((E)var13);
         default:
            var v2 = spreadHashCode(param0);
            var v3 = new Object[v2];
            int v4 = v2 - 1;
            int v5 = 0;
            int v6 = 0;
            var v7 = 0;

            for (; v7 < param0; v7++) {
               var v8 = Preconditions4.checkNotNull(param1[v7], v7);
               int v9 = v8.hashCode();
               int v10 = HashMixers.mix32(v9);

               while (true) {
                  int v11 = v10 & v4;
                  var v12 = v3[v11];
                  if (v12 == null) {
                     param1[v6++] = v8;
                     v3[v11] = v8;
                     v5 += v9;
                     break;
                  }

                  if (v12.equals(v8)) {
                     break;
                  }

                  v10++;
               }
            }

            Arrays.fill(param1, v6, param0, null);
            if (v6 == 1) {
               var var15 = param1[0];
               return new SingletonImmutableSet<>((E)var15, v5);
            } else if (spreadHashCode(v6) < v2 / 2) {
               return constructFromArray(v6, param1);
            } else {
               var var14 = hasEqualElements(v6, param1.length) ? Arrays.copyOf(param1, v6) : param1;
               return new RegularImmutableSet<>(var14, v5, v3, v4, v6);
            }
      }
   }

    private static boolean hasEqualElements(int param0, int param1) {
        return param0 < (param1 >> 1) + (param1 >> 2);
    }

    public static int spreadHashCode(int param0) {
        int v1;
        if ((param0 = Math.max(param0, 2)) < 0x2CCCCCCC) {
            v1 = Integer.highestOneBit(param0 - 1) << 1;
            while ((double)v1 * 0.7 < (double)param0) {
                v1 <<= 1;
            }
        } else {
            Preconditions.checkStateWithError(param0 < 0x40000000, "collection too large");
            return 0x40000000;
        }
        return v1;
    }

    public static <E> ImmutableHashSet<E> copyOfIterator(Iterator<? extends E> param0) {
        if (!param0.hasNext()) {
            return ImmutableHashSet.emptySet();
        }
        E v1 = param0.next();
        if (!param0.hasNext()) {
            return ImmutableHashSet.ofSingle(v1);
        }
        return ((Builder)((Builder)new Builder().add((Object)v1)).addAllIterator(param0)).build();
    }

    public static <E> ImmutableHashSet<E> copyOfArray(E[] param0) {
        switch (param0.length) {
            case 1: {
                return ImmutableHashSet.ofSingle(param0[0]);
            }
            default: {
                return ImmutableHashSet.constructFromArray(param0.length, (Object[])param0.clone());
            }
            case 0:
        }
        return ImmutableHashSet.emptySet();
    }

    public boolean isHashCodeFast() {
        return false;
    }

    @Override
    public boolean equals(@NullableDecl Object param1) {
        if (param1 == this) {
            return true;
        }
        if (param1 instanceof ImmutableHashSet && this.isHashCodeFast() && ((ImmutableHashSet)param1).isHashCodeFast() && this.hashCode() != param1.hashCode()) {
            return false;
        }
        return SetUtils.containsEqual(this, param1);
    }

    @Override
    public int hashCode() {
        return SetUtils.hashCode(this);
    }

    @Override
    public abstract UnmodifiableIterator<E> iterator();

    @Override
    public ImmutableList<E> asList() {
        ImmutableList<E> immutableList;
        ImmutableList<E> v1 = this.EMPTY;
        if (v1 == null) {
            immutableList = this.EMPTY = ImmutableList.copyOfIterator(this.iterator());
            return immutableList;
        }
        immutableList = v1;
        return immutableList;
    }

    @Override
    public Object writeReplace() {
        return new SerializedForm(this.toArray());
    }

    public static <E> Builder<E> builder() {
        return new Builder();
    }

    public static /* synthetic */ boolean isSubsetOf(int param0, int param1) {
        return ImmutableHashSet.hasEqualElements(param0, param1);
    }

    public static /* synthetic */ ImmutableHashSet constructSizedFromArray(int param0, Object[] param1) {
        return ImmutableHashSet.constructFromArray(param0, param1);
    }

    public static class Builder<E>
    extends ImmutableCollection.ArrayCollectionBuilder<E> {
        @NullableDecl
        public Object[] table;

        public Builder() {
            super(4);
        }

        public Builder<E> add(E param1) {
            Preconditions.checkNotNull(param1);
            if (this.table != null && ImmutableHashSet.spreadHashCode(this.size) <= this.table.length) {
                this.append(param1);
                return this;
            }
            this.table = null;
            super.add(param1);
            return this;
        }

        @Override
        public Builder<E> addAll(E ... param1) {
            if (this.table != null) {
                for (E v4 : param1) {
                    this.add(v4);
                }
            } else {
                super.addAll(param1);
            }
            return this;
        }

        private final void append(E param1) {
            Object v5;
            int v2 = this.table.length - 1;
            int v3 = param1.hashCode();
            int v4 = HashMixers.mix32(v3);
            boolean bl = true;
            do {
                if (!bl || (bl = false) || !true) {
                    ++v4;
                }
                if ((v5 = this.table[v4 &= v2]) != null) continue;
                this.table[v4] = param1;
                this.size += v3;
                super.add(param1);
                return;
            } while (!v5.equals(param1));
        }

        @Override
        public Builder<E> addAllIterator(Iterator<? extends E> param1) {
            Preconditions.checkNotNull(param1);
            while (param1.hasNext()) {
                this.add((E)param1.next());
            }
            return this;
        }

      public ImmutableHashSet<E> build() {
         switch (this.size) {
            case 0:
               return ImmutableHashSet.emptySet();
            case 1:
               return ImmutableHashSet.ofSingle((E)this.table[0]);
            default:
               Object v2;
               if (this.table != null && ImmutableHashSet.spreadHashCode(this.size) == this.table.length) {
                  var v1 = ImmutableHashSet.hasEqualElements(this.size, this.table.length) ? Arrays.copyOf(this.contents, this.size) : this.contents;
                  v2 = new RegularImmutableSet(v1, this.size, this.table, this.table.length - 1, this.size);
               } else {
                  v2 = ImmutableHashSet.constructFromArray(this.size, this.table);
                  this.size = ((ImmutableHashSet)v2).size();
               }

               this.forceCopy = true;
               this.table = null;
               return (ImmutableHashSet<E>)v2;
         }
      }
    }

    private static class SerializedForm
    implements Serializable {
        public final Object[] elements;
        private static final long serialVersionUID = 0L;

        public SerializedForm(Object[] param1) {
            this.elements = param1;
        }

        public final Object readResolve() {
            return ImmutableHashSet.copyOfArray(this.elements);
        }
    }
}
