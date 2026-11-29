package com.preemptive.dasho.gui.controls;

import javax.swing.Icon;
import javax.swing.tree.DefaultMutableTreeNode;

public abstract class IconTreeNode
extends DefaultMutableTreeNode {
    public abstract Icon getIcon();

    public abstract String getAnnotationLabel();

    public abstract void appendLabel(StringBuilder var1);

    public abstract String getTooltipText();
}
