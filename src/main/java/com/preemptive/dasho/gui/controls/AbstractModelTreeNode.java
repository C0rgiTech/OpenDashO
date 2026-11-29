package com.preemptive.dasho.gui.controls;

import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;

public abstract class AbstractModelTreeNode
extends DefaultMutableTreeNode {
    public final DefaultTreeModel treeModel;
    private boolean modified;

    public AbstractModelTreeNode(DefaultTreeModel param1) {
        this.treeModel = param1;
        this.modified = false;
    }

    public void fireNodeChanged() {
        this.treeModel.nodeChanged(this);
    }

    public abstract String getMessage();

    public void setModified(boolean param1) {
        this.modified = param1;
    }

    public boolean isModified() {
        return this.modified;
    }

    public static boolean nullSafeEquals(String param0, String param1) {
        if (param0 == null) {
            return param1 == null;
        }
        return param1 != null && param0.equals(param1);
    }
}
