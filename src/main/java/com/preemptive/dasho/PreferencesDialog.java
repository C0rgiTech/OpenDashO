package com.preemptive.dasho;

import com.preemptive.dasho.AbstractDocumentChangeListener;
import com.preemptive.dasho.BuilderPanel;
import com.preemptive.dasho.DocumentFileType;
import com.preemptive.dasho.FilePathTextField;
import com.preemptive.dasho.GridBagConstraintsBuilder;
import com.preemptive.dasho.MainWindow;
import com.preemptive.dasho.OkCancelDialog;
import com.preemptive.dasho.ResourceBundleHelper;
import com.preemptive.dasho.UiMetrics;
import com.preemptive.dasho.UserPreferences;
import java.awt.Color;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ButtonGroup;
import javax.swing.ButtonModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.border.MatteBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.DocumentEvent;

public class PreferencesDialog
extends OkCancelDialog {
    private static final String TITLE = ResourceBundleHelper.getString("Prefs.Title");
    private static final String BROWSE_TITLE = ResourceBundleHelper.getString("Prefs.ViewBrowseTitle");
    private final MainWindow ownerWindow;
    private final boolean updateDisabled;
    private boolean initializing;
    private final Action okAction = ResourceBundleHelper.localizeAction("Prefs.OKAction", new AbstractAction(ResourceBundleHelper.getVersion()){

        @Override
        public void actionPerformed(ActionEvent param1) {
            PreferencesDialog.this.setVisible(false);
            PreferencesDialog.this.dispose();
        }
    });
    public final JTabbedPane tabbedPane = new JTabbedPane();
    private final JRadioButton radioOpenLastProject = new JRadioButton();
    private final JRadioButton radioOpenWizard = new JRadioButton();
    private final JRadioButton radioNewStandardProject = new JRadioButton();
    private final ButtonGroup startupButtonGroup = new ButtonGroup();
    private final JComboBox<String> outputLevelCombo = new JComboBox();
    private final JCheckBox printStackTracesCheckBox = new JCheckBox();
    private final JCheckBox updateCheckBox = new JCheckBox();
    private final JTextField viewerPathField = new FilePathTextField(null);
    private final Action browseAction = ResourceBundleHelper.localizeAction("Prefs.ViewerBrowseAction", new AbstractAction(ResourceBundleHelper.getBuildDate()){

        @Override
        public void actionPerformed(ActionEvent param1) {
            PreferencesDialog.this.browseViewerPath();
        }
    });

    public PreferencesDialog(MainWindow param1, boolean param2) {
        super(param1, TITLE, true);
        this.ownerWindow = param1;
        this.updateDisabled = param2;
        this.setDefaultCloseOperation(2);
        this.outputLevelCombo.setName("OutputCombo");
        this.outputLevelCombo.addItem("Quiet");
        this.outputLevelCombo.addItem("Normal");
        this.outputLevelCombo.addItem("Verbose");
        this.outputLevelCombo.addItem("Debug");
        this.printStackTracesCheckBox.setName("PrintStackTraces");
        this.updateCheckBox.setName("Update");
        this.viewerPathField.setName("Viewer");
        this.startupButtonGroup.add(this.radioOpenLastProject);
        this.startupButtonGroup.add(this.radioOpenWizard);
        this.startupButtonGroup.add(this.radioNewStandardProject);
        this.radioOpenLastProject.setSelected(true);
        this.radioOpenLastProject.setName("OnStartUpOpenLastProject");
        this.radioOpenWizard.setName("OnStartUpOpenWizard");
        this.radioNewStandardProject.setName("OnStartUpOpenNewStandardProject");
    }

    @Override
    public Action getOkAction() {
        return this.okAction;
    }

    @Override
    public void setVisible(boolean param1) {
        if (param1) {
            this.create();
            this.loadPreferences();
            this.pack();
            this.setLocationRelativeTo(this.ownerWindow);
        }
        super.setVisible(param1);
    }

    private final void loadPreferences() {
        try {
            this.initializing = true;
            if (UserPreferences.isQuiet()) {
                this.outputLevelCombo.setSelectedItem("Quiet");
            } else if (UserPreferences.isDebug()) {
                this.outputLevelCombo.setSelectedItem("Debug");
            } else if (UserPreferences.isVerbose()) {
                this.outputLevelCombo.setSelectedItem("Verbose");
            } else {
                this.outputLevelCombo.setSelectedItem("Normal");
            }
            this.printStackTracesCheckBox.setSelected(UserPreferences.isPrintStackTraces());
            this.viewerPathField.setText(UserPreferences.getViewerPath());
            this.updateCheckBox.setSelected(UserPreferences.isAutoUpdate());
            ButtonModel v1 = this.radioOpenLastProject.getModel();
            if (UserPreferences.getStartupMode().equals((Object)UserPreferences.StartupMode.WIZARD)) {
                v1 = this.radioOpenWizard.getModel();
            } else if (UserPreferences.getStartupMode().equals((Object)UserPreferences.StartupMode.NEW_STANDARD_PROJECT)) {
                v1 = this.radioNewStandardProject.getModel();
            }
            this.startupButtonGroup.setSelected(v1, true);
            if (this.updateDisabled) {
                this.updateCheckBox.setEnabled(false);
            }
            return;
        }
        finally {
            this.initializing = false;
        }
    }

    private static JLabel createSectionLabel(String param0) {
        JLabel v1 = new JLabel();
        v1.setName(param0);
        v1.setHorizontalAlignment(4);
        return v1;
    }

    private static JComponent insetComponent(JComponent param0) {
        param0.setOpaque(false);
        return param0;
    }

    @Override
    public void initializeContent(BuilderPanel param1) {
        super.initializeContent(param1);
        param1.setVerticalLayout(false);
        param1.setHorizontalLayout(false);
        int v2 = this.getCloseOperation();
        param1.setBorder(new MatteBorder(0, 0, 1, 0, Color.black));
        param1.configureStretch(false, false);
        param1.getPrimaryComponent().setRowSpan(v2 / 2).newRow();
        param1.getPrimaryComponent().addComponentSpanned(this.tabbedPane).newItem();
        this.buildGeneralTab();
        this.buildEngineTab();
    }

    private final void buildGeneralTab() {
        int v1 = this.getCloseOperation();
        BuilderPanel v2 = new BuilderPanel();
        v2.setVerticalLayout(false);
        JPanel v3 = new JPanel(new GridBagLayout());
        v3.add((Component)this.viewerPathField, new GridBagConstraintsBuilder(0, 0).fillBoth().expandX());
        v3.add((Component)PreferencesDialog.insetComponent(new JButton(this.browseAction)), new GridBagConstraintsBuilder(0, 1).insetLeft(v1));
        v2.getPrimaryComponent().addComponentSpanned(PreferencesDialog.createPathRow(".GeneralSection"));
        v2.getPrimaryComponent().addComponent(PreferencesDialog.createSectionLabel("ViewerLabel")).addComponentSpanned(PreferencesDialog.insetComponent(v3));
        v2.getPrimaryComponent().addComponent(PreferencesDialog.createSectionLabel("OnStartUpOpen")).addComponentSpanned(PreferencesDialog.insetComponent(this.radioOpenLastProject)).addComponentSpanned(PreferencesDialog.insetComponent(this.radioOpenWizard)).addComponentSpanned(PreferencesDialog.insetComponent(this.radioNewStandardProject));
        v2.getPrimaryComponent().addComponent(PreferencesDialog.createSectionLabel("UpdateLabel")).addComponentSpanned(PreferencesDialog.insetComponent(this.updateCheckBox));
        v2.getPrimaryComponent().setRowSpan(v1).newRow().newItem();
        this.tabbedPane.add(ResourceBundleHelper.getString("Prefs.GeneralTab.text"), v2);
        this.updateCheckBox.addChangeListener(new ChangeListener(){

            @Override
            public void stateChanged(ChangeEvent param1) {
                if (!PreferencesDialog.this.initializing) {
                    UserPreferences.setAutoUpdate(PreferencesDialog.this.updateCheckBox.isSelected());
                }
            }
        });
        this.radioOpenLastProject.addChangeListener(new ChangeListener(){

            @Override
            public void stateChanged(ChangeEvent param1) {
                if (!PreferencesDialog.this.initializing) {
                    UserPreferences.setStartupMode(UserPreferences.StartupMode.LAST_PROJECT);
                }
            }
        });
        this.radioOpenWizard.addChangeListener(new ChangeListener(){

            @Override
            public void stateChanged(ChangeEvent param1) {
                if (!PreferencesDialog.this.initializing) {
                    UserPreferences.setStartupMode(UserPreferences.StartupMode.WIZARD);
                }
            }
        });
        this.radioNewStandardProject.addChangeListener(new ChangeListener(){

            @Override
            public void stateChanged(ChangeEvent param1) {
                if (!PreferencesDialog.this.initializing) {
                    UserPreferences.setStartupMode(UserPreferences.StartupMode.NEW_STANDARD_PROJECT);
                }
            }
        });
        this.viewerPathField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param1) {
                if (!PreferencesDialog.this.initializing) {
                    UserPreferences.setViewerPath(PreferencesDialog.this.viewerPathField.getText());
                }
            }
        });
        ResourceBundleHelper.localizeComponent("Prefs", v2);
    }

    private final void buildEngineTab() {
        int v1 = this.getCloseOperation();
        BuilderPanel v2 = new BuilderPanel();
        v2.setVerticalLayout(false);
        v2.getPrimaryComponent().addComponentSpanned(PreferencesDialog.createPathRow(".EngineSection"));
        v2.getPrimaryComponent().addComponent(PreferencesDialog.createSectionLabel("OutputComboLabel")).addComponentSpanned(PreferencesDialog.insetComponent(this.outputLevelCombo)).newRow();
        v2.getPrimaryComponent().addComponent(PreferencesDialog.createSectionLabel("PrintStackTracesLabel")).addComponentSpanned(PreferencesDialog.insetComponent(this.printStackTracesCheckBox));
        v2.getPrimaryComponent().setRowSpan(v1).newRow().newItem();
        this.tabbedPane.add(ResourceBundleHelper.getString("Prefs.EngineTab.text"), v2);
        this.outputLevelCombo.addActionListener(new ActionListener(){

            @Override
            public void actionPerformed(ActionEvent param1) {
                if (!PreferencesDialog.this.initializing) {
                    String v2 = (String)PreferencesDialog.this.outputLevelCombo.getSelectedItem();
                    if ("Quiet".equals(v2)) {
                        PreferencesDialog.this.applyStartupSelection(true, false, false);
                    } else if ("Verbose".equals(v2)) {
                        PreferencesDialog.this.applyStartupSelection(false, true, false);
                    } else if ("Debug".equals(v2)) {
                        PreferencesDialog.this.applyStartupSelection(false, true, true);
                    } else {
                        PreferencesDialog.this.applyStartupSelection(false, false, false);
                    }
                }
            }
        });
        this.printStackTracesCheckBox.addChangeListener(new ChangeListener(){

            @Override
            public void stateChanged(ChangeEvent param1) {
                if (!PreferencesDialog.this.initializing) {
                    boolean v2 = PreferencesDialog.this.printStackTracesCheckBox.isSelected();
                    UserPreferences.setPrintStackTraces(v2);
                    ((PreferencesDialog)PreferencesDialog.this).ownerWindow.LOG.setDebugEnabled(v2);
                }
            }
        });
        ResourceBundleHelper.localizeComponent("Prefs", v2);
    }

    private final void applyStartupSelection(boolean param1, boolean param2, boolean param3) {
        UserPreferences.setQuiet(param1);
        this.ownerWindow.LOG.setPrintStackTraces(param1);
        UserPreferences.setVerbose(param2);
        this.ownerWindow.LOG.setVerboseEnabled(param2);
        UserPreferences.setDebug(param3);
        this.ownerWindow.LOG.setQuiet(param3);
    }

    private static JComponent createPathRow(String param0) {
        return PreferencesDialog.insetComponent(new JLabel("<html><h3>" + ResourceBundleHelper.getString("Prefs" + param0 + ".text") + "</h3></html>"));
    }

    @Override
    public void addRow(JComponent param1, JComponent param2) {
        super.addRow(param1, param2);
        param1.setOpaque(false);
        param2.setOpaque(false);
    }

    @Override
    public void addCenterComponent(JComponent param1) {
        this.okButton.setAction(this.okAction);
        this.okButton.setOpaque(false);
        param1.add(this.okButton);
    }

    @Override
    public int getCloseOperation() {
        return UiMetrics.getLineHeightOf(this);
    }

    public void browseViewerPath() {
        String v1 = this.viewerPathField.getText();
        File v2 = this.ownerWindow.resolveOutputFile(BROWSE_TITLE, new File(v1), DocumentFileType.EDITOR_FILE, null, false);
        if (v2 == null) {
            return;
        }
        try {
            this.viewerPathField.setText(v2.getCanonicalPath());
        }
        catch (IOException iOException) {
            this.viewerPathField.setText(v2.getAbsolutePath());
        }
    }

    public static JCheckBox accessUpdateCheckBox(PreferencesDialog inst) {
        return inst.updateCheckBox;
    }

    public static JTextField accessViewerPathField(PreferencesDialog inst) {
        return inst.viewerPathField;
    }

    public static JComboBox accessOutputLevelCombo(PreferencesDialog inst) {
        return inst.outputLevelCombo;
    }

    public static JCheckBox accessPrintStackTracesCheckBox(PreferencesDialog inst) {
        return inst.printStackTracesCheckBox;
    }

    public static MainWindow accessOwnerWindow(PreferencesDialog inst) {
        return inst.ownerWindow;
    }
}
