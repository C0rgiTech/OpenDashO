package com.preemptive.dasho;

import com.preemptive.dasho.AnalysisProgressDialog;
import com.preemptive.dasho.ArchiveType;
import com.preemptive.dasho.ClassMemberRegistry;
import com.preemptive.dasho.DocumentFileType;
import com.preemptive.dasho.FilterTextField;
import com.preemptive.dasho.GridBagConstraintsBuilder;
import com.preemptive.dasho.ProjectWizardPage;
import com.preemptive.dasho.ResourceBundleHelper;
import com.preemptive.dasho.WarArchive;
import com.preemptive.dasho.XmlDocument;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.UndeclaredThrowableException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import org.netbeans.spi.wizard.Wizard;
import org.netbeans.spi.wizard.WizardPanelNavResult;

public class RegexFieldEditor
extends FilterTextField {
    private final JTextField textField = new JTextField(32);
    private final AbstractAction commitAction = new AbstractAction(ResourceBundleHelper.getBuildDate()){

        @Override
        public void actionPerformed(ActionEvent param1) {
            String v3;
            String v2 = RegexFieldEditor.this.textField.getText();
            if (ProjectWizardPage.equalsPath(v2, v3 = RegexFieldEditor.this.resolveInputPath("Select Jar/War File", v2, DocumentFileType.DOX_SUB_E_K))) {
                RegexFieldEditor.this.textField.setText(v3);
            }
        }
    };

    public RegexFieldEditor() {
        super("selectWar", "Select Jar/War File");
        this.setLayout(new GridBagLayout());
        this.textField.setName("inputName");
        this.add(new JLabel("<html><p>Enter the Jar/War file name:</p></html>"), new GridBagConstraintsBuilder(0, 0).gridWidth(2).fillBoth());
        this.add(this.textField, new GridBagConstraintsBuilder(1, 0).fillBoth().expandX().insetsEach(0, 8, 8, 8));
        this.add(new JButton(this.commitAction), new GridBagConstraintsBuilder(1, 1).anchorSouth().insetsEach(0, 8, 8, 0));
        int v1 = Math.max(2, 8);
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
            return "Please enter the Jar/War file name";
        }
        File v4 = new File(v3);
        if (!v4.exists()) {
            return "The Jar/War file does not exist";
        }
        if (v4.isDirectory()) {
            return "Cannot process a directory";
        }
        if (!v4.canRead()) {
            return "The War file exists but cannot be read";
        }
        return super.validateContents(param1, param2);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public WizardPanelNavResult allowNext(String param1, Map param2, Wizard param3) {
        this.enableAndroidSystemFlag();
        try {
            this.setBusy(true);
            this.setAnalyzerInstance(null);
            AnalysisProgressDialog v4 = AnalysisProgressDialog.createDialog(this);
            File v5 = new File(this.getInputName());
            WarArchive v6 = new WarArchive(v5, new ClassMemberRegistry(), false);
            v4.startTask(v6);
            this.setAnalyzerInstance(v6);
            this.setSelectedJars(this.getXmlDocuments());
            WarArchive v7 = v6;
            if (!v7.isSpringBoot()) {
                if (ArchiveType.create(v5).equals((Object)ArchiveType.JAR)) {
                    this.setProblem("<html><p style='color:red;'>Error: The input is not a valid Spring Boot Jar</p></html>");
                }
                if (ArchiveType.create(v5).equals((Object)ArchiveType.WAR) && !v7.hasWebInfClasses()) {
                    this.setProblem("<html><p style='color:red;'>Error: The input is not a valid War</p></html>");
                }
            }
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

    public final List<XmlDocument> getXmlDocuments() {
        WarArchive v1 = (WarArchive)this.getAnalyzerInstance();
        ArrayList<XmlDocument> v2 = new ArrayList<XmlDocument>();
        v2.add(v1.getArchive());
        return v2;
    }

    public static String getDescription() {
        return "Select Jar/War File";
    }

    public static String getStep() {
        return "selectWar";
    }
}

