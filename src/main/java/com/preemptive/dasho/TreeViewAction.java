package com.preemptive.dasho;

import com.preemptive.dasho.ClassRuleFormatter;
import com.preemptive.dasho.FileIconRegistry;
import com.preemptive.dasho.RegexFilterItem;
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

