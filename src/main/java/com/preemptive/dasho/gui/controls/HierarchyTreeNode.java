package com.preemptive.dasho.gui.controls;


public class HierarchyTreeNode
extends RuleTreeNode<Object> {
    public HierarchyTreeNode() {
        super(null, "", true, null);
    }

    @Override
    public Object getUserObject() {
        return null;
    }

    @Override
    public String getDisplayText() {
        return "";
    }

    @Override
    public boolean matches(String param1) {
        return false;
    }

    @Override
    public boolean matchesFilter(String param1, boolean param2) {
        return false;
    }

    @Override
    public String getSignature() {
        return null;
    }
}
