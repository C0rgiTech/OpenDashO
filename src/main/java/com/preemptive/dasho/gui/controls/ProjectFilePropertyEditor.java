package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.project.model.Project;

import com.preemptive.dasho.support.io.DocumentFileType;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.gui.wizard.ProjectWizardPage;
import com.preemptive.dasho.project.xml.XmlDocument;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.io.File;
import java.util.Map;
import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import org.netbeans.spi.wizard.Wizard;
import org.netbeans.spi.wizard.WizardPanelNavResult;

public class ProjectFilePropertyEditor
extends ProjectWizardPage {
    private final JTextField textField = new JTextField(32);
    private final AbstractAction browseAction = new AbstractAction(ResourceBundleHelper.getBuildDate()){

        @Override
        public void actionPerformed(ActionEvent param1) {
            String v3;
            String v2 = ProjectFilePropertyEditor.this.textField.getText();
            if (ProjectWizardPage.equalsPath(v2, v3 = ProjectFilePropertyEditor.this.resolveInputPath("Select Project File", v2, DocumentFileType.DOX_SUB_E_X2))) {
                ProjectFilePropertyEditor.this.textField.setText(v3);
            }
        }
    };

    public ProjectFilePropertyEditor() {
        super("selectProjectFile", "Select Project File");
        this.setLayout(new GridBagLayout());
        this.textField.setName("projectFileName");
        this.add(new JLabel("<html><p>Enter the DashO project file to be created:</p></html>"), new GridBagConstraintsBuilder(0, 0).gridWidth(2).fillBoth());
        this.add(this.textField, new GridBagConstraintsBuilder(1, 0).fillBoth().expandX().insetsAll(8));
        this.add(new JButton(this.browseAction), new GridBagConstraintsBuilder(1, 1).anchorSouth().insetVerticalRight(8));
        this.add(new JLabel(), new GridBagConstraintsBuilder(2, 0).gridWidth(2).expandBoth().anchorNorthEast());
    }

    public void renderingPage() {
        String v1 = this.getProjectFileName();
        if (v1 == null || v1.length() == 0) {
            XmlDocument v2 = this.getAnalyzerInstance();
            File v3 = v2.getJarFile();
            v1 = v3 == null ? new File(this.getWorkingDirectoryFromStore(), "project.dox").getPath() : new File(v3.getParentFile(), FileUtils.stripExtensionPath(v3.getName()) + ".dox").getPath();
        }
        this.textField.setText(v1);
        super.renderingPage();
    }

    public String validateContents(Component param1, Object param2) {
        String v3 = this.textField.getText();
        if (v3.length() == 0) {
            return "Please enter a project file name";
        }
        File v4 = new File(v3);
        if (v4.exists()) {
            if (v4.isDirectory()) {
                return "Cannot specify a directory";
            }
            if (!v4.canRead() || !v4.canWrite()) {
                return "The existing project cannot be read or updated";
            }
        }
        return super.validateContents(param1, param2);
    }

    public WizardPanelNavResult allowFinish(String param1, Map param2, Wizard param3) {
        File v4 = new File(this.getProjectFileName());
        return this.storeAndFinish(param1, param2, param3, v4.exists(), v4.getName(), false);
    }

    public static String getDescription() {
        return "Select Project File";
    }

    public static String getStep() {
        return "selectProjectFile";
    }

    public static JTextField access$getTextField(ProjectFilePropertyEditor inst) {
        return inst.textField;
    }
}
