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
import java.lang.reflect.UndeclaredThrowableException;
import java.util.Map;
import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import org.netbeans.spi.wizard.Wizard;
import org.netbeans.spi.wizard.WizardPanelNavResult;

public class LabeledFieldEditor
extends ProjectWizardPage {
    private final JTextField textField = new JTextField(32);
    private final JLabel captionLabel;
    private final AbstractAction commitAction = new AbstractAction(ResourceBundleHelper.getBuildDate()){

        @Override
        public void actionPerformed(ActionEvent param1) {
            String v3;
            String v2 = LabeledFieldEditor.this.textField.getText();
            if (ProjectWizardPage.equalsPath(v2, v3 = LabeledFieldEditor.this.resolveInputPath("Select Android Artifact(APK/AAB)", v2, DocumentFileType.DOX_SUB_E_D))) {
                LabeledFieldEditor.this.textField.setText(v3);
            }
        }
    };

    public LabeledFieldEditor() {
        super("selectAndroidDir", "Select Android Artifact(APK/AAB)");
        this.setLayout(new GridBagLayout());
        this.textField.setName("inputName");
        this.captionLabel = new JLabel("<html><p>Select the APK/AAB:</p></html>");
        this.add(this.captionLabel, new GridBagConstraintsBuilder(0, 0).gridWidth(4).fillBoth().insetsAll(8));
        this.add(this.textField, new GridBagConstraintsBuilder(1, 0).fillBoth().gridWidth(3).expandX().insetHorizontal(8));
        this.add(new JButton(this.commitAction), new GridBagConstraintsBuilder(1, 3).anchorSouth().insetRight(8));
        this.add(new JLabel(), new GridBagConstraintsBuilder(2, 0).gridWidth(4).expandBoth().anchorNorthEast());
    }

    public void renderingPage() {
        this.textField.setText(this.getInputName());
        super.renderingPage();
    }

    public String validateContents(Component param1, Object param2) {
        String v3 = this.textField.getText();
        if (v3.isEmpty()) {
            return "Please choose the APK/AAB file";
        }
        File v4 = new File(v3);
        if (!v4.exists()) {
            return "The file does not exist.";
        }
        if (!v4.canRead()) {
            return "File cannot be read";
        }
        if (!FileUtils.isClassFile(v4)) {
            return "Please choose a valid APK file.";
        }
        return super.validateContents(param1, param2);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public WizardPanelNavResult allowNext(String param1, Map param2, Wizard param3) {
        this.disableAndroidSystemFlag();
        try {
            this.setBusy(true);
            this.setAnalyzerInstance(null);
        }
        catch (UndeclaredThrowableException v4) {
            this.reportError(v4.getCause());
        }
        finally {
            this.setBusy(false);
        }
        return super.allowNext(param1, param2, param3);
    }

    public static String getDescription() {
        return "Select Android Artifact(APK/AAB)";
    }

    public static String getStep() {
        return "selectAndroidDir";
    }
}

