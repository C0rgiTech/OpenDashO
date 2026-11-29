package com.preemptive.dasho;

import com.preemptive.dasho.AbstractBuildFileProcessor;
import com.preemptive.dasho.DocumentFileType;
import com.preemptive.dasho.GradleProjectFiles;
import com.preemptive.dasho.GridBagConstraintsBuilder;
import com.preemptive.dasho.ObjectHolder;
import com.preemptive.dasho.ProjectWizardPage;
import com.preemptive.dasho.ResourceBundleHelper;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.io.File;
import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;

public class AndroidProjectDirectoryStep
extends AbstractBuildFileProcessor {
    private final JTextField directoryField = new JTextField();

    public static String getDescription() {
        return "Select Android Project";
    }

    public static String getStep() {
        return "selectDagpDir";
    }

    public AndroidProjectDirectoryStep() {
        super("selectDagpDir", "Select Android Project");
        this.setLayout(new GridBagLayout());
        this.directoryField.setName("inputName");
        JLabel v1 = new JLabel("Enter the project directory:");
        this.add(v1, new GridBagConstraintsBuilder(0, 0).gridWidth(4).fillBoth().insetsAll(8));
        this.add(this.directoryField, new GridBagConstraintsBuilder(1, 0).gridWidth(3).fillBoth().expandX().insetHorizontal(8));
        AbstractAction v2 = new AbstractAction(ResourceBundleHelper.getBuildDate()){

            @Override
            public void actionPerformed(ActionEvent param1) {
                String v3;
                String v2 = AndroidProjectDirectoryStep.this.directoryField.getText();
                if (ProjectWizardPage.equalsPath(v2, v3 = AndroidProjectDirectoryStep.this.resolveEntryPointPath("Select Android Project", v2, DocumentFileType.DOX_SUB_E_X))) {
                    File v4 = new File(v3);
                    if (GradleProjectFiles.matchesAndroidPlugin(v4.getName())) {
                        v3 = v4.getParent();
                    }
                    AndroidProjectDirectoryStep.this.lastValidatedContents = null;
                    AndroidProjectDirectoryStep.this.directoryField.setText(v3);
                    AndroidProjectDirectoryStep androidProjectDirectoryStep = AndroidProjectDirectoryStep.this;
                    androidProjectDirectoryStep.userInputReceived(androidProjectDirectoryStep.directoryField, v3);
                }
            }
        };
        this.add(new JButton(v2), new GridBagConstraintsBuilder(1, 3).anchorSouth().insetRight(8));
        this.add(new JLabel(), new GridBagConstraintsBuilder(2, 0).gridWidth(4).expandBoth().anchorNorthEast());
    }

    public void renderingPage() {
        this.directoryField.setText(this.getInputName());
        super.renderingPage();
    }

    @Override
    public String readBuildFileContents() {
        return this.directoryField.getText();
    }

    @Override
    public String computeProblem(String param1) {
        if (param1.isEmpty()) {
            return "Please enter a directory path for the Gradle project.";
        }
        File v2 = new File(param1);
        if (!v2.exists()) {
            return "Directory does not exist";
        }
        if (!v2.isDirectory()) {
            return "Specified file is not a directory.";
        }
        if (!v2.canRead()) {
            return "Directory exists but cannot be read.";
        }
        File v3 = GradleProjectFiles.findBuildFile(v2);
        if (v3 == null || !v3.canRead()) {
            return "Cannot find build.gradle or build.gradle.kts in this directory.";
        }
        String v4 = AndroidProjectDirectoryStep.describeFailure(v2);
        if (v4 != null) {
            return v4;
        }
        String v5 = this.validateBuildFile(v2);
        if (v5 != null) {
            return v5;
        }
        if (this.hasAndroidPlugin()) {
            return "This project uses an earlier integration. Please use the migration wizard.";
        }
        return null;
    }

    @Override
    public String validateContents(Component param1, Object param2) {
        String v3 = AndroidProjectDirectoryStep.describeFailure(new File(this.readBuildFileContents()));
        if (v3 != null) {
            this.lastValidatedContents = this.readBuildFileContents();
            this.lastProblem = v3;
            return v3;
        }
        return super.validateContents(param1, param2);
    }

    private static String describeFailure(File param0) {
        File v1 = GradleProjectFiles.findBuildFile(param0);
        if (v1 != null && v1.canRead() && !AndroidProjectDirectoryStep.hasGradleScript(param0)) {
            return "Invalid Android project: no project content found.";
        }
        return null;
    }

    public static boolean hasGradleScript(File param0) {
        File[] v1 = param0.listFiles();
        if (v1 == null) {
            return false;
        }
        for (File v4 : v1) {
            if (AndroidProjectDirectoryStep.isAndroidProject(v4)) continue;
            return true;
        }
        return false;
    }

    private static boolean isAndroidProject(File param0) {
        if (param0.isDirectory()) {
            return false;
        }
        String v1 = param0.getName();
        return GradleProjectFiles.matchesAndroidPlugin(v1) || GradleProjectFiles.matchesAndroidLibraryPlugin(v1) || v1.equals("gradle.properties");
    }

    @Override
    public String checkBuildFileContents(String param1, String param2, File param3) {
        ObjectHolder<GradleProjectFiles.GradleModuleType> v4 = new ObjectHolder<GradleProjectFiles.GradleModuleType>();
        String v5 = GradleProjectFiles.resolveModuleName(param3, v4);
        this.setAndroidLibraryProjectFlag(v4.get().isApplication());
        return v5;
    }

    public static JTextField accessDirectoryField(AndroidProjectDirectoryStep inst) {
        return inst.directoryField;
    }
}
