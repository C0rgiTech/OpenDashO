package com.preemptive.dasho;

import com.preemptive.dasho.BooleanPropertyAdapter;
import com.preemptive.dasho.FilterExpressionNode;
import com.preemptive.dasho.MethodRulePropEditor;
import com.preemptive.dasho.PredicatePropertyEditor;
import com.preemptive.dasho.RuleRowKind;

public final class DefaultConstantRegistrar
extends MethodRulePropEditor {
    public DefaultConstantRegistrar(FilterExpressionNode param1) {
        super(param1);
    }

    @Override
    public void registerColumnBinding() {
        super.registerColumnBinding();
        this.addModule(new PredicatePropertyEditor(RuleRowKind.RENAME, new BooleanPropertyAdapter()));
    }
}

