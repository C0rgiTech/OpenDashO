package com.preemptive.dasho;

import com.preemptive.dasho.RuleTreeNode;
import com.preemptive.dasho.TreeCellRendererLabel;
import com.preemptive.dasho.UiMetrics;
import java.awt.Component;
import java.awt.Font;
import javax.swing.Icon;
import javax.swing.JTree;

public class ShelfTreeCellRenderer
extends TreeCellRendererLabel<RuleTreeNode> {
    private Font cachedFont;

    private final Font getDerivedFont() {
        if (this.cachedFont == null) {
            this.cachedFont = this.getFont().deriveFont(1);
        }
        return this.cachedFont;
    }

    public ShelfTreeCellRenderer() {
        this.setOpaque(true);
    }

    @Override
    public Component getTreeCellRendererComponent(JTree param1, Object param2, boolean param3, boolean param4, boolean param5, int param6, boolean param7) {
        super.getTreeCellRendererComponent(param1, param2, param3, param4, param5, param6, param7);
        this.setIconTextGap(UiMetrics.getCharWidth(param1));
        RuleTreeNode v8 = (RuleTreeNode)param2;
        if (v8.isSelected()) {
            this.setFont(this.getDerivedFont());
        }
        return this;
    }

    public Icon getIconForNode(JTree param1, RuleTreeNode param2, boolean param3, boolean param4, boolean param5, int param6, boolean param7) {
        return param2.getIcon();
    }
}

