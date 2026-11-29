package com.preemptive.dasho.gui.panels;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;

import com.preemptive.dasho.gui.controls.AbstractDocumentChangeListener;
import com.preemptive.dasho.android.dex.instructions.AndroidToolRunner;
import com.preemptive.dasho.support.logging.ConsoleLogger;
import com.preemptive.dasho.support.io.DashoInstallation;
import com.preemptive.dasho.support.io.DocumentFileType;
import com.preemptive.dasho.gui.controls.FilePathTextField;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.app.Platform;
import com.preemptive.dasho.app.PlatformUtils;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.rules.ProjectListener;
import com.preemptive.dasho.project.rules.PropertyResolver;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.gui.controls.UiMetrics;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;

public final class ApkOutputOptionsView
extends HelpContentView
implements ProjectListener {
    private static final String BUILD_TOOLS_KEY = ResourceBundleHelper.getBuildDate();
    private boolean valid;
    private final JTextField pathField = new FilePathTextField(this);
    private final JCheckBox zipAlignCheckBox = new JCheckBox();
    private final JRadioButton aapt1Radio = new JRadioButton();
    private final JRadioButton aapt2Radio = new JRadioButton();
    private final Action browseAction = ResourceBundleHelper.localizeAction("APK.BuildToolsBrowseAction", new AbstractAction(BUILD_TOOLS_KEY){

        @Override
        public void actionPerformed(ActionEvent param1) {
            String v2 = ApkOutputOptionsView.this.pathField.getText();
            String v3 = ApkOutputOptionsView.this.resolveDescription(ResourceBundleHelper.getString("APK.BuildToolsBrowseTitle"), v2, DocumentFileType.ANDROID_CONFIG, false, false);
            Platform v4 = PlatformUtils.getInstance();
            AndroidToolRunner v5 = new AndroidToolRunner(v4, new PropertyResolver(v4), new ConsoleLogger(), DashoInstallation.getInstance());
            if (HelpContentView.equalsIgnoreCase(v2, v3)) {
                if (v5.isExecutable(v3)) {
                    ApkOutputOptionsView.this.pathField.setText(v3);
                } else {
                    JOptionPane.showMessageDialog(ApkOutputOptionsView.this, "Did not find the required tools in " + v3, ResourceBundleHelper.getString("APK.BuildToolsErrorTitle"), 0);
                }
            }
        }
    });

    public ApkOutputOptionsView() {
        super(new GridBagLayout());
        this.pathField.setName("BuildTools");
        this.zipAlignCheckBox.setName("ZipAlign");
        this.aapt1Radio.setName("Aapt1");
        this.aapt2Radio.setName("Aapt2");
        ButtonGroup v1 = new ButtonGroup();
        v1.add(this.aapt1Radio);
        v1.add(this.aapt2Radio);
    }

    @Override
    public void initialize() {
        int v1 = UiMetrics.getLineHeightOf(this);
        int v2 = UiMetrics.getCharWidth(this);
        this.add((Component)ApkOutputOptionsView.e((String)"APK", (int)v1, (int)v1), new GridBagConstraintsBuilder(0, 0).fillBoth().gridWidth(3));
        this.add((Component)ApkOutputOptionsView.a((String)"BuildToolsLabel"), new GridBagConstraintsBuilder(1, 0).anchorSouth().insetLeft(v1));
        this.add((Component)this.pathField, new GridBagConstraintsBuilder(1, 1).fillBoth().expandX().insetLeft(v1));
        this.add((Component)HelpContentView.wrapComponent((JComponent)ApkOutputOptionsView.i((String)"BuiltToolsBrowse", (Action)this.browseAction)), new GridBagConstraintsBuilder(1, 2).anchorSouth().insetHorizontal(v1));
        this.add((Component)ApkOutputOptionsView.a((String)"ZipAlignLabel"), new GridBagConstraintsBuilder(2, 0).anchorSouth().insetsEach(v2, 0, 0, v1));
        this.add((Component)HelpContentView.wrapComponent((JComponent)this.zipAlignCheckBox), new GridBagConstraintsBuilder(2, 1).anchorSouthEast().insetsEach(v2, v1, 0, v1));
        this.add((Component)ApkOutputOptionsView.a((String)"AaptLabel"), new GridBagConstraintsBuilder(3, 0).anchorSouth().insetsEach(v2, 0, 0, v1));
        JPanel v3 = new JPanel(new GridLayout(1, 3, v1, 0));
        v3.add(HelpContentView.wrapComponent((JComponent)this.aapt1Radio));
        v3.add(HelpContentView.wrapComponent((JComponent)this.aapt2Radio));
        this.add((Component)HelpContentView.wrapComponent((JComponent)v3), new GridBagConstraintsBuilder(3, 1).anchorSouthEast().insetsEach(v2, v1, 0, v1));
        this.add((Component)ApkOutputOptionsView.createContentPanel(), new GridBagConstraintsBuilder(4, 1).expandBoth().insetBottom(v1));
        this.pathField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param1) {
                Project v2;
                if (!ApkOutputOptionsView.this.valid && (v2 = ApkOutputOptionsView.this.getProject()) != null) {
                    v2.setConstantPoolTag(ApkOutputOptionsView.this.pathField.getText());
                    ApkOutputOptionsView.this.updateActions();
                }
            }
        });
        ItemListener v4 = new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                ApkOutputOptionsView.this.updateActions();
            }
        };
        this.zipAlignCheckBox.addItemListener(v4);
        this.aapt1Radio.addItemListener(v4);
        this.aapt2Radio.addItemListener(v4);
        ResourceBundleHelper.localizeComponent("APK", this);
    }

    @Override
    public void projectClosed(Project param1) {
        if (param1 != null) {
            param1.setConstantPoolTag(this.pathField.getText());
            param1.setZipAlign(this.zipAlignCheckBox.isSelected());
            param1.setAaptVersion(this.aapt2Radio.isSelected());
        }
    }

    @Override
    public void setProject2(Project param1) {
        try {
            this.valid = true;
            this.pathField.setText(param1 == null ? null : param1.getProperty());
            this.zipAlignCheckBox.setSelected(param1 != null && param1.isZipAlign());
            if (param1 == null || !param1.isAaptVersion()) {
                this.aapt1Radio.setSelected(true);
            } else {
                this.aapt2Radio.setSelected(true);
            }
            return;
        }
        finally {
            this.valid = false;
        }
    }

    @Override
    public void refresh() {
        String v3;
        Project v1 = this.getProject();
        boolean v2 = this.isWrapText() && v1.getApkPath() != null;
        String string = v3 = v1 == null ? null : v1.getProperty();
        if (!this.pathField.getText().equals(v3)) {
            this.pathField.setText(v3);
        }
        this.pathField.setEnabled(v2);
        this.browseAction.setEnabled(v2);
        this.aapt1Radio.setEnabled(v2);
        this.aapt2Radio.setEnabled(v2);
        boolean v4 = v1 != null && v1.getAndroidSettings().isEnabled();
        this.zipAlignCheckBox.setEnabled(v2 & v4);
        if (!v4 && this.zipAlignCheckBox.isSelected()) {
            this.zipAlignCheckBox.setSelected(false);
        }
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
    private static JButton i(String param0, Action param1) {
        JButton v2 = new JButton(param0);
        v2.setAction(param1);
        return v2;
    }
}
