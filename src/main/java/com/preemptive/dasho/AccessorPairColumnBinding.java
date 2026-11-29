package com.preemptive.dasho;

import com.preemptive.dasho.ClassRulePropEditor;
import com.preemptive.dasho.PredicatePropertyEditor;
import com.preemptive.dasho.PropertyAccessor;
import com.preemptive.dasho.RuleRowKind;
import com.preemptive.dasho.RuleSpecification;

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

