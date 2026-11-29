package com.preemptive.dasho;

import com.preemptive.dasho.AbstractDocumentChangeListener;
import com.preemptive.dasho.AbstractPropertyModel;
import com.preemptive.dasho.BuilderPanel;
import com.preemptive.dasho.PropertyEntry;
import com.preemptive.dasho.ResourceBundleHelper;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;

public class ClassPathEditor
extends AbstractPropertyModel<PropertyEntry> {
    private String name = "ClassPathPropEditor";
    private BuilderPanel layout = null;
    private JLabel nameLabel = ClassPathEditor.createAlignedLabel(null);
    private JTextField nameField = new JTextField();

    public ClassPathEditor(final PropertyEntry param1) {
        super(param1);
        this.nameField.setName("Name");
        this.nameLabel.setName("NameLabel");
        String v2 = this.getEditorName();
        ResourceBundleHelper.localizeComponent(v2, this.nameField);
        ResourceBundleHelper.localizeComponent(v2, this.nameLabel);
        this.nameField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param12) {
                String v3;
                String v2 = param1.getValue();
                if (!v2.equals(v3 = ClassPathEditor.this.nameField.getText())) {
                    param1.setValue(v3);
                    ClassPathEditor.this.propertyChangeSupport.firePropertyChange("name", v2, v3);
                }
            }
        });
    }

    @Override
    public String getEditorName() {
        return this.name;
    }

    @Override
    public void setPropertyModel(BuilderPanel param1) {
        this.layout = param1;
        ResourceBundleHelper.localizeComponent(this.getEditorName(), param1);
        param1.getPrimaryComponent().addComponentSpanned(new JLabel(ResourceBundleHelper.getString(this.name + ".SubTitle")));
        param1.getPrimaryComponent().addComponent(this.nameLabel).addComponentSpanned(this.nameField);
        this.nameField.setText(((PropertyEntry)this.source).getValue());
    }
}

