package com.preemptive.dasho;

import com.preemptive.dasho.DocumentFileType;
import com.preemptive.dasho.FileUtils;
import com.preemptive.dasho.GridBagConstraintsBuilder;
import com.preemptive.dasho.ProjectWizardPage;
import com.preemptive.dasho.ResourceBundleHelper;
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

public class OutputDirectoryPropertyEditor
extends ProjectWizardPage {
    private final JTextField textField = new JTextField(32);
    private final AbstractAction browseAction = new AbstractAction(ResourceBundleHelper.getBuildDate()){

        @Override
        public void actionPerformed(ActionEvent param1) {
            String v3;
            String v2 = OutputDirectoryPropertyEditor.this.textField.getText();
            if (ProjectWizardPage.equalsPath(v2, v3 = OutputDirectoryPropertyEditor.this.resolveOutputPath("Select Output Directory", v2, DocumentFileType.DOX_SUB_E_J))) {
                OutputDirectoryPropertyEditor.this.textField.setText(v3);
            }
        }
    };

    public OutputDirectoryPropertyEditor() {
        super("selectOutDir", "Select Output Directory");
        this.setLayout(new GridBagLayout());
        this.textField.setName("outDirName");
        this.add(new JLabel("<html><p>Enter the directory where the DashO project files will be created:</p></html>"), new GridBagConstraintsBuilder(0, 0).gridWidth(2).fillBoth());
        this.add(this.textField, new GridBagConstraintsBuilder(1, 0).fillBoth().expandX().insetsAll(8));
        this.add(new JButton(this.browseAction), new GridBagConstraintsBuilder(1, 1).anchorSouth().insetVerticalRight(8));
        this.add(new JLabel(), new GridBagConstraintsBuilder(2, 0).gridWidth(2).expandBoth().anchorNorthEast());
    }

    public void renderingPage() {
        String v1 = this.getInputName();
        if (v1 != null && v1.length() != 0) {
            this.textField.setText(new File(new File(v1).getParentFile(), "dasho").getPath());
        }
        super.renderingPage();
    }

    public String validateContents(Component param1, Object param2) {
        String v3 = this.textField.getText();
        if (v3.length() == 0) {
            return "Please enter a directory name";
        }
        File v4 = new File(v3);
        if (v4.exists()) {
            if (!v4.isDirectory()) {
                return "Entry is not a directory";
            }
            if (!v4.canRead() || !v4.canWrite()) {
                return "The directory cannot be read or written";
            }
        }
        return super.validateContents(param1, param2);
    }

    public WizardPanelNavResult allowFinish(String param1, Map param2, Wizard param3) {
        String v4 = ProjectWizardPage.getInputNameFromMap(param2);
        String v5 = new File(v4).getName();
        File v6 = new File(ProjectWizardPage.getOutDirName(param2));
        v6 = v6.getAbsoluteFile();
        v5 = FileUtils.stripExtensionPath(v5);
        File v7 = new File(v6, v5 + ".dox");
        File v8 = new File(v6, "obfuscate.xml");
        boolean v9 = v8.exists() || v7.exists();
        return this.storeAndFinish(param1, param2, param3, v9, v6.getAbsolutePath(), true);
    }

    public static String getDescription() {
        return "Select Output Directory";
    }

    public static String getStep() {
        return "selectOutDir";
    }

    public static JTextField access$getTextField(OutputDirectoryPropertyEditor inst) {
        return inst.textField;
    }
}
