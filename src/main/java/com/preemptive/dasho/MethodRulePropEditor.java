package com.preemptive.dasho;

import com.preemptive.dasho.FilterExpressionNode;
import com.preemptive.dasho.PredicateRegistrar;
import com.preemptive.dasho.PropertyAccessor;
import com.preemptive.dasho.RuleRowKind;
import com.preemptive.dasho.StringPropertyEditor;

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

