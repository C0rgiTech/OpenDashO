package com.preemptive.dasho.gui.panels;
import com.preemptive.dasho.gui.controls.LabelFactory;


import com.preemptive.dasho.gui.controls.AbstractDocumentChangeListener;
import com.preemptive.dasho.gui.controls.AbstractPropertyModel;
import com.preemptive.dasho.engine.strings.DecrypterTypeModel;
import com.preemptive.dasho.support.io.DocumentFileType;
import com.preemptive.dasho.gui.controls.FilePathTextField;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.rules.ProjectListener;
import com.preemptive.dasho.gui.controls.RegexTypeComboBox;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.gui.controls.UiMetrics;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.DefaultBoundedRangeModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;

public final class StringEncryptionPanel
extends HelpContentView
implements ProjectListener {
    private boolean encryptStrings;
    private static final String inputPath = ResourceBundleHelper.getBuildDate();
    private static final String outputPath = ResourceBundleHelper.getString("StringEncryption.InputBrowse.title");
    private static final String decrypterClass = ResourceBundleHelper.getString("StringEncryption.OutputBrowse.title");
    private final MainWindow mainWindow;
    private final JCheckBox encryptStringsCheckBox = new JCheckBox();
    private final JCheckBox useInternCheckBox = new JCheckBox();
    private final JTextField decrypterClassField = new JTextField();
    private final JTextField inputField = new FilePathTextField(this);
    private final JTextField outputField = new FilePathTextField(this);
    private final JLabel warningLabel = StringEncryptionPanel.createHeadingLabel((String)"StringEncryption.RemovalWarning");
    private final List<JComponent> excludedPatterns = new ArrayList<JComponent>();
    private final Action inputBrowseAction = ResourceBundleHelper.localizeAction("StringEncryption.InputBrowseAction", new AbstractAction(inputPath){

        @Override
        public void actionPerformed(ActionEvent param1) {
            String v3;
            String v2 = StringEncryptionPanel.this.inputField.getText();
            if (HelpContentView.equalsIgnoreCase(v2, v3 = StringEncryptionPanel.this.resolveTitle(outputPath, v2, DocumentFileType.PROPERTY_CLASS_ALT2))) {
                StringEncryptionPanel.this.inputField.setText(v3);
                StringEncryptionPanel.this.getProject().setStringencryptForString(v3);
            }
        }
    });
    private final Action outputBrowseAction = ResourceBundleHelper.localizeAction("StringEncryption.OutputBrowseAction", new AbstractAction(inputPath){

        @Override
        public void actionPerformed(ActionEvent param1) {
            String v3;
            String v2 = StringEncryptionPanel.this.outputField.getText();
            if (HelpContentView.equalsIgnoreCase(v2, v3 = StringEncryptionPanel.this.resolveDescription(decrypterClass, v2, DocumentFileType.PROPERTY_CLASS_ALT2, true, true))) {
                StringEncryptionPanel.this.outputField.setText(v3);
                StringEncryptionPanel.this.getProject().setStringencrypt(v3);
            }
        }
    });
    private final PropertyChangeListener encryptLevelListener = param1 -> this.projectOpened(this.getProject());
    private final PropertyChangeListener encryptImplementationsListener = param1 -> {
        this.updateActions();
        this.projectOpened(this.getProject());
    };
    private final Action editDecrypterClassAction = ResourceBundleHelper.localizeAction("StringEncryption.EditDecrypterClassAction", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            StringEncryptionPanel stringEncryptionPanel = StringEncryptionPanel.this;
            DecrypterPropertyEditor v2 = stringEncryptionPanel.new DecrypterPropertyEditor(stringEncryptionPanel.getProject());
            v2.addPropertyChangeListener(StringEncryptionPanel.this.encryptImplementationsListener);
            new TextInputDialog(StringEncryptionPanel.this.getMainWindow(), v2).setVisible(true);
            v2.removePropertyChangeListener(StringEncryptionPanel.this.encryptImplementationsListener);
        }
    });
    private final DefaultBoundedRangeModel encryptLevelModel = new DefaultBoundedRangeModel(1, 0, 1, 10);
    private final JSlider encryptLevelSlider = new JSlider(this.encryptLevelModel);
    private final DefaultBoundedRangeModel encryptImplementationsModel = new DefaultBoundedRangeModel(1, 0, 1, 10);
    private final JSlider encryptImplementationsSlider = new JSlider(this.encryptImplementationsModel);

    public StringEncryptionPanel(MainWindow param12) {
        super(new GridBagLayout());
        this.encryptStringsCheckBox.setName("EncryptStrings");
        this.useInternCheckBox.setName("UseIntern");
        this.decrypterClassField.setName("DecrypterClass");
        this.decrypterClassField.setEditable(false);
        this.encryptLevelSlider.setName("EncryptLevel");
        this.encryptImplementationsSlider.setName("EncryptImplementations");
        this.inputField.setName("Input");
        this.outputField.setName("Output");
        this.mainWindow = param12;
    }

    @Override
    public void initialize() {
        int v1 = UiMetrics.getLineHeightOf(this);
        this.add((Component)StringEncryptionPanel.createFieldLabel((String)"StringEncryption", (int)v1, (int)v1), new GridBagConstraintsBuilder(0, 0).gridWidth(4).fillBoth());
        this.add((Component)StringEncryptionPanel.createHeadingLabel((String)"StringEncryption.EncryptStringsLabel"), new GridBagConstraintsBuilder(2, 0).anchorSouth().insetTopLeft(v1));
        this.add((Component)StringEncryptionPanel.wrapComponent((JComponent)this.encryptStringsCheckBox), new GridBagConstraintsBuilder(2, 1).anchorSouthEast().insetTopCorner(v1));
        this.add((Component)StringEncryptionPanel.createHeadingLabel((String)"StringEncryption.EncryptLevelLabel"), new GridBagConstraintsBuilder(3, 0).anchorEast().insetTopLeft(v1));
        this.add((Component)StringEncryptionPanel.wrapComponent((JComponent)this.encryptLevelSlider), new GridBagConstraintsBuilder(3, 1).fillBoth().expandX().insetTopLeft(v1));
        this.add((Component)StringEncryptionPanel.createContentPanel(), new GridBagConstraintsBuilder(3, 2).fillBoth().weightX(2.0).insetTopRight(v1));
        this.add((Component)StringEncryptionPanel.createHeadingLabel((String)"StringEncryption.EncryptImplementationsLabel"), new GridBagConstraintsBuilder(4, 0).anchorEast().insetTopLeft(v1));
        this.add((Component)StringEncryptionPanel.wrapComponent((JComponent)this.encryptImplementationsSlider), new GridBagConstraintsBuilder(4, 1).weightX(2.0).fillBoth().insetTopLeft(v1));
        this.add((Component)StringEncryptionPanel.createContentPanel(), new GridBagConstraintsBuilder(4, 2).fillBoth().weightX(2.0).insetTopRight(v1));
        this.add((Component)StringEncryptionPanel.createHeadingLabel((String)"StringEncryption.DecrypterClassLabel"), new GridBagConstraintsBuilder(5, 0).anchorSouth().insetTopLeft(v1));
        this.add((Component)this.decrypterClassField, new GridBagConstraintsBuilder(5, 1).fillBoth().gridWidth(2).insetTopLeft(v1));
        this.add((Component)StringEncryptionPanel.wrapComponent((JComponent)new JButton(this.editDecrypterClassAction)), new GridBagConstraintsBuilder(5, 3).fillBoth().insetTopCorner(v1));
        this.add((Component)StringEncryptionPanel.createHeadingLabel((String)"StringEncryption.UseInternLabel"), new GridBagConstraintsBuilder(6, 0).anchorSouth().insetTopLeft(v1));
        this.add((Component)StringEncryptionPanel.wrapComponent((JComponent)this.useInternCheckBox), new GridBagConstraintsBuilder(6, 1).fillBoth().insetTopLeft(v1));
        JLabel v2 = StringEncryptionPanel.createHeadingLabel((String)"StringEncryption.InputLabel");
        this.excludedPatterns.add(v2);
        this.add((Component)v2, new GridBagConstraintsBuilder(7, 0).anchorSouth().insetTopLeft(v1));
        this.excludedPatterns.add(this.inputField);
        this.add((Component)this.inputField, new GridBagConstraintsBuilder(7, 1).fillBoth().gridWidth(2).insetTopLeft(v1));
        JButton v3 = new JButton(this.inputBrowseAction);
        this.excludedPatterns.add(v3);
        this.add((Component)v3, new GridBagConstraintsBuilder(7, 3).fillBoth().insetTopCorner(v1));
        JLabel v4 = StringEncryptionPanel.createHeadingLabel((String)"StringEncryption.OutputLabel");
        this.excludedPatterns.add(v4);
        this.add((Component)v4, new GridBagConstraintsBuilder(8, 0).anchorSouth().insetTopLeft(v1));
        this.excludedPatterns.add(this.outputField);
        this.add((Component)this.outputField, new GridBagConstraintsBuilder(8, 1).fillBoth().gridWidth(2).insetTopLeft(v1));
        JComponent v5 = StringEncryptionPanel.wrapComponent((JComponent)new JButton(this.outputBrowseAction));
        this.excludedPatterns.add(v5);
        this.add((Component)v5, new GridBagConstraintsBuilder(8, 3).fillBoth().insetTopCorner(v1));
        this.add((Component)this.warningLabel, new GridBagConstraintsBuilder(9, 0).gridWidth(4).insetTopLeft(v1).fillBoth());
        this.warningLabel.setCursor(Cursor.getPredefinedCursor(12));
        this.add((Component)StringEncryptionPanel.createContentPanel(), new GridBagConstraintsBuilder(10, 1).fillHorizontal().expandBoth().gridWidth(2).insetBottom(v1));
        this.updateEnabledState();
        ResourceBundleHelper.localizeComponent("StringEncryption", this);
    }

    private final void setEncryptStrings(boolean param1) {
        for (JComponent v3 : this.excludedPatterns) {
            v3.setVisible(param1);
        }
    }

    private final void updateEnabledState() {
        this.encryptStringsCheckBox.addItemListener(param1 -> {
            Project v2;
            if (!this.encryptStrings && (v2 = this.getProject()) != null) {
                boolean v3 = this.encryptStringsCheckBox.isSelected();
                if (v2.isOptionForDefault3() != v3) {
                    v2.setStringencryptForBoolean(v3);
                    this.refresh();
                    this.updateActions();
                }
            }
        });
        this.useInternCheckBox.addItemListener(param1 -> {
            Project v2;
            if (!this.encryptStrings && (v2 = this.getProject()) != null) {
                boolean v3 = this.useInternCheckBox.isSelected();
                if (v2.isStringencrypt() != v3) {
                    v2.setUseInternForBoolean(v3);
                    this.refresh();
                    this.updateActions();
                }
            }
        });
        this.encryptLevelModel.addChangeListener(param1 -> {
            Project v2;
            if (!this.encryptStrings && (v2 = this.getProject()) != null) {
                int v3 = this.encryptLevelModel.getValue();
                if (v2.getStringencrypt() != v3) {
                    v2.setLevel(v3);
                    this.refresh();
                    this.updateActions();
                }
            }
        });
        this.encryptImplementationsModel.addChangeListener(param1 -> {
            Project v2;
            if (!this.encryptStrings && (v2 = this.getProject()) != null) {
                int v3 = this.encryptImplementationsModel.getValue();
                if (v2.getStringencryptForDefault() != v3) {
                    v2.setImplementations(v3);
                    this.refresh();
                    this.updateActions();
                }
            }
        });
        this.outputField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param1) {
                Project v2;
                if (!StringEncryptionPanel.this.encryptStrings && (v2 = StringEncryptionPanel.this.getProject()) != null) {
                    String v3 = StringEncryptionPanel.this.outputField.getText();
                    if (HelpContentView.equalsIgnoreCase(v2.getSeOutputPath(), v3)) {
                        v2.setStringencrypt(v3);
                        StringEncryptionPanel.this.refresh();
                        StringEncryptionPanel.this.updateActions();
                    }
                }
            }
        });
        this.inputField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param1) {
                Project v2;
                if (!StringEncryptionPanel.this.encryptStrings && (v2 = StringEncryptionPanel.this.getProject()) != null) {
                    String v3 = StringEncryptionPanel.this.inputField.getText();
                    if (HelpContentView.equalsIgnoreCase(v2.getSeInputPath(), v3)) {
                        v2.setStringencryptForString(v3);
                        StringEncryptionPanel.this.refresh();
                        StringEncryptionPanel.this.updateActions();
                    }
                }
            }
        });
        this.warningLabel.addMouseListener(new MouseAdapter(){

            @Override
            public void mouseClicked(MouseEvent param1) {
                StringEncryptionPanel.this.mainWindow.showOptionsPanel();
            }
        });
    }

    @Override
    public void refresh() {
        Project v1 = this.getProject();
        this.encryptStringsCheckBox.setEnabled(this.isWrapText());
        boolean v2 = this.isWrapText() && v1.isOptionForDefault3();
        boolean v3 = v2 && (v1.isMode() || this.inputField.getText().trim().isEmpty());
        this.useInternCheckBox.setEnabled(v2);
        this.decrypterClassField.setEnabled(v3);
        this.editDecrypterClassAction.setEnabled(v3);
        this.encryptLevelSlider.setEnabled(v2);
        this.encryptImplementationsSlider.setEnabled(v3);
        this.inputField.setEnabled(v2);
        this.inputBrowseAction.setEnabled(v2);
        this.outputField.setEnabled(v2);
        this.outputBrowseAction.setEnabled(v2);
        this.warningLabel.setVisible(v1 == null || !v1.isMode());
    }

    @Override
    public void setProject2(Project param1) {
        if (param1 != null) {
            param1.removePropertyChangeListener("stringEncryption", this.encryptLevelListener);
            param1.addPropertyChangeListener("stringEncryption", this.encryptLevelListener);
            this.setEncryptStrings(!param1.isMode());
        } else {
            this.setEncryptStrings(true);
        }
        this.projectOpened(param1);
    }

    public void projectOpened(Project param1) {
        try {
            this.encryptStrings = true;
            if (param1 == null) {
                this.encryptStringsCheckBox.setSelected(false);
                this.useInternCheckBox.setSelected(false);
                this.decrypterClassField.setText(null);
                this.encryptLevelModel.setValue(1);
                this.encryptImplementationsModel.setValue(1);
            } else {
                this.encryptStringsCheckBox.setSelected(param1.isOptionForDefault3());
                this.useInternCheckBox.setSelected(param1.isStringencrypt());
                this.decrypterClassField.setText(param1.getDecrypter().getDescription());
                this.encryptLevelModel.setValue(param1.getStringencrypt());
                this.encryptImplementationsModel.setValue(param1.getStringencryptForDefault());
                this.inputField.setText(param1.getSeInputPath());
                this.outputField.setText(param1.getSeOutputPath());
            }
            this.refresh();
            return;
        }
        finally {
            this.encryptStrings = false;
        }
    }

    @Override
    public void projectClosed(Project param1) {
    }

    public final class DecrypterPropertyEditor
    extends AbstractPropertyModel<DecrypterTypeModel> {
        private final JLabel modifiersLabel;
        private final JTextField modifiersField;
        private final JLabel nameLabel;
        private final JTextField nameField;
        private final JLabel typeLabel;
        private final RegexTypeComboBox typeCombo;
        private final JLabel excludeLabel;
        private final JTextField excludeField;
        private boolean lastEntryValid;

        public DecrypterPropertyEditor(final Project param22) {
            super(param22.getDecrypter());
            this.modifiersLabel = LabelFactory.createAlignedLabel(null);
            this.modifiersField = new JTextField();
            this.nameLabel = LabelFactory.createAlignedLabel(null);
            this.nameField = new JTextField();
            this.typeLabel = LabelFactory.createAlignedLabel(null);
            this.typeCombo = new RegexTypeComboBox();
            this.excludeLabel = LabelFactory.createAlignedLabel(null);
            this.excludeField = new JTextField();
            this.modifiersLabel.setName("ModifiersLabel");
            this.modifiersField.setName("Modifiers");
            this.nameLabel.setName("NameLabel");
            this.nameField.setName("Name");
            this.typeLabel.setName("TypeLabel");
            this.typeCombo.setName("Type");
            this.excludeLabel.setName("ExcludeLabel");
            this.excludeField.setName("Excludes");
            String v3 = this.getEditorName();
            ResourceBundleHelper.localizeComponent(v3, this.nameLabel);
            ResourceBundleHelper.localizeComponent(v3, this.nameField);
            ResourceBundleHelper.localizeComponent(v3, this.modifiersLabel);
            ResourceBundleHelper.localizeComponent(v3, this.modifiersField);
            ResourceBundleHelper.localizeComponent(v3, this.typeLabel);
            ResourceBundleHelper.localizeComponent(v3, this.typeCombo);
            ResourceBundleHelper.localizeComponent(v3, this.excludeLabel);
            ResourceBundleHelper.localizeComponent(v3, this.excludeField);
            this.modifiersField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

                @Override
                public void onDocumentChanged(DocumentEvent param1) {
                    String v2 = ((DecrypterTypeModel)DecrypterPropertyEditor.this.source).getModifierText();
                    String v3 = DecrypterPropertyEditor.this.modifiersField.getText();
                    if (!v3.equals(v2)) {
                        ((DecrypterTypeModel)DecrypterPropertyEditor.this.source).setModifierText(v3);
                        param22.setDecrypter((DecrypterTypeModel)DecrypterPropertyEditor.this.source);
                        DecrypterPropertyEditor.this.propertyChangeSupport.firePropertyChange("modifiers", v2, v3);
                    }
                }
            });
            this.nameField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

                @Override
                public void onDocumentChanged(DocumentEvent param1) {
                    String v2 = ((DecrypterTypeModel)DecrypterPropertyEditor.this.source).getName();
                    String v3 = DecrypterPropertyEditor.this.nameField.getText();
                    if (!v3.equals(v2)) {
                        ((DecrypterTypeModel)DecrypterPropertyEditor.this.source).setName(v3);
                        param22.setDecrypter((DecrypterTypeModel)DecrypterPropertyEditor.this.source);
                        DecrypterPropertyEditor.this.propertyChangeSupport.firePropertyChange("name", v2, v3);
                    }
                }
            });
            this.lastEntryValid = this.typeCombo.isEntryValid();
            this.typeCombo.addActionListener(param2 -> {
                boolean v9 = this.lastEntryValid;
                boolean v4;
                if (v9 != (v4 = this.typeCombo.isEntryValid())) {
                    this.lastEntryValid = v4;
                    this.source.setRegex(v4);
                    param22.setDecrypter(this.source);
                    this.propertyChangeSupport.firePropertyChange("regex", v9, v4);
                }
            });
            this.excludeField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

                @Override
                public void onDocumentChanged(DocumentEvent param1) {
                    String v2 = ((DecrypterTypeModel)DecrypterPropertyEditor.this.source).getExcludedPackages();
                    String v3 = DecrypterPropertyEditor.this.excludeField.getText();
                    if (!v3.equals(v2)) {
                        ((DecrypterTypeModel)DecrypterPropertyEditor.this.source).setExcludedPackages(v3);
                        param22.setDecrypter((DecrypterTypeModel)DecrypterPropertyEditor.this.source);
                        DecrypterPropertyEditor.this.propertyChangeSupport.firePropertyChange("excludedPackages", v2, v3);
                    }
                }
            });
        }

        @Override
        public void setPropertyModel(BuilderPanel param1) {
            param1.getPrimaryComponent().addComponentSpanned(new JLabel(ResourceBundleHelper.getString(this.getEditorName() + ".SubTitle")));
            param1.getPrimaryComponent().addComponent(this.excludeLabel).addComponentSpanned(this.excludeField);
            param1.getPrimaryComponent().addComponent(this.modifiersLabel).addComponentSpanned(this.modifiersField);
            param1.getPrimaryComponent().addComponent(this.nameLabel).addComponentSpanned(this.nameField);
            param1.getPrimaryComponent().addComponent(this.typeLabel).addComponentSpanned(this.typeCombo).newRow();
            this.modifiersField.setText(((DecrypterTypeModel)this.source).getModifierText());
            this.nameField.setText(((DecrypterTypeModel)this.source).getName());
            this.typeCombo.setEntryValid(((DecrypterTypeModel)this.source).isInterface());
            this.excludeField.setText(((DecrypterTypeModel)this.source).getExcludedPackages());
        }

        @Override
        public String getEditorName() {
            return "DecrypterPropEditor";
        }
    }
}
