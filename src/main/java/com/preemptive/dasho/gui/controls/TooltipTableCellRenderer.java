package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.support.text.CellTextProvider;
import com.preemptive.dasho.support.text.StringUtils;
import java.awt.Component;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class TooltipTableCellRenderer
extends DefaultTableCellRenderer {
    private CellTextProvider tooltipProvider;

    public TooltipTableCellRenderer(CellTextProvider param1) {
        this.tooltipProvider = param1;
    }

    @Override
    public Component getTableCellRendererComponent(JTable param1, Object param2, boolean param3, boolean param4, int param5, int param6) {
        JLabel v7 = (JLabel)super.getTableCellRendererComponent(param1, param2, param3, param4, param5, param6);
        v7.setToolTipText(StringUtils.reverse(this.tooltipProvider.getColumnValue(param1.convertRowIndexToModel(param5), param1.convertColumnIndexToModel(param6))));
        return v7;
    }
}
