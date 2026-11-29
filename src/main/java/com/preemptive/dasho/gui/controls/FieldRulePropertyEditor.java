package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.gui.panels.BuilderPanel;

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
