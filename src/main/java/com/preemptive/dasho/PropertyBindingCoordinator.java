package com.preemptive.dasho;

import com.preemptive.dasho.LabelPropertyEditor;
import com.preemptive.dasho.PropertyAdapter;
import com.preemptive.dasho.RuleRowKind;
import java.beans.PropertyChangeSupport;
import javax.swing.JComboBox;

public class PropertyBindingCoordinator<TNodeType, TValue, TComboBoxType extends JComboBox<?>>
extends LabelPropertyEditor<TNodeType, TComboBoxType> {
    private final PropertyAdapter<TNodeType, TValue> treeBinding;
    private final PropertyAdapter<TComboBoxType, TValue> comboBinding;

    public PropertyBindingCoordinator(TComboBoxType param1, RuleRowKind param2, PropertyAdapter<TNodeType, TValue> param3, PropertyAdapter<TComboBoxType, TValue> param4) {
        super(param1, param2);
        this.treeBinding = param3;
        this.comboBinding = param4;
    }

    @Override
    public void setValue(String param1, TNodeType param2, PropertyChangeSupport param32) {
        super.setValue(param1, param2, param32);
        ((JComboBox)this.component).addActionListener(param3 -> {
            TValue v5;
            TValue v4 = this.treeBinding.getProperty(param2);
            if (!v4.equals(v5 = this.comboBinding.getProperty(this.component))) {
                this.treeBinding.setProperty(param2, v5);
                param32.firePropertyChange(this.propertyKind.getKey(), v4, v5);
            }
        });
        this.comboBinding.setProperty(this.component, this.treeBinding.getProperty(param2));
    }
}

