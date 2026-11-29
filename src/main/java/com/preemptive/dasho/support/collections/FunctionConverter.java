package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.android.dex.ImmutableHashSet;
import com.preemptive.dasho.android.dex.ImmutableList;
import com.preemptive.dasho.annotations.NonNull;
import java.util.Iterator;
import javax.annotation.Nullable;

public abstract class FunctionConverter<ImmutableItem, Item> {
    public abstract boolean test(@NonNull Item var1);

    @NonNull
    public abstract ImmutableItem apply(@NonNull Item var1);

    @NonNull
    public ImmutableList<ImmutableItem> transformIterator(@Nullable Iterable<? extends Item> param1) {
        if (param1 == null) {
            return ImmutableList.asList2();
        }
        boolean v2 = false;
        if (param1 instanceof ImmutableList) {
            for (Item v4 : param1) {
                if (this.test(v4)) continue;
                v2 = true;
                break;
            }
        } else {
            v2 = true;
        }
        if (v2) {
            final Iterator<? extends Item> v3 = param1.iterator();
            return ImmutableList.copyOfIterator(new Iterator<ImmutableItem>(){

                @Override
                public boolean hasNext() {
                    return v3.hasNext();
                }

                @Override
                public ImmutableItem next() {
                    return FunctionConverter.this.apply(v3.next());
                }

                @Override
                public void remove() {
                    v3.remove();
                }
            });
        }
        return (ImmutableList)param1;
    }

    @NonNull
    public ImmutableHashSet<ImmutableItem> transform(@Nullable Iterable<? extends Item> param1) {
        if (param1 == null) {
            return ImmutableHashSet.emptySet();
        }
        boolean v2 = false;
        if (param1 instanceof ImmutableHashSet) {
            for (Item v4 : param1) {
                if (this.test(v4)) continue;
                v2 = true;
                break;
            }
        } else {
            v2 = true;
        }
        if (v2) {
            final Iterator<? extends Item> v3 = param1.iterator();
            return ImmutableHashSet.copyOfIterator(new Iterator<ImmutableItem>(){

                @Override
                public boolean hasNext() {
                    return v3.hasNext();
                }

                @Override
                public ImmutableItem next() {
                    return FunctionConverter.this.apply(v3.next());
                }

                @Override
                public void remove() {
                    v3.remove();
                }
            });
        }
        return (ImmutableHashSet)param1;
    }
}
