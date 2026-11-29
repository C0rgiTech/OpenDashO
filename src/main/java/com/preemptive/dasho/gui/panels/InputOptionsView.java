package com.preemptive.dasho.gui.panels;
import javax.swing.JButton;
import javax.swing.Action;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;

import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.rules.ProjectListener;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.gui.controls.UiMetrics;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public final class InputOptionsView
extends HelpContentView
implements ProjectListener {
    private boolean updating;
    private final JCheckBox ignoreMissingClassesCheckBox = new JCheckBox();
    private final JCheckBox ignoreMissingMembersCheckBox = new JCheckBox();
    private final JCheckBox ignoreMissingEntryPointsCheckBox = new JCheckBox();
    private final JCheckBox excludeTooLargeMethodsCheckBox = new JCheckBox();
    private final JCheckBox excludeModuleInfoCheckBox = new JCheckBox();
    private final JCheckBox bypassDashOCheckBox = new JCheckBox();
    private final JCheckBox determineReflectedCheckBox = new JCheckBox();
    private final JCheckBox renameReflectedCheckBox = new JCheckBox();
    private final JCheckBox reflectionHaltsBuildCheckBox = new JCheckBox();
    private final JLabel generalSectionLabel;
    private final JLabel reflectionSectionLabel;

    public InputOptionsView() {
        super(new GridBagLayout());
        this.ignoreMissingClassesCheckBox.setName("IgnoreMissingClasses");
        this.ignoreMissingMembersCheckBox.setName("IgnoreMissingMembers");
        this.ignoreMissingEntryPointsCheckBox.setName("IgnoreMissingEntryPoints");
        this.excludeTooLargeMethodsCheckBox.setName("excludeTooLargeMethods");
        this.excludeModuleInfoCheckBox.setName("excludeModuleInfo");
        this.bypassDashOCheckBox.setName("BypassDashO");
        this.reflectionHaltsBuildCheckBox.setName("ReflectionHaltsBuild");
        this.determineReflectedCheckBox.setName("DetermineReflected");
        this.renameReflectedCheckBox.setName("RenameReflected");
        this.generalSectionLabel = InputOptionsView.createHeadingLabel((String)"InputOptions.GeneralSection");
        this.reflectionSectionLabel = InputOptionsView.createHeadingLabel((String)"InputOptions.ReflectionSection");
    }

    @Override
    public void initialize() {
        int v1 = UiMetrics.getLineHeightOf(this);
        this.add((Component)InputOptionsView.e((String)"InputOptions", (int)v1, (int)v1), new GridBagConstraintsBuilder(0, 0).fillBoth().gridWidth(2));
        this.add((Component)this.generalSectionLabel, new GridBagConstraintsBuilder(1, 0).fillBoth().gridWidth(2).insetHorizontal(v1));
        this.add((Component)InputOptionsView.a((String)"IgnoreMissingClassesLabel"), new GridBagConstraintsBuilder(2, 0).anchorSouth().insetTop(v1).setLeftInsetIfPresent(2 * v1));
        this.add((Component)InputOptionsView.y((JComponent)this.ignoreMissingClassesCheckBox), new GridBagConstraintsBuilder(2, 1).anchorSouthEast().insetTopCorner(v1));
        this.add((Component)InputOptionsView.a((String)"IgnoreMissingMembersLabel"), new GridBagConstraintsBuilder(3, 0).anchorSouth().insetTop(v1).setLeftInsetIfPresent(2 * v1));
        this.add((Component)InputOptionsView.y((JComponent)this.ignoreMissingMembersCheckBox), new GridBagConstraintsBuilder(3, 1).anchorSouthEast().insetTopCorner(v1));
        this.add((Component)InputOptionsView.a((String)"IgnoreMissingEntryPointsLabel"), new GridBagConstraintsBuilder(4, 0).anchorSouth().insetTop(v1).setLeftInsetIfPresent(2 * v1));
        this.add((Component)InputOptionsView.y((JComponent)this.ignoreMissingEntryPointsCheckBox), new GridBagConstraintsBuilder(4, 1).anchorSouthEast().insetTopCorner(v1));
        this.add((Component)InputOptionsView.a((String)"excludeTooLargeMethodsLabel"), new GridBagConstraintsBuilder(5, 0).anchorSouth().insetTop(v1).setLeftInsetIfPresent(2 * v1));
        this.add((Component)InputOptionsView.y((JComponent)this.excludeTooLargeMethodsCheckBox), new GridBagConstraintsBuilder(5, 1).anchorSouthEast().insetTopCorner(v1));
        this.add((Component)InputOptionsView.a((String)"excludeModuleInfoLabel"), new GridBagConstraintsBuilder(6, 0).anchorSouth().insetTop(v1).setLeftInsetIfPresent(2 * v1));
        this.add((Component)InputOptionsView.y((JComponent)this.excludeModuleInfoCheckBox), new GridBagConstraintsBuilder(6, 1).anchorSouthEast().insetTopCorner(v1));
        this.add((Component)InputOptionsView.a((String)"BypassDashOLabel"), new GridBagConstraintsBuilder(7, 0).anchorSouth().insetTop(v1).setLeftInsetIfPresent(2 * v1));
        this.add((Component)InputOptionsView.y((JComponent)this.bypassDashOCheckBox), new GridBagConstraintsBuilder(7, 1).anchorSouthEast().insetTopCorner(v1));
        this.add((Component)this.reflectionSectionLabel, new GridBagConstraintsBuilder(8, 0).fillBoth().gridWidth(2).insetTopCorner(v1));
        this.add((Component)InputOptionsView.a((String)"ReflectionHaltsBuildLabel"), new GridBagConstraintsBuilder(9, 0).anchorSouth().insetTop(v1).setLeftInsetIfPresent(2 * v1));
        this.add((Component)InputOptionsView.y((JComponent)this.reflectionHaltsBuildCheckBox), new GridBagConstraintsBuilder(9, 1).anchorSouthEast().insetTopCorner(v1));
        this.add((Component)InputOptionsView.a((String)"DetermineReflectedLabel"), new GridBagConstraintsBuilder(10, 0).anchorSouth().insetTop(v1).setLeftInsetIfPresent(2 * v1));
        this.add((Component)InputOptionsView.y((JComponent)this.determineReflectedCheckBox), new GridBagConstraintsBuilder(10, 1).anchorSouthEast().insetTopCorner(v1));
        this.add((Component)InputOptionsView.a((String)"RenameReflectedLabel"), new GridBagConstraintsBuilder(11, 0).anchorSouth().insetTop(v1).setLeftInsetIfPresent(2 * v1));
        this.add((Component)InputOptionsView.y((JComponent)this.renameReflectedCheckBox), new GridBagConstraintsBuilder(11, 1).anchorSouthEast().insetTopCorner(v1));
        this.add((Component)InputOptionsView.createContentPanel(), new GridBagConstraintsBuilder(12, 1).expandBoth().insetBottom(v1));
        this.reflectionHaltsBuildCheckBox.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                Project v2;
                if (!InputOptionsView.this.updating && (v2 = InputOptionsView.this.getProject()) != null) {
                    boolean v3;
                    boolean bl = v3 = !InputOptionsView.this.reflectionHaltsBuildCheckBox.isSelected();
                    if (v3 != v2.isForceGlobal()) {
                        v2.setForceGlobal(v3);
                        InputOptionsView.this.refresh();
                        InputOptionsView.this.updateActions();
                    }
                }
            }
        });
        this.ignoreMissingClassesCheckBox.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                boolean v3;
                Project v2;
                if (!InputOptionsView.this.updating && (v2 = InputOptionsView.this.getProject()) != null && (v3 = InputOptionsView.this.ignoreMissingClassesCheckBox.isSelected()) != v2.isIgnoreNotFoundClasses()) {
                    v2.setIgnoreNotFoundClasses(v3);
                    InputOptionsView.this.refresh();
                    InputOptionsView.this.updateActions();
                }
            }
        });
        this.ignoreMissingMembersCheckBox.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                boolean v3;
                Project v2;
                if (!InputOptionsView.this.updating && (v2 = InputOptionsView.this.getProject()) != null && (v3 = InputOptionsView.this.ignoreMissingMembersCheckBox.isSelected()) != v2.isIgnoreMissingMembers()) {
                    v2.setIgnoreMissingMembers(v3);
                    InputOptionsView.this.refresh();
                    InputOptionsView.this.updateActions();
                }
            }
        });
        this.ignoreMissingEntryPointsCheckBox.addItemListener(param1 -> {
            boolean v3;
            Project v2;
            if (!this.updating && (v2 = this.getProject()) != null && (v3 = this.ignoreMissingEntryPointsCheckBox.isSelected()) != v2.isIgnoreMissingEntryPoints()) {
                v2.setIgnoreMissingEntryPoints(v3);
                this.refresh();
                this.updateActions();
            }
        });
        this.excludeTooLargeMethodsCheckBox.addItemListener(param1 -> {
            boolean v3;
            Project v2;
            if (!this.updating && (v2 = this.getProject()) != null && (v3 = this.excludeTooLargeMethodsCheckBox.isSelected()) != v2.isExcludeLargeMethods()) {
                v2.setExcludeLargeMethods(v3);
                this.refresh();
                this.updateActions();
            }
        });
        this.excludeModuleInfoCheckBox.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                boolean v3;
                Project v2;
                if (!InputOptionsView.this.updating && (v2 = InputOptionsView.this.getProject()) != null && (v3 = InputOptionsView.this.excludeModuleInfoCheckBox.isSelected()) != v2.isIgnoreModuleInfoInputs()) {
                    v2.setIgnoreModuleInfoInputs(v3);
                    InputOptionsView.this.refresh();
                    InputOptionsView.this.updateActions();
                }
            }
        });
        this.bypassDashOCheckBox.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                boolean v3;
                Project v2;
                if (!InputOptionsView.this.updating && (v2 = InputOptionsView.this.getProject()) != null && (v3 = InputOptionsView.this.bypassDashOCheckBox.isSelected()) != v2.isInitialized()) {
                    if (v3) {
                        SwingUtilities.invokeLater(new Runnable(){

                            public void run() {
                                if (v2.isMerge()) {
                                    JOptionPane.showMessageDialog(InputOptionsView.this, "Bypassing DashO processing requires that the inputs are not merged during output.\nPlease change the outputs.", "Bypass", 0);
                                    InputOptionsView.this.bypassDashOCheckBox.setSelected(false);
                                    return;
                                }
                                int v1 = JOptionPane.showConfirmDialog(InputOptionsView.this, "Bypassing DashO processing will prevent all obfuscation and instrumentation (most of the UI will be disabled).\nAre you sure you wish to bypass?", "Bypass", 0);
                                if (v1 != 0) {
                                    InputOptionsView.this.bypassDashOCheckBox.setSelected(false);
                                }
                            }
                        });
                    }
                    v2.setInitialized(v3);
                    InputOptionsView.this.refresh();
                    InputOptionsView.this.updateActions();
                }
            }
        });
        this.determineReflectedCheckBox.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                boolean v3;
                Project v2;
                if (!InputOptionsView.this.updating && (v2 = InputOptionsView.this.getProject()) != null && (v3 = InputOptionsView.this.determineReflectedCheckBox.isSelected()) != v2.isForNameDetection()) {
                    v2.setForNameDetection(v3);
                    InputOptionsView.this.refresh();
                    InputOptionsView.this.updateActions();
                }
            }
        });
        this.renameReflectedCheckBox.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                boolean v3;
                Project v2;
                if (!InputOptionsView.this.updating && (v2 = InputOptionsView.this.getProject()) != null && (v3 = InputOptionsView.this.renameReflectedCheckBox.isSelected()) != v2.isRenameForName()) {
                    v2.setRenameForName(v3);
                    InputOptionsView.this.refresh();
                    InputOptionsView.this.updateActions();
                }
            }
        });
        ResourceBundleHelper.localizeComponent("InputOptions", this);
    }

    @Override
    public void refresh() {
        Project v1 = this.getProject();
        if (!this.isWrapText()) {
            this.ignoreMissingClassesCheckBox.setEnabled(false);
            this.ignoreMissingMembersCheckBox.setEnabled(false);
            this.ignoreMissingEntryPointsCheckBox.setEnabled(false);
            this.excludeTooLargeMethodsCheckBox.setEnabled(false);
            this.excludeModuleInfoCheckBox.setEnabled(false);
            this.bypassDashOCheckBox.setEnabled(v1 != null);
            this.determineReflectedCheckBox.setEnabled(false);
            this.renameReflectedCheckBox.setEnabled(false);
            this.reflectionHaltsBuildCheckBox.setEnabled(false);
        } else {
            this.ignoreMissingClassesCheckBox.setEnabled(true);
            this.ignoreMissingMembersCheckBox.setEnabled(true);
            this.ignoreMissingEntryPointsCheckBox.setEnabled(true);
            this.excludeTooLargeMethodsCheckBox.setEnabled(true);
            this.excludeModuleInfoCheckBox.setEnabled(true);
            this.bypassDashOCheckBox.setEnabled(true);
            this.determineReflectedCheckBox.setEnabled(true);
            this.renameReflectedCheckBox.setEnabled(v1.isForNameDetection());
            this.reflectionHaltsBuildCheckBox.setEnabled(true);
        }
    }

    @Override
    public void setProject2(Project param1) {
        try {
            this.updating = true;
            if (param1 == null) {
                this.ignoreMissingClassesCheckBox.setSelected(false);
                this.ignoreMissingMembersCheckBox.setSelected(false);
                this.ignoreMissingEntryPointsCheckBox.setSelected(false);
                this.excludeTooLargeMethodsCheckBox.setSelected(false);
                this.excludeModuleInfoCheckBox.setSelected(false);
                this.bypassDashOCheckBox.setSelected(false);
                this.determineReflectedCheckBox.setSelected(false);
                this.renameReflectedCheckBox.setSelected(false);
                this.reflectionHaltsBuildCheckBox.setSelected(false);
            } else {
                if (param1.isInitialized()) {
                    if (param1.isMerge()) {
                        SwingUtilities.invokeLater(new Runnable(){

                            public void run() {
                                JOptionPane.showMessageDialog(InputOptionsView.this, "Bypass DashO Processing cannot be set when the inputs are merged during output.\nBypass will be turned off.", "Bypass", 0);
                                InputOptionsView.this.bypassDashOCheckBox.setSelected(false);
                            }
                        });
                    } else {
                        SwingUtilities.invokeLater(new Runnable(){

                            public void run() {
                                JOptionPane.showMessageDialog(InputOptionsView.this, "Bypass DashO Processing is turned on.  Most of the UI will be disabled.", "Bypass", 0);
                            }
                        });
                    }
                }
                this.ignoreMissingClassesCheckBox.setSelected(param1.isIgnoreNotFoundClasses());
                this.ignoreMissingMembersCheckBox.setSelected(param1.isIgnoreMissingMembers());
                this.ignoreMissingEntryPointsCheckBox.setSelected(param1.isIgnoreMissingEntryPoints());
                this.excludeTooLargeMethodsCheckBox.setSelected(param1.isExcludeLargeMethods());
                this.excludeModuleInfoCheckBox.setSelected(param1.isIgnoreModuleInfoInputs());
                this.bypassDashOCheckBox.setSelected(param1.isInitialized());
                this.determineReflectedCheckBox.setSelected(param1.isForNameDetection());
                this.renameReflectedCheckBox.setSelected(param1.isRenameForName());
                this.reflectionHaltsBuildCheckBox.setSelected(!param1.isForceGlobal());
            }
            this.refresh();
            return;
        }
        finally {
            this.updating = false;
        }
    }

    @Override
    public void projectClosed(Project param1) {
    }


    private static JLabel a(String param0) {
        return new JLabel(param0);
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
