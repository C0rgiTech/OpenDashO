package com.preemptive.dasho;

import com.preemptive.dasho.GridBagConstraintsBuilder;
import com.preemptive.dasho.ProjectPathModel;
import com.preemptive.dasho.ProjectWizardPage;
import java.awt.GridBagLayout;
import java.io.File;
import java.util.Locale;
import java.util.Map;
import javax.swing.JLabel;
import org.netbeans.spi.wizard.Wizard;
import org.netbeans.spi.wizard.WizardPanelNavResult;

public class ApkSummaryPage
extends ProjectWizardPage {
    public ApkSummaryPage() {
        super("apkSummary", "Summary");
    }

    public static String getDescription() {
        return "Summary";
    }

    public static String getStep() {
        return "apkSummary";
    }

    public void renderingPage() {
        this.removeAll();
        this.setLayout(new GridBagLayout());
        String v1 = this.getInputName();
        boolean v2 = v1 != null && v1.toLowerCase(Locale.ROOT).endsWith(".aab");
        String v3 = v2 ? "<html><p>Your project will be created. Please go to Output->Signing to setup the information necessary to sign your AAB.</p></html>" : "<html><p>Your project will be created. Please go to Output->Signing to setup the information necessary to sign your APK. You should also configure, or verify, the Android Build Tools directory and turn on zipalign, on the Output->APK page.</p></html>";
        this.add(new JLabel(v3), new GridBagConstraintsBuilder(0, 0).fillBoth().gridHeight(2).insetsAll(8));
        this.add(new JLabel("<html><p>To continue, click Finish.</p><html>"), new GridBagConstraintsBuilder(2, 0).fillBoth().anchorNorthWest().expandBoth().insetsSymmetric(0, 8));
        super.renderingPage();
    }

    public WizardPanelNavResult allowFinish(String param1, Map param2, Wizard param3) {
        ProjectPathModel v4 = (ProjectPathModel)ProjectWizardPage.getAnalyzerInstanceFromMap(param2);
        File v5 = v4.getJarFile().getParentFile();
        String v6 = ProjectWizardPage.getAndroidDoxFile(param2);
        File v7 = new File(v5, v6);
        return this.storeAndFinish(param1, param2, param3, v7.exists(), v7.getName(), false);
    }
}

