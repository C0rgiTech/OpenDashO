package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.project.rules.PropertyAccessor;
import com.preemptive.dasho.project.rules.RuleRowKind;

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
