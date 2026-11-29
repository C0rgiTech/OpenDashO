package com.preemptive.dasho;

import com.preemptive.dasho.GridBagConstraintsBuilder;
import com.preemptive.dasho.LibraryRulesWizardPage;
import com.preemptive.dasho.PluginVersion;
import com.preemptive.dasho.ProjectWizardPage;
import java.awt.Color;
import java.awt.GridBagLayout;
import java.io.File;
import java.util.Map;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import org.netbeans.spi.wizard.Wizard;
import org.netbeans.spi.wizard.WizardPanelNavResult;

public class GradlePluginSummaryPage
extends LibraryRulesWizardPage {
    private static final PluginVersion GRID_CONSTRAINTS = new PluginVersion(3, 4, 0, -1, null);

    public GradlePluginSummaryPage() {
        super("dagpSummary", "Summary");
    }

    public static String getDescription() {
        return "Summary";
    }

    public static String getStep() {
        return "dagpSummary";
    }

    public void renderingPage() {
        Object v8;
        this.removeAll();
        this.setLayout(new GridBagLayout());
        String v2 = ProjectWizardPage.getInputNameFromMap(this.getWizardDataMap());
        File v3 = new File(v2);
        File v4 = new File(v3, "project.dox");
        this.add(new JLabel("<html><p>This wizard will integrate the DashO Gradle Plugin for Android into your Gradle build scripts and will generate an Android Mode configuration here:</p></html>"), new GridBagConstraintsBuilder(0, 0).fillBoth().insetsAll(8));
        JTextArea v5 = new JTextArea();
        v5.setText(v4.getPath());
        v5.setLineWrap(true);
        v5.setEnabled(false);
        v5.setOpaque(false);
        v5.setDisabledTextColor(Color.BLACK);
        this.add(v5, new GridBagConstraintsBuilder(1, 0).fillBoth().insetBottomSides(8));
        this.add(new JLabel("<html><p>DashO will protect all <b>release</b> builds of your project by default.</p></html>"), new GridBagConstraintsBuilder(2, 0).fillBoth().insetsAll(8));
        int v1 = this.addRows(3, v3);
        PluginVersion v6 = GradlePluginSummaryPage.getAgpPluginVersion((Map)this.getWizardDataMap());
        if (v6 == null || v6.compareTo(GRID_CONSTRAINTS) < 0) {
            this.add(new JLabel("<html><p><b>Note: " + (v6 == null ? "If you" : "You") + " are using version 3.2.x or 3.3.x of the Android Gradle Plugin,</b> add <tt>android.enableR8=true</tt> to your project's <tt>gradle.properties</tt>.</p></html>"), new GridBagConstraintsBuilder(v1++, 0).fillBoth().insetsAll(8));
        }
        boolean v7 = false;
        if (new File(v3, ".gitignore").exists()) {
            v7 = true;
        } else {
            v8 = v3.getParentFile();
            if (v8 != null) {
                v7 = new File((File)v8, ".gitignore").exists();
            }
        }
        v8 = v7 ? "<html><p>This wizard will patch your <tt>.gitignore</tt> file to ignore <tt>.dasho</tt> directories.</p></html>" : "<html><p>When building your Gradle project, DashO will create a <tt>.dasho</tt> directory with data about your project's classes. Configure your source control management system to ignore this directory.</p></html>";
        this.add(new JLabel((String)v8), new GridBagConstraintsBuilder(v1++, 0).fillBoth().insetsAll(8));
        this.add(new JLabel(), new GridBagConstraintsBuilder(v1, 0).fillBoth().expandBoth());
        super.renderingPage();
    }

    public WizardPanelNavResult allowFinish(String param1, Map param2, Wizard param3) {
        String v4 = ProjectWizardPage.getInputNameFromMap(this.getWizardDataMap());
        File v5 = new File(v4);
        File v6 = new File(v5, "project.dox");
        return this.storeAndFinish(param1, param2, param3, v6.exists(), v6.getName(), false);
    }
}

