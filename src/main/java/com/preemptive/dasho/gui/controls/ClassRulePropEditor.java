package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.project.rules.PropertyAccessor;
import com.preemptive.dasho.project.rules.PropertyModel;
import com.preemptive.dasho.project.rules.RuleRowKind;
import com.preemptive.dasho.project.rules.SupertypeRuleValidator;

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
