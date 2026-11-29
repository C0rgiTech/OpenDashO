package com.preemptive.dasho;

import com.preemptive.dasho.BuilderPanel;
import com.preemptive.dasho.PropertyEditorBase;
import com.preemptive.dasho.ResourceBundleHelper;
import com.preemptive.dasho.RuleRowKind;
import java.awt.Component;
import java.beans.PropertyChangeSupport;
import javax.swing.JComponent;
import javax.swing.JLabel;

public class LabelPropertyEditor<TNodeType, T extends JComponent>
extends PropertyEditorBase<TNodeType> {
    public final JLabel label;
    public final T component;

    public LabelPropertyEditor(T param1, RuleRowKind param2) {
        super(param2);
        String v3 = param2.getLabel();
        this.label = new JLabel();
        this.label.setName(v3 + "Label");
        this.component = param1;
        ((Component)param1).setName(v3);
    }

    @Override
    public void setValue(String param1, TNodeType param2, PropertyChangeSupport param3) {
        ResourceBundleHelper.localizeComponentWithText(param1, this.label, this.formatValue(param2));
        ResourceBundleHelper.localizeComponentWithText(param1, this.component, this.formatValue(param2));
    }

    public String formatValue(TNodeType param1) {
        return null;
    }

    @Override
    public void installInRow(BuilderPanel param1) {
        param1.getPrimaryComponent().addComponent(this.label).addComponentSpanned((JComponent)this.component);
    }

    public T getComponent() {
        return this.component;
    }
}

