package com.preemptive.dasho.support.collections;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

public abstract class AbstractObservableList<T>
implements List<T> {
    private final List<T> delegateList = new ArrayList<T>();

    public final int moveUp(int param1) {
        if (param1 >= 1 && param1 <= this.size() - 1) {
            int v2 = param1 - 1;
            this.swap(param1, v2);
            return v2;
        }
        return param1;
    }

    public final int moveDown(int param1) {
        if (param1 >= 0 && param1 < this.size() - 1) {
            int v2 = param1 + 1;
            this.swap(param1, v2);
            return v2;
        }
        return param1;
    }

    public final boolean addIfAbsent(T param1) {
        if (this.contains(param1)) {
            return false;
        }
        this.addAndGetIndex(param1);
        return true;
    }

    public final boolean addIfAbsentUsing(T param1, Comparator param2) {
        if (this.containsUsing(param1, param2)) {
            return false;
        }
        this.addAndGetIndex(param1);
        return true;
    }

    @Override
    public final T remove(int param1) {
        T v2 = this.delegateList.remove(param1);
        this.fireIntervalRemoved(param1, param1);
        return v2;
    }

    public final List<T> snapshot() {
        return new ArrayList<T>(this.delegateList);
    }

    @Override
    public final int size() {
        return this.delegateList.size();
    }

    public int addAndGetIndex(T param1) {
        this.delegateList.add(param1);
        int v2 = this.delegateList.size() - 1;
        this.fireIntervalAdded(v2, v2);
        return v2;
    }

    public void add(int param1, T param2) {
        this.delegateList.add(param1, param2);
        this.fireIntervalAdded(param1, param1);
    }

    @Override
    public boolean addAll(Collection param1) {
        return this.addAll(this.delegateList.size(), param1);
    }

    @Override
    public boolean addAll(int param1, Collection param2) {
        boolean v3 = this.delegateList.addAll(param2);
        if (v3) {
            int n = param1;
            this.fireIntervalAdded(n, n + param2.size() - 1);
        }
        return v3;
    }

    @Override
    public void clear() {
        if (!this.isEmpty()) {
            int v1 = this.size() - 1;
            this.delegateList.clear();
            this.fireIntervalRemoved(0, v1);
        }
    }

    @Override
    public boolean contains(Object param1) {
        return this.delegateList.contains(param1);
    }

    public boolean containsUsing(Object param1, Comparator param2) {
        if (this.indexOfUsing(param1, param2) < 0) return false;
        return true;
    }

    public int indexOfUsing(Object param1, Comparator param2) {
        if (param1 == null) {
            for (int v3 = 0; v3 < this.size(); ++v3) {
                if (this.get(v3) != null) continue;
                return v3;
            }
            return -1;
        }
        for (int v3 = 0; v3 < this.size(); ++v3) {
            if (param2.compare(param1, this.get(v3)) != 0) continue;
            return v3;
        }
        return -1;
    }

    @Override
    public boolean containsAll(Collection param1) {
        return this.delegateList.containsAll(param1);
    }

    @Override
    public int indexOf(Object param1) {
        return this.delegateList.indexOf(param1);
    }

    @Override
    public boolean isEmpty() {
        return this.delegateList.isEmpty();
    }

    @Override
    public Iterator iterator() {
        return this.delegateList.iterator();
    }

    @Override
    public int lastIndexOf(Object param1) {
        return this.delegateList.lastIndexOf(param1);
    }

    @Override
    public ListIterator listIterator() {
        return this.delegateList.listIterator();
    }

    @Override
    public ListIterator listIterator(int param1) {
        return this.delegateList.listIterator(param1);
    }

    @Override
    public boolean remove(Object param1) {
        int v2 = this.indexOf(param1);
        return v2 >= 0 ? this.remove(v2) != null : false;
    }

    @Override
    public boolean removeAll(Collection param1) {
        int v2 = this.size();
        boolean v3 = this.delegateList.removeAll(param1);
        if (v3) {
            this.fireRemovedRange(v2);
        }
        return v3;
    }

    @Override
    public boolean retainAll(Collection param1) {
        int v2 = this.size();
        boolean v3 = this.delegateList.retainAll(param1);
        if (v3) {
            this.fireRemovedRange(v2);
        }
        return v3;
    }

    @Override
    public List subList(int param1, int param2) {
        return this.delegateList.subList(param1, param2);
    }

    @Override
    public Object[] toArray() {
        return this.delegateList.toArray();
    }

    @Override
    public Object[] toArray(Object[] param1) {
        return this.delegateList.toArray(param1);
    }

    public void fireElementUpdated(int param1) {
        this.fireContentsChanged(param1, param1);
    }

    public void fireRemovedRange(int param1) {
        if (param1 > 0) {
            this.fireIntervalRemoved(0, param1 - 1);
        }
        if (!this.isEmpty()) {
            this.fireIntervalAdded(0, this.size() - 1);
        }
    }

    public void swap(int param1, int param2) {
        Collections.swap(this.delegateList, param1, param2);
    }

    public abstract void fireContentsChanged(int var1, int var2);

    public abstract void fireIntervalAdded(int var1, int var2);

    public abstract void fireIntervalRemoved(int var1, int var2);
}
