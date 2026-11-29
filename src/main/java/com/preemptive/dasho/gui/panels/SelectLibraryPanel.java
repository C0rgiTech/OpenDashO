package com.preemptive.dasho.gui.panels;

import com.preemptive.dasho.bytecode.analysis.ClassMemberRegistry;
import com.preemptive.dasho.support.io.DocumentFileType;
import com.preemptive.dasho.gui.controls.FilterTextField;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.support.io.JmodFileArchive;
import com.preemptive.dasho.support.io.OutputFileCollector;
import com.preemptive.dasho.gui.wizard.ProjectWizardPage;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.project.xml.XmlDocument;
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

public class SelectLibraryPanel
extends ProjectWizardPage {
    private final JTextField pathField = new JTextField(32);
    private final AbstractAction browseAction = new AbstractAction(ResourceBundleHelper.getBuildDate()){

        @Override
        public void actionPerformed(ActionEvent param1) {
            String v3;
            String v2 = SelectLibraryPanel.this.pathField.getText();
            if (ProjectWizardPage.equalsPath(v2, v3 = SelectLibraryPanel.this.resolveInputPath("Select Library", v2, DocumentFileType.DOX_SUB_E_ALT))) {
                SelectLibraryPanel.this.pathField.setText(v3);
            }
        }
    };

    public SelectLibraryPanel() {
        super("selectLib", "Select Library");
        this.setLayout(new GridBagLayout());
        this.pathField.setName("inputName");
        this.add(new JLabel("<html><p>Enter the location of your library:</p></html>"), new GridBagConstraintsBuilder(0, 0).gridWidth(2).fillBoth());
        this.add(this.pathField, new GridBagConstraintsBuilder(1, 0).fillBoth().expandX().insetsEach(0, 8, 8, 8));
        this.add(new JButton(this.browseAction), new GridBagConstraintsBuilder(1, 1).anchorSouth().insetsEach(0, 8, 8, 0));
        int v1 = Math.max(2, 8);
        this.add(new JLabel(), new GridBagConstraintsBuilder(v1, 0).gridWidth(2).expandBoth().anchorNorthEast());
    }

    public void renderingPage() {
        this.pathField.setText(this.getInputName());
        super.renderingPage();
    }

    @Override
    public String validateContents(Component param1, Object param2) {
        String v3 = this.pathField.getText();
        if (v3.length() == 0) {
            return "Please enter the library location";
        }
        File v4 = new File(v3);
        if (!v4.exists()) {
            return "The library location does not exist";
        }
        if (!v4.canRead()) {
            return "The library location exists but cannot be read";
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
            final File v5 = new File(this.getInputName());
            XmlDocument v6 = v5.isDirectory()
                    ? new OutputFileCollector(v5, new ClassMemberRegistry())
                    : new JmodFileArchive(v5, new ClassMemberRegistry());
            v6.setValidating(true);
            v4.startTask(v6);
            this.setAnalyzerInstance(v6);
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
        return "Select Library";
    }

    public static String getStep() {
        return "selectLib";
    }
}
