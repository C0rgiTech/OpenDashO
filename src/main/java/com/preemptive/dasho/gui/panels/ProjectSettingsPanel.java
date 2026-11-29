package com.preemptive.dasho.gui.panels;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.Action;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;

import com.preemptive.dasho.gui.controls.AbstractDocumentChangeListener;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.gui.controls.LabelFactory;
import com.preemptive.dasho.gui.controls.LookAndFeelHelper;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.rules.ProjectListener;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.support.text.TextCodec2;
import com.preemptive.dasho.gui.controls.UiMetrics;
import java.awt.Color;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.util.HashMap;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;

public final class ProjectSettingsPanel
extends HelpContentView
implements ProjectListener {
    private static final Color PROPERTY_KEYS = LookAndFeelHelper.getColor("TextField.background");
    private static final Color DEFAULT_VALUES = LookAndFeelHelper.getColor("TextField.disabledBackground");
    private static final String RENAME_FLAGS = ResourceBundleHelper.getString("Premark.Error.BlankWatermark");
    private static final String EXCLUDE_FLAGS = ResourceBundleHelper.getString("Premark.Error.BadWatermarkChar");
    private static final HashMap<String, TextCodec2> RULE_FLAGS = new HashMap();
    private boolean sourceEnabled;
    private TextCodec2 sourceValue;
    private String targetEnabled;
    private final JCheckBox inputPathField = new JCheckBox();
    private final JTextField supportPathField = new JTextField();
    private final JComboBox outputPathField = new JComboBox();
    private final JComboBox jdkHomeField = new JComboBox();
    private final JTextField entryField = new JTextField();
    private final JTextField annotationField = new JTextField();

    public ProjectSettingsPanel() {
        super(new GridBagLayout());
        this.inputPathField.setName("Enable");
        this.supportPathField.setName("Watermark");
        this.outputPathField.setName("Overflow");
        this.outputPathField.addItem(ResourceBundleHelper.getString("Premark.Truncate"));
        this.outputPathField.addItem(ResourceBundleHelper.getString("Premark.Halt"));
        this.jdkHomeField.setName("Encoding");
        this.entryField.setName("Sample");
        this.entryField.setEditable(false);
        this.annotationField.setName("Passphrase");
    }

    @Override
    public void initialize() {
        int v1 = UiMetrics.getLineHeightOf(this);
        this.add((Component)ProjectSettingsPanel.e((String)"Premark", (int)v1, (int)v1), new GridBagConstraintsBuilder(0, 0).fillBoth().gridWidth(3));
        this.add(LabelFactory.createAlignedLabel("EnableLabel"), new GridBagConstraintsBuilder(1, 0).anchorSouth().insetLeft(v1));
        this.add((Component)ProjectSettingsPanel.y((JComponent)this.inputPathField), new GridBagConstraintsBuilder(1, 1).anchorSouthEast().fillBoth().gridWidth(2).insetHorizontal(v1));
        this.add(LabelFactory.createAlignedLabel("WatermarkLabel"), new GridBagConstraintsBuilder(2, 0).anchorSouth().insetTopLeft(v1));
        this.add((Component)this.supportPathField, new GridBagConstraintsBuilder(2, 1).anchorSouthEast().fillBoth().gridWidth(2).insetTopCorner(v1));
        this.add(LabelFactory.createAlignedLabel("OverflowLabel"), new GridBagConstraintsBuilder(3, 0).anchorSouth().insetTopLeft(v1));
        this.add((Component)ProjectSettingsPanel.y((JComponent)this.outputPathField), new GridBagConstraintsBuilder(3, 1).anchorSouthEast().fillBoth().insetTopCorner(v1));
        this.add(LabelFactory.createAlignedLabel("EncodingLabel"), new GridBagConstraintsBuilder(4, 0).anchorSouth().insetTopLeft(v1));
        this.add((Component)ProjectSettingsPanel.y((JComponent)this.jdkHomeField), new GridBagConstraintsBuilder(4, 1).anchorSouthEast().fillBoth().insetTopCorner(v1));
        this.add((Component)this.entryField, new GridBagConstraintsBuilder(5, 1).fillBoth().gridWidth(2).insetTopCorner(v1));
        this.add(LabelFactory.createAlignedLabel("PassphraseLabel"), new GridBagConstraintsBuilder(6, 0).anchorSouth().insetTopLeft(v1));
        this.add((Component)this.annotationField, new GridBagConstraintsBuilder(6, 1).anchorSouthEast().fillBoth().gridWidth(2).insetTopCorner(v1));
        this.add((Component)ProjectSettingsPanel.createContentPanel(), new GridBagConstraintsBuilder(7, 2).expandBoth().insetBottom(v1));
        for (TextCodec2 v5 : TextCodec2.allCodecs()) {
            this.jdkHomeField.addItem(v5.getDescription());
        }
        this.inputPathField.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                ProjectSettingsPanel.this.applyChanges();
            }
        });
        this.outputPathField.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                ProjectSettingsPanel.this.updateInputs();
            }
        });
        this.jdkHomeField.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                ProjectSettingsPanel.this.updateOutputs();
            }
        });
        this.supportPathField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param1) {
                ProjectSettingsPanel.this.resetFields();
            }
        });
        this.annotationField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param1) {
                ProjectSettingsPanel.this.saveProject();
            }
        });
        ResourceBundleHelper.localizeComponent("Premark", this);
        this.targetEnabled = this.supportPathField.getToolTipText();
    }

    @Override
    public void projectClosed(Project param1) {
    }

    @Override
    public void setProject2(Project param1) {
        try {
            this.sourceEnabled = true;
            if (param1 == null) {
                this.inputPathField.setSelected(false);
                this.supportPathField.setText(null);
                this.outputPathField.setSelectedIndex(-1);
                this.jdkHomeField.setSelectedIndex(-1);
                this.annotationField.setText(null);
            } else {
                this.inputPathField.setSelected(param1.isOption());
                this.supportPathField.setText(param1.getWatermark());
                this.outputPathField.setSelectedIndex(param1.isPremark() ? 0 : 1);
                try {
                    this.jdkHomeField.setSelectedItem(TextCodec2.forName(param1.getEncodingName()).getDescription());
                }
                catch (Exception exception) {
                    this.jdkHomeField.setSelectedIndex(-1);
                }
                this.annotationField.setText(param1.getPassphrase());
            }
            this.refresh();
            return;
        }
        finally {
            this.sourceEnabled = false;
        }
    }

    @Override
    public void refresh() {
        Project v1 = this.getProject();
        if (!this.isWrapText() || v1.getDirPath() != null && v1.isMerge() || v1.getApkPath() != null) {
            this.inputPathField.setEnabled(false);
            this.supportPathField.setEnabled(false);
            this.outputPathField.setEnabled(false);
            this.jdkHomeField.setEnabled(false);
            this.annotationField.setEnabled(false);
        } else {
            this.inputPathField.setEnabled(true);
            boolean v2 = this.inputPathField.isSelected();
            this.supportPathField.setEnabled(v2);
            this.outputPathField.setEnabled(v2);
            this.jdkHomeField.setEnabled(v2);
            this.annotationField.setEnabled(v2);
            this.enableRule();
        }
        this.enableRule();
        this.updateEntryPoints();
        this.setFieldText();
    }

    private final void applyChanges() {
        Project v1;
        if (!this.sourceEnabled && (v1 = this.getProject()) != null) {
            v1.setOptionForBoolean(this.inputPathField.isSelected());
            this.refresh();
            this.updateActions();
        }
    }

    private final void resetFields() {
        Project v1;
        if (!this.sourceEnabled && (v1 = this.getProject()) != null) {
            String v2 = this.supportPathField.getText();
            if (v1.getWatermark().equals(v2)) {
                this.setFieldText();
                v1.setWatermark(v2);
                this.refresh();
                this.updateActions();
            }
        }
    }

    private final void setFieldText() {
        if (this.sourceValue == null) {
            this.getFieldText(this.supportPathField, this.targetEnabled);
        } else {
            String v1 = this.supportPathField.getText();
            if (v1.length() == 0) {
                ProjectSettingsPanel.loadProject(this.supportPathField, RENAME_FLAGS);
            } else {
                int v2 = this.sourceValue.getMaxEncodedLength(v1);
                if (v2 < 0) {
                    this.getFieldText(this.supportPathField, this.targetEnabled);
                } else {
                    ProjectSettingsPanel.loadProject(this.supportPathField, String.format(EXCLUDE_FLAGS, Character.valueOf(v1.charAt(v2)), v2, this.sourceValue.getCodecName()));
                }
            }
        }
    }

    private final void getFieldText(JTextField param1, String param2) {
        param1.setBackground(param1.isEnabled() ? PROPERTY_KEYS : DEFAULT_VALUES);
        param1.setToolTipText(param2);
    }

    private static void loadProject(JTextField param0, String param1) {
        param0.setBackground(param0.isEnabled() ? Color.YELLOW : DEFAULT_VALUES);
        param0.setToolTipText(param1);
    }

    private final void saveProject() {
        Project v1;
        if (!this.sourceEnabled && (v1 = this.getProject()) != null) {
            String v2 = this.annotationField.getText();
            if (v1.getPassphrase().equals(v2)) {
                v1.setPassphrase(v2);
                this.refresh();
                this.updateActions();
            }
        }
    }

    private final void updateInputs() {
        Project v2;
        int v1;
        if (!this.sourceEnabled && (v1 = this.outputPathField.getSelectedIndex()) >= 0 && (v2 = this.getProject()) != null) {
            boolean v3;
            boolean bl = v3 = v1 == 0;
            if (v2.isPremark() != v3) {
                v2.setTruncate(v3);
                this.refresh();
                this.updateActions();
            }
        }
    }

    private final void updateOutputs() {
        if (!this.sourceEnabled) {
            this.enableRule();
            if (this.sourceValue == null) {
                this.updateEntryPoints();
            } else {
                Project v1 = this.getProject();
                if (v1 != null && this.sourceValue.getCodecName().equals(v1.getEncodingName())) {
                    v1.setEncoding(this.sourceValue.getCodecName());
                    this.refresh();
                    this.updateActions();
                    this.updateEntryPoints();
                }
            }
        }
    }

    private final void updateEntryPoints() {
        if (this.sourceValue == null) {
            this.entryField.setText(null);
        } else {
            this.entryField.setText(this.sourceValue.getCharacterSetName());
        }
    }

    private final void enableRule() {
        this.sourceValue = this.jdkHomeField.getSelectedIndex() >= 0 ? RULE_FLAGS.get(this.jdkHomeField.getSelectedItem().toString()) : null;
    }

    static {
        for (TextCodec2 v3 : TextCodec2.allCodecs()) {
            RULE_FLAGS.put(v3.getDescription(), v3);
        }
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
