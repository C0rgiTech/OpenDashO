package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.project.rules.PropertyAccessor;
import com.preemptive.dasho.project.rules.RuleRowKind;

public final class DerivedAccessorColumnBinding
extends ClassRulePropEditor {
    public DerivedAccessorColumnBinding(RuleSpecification param1) {
        super(param1);
    }

    @Override
    public void registerColumnBinding() {
        super.registerColumnBinding();
        this.addModule(new PredicatePropertyEditor<RuleSpecification>(RuleRowKind.SELECT, PropertyAccessor.createa47(RuleSpecification::isMarked, RuleSpecification::setExcluded)));
    }
}
