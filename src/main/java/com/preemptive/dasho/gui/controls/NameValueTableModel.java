package com.preemptive.dasho.gui.controls;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import javax.swing.table.AbstractTableModel;

public abstract class NameValueTableModel
extends AbstractTableModel {
    private final List<String> NAMES = new ArrayList<String>();
    private final List<String> VALUES = new ArrayList<String>();

    public void setProperties(Properties param1) {
        this.NAMES.clear();
        this.VALUES.clear();
        if (param1 != null) {
            for (String v3 : param1.stringPropertyNames()) {
                this.NAMES.add(v3);
                this.VALUES.add(param1.getProperty(v3));
            }
        }
        this.fireTableDataChanged();
    }

    public Properties getProperties() {
        Properties v1 = new Properties();
        int v2 = 0;
        while (v2 < this.NAMES.size()) {
            v1.setProperty(this.NAMES.get(v2), this.VALUES.get(v2));
            ++v2;
        }
        return v1;
    }

    public int getColumnCount2() {
        int v1 = this.NAMES.size();
        this.NAMES.add("name");
        this.VALUES.add("value");
        this.fireTableRowsInserted(v1, v1);
        return v1;
    }

    public void addRow(int param1) {
        this.NAMES.remove(param1);
        this.VALUES.remove(param1);
        this.fireTableRowsDeleted(param1, param1);
    }

    @Override
    public int getRowCount() {
        return this.NAMES.size();
    }

    @Override
    public int getColumnCount() {
        return 2;
    }

    @Override
    public Object getValueAt(int param1, int param2) {
        String string;
        if (param2 == 0) {
            string = this.NAMES.get(param1);
            return string;
        }
        string = this.VALUES.get(param1);
        return string;
    }

    @Override
    public boolean isCellEditable(int param1, int param2) {
        return true;
    }

    @Override
    public void setValueAt(Object param1, int param2, int param3) {
        boolean v4 = false;
        String v5 = param1.toString();
        if (param3 == 0) {
            if (!v5.equals(this.NAMES.get(param2))) {
                this.NAMES.set(param2, param1.toString());
                v4 = true;
            }
        } else if (!v5.equals(this.VALUES.get(param2))) {
            this.VALUES.set(param2, param1.toString());
            v4 = true;
        }
        if (!v4) return;
        this.fireTableRowsUpdated(param2, param2);
        this.setValueAt(param2, param3);
    }

    public abstract void setValueAt(int var1, int var2);

    public boolean isCellEditable() {
        HashSet<String> v1 = new HashSet<String>();
        for (String v3 : this.NAMES) {
            if (v1.add(v3)) continue;
            return true;
        }
        return false;
    }
}
