package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.engine.DashoCommandRuntime;
import com.preemptive.dasho.app.JavaVersion;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.engine.TaskProgressReporter;
import com.preemptive.dasho.support.logging.UnsupportedFormatException;
import com.preemptive.dasho.support.logging.UnsupportedRuntimeVersionMessage;
import java.util.Properties;
import javax.swing.JOptionPane;

public class JavaCompatibilityChecker {
    public static void checkVersion(LogPrintStream param0) {
        JavaVersion v1 = JavaVersion.current();
        if (!v1.isJava9OrLater()) {
            TaskProgressReporter.reportError(new UnsupportedRuntimeVersionMessage(JavaCompatibilityChecker.getSystemProperties()));
            param0.printMessage(new UnsupportedFormatException(String.format("This version of DashO has not been tested with Java %s. Please use Java 11. Please refer to the \"Running\" section on the \"Installation\" page of the User Guide for instructions on how to run DashO under a different JVM.", v1.getVersionString())));
            return;
        }
        if (!v1.isJava11OrLater()) {
            if (!v1.isModular()) return;
            UnsupportedFormatException unsupportedFormatException = new UnsupportedFormatException(String.format("We recommend using Long Term Support (LTS) releases of Java when running. Java %s is not an LTS release.", v1.getVersionString()));
            param0.printMessage(unsupportedFormatException);
            return;
        }
        param0.printMessage(new UnsupportedFormatException("Support for running on Java 8 is deprecated and will be removed in a future release."));
    }

    public static void reportUnsupported(boolean param0) {
        JavaVersion v1 = JavaVersion.current();
        if (!v1.isSupported()) return;
        String v2 = String.format("Running on Java %s is not supported. Please run on Java 11.", v1.getVersionString());
        if (param0) {
            JOptionPane.showMessageDialog(null, v2, "Unsupported Java", 0);
        } else {
            System.err.println("Error: " + v2);
        }
        System.exit(5);
    }

    public static Properties getSystemProperties() {
        Properties v0 = new Properties();
        String[] v1 = new String[]{"java.specification.version", "java.vm.name", "java.vm.version", "java.version"};
        for (int v2 = 0; v2 < 4; ++v2) {
            String v3;
            String v4 = System.getProperty(v3 = v1[v2]);
            v0.put(v3, v4 == null ? "null" : v4);
        }
        return v0;
    }

    public static void logSystemProperties(ProjectConfig param0) {
        TaskProgressReporter.reportError(Messages.MODULE_SUPPORT);
        if (param0.isKeepAnnotationsEnabled()) {
            DashoCommandRuntime.logger.printMessage(new UnsupportedFormatException("The User Option PROVISIONAL_MODULE_SUPPORT has been deprecated. Please\n remove it as it is ignored."));
        }
    }
}
