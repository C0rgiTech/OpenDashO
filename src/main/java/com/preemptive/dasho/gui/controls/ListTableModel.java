package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.support.collections.AbstractObservableList;
import java.util.ArrayList;
import java.util.Iterator;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.TableModel;

public class ListTableModel<E>
extends AbstractObservableList<E>
implements TableModel {
    private final ArrayList rows = new ArrayList();

    @Override
    public boolean add(E param1) {
        return this.rows.add(param1);
    }

    @Override
    public E get(int param1) {
        return (E)this.rows.get(param1);
    }

    @Override
    public E set(int param1, E param2) {
        return (E)this.rows.set(param1, param2);
    }

    @Override
    public int getColumnCount() {
        return 1;
    }

    @Override
    public Object getValueAt(int param1, int param2) {
        return this.get(param1);
    }

    @Override
    public final int getRowCount() {
        return this.size();
    }

    @Override
    public String getColumnName(int param1) {
        return Integer.toString(param1);
    }

    public Class getColumnClass(int param1) {
        return Object.class;
    }

    @Override
    public boolean isCellEditable(int param1, int param2) {
        return false;
    }

    @Override
    public void setValueAt(Object param1, int param2, int param3) {
        this.fireRowsInserted(param2, param3);
    }

    @Override
    public final void addTableModelListener(TableModelListener param1) {
        if (param1 != null) {
            this.rows.add(param1);
        }
    }

    @Override
    public final void removeTableModelListener(TableModelListener param1) {
        if (param1 != null) {
            this.rows.remove(param1);
        }
    }

    public final void fireRowsInserted(int param1, int param2) {
        if (!this.rows.isEmpty()) {
            this.fireModelEvent(new TableModelEvent(this, param1, param1, param2));
        }
    }

    @Override
    public final void fireContentsChanged(int param1, int param2) {
        if (!this.rows.isEmpty()) {
            this.fireModelEvent(new TableModelEvent(this, param1, param2, -1, 0));
        }
    }

    @Override
    public final void fireIntervalAdded(int param1, int param2) {
        if (!this.rows.isEmpty()) {
            this.fireModelEvent(new TableModelEvent(this, param1, param2, -1, 1));
        }
    }

    @Override
    public final void fireIntervalRemoved(int param1, int param2) {
        if (!this.rows.isEmpty()) {
            this.fireModelEvent(new TableModelEvent(this, param1, param2, -1, -1));
        }
    }

    private final void fireModelEvent(TableModelEvent param1) {
        Iterator v2 = this.rows.iterator();
        while (v2.hasNext()) {
            ((TableModelListener)v2.next()).tableChanged(param1);
        }
        return;
    }
}
