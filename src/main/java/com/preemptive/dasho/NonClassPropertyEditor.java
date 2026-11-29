package com.preemptive.dasho;

import com.preemptive.dasho.AbstractDocumentChangeListener;
import com.preemptive.dasho.AbstractPropertyModel;
import com.preemptive.dasho.BuilderPanel;
import com.preemptive.dasho.ResourceBundleHelper;
import com.preemptive.dasho.dox.model.CopyType;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;

public class NonClassPropertyEditor
extends AbstractPropertyModel<CopyType> {
    private static String TITLE = "NonClassPropEditor";
    private BuilderPanel panel = null;
    private JLabel sourceLabel = NonClassPropertyEditor.createAlignedLabel(null);
    private JTextField sourceField = new JTextField();
    private JLabel destinationLabel = NonClassPropertyEditor.createAlignedLabel(null);
    private JTextField destinationField = new JTextField();

    public NonClassPropertyEditor(final CopyType param1) {
        super(param1);
        this.sourceLabel.setName("SourceLabel");
        this.sourceField.setName("Source");
        this.destinationField.setName("Destination");
        this.destinationLabel.setName("DestinationLabel");
        String v2 = this.getEditorName();
        ResourceBundleHelper.localizeComponent(v2, this.sourceField);
        ResourceBundleHelper.localizeComponent(v2, this.sourceLabel);
        ResourceBundleHelper.localizeComponent(v2, this.destinationField);
        ResourceBundleHelper.localizeComponent(v2, this.destinationLabel);
        this.sourceField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param12) {
                String v3;
                String v2 = param1.getSource();
                if (!v2.equals(v3 = NonClassPropertyEditor.this.sourceField.getText())) {
                    param1.setSource(v3);
                    NonClassPropertyEditor.this.propertyChangeSupport.firePropertyChange("source", v2, v3);
                }
            }
        });
        this.destinationField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param12) {
                String v3;
                String v2 = param1.getRelativedest();
                if (!v2.equals(v3 = NonClassPropertyEditor.this.destinationField.getText())) {
                    param1.setRelativedest(v3);
                    NonClassPropertyEditor.this.propertyChangeSupport.firePropertyChange("destination", v2, v3);
                }
            }
        });
    }

    @Override
    public String getEditorName() {
        return "NonClassPropEditor";
    }

    @Override
    public void setPropertyModel(BuilderPanel param1) {
        this.panel = param1;
        ResourceBundleHelper.localizeComponent(this.getEditorName(), param1);
        this.addComponents(param1);
        this.refreshFields();
    }

    private final void addComponents(BuilderPanel param1) {
        param1.getPrimaryComponent().addComponentSpanned(new JLabel(ResourceBundleHelper.getString("NonClassPropEditor" + ".SubTitle")));
        param1.getPrimaryComponent().addComponent(this.sourceLabel).addComponentSpanned(this.sourceField);
        param1.getPrimaryComponent().addComponent(this.destinationLabel).addComponentSpanned(this.destinationField);
    }

    private final void refreshFields() {
        this.sourceField.setText(((CopyType)this.source).getSource());
        this.destinationField.setText(((CopyType)this.source).getRelativedest());
    }
}

