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
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;

public final class PreverificationPanel
extends HelpContentView
implements ProjectListener {
    private boolean initializing;
    private final JCheckBox enabledCheckBox = new JCheckBox();
    private final JTextField customPathField = new FilePathTextField(this);
    private final Action customPathBrowseAction = ResourceBundleHelper.localizeAction("Preverification.CustomPathBrowseAction", new AbstractAction(ResourceBundleHelper.getBuildDate()){

        @Override
        public void actionPerformed(ActionEvent param1) {
            String v3;
            String v2 = PreverificationPanel.this.customPathField.getText();
            if (HelpContentView.equalsIgnoreCase(v2, v3 = PreverificationPanel.this.resolveTitle(ResourceBundleHelper.getString("Preverification.CustomPathBrowseTitle"), PreverificationPanel.this.customPathField.getText(), DocumentFileType.JDK_CONFIG_ALT))) {
                PreverificationPanel.this.customPathField.setText(v3);
            }
        }
    });
    private final JCheckBox noNativeCheckBox = new JCheckBox();
    private final JCheckBox noFPCheckBox = new JCheckBox();
    private final JCheckBox noFinalizeCheckBox = new JCheckBox();

    public PreverificationPanel() {
        super(new GridBagLayout());
        this.enabledCheckBox.setName("Enabled");
        this.customPathField.setName("CustomPath");
        this.noFinalizeCheckBox.setName("NoFinalize");
        this.noFPCheckBox.setName("NoFP");
        this.noNativeCheckBox.setName("NoNative");
    }

    @Override
    public void initialize() {
        int v1 = UiMetrics.getLineHeightOf(this);
        this.add((Component)PreverificationPanel.e((String)"Preverification", (int)v1, (int)v1), new GridBagConstraintsBuilder(0, 0).fillBoth().gridWidth(3));
        this.add((Component)PreverificationPanel.a((String)"EnableLabel"), new GridBagConstraintsBuilder(1, 0).anchorSouth().insetLeft(v1));
        this.add((Component)PreverificationPanel.y((JComponent)this.enabledCheckBox), new GridBagConstraintsBuilder(1, 1).anchorSouthEast().insetHorizontal(v1));
        this.add((Component)PreverificationPanel.a((String)"CustomPathLabel"), new GridBagConstraintsBuilder(2, 0).anchorSouth().insetTopLeft(v1));
        this.add((Component)this.customPathField, new GridBagConstraintsBuilder(2, 1).fillBoth().expandX().insetTopCorner(v1));
        this.add((Component)PreverificationPanel.y((JComponent)new JButton(this.customPathBrowseAction)), new GridBagConstraintsBuilder(2, 2).anchorSouth().insetTopRight(v1));
        this.add((Component)PreverificationPanel.createHeadingLabel((String)"Preverification.OptionsSection"), new GridBagConstraintsBuilder(3, 0).fillBoth().gridWidth(3).insetTopCorner(v1));
        this.add((Component)PreverificationPanel.a((String)"NoFinalizeLabel"), new GridBagConstraintsBuilder(4, 0).anchorSouth().insetTopLeft(v1));
        this.add((Component)PreverificationPanel.y((JComponent)this.noFinalizeCheckBox), new GridBagConstraintsBuilder(4, 1).anchorSouthEast().insetTopCorner(v1));
        this.add((Component)PreverificationPanel.a((String)"NoFPLabel"), new GridBagConstraintsBuilder(5, 0).anchorSouth().insetTopLeft(v1));
        this.add((Component)PreverificationPanel.y((JComponent)this.noFPCheckBox), new GridBagConstraintsBuilder(5, 1).anchorSouthEast().insetTopCorner(v1));
        this.add((Component)PreverificationPanel.a((String)"NoNativeLabel"), new GridBagConstraintsBuilder(6, 0).anchorSouth().insetTopLeft(v1));
        this.add((Component)PreverificationPanel.y((JComponent)this.noNativeCheckBox), new GridBagConstraintsBuilder(6, 1).anchorSouthEast().insetTopCorner(v1));
        this.add((Component)PreverificationPanel.createContentPanel(), new GridBagConstraintsBuilder(7, 1).expandBoth().insetBottom(v1));
        this.installListeners();
        ResourceBundleHelper.localizeComponent("Preverification", this);
    }

    @Override
    public void projectClosed(Project param1) {
    }

    @Override
    public void setProject2(Project param1) {
        try {
            this.initializing = true;
            if (param1 == null) {
                this.enabledCheckBox.setEnabled(false);
                this.enabledCheckBox.setSelected(false);
                this.customPathField.setText(null);
                this.noFinalizeCheckBox.setSelected(false);
                this.noFPCheckBox.setSelected(false);
                this.noNativeCheckBox.setSelected(false);
            } else {
                this.enabledCheckBox.setEnabled(true);
                this.enabledCheckBox.setSelected(param1.isRun());
                String v2 = param1.getValue();
                this.customPathField.setText(v2.length() == 0 || v2.equalsIgnoreCase("preverify") ? null : v2);
                this.noFinalizeCheckBox.setSelected(param1.isNofinalize());
                this.noFPCheckBox.setSelected(param1.isNofp());
                this.noNativeCheckBox.setSelected(param1.isNonative());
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
        this.enabledCheckBox.setEnabled(this.isWrapText());
        boolean v1 = this.enabledCheckBox.isEnabled() && this.enabledCheckBox.isSelected();
        this.customPathField.setEnabled(v1);
        this.customPathBrowseAction.setEnabled(v1);
        this.noFinalizeCheckBox.setEnabled(v1);
        this.noFPCheckBox.setEnabled(v1);
        this.noNativeCheckBox.setEnabled(v1);
    }

    private final void installListeners() {
        this.enabledCheckBox.addItemListener(new CheckBoxListener(){

            @Override
            public final void applyValue(Project param1) {
                param1.setPreverifierForBoolean(PreverificationPanel.this.enabledCheckBox.isSelected());
            }
        });
        this.customPathField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param1) {
                if (!PreverificationPanel.this.initializing) {
                    PreverificationPanel.this.storeCustomPath();
                    PreverificationPanel.this.refresh();
                    PreverificationPanel.this.updateActions();
                }
            }
        });
        this.noFinalizeCheckBox.addItemListener(new CheckBoxListener(){

            @Override
            public final void applyValue(Project param1) {
                param1.setPreverifierForBoolean2(PreverificationPanel.this.noFinalizeCheckBox.isSelected());
            }
        });
        this.noFPCheckBox.addItemListener(new CheckBoxListener(){

            @Override
            public final void applyValue(Project param1) {
                param1.setPreverifier(PreverificationPanel.this.noFPCheckBox.isSelected());
            }
        });
        this.noNativeCheckBox.addItemListener(new CheckBoxListener(){

            @Override
            public final void applyValue(Project param1) {
                param1.setPreverifierForBoolean3(PreverificationPanel.this.noNativeCheckBox.isSelected());
            }
        });
    }

    private final void storeCustomPath() {
        Project v1 = this.getProject();
        if (v1 != null) {
            v1.setValue(this.customPathField.getText());
        }
    }

    private abstract class CheckBoxListener
    implements ItemListener {
        private CheckBoxListener() {
        }

        @Override
        public void itemStateChanged(ItemEvent param1) {
            if (!PreverificationPanel.this.initializing) {
                Project v2 = PreverificationPanel.this.getProject();
                if (v2 != null) {
                    this.applyValue(v2);
                }
                PreverificationPanel.this.refresh();
                PreverificationPanel.this.updateActions();
            }
        }

        public abstract void applyValue(Project var1);

    }

    public static JTextField accessCustomPathField(PreverificationPanel inst) {
        return inst.customPathField;
    }

    public static JCheckBox accessEnabledCheckBox(PreverificationPanel inst) {
        return inst.enabledCheckBox;
    }

    public static boolean accessInitializing(PreverificationPanel inst) {
        return inst.initializing;
    }

    public static JCheckBox accessNoFinalizeCheckBox(PreverificationPanel inst) {
        return inst.noFinalizeCheckBox;
    }

    public static JCheckBox accessNoFPCheckBox(PreverificationPanel inst) {
        return inst.noFPCheckBox;
    }

    public static JCheckBox accessNoNativeCheckBox(PreverificationPanel inst) {
        return inst.noNativeCheckBox;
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
