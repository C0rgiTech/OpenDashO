package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.project.rules.PropertyAccessor;
import com.preemptive.dasho.project.rules.RuleRowKind;

public class MethodRulePropEditor
extends PredicateRegistrar<FilterExpressionNode> {
    public MethodRulePropEditor(FilterExpressionNode param1) {
        super(param1);
        this.secondaryField.setEnabled(false);
    }

    @Override
    public String getEditorName() {
        return "MethodRulePropEditor";
    }

    @Override
    public void registerColumnBinding() {
        super.registerColumnBinding();
        this.tertiaryField.addModule(new StringPropertyEditor<FilterExpressionNode>(RuleRowKind.SIGNATURE, PropertyAccessor.createa47(FilterExpressionNode::getFilterExpression, FilterExpressionNode::setFilterExpression)));
    }
}
