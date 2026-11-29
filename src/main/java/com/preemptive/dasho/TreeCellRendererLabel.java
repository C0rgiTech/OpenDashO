package com.preemptive.dasho;

import com.preemptive.dasho.LookAndFeelHelper;
import java.awt.Color;
import java.awt.Component;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JTree;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.tree.TreeCellRenderer;

public abstract class TreeCellRendererLabel<T>
extends JLabel
implements TreeCellRenderer {
    public static final Color selectionBackground = LookAndFeelHelper.getColor("textInactiveText");
    private final Color selectionForeground = LookAndFeelHelper.getColor("Tree.selectionBorderColor");
    private final Color textForeground = LookAndFeelHelper.getColor("Tree.selectionBackground");
    public final Color textBackground = LookAndFeelHelper.getColor("Tree.selectionForeground");
    private final Color inactiveText = LookAndFeelHelper.getColor("Tree.textForeground");
    private final Color selectionBorderColor = LookAndFeelHelper.getColor("Tree.textBackground");
    private final Border hasFocus = new LineBorder(this.selectionForeground, 1);
    private final Border selected = new EmptyBorder(1, 1, 1, 1);

    public TreeCellRendererLabel() {
        this.setOpaque(true);
        this.setBorder(this.selected);
    }

    @Override
    public Component getTreeCellRendererComponent(JTree param1, Object param2, boolean param3, boolean param4, boolean param5, int param6, boolean param7) {
        this.setComponentOrientation(param1.getComponentOrientation());
        if (param3) {
            this.setForeground(this.textBackground);
            TreeCellRendererLabel treeCellRendererLabel = this;
            treeCellRendererLabel.setBackground(treeCellRendererLabel.textForeground);
        } else {
            TreeCellRendererLabel treeCellRendererLabel = this;
            treeCellRendererLabel.setForeground(treeCellRendererLabel.inactiveText);
            this.setBackground(this.selectionBorderColor);
        }
        this.setFont(param1.getFont());
        this.setBorder(param7 ? this.hasFocus : this.selected);
        try {
            this.setText(this.getTreeCellRendererComponentText(param1, (T)param2, param3, param4, param5, param6, param7));
            this.setIcon(this.getTreeCellRendererComponentIcon(param1, (T)param2, param3, param4, param5, param6, param7));
            return this;
        }
        catch (ClassCastException classCastException) {
            return this;
        }
    }

    public String getTreeCellRendererComponentText(JTree param1, T param2, boolean param3, boolean param4, boolean param5, int param6, boolean param7) {
        return param1.convertValueToText(param2, param3, param4, param5, param6, param7);
    }

    public Icon getTreeCellRendererComponentIcon(JTree param1, T param2, boolean param3, boolean param4, boolean param5, int param6, boolean param7) {
        return null;
    }
}

