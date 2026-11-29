package com.preemptive.dasho.gui.wizard;

import com.preemptive.dasho.gui.panels.AnalysisProgressDialog;
import com.preemptive.dasho.android.AndroidSdkLocator;
import com.preemptive.dasho.bytecode.analysis.ClassMemberRegistry;
import com.preemptive.dasho.support.io.DocumentFileType;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.project.rules.ProjectPathModel;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.project.xml.XmlDocument;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.io.File;
import java.lang.reflect.UndeclaredThrowableException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.AbstractAction;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import org.netbeans.spi.wizard.Wizard;
import org.netbeans.spi.wizard.WizardPanelNavResult;

public class SelectAndroidSdkWizard
extends ProjectWizardPage {
    private final JTextField sdkHomeField = new JTextField(32);
    private final JComboBox<String> sdkVersionCombo = new JComboBox();
    private JLabel statusLabel;
    private String sdkHomeName;
    private File sdkHome;

    public SelectAndroidSdkWizard() {
        super("selectAndroidSDK", "Select Android SDK");
        AbstractAction v1 = new AbstractAction(ResourceBundleHelper.getBuildDate()){

            @Override
            public void actionPerformed(ActionEvent param1) {
                String v3;
                String v2 = SelectAndroidSdkWizard.this.sdkHomeField.getText();
                if (ProjectWizardPage.equalsPath(v2, v3 = SelectAndroidSdkWizard.this.resolveInputPath("Select Android SDK Home", v2, DocumentFileType.ANDROID_MANIFEST))) {
                    SelectAndroidSdkWizard.this.sdkHomeField.setText(v3);
                }
            }
        };
        this.setLayout(new GridBagLayout());
        JLabel v2 = new JLabel("<html><p>Specify the Android SDK Home:</p></html>");
        this.add(v2, new GridBagConstraintsBuilder(0, 0).gridWidth(4).fillBoth().insetsAll(8));
        this.add(this.sdkHomeField, new GridBagConstraintsBuilder(1, 0).fillBoth().gridWidth(3).expandX().insetHorizontal(8));
        this.add(new JButton(v1), new GridBagConstraintsBuilder(1, 3).anchorSouth().insetRight(8));
        JLabel v3 = new JLabel("<html><p>Choose the SDK version:</p></html>");
        this.add(v3, new GridBagConstraintsBuilder(2, 0).gridWidth(4).fillBoth().insetsAll(8));
        this.add(this.sdkVersionCombo, new GridBagConstraintsBuilder(3, 0).fillBoth().gridWidth(3).expandX().insetHorizontal(8));
        this.statusLabel = new JLabel();
        this.add(this.statusLabel, new GridBagConstraintsBuilder(4, 0).gridWidth(4).expandBoth().anchorNorthEast());
    }

    public void renderingPage() {
        File v1 = AndroidSdkLocator.findSdkHome();
        if (v1 != null && this.sdkHomeField.getText().isEmpty()) {
            this.sdkHomeField.setText(v1.getAbsolutePath());
        }
        super.renderingPage();
    }

    public String validateContents(Component param1, Object param2) {
        String v3 = this.sdkHomeField.getText().trim();
        File v4 = null;
        if (!(v3.isEmpty() || (v4 = new File(v3)).exists() && v4.isDirectory())) {
            return "Please enter a directory name for the Android SDK Home";
        }
        if (!AndroidSdkLocator.isSdkHome(v4)) {
            return "Please enter a valid Android SDK Home";
        }
        if (this.sdkVersionCombo != param1) {
            this.setSdkHome(v4, this.sdkHomeName);
        }
        if (this.sdkVersionCombo.getSelectedItem() == null) {
            return "Please select a SDK version";
        }
        return super.validateContents(param1, param2);
    }

    private final File getSdkHome() {
        String v1 = this.sdkHomeField.getText();
        return v1.isEmpty() ? null : new File(v1);
    }

    private final void setSdkHome(File param1, String param2) {
        if (!AndroidSdkLocator.isSdkHome(param1)) {
            this.sdkVersionCombo.setEnabled(false);
            this.sdkVersionCombo.setModel(new DefaultComboBoxModel());
            return;
        }
        this.sdkVersionCombo.setEnabled(true);
        if (this.sdkHome == null || !this.sdkHome.equals(param1)) {
            this.sdkHome = param1;
            List<String> v3 = AndroidSdkLocator.listPlatforms(param1);
            this.sdkVersionCombo.setModel(new DefaultComboBoxModel<String>(v3.toArray(new String[v3.size()])));
            if (param2 != null) {
                this.sdkVersionCombo.setSelectedItem(param2);
            }
        }
    }

    private final XmlDocument validateAgainstApk(XmlDocument param1) {
        AnalysisProgressDialog v2 = AnalysisProgressDialog.createDialog(this);
        v2.startTask(param1);
        return param1;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public WizardPanelNavResult allowNext(String param1, Map param2, Wizard param3) {
        try {
            this.setBusy(true);
            this.setAnalyzerInstance(null);
            ProjectPathModel v4 = (ProjectPathModel)this.validateAgainstApk(new ProjectPathModel(new File(this.getInputName()), this.getSdkHome(), this.getSelectedSdkVersion(), new ClassMemberRegistry()));
            ArrayList v5 = new ArrayList();
            ArrayList v6 = new ArrayList();
            this.populateEntryPoints(v4, v5, v6);
            if (v5.isEmpty()) {
                this.setProblem("Error analyzing APK. Cancel wizard and check console for details.");
                WizardPanelNavResult v7 = WizardPanelNavResult.REMAIN_ON_PAGE;
                return v7;
            }
            this.setAnalyzerInstance(v4);
            this.setInputList(v5);
            this.setSupportList(v6);
        }
        catch (UndeclaredThrowableException v4) {
            this.reportError(v4.getCause());
        }
        finally {
            this.setBusy(false);
        }
        return this.getAnalyzerInstance() == null ? WizardPanelNavResult.REMAIN_ON_PAGE : super.allowNext(param1, param2, param3);
    }

    public static String getDescription() {
        return "Select Android SDK";
    }

    public static String getStep() {
        return "selectAndroidSDK";
    }

    private final String getSelectedSdkVersion() {
        return (String)this.sdkVersionCombo.getSelectedItem();
    }
}
