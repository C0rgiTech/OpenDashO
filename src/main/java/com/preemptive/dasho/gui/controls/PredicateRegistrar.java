package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.project.rules.RuleRowKind;

public abstract class PredicateRegistrar<T extends AbstractRuleEditor>
extends TextFieldGroupBinding<T> {
    public PredicateRegistrar(T param1) {
        super(param1);
    }

    @Override
    public void registerColumnBinding() {
        super.registerColumnBinding();
        this.addModule(new SubtitlePropertyEditor(RuleRowKind.LABEL));
    }
}
