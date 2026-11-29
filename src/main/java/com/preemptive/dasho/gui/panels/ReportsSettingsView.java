package com.preemptive.dasho.gui.panels;
import javax.swing.JButton;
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
import javax.swing.JComponent;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;

public final class ReportsSettingsView
extends HelpContentView
implements ProjectListener {
    private static final String SECTION_NAME = ResourceBundleHelper.getBuildDate();
    private boolean updating;
    private final JTextField reportFileField = new FilePathTextField(this);
    private final JTextField renamingReportField = new FilePathTextField(this);
    private final Action reportFileBrowseAction = ResourceBundleHelper.localizeAction("Reports.ReportFileBrowseAction", new AbstractAction(SECTION_NAME){

        @Override
        public void actionPerformed(ActionEvent param1) {
            String v3;
            String v2 = ReportsSettingsView.this.reportFileField.getText();
            if (HelpContentView.equalsIgnoreCase(v2, v3 = ReportsSettingsView.this.resolveDescription(ResourceBundleHelper.getString("Reports.ReportFileBrowseTitle"), v2, DocumentFileType.PROPERTY_CLASS_U2, true, true))) {
                ReportsSettingsView.this.reportFileField.setText(v3);
            }
        }
    });
    private final Action renamingReportBrowseAction = ResourceBundleHelper.localizeAction("Reports.RenamingReportBrowseAction", new AbstractAction(SECTION_NAME){

        @Override
        public void actionPerformed(ActionEvent param1) {
            String v3;
            String v2 = ReportsSettingsView.this.renamingReportField.getText();
            if (HelpContentView.equalsIgnoreCase(v2, v3 = ReportsSettingsView.this.resolveDescription(ResourceBundleHelper.getString("Reports.RenamingReportBrowseTitle"), v2, DocumentFileType.PROPERTY_CLASS_U2, true, true))) {
                ReportsSettingsView.this.renamingReportField.setText(v3);
            }
        }
    });

    public ReportsSettingsView() {
        super(new GridBagLayout());
        this.reportFileField.setName("ReportFile");
        this.renamingReportField.setName("RenamingReport");
    }

    @Override
    public void initialize() {
        int v1 = UiMetrics.getLineHeightOf(this);
        this.add((Component)ReportsSettingsView.e((String)"Reports", (int)v1, (int)v1), new GridBagConstraintsBuilder(0, 0).fillBoth().gridWidth(3));
        this.add((Component)ReportsSettingsView.a((String)"ReportFileLabel"), new GridBagConstraintsBuilder(1, 0).anchorSouth().insetLeft(v1));
        this.add((Component)this.reportFileField, new GridBagConstraintsBuilder(1, 1).fillBoth().expandX().insetLeft(v1));
        this.add((Component)ReportsSettingsView.y((JComponent)ReportsSettingsView.i((String)"ReportFileBrowse", (Action)this.reportFileBrowseAction)), new GridBagConstraintsBuilder(1, 2).anchorSouth().insetHorizontal(v1));
        this.add((Component)ReportsSettingsView.a((String)"RenamingReportLabel"), new GridBagConstraintsBuilder(2, 0).anchorSouth().insetTopLeft(v1));
        this.add((Component)this.renamingReportField, new GridBagConstraintsBuilder(2, 1).fillBoth().expandX().insetTopLeft(v1));
        this.add((Component)ReportsSettingsView.y((JComponent)ReportsSettingsView.i((String)"RenamingReportBrowse", (Action)this.renamingReportBrowseAction)), new GridBagConstraintsBuilder(2, 2).anchorSouth().insetTopCorner(v1));
        this.add((Component)ReportsSettingsView.createContentPanel(), new GridBagConstraintsBuilder(3, 1).expandBoth().insetBottom(v1));
        this.reportFileField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param1) {
                Project v2;
                if (!ReportsSettingsView.this.updating && (v2 = ReportsSettingsView.this.getProject()) != null) {
                    String v3 = ReportsSettingsView.this.reportFileField.getText();
                    if (HelpContentView.equalsIgnoreCase(v2.getPath(), v3)) {
                        v2.setReport(v3);
                        ReportsSettingsView.this.updateActions();
                    }
                }
            }
        });
        this.renamingReportField.getDocument().addDocumentListener(new AbstractDocumentChangeListener(){

            @Override
            public void onDocumentChanged(DocumentEvent param1) {
                Project v2;
                if (!ReportsSettingsView.this.updating && (v2 = ReportsSettingsView.this.getProject()) != null) {
                    String v3 = ReportsSettingsView.this.renamingReportField.getText();
                    if (HelpContentView.equalsIgnoreCase(v2.getMappingMapreportPath(), v3)) {
                        v2.setMappingMapreport(v3);
                        ReportsSettingsView.this.updateActions();
                    }
                }
            }
        });
        ResourceBundleHelper.localizeComponent("Reports", this);
    }

    @Override
    public void projectClosed(Project param1) {
    }

    @Override
    public void setProject2(Project param1) {
        try {
            this.updating = true;
            this.reportFileField.setText(param1 == null ? null : param1.getPath());
            this.renamingReportField.setText(param1 == null ? null : param1.getMappingMapreportPath());
            this.refresh();
            return;
        }
        finally {
            this.updating = false;
        }
    }

    @Override
    public void refresh() {
        Project v1 = this.getProject();
        boolean v2 = contentLock && v1 != null;
        this.reportFileField.setEnabled(v2);
        this.reportFileBrowseAction.setEnabled(v2);
        boolean v3 = v2 && v1.isOptionForDefault5() && !v1.isInitialized();
        this.renamingReportField.setEnabled(v3);
        this.renamingReportBrowseAction.setEnabled(v3);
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
    private static JComponent y(JComponent param0) {
        return param0;
    }
}
