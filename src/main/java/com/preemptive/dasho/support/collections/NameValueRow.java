package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.gui.controls.NameValueTableModel;

public class NameValueRow
implements Comparable<NameValueRow> {
    private int rowIndex;
    private NameValueTableModel tableModel;

    public NameValueRow(int param1, NameValueTableModel param2) {
        this.rowIndex = param1;
        this.tableModel = param2;
    }

    public String getName() {
        return (String)this.tableModel.getValueAt(this.rowIndex, 0);
    }

    public void setName(String param1) {
        this.tableModel.setValueAt(param1, this.rowIndex, 0);
    }

    public String getValue() {
        return (String)this.tableModel.getValueAt(this.rowIndex, 1);
    }

    public void setValue(String param1) {
        this.tableModel.setValueAt(param1, this.rowIndex, 1);
    }

    @Override
    public int compareTo(NameValueRow param1) {
        if (this.getName().compareTo(param1.getName()) == 0 && this.getValue().compareTo(param1.getValue()) == 0) {
            return 0;
        }
        return this.getName().compareTo(param1.getName()) == 0 ? this.getValue().compareTo(param1.getValue()) : this.getName().compareTo(param1.getName());
    }
}
