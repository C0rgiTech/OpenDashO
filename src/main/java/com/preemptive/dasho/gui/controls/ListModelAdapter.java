package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.support.collections.AbstractObservableList;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.swing.ListModel;
import javax.swing.event.ListDataEvent;
import javax.swing.event.ListDataListener;

public class ListModelAdapter<T>
extends AbstractObservableList<T>
implements ListModel<T> {
    private final List<ListDataListener> listDataListeners = new ArrayList<ListDataListener>();

    @Override
    public boolean add(T param1) {
        this.addAndGetIndex(param1);
        return true;
    }

    @Override
    public T get(int param1) {
        return (T)this.snapshot().get(param1);
    }

    @Override
    public T set(int param1, T param2) {
        T v1 = this.get(param1);
        this.remove(param1);
        this.add(param1, param2);
        return v1;
    }

    @Override
    public int getSize() {
        return this.size();
    }

    @Override
    public T getElementAt(int param1) {
        return this.get(param1);
    }

    @Override
    public final void addListDataListener(ListDataListener param1) {
        if (param1 != null) {
            this.listDataListeners.add(param1);
        }
    }

    @Override
    public final void removeListDataListener(ListDataListener param1) {
        if (param1 != null) {
            this.listDataListeners.remove(param1);
        }
    }

    @Override
    public final void fireContentsChanged(int param1, int param2) {
        if (!this.listDataListeners.isEmpty()) {
            ListDataEvent v3 = new ListDataEvent(this, 0, param1, param2);
            for (ListDataListener v5 : this.listDataListeners) {
                v5.contentsChanged(v3);
            }
        }
    }

    @Override
    public final void fireIntervalAdded(int param1, int param2) {
        if (this.listDataListeners.isEmpty()) return;
        ListDataEvent v3 = new ListDataEvent(this, 1, param1, param2);
        Iterator<ListDataListener> v4 = this.listDataListeners.iterator();
        while (v4.hasNext()) {
            ListDataListener v5 = v4.next();
            v5.intervalAdded(v3);
        }
        return;
    }

    @Override
    public final void fireIntervalRemoved(int param1, int param2) {
        if (this.listDataListeners.isEmpty()) return;
        ListDataEvent v3 = new ListDataEvent(this, 2, param1, param2);
        Iterator<ListDataListener> v4 = this.listDataListeners.iterator();
        while (v4.hasNext()) {
            ListDataListener v5 = v4.next();
            v5.intervalRemoved(v3);
        }
        return;
    }
}
