package com.preemptive.dasho.gui.panels;

import com.preemptive.dasho.support.io.DocumentFileType;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.project.rules.LibraryPathResolver;
import com.preemptive.dasho.gui.controls.ListModelAdapter;
import com.preemptive.dasho.gui.wizard.ProjectWizardPage;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import org.netbeans.spi.wizard.Wizard;
import org.netbeans.spi.wizard.WizardPanelNavResult;

public class FileListPanel
extends ProjectWizardPage {
    private final ListModelAdapter<String> listModel = new ListModelAdapter();
    private final JList<String> list = new JList<String>(this.listModel);
    private final Action addAction = new AbstractAction("Add\u2026"){

        @Override
        public void actionPerformed(ActionEvent param1) {
            FileListPanel.this.addEntry("Add Input Jars", FileListPanel.this.listModel);
        }
    };
    private final Action removeAction = new AbstractAction("Remove"){

        @Override
        public void actionPerformed(ActionEvent param1) {
            FileListPanel fileListPanel = FileListPanel.this;
            fileListPanel.setModel(fileListPanel.list, FileListPanel.this.listModel);
        }
    };
    private boolean updating = true;

    public FileListPanel() {
        super("warAddWebJars", "Add J2EE and Support Jars");
        this.list.setVisibleRowCount(1);
        this.setLayout(new GridBagLayout());
        this.add(new JLabel("Support Jars:"), new GridBagConstraintsBuilder(0, 0).fillBoth().gridWidth(2).insetsEach(0, 8, 4, 8));
        this.add(new JScrollPane(this.list), new GridBagConstraintsBuilder(1, 0).fillHorizontal().expandBoth().gridHeight(2).insetBottomSides(8));
        this.add(new JButton(this.addAction), new GridBagConstraintsBuilder(1, 1).fillBoth().insetBottomRight(8).anchorNorth());
        this.add(new JButton(this.removeAction), new GridBagConstraintsBuilder(2, 1).fillBoth().insetBottomRight(8).anchorNorth());
        this.list.addListSelectionListener(new ListSelectionListener(){

            @Override
            public void valueChanged(ListSelectionEvent param1) {
                FileListPanel.this.updateFiles();
            }
        });
        this.updateFiles();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public WizardPanelNavResult allowNext(String param1, Map param2, Wizard param3) {
        try {
            this.setBusy(true);
            this.setInputList(new ArrayList<String>(this.listModel));
            return super.allowNext(param1, param2, param3);
        }
        finally {
            this.setBusy(false);
        }
    }

    public void renderingPage() {
        if (this.updating) {
            LibraryPathResolver v1 = new LibraryPathResolver();
            v1.addPattern("j2ee[.]jar");
            v1.addPattern("javax[.]servlet(_.*)?[.]jar");
            v1.addPattern("jakarta[.]servlet(_.*)?[.]jar");
            v1.addPattern("servlet-api[.]jar");
            v1.addPattern("servlet[.]jar");
            v1.addPattern("javax[.]servlet[.]jsp(_.*)?[.]jar");
            v1.addPattern("jakarta[.]servlet[.]jsp(_.*)?[.]jar");
            v1.addPattern("jsp-api[.]jar");
            v1.containsPattern("java.home", "lib");
            v1.isLibraryPath("java.class.path");
            v1.isLibraryPath("java.library.path");
            v1.isLibraryPath("java.ext.dirs");
            v1.containsPattern("JDK_HOME", "lib");
            v1.containsPattern("JRE_HOME", "lib");
            File v2 = v1.addSearchRoot("J2EE_HOME");
            if (v2 == null) {
                v1.isSearchRoot("C:/Sun/SDK/lib");
            } else {
                v1.matchesChild(v2, "lib");
            }
            File v3 = v1.resolveChild(v1.addSearchRoot("ECLIPSE_HOME"), "plugins");
            if (v3 == null) {
                v3 = v1.resolveChild(v1.resolveChild(v1.addSearchRoot("PROGRAMFILES"), "eclipse"), "plugins");
            }
            if (v3 != null) {
                v1.isLibraryDirectory(v3);
                v1.matchesChild(v3, "org[.]eclipse[.]tomcat_.*");
            }
            v1.isLibraryDirectory(v1.resolveChild(v1.addSearchRoot("JBOSS_HOME"), "server/default/lib"));
            v1.containsPattern("CATALINA_HOME", "lib");
            v1.containsPattern("TOMCAT_HOME", "lib");
            v1.isLibraryPath("PATH");
            this.listModel.clear();
            this.listModel.addAll((Collection)v1.getSearchRoots());
            this.updating = false;
        }
        super.renderingPage();
    }

    private final void addEntry(String param1, ListModelAdapter param2) {
        File[] v3 = this.collectInputFiles(param1, DocumentFileType.DOX_SUB_E_S, false);
        if (this.addFiles(param2, v3)) {
            this.updateFiles();
        }
    }

    private final boolean addFiles(ListModelAdapter param1, File[] param2) {
        boolean v3 = false;
        if (param2 != null) {
            for (File v6 : param2) {
                String v7 = v6.getAbsolutePath();
                if (param1.contains(v7)) continue;
                param1.add(v7);
                v3 = true;
            }
            this.updateFiles();
        }
        return v3;
    }

    private final void updateFiles() {
        this.addAction.setEnabled(true);
        this.removeAction.setEnabled(true);
    }

    public static String getDescription() {
        return "Add J2EE and Support Jars";
    }

    public static String getStep() {
        return "warAddWebJars";
    }

    private final void setModel(JList param1, ListModelAdapter param2) {
        int[] v3 = param1.getSelectedIndices();
        if (v3.length != 0) {
            for (int v4 = v3.length - 1; v4 >= 0; v4 += -1) {
                param2.remove(v3[v4]);
            }
            FileListPanel.selectEntry(param1, param2, v3[v3.length - 1]);
            this.updateFiles();
        }
    }

    private static void selectEntry(JList param0, ListModelAdapter param1, int param2) {
        if (param1.size() > 0) {
            int v3 = param2 < param1.size() - 1 ? param2 : param1.size() - 1;
            param0.setSelectedIndex(v3);
            param0.ensureIndexIsVisible(v3);
        }
    }
}
