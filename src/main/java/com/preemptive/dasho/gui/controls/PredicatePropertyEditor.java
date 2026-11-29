package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.gui.panels.BuilderPanel;
import com.preemptive.dasho.project.rules.PropertyAdapter;
import com.preemptive.dasho.project.rules.RuleRowKind;
import java.beans.PropertyChangeSupport;
import java.util.function.Predicate;
import javax.swing.JCheckBox;

public class PredicatePropertyEditor<T>
extends LabelPropertyEditor<T, JCheckBox> {
    private final PropertyAdapter<T, Boolean> propertyDescriptor;
    private final Predicate<T> enabledPredicate;

    public PredicatePropertyEditor(RuleRowKind param1, PropertyAdapter<T, Boolean> param2, Predicate<T> param3) {
        super(new JCheckBox(), param1);
        this.propertyDescriptor = param2;
        this.enabledPredicate = param3;
    }

    public PredicatePropertyEditor(RuleRowKind param1, PropertyAdapter<T, Boolean> param2) {
        this(param1, param2, param0 -> false);
    }

    @Override
    public void setValue(String param1, T param2, PropertyChangeSupport param32) {
        super.setValue(param1, param2, param32);
        ((JCheckBox)this.component).addChangeListener(param3 -> {
            boolean v5;
            boolean v4 = (Boolean)this.propertyDescriptor.getProperty(param2);
            if (v4 != (v5 = ((JCheckBox)this.component).isSelected())) {
                this.propertyDescriptor.setProperty(param2, v5);
                param32.firePropertyChange(this.propertyKind.getKey(), v4, v5);
            }
        });
        if (this.enabledPredicate.test(param2)) {
            ((JCheckBox)this.component).setEnabled(false);
            ((JCheckBox)this.component).setSelected(false);
        } else {
            ((JCheckBox)this.component).setEnabled(true);
            ((JCheckBox)this.component).setSelected((Boolean)this.propertyDescriptor.getProperty(param2));
        }
    }

    @Override
    public void installInRow(BuilderPanel param1) {
        param1.getPrimaryComponent().addComponent(this.label).addComponentSpanned(this.component).newRow();
    }
}
