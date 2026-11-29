package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.project.rules.ClassRuleFormatter;
import javax.swing.tree.DefaultTreeModel;

public final class TreeViewAction
extends RegexFilterItem {
    public TreeViewAction(DefaultTreeModel param1, String param2) {
        super(param1, param2, FileIconRegistry.FILE_ICON);
    }

    @Override
    public void validate() {
        super.validate();
    }

    @Override
    public ClassRuleFormatter.WildcardPattern getPatternSyntax() {
        return ClassRuleFormatter.WildcardPattern.SINGLE_PATH;
    }
}
