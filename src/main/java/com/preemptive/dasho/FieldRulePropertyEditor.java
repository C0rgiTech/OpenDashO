package com.preemptive.dasho;

import com.preemptive.dasho.BuilderPanel;
import com.preemptive.dasho.PredicateRegistrar;
import com.preemptive.dasho.SimplePatternNode;

public class FieldRulePropertyEditor
extends PredicateRegistrar<SimplePatternNode> {
    public FieldRulePropertyEditor(SimplePatternNode param1) {
        super(param1);
    }

    @Override
    public void setPropertyModel(BuilderPanel param1) {
        super.setPropertyModel(param1);
        this.secondaryField.setEnabled(false);
    }

    @Override
    public String getEditorName() {
        return "FieldRulePropEditor";
    }
}

