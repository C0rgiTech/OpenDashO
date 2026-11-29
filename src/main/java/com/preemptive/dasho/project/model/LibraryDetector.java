package com.preemptive.dasho.project.model;

import com.preemptive.dasho.android.GradleProjectFiles;
import com.preemptive.dasho.engine.protection.ShelfLifeTarget;
import com.preemptive.dasho.dox.model.LibraryType;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LibraryDetector {
    private static Pattern filePattern = Pattern.compile("\\s*classpath\\s+['\"]com\\.preemptive(:dasho:3\\.[234]\\.|\\.dasho:dasho-android:).*");

    public static boolean isAndroidProject(Project param0) {
        if (param0.isMode()) {
            return false;
        }
        if (!LibraryDetector.isJavaProject(param0)) {
            return false;
        }
        if (!LibraryDetector.isSupportedProject(param0)) {
            return false;
        }
        if (!LibraryDetector.detectFromProperties(param0.getPropertyNameValue())) {
            return false;
        }
        return LibraryDetector.detectFromFile(param0.getDoxFile());
    }

    public static boolean isJavaProject(Project param0) {
        if (param0.isSpring()) {
            return true;
        }
        return param0.getInjectionSettings().getTarget() == ShelfLifeTarget.ANDROID;
    }

    public static boolean isSupportedProject(Project param0) {
        if (param0.getLocation().contains("${gradleInput}")) {
            return true;
        }
        List<LibraryType> v1 = param0.getLibraries();
        for (LibraryType v3 : v1) {
            if (!(v3.getJar() != null ? v3.getJar().getPath().equals("${gradleInput}") : v3.getDir() != null && v3.getDir().getPath().equals("${gradleInput}"))) continue;
            return true;
        }
        return false;
    }

    private static boolean detectFromProperties(Properties param0) {
        return param0.containsKey("sdk.target") && param0.containsKey("sdk.dir") && param0.containsKey("AndroidManifestFile");
    }

    private static boolean detectFromFile(File param0) {
        try {
            Object v4;
            ArrayList<String> v1 = new ArrayList<String>();
            for (File file : Arrays.asList(param0, param0.getParentFile())) {
                if (file == null || (v4 = GradleProjectFiles.findBuildFile(file)) == null) continue;
                v1.addAll(Files.readAllLines(((File)v4).toPath(), StandardCharsets.UTF_8));
            }
            for (String string : v1) {
                v4 = filePattern.matcher(string);
                if (!((Matcher)v4).matches()) continue;
                return true;
            }
        }
        catch (IOException v1) {
            v1.printStackTrace();
        }
        return false;
    }
}
