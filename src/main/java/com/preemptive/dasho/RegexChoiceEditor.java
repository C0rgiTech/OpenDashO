package com.preemptive.dasho;

import com.preemptive.dasho.BuilderPanel;
import com.preemptive.dasho.PropertyAccessor;
import com.preemptive.dasho.PropertyAdapter;
import com.preemptive.dasho.PropertyBindingCoordinator;
import com.preemptive.dasho.RegexTypeComboBox;
import com.preemptive.dasho.RuleRowKind;

public class RegexChoiceEditor<T>
extends PropertyBindingCoordinator<T, Boolean, RegexTypeComboBox> {
    public RegexChoiceEditor(RuleRowKind param1, PropertyAdapter<T, Boolean> param2) {
        super(new RegexTypeComboBox(), param1, param2, PropertyAccessor.createa47(RegexTypeComboBox::isEntryValid, RegexTypeComboBox::setEntryValid));
    }

    public void setEnabled(boolean param1) {
        ((RegexTypeComboBox)this.component).setEnabled(param1);
    }

    public void setRegexSelected(boolean param1) {
        ((RegexTypeComboBox)this.component).setEntryValid(param1);
    }

    public boolean isRegexSelected() {
        return ((RegexTypeComboBox)this.component).isEntryValid();
    }

    @Override
    public void installInRow(BuilderPanel param1) {
        param1.getPrimaryComponent().addComponent(this.label).addComponentSpanned(this.component).newRow();
    }
}

