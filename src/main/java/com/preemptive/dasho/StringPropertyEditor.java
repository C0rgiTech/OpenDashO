package com.preemptive.dasho;

import com.preemptive.dasho.AbstractDocumentChangeListener;
import com.preemptive.dasho.FieldHighlighter;
import com.preemptive.dasho.HtmlTextUtils;
import com.preemptive.dasho.LabelPropertyEditor;
import com.preemptive.dasho.NameLookupResult;
import com.preemptive.dasho.PropertyAdapter;
import com.preemptive.dasho.RuleRowKind;
import com.preemptive.dasho.StringInputValidator;
import java.beans.PropertyChangeSupport;
import java.util.function.BooleanSupplier;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;

public class StringPropertyEditor<T>
extends LabelPropertyEditor<T, JTextField> {
    public PropertyAdapter<T, String> property;
    private final FieldHighlighter decoration;
    private final StringInputValidator<String> validator;
    private final BooleanSupplier enabledSupplier;

    public StringPropertyEditor(RuleRowKind param1, PropertyAdapter<T, String> param2) {
        this(param1, param2, null, null);
    }

    public StringPropertyEditor(RuleRowKind param1, PropertyAdapter<T, String> param2, StringInputValidator<String> param3, BooleanSupplier param4) {
        super(new JTextField(), param1);
        this.property = param2;
        this.enabledSupplier = param4;
        this.decoration = param3 != null ? new FieldHighlighter() : null;
        this.validator = param3;
    }

    @Override
    public void setValue(String param12, T param2, PropertyChangeSupport param3) {
        super.setValue(param12, param2, param3);
        if (this.decoration != null) {
            this.decoration.rememberToolTip(this.component);
        }
        final Runnable v4 = () -> {
            boolean v5;
            String v3 = (String)this.property.getProperty(param2);
            String v6 = ((JTextField)this.component).getText();
            boolean bl = v5 = this.enabledSupplier != null && this.enabledSupplier.getAsBoolean();
            if (this.isAcceptable(v6, v5) && !HtmlTextUtils.nullToEmpty(v3).equals(v6)) {
                this.property.setProperty(param2, v6);
                param3.firePropertyChange(this.propertyKind.toString().toLowerCase(), v3, v6);
            }
        };
        ((JTextField)this.component).getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param1) {
                v4.run();
            }
        });
        param3.addPropertyChangeListener(RuleRowKind.TYPE.getKey(), param1 -> v4.run());
        ((JTextField)this.component).setText((String)this.property.getProperty(param2));
    }

    private final boolean isAcceptable(String param1, boolean param2) {
        if (this.validator == null) {
            return true;
        }
        NameLookupResult v3 = this.validator.validate(param1, param2);
        if (v3.isFound()) {
            this.decoration.restoreHighlight((JTextField)this.component);
            return true;
        }
        this.decoration.highlight((JTextField)this.component, v3.getName());
        return false;
    }
}

