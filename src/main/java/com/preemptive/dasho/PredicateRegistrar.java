package com.preemptive.dasho;

import com.preemptive.dasho.AbstractRuleEditor;
import com.preemptive.dasho.RuleRowKind;
import com.preemptive.dasho.SubtitlePropertyEditor;
import com.preemptive.dasho.TextFieldGroupBinding;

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

