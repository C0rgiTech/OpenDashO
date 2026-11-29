package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.gui.controls.AbstractRuleEditor;

public class BooleanPropertyAdapter<T extends AbstractRuleEditor>
implements PropertyAdapter<T, Boolean> {
    public Boolean getProperty(AbstractRuleEditor param1) {
        return param1.isValid();
    }

    public void setProperty(AbstractRuleEditor param1, Boolean param2) {
        param1.setValid(param2);
    }
}
