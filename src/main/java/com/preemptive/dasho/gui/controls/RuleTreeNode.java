package com.preemptive.dasho.gui.controls;

import java.util.Enumeration;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.Icon;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreeNode;

public abstract class RuleTreeNode<T>
extends DefaultMutableTreeNode
implements Comparable<RuleTreeNode> {
    public final T userObject;
    private final DefaultTreeModel treeModel;
    public String label;
    private boolean selected;
    private final Icon icon;

    public RuleTreeNode(DefaultTreeModel param1, T param2, boolean param3, Icon param4) {
        super(param2, param3);
        this.userObject = param2;
        this.treeModel = param1;
        this.icon = param4;
    }

    public T getUserObject() {
        return this.userObject;
    }

    public final void setSelected(boolean param1) {
        if (this.isLeaf()) {
            return;
        }
        if (this.selected != param1) {
            this.selected = param1;
            this.nodeChanged();
        }
    }

    public final void setSelectedWithParents(boolean param1) {
        if (this.isLeaf()) {
            return;
        }
        if (this.selected != param1) {
            this.selected = param1;
            this.fireChanged();
        }
    }

    @Override
    public boolean isLeaf() {
        return false;
    }

    public final void collectSelected(List<RuleTreeNode> param1) {
        if (this.isSelected()) {
            param1.add(this);
        }
        Enumeration<TreeNode> v2 = this.children();
        while (v2.hasMoreElements()) {
            ((RuleTreeNode)v2.nextElement()).collectSelected(param1);
        }
    }

    public final boolean isSelected() {
        if (this.isLeaf()) {
            return false;
        }
        return this.selected;
    }

    public abstract String getDisplayText();

    public abstract boolean matches(String var1);

    public abstract boolean matchesFilter(String var1, boolean var2);

    public abstract String getSignature();

    public final Icon getIcon() {
        return this.icon;
    }

    public boolean matchesNamePattern(Pattern param1, String param2) {
        return param1 == null ? this.getDisplayText().equals(param2) : param1.matcher(this.getDisplayText()).matches();
    }

    public void selectDescendants(boolean param1) {
        Enumeration<TreeNode> v2 = this.children();
        while (v2.hasMoreElements()) {
            RuleTreeNode v3 = (RuleTreeNode)v2.nextElement();
            v3.setSelected(param1);
            v3.selectDescendants(param1);
        }
    }

    private final void fireChanged() {
        this.nodeChanged();
        TreeNode v1 = this.getParent();
        if (v1 instanceof RuleTreeNode) {
            ((RuleTreeNode)v1).fireChanged();
        }
    }

    private final void nodeChanged() {
        if (this.treeModel != null) {
            this.treeModel.nodeChanged(this);
        }
    }

    @Override
    public int compareTo(RuleTreeNode param1) {
        if (param1 == null) {
            return 1;
        }
        return this.getDisplayText().compareTo(param1.getDisplayText());
    }

    public void setLabel(String param1) {
        this.label = param1;
    }
}
