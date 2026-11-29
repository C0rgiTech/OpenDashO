package com.preemptive.dasho;

import com.preemptive.dasho.DashoInstallation;
import com.preemptive.dasho.GradleProjectFiles;
import com.preemptive.dasho.GridBagConstraintsBuilder;
import com.preemptive.dasho.LibraryRulesWizardPage;
import com.preemptive.dasho.LinkTextPane;
import com.preemptive.dasho.ProjectWizardPage;
import java.awt.GridBagLayout;
import java.io.File;
import java.util.ArrayList;
import java.util.Map;
import javax.swing.JLabel;
import org.netbeans.spi.wizard.Wizard;
import org.netbeans.spi.wizard.WizardPanelNavResult;

public class MigrationSummaryPage
extends LibraryRulesWizardPage {
    public MigrationSummaryPage() {
        super("dgpMigrationSummary", "Summary");
    }

    public static String getDescription() {
        return "Summary";
    }

    public static String getStep() {
        return "dgpMigrationSummary";
    }

    public void renderingPage() {
        boolean v9;
        this.removeAll();
        this.setLayout(new GridBagLayout());
        String v2 = ProjectWizardPage.getInputNameFromMap(this.getWizardDataMap());
        File v3 = new File(v2);
        String v4 = "";
        ArrayList<String> v5 = new ArrayList<String>();
        File v6 = v3.getParentFile();
        File v7 = v6.getParentFile();
        File v8 = GradleProjectFiles.findBuildFile(v7);
        boolean bl = v9 = v8 != null;
        if (v9) {
            v4 = v6.getName() + File.separatorChar;
        }
        String v10 = v4 + v3.getName();
        v5.add(v10);
        if (v9) {
            v5.add("build.gradle");
        }
        v5.add(v4 + "build.gradle");
        if (new File(v6, "dasho.gradle").exists()) {
            v5.add(v4 + "dasho.gradle");
        }
        v5.add((v9 ? "" : v4) + "gradle.properties");
        boolean v11 = false;
        if (new File(v6, ".gitignore").exists()) {
            v11 = true;
            v5.add(v4 + ".gitignore");
        } else if (v9 && new File(v7, ".gitignore").exists()) {
            v11 = true;
            v5.add(".gitignore");
        }
        StringBuilder v12 = new StringBuilder("<html><p>The wizard will backup and then alter ");
        for (int v13 = 0; v13 < v5.size(); ++v13) {
            if (v13 > 0) {
                v12.append(", ");
            }
            if (v13 == v5.size() - 1) {
                v12.append("and ");
            }
            v12.append("<tt>").append((String)v5.get(v13)).append("</tt>");
        }
        v12.append(".</p></html>");
        this.add(new JLabel(v12.toString()), new GridBagConstraintsBuilder(0, 0).fillBoth().insetsAll(8));
        LinkTextPane v13 = new LinkTextPane("ignored");
        File v14 = new File(DashoInstallation.getInstance().getHomeDirectory(), "docs/install_upgrade.html");
        v13.setText("The wizard will also open <tt>" + v10 + "</tt> in a text editor so you can migrate or remove your DashO settings as needed. See <a href=\"" + v14.toURI() + "\"><i>Upgrading</i> in the User Guide</a> for more information about the migration process.");
        this.add(v13, new GridBagConstraintsBuilder(1, 0).fillBoth().insetsAll(8));
        int v1 = this.addRows(2, v6);
        this.add(new JLabel("<html><p>Note that <i>DashO Gradle Plugin for Android</i> <b>only supports</b> Android Gradle Plugin versions 3.2.0 and above. We recommend using version 3.4.0 or above.</p></html>"), new GridBagConstraintsBuilder(v1++, 0).fillBoth().insetsAll(8));
        if (!v11) {
            this.add(new JLabel("<html><p>After migration, when building your Gradle project, DashO will create a <tt>.dasho</tt> directory with data about your project's classes. Configure your source control management system to ignore this directory.</p></html>"), new GridBagConstraintsBuilder(v1++, 0).fillBoth().insetsAll(8));
        }
        this.add(new JLabel(), new GridBagConstraintsBuilder(v1, 0).fillBoth().expandBoth());
        super.renderingPage();
    }

    public WizardPanelNavResult allowFinish(String param1, Map param2, Wizard param3) {
        return this.storeAndFinish(param1, param2, param3, false, null, false);
    }
}

