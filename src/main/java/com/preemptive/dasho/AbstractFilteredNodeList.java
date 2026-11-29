package com.preemptive.dasho;

import com.preemptive.dasho.AttributeContainer2;
import com.preemptive.dasho.DebugItem;
import com.preemptive.dasho.ImmutableList;
import com.preemptive.dasho.NonNull;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;

public abstract class AbstractFilteredNodeList<T extends DebugItem> {
    @Nullable
    private List<T> elements = null;

    @NonNull
    private final List<T> getElements() {
        if (this.elements == null) {
            return ImmutableList.asList2();
        }
        return this.elements;
    }

    public Set<T> filteredSet(final AttributeContainer2 param1) {
        return new AbstractSet<T>(){

            @Override
            @NonNull
            public Iterator<T> iterator() {
                final Iterator<T> v1 = AbstractFilteredNodeList.this.getElements().iterator();
                return new Iterator<T>(){
                    @Nullable
                    private T next = null;

                    @Override
                    public boolean hasNext() {
                        return v1.hasNext();
                    }

                    @Override
                    public T next() {
                        this.next = v1.next();
                        return this.next;
                    }

                    @Override
                    public void remove() {
                        if (this.next != null) {
                            ((DebugItem)this.next).setOwnerMethod(null);
                        }
                        v1.remove();
                    }
                };
            }

            @Override
            public int size() {
                return AbstractFilteredNodeList.this.getElements().size();
            }

            @Override
            public boolean contains(Object param12) {
                if (((DebugItem)param12).hasOwnerMethod()) {
                    throw new IllegalArgumentException(AbstractFilteredNodeList.this.getMessage());
                }
                ((DebugItem)param12).setOwnerMethod(param1);
                AbstractFilteredNodeList.this.addItem((T)param12);
                return true;
            }
        };
    }

    private final void addItem(@NonNull T param1) {
        if (this.elements == null) {
            this.elements = new ArrayList<T>(1);
        }
        this.elements.add(param1);
    }

    public abstract String getMessage();

    public void installHook(@NonNull AttributeContainer2 param1, AbstractFilteredNodeList<T> param2) {
        if (param2 == this) {
            return;
        }
        if (this.elements == null) return;
        for (T v4 : this.elements) {
            v4.setOwnerMethod(param1);
        }
        List<T> v3 = this.elements;
        v3.addAll(param2.getElements());
        param2.elements = v3;
        this.elements = null;
    }
}
