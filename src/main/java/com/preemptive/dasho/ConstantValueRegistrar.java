package com.preemptive.dasho;

import com.preemptive.dasho.BooleanPropertyAdapter;
import com.preemptive.dasho.FieldRulePropertyEditor;
import com.preemptive.dasho.PredicatePropertyEditor;
import com.preemptive.dasho.RuleRowKind;
import com.preemptive.dasho.SimplePatternNode;

public final class ConstantValueRegistrar
extends FieldRulePropertyEditor {
    public ConstantValueRegistrar(SimplePatternNode param1) {
        super(param1);
    }

    @Override
    public void registerColumnBinding() {
        super.registerColumnBinding();
        this.addModule(new PredicatePropertyEditor(RuleRowKind.RENAME, new BooleanPropertyAdapter()));
    }
}

