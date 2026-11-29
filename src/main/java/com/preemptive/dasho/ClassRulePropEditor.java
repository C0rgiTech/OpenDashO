package com.preemptive.dasho;

import com.preemptive.dasho.PredicateRegistrar;
import com.preemptive.dasho.PropertyAccessor;
import com.preemptive.dasho.PropertyModel;
import com.preemptive.dasho.RuleRowKind;
import com.preemptive.dasho.RuleSpecification;
import com.preemptive.dasho.StringPropertyEditor;
import com.preemptive.dasho.SupertypeRuleValidator;

public class ClassRulePropEditor
extends PredicateRegistrar<RuleSpecification> {
    public ClassRulePropEditor(RuleSpecification param1) {
        super(param1);
    }

    @Override
    public String getEditorName() {
        return "ClassRulePropEditor";
    }

    @Override
    public void registerColumnBinding() {
        super.registerColumnBinding();
        this.tertiaryField.addModule(new StringPropertyEditor<RuleSpecification>(RuleRowKind.SUPERTYPE, PropertyAccessor.createa47(RuleSpecification::getExpression, RuleSpecification::setExpression), new SupertypeRuleValidator(), () -> this.secondaryField.isRegexSelected()));
    }

    @Override
    public boolean matchesEvent(PropertyModel<RuleSpecification> param1) {
        return super.matchesEvent(param1) && (!param1.isExclusive() || ((RuleSpecification)this.source).isAmbiguous());
    }
}

