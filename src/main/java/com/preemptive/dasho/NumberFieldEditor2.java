package com.preemptive.dasho;

import com.preemptive.dasho.AnalysisProgressDialog;
import com.preemptive.dasho.ClassMemberRegistry;
import com.preemptive.dasho.DocumentFileType;
import com.preemptive.dasho.FilterTextField;
import com.preemptive.dasho.GridBagConstraintsBuilder;
import com.preemptive.dasho.ManifestProcessingTask;
import com.preemptive.dasho.ProjectWizardPage;
import com.preemptive.dasho.ResourceBundleHelper;
import com.preemptive.dasho.XmlDocument;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.UndeclaredThrowableException;
import java.util.Map;
import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import org.netbeans.spi.wizard.Wizard;
import org.netbeans.spi.wizard.WizardPanelNavResult;

public class NumberFieldEditor2
extends FilterTextField {
    private final JTextField textField = new JTextField(32);
    private final AbstractAction commitAction = new AbstractAction(ResourceBundleHelper.getBuildDate()){

        @Override
        public void actionPerformed(ActionEvent param1) {
            String v3;
            String v2 = NumberFieldEditor2.this.textField.getText();
            if (ProjectWizardPage.equalsPath(v2, v3 = NumberFieldEditor2.this.resolveOutputPath("Select Application Jar", v2, DocumentFileType.DOX_SUB_E))) {
                NumberFieldEditor2.this.textField.setText(v3);
            }
        }
    };

    public NumberFieldEditor2() {
        super("selectAppJar", "Select Application Jar");
        this.setLayout(new GridBagLayout());
        this.textField.setName("inputName");
        this.add(new JLabel("<html><p>Enter your application jar:</p></html>"), new GridBagConstraintsBuilder(0, 0).gridWidth(2).fillBoth());
        this.add(this.textField, new GridBagConstraintsBuilder(1, 0).fillBoth().expandX().insetsEach(0, 8, 8, 8));
        this.add(new JButton(this.commitAction), new GridBagConstraintsBuilder(1, 1).anchorSouth().insetsEach(0, 8, 8, 0));
        int v1 = this.getColumnWidth(2, 8);
        this.add(new JLabel(), new GridBagConstraintsBuilder(v1, 0).gridWidth(2).expandBoth().anchorNorthEast());
    }

    public void renderingPage() {
        this.textField.setText(this.getInputName());
        super.renderingPage();
    }

    @Override
    public String validateContents(Component param1, Object param2) {
        String v3 = this.textField.getText();
        if (v3.length() == 0) {
            return "Please enter a jar name";
        }
        File v4 = new File(v3);
        if (!v4.exists()) {
            return "Jar does not exist";
        }
        if (v4.isDirectory()) {
            return "Cannot process a directory";
        }
        if (!v4.canRead()) {
            return "Jar exists but cannot be read";
        }
        return super.validateContents(param1, param2);
    }

    private final ManifestProcessingTask setManifestTask(ManifestProcessingTask param1) {
        AnalysisProgressDialog v2 = AnalysisProgressDialog.createDialog(this);
        v2.startTask(param1);
        return param1;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public WizardPanelNavResult allowNext(String param1, Map param2, Wizard param3) {
        this.enableAndroidSystemFlag();
        try {
            this.setBusy(true);
            this.setManifestTask(null);
            ManifestProcessingTask v4 = this.setManifestTask(new ManifestProcessingTask(new File(this.getInputName()), new ClassMemberRegistry()));
            this.setManifestTask(v4);
        }
        catch (UndeclaredThrowableException v4) {
            this.reportError(v4.getCause());
        }
        catch (IOException v4) {
            this.reportError(v4);
        }
        finally {
            this.setBusy(false);
        }
        return this.getAnalyzerInstance() == null ? WizardPanelNavResult.REMAIN_ON_PAGE : super.allowNext(param1, param2, param3);
    }

    public static String getDescription() {
        return "Select Application Jar";
    }

    public static String getStep() {
        return "selectAppJar";
    }
}

