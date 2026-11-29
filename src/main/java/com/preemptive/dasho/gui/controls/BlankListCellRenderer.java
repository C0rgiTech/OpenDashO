package com.preemptive.dasho.gui.controls;

import javax.swing.DefaultListCellRenderer;

public abstract class BlankListCellRenderer
extends DefaultListCellRenderer {
    @Override
    public void setText(String param1) {
        super.setText(param1 == null || param1.length() == 0 ? "<html><i>BLANK</i>" : param1);
    }
}
