package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.android.GradleProjectFiles;
import com.preemptive.dasho.android.GradleVersionScanner;
import com.preemptive.dasho.app.PluginVersion;
import com.preemptive.dasho.gui.wizard.ProjectWizardPage;
import java.awt.Component;
import java.io.File;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public abstract class AbstractBuildFileProcessor
extends ProjectWizardPage {
    private static final PluginVersion MINIMUM_SUPPORTED_GRADLE_VERSION = new PluginVersion(3, 2, 0, -1, null);
    public GradleVersionScanner appBuildFile;
    public GradleVersionScanner rootBuildFile;
    public String lastValidatedContents;
    public volatile String lastProblem;
    private Future pendingValidation;
    private final ExecutorService executor = Executors.newFixedThreadPool(1);

    public AbstractBuildFileProcessor(String param1, String param2) {
        super(param1, param2);
    }

    public void setBuildFileContents(String param1, String param2) {
        this.appBuildFile = GradleProjectFiles.parseProjectPath(param1);
        this.rootBuildFile = GradleProjectFiles.parseProjectPath(param2 != null ? param2 : "");
    }

    public boolean usesOldAndroidPlugin() {
        String v1 = this.appBuildFile.getGradlePluginVersion();
        if (v1 == null) {
            v1 = this.rootBuildFile.getGradlePluginVersion();
        }
        PluginVersion v2 = v1 == null ? null : PluginVersion.parse(v1);
        this.setAgpPluginVersion(v2);
        return v2 != null && v2.compareTo(MINIMUM_SUPPORTED_GRADLE_VERSION) < 0;
    }

    public boolean hasAndroidPlugin() {
        if (this.appBuildFile.getDashoVersion() != null) {
            return true;
        }
        return this.rootBuildFile.getDashoVersion() != null;
    }

    public abstract String checkBuildFileContents(String var1, String var2, File var3);

    public String validateBuildFile(File param1) {
        String v2;
        try {
            v2 = GradleProjectFiles.readFileText(param1);
        }
        catch (Exception v3) {
            return "Error reading corresponding build.gradle: " + v3;
        }
        String v3 = null;
        File v4 = param1.getParentFile();
        try {
            File v5 = GradleProjectFiles.findBuildFile(v4);
            if (v5 != null) {
                if (!v5.isFile()) {
                    return "Parent build file exists but is not a file.";
                }
                if (!v5.canRead()) {
                    return "Parent build file exists but cannot be read.";
                }
                v3 = GradleProjectFiles.readFileText(v4);
            }
            String v6 = this.checkBuildFileContents(v2, v3, param1);
            if (v6 != null) {
                return v6;
            }
        }
        catch (Exception v5) {
            return "Error reading parent build file: " + v5;
        }
        this.setBuildFileContents(v2, v3);
        if (this.usesOldAndroidPlugin()) {
            return "Gradle project uses an old version of the Android Plugin.";
        }
        return null;
    }

    public abstract String readBuildFileContents();

    public synchronized String validateContents(Component param1, Object param2) {
        String v3 = this.readBuildFileContents();
        if (Objects.equals(v3, this.lastValidatedContents)) {
            return this.lastProblem;
        }
        this.lastValidatedContents = v3;
        this.startValidation(v3);
        this.lastProblem = "Processing...";
        return this.lastProblem;
    }

    public abstract String computeProblem(String var1);

    public void startValidation(String param1) {
        if (this.pendingValidation != null) {
            this.pendingValidation.cancel(true);
        }
        this.pendingValidation = this.executor.submit(() -> {
            this.lastProblem = this.computeProblem(param1);
            synchronized (this) {
                if (this.lastProblem != null) {
                    this.setProblem(this.lastProblem);
                } else {
                    this.setProblem(null);
                }
                return;
            }
        });
    }
}
