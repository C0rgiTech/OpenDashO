package com.preemptive.dasho;

import com.preemptive.dasho.BuilderPanel;
import com.preemptive.dasho.PropertyEditorBase;
import com.preemptive.dasho.ResourceBundleHelper;
import com.preemptive.dasho.RuleRowKind;
import java.beans.PropertyChangeSupport;
import javax.swing.JLabel;

public class SubtitlePropertyEditor<T>
extends PropertyEditorBase<T> {
    private JLabel subtitleLabel = new JLabel();

    public SubtitlePropertyEditor(RuleRowKind param1) {
        super(param1);
    }

    @Override
    public void setValue(String param1, T param2, PropertyChangeSupport param3) {
        this.subtitleLabel.setText(ResourceBundleHelper.getString(param1 + ".SubTitle"));
    }

    @Override
    public void installInRow(BuilderPanel param1) {
        param1.getPrimaryComponent().addComponentSpanned(this.subtitleLabel);
    }
}

