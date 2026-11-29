package com.preemptive.dasho;

import com.preemptive.dasho.AbstractLazyIterator;
import com.preemptive.dasho.Escaper;
import com.preemptive.dasho.Joiner;
import com.preemptive.dasho.Preconditions;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public final class Splitter {
    private final Escaper strategy;
    private final boolean omitEmptyStrings;
    private final Strategy trimmer;
    private final int limit;

    private Splitter(Strategy param1) {
        this(param1, false, Escaper.asFunction(), Integer.MAX_VALUE);
    }

    private Splitter(Strategy param1, boolean param2, Escaper param3, int param4) {
        this.trimmer = param1;
        this.omitEmptyStrings = param2;
        this.strategy = param3;
        this.limit = param4;
    }

    public static Splitter onChar(char param0) {
        return Splitter.withStrategy(Escaper.appendEscaped(param0));
    }

    public static Splitter withStrategy(final Escaper param0) {
        Preconditions.checkNotNull(param0);
         final Escaper v0 = param0;
        return new Splitter(new Strategy(){

            public Iterator<String> iteratorBridge(Splitter param1, CharSequence param2) {
                return new SplittingIterator(param1, param2){

                    @Override
                    public final int offset(int param1) {
                        return v0.nextEscapeIndex(this.toSplit, param1);
                    }

                    @Override
                    public final int separatorEnd(int param1) {
                        return param1 + 1;
                    }
                };
            }
        });
    }

    public Splitter limit(int param1) {
        Preconditions.checkStateWithIntTemplate(param1 > 0, "must be greater than zero: %s", param1);
        return new Splitter(this.trimmer, this.omitEmptyStrings, this.strategy, param1);
    }

    public Iterable<String> split(final CharSequence param1) {
        Preconditions.checkNotNull(param1);
        return new Iterable<String>(){

            @Override
            public Iterator<String> iterator() {
                return Splitter.this.splittingIterator(param1);
            }

            public String toString() {
                return Joiner.createg(", ").appendTo(new StringBuilder().append('['), this).append(']').toString();
            }
        };
    }

    private final Iterator<String> splittingIterator(CharSequence param1) {
        return this.trimmer.iteratorBridge(this, param1);
    }

    public List<String> splitToList(CharSequence param1) {
        Preconditions.checkNotNull(param1);
        Iterator<String> v2 = this.splittingIterator(param1);
        ArrayList<String> v3 = new ArrayList<String>();
        while (v2.hasNext()) {
            v3.add(v2.next());
        }
        return Collections.unmodifiableList(v3);
    }

    private static abstract class SplittingIterator
    extends AbstractLazyIterator<String> {
        public final CharSequence toSplit;
        public final Escaper strategy;
        public final boolean omitEmptyStrings;
        public int offset = 0;
        public int limit;

        public abstract int offset(int var1);

        public abstract int separatorEnd(int var1);

        public SplittingIterator(Splitter param1, CharSequence param2) {
            this.strategy = param1.strategy;
            this.omitEmptyStrings = param1.omitEmptyStrings;
            this.limit = param1.limit;
            this.toSplit = param2;
        }

      public String computeNextBridge() {
         int v1 = this.offset;

         while (this.offset != -1) {
            int v2 = v1;
            int v3 = this.offset(this.offset);
            int v4;
            if (v3 == -1) {
               v4 = this.toSplit.length();
               this.offset = -1;
            } else {
               v4 = v3;
               this.offset = this.separatorEnd(v3);
            }

            if (this.offset != v1) {
               while (v2 < v4 && this.strategy.isSafeChar(this.toSplit.charAt(v2))) {
                  v2++;
               }

               while (v4 > v2 && this.strategy.isSafeChar(this.toSplit.charAt(v4 - 1))) {
                  v4 += -1;
               }

               if (!this.omitEmptyStrings || v2 != v4) {
                  if (this.limit == 1) {
                     v4 = this.toSplit.length();
                     this.offset = -1;

                     while (v4 > v2 && this.strategy.isSafeChar(this.toSplit.charAt(v4 - 1))) {
                        v4 += -1;
                     }
                  } else {
                     this.limit--;
                  }

                  return this.toSplit.subSequence(v2, v4).toString();
               }

               v1 = this.offset;
            } else {
               this.offset++;
               if (this.offset > this.toSplit.length()) {
                  this.offset = -1;
               }
            }
         }

         return this.endOfData();
      }
    }

    private static interface Strategy {
        public Iterator<String> iteratorBridge(Splitter var1, CharSequence var2);
    }
}

