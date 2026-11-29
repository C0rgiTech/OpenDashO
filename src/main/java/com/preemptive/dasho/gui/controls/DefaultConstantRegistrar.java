package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.project.rules.BooleanPropertyAdapter;
import com.preemptive.dasho.project.rules.RuleRowKind;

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
