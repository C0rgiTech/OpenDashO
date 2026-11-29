package com.preemptive.dasho;

import com.preemptive.dasho.ClassRulePropEditor;
import com.preemptive.dasho.PredicatePropertyEditor;
import com.preemptive.dasho.PropertyAccessor;
import com.preemptive.dasho.RuleRowKind;
import com.preemptive.dasho.RuleSpecification;

public final class NoOpStatement
extends ClassRulePropEditor {
    public NoOpStatement(RuleSpecification param1) {
        super(param1);
    }

    @Override
    public void registerColumnBinding() {
        super.registerColumnBinding();
        this.tertiaryField.addModule(new PredicatePropertyEditor<RuleSpecification>(RuleRowKind.SELECT_CLASS, PropertyAccessor.createa47(RuleSpecification::isMarked, RuleSpecification::setExcluded)));
    }
}

