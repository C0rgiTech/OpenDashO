package com.preemptive.dasho;

import com.preemptive.dasho.BooleanPropertyAdapter;
import com.preemptive.dasho.ClassRulePropEditor;
import com.preemptive.dasho.PredicatePropertyEditor;
import com.preemptive.dasho.PropertyAccessor;
import com.preemptive.dasho.RuleRowKind;
import com.preemptive.dasho.RuleSpecification;

public final class ConfigurationPropertyEditor
extends ClassRulePropEditor {
    public ConfigurationPropertyEditor(RuleSpecification param1) {
        super(param1);
    }

    @Override
    public void registerColumnBinding() {
        super.registerColumnBinding();
        this.tertiaryField.addModule(new PredicatePropertyEditor<RuleSpecification>(RuleRowKind.SELECT_CLASS, PropertyAccessor.createa47(RuleSpecification::isMarked, RuleSpecification::setExcluded)));
        this.addModule(new PredicatePropertyEditor(RuleRowKind.RENAME, new BooleanPropertyAdapter()));
    }
}

