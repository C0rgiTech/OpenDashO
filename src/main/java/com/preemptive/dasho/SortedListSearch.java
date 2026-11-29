package com.preemptive.dasho;

import com.preemptive.dasho.Function;
import com.preemptive.dasho.Lists;
import com.preemptive.dasho.Ordering;
import com.preemptive.dasho.Preconditions;
import java.util.Comparator;
import java.util.List;
import java.util.RandomAccess;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public final class SortedListSearch {
    public static <E, K extends Comparable> int searchWithComparator(List<E> param0, Function<? super E, K> param1, @NullableDecl K param2, SearchKind param3, BoundKind param4) {
        return SortedListSearch.indexOfWithKey(param0, param1, param2, Ordering.natural(), param3, param4);
    }

    public static <E, K> int indexOfWithKey(List<E> param0, Function<? super E, K> param1, @NullableDecl K param2, Comparator<? super K> param3, SearchKind param4, BoundKind param5) {
        return SortedListSearch.searchRange(Lists.transformList(param0, param1), param2, param3, param4, param5);
    }

    public static <E> int searchRange(List<? extends E> param0, @NullableDecl E param1, Comparator<? super E> param2, SearchKind param3, BoundKind param4) {
        Preconditions.checkNotNull(param2);
        Preconditions.checkNotNull(param0);
        Preconditions.checkNotNull(param3);
        Preconditions.checkNotNull(param4);
        if (!(param0 instanceof RandomAccess)) {
            param0 = Lists.newArrayListFromIterable(param0);
        }
        int v5 = 0;
        int v6 = param0.size() - 1;
        while (v5 <= v6) {
            int v7 = v5 + v6 >>> 1;
            int v8 = param2.compare(param1, param0.get(v7));
            if (v8 < 0) {
                v6 = v7 - 1;
            } else {
                if (v8 <= 0) {
                    return v5 + param3.search(param2, param1, param0.subList(v5, v6 + 1), v7 - v5);
                }
                v5 = v7 + 1;
            }
        }
        return param4.adjustIndex(v5);
    }

    public static enum BoundKind {
        FIRST{

            @Override
            public final int adjustIndex(int param1) {
                return param1 - 1;
            }
        }
        ,
        LAST{

            @Override
            public int adjustIndex(int param1) {
                return param1;
            }
        }
        ,
        ANY{

            @Override
            public int adjustIndex(int param1) {
                return ~param1;
            }
        };

        private BoundKind() {
        }

        public abstract int adjustIndex(int var1);

        BoundKind(String param1, int param2) {
        }
    }

    public static enum SearchKind {
        NEXT_LOWER{

            @Override
            public final <E> int search(Comparator<? super E> param1, E param2, List<? extends E> param3, int param4) {
                return param4;
            }
        }
        ,
        NEXT_HIGHER{

            @Override
            public final <E> int search(Comparator<? super E> param1, E param2, List<? extends E> param3, int param4) {
                int v5 = param4;
                int v6 = param3.size() - 1;
                while (v5 < v6) {
                    int v7 = v5 + v6 + 1 >>> 1;
                    int v8 = param1.compare(param3.get(v7), param2);
                    if (v8 > 0) {
                        v6 = v7 - 1;
                    } else {
                        v5 = v7;
                    }
                }
                return v5;
            }
        }
        ,
        SINGLE{

            @Override
            public final <E> int search(Comparator<? super E> param1, E param2, List<? extends E> param3, int param4) {
                int v5 = 0;
                int v6 = param4;
                while (v5 < v6) {
                    int v7 = v5 + v6 >>> 1;
                    int v8 = param1.compare(param3.get(v7), param2);
                    if (v8 < 0) {
                        v5 = v7 + 1;
                    } else {
                        v6 = v7;
                    }
                }
                return v5;
            }
        }
        ,
        ALL{

            @Override
            public <E> int search(Comparator<? super E> param1, E param2, List<? extends E> param3, int param4) {
                return NEXT_HIGHER.search(param1, param2, param3, param4) + 1;
            }
        }
        ,
        FULL{

            @Override
            public <E> int search(Comparator<? super E> param1, E param2, List<? extends E> param3, int param4) {
                return SINGLE.search(param1, param2, param3, param4) - 1;
            }
        };

        private SearchKind() {
        }

        public abstract <E> int search(Comparator<? super E> var1, E var2, List<? extends E> var3, int var4);

        SearchKind(String param1, int param2) {
        }
    }
}

