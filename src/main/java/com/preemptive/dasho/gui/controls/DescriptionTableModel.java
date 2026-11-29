package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.project.rules.MessageCountModel;
import com.preemptive.dasho.support.logging.SeverityMessage;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.table.AbstractTableModel;

public class DescriptionTableModel
extends AbstractTableModel {
    private final MessageCountModel source;
    private final List<SeverityMessage> descriptions = new ArrayList<SeverityMessage>();

    public DescriptionTableModel(MessageCountModel param1) {
        this.source = param1;
    }

    @Override
    public Class<?> getColumnClass(int param1) {
        return SeverityMessage.class;
    }

    @Override
    public String getColumnName(int param1) {
        return "Description";
    }

    @Override
    public synchronized int getRowCount() {
        return this.descriptions.size();
    }

    @Override
    public int getColumnCount() {
        return 1;
    }

    @Override
    public synchronized Object getValueAt(int param1, int param2) {
        if (param2 != 0 || param1 < 0 || param1 >= this.descriptions.size()) {
            return null;
        }
        return this.descriptions.get(param1);
    }

    public synchronized void addDescription(SeverityMessage param1) {
        int v2 = this.insertSorted(param1);
        if (v2 >= 0) {
            this.fireTableRowsInserted(v2, v2);
            this.source.record(param1);
        }
    }

    public synchronized void clearDescriptions() {
        this.descriptions.clear();
        this.source.fireChanged();
        this.fireTableDataChanged();
    }

    private final int insertSorted(SeverityMessage param1) {
        int v2 = Collections.binarySearch(this.descriptions, param1);
        if (v2 >= 0) {
            return -1;
        }
        v2 = -(v2 + 1);
        this.descriptions.add(v2, param1);
        return v2;
    }

    public synchronized void addPropertyChangeListener(PropertyChangeListener param1) {
        this.source.addPropertyChangeListener(param1);
    }

    public synchronized String getSummary() {
        return this.source.toString();
    }

    public synchronized boolean isModified() {
        return this.source.hasErrors();
    }
}
