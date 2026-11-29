package com.preemptive.dasho;

import com.preemptive.dasho.AbstractDocumentChangeListener;
import com.preemptive.dasho.AbstractPropertyModel;
import com.preemptive.dasho.BuilderPanel;
import com.preemptive.dasho.ComboBoxRenderer;
import com.preemptive.dasho.HelpContentView;
import com.preemptive.dasho.LibraryPathElement;
import com.preemptive.dasho.LinkTextPane;
import com.preemptive.dasho.ListModelAdapter;
import com.preemptive.dasho.Project;
import com.preemptive.dasho.ResourceBundleHelper;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.DefaultListSelectionModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;

public class ClassNameEntryAction
extends AbstractPropertyModel<LibraryPathElement> {
    private String tagName = "InputPathElementPropEditor";
    private BuilderPanel sourceTree = null;
    private JLabel messageLabel = new JLabel();
    private JTextField nameField = new JTextField();
    private JLabel hintLabel = new JLabel();
    public DefaultListSelectionModel selectionModel = new DefaultListSelectionModel();
    private JComboBox kindCombo = new JComboBox();
    public final LinkTextPane helpPane = new LinkTextPane("HelpLink");

    public ClassNameEntryAction(final LibraryPathElement param1, final ListModelAdapter param2, final int param3, HelpContentView param4) {
        super(param1);
        this.nameField.setName("Name");
        this.messageLabel.setName("NameLabel");
        this.hintLabel.setName("TypeLabel");
        this.kindCombo.setName("Type");
        final String v5 = this.getEditorName();
        ResourceBundleHelper.localizeComponent(v5, this.nameField);
        ResourceBundleHelper.localizeComponent(v5, this.messageLabel);
        ResourceBundleHelper.localizeComponent(v5, this.hintLabel);
        ResourceBundleHelper.localizeComponent(v5, this.kindCombo);
        this.hintLabel.setName("TypeLabel");
        this.kindCombo.setName("Type");
        ResourceBundleHelper.localizeComponent(v5, this.kindCombo);
        ResourceBundleHelper.localizeComponent(v5, this.hintLabel);
        this.kindCombo.addItem(ResourceBundleHelper.getString(v5 + ".None.text"));
        this.kindCombo.addItem(ResourceBundleHelper.getString(v5 + ".Library.text"));
        this.kindCombo.addItem(ResourceBundleHelper.getString(v5 + ".Extensiblelibrary.text"));
        this.kindCombo.addItem(ResourceBundleHelper.getString(v5 + ".SpringBoot.text"));
        this.helpPane.setText(ResourceBundleHelper.getString(v5 + ".HelpLink"));
        this.nameField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param12) {
                String v3;
                String v2 = Project.getLocationForHkr(param1);
                if (HelpContentView.equalsIgnoreCase(v2, v3 = ClassNameEntryAction.this.nameField.getText())) {
                    param2.set(param3, new LibraryPathElement(v3, (String)ClassNameEntryAction.this.kindCombo.getItemAt(ClassNameEntryAction.this.kindCombo.getSelectedIndex()), null));
                    ClassNameEntryAction.this.propertyChangeSupport.firePropertyChange("name", v2, v3);
                    param2.fireElementUpdated(param3);
                }
                DefaultListSelectionModel v4 = new DefaultListSelectionModel();
                v4.addSelectionInterval(0, 2);
                ComboBoxRenderer v5 = new ComboBoxRenderer(v4);
                ClassNameEntryAction.this.kindCombo.setRenderer(v5);
                if (v3.length() == 0 || !v3.toUpperCase().endsWith(".JAR") && !v3.toUpperCase().endsWith(".WAR")) {
                    ClassNameEntryAction.this.kindCombo.setSelectedIndex(0);
                } else {
                    v4.addSelectionInterval(3, 3);
                }
            }
        });
        this.kindCombo.addActionListener(new ActionListener(){

            @Override
            public void actionPerformed(ActionEvent param12) {
                String v2 = param1.getHandler();
                String v3 = (String)ClassNameEntryAction.this.kindCombo.getItemAt(ClassNameEntryAction.this.kindCombo.getSelectedIndex());
                String v4 = ClassNameEntryAction.this.nameField.getText();
                if ((v4.length() == 0 || !v4.toUpperCase().endsWith(".JAR") && !v4.toUpperCase().endsWith(".WAR")) && ResourceBundleHelper.getString(v5 + ".SpringBoot.text").equalsIgnoreCase(v3)) {
                    ClassNameEntryAction.this.kindCombo.setSelectedIndex(0);
                    v3 = (String)ClassNameEntryAction.this.kindCombo.getItemAt(ClassNameEntryAction.this.kindCombo.getSelectedIndex());
                }
                if (HelpContentView.equalsIgnoreCase(v2, v3)) {
                    param2.set(param3, new LibraryPathElement(ClassNameEntryAction.this.nameField.getText(), v3, null));
                    ClassNameEntryAction.this.propertyChangeSupport.firePropertyChange("handler", v2, v3);
                    param2.fireElementUpdated(param3);
                }
            }
        });
    }

    @Override
    public String getEditorName() {
        return this.tagName;
    }

    @Override
    public void setPropertyModel(BuilderPanel param1) {
        this.sourceTree = param1;
        ResourceBundleHelper.localizeComponent(this.getEditorName(), param1);
        param1.getPrimaryComponent().addComponentSpanned(new JLabel(ResourceBundleHelper.getString(this.tagName + ".SubTitle")));
        param1.getPrimaryComponent().addComponent(this.messageLabel).addComponentSpanned(this.nameField);
        param1.getPrimaryComponent().addComponent(this.hintLabel).addComponentSpanned(this.kindCombo);
        param1.getPrimaryComponent().addComponent(new JLabel()).addComponentSpanned(this.helpPane);
        this.nameField.setText(((LibraryPathElement)((Object)this.source)).getLocation());
        if (((LibraryPathElement)((Object)this.source)).getHandler() != null) {
            this.kindCombo.setSelectedItem(((LibraryPathElement)((Object)this.source)).getHandler());
        }
    }

    public static JTextField accessGetNameField(ClassNameEntryAction inst) {
        return inst.nameField;
    }
}
