package com.preemptive.dasho;

import com.preemptive.dasho.AbstractDocumentChangeListener;
import com.preemptive.dasho.AbstractPropertyModel;
import com.preemptive.dasho.BuilderPanel;
import com.preemptive.dasho.DocumentFileType;
import com.preemptive.dasho.FileChooserHelper;
import com.preemptive.dasho.FileUtils;
import com.preemptive.dasho.NameValueRow;
import com.preemptive.dasho.Project;
import com.preemptive.dasho.ResourceBundleHelper;
import java.awt.event.ActionEvent;
import java.io.File;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;

public class UserPropertiesPropEditor
extends AbstractPropertyModel<NameValueRow> {
    private static String editorName = "UserPropertiesPropEditor";
    private Project project;
    private JLabel propertyLabel = UserPropertiesPropEditor.createAlignedLabel(null);
    private JTextField propertyField = new JTextField();
    private JLabel valueLabel = UserPropertiesPropEditor.createAlignedLabel(null);
    private JTextField valueField = new JTextField();
    private final Action BROWSE_ACTION = new AbstractAction("Browse..."){

        @Override
        public void actionPerformed(ActionEvent param1) {
            UserPropertiesPropEditor.this.browse();
        }
    };
    private JButton browseButton = new JButton(this.BROWSE_ACTION);

    public UserPropertiesPropEditor(final NameValueRow param1, Project param2) {
        super(param1);
        this.project = param2;
        this.propertyLabel.setName("PropertyLabel");
        this.propertyField.setName("Property");
        this.valueField.setName("Value");
        this.valueLabel.setName("ValueLabel");
        String v3 = this.getEditorName();
        ResourceBundleHelper.localizeComponent(v3, this.propertyField);
        ResourceBundleHelper.localizeComponent(v3, this.propertyLabel);
        ResourceBundleHelper.localizeComponent(v3, this.valueField);
        ResourceBundleHelper.localizeComponent(v3, this.valueLabel);
        this.propertyField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param12) {
                String v3;
                String v2 = param1.getName();
                if (!v2.equals(v3 = UserPropertiesPropEditor.this.propertyField.getText())) {
                    param1.setName(v3);
                    UserPropertiesPropEditor.this.propertyChangeSupport.firePropertyChange("key", v2, v3);
                }
            }
        });
        this.valueField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param12) {
                String v3;
                String v2 = param1.getValue();
                if (!v2.equals(v3 = UserPropertiesPropEditor.this.valueField.getText())) {
                    param1.setValue(v3);
                    UserPropertiesPropEditor.this.propertyChangeSupport.firePropertyChange("value", v2, v3);
                }
            }
        });
    }

    @Override
    public String getEditorName() {
        return "UserPropertiesPropEditor";
    }

    @Override
    public void setPropertyModel(BuilderPanel param1) {
        param1.setVisible(true);
        param1.getPrimaryComponent().addComponentSpanned(new JLabel(ResourceBundleHelper.getString("UserPropertiesPropEditor" + ".SubTitle")));
        param1.getPrimaryComponent().addComponent(this.propertyLabel).addComponentSpanned(this.propertyField);
        param1.getPrimaryComponent().addComponent(this.valueLabel).addComponentWithSpan(this.valueField, 3).addComponentSpanned(this.browseButton);
        this.createLabel();
    }

    private final void createLabel() {
        this.propertyField.setText(((NameValueRow)this.source).getName());
        this.valueField.setText(((NameValueRow)this.source).getValue());
    }

    private final void browse() {
        File[] v2;
        File v1 = this.project.getDoxFile();
        if (v1 == null) {
            v1 = FileChooserHelper.getHomeDirectory(DocumentFileType.PROPERTY_FILE);
        }
        if ((v2 = FileChooserHelper.chooseMultipleFiles("Choose one or many, files or directories", v1, DocumentFileType.PROPERTY_FILE, "Select", true, this.browseButton)) == null || v2.length == 0) {
            return;
        }
        StringBuilder v3 = new StringBuilder();
        for (int v4 = 0; v4 < v2.length; ++v4) {
            File v5 = v2[v4];
            String v6 = FileUtils.getRelativePathOrAbsolute(v1, v5);
            v3.append(v6);
            if (v4 >= v2.length - 1) continue;
            v3.append("${path.separator}");
        }
        this.valueField.setText(v3.toString());
    }
}

