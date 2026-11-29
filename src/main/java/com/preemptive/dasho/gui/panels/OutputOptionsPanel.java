package com.preemptive.dasho.gui.panels;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;

import javax.swing.JButton;
import com.preemptive.dasho.gui.controls.AbstractDocumentChangeListener;
import com.preemptive.dasho.support.io.DocumentFileType;
import com.preemptive.dasho.gui.controls.FilePathTextField;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.rules.ProjectListener;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.gui.controls.SwingSupport;
import com.preemptive.dasho.gui.controls.UiMetrics;
import com.preemptive.exception.PropertyException;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.DocumentEvent;

public final class OutputOptionsPanel
extends HelpContentView
implements ProjectListener {
    /** CFR dropped this helper; rebuild the label used in grid layouts. */
    /** CFR dropped this helper; rebuild the labelled button. */
    private static final String ACTION_NAME = ResourceBundleHelper.getBuildDate();
    private static final String BROWSE_JAR_TITLE = ResourceBundleHelper.getString("Output.NameBrowseJarTitle");
    private static final String BROWSE_DIR_TITLE = ResourceBundleHelper.getString("Output.NameBrowseDirTitle");
    private static final String BROWSE_MANIFEST_TITLE = ResourceBundleHelper.getString("Output.ManifestBrowseTitle");
    private boolean initializing;
    private final JCheckBox mergeCheckBox = new JCheckBox();
    private final JCheckBox autoCopyCheckBox = new JCheckBox();
    private final ButtonGroup destinationGroup = new ButtonGroup();
    private final JRadioButton createJarRadio = new JRadioButton();
    private final JRadioButton createDirRadio = new JRadioButton();
    private final JRadioButton createApkRadio = new JRadioButton();
    private final JRadioButton createWarRadio = new JRadioButton();
    private final JTextField nameField = new FilePathTextField(this);
    private final JTextField manifestField = new FilePathTextField(this);
    private final JCheckBox filesOnlyCheckBox = new JCheckBox();
    private final JCheckBox includeNonClassJarsCheckBox = new JCheckBox();
    private final JCheckBox compressCheckBox = new JCheckBox();
    private final SpinnerNumberModel levelModel = new SpinnerNumberModel(0, 0, 9, 1);
    private final JSpinner levelSpinner = new JSpinner(this.levelModel);
    private final JTextField constPoolTagField = new JTextField();
    private final JTextField sourceFileValueField = new JTextField();
    private final Action nameBrowseAction = ResourceBundleHelper.localizeAction("Output.NameBrowseAction", new AbstractAction(ACTION_NAME){

        @Override
        public void actionPerformed(ActionEvent param1) {
            String v3;
            String v2 = OutputOptionsPanel.this.nameField.getText();
            String string = v3 = OutputOptionsPanel.this.createJarRadio.isSelected() ? OutputOptionsPanel.this.resolveDescription(BROWSE_JAR_TITLE, v2, DocumentFileType.DOX_SUB_Q, true, true) : OutputOptionsPanel.this.resolveText(BROWSE_DIR_TITLE, v2, DocumentFileType.DOX_SUB_Q_ALT, true, true);
            if (HelpContentView.equalsIgnoreCase(v2, v3)) {
                OutputOptionsPanel.this.nameField.setText(v3);
            }
        }
    });
    private final Action manifestBrowseAction = ResourceBundleHelper.localizeAction("Output.ManifestBrowseAction", new AbstractAction(ACTION_NAME){

        @Override
        public void actionPerformed(ActionEvent param1) {
            String v3;
            String v2 = OutputOptionsPanel.this.manifestField.getText();
            if (HelpContentView.equalsIgnoreCase(v2, v3 = OutputOptionsPanel.this.resolveTitle(BROWSE_MANIFEST_TITLE, v2, DocumentFileType.DOX_SUB_V))) {
                OutputOptionsPanel.this.manifestField.setText(v3);
            }
        }
    });

    public OutputOptionsPanel() {
        super(new GridBagLayout());
        this.mergeCheckBox.setName("Merge");
        this.autoCopyCheckBox.setName("AutoCopy");
        this.createJarRadio.setName("CreateJar");
        this.createDirRadio.setName("CreateDir");
        this.createApkRadio.setName("CreateApk");
        this.createWarRadio.setName("CreateWar");
        this.nameField.setName("Name");
        this.manifestField.setName("Manifest");
        this.compressCheckBox.setName("Compress");
        this.levelSpinner.setName("Level");
        this.filesOnlyCheckBox.setName("FilesOnly");
        this.includeNonClassJarsCheckBox.setName("IncludeNonClassJars");
        this.constPoolTagField.setName("ConstPoolTag");
        this.sourceFileValueField.setName("SourceFileValue");
        this.destinationGroup.add(this.createDirRadio);
        this.destinationGroup.add(this.createJarRadio);
        this.destinationGroup.add(this.createApkRadio);
        this.destinationGroup.add(this.createWarRadio);
    }

    @Override
    public void initialize() {
        int v1 = UiMetrics.getLineHeightOf(this);
        int v2 = UiMetrics.getCharWidth(this);
        this.add((Component)OutputOptionsPanel.createFieldLabel((String)"Output", (int)v1, (int)v1), new GridBagConstraintsBuilder(0, 0).fillBoth().gridWidth(6));
        this.add((Component)OutputOptionsPanel.createHeadingLabel((String)"Output.DestinationSection"), new GridBagConstraintsBuilder(1, 0).fillBoth().gridWidth(6).insetHorizontal(v1));
        this.add((Component)OutputOptionsPanel.a((String)"CreateLabel"), new GridBagConstraintsBuilder(2, 0).anchorSouth().insetsEach(v2, v1, 0, v1));
        JPanel v3 = new JPanel(new FlowLayout(v1));
        v3.add(OutputOptionsPanel.wrapComponent((JComponent)this.createDirRadio));
        v3.add(OutputOptionsPanel.wrapComponent((JComponent)this.createJarRadio));
        v3.add(OutputOptionsPanel.wrapComponent((JComponent)this.createApkRadio));
        v3.add(OutputOptionsPanel.wrapComponent((JComponent)this.createWarRadio));
        this.add((Component)OutputOptionsPanel.wrapComponent((JComponent)v3), new GridBagConstraintsBuilder(2, 1).gridWidth(4).anchorSouthEast().insetTop(v2));
        this.add((Component)OutputOptionsPanel.a((String)"MergeLabel"), new GridBagConstraintsBuilder(3, 0).anchorSouth().insetsEach(v2, v1, 0, v1));
        this.add((Component)OutputOptionsPanel.wrapComponent((JComponent)this.mergeCheckBox), new GridBagConstraintsBuilder(3, 1).anchorSouthEast().insetTop(v2));
        this.add((Component)OutputOptionsPanel.a((String)"AutoCopyLabel"), new GridBagConstraintsBuilder(4, 0).anchorSouth().insetsEach(v2, v1, 0, v1));
        this.add((Component)OutputOptionsPanel.wrapComponent((JComponent)this.autoCopyCheckBox), new GridBagConstraintsBuilder(4, 1).anchorSouthEast().insetTop(v2));
        this.add((Component)OutputOptionsPanel.a((String)"NameLabel"), new GridBagConstraintsBuilder(5, 0).anchorSouth().insetsEach(v2, v1, 0, v1));
        this.add((Component)this.nameField, new GridBagConstraintsBuilder(5, 1).gridWidth(4).fillBoth().insetTop(v2));
        this.add((Component)OutputOptionsPanel.wrapComponent((JComponent)OutputOptionsPanel.i((String)"NameBrowse", (Action)this.nameBrowseAction)), new GridBagConstraintsBuilder(5, 5).anchorSouthEast().insetsEach(v2, v1, 0, v1));
        this.add((Component)OutputOptionsPanel.a((String)"ManifestLabel"), new GridBagConstraintsBuilder(6, 0).anchorSouth().insetsEach(v2, v1, 0, v1));
        this.add((Component)this.manifestField, new GridBagConstraintsBuilder(6, 1).gridWidth(4).fillBoth().insetTop(v2));
        this.add((Component)OutputOptionsPanel.wrapComponent((JComponent)OutputOptionsPanel.i((String)"ManifestBrowse", (Action)this.manifestBrowseAction)), new GridBagConstraintsBuilder(6, 5).anchorSouthEast().insetsEach(v2, v1, 0, v1));
        this.add((Component)OutputOptionsPanel.createHeadingLabel((String)"Output.JarSection"), new GridBagConstraintsBuilder(7, 0).fillBoth().gridWidth(6).insetTopCorner(v1));
        this.add((Component)OutputOptionsPanel.a((String)"CompressLabel"), new GridBagConstraintsBuilder(8, 0).anchorSouth().insetsEach(v2, v1, 0, v1));
        this.add((Component)OutputOptionsPanel.wrapComponent((JComponent)this.compressCheckBox), new GridBagConstraintsBuilder(8, 1).anchorSouthEast().insetsEach(v2, v1, 0, v1));
        this.add((Component)OutputOptionsPanel.a((String)"LevelLabel"), new GridBagConstraintsBuilder(8, 2).anchorSouth().insetsEach(v2, v1, 0, v1));
        this.add((Component)this.levelSpinner, new GridBagConstraintsBuilder(8, 3).anchorSouthEast().insetsEach(v2, v1, 0, v1));
        this.add((Component)OutputOptionsPanel.a((String)"FilesOnlyLabel"), new GridBagConstraintsBuilder(9, 0).anchorSouth().insetsEach(v2, v1, 0, v1));
        this.add((Component)OutputOptionsPanel.wrapComponent((JComponent)this.filesOnlyCheckBox), new GridBagConstraintsBuilder(9, 1).anchorSouthEast().insetsEach(v2, v1, 0, v1));
        this.add((Component)OutputOptionsPanel.a((String)"IncludeNonClassJarsLabel"), new GridBagConstraintsBuilder(10, 0).anchorSouth().insetsEach(v2, v1, 0, v1));
        this.add((Component)this.includeNonClassJarsCheckBox, new GridBagConstraintsBuilder(10, 1).anchorSouthEast().insetsEach(v2, v1, 0, v1));
        this.add((Component)OutputOptionsPanel.createHeadingLabel((String)"Output.TagsSection"), new GridBagConstraintsBuilder(11, 0).fillBoth().gridWidth(6).insetTopCorner(v1));
        this.add((Component)OutputOptionsPanel.a((String)"ConstPoolTagLabel"), new GridBagConstraintsBuilder(12, 0).anchorSouth().insetsEach(v2, v1, 0, v1));
        this.add((Component)this.constPoolTagField, new GridBagConstraintsBuilder(12, 1).gridWidth(4).fillBoth().insetTop(v1));
        this.add((Component)OutputOptionsPanel.a((String)"SourceFileValueLabel"), new GridBagConstraintsBuilder(13, 0).anchorSouth().insetsEach(v2, v1, 0, v1));
        this.add((Component)this.sourceFileValueField, new GridBagConstraintsBuilder(13, 1).gridWidth(4).fillBoth().insetTop(v1));
        this.add((Component)OutputOptionsPanel.createContentPanel(), new GridBagConstraintsBuilder(14, 1).gridWidth(4).expandBoth().insetBottom(v1));
        this.loadOutputOptions();
        ResourceBundleHelper.localizeComponent("Output", this);
    }

    private final void loadOutputOptions() {
        this.mergeCheckBox.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                Project v2;
                if (!OutputOptionsPanel.this.initializing && (v2 = OutputOptionsPanel.this.getProject()) != null) {
                    boolean v3 = OutputOptionsPanel.this.mergeCheckBox.isSelected();
                    v2.setOutputForBoolean(v3);
                    OutputOptionsPanel.this.updateActions();
                    OutputOptionsPanel.this.refresh();
                }
            }
        });
        this.autoCopyCheckBox.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                Project v2;
                if (!OutputOptionsPanel.this.initializing && (v2 = OutputOptionsPanel.this.getProject()) != null) {
                    boolean v3 = OutputOptionsPanel.this.autoCopyCheckBox.isSelected();
                    v2.setMemberOptionsAlphabet(v3);
                    OutputOptionsPanel.this.updateActions();
                    OutputOptionsPanel.this.refresh();
                }
            }
        });
        this.createDirRadio.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                Project v2;
                if (!OutputOptionsPanel.this.initializing && (v2 = OutputOptionsPanel.this.getProject()) != null) {
                    if (OutputOptionsPanel.this.createDirRadio.isSelected()) {
                        v2.setJarPath(null);
                        v2.setWarPath(null);
                        v2.setApkPath(null);
                        v2.setDirPath(OutputOptionsPanel.this.nameField.getText());
                        OutputOptionsPanel.this.mergeCheckBox.setSelected(false);
                        OutputOptionsPanel.this.autoCopyCheckBox.setSelected(true);
                        OutputOptionsPanel.this.compressCheckBox.setSelected(true);
                        OutputOptionsPanel.this.filesOnlyCheckBox.setSelected(true);
                    }
                    OutputOptionsPanel.this.updateActions();
                    OutputOptionsPanel.this.refresh();
                }
            }
        });
        this.createJarRadio.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                if (!OutputOptionsPanel.this.initializing) {
                    OutputOptionsPanel.this.refresh();
                    if (OutputOptionsPanel.this.createJarRadio.isSelected()) {
                        OutputOptionsPanel.this.mergeCheckBox.setSelected(true);
                        OutputOptionsPanel.this.autoCopyCheckBox.setSelected(true);
                        OutputOptionsPanel.this.compressCheckBox.setSelected(true);
                        OutputOptionsPanel.this.filesOnlyCheckBox.setSelected(true);
                        OutputOptionsPanel.this.includeNonClassJarsCheckBox.setEnabled(true);
                        Project v2 = OutputOptionsPanel.this.getProject();
                        if (v2 != null) {
                            v2.setJarPath(OutputOptionsPanel.this.nameField.getText());
                            v2.setJarManifest(OutputOptionsPanel.this.manifestField.getText());
                            v2.setWarPath(null);
                        }
                    }
                }
            }
        });
        this.createApkRadio.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                Project v2;
                if (!OutputOptionsPanel.this.initializing && (v2 = OutputOptionsPanel.this.getProject()) != null) {
                    if (OutputOptionsPanel.this.createApkRadio.isSelected()) {
                        v2.setJarPath(null);
                        v2.setDirPath(null);
                        v2.setApkPath(OutputOptionsPanel.this.nameField.getText());
                        OutputOptionsPanel.this.mergeCheckBox.setSelected(false);
                        OutputOptionsPanel.this.autoCopyCheckBox.setSelected(true);
                        OutputOptionsPanel.this.compressCheckBox.setSelected(false);
                        OutputOptionsPanel.this.filesOnlyCheckBox.setSelected(false);
                        OutputOptionsPanel.this.includeNonClassJarsCheckBox.setEnabled(true);
                        OutputOptionsPanel.this.includeNonClassJarsCheckBox.setSelected(false);
                    }
                    OutputOptionsPanel.this.updateActions();
                    OutputOptionsPanel.this.refresh();
                }
            }
        });
        this.createWarRadio.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                if (!OutputOptionsPanel.this.initializing) {
                    OutputOptionsPanel.this.refresh();
                    if (OutputOptionsPanel.this.createWarRadio.isSelected()) {
                        OutputOptionsPanel.this.mergeCheckBox.setSelected(false);
                        OutputOptionsPanel.this.autoCopyCheckBox.setSelected(true);
                        OutputOptionsPanel.this.compressCheckBox.setSelected(true);
                        OutputOptionsPanel.this.filesOnlyCheckBox.setSelected(true);
                        OutputOptionsPanel.this.includeNonClassJarsCheckBox.setEnabled(true);
                        Project v2 = OutputOptionsPanel.this.getProject();
                        if (v2 != null) {
                            v2.setJarPath(null);
                            v2.setJarManifest(null);
                            v2.setWarPath(OutputOptionsPanel.this.nameField.getText());
                        }
                    }
                }
            }
        });
        this.nameField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param1) {
                Project v2;
                if (!OutputOptionsPanel.this.initializing && (v2 = OutputOptionsPanel.this.getProject()) != null) {
                    String v3 = OutputOptionsPanel.this.nameField.getText();
                    if (HelpContentView.equalsIgnoreCase(v2.getDirPath(), v3)) {
                        if (OutputOptionsPanel.this.createDirRadio.isSelected()) {
                            v2.setJarPath(null);
                            v2.setWarPath(null);
                            v2.setDirPath(v3);
                        } else if (OutputOptionsPanel.this.createJarRadio.isSelected()) {
                            v2.setDirPath(null);
                            v2.setJarPath(v3);
                            v2.setWarPath(null);
                        } else if (OutputOptionsPanel.this.createWarRadio.isSelected()) {
                            v2.setDirPath(null);
                            v2.setJarPath(null);
                            v2.setWarPath(v3);
                        }
                        OutputOptionsPanel.this.updateActions();
                        OutputOptionsPanel.this.refresh();
                    }
                }
            }
        });
        this.manifestField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param1) {
                Project v2;
                if (!OutputOptionsPanel.this.initializing && (v2 = OutputOptionsPanel.this.getProject()) != null) {
                    String v3 = OutputOptionsPanel.this.manifestField.getText();
                    if (HelpContentView.equalsIgnoreCase(v2.getJarManifest(), v3)) {
                        if (OutputOptionsPanel.this.createJarRadio.isSelected()) {
                            v2.setJarManifest(v3);
                        }
                        OutputOptionsPanel.this.updateActions();
                        OutputOptionsPanel.this.refresh();
                    }
                }
            }
        });
        this.filesOnlyCheckBox.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                Project v2;
                if (!OutputOptionsPanel.this.initializing && (v2 = OutputOptionsPanel.this.getProject()) != null) {
                    v2.setOutputForBoolean3(OutputOptionsPanel.this.filesOnlyCheckBox.isSelected());
                    OutputOptionsPanel.this.updateActions();
                    OutputOptionsPanel.this.refresh();
                }
            }
        });
        this.includeNonClassJarsCheckBox.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                Project v2;
                if (!OutputOptionsPanel.this.initializing && (v2 = OutputOptionsPanel.this.getProject()) != null) {
                    v2.setOutputForBoolean6(OutputOptionsPanel.this.includeNonClassJarsCheckBox.isSelected());
                    OutputOptionsPanel.this.updateActions();
                    OutputOptionsPanel.this.refresh();
                }
            }
        });
        this.compressCheckBox.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                Project v2;
                if (!OutputOptionsPanel.this.initializing && (v2 = OutputOptionsPanel.this.getProject()) != null) {
                    v2.setOutput(OutputOptionsPanel.this.compressCheckBox.isSelected());
                    OutputOptionsPanel.this.updateActions();
                    OutputOptionsPanel.this.refresh();
                }
            }
        });
        this.levelSpinner.addChangeListener(new ChangeListener(){

            @Override
            public void stateChanged(ChangeEvent param1) {
                int v3;
                Project v2;
                if (!OutputOptionsPanel.this.initializing && (v2 = OutputOptionsPanel.this.getProject()) != null && (v3 = OutputOptionsPanel.this.levelModel.getNumber().intValue()) != v2.getOutputForDefault()) {
                    v2.setOutputForInt(v3);
                    OutputOptionsPanel.this.refresh();
                    OutputOptionsPanel.this.updateActions();
                }
            }
        });
        this.constPoolTagField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param1) {
                Project v2;
                if (!OutputOptionsPanel.this.initializing && (v2 = OutputOptionsPanel.this.getProject()) != null) {
                    String v3 = OutputOptionsPanel.this.constPoolTagField.getText();
                    if (HelpContentView.equalsIgnoreCase(v2.getConstpooltag(), v3)) {
                        v2.setOutputForString(v3);
                        OutputOptionsPanel.this.refresh();
                        OutputOptionsPanel.this.updateActions();
                    }
                }
            }
        });
        this.sourceFileValueField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param1) {
                Project v2;
                if (!OutputOptionsPanel.this.initializing && (v2 = OutputOptionsPanel.this.getProject()) != null) {
                    String v3 = OutputOptionsPanel.this.sourceFileValueField.getText();
                    if (HelpContentView.equalsIgnoreCase(v2.getOutput(), v3)) {
                        v2.setOutputForString5(v3);
                        OutputOptionsPanel.this.refresh();
                        OutputOptionsPanel.this.updateActions();
                    }
                }
            }
        });
    }

    @Override
    public void projectClosed(Project param1) {
        if (param1 != null) {
            param1.setAndroidMode(this.createWarRadio.isSelected());
            if (this.createDirRadio.isSelected()) {
                param1.setDirPath(this.nameField.getText());
            } else if (this.createJarRadio.isSelected()) {
                param1.setJarPath(this.nameField.getText());
            } else if (this.createApkRadio.isSelected()) {
                param1.setApkPath(this.nameField.getText());
            } else if (this.createWarRadio.isSelected()) {
                param1.setWarPath(this.nameField.getText());
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void setProject2(Project param1) {
        try {
            this.initializing = true;
            if (param1 == null) {
                this.mergeCheckBox.setSelected(false);
                this.autoCopyCheckBox.setSelected(false);
                this.createDirRadio.setSelected(false);
                this.createJarRadio.setSelected(false);
                this.createApkRadio.setSelected(false);
                this.createWarRadio.setSelected(false);
                this.nameField.setText(null);
                this.manifestField.setText(null);
                this.filesOnlyCheckBox.setSelected(false);
                this.includeNonClassJarsCheckBox.setSelected(false);
                this.compressCheckBox.setSelected(false);
                this.levelModel.setValue(new Integer(6));
                this.constPoolTagField.setText(null);
                this.sourceFileValueField.setText(null);
            } else {
                boolean v2;
                try {
                    v2 = SwingSupport.isObfuscationRequired(param1);
                }
                catch (PropertyException v3) {
                    v2 = false;
                }
                this.mergeCheckBox.setSelected(param1.isMerge());
                this.autoCopyCheckBox.setSelected(param1.isAutocopy());
                String v3 = param1.getDirPath();
                if (v3 != null && !v2) {
                    this.createDirRadio.setSelected(true);
                    this.nameField.setText(v3);
                } else {
                    String v4 = param1.getJarPath();
                    String v5 = param1.getWarPath();
                    if (v2) {
                        this.createWarRadio.setSelected(true);
                        if (v5 != null) {
                            this.nameField.setText(v5);
                        }
                    } else if (v4 != null) {
                        this.createJarRadio.setSelected(true);
                        this.nameField.setText(v4);
                    } else {
                        String v6 = param1.getApkPath();
                        if (v6 != null) {
                            this.createApkRadio.setSelected(true);
                            this.nameField.setText(v6);
                        } else {
                            this.nameField.setText(null);
                            if (this.mergeCheckBox.isSelected()) {
                                this.createJarRadio.setSelected(true);
                            } else if (v2) {
                                this.createWarRadio.setSelected(true);
                            } else {
                                this.createDirRadio.setSelected(true);
                            }
                        }
                    }
                }
                this.manifestField.setText(param1.getJarManifest());
                this.filesOnlyCheckBox.setSelected(param1.isFilesonly());
                this.includeNonClassJarsCheckBox.setSelected(param1.isIncludeNonClassJars());
                this.compressCheckBox.setSelected(param1.isCompress());
                this.levelModel.setValue(new Integer(param1.getOutputForDefault()));
                this.constPoolTagField.setText(param1.getConstpooltag());
                this.sourceFileValueField.setText(param1.getOutput());
            }
            this.refresh();
            return;
        }
        finally {
            this.initializing = false;
        }
    }

    @Override
    public void refresh() {
        boolean v2;
        Project v1 = this.getProject();
        try {
            v2 = SwingSupport.isAnalysisRequired(v1);
        }
        catch (PropertyException propertyException) {
            v2 = false;
        }
        boolean v3 = v1.isLocation();
        boolean v4 = v1.isHandlerForDefault2();
        if (!this.isWrapText()) {
            boolean v5 = contentLock && v1 != null;
            this.mergeCheckBox.setEnabled(false);
            this.autoCopyCheckBox.setEnabled(false);
            this.createDirRadio.setEnabled(v5 && v2);
            this.createApkRadio.setEnabled(v5 && v2);
            this.createWarRadio.setEnabled(v5 && v3);
            this.createJarRadio.setEnabled(false);
            this.nameField.setEnabled(v5);
            this.nameBrowseAction.setEnabled(v5);
            this.manifestField.setEnabled(false);
            this.manifestBrowseAction.setEnabled(false);
            this.filesOnlyCheckBox.setEnabled(false);
            this.includeNonClassJarsCheckBox.setEnabled(false);
            this.compressCheckBox.setEnabled(false);
            this.levelSpinner.setEnabled(false);
            this.constPoolTagField.setEnabled(false);
            this.sourceFileValueField.setEnabled(false);
        } else {
            this.createDirRadio.setEnabled(true);
            if (v4 && !v3) {
                this.createJarRadio.setEnabled(true);
                this.createJarRadio.setSelected(true);
                this.createDirRadio.setEnabled(false);
                this.createApkRadio.setEnabled(false);
                this.createWarRadio.setEnabled(false);
                this.mergeCheckBox.setSelected(false);
                this.mergeCheckBox.setEnabled(false);
                this.autoCopyCheckBox.setEnabled(false);
                this.autoCopyCheckBox.setSelected(true);
                this.manifestField.setEnabled(false);
                this.manifestField.setText(null);
                this.manifestBrowseAction.setEnabled(false);
            } else if (v3) {
                this.createJarRadio.setEnabled(false);
                this.createApkRadio.setEnabled(false);
                this.createWarRadio.setEnabled(true);
                this.createWarRadio.setSelected(true);
                this.createDirRadio.setEnabled(false);
                this.mergeCheckBox.setSelected(false);
                this.mergeCheckBox.setEnabled(false);
                this.autoCopyCheckBox.setEnabled(false);
                this.autoCopyCheckBox.setSelected(true);
            } else if (v2) {
                this.createJarRadio.setEnabled(false);
                this.createApkRadio.setEnabled(true);
                this.createWarRadio.setEnabled(false);
            } else {
                this.createJarRadio.setEnabled(true);
                this.createApkRadio.setEnabled(false);
                this.createWarRadio.setEnabled(false);
            }
            this.mergeCheckBox.setEnabled(this.createDirRadio.isSelected());
            this.autoCopyCheckBox.setEnabled(this.mergeCheckBox.isSelected());
            this.constPoolTagField.setEnabled(true);
            this.sourceFileValueField.setEnabled(true);
            this.nameField.setEnabled(true);
            this.nameBrowseAction.setEnabled(true);
            if (!v4) {
                this.manifestField.setEnabled(this.createJarRadio.isSelected());
                this.manifestBrowseAction.setEnabled(this.createJarRadio.isSelected());
            }
            this.filesOnlyCheckBox.setEnabled(!this.createApkRadio.isSelected());
            this.includeNonClassJarsCheckBox.setEnabled(!this.mergeCheckBox.isSelected() && this.mergeCheckBox.isEnabled());
            this.compressCheckBox.setEnabled(!this.createApkRadio.isSelected());
            this.levelSpinner.setEnabled(!this.createApkRadio.isSelected() && this.compressCheckBox.isSelected());
            if (v3) {
                this.manifestField.setEnabled(false);
                this.manifestField.setText(null);
            }
        }
    }

    public static JTextField accessNameField(OutputOptionsPanel inst) {
        return inst.nameField;
    }

    public static JRadioButton accessCreateJarRadio(OutputOptionsPanel inst) {
        return inst.createJarRadio;
    }

    public static JTextField accessManifestField(OutputOptionsPanel inst) {
        return inst.manifestField;
    }

    public static boolean accessInitializing(OutputOptionsPanel inst) {
        return inst.initializing;
    }

    public static JCheckBox accessMergeCheckBox(OutputOptionsPanel inst) {
        return inst.mergeCheckBox;
    }

    public static JCheckBox accessAutoCopyCheckBox(OutputOptionsPanel inst) {
        return inst.autoCopyCheckBox;
    }

    public static JRadioButton accessCreateDirRadio(OutputOptionsPanel inst) {
        return inst.createDirRadio;
    }

    public static JCheckBox accessCompressCheckBox(OutputOptionsPanel inst) {
        return inst.compressCheckBox;
    }

    public static JCheckBox accessFilesOnlyCheckBox(OutputOptionsPanel inst) {
        return inst.filesOnlyCheckBox;
    }

    public static JCheckBox accessIncludeNonClassJarsCheckBox(OutputOptionsPanel inst) {
        return inst.includeNonClassJarsCheckBox;
    }

    public static JRadioButton accessCreateApkRadio(OutputOptionsPanel inst) {
        return inst.createApkRadio;
    }

    public static JRadioButton accessCreateWarRadio(OutputOptionsPanel inst) {
        return inst.createWarRadio;
    }

    public static SpinnerNumberModel accessLevelModel(OutputOptionsPanel inst) {
        return inst.levelModel;
    }

    public static JTextField accessConstPoolTagField(OutputOptionsPanel inst) {
        return inst.constPoolTagField;
    }

    public static JTextField accessSourceFileValueField(OutputOptionsPanel inst) {
        return inst.sourceFileValueField;
    }

    private static JLabel a(String param0) {
        return new JLabel(param0);
    }
    private static JButton i(String param0, Action param1) {
        JButton v2 = new JButton(param0);
        v2.setAction(param1);
        return v2;
    }
}
