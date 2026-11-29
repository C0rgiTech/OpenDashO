package com.preemptive.dasho.gui.panels;
import com.preemptive.dasho.gui.controls.LabelFactory;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.Action;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;

import com.preemptive.dasho.gui.controls.AbstractDocumentChangeListener;
import com.preemptive.dasho.gui.controls.FieldHighlighter;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.engine.rename.IdentifierTrie;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.gui.controls.ProjectFieldBinder;
import com.preemptive.dasho.project.rules.ProjectListener;
import com.preemptive.dasho.gui.controls.RenameModeComboBox;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.gui.controls.UiMetrics;
import com.preemptive.exception.InvalidAlphabetException;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.DocumentEvent;
import javax.swing.text.JTextComponent;

public final class ProjectOptionsPanel
extends HelpContentView
implements ProjectListener {
    private boolean currentProject;
    public static final IdentifierTrie[] PROPERTY_KEYS = new IdentifierTrie[]{IdentifierTrie.parent, IdentifierTrie.childFor("abcdef0123456789"), IdentifierTrie.childFor("IVXLCDM"), IdentifierTrie.childFor("\u03b1\u03b2\u03b3\u03b4\u03b5\u03b6\u03b7\u03b8\u03b9\u03ba\u03bb\u03bc\u03bd\u03be\u03bf\u03c0\u03c1\u03c2\u03c3\u03c4\u03c5\u03c6\u03c7\u03c8\u03c9"), IdentifierTrie.childFor("A\u0391\u0410"), IdentifierTrie.childFor("Ool01")};
    private final PropertyChangeListener renameModeCombo = new PropertyChangeListener(){

        @Override
        public void propertyChange(PropertyChangeEvent param1) {
            if (!ProjectOptionsPanel.this.currentProject) {
                ProjectOptionsPanel.this.applyRenameMode(ProjectOptionsPanel.this.getProject());
                ProjectOptionsPanel.this.refresh();
            }
        }
    };
    private final RenameModeComboBox renameClassesCheckBox = new RenameModeComboBox();
    private final JCheckBox renameMethodsCheckBox = new JCheckBox();
    private final JComboBox renameFieldsCheckBox = new JComboBox();
    private final JComboBox nameLengthSpinner = new JComboBox();
    private final JCheckBox minNameLengthSpinner = new JCheckBox();
    private final RenameModeComboBox2 prefixField = new RenameModeComboBox2(){

        @Override
        public String getValue() {
            Project v1 = ProjectOptionsPanel.this.getProject();
            return v1 == null ? null : v1.getClassOptionsAlphabet();
        }

        @Override
        public void setValue(String param1) {
            Project v2 = ProjectOptionsPanel.this.getProject();
            if (v2 != null) {
                v2.setAlphabet(param1);
            }
        }
    };
    private final SpinnerNumberModel suffixField = new SpinnerNumberModel(1, 1, 8, 1);
    private final JSpinner keepNamesField = new JSpinner(this.suffixField);
    private final JTextField excludeField = new JTextField();
    private final JComboBox optionCombo = new JComboBox();
    private final JCheckBox debugCheckBox = new JCheckBox();
    private final RenameModeComboBox2 extraCombo = new RenameModeComboBox2(){

        @Override
        public String getValue() {
            Project v1 = ProjectOptionsPanel.this.getProject();
            return v1 == null ? null : v1.getMemberOptionsAlphabet();
        }

        @Override
        public void setValue(String param1) {
            Project v2 = ProjectOptionsPanel.this.getProject();
            if (v2 != null) {
                v2.setDefaultEncoding(param1);
            }
        }
    };
    private final SpinnerNumberModel verboseCheckBox = new SpinnerNumberModel(1, 1, 8, 1);
    private final JSpinner threadsSpinner = new JSpinner(this.verboseCheckBox);
    private final FieldHighlighter outputField = new FieldHighlighter();
    private final ProjectFieldBinder configCombo;

    public ProjectOptionsPanel() {
        super(new GridBagLayout());
        this.renameClassesCheckBox.setName("Renaming");
        this.renameMethodsCheckBox.setName("RenameAnnotations");
        this.nameLengthSpinner.setName("Classes");
        this.excludeField.setName("Prefix");
        this.optionCombo.setName("Members");
        this.renameFieldsCheckBox.setName("Packages");
        this.minNameLengthSpinner.setName("ClassRandom");
        this.prefixField.setName("ClassAlphabet");
        this.keepNamesField.setName("ClassMinLength");
        this.debugCheckBox.setName("MemberRandom");
        this.extraCombo.setName("MemberAlphabet");
        this.threadsSpinner.setName("MemberMinLength");
        this.renameFieldsCheckBox.addItem(ResourceBundleHelper.getString("RenameOptions.Flatten"));
        this.renameFieldsCheckBox.addItem(ResourceBundleHelper.getString("RenameOptions.Maintain"));
        this.nameLengthSpinner.addItem(ResourceBundleHelper.getString("RenameOptions.Rename"));
        this.nameLengthSpinner.addItem(ResourceBundleHelper.getString("RenameOptions.Keep"));
        this.optionCombo.addItem(ResourceBundleHelper.getString("RenameOptions.Rename"));
        this.optionCombo.addItem(ResourceBundleHelper.getString("RenameOptions.KeepPublic"));
        this.configCombo = new ProjectFieldBinder();
    }

    @Override
    public void initialize() {
        int v1 = UiMetrics.getLineHeightOf(this);
        int v2 = UiMetrics.getCharWidth(this);
        Insets v3 = new Insets(v2, v1, 0, 0);
        Insets v4 = new Insets(v2, v1, 0, v1);
        this.add((Component)ProjectOptionsPanel.e((String)"RenameOptions", (int)v1, (int)v1), new GridBagConstraintsBuilder(0, 0).fillBoth().gridWidth(4));
        this.add((Component)LabelFactory.createAlignedLabel((String)"RenamingLabel"), new GridBagConstraintsBuilder(1, 0).anchorSouth().insets(v3));
        this.add((Component)ProjectOptionsPanel.y((JComponent)this.renameClassesCheckBox), new GridBagConstraintsBuilder(1, 1).anchorSouthEast().insets(v4));
        this.add((Component)LabelFactory.createAlignedLabel((String)"RenameAnnotationsLabel"), new GridBagConstraintsBuilder(2, 0).anchorSouth().insets(v3));
        this.add((Component)ProjectOptionsPanel.y((JComponent)this.renameMethodsCheckBox), new GridBagConstraintsBuilder(2, 1).anchorSouthEast().insets(v4));
        this.add((Component)ProjectOptionsPanel.createHeadingLabel((String)"RenameOptions.ClassesSection"), new GridBagConstraintsBuilder(3, 0).fillBoth().gridWidth(4).insets(v4));
        this.add((Component)LabelFactory.createAlignedLabel((String)"ClassesLabel"), new GridBagConstraintsBuilder(4, 0).anchorSouth().insets(v3));
        this.add((Component)ProjectOptionsPanel.y((JComponent)this.nameLengthSpinner), new GridBagConstraintsBuilder(4, 1).fillBoth().insets(v4));
        this.add((Component)LabelFactory.createAlignedLabel((String)"PackagesLabel"), new GridBagConstraintsBuilder(5, 0).anchorSouth().insets(v3));
        this.add((Component)ProjectOptionsPanel.y((JComponent)this.renameFieldsCheckBox), new GridBagConstraintsBuilder(5, 1).fillBoth().insets(v4));
        this.add((Component)LabelFactory.createAlignedLabel((String)"PrefixLabel"), new GridBagConstraintsBuilder(6, 0).anchorSouth().insets(v3));
        this.add((Component)this.excludeField, new GridBagConstraintsBuilder(6, 1).fillBoth().gridWidth(3).expandX().insets(v4));
        this.add((Component)LabelFactory.createAlignedLabel((String)"AlphabetLabel"), new GridBagConstraintsBuilder(7, 0).anchorSouth().insets(v3));
        this.add((Component)this.prefixField, new GridBagConstraintsBuilder(7, 1).fillBoth().gridWidth(3).expandX().insets(v4));
        this.add((Component)LabelFactory.createAlignedLabel((String)"MinLengthLabel"), new GridBagConstraintsBuilder(8, 0).anchorSouth().insets(v3));
        this.add((Component)ProjectOptionsPanel.y((JComponent)this.keepNamesField), new GridBagConstraintsBuilder(8, 1).anchorSouthEast().insets(v4));
        this.add((Component)LabelFactory.createAlignedLabel((String)"RandomLabel"), new GridBagConstraintsBuilder(8, 2).anchorSouth().insets(v3));
        this.add((Component)ProjectOptionsPanel.y((JComponent)this.minNameLengthSpinner), new GridBagConstraintsBuilder(8, 3).anchorSouthEast().insets(v4));
        this.add((Component)ProjectOptionsPanel.createHeadingLabel((String)"RenameOptions.MembersSection"), new GridBagConstraintsBuilder(9, 0).fillBoth().gridWidth(4).insets(v4));
        this.add((Component)LabelFactory.createAlignedLabel((String)"MembersLabel"), new GridBagConstraintsBuilder(10, 0).anchorSouth().insets(v3));
        this.add((Component)ProjectOptionsPanel.y((JComponent)this.optionCombo), new GridBagConstraintsBuilder(10, 1).fillBoth().insets(v4));
        this.add((Component)LabelFactory.createAlignedLabel((String)"AlphabetLabel"), new GridBagConstraintsBuilder(11, 0).anchorSouth().insets(v3));
        this.add((Component)this.extraCombo, new GridBagConstraintsBuilder(11, 1).fillBoth().gridWidth(3).expandX().insets(v4));
        this.add((Component)LabelFactory.createAlignedLabel((String)"MinLengthLabel"), new GridBagConstraintsBuilder(12, 0).anchorSouth().insets(v3));
        this.add((Component)ProjectOptionsPanel.y((JComponent)this.threadsSpinner), new GridBagConstraintsBuilder(12, 1).anchorSouthEast().insets(v4));
        this.add((Component)LabelFactory.createAlignedLabel((String)"RandomLabel"), new GridBagConstraintsBuilder(12, 2).anchorSouth().insets(v3));
        this.add((Component)ProjectOptionsPanel.y((JComponent)this.debugCheckBox), new GridBagConstraintsBuilder(12, 3).anchorSouthEast().insets(v4));
        this.add((Component)ProjectOptionsPanel.createContentPanel(), new GridBagConstraintsBuilder(13, 1).expandY().gridWidth(4).insetBottom(v1));
        this.dispose();
        ResourceBundleHelper.localizeComponent("RenameOptions", this);
        this.outputField.rememberToolTip(this.excludeField);
        this.outputField.rememberToolTip(this.prefixField);
        this.outputField.rememberToolTip(this.extraCombo);
    }

    private final void dispose() {
        this.renameClassesCheckBox.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                if (!ProjectOptionsPanel.this.currentProject) {
                    try {
                        ProjectOptionsPanel.getRenameModeCombo(ProjectOptionsPanel.this, true);
                        if (ProjectOptionsPanel.this.renameClassesCheckBox.applyToProject(ProjectOptionsPanel.this.getProject())) {
                            ProjectOptionsPanel.this.refresh();
                            ProjectOptionsPanel.this.updateActions();
                        }
                    }
                    finally {
                        ProjectOptionsPanel.getRenameModeCombo(ProjectOptionsPanel.this, false);
                    }
                }
            }
        });
        this.renameMethodsCheckBox.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                Project v2;
                if (!ProjectOptionsPanel.this.currentProject && (v2 = ProjectOptionsPanel.this.getProject()) != null) {
                    boolean v3 = ProjectOptionsPanel.this.renameMethodsCheckBox.isSelected();
                    if (v2.isRenameAnnotations() != v3) {
                        v2.setRenameAnnotations(v3);
                        ProjectOptionsPanel.this.refresh();
                        ProjectOptionsPanel.this.updateActions();
                    }
                }
            }
        });
        this.renameFieldsCheckBox.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                Project v2;
                if (!ProjectOptionsPanel.this.currentProject && (v2 = ProjectOptionsPanel.this.getProject()) != null && ProjectOptionsPanel.this.configCombo.applyComboBox(v2, ProjectOptionsPanel.this.renameFieldsCheckBox)) {
                    ProjectOptionsPanel.this.applySuffixOptions(v2);
                    ProjectOptionsPanel.this.applyDebugOptions(v2);
                    ProjectOptionsPanel.this.applyThreadOptions(v2);
                    ProjectOptionsPanel.this.applyOutputOptions(v2);
                    ProjectOptionsPanel.this.refresh();
                    ProjectOptionsPanel.this.updateActions();
                }
            }
        });
        this.nameLengthSpinner.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                Project v2;
                if (!ProjectOptionsPanel.this.currentProject && (v2 = ProjectOptionsPanel.this.getProject()) != null) {
                    boolean v3;
                    boolean bl = v3 = ProjectOptionsPanel.this.nameLengthSpinner.getSelectedIndex() == 0;
                    if (v3 != v2.isClassOptionsRename()) {
                        v2.setRename(v3);
                        ProjectOptionsPanel.this.applyRenameMembers(v2);
                        ProjectOptionsPanel.this.applyDebugOptions(v2);
                        ProjectOptionsPanel.this.applyExcludeOptions(v2);
                        ProjectOptionsPanel.this.applyThreadOptions(v2);
                        ProjectOptionsPanel.this.applyOutputOptions(v2);
                        ProjectOptionsPanel.this.refresh();
                        ProjectOptionsPanel.this.updateActions();
                    }
                }
            }
        });
        this.minNameLengthSpinner.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                Project v2;
                if (!ProjectOptionsPanel.this.currentProject && (v2 = ProjectOptionsPanel.this.getProject()) != null && ProjectOptionsPanel.this.configCombo.applyCheckBox(v2, ProjectOptionsPanel.this.minNameLengthSpinner)) {
                    ProjectOptionsPanel.this.refresh();
                    ProjectOptionsPanel.this.updateActions();
                }
            }
        });
        this.keepNamesField.addChangeListener(new ChangeListener(){

            @Override
            public void stateChanged(ChangeEvent param1) {
                int v3;
                Project v2;
                if (!ProjectOptionsPanel.this.currentProject && (v2 = ProjectOptionsPanel.this.getProject()) != null && (v3 = ProjectOptionsPanel.this.suffixField.getNumber().intValue()) != v2.getClassOptionsMinlength()) {
                    v2.setMinlength(v3);
                    ProjectOptionsPanel.this.refresh();
                    ProjectOptionsPanel.this.updateActions();
                }
            }
        });
        this.optionCombo.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                Project v2;
                if (!ProjectOptionsPanel.this.currentProject && (v2 = ProjectOptionsPanel.this.getProject()) != null) {
                    boolean v3;
                    boolean bl = v3 = ProjectOptionsPanel.this.optionCombo.getSelectedIndex() == 1;
                    if (v3 != v2.isMemberOptionsKeeppublics()) {
                        v2.setMemberOptionsKeeppublics(v3);
                        ProjectOptionsPanel.this.refresh();
                        ProjectOptionsPanel.this.updateActions();
                    }
                }
            }
        });
        this.debugCheckBox.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                Project v2;
                if (!ProjectOptionsPanel.this.currentProject && (v2 = ProjectOptionsPanel.this.getProject()) != null) {
                    boolean v3 = ProjectOptionsPanel.this.debugCheckBox.isSelected();
                    if (v2.isMemberOptionsRandomize() != v3) {
                        v2.setMemberOptionsRandomize(v3);
                        ProjectOptionsPanel.this.refresh();
                        ProjectOptionsPanel.this.updateActions();
                    }
                }
            }
        });
        this.threadsSpinner.addChangeListener(new ChangeListener(){

            @Override
            public void stateChanged(ChangeEvent param1) {
                int v3;
                Project v2;
                if (!ProjectOptionsPanel.this.currentProject && (v2 = ProjectOptionsPanel.this.getProject()) != null && (v3 = ProjectOptionsPanel.this.verboseCheckBox.getNumber().intValue()) != v2.getMemberOptionsMinlength()) {
                    v2.setMemberOptionsMinlength(v3);
                    ProjectOptionsPanel.this.refresh();
                    ProjectOptionsPanel.this.updateActions();
                }
            }
        });
        this.excludeField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param1) {
                Project v2;
                if (!ProjectOptionsPanel.this.currentProject && (v2 = ProjectOptionsPanel.this.getProject()) != null && ProjectOptionsPanel.this.configCombo.applyTextField(v2, ProjectOptionsPanel.this.excludeField)) {
                    ProjectOptionsPanel.this.refresh();
                    ProjectOptionsPanel.this.updateActions();
                }
            }
        });
    }

    @Override
    public void setProject2(Project param1) {
        if (param1 != null) {
            param1.removePropertyChangeListener("renameMode", this.renameModeCombo);
            param1.addPropertyChangeListener("renameMode", this.renameModeCombo);
        }
        this.applyRenameMode(param1);
        this.applyRenameClasses(param1);
        this.applyRenameMembers(param1);
        this.applySuffixOptions(param1);
        this.applyExcludeOptions(param1);
        this.applyThreadOptions(param1);
        this.applyOutputOptions(param1);
        this.applyKeepNames(param1);
        this.applyVerboseOptions(param1);
        this.applyProjectSettings(param1);
        this.applyPrefixOptions(param1);
        this.applyDebugOptions(param1);
        this.refresh();
    }

    private final void applyRenameMode(Project param1) {
        try {
            this.currentProject = true;
            this.renameClassesCheckBox.setProject(param1);
            return;
        }
        finally {
            this.currentProject = false;
        }
    }

    private final void applyRenameClasses(Project param1) {
        try {
            this.currentProject = true;
            this.renameMethodsCheckBox.setSelected(param1 == null || param1.isRenameAnnotations());
            return;
        }
        finally {
            this.currentProject = false;
        }
    }

    private final void applyRenameMembers(Project param1) {
        try {
            this.currentProject = true;
            this.renameFieldsCheckBox.setSelectedIndex(param1 == null ? -1 : (!param1.isClassOptionsRename() || param1.isClassOptionsKeeppackages() ? 1 : 0));
            this.configCombo.applyComboBox(param1, this.renameFieldsCheckBox);
            return;
        }
        finally {
            this.currentProject = false;
        }
    }

    private final void applyExcludeOptions(Project param1) {
        try {
            this.currentProject = true;
            this.minNameLengthSpinner.setSelected(param1 != null && param1.isClassOptionsRename() && param1.isClassOptionsRandomize());
            this.configCombo.applyCheckBox(param1, this.minNameLengthSpinner);
            return;
        }
        finally {
            this.currentProject = false;
        }
    }

    private final void applyPrefixOptions(Project param1) {
        try {
            this.currentProject = true;
            this.debugCheckBox.setSelected(param1 != null && param1.isMemberOptionsRandomize());
            return;
        }
        finally {
            this.currentProject = false;
        }
    }

    private final void applySuffixOptions(Project param1) {
        try {
            this.currentProject = true;
            this.nameLengthSpinner.setSelectedIndex(param1 == null ? -1 : (param1.isClassOptionsRename() ? 0 : 1));
            return;
        }
        finally {
            this.currentProject = false;
        }
    }

    private final void applyKeepNames(Project param1) {
        try {
            this.currentProject = true;
            this.optionCombo.setSelectedIndex(param1 == null ? -1 : (param1.isMemberOptionsKeeppublics() ? 1 : 0));
            return;
        }
        finally {
            this.currentProject = false;
        }
    }

    private final void applyDebugOptions(Project param1) {
        try {
            this.currentProject = true;
            this.excludeField.setText(param1 == null ? null : (param1.isClassOptionsRename() ? param1.getClassOptionsPrefix() : null));
            this.configCombo.applyTextField(param1, this.excludeField);
            return;
        }
        finally {
            this.currentProject = false;
        }
    }

    private final void applyVerboseOptions(Project param1) {
        try {
            this.currentProject = true;
            if (param1 != null && param1.isOptionForDefault5()) {
                this.extraCombo.selectItem(param1.getMemberOptionsAlphabet());
            } else {
                this.extraCombo.setSelectedIndex(-1);
            }
            this.commitRange(this.extraCombo);
            return;
        }
        finally {
            this.currentProject = false;
        }
    }

    private final void applyProjectSettings(Project param1) {
        try {
            this.currentProject = true;
            int v2 = 1;
            if (param1 != null && param1.isOptionForDefault5()) {
                v2 = param1.getMemberOptionsMinlength();
            }
            this.verboseCheckBox.setValue(v2);
            return;
        }
        finally {
            this.currentProject = false;
        }
    }

    private final void applyThreadOptions(Project param1) {
        try {
            this.currentProject = true;
            if (param1 != null && param1.isOptionForDefault5() && param1.isClassOptionsRename()) {
                this.prefixField.selectItem(param1.getClassOptionsAlphabet());
            } else {
                this.prefixField.setSelectedIndex(-1);
                param1.setAlphabet(null);
            }
            this.commitRange(this.prefixField);
            return;
        }
        finally {
            this.currentProject = false;
        }
    }

    private final void applyOutputOptions(Project param1) {
        try {
            this.currentProject = true;
            int v2 = 1;
            if (param1 != null && param1.isOptionForDefault5() && param1.isClassOptionsRename()) {
                v2 = param1.getClassOptionsMinlength();
            }
            this.suffixField.setValue(v2);
            param1.setMinlength(v2);
            return;
        }
        finally {
            this.currentProject = false;
        }
    }

    @Override
    public void refresh() {
        Project v1 = this.getProject();
        this.renameClassesCheckBox.setEnabled(this.isWrapText());
        boolean v2 = this.isWrapText() && v1.isOptionForDefault5();
        this.renameMethodsCheckBox.setEnabled(v2);
        this.nameLengthSpinner.setEnabled(v2);
        this.optionCombo.setEnabled(v2);
        this.debugCheckBox.setEnabled(v2);
        this.extraCombo.setEnabled(v2);
        this.threadsSpinner.setEnabled(v2);
        boolean v3 = v1 != null && v1.isClassOptionsRename();
        this.excludeField.setEnabled(v2 && v3);
        this.renameFieldsCheckBox.setEnabled(v2 && v3);
        this.minNameLengthSpinner.setEnabled(v2 && v3);
        this.prefixField.setEnabled(v2 && v3);
        this.keepNamesField.setEnabled(v2 && v3);
    }

    @Override
    public void projectClosed(Project param1) {
    }

    private final void commitRange(RenameModeComboBox2 param1) {
        String v2 = param1.getValue();
        try {
            if (!StringUtils.isNumeric(v2) && !StringUtils.isBlank(v2)) {
                IdentifierTrie.insert(v2);
            }
            this.outputField.restoreCombo(param1);
        }
        catch (InvalidAlphabetException v3) {
            this.outputField.highlightCombo(param1, v3.getMessage());
        }
    }

    public static /* synthetic */ boolean getRenameModeCombo(ProjectOptionsPanel param0, boolean param1) {
        param0.currentProject = param1;
        return param1;
    }

    private abstract class RenameModeComboBox2
    extends JComboBox {
        public RenameModeComboBox2() {
            this.setEditable(true);
            for (IdentifierTrie v5 : PROPERTY_KEYS) {
                this.addItem(v5);
            }
            this.setSelectedIndex(-1);
            this.addActionListener(new ActionListener(){

                @Override
                public void actionPerformed(ActionEvent param1) {
                    Object v2;
                    if (!ProjectOptionsPanel.this.currentProject && (v2 = RenameModeComboBox2.this.getSelectedItem()) != null) {
                        String v3 = RenameModeComboBox2.this.getSelectedItem().toString();
                        RenameModeComboBox2.this.addItemIfMissing(v3);
                        RenameModeComboBox2.this.replaceItem(v3);
                    }
                }
            });
            Component component = this.getEditor().getEditorComponent();
            if (component instanceof JTextComponent) {
                final JTextComponent v3 = (JTextComponent)component;
                v3.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

                    @Override
                    public void onDocumentChanged(DocumentEvent param1) {
                        if (!ProjectOptionsPanel.this.currentProject) {
                            RenameModeComboBox2.this.addItemIfMissing(v3.getText());
                        }
                        ProjectOptionsPanel.this.commitRange(RenameModeComboBox2.this);
                    }
                });
            }
        }

        public void selectItem(String param1) {
            if (param1 == null) {
                this.setSelectedIndex(0);
            } else {
                this.setSelectedItem(param1);
            }
        }

        public void addItemIfMissing(String param1) {
            if (!ProjectOptionsPanel.this.currentProject) {
                if (param1 != null && param1.equals(IdentifierTrie.parent.toString())) {
                    param1 = null;
                }
                if (HelpContentView.equalsIgnoreCase(this.getValue(), param1)) {
                    this.setValue(param1);
                    ProjectOptionsPanel.this.updateActions();
                }
            }
        }

        public void replaceItem(String param1) {
            if ((param1 = param1.trim()).length() == 0) {
                return;
            }
            for (int v2 = 0; v2 < this.getItemCount(); ++v2) {
                int v3 = this.getItemAt(v2).toString().compareTo(param1);
                if (v3 == 0) {
                    return;
                }
                if (v3 <= 0 || v2 < PROPERTY_KEYS.length) continue;
                this.insertItemAt(param1, v2);
                return;
            }
            this.addItem(param1);
        }

        public abstract void setValue(String var1);

        public abstract String getValue();
    }


    private static JComponent e(String param0, int param1, int param2) {
        JTextArea v3 = new JTextArea(param0, param1, param2);
        v3.setLineWrap(true);
        v3.setWrapStyleWord(true);
        return new JScrollPane(v3);
    }
    private static JComponent y(JComponent param0) {
        return param0;
    }
}
