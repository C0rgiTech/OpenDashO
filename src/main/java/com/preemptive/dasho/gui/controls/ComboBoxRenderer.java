package com.preemptive.dasho.gui.controls;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JList;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxRenderer;

public class ComboBoxRenderer
extends BasicComboBoxRenderer {
    private final ListSelectionModel selectionModel;
    private Color selectionColor = Color.lightGray;

    public ComboBoxRenderer(ListSelectionModel param1) {
        this.setBorder(new EmptyBorder(1, 2, 1, 0));
        this.selectionModel = param1;
    }

    @Override
    public Component getListCellRendererComponent(JList param1, Object param2, int param3, boolean param4, boolean param5) {
        Component v6 = super.getListCellRendererComponent((JList<?>)param1, param2, param3, param4, param5);
        if (!this.selectionModel.isSelectedIndex(param3)) {
            if (param4) {
                v6.setBackground(UIManager.getColor("ComboBox.background"));
            } else {
                v6.setBackground(super.getBackground());
            }
            v6.setForeground(this.selectionColor);
        } else {
            v6.setBackground(super.getBackground());
            v6.setForeground(super.getForeground());
        }
        v6.setFont(param1.getFont());
        return v6;
    }
}
