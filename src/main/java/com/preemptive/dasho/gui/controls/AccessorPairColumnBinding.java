package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.project.rules.PropertyAccessor;
import com.preemptive.dasho.project.rules.RuleRowKind;

public final class AccessorPairColumnBinding
extends ClassRulePropEditor {
    public AccessorPairColumnBinding(RuleSpecification param1) {
        super(param1);
    }

    @Override
    public void registerColumnBinding() {
        super.registerColumnBinding();
        this.addModule(new PredicatePropertyEditor<RuleSpecification>(RuleRowKind.UPDATE_REFERENCES, PropertyAccessor.createa47(RuleSpecification::isApplicable, RuleSpecification::setMarked)));
    }
}
