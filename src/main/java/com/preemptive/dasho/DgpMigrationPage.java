package com.preemptive.dasho;

import com.preemptive.dasho.AbstractBuildFileProcessor;
import com.preemptive.dasho.DocumentFileType;
import com.preemptive.dasho.GradleProjectFiles;
import com.preemptive.dasho.GridBagConstraintsBuilder;
import com.preemptive.dasho.LibraryDetector;
import com.preemptive.dasho.Project;
import com.preemptive.dasho.ProjectWizardPage;
import com.preemptive.dasho.ResourceBundleHelper;
import com.preemptive.exception.SchemaException;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.IOException;
import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;

public class DgpMigrationPage
extends AbstractBuildFileProcessor {
    private final JTextField pathField = new JTextField();

    public DgpMigrationPage(File param1) {
        this();
        if (param1 != null && param1.exists()) {
            this.pathField.setText(param1.getPath());
        }
    }

    public DgpMigrationPage() {
        super("selectDGPMigrationProject", "Select DashO Config");
        this.setLayout(new GridBagLayout());
        this.pathField.setName("inputName");
        this.add(new JLabel("<html><p>This wizard will migrate your project that is using the <i>DashO Gradle Plugin</i> to instead use the <i>DashO Gradle Plugin for Android</i> and Android R8.</p></html>"), new GridBagConstraintsBuilder(0, 0).gridWidth(4).fillBoth().insetsAll(8));
        JLabel v1 = new JLabel("Select the DashO config (.dox) to migrate:");
        this.add(v1, new GridBagConstraintsBuilder(1, 0).gridWidth(4).fillBoth().insetsAll(8));
        this.add(this.pathField, new GridBagConstraintsBuilder(2, 0).gridWidth(3).fillBoth().expandX().insetHorizontal(8));
        AbstractAction v2 = new AbstractAction(ResourceBundleHelper.getBuildDate()){

            @Override
            public void actionPerformed(ActionEvent param1) {
                String v3;
                String v2 = DgpMigrationPage.this.pathField.getText();
                if (ProjectWizardPage.equalsPath(v2, v3 = DgpMigrationPage.this.resolveInputPath("Select DashO Config", v2, DocumentFileType.DOX_PROJECT))) {
                    DgpMigrationPage.this.pathField.setText(v3);
                }
            }
        };
        this.add(new JButton(v2), new GridBagConstraintsBuilder(2, 3).anchorSouth().insetRight(8));
        this.add(new JLabel(), new GridBagConstraintsBuilder(3, 0).gridWidth(4).expandBoth().anchorNorthEast());
    }

    public static String getDescription() {
        return "Select DashO Config";
    }

    public static String getStep() {
        return "selectDGPMigrationProject";
    }

    public void renderingPage() {
        this.pathField.setText(this.getInputName());
        super.renderingPage();
    }

    @Override
    public final String readBuildFileContents() {
        return this.pathField.getText();
    }

    @Override
    public String computeProblem(String param1) {
        if (param1.isEmpty()) {
            return "Please specify the DashO config to migrate.";
        }
        File v2 = new File(param1);
        if (!v2.exists()) {
            return "Specified config file does not exist.";
        }
        if (!v2.isFile()) {
            return "Specified path is not a normal file.";
        }
        if (!v2.canRead()) {
            return "Specified config file exists but cannot be read.";
        }
        File v3 = v2.getParentFile();
        File v4 = GradleProjectFiles.findBuildFile(v3);
        if (v4 == null) {
            return "Corresponding build.gradle or build.gradle.kts does not exist.";
        }
        if (!v4.isFile()) {
            return "Path corresponding to build.gradle or build.gradle.kts exists but is not a file.";
        }
        if (!v4.canRead()) {
            return "Corresponding build.gradle or build.gradle.kts exists but cannot be read.";
        }
        String v5 = this.validateBuildFile(v3);
        if (v5 != null) {
            return v5;
        }
        String v6 = this.appBuildFile.getDashoVersion();
        if (v6 == null && (v6 = this.rootBuildFile.getDashoVersion()) == null && (v6 = this.appBuildFile.getDashoAndroidVersion()) == null && (v6 = this.rootBuildFile.getDashoAndroidVersion()) == null) {
            return "Gradle project doesn't apply a DashO plugin.";
        }
        Project v7 = new Project(v2);
        v7.setInstrumented(true);
        try {
            v7.read();
            if (v7.isMode()) {
                return "The selected config file is already Android Mode.";
            }
        }
        catch (SchemaException | IOException v8) {
            return "Could not read config file: " + v8;
        }
        if (!LibraryDetector.isJavaProject(v7)) {
            return "The selected config file is not an Android configuration.";
        }
        if (!LibraryDetector.isSupportedProject(v7)) {
            return "The selected config file is not integrated with Gradle.";
        }
        return null;
    }

    @Override
    public String checkBuildFileContents(String param1, String param2, File param3) {
        GradleProjectFiles.GradleModuleType v4 = GradleProjectFiles.detectPluginType(param1, null);
        if (v4 == GradleProjectFiles.GradleModuleType.UNKNOWN && param2 != null) {
            v4 = GradleProjectFiles.detectPluginType(param2, param3.getName());
        }
        if (v4 == GradleProjectFiles.GradleModuleType.UNKNOWN) {
            return "Corresponding Gradle project does not apply an Android plugin.";
        }
        if (!v4.isApplication()) {
            return "Corresponding Gradle project does not apply the application plugin.";
        }
        return null;
    }
}

