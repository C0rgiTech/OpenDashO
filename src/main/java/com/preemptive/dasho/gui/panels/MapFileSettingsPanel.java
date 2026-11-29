package com.preemptive.dasho.gui.panels;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;

import com.preemptive.dasho.gui.controls.AbstractDocumentChangeListener;
import com.preemptive.dasho.support.io.DocumentFileType;
import com.preemptive.dasho.gui.controls.FilePathTextField;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.rules.ProjectListener;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.gui.controls.UiMetrics;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JTextField;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.DocumentEvent;

public final class MapFileSettingsPanel
extends HelpContentView
implements ProjectListener {
    private static final String inputFilePath = ResourceBundleHelper.getBuildDate();
    private static final String outputFilePath = ResourceBundleHelper.getString("MapFile.InputBrowse.title");
    private static final String proguardOutputFilePath = ResourceBundleHelper.getString("MapFile.OutputBrowse.title");
    private static final String validationMessage = ResourceBundleHelper.getString("MapFile.ProguardOutputBrowse.title");
    private boolean overwriteEnabled;
    private final JTextField inputField = new FilePathTextField(this);
    private final JTextField outputField = new FilePathTextField(this);
    private final JTextField proguardOutputField = new FilePathTextField(this);
    private final JCheckBox overwriteCheckBox = new JCheckBox();
    private final Action inputBrowseAction = ResourceBundleHelper.localizeAction("MapFile.InputBrowseAction", new AbstractAction(inputFilePath){

        @Override
        public void actionPerformed(ActionEvent param1) {
            String v3;
            String v2 = MapFileSettingsPanel.this.inputField.getText();
            if (HelpContentView.equalsIgnoreCase(v2, v3 = MapFileSettingsPanel.this.resolveTitle(outputFilePath, v2, DocumentFileType.PROPERTY_CLASS_ALT))) {
                MapFileSettingsPanel.this.inputField.setText(v3);
            }
        }
    });
    private final Action outputBrowseAction = ResourceBundleHelper.localizeAction("MapFile.OutputBrowseAction", new AbstractAction(inputFilePath){

        @Override
        public void actionPerformed(ActionEvent param1) {
            String v3;
            String v2 = MapFileSettingsPanel.this.outputField.getText();
            if (HelpContentView.equalsIgnoreCase(v2, v3 = MapFileSettingsPanel.this.resolveDescription(proguardOutputFilePath, v2, DocumentFileType.PROPERTY_CLASS_ALT, true, true))) {
                MapFileSettingsPanel.this.outputField.setText(v3);
            }
        }
    });
    private final Action proguardBrowseAction = ResourceBundleHelper.localizeAction("MapFile.ProguardOutputBrowseAction", new AbstractAction(inputFilePath){

        @Override
        public void actionPerformed(ActionEvent param1) {
            String v3;
            String v2 = MapFileSettingsPanel.this.proguardOutputField.getText();
            if (HelpContentView.equalsIgnoreCase(v2, v3 = MapFileSettingsPanel.this.resolveDescription(validationMessage, v2, DocumentFileType.PROPERTY_CLASS_U, true, true))) {
                MapFileSettingsPanel.this.proguardOutputField.setText(v3);
            }
        }
    });

    public MapFileSettingsPanel() {
        super(new GridBagLayout());
        this.inputField.setName("Input");
        this.outputField.setName("Output");
        this.proguardOutputField.setName("ProguardOutput");
        this.overwriteCheckBox.setName("Overwrite");
    }

    @Override
    public void initialize() {
        int v1 = UiMetrics.getLineHeightOf(this);
        this.add((Component)MapFileSettingsPanel.e((String)"MapFile", (int)v1, (int)v1), new GridBagConstraintsBuilder(0, 0).fillBoth().gridWidth(3));
        this.add((Component)MapFileSettingsPanel.createMenuItem((String)"InputLabel"), new GridBagConstraintsBuilder(1, 0).anchorSouth().insetLeft(v1));
        this.add((Component)this.inputField, new GridBagConstraintsBuilder(1, 1).fillBoth().expandX().insetLeft(v1));
        this.add((Component)MapFileSettingsPanel.y((JComponent)new JButton(this.inputBrowseAction)), new GridBagConstraintsBuilder(1, 2).fillBoth().insetHorizontal(v1));
        this.add((Component)MapFileSettingsPanel.createMenuItem((String)"OutputLabel"), new GridBagConstraintsBuilder(2, 0).anchorSouth().insetTopLeft(v1));
        this.add((Component)this.outputField, new GridBagConstraintsBuilder(2, 1).fillBoth().expandX().insetTopLeft(v1));
        this.add((Component)MapFileSettingsPanel.y((JComponent)new JButton(this.outputBrowseAction)), new GridBagConstraintsBuilder(2, 2).fillBoth().insetTopCorner(v1));
        this.add((Component)MapFileSettingsPanel.createMenuItem((String)"ProguardOutputLabel"), new GridBagConstraintsBuilder(3, 0).anchorSouth().insetTopLeft(v1));
        this.add((Component)this.proguardOutputField, new GridBagConstraintsBuilder(3, 1).fillBoth().expandX().insetTopLeft(v1));
        this.add((Component)MapFileSettingsPanel.y((JComponent)new JButton(this.proguardBrowseAction)), new GridBagConstraintsBuilder(3, 2).fillBoth().insetTopCorner(v1));
        this.add((Component)MapFileSettingsPanel.createMenuItem((String)"OverwriteLabel"), new GridBagConstraintsBuilder(4, 0).anchorSouth().insetLeft(v1));
        this.add((Component)MapFileSettingsPanel.y((JComponent)this.overwriteCheckBox), new GridBagConstraintsBuilder(4, 1).gridWidth(2).anchorSouthEast().insetHorizontal(v1));
        this.add((Component)MapFileSettingsPanel.createContentPanel(), new GridBagConstraintsBuilder(5, 1).expandBoth().insetBottom(v1));
        this.inputField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param1) {
                Project v2;
                if (!MapFileSettingsPanel.this.overwriteEnabled && (v2 = MapFileSettingsPanel.this.getProject()) != null) {
                    String v3 = MapFileSettingsPanel.this.inputField.getText();
                    if (HelpContentView.equalsIgnoreCase(v2.getMappingMapinputPath(), v3)) {
                        v2.setMappingMapinputPath(v3);
                        MapFileSettingsPanel.this.refresh();
                        MapFileSettingsPanel.this.updateActions();
                    }
                }
            }
        });
        this.outputField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param1) {
                Project v2;
                if (!MapFileSettingsPanel.this.overwriteEnabled && (v2 = MapFileSettingsPanel.this.getProject()) != null) {
                    String v3 = MapFileSettingsPanel.this.outputField.getText();
                    if (HelpContentView.equalsIgnoreCase(v2.getMappingMapoutputPath(), v3)) {
                        v2.setMappingMapoutputPath(v3);
                        MapFileSettingsPanel.this.refresh();
                        MapFileSettingsPanel.this.updateActions();
                    }
                }
            }
        });
        this.proguardOutputField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param1) {
                Project v2;
                if (!MapFileSettingsPanel.this.overwriteEnabled && (v2 = MapFileSettingsPanel.this.getProject()) != null) {
                    String v3 = MapFileSettingsPanel.this.proguardOutputField.getText();
                    if (HelpContentView.equalsIgnoreCase(v2.getRenaming(), v3)) {
                        v2.setMappingMapoutputProguardMap(v3);
                        MapFileSettingsPanel.this.refresh();
                        MapFileSettingsPanel.this.updateActions();
                    }
                }
            }
        });
        this.overwriteCheckBox.addChangeListener(new ChangeListener(){

            @Override
            public void stateChanged(ChangeEvent param1) {
                Project v2;
                if (!MapFileSettingsPanel.this.overwriteEnabled && (v2 = MapFileSettingsPanel.this.getProject()) != null) {
                    boolean v3 = MapFileSettingsPanel.this.overwriteCheckBox.isSelected();
                    if (v2.isMappingMapoutputOverwrite() != v3) {
                        v2.setMappingMapoutputOverwrite(v3);
                        MapFileSettingsPanel.this.refresh();
                        MapFileSettingsPanel.this.updateActions();
                    }
                }
            }
        });
        ResourceBundleHelper.localizeComponent("MapFile", this);
    }

    @Override
    public void setProject2(Project param1) {
        try {
            this.overwriteEnabled = true;
            this.inputField.setText(param1 == null ? null : param1.getMappingMapinputPath());
            this.outputField.setText(param1 == null ? null : param1.getMappingMapoutputPath());
            this.proguardOutputField.setText(param1 == null ? null : param1.getRenaming());
            this.overwriteCheckBox.setSelected(param1 == null ? false : param1.isMappingMapoutputOverwrite());
            this.refresh();
            return;
        }
        finally {
            this.overwriteEnabled = false;
        }
    }

    @Override
    public void projectClosed(Project param1) {
    }

    @Override
    public void refresh() {
        Project v1 = this.getProject();
        boolean v2 = this.isWrapText() && v1.isOptionForDefault5();
        this.inputField.setEnabled(v2);
        this.outputField.setEnabled(v2);
        this.proguardOutputField.setEnabled(v2);
        this.overwriteCheckBox.setEnabled(v2);
        this.inputBrowseAction.setEnabled(v2);
        this.outputBrowseAction.setEnabled(v2);
        this.proguardBrowseAction.setEnabled(v2);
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
