package com.preemptive.dasho.gui.panels;

import com.preemptive.dasho.gui.controls.MethodTreeNode;
import com.preemptive.dasho.gui.controls.RuleTreeNode;
import com.preemptive.dasho.gui.controls.ShelfTreeCellRenderer;
import com.preemptive.dasho.gui.controls.TreeNodeFactory;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.event.ItemListener;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTree;
import javax.swing.tree.TreeCellRenderer;
import javax.swing.tree.TreeNode;

public class ShelfPanel
extends JPanel
implements TreeCellRenderer {
    public ShelfTreeCellRenderer shelfLifeToken = new ShelfTreeCellRenderer();
    public JCheckBox enableCheckBox = new JCheckBox();
    private boolean showWarning;
    private boolean warningShown;
    private String warningMessage;

    public ShelfPanel(Container param1) {
        MainWindow v2 = (MainWindow)param1;
        this.showWarning = v2.getProject().isMode();
        this.warningShown = v2.getProject().isSpring();
    }

    public ShelfPanel(Container param1, String param2) {
        this(param1);
        this.warningMessage = param2;
    }

    @Override
    public Component getTreeCellRendererComponent(JTree param1, Object param2, boolean param3, boolean param4, boolean param5, int param6, boolean param7) {
        JLabel v8 = (JLabel)this.shelfLifeToken.getTreeCellRendererComponent(param1, param2, param3, param4, param5, param6, param7);
        if (param2 == null) {
            return v8;
        }
        boolean v9 = false;
        if (param2 instanceof TreeNodeFactory) {
            if (!param3) {
                v8.setForeground(Color.RED);
            }
            v9 = !((TreeNodeFactory)param2).getAllowsChildren();
        } else if (param2 instanceof MethodTreeNode) {
            v9 = true;
        }
        if (v9) {
            this.setLayout(new FlowLayout(0, 0, 0));
            this.enableCheckBox.setBackground(v8.getBackground());
            this.enableCheckBox.setForeground(v8.getForeground());
            this.enableCheckBox.setBorder(null);
            this.setBackground(v8.getBackground());
            this.setForeground(v8.getForeground());
            if (this.warningMessage != null && this.warningMessage.contains("Shelf") || this.warningMessage.equals("DebuggingCheck")) {
                this.enableCheckBox.setSelected(((RuleTreeNode)param2).isSelected());
                this.enableCheckBox.setEnabled(param1.isEditable());
            } else if (((RuleTreeNode)param2).matches("static") && (this.showWarning || this.warningShown)) {
                Color v10 = new Color(222, 222, 222);
                this.enableCheckBox.setBackground(v10);
                this.enableCheckBox.setSelected(false);
                this.enableCheckBox.setEnabled(false);
                ((RuleTreeNode)param2).setLabel("This check cannot be used on static methods because it would end up in a runtime error.");
                v8.setBackground(v10);
            } else {
                this.enableCheckBox.setSelected(((RuleTreeNode)param2).isSelected());
                this.enableCheckBox.setEnabled(param1.isEditable());
            }
            this.add(this.enableCheckBox);
            this.add(v8);
            return this;
        }
        if (this.validateToken((RuleTreeNode)param2)) {
            v8.setFont(v8.getFont().deriveFont(1));
        }
        if (!param3 && this.checkExpiry((RuleTreeNode)param2)) {
            v8.setForeground(Color.RED);
        }
        return v8;
    }

    public boolean isEnabledOption() {
        return this.enableCheckBox.isSelected();
    }

    private final boolean validateToken(RuleTreeNode param1) {
        int v2 = param1.getChildCount();
        for (int v3 = 0; v3 < v2; ++v3) {
            RuleTreeNode v4 = (RuleTreeNode)param1.getChildAt(v3);
            if (v4.isSelected()) {
                return true;
            }
            if (!this.validateToken(v4)) continue;
            return true;
        }
        return false;
    }

    private final boolean checkExpiry(RuleTreeNode param1) {
        int v2 = param1.getChildCount();
        for (int v3 = 0; v3 < v2; ++v3) {
            TreeNode v4 = param1.getChildAt(v3);
            if (v4 instanceof TreeNodeFactory) {
                return true;
            }
            if (!this.checkExpiry((RuleTreeNode)v4)) continue;
            return true;
        }
        return false;
    }

    public void addItemListener(ItemListener param1) {
        this.enableCheckBox.addItemListener(param1);
    }
}
