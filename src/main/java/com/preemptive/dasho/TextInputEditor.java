package com.preemptive.dasho;

import com.preemptive.dasho.AbstractDocumentChangeListener;
import com.preemptive.dasho.BuilderPanel;
import com.preemptive.dasho.LabelFactory;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import org.eclipse.jetty.util.Attachable;

public class TextInputEditor
extends LabelFactory {
    public final JTextField valueField = new JTextField(24);
    private Attachable<String> valueModel;
    private String tooltipText;

    public TextInputEditor(BuilderPanel param1, String param2, String param3, Attachable<String> param4) {
        this.tooltipText = param3;
        this.valueModel = param4;
        param1.getPrimaryComponent().addComponent(TextInputEditor.createAlignedLabel((String)param2)).addComponentSpanned(this.valueField);
        this.valueField.setText(this.valueModel.bridge$getValue());
        this.valueField.setToolTipText(param3);
        this.valueField.getDocument().addDocumentListener(this.createDocumentListener());
    }

    public AbstractDocumentChangeListener createDocumentListener() {
        return new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param1) {
                TextInputEditor.this.valueModel.bridge$setValue(TextInputEditor.this.valueField.getText());
            }
        };
    }

    public void applyTooltip(String param1) {
        if (param1 == null) {
            param1 = this.tooltipText;
        }
        this.valueField.setToolTipText(param1);
    }
}

