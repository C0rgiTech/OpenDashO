package com.preemptive.dasho;

import com.preemptive.dasho.AbstractDocumentChangeListener;
import com.preemptive.dasho.BuilderPanel;
import com.preemptive.dasho.TestAndSetAttachable;
import com.preemptive.dasho.TextInputEditor;
import java.awt.Color;
import javax.swing.event.DocumentEvent;

public class ValidatingTextField
extends TextInputEditor {
    private TestAndSetAttachable<String> validator;

    public ValidatingTextField(BuilderPanel param1, String param2, String param3, TestAndSetAttachable<String> param4) {
        super(param1, param2, param3, param4);
        this.validator = param4;
    }

    @Override
    public AbstractDocumentChangeListener createDocumentListener() {
        return new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param1) {
                ValidatingTextField.this.validator.bridge$setValue(ValidatingTextField.this.valueField.getText());
                ValidatingTextField.this.validateInput();
            }
        };
    }

    public boolean validateInput() {
        boolean v1 = this.validator.bridge$isValid((String)this.validator.bridge$getValue());
        this.valueField.setBackground(v1 ? Color.WHITE : Color.YELLOW);
        return v1;
    }
}

