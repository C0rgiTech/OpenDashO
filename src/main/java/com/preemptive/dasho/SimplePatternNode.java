package com.preemptive.dasho;

import com.preemptive.dasho.AbstractRuleEditor;
import com.preemptive.dasho.ClassIconRegistry;
import javax.swing.tree.DefaultTreeModel;

public final class SimplePatternNode
extends AbstractRuleEditor {
    public SimplePatternNode(DefaultTreeModel param1, String param2) {
        super(param1, param2, ClassIconRegistry.getPublicFieldIcon());
    }
}

