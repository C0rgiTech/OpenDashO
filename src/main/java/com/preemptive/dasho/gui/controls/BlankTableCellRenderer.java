package com.preemptive.dasho.gui.controls;

import javax.swing.table.DefaultTableCellRenderer;

public class BlankTableCellRenderer
extends DefaultTableCellRenderer {
    @Override
    public void setValue(Object param1) {
        if (param1 == null) {
            super.setValue("<html><i>BLANK</i>");
        } else {
            String v2 = param1.toString();
            super.setValue(v2 == null || v2.length() == 0 ? "<html><i>BLANK</i>" : v2);
        }
    }
}
