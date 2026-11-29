package com.preemptive.dasho.gui.wizard;

import com.preemptive.dasho.gui.panels.AnalysisProgressDialog;
import com.preemptive.dasho.bytecode.analysis.ClassMemberRegistry;
import com.preemptive.dasho.support.io.DocumentFileType;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.support.io.JmodFileArchive;
import com.preemptive.dasho.gui.controls.ListModelAdapter;
import com.preemptive.dasho.support.http.NameValuePair;
import com.preemptive.dasho.project.xml.XmlDocument;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.event.ListDataEvent;
import javax.swing.event.ListDataListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import org.netbeans.spi.wizard.Wizard;
import org.netbeans.spi.wizard.WizardPanelNavResult;

public class AddJarsWizardPage
extends ProjectWizardPage {
    private boolean initialized = false;
    private final ListModelAdapter<String> inputModel = new ListModelAdapter();
    private final JList inputList = new JList<String>(this.inputModel);
    private final ListModelAdapter<String> supportModel = new ListModelAdapter();
    private final JList supportList = new JList<String>(this.supportModel);
    private final ListModelAdapter<String> missingModel = new ListModelAdapter();
    private final List<String> missingClasses = new ArrayList<String>();
    private final Action addInputAction = new AbstractAction("Add\u2026"){

        @Override
        public void actionPerformed(ActionEvent param1) {
            AddJarsWizardPage.this.addInputJars("Add Input Jars", AddJarsWizardPage.this.inputModel);
        }
    };
    private final Action removeInputAction = new AbstractAction("Remove"){

        @Override
        public void actionPerformed(ActionEvent param1) {
            AddJarsWizardPage addJarsWizardPage = AddJarsWizardPage.this;
            addJarsWizardPage.removeSelected(addJarsWizardPage.inputList, AddJarsWizardPage.this.inputModel);
        }

        @Override
        public void setEnabled(boolean param1) {
            super.setEnabled(param1 & AddJarsWizardPage.this.inputList.getSelectedIndex() >= 0);
        }
    };
    private final Action addSupportAction = new AbstractAction("Add\u2026"){

        @Override
        public void actionPerformed(ActionEvent param1) {
            AddJarsWizardPage.this.addSupportJars("Add Support Jars", AddJarsWizardPage.this.supportModel);
        }
    };
    private final Action addSystemAction = new AbstractAction("System\u2026"){

        @Override
        public void actionPerformed(ActionEvent param1) {
            AddJarsWizardPage addJarsWizardPage = AddJarsWizardPage.this;
            addJarsWizardPage.addSystemJars(addJarsWizardPage.supportModel);
        }
    };
    private final Action removeSupportAction = new AbstractAction("Remove"){

        @Override
        public void actionPerformed(ActionEvent param1) {
            AddJarsWizardPage addJarsWizardPage = AddJarsWizardPage.this;
            addJarsWizardPage.removeSelected(addJarsWizardPage.supportList, AddJarsWizardPage.this.supportModel);
        }

        @Override
        public void setEnabled(boolean param1) {
            super.setEnabled(param1 & AddJarsWizardPage.this.supportList.getSelectedIndex() >= 0);
        }
    };
    private final Action toSupportAction = new AbstractAction("To Support"){

        @Override
        public void actionPerformed(ActionEvent param1) {
            AddJarsWizardPage addJarsWizardPage = AddJarsWizardPage.this;
            addJarsWizardPage.moveSelected(addJarsWizardPage.inputList, AddJarsWizardPage.this.inputModel, AddJarsWizardPage.this.supportModel);
        }

        @Override
        public void setEnabled(boolean param1) {
            super.setEnabled(param1 & AddJarsWizardPage.this.initialized & AddJarsWizardPage.this.inputList.getSelectedIndex() >= 0);
        }
    };
    private final Action toInputAction = new AbstractAction("To Input"){

        @Override
        public void actionPerformed(ActionEvent param1) {
            AddJarsWizardPage addJarsWizardPage = AddJarsWizardPage.this;
            addJarsWizardPage.moveSelected(addJarsWizardPage.supportList, AddJarsWizardPage.this.supportModel, AddJarsWizardPage.this.inputModel);
        }

        @Override
        public void setEnabled(boolean param1) {
            super.setEnabled(param1 & AddJarsWizardPage.this.initialized & AddJarsWizardPage.this.supportList.getSelectedIndex() >= 0);
        }
    };

    public AddJarsWizardPage() {
        super("appAddJars", "Add Jars");
        this.inputList.setVisibleRowCount(1);
        this.supportList.setVisibleRowCount(1);
        JList<String> v1 = new JList<String>(this.missingModel);
        v1.setVisibleRowCount(1);
        this.setLayout(new GridBagLayout());
        this.add(new JLabel("Input:"), new GridBagConstraintsBuilder(0, 0).fillBoth().gridWidth(2).insetsEach(0, 8, 4, 8));
        this.add(new JScrollPane(this.inputList), new GridBagConstraintsBuilder(1, 0).fillHorizontal().gridHeight(3).insetBottomSides(8));
        this.add(new JButton(this.addInputAction), new GridBagConstraintsBuilder(1, 1).fillBoth().insetBottomRight(8).anchorNorth());
        this.add(new JButton(this.removeInputAction), new GridBagConstraintsBuilder(2, 1).fillBoth().insetBottomRight(8).anchorNorth());
        this.add(new JButton(this.toSupportAction), new GridBagConstraintsBuilder(3, 1).fillBoth().insetBottomRight(8).anchorNorth());
        this.add(new JLabel("Support jars:"), new GridBagConstraintsBuilder(4, 0).fillBoth().gridWidth(2).insetsEach(0, 8, 4, 8));
        this.add(new JScrollPane(this.supportList), new GridBagConstraintsBuilder(5, 0).fillHorizontal().gridHeight(4).insetBottomSides(8));
        this.add(new JButton(this.addSupportAction), new GridBagConstraintsBuilder(5, 1).fillBoth().insetBottomRight(8).anchorNorth());
        this.add(new JButton(this.addSystemAction), new GridBagConstraintsBuilder(6, 1).fillBoth().insetBottomRight(8).anchorNorth());
        this.add(new JButton(this.removeSupportAction), new GridBagConstraintsBuilder(7, 1).fillBoth().insetBottomRight(8).anchorNorth());
        this.add(new JButton(this.toInputAction), new GridBagConstraintsBuilder(8, 1).fillBoth().insetBottomRight(8).anchorNorth());
        this.add(new JLabel("Missing classes:"), new GridBagConstraintsBuilder(9, 0).fillBoth().gridWidth(2).insetsEach(0, 8, 4, 8));
        this.add(new JScrollPane(v1), new GridBagConstraintsBuilder(10, 0).fillHorizontal().expandBoth().insetBottomSides(8));
        this.inputList.addListSelectionListener(new ListSelectionListener(){

            @Override
            public void valueChanged(ListSelectionEvent param1) {
                AddJarsWizardPage.this.updateButtons();
            }
        });
        this.supportList.addListSelectionListener(new ListSelectionListener(){

            @Override
            public void valueChanged(ListSelectionEvent param1) {
                AddJarsWizardPage.this.updateButtons();
            }
        });
        this.updateButtons();
        this.supportModel.addListDataListener(new ListDataListener(){

            @Override
            public void intervalAdded(ListDataEvent param1) {
                AddJarsWizardPage addJarsWizardPage = AddJarsWizardPage.this;
                addJarsWizardPage.validateContents(addJarsWizardPage.supportList, null);
            }

            @Override
            public void intervalRemoved(ListDataEvent param1) {
                AddJarsWizardPage addJarsWizardPage = AddJarsWizardPage.this;
                addJarsWizardPage.validateContents(addJarsWizardPage.supportList, null);
            }

            @Override
            public void contentsChanged(ListDataEvent param1) {
                AddJarsWizardPage addJarsWizardPage = AddJarsWizardPage.this;
                addJarsWizardPage.validateContents(addJarsWizardPage.supportList, null);
            }
        });
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public WizardPanelNavResult allowNext(String param1, Map param2, Wizard param3) {
        try {
            this.setBusy(true);
            this.setInputList(new ArrayList<String>(this.inputModel));
            this.setSupportList(new ArrayList<String>(this.supportModel));
            return super.allowNext(param1, param2, param3);
        }
        finally {
            this.setBusy(false);
        }
    }

    public void renderingPage() {
        XmlDocument v1 = this.getAnalyzerInstance();
        this.inputModel.clear();
        this.supportModel.clear();
        if (this.getInputList() == null) {
            this.missingClasses.addAll(v1.getRoots());
            this.populateEntryPoints(v1, this.inputModel, this.supportModel);
        } else {
            this.inputModel.addAll((Collection)this.getInputList());
            this.supportModel.addAll((Collection)this.getSupportList());
        }
        this.updateMissingClasses();
        boolean v2 = v1.isNamespaceAware();
        if (v2 != this.initialized) {
            this.initialized = v2;
            this.updateButtons();
        }
        super.renderingPage();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private final void addSystemJars(ListModelAdapter param1) {
        boolean v2 = this.isAndroidSystemFlag();
        File v3 = this.getWorkingDirectoryFromStore();
        try {
            File[] v4 = this.collectInputFiles("Add System Jars", v2 ? DocumentFileType.WIZARD_SYSTEM_ANDROID_CONFIG : DocumentFileType.WIZARD_SYSTEM_JAVA_CONFIG, false);
            if (this.addFiles(param1, v4, true)) {
                this.updateMissingClasses();
            }
            return;
        }
        finally {
            this.setWorkingDirectory(v3);
        }
    }

    private final void addInputJars(String param1, ListModelAdapter param2) {
        this.addJars(param1, param2, DocumentFileType.DOX_SUB_E_O);
    }

    private final void addSupportJars(String param1, ListModelAdapter param2) {
        this.addJars(param1, param2, DocumentFileType.DOX_SUB_E_S);
    }

    private final void addJars(String param1, ListModelAdapter param2, DocumentFileType param3) {
        File[] v4 = this.collectInputFiles(param1, param3, false);
        if (this.addFiles(param2, v4, false)) {
            this.updateMissingClasses();
        }
    }

    private final boolean addFiles(ListModelAdapter param1, File[] param2, boolean param3) {
        boolean v4 = false;
        if (param2 != null) {
            for (File v7 : param2) {
                String v8 = v7.getName();
                if (param1.contains(v8)) continue;
                try {
                    XmlDocument v9 = this.getAnalyzerInstance();
                    JmodFileArchive v10 = new JmodFileArchive(v7, new ClassMemberRegistry());
                    if (param3) {
                        v10.markJmod();
                    }
                    AnalysisProgressDialog v11 = AnalysisProgressDialog.createDialog(this);
                    v11.startTask(v10);
                    param1.add(v8);
                    v9.appendChild(v8, v10);
                    v4 = true;
                }
                catch (IOException v9) {
                    v9.printStackTrace();
                }
            }
            this.updateButtons();
        }
        return v4;
    }

    private final void updateButtons() {
        XmlDocument v1 = this.getAnalyzerInstance();
        boolean v2 = v1 == null || !v1.isModified();
        this.addInputAction.setEnabled(v2);
        this.removeInputAction.setEnabled(v2);
        this.toSupportAction.setEnabled(v2);
        this.addSupportAction.setEnabled(true);
        this.removeSupportAction.setEnabled(true);
        this.toInputAction.setEnabled(v2);
    }

    private final void updateMissingClasses() {
        XmlDocument v1 = this.getAnalyzerInstance();
        TreeSet<String> v2 = new TreeSet<String>(v1.getChildNames());
        v2.removeAll(v1.getAttributeNames());
        for (String v4 : v1.getDeclaredNames()) {
            XmlDocument v5 = v1.getElementById(v4);
            if (v5 == null) continue;
            v2.removeAll(v5.getAttributeNames());
        }
        XmlDocument.setElements(v2);
        this.missingModel.clear();
        this.missingModel.addAll((Collection)v2);
    }

    public static String getDescription() {
        return "Add Jars";
    }

    public static String getStep() {
        return "appAddJars";
    }

    public String validateContents(Component param1, Object param2) {
        String v4;
        final List<NameValuePair> v3 = this.getAnalyzerInstance().getErrors();
        if (v3.size() > 0) {
            SwingUtilities.invokeLater(new Runnable(){

                public void run() {
                    for (NameValuePair v2 : v3) {
                        String v32 = v2.getName();
                        if (v32 == null) {
                            v32 = "Information";
                        }
                        String v4 = v2.getValue();
                        JOptionPane.showMessageDialog((Component)((Object)AddJarsWizardPage.this), v4, v32, 1);
                    }
                    AddJarsWizardPage.this.getAnalyzerInstance().reset();
                }
            });
        }
        if ((v4 = this.getAnalyzerInstance().getSystemId()) != null) {
            return "Analyzer Error: " + v4;
        }
        int v5 = this.inputModel.getSize();
        if (v5 == 0) {
            return "Input: No inputs found. Please verify your selection on the previous page.";
        }
        if (!this.missingClasses.isEmpty()) {
            v5 = this.supportModel.size();
            for (String v7 : this.missingClasses) {
                boolean v8 = false;
                for (int v9 = 0; v9 < v5; ++v9) {
                    if (!v7.equals(this.supportModel.get(v9))) continue;
                    v8 = true;
                    break;
                }
                if (v8) continue;
                return "Support jars: Please add the '" + v7 + "' used when compiling your project.";
            }
        }
        return null;
    }

    private final void moveSelected(JList param1, ListModelAdapter param2, ListModelAdapter param3) {
        int[] v4 = param1.getSelectedIndices();
        if (v4.length == 0) {
            return;
        }
        XmlDocument v5 = this.getAnalyzerInstance();
        for (int v6 = v4.length - 1; v6 >= 0; v6 += -1) {
            String v7 = (String)param2.get(v4[v6]);
            XmlDocument v8 = v5.getElementById(v7);
            File v9 = v8.getJarFile();
            if (v9 != null && (v8.isExpandEntities() || FileUtils.hasFileNameExtension(v9, ".jmod"))) continue;
            param2.remove(v4[v6]);
            param3.add(v7);
        }
        AddJarsWizardPage.selectRow(param1, param2, v4[v4.length - 1]);
        this.updateButtons();
    }

    private final void removeSelected(JList param1, ListModelAdapter param2) {
        int[] v3 = param1.getSelectedIndices();
        if (v3.length == 0) {
            return;
        }
        XmlDocument v4 = this.getAnalyzerInstance();
        for (int v5 = v3.length - 1; v5 >= 0; v5 += -1) {
            String v6 = (String)param2.get(v3[v5]);
            param2.remove(v3[v5]);
            v4.parseString(v6);
        }
        AddJarsWizardPage.selectRow(param1, param2, v3[v3.length - 1]);
        this.updateButtons();
        this.updateMissingClasses();
    }

    private static void selectRow(JList param0, ListModelAdapter param1, int param2) {
        if (param1.size() > 0) {
            int v3 = param2 < param1.size() - 1 ? param2 : param1.size() - 1;
            param0.setSelectedIndex(v3);
            param0.ensureIndexIsVisible(v3);
        }
    }

    public static ListModelAdapter accessInputModel(AddJarsWizardPage inst) {
        return inst.inputModel;
    }

    public static JList accessInputList(AddJarsWizardPage inst) {
        return inst.inputList;
    }

    public static ListModelAdapter accessSupportModel(AddJarsWizardPage inst) {
        return inst.supportModel;
    }

    public static JList accessSupportList(AddJarsWizardPage inst) {
        return inst.supportList;
    }

    public static boolean accessIsInitialized(AddJarsWizardPage inst) {
        return inst.initialized;
    }
}
