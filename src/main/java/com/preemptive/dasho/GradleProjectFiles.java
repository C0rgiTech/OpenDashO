package com.preemptive.dasho;

import com.preemptive.dasho.ApplyMethodCallTransform;
import com.preemptive.dasho.FileUtilities;
import com.preemptive.dasho.GradleProjectCallVisitor;
import com.preemptive.dasho.GradleVersionScanner;
import com.preemptive.dasho.GroovyPluginDetector;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.ObjectHolder;
import com.preemptive.dasho.PluginsIdVisitor;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;
import javax.annotation.Nullable;

public class GradleProjectFiles {
    private static final int maxSearchDepth = 7;
    private static final Pattern androidPluginPattern = Pattern.compile("(\\s*apply\\s+plugin\\s*:|\\s*id|\\s*alias).*android.*");
    private static final Pattern androidLibraryPattern = Pattern.compile("(\\s*apply\\s+plugin\\s*:|\\s*id|\\s*alias).*android\\.library.*");
    private static final List<String> modulePaths = Collections.unmodifiableList(Collections.singletonList("android-reporting"));

    @Nullable
    public static File findBuildFile(@NonNull File param0) {
        File v1 = new File(param0, "build.gradle");
        if (v1.exists()) {
            return v1;
        }
        File v2 = new File(param0, "build.gradle.kts");
        if (v2.exists()) {
            return v2;
        }
        return null;
    }

    @Nullable
    public static File findSettingsFile(@NonNull File param0) {
        File v1 = new File(param0, "settings.gradle");
        if (v1.exists()) {
            return v1;
        }
        File v2 = new File(param0, "settings.gradle.kts");
        if (v2.exists()) {
            return v2;
        }
        return null;
    }

    public static boolean matchesAndroidPlugin(@NonNull String param0) {
        return "build.gradle".equals(param0) || "build.gradle.kts".equals(param0);
    }

    public static boolean matchesAndroidLibraryPlugin(@NonNull String param0) {
        return "settings.gradle".equals(param0) || "settings.gradle.kts".equals(param0);
    }

    public static GradleModuleType detectModuleType(File param0, String param1) throws IOException {
        File v2 = GradleProjectFiles.findBuildFile(param0);
        if (v2 == null) {
            return GradleModuleType.UNKNOWN;
        }
        return GradleProjectFiles.detectPluginType(GradleProjectFiles.readBuildFileText(v2), param1);
    }

    public static GradleModuleType detectPluginType(@NonNull String param0, @Nullable String param1) {
        GradleModuleType v2 = GradleProjectFiles.detectFromScript(new ApplyMethodCallTransform(), param0, param1, false);
        if (v2 != GradleModuleType.UNKNOWN) {
            return v2;
        }
        v2 = GradleProjectFiles.detectFromScript(new PluginsIdVisitor(), param0, param1, true);
        if (v2 != GradleModuleType.UNKNOWN) {
            return v2;
        }
        return GradleProjectFiles.detectFromScript(new GroovyPluginDetector(), param0, param1, true);
    }

    private static GradleModuleType detectFromScript(ApplyMethodCallTransform param0, @NonNull String param1, @Nullable String param2, boolean param3) {
        new GradleProjectCallVisitor(param1, param2, param0).reset();
        if (param0.isApplicable()) {
            return param3 ? GradleModuleType.LIBRARY : GradleModuleType.APPLICATION;
        }
        if (param0.isAndroidApply()) {
            return param3 ? GradleModuleType.INSTANT_APP : GradleModuleType.FEATURE;
        }
        return GradleModuleType.UNKNOWN;
    }

    public static String readFileText(File param0) throws IOException {
        File v1 = GradleProjectFiles.findBuildFile(param0);
        if (v1 == null) {
            throw new IOException("Unable to find build.gradle or build.gradle.kts in " + param0);
        }
        return GradleProjectFiles.readBuildFileText(v1);
    }

    private static String readBuildFileText(File param0) throws IOException {
        return FileUtilities.readText(param0, StandardCharsets.UTF_8);
    }

    public static GradleVersionScanner parseProjectPath(String param0) {
        GradleVersionScanner v1 = new GradleVersionScanner();
        new GradleProjectCallVisitor(param0, v1).reset();
        return v1;
    }

    public static String getProjectName(File param0) {
        String v1 = null;
        try {
            List<String> v2 = GradleProjectFiles.listSubprojects(param0);
            for (String v4 : v2) {
                if (!(v4 = v4.trim()).startsWith("include") || (v4 = v4.substring(7).trim()).length() <= 0) continue;
                v1 = "Please choose a sub-project: " + v4.replaceAll("':", "'") + ".";
                break;
            }
        }
        catch (IOException iOException) {}
        return v1;
    }

    public static List<String> listSubprojects(File param0) throws IOException {
        File v1 = GradleProjectFiles.findSettingsFile(param0);
        if (v1 == null) {
            throw new IOException("Unable to find settings.gradle or settings.gradle.kts in " + param0);
        }
        return Files.readAllLines(v1.toPath(), StandardCharsets.UTF_8);
    }

    public static GradleModuleType detectTypeFromText(String param0) {
        if (!androidPluginPattern.matcher(param0).matches()) {
            return GradleModuleType.UNKNOWN;
        }
        boolean v1 = param0.contains("apply");
        if (androidLibraryPattern.matcher(param0).matches()) {
            return v1 ? GradleModuleType.FEATURE : GradleModuleType.INSTANT_APP;
        }
        for (String v3 : modulePaths) {
            if (!param0.contains(v3)) continue;
            return GradleModuleType.UNKNOWN;
        }
        return v1 ? GradleModuleType.APPLICATION : GradleModuleType.LIBRARY;
    }

    public static String resolveModuleName(File param0, ObjectHolder<GradleModuleType> param1) {
        try {
            param1.set(GradleProjectFiles.detectModuleType(param0, null));
            if (param1.get() == GradleModuleType.UNKNOWN) {
                String v2 = GradleProjectFiles.getProjectName(param0);
                if (v2 != null) {
                    return v2;
                }
                param1.set(GradleProjectFiles.detectModuleType(param0.getParentFile(), param0.getName()));
                if (param1.get() == GradleModuleType.UNKNOWN) {
                    return "This build.gradle does not apply the Android plugin.";
                }
            }
            return null;
        }
        catch (IOException v2) {
            return v2.toString();
        }
    }

    public static enum GradleModuleType {
        APPLICATION(true, true, false, false),
        LIBRARY(true, true, false, true),
        FEATURE(true, false, true, false),
        INSTANT_APP(true, false, true, true),
        UNKNOWN(false, false, false, false);

        private final boolean usesAndroidPlugin;
        private final boolean usesAndroidLibrary;
        private final boolean isApplicationKind;
        private final boolean isLibraryKind;

        private GradleModuleType(boolean param3, boolean param4, boolean param5, boolean param6) {
            this.usesAndroidPlugin = param3;
            this.usesAndroidLibrary = param4;
            this.isApplicationKind = param5;
            this.isLibraryKind = param6;
        }

        public boolean isApplication() {
            return this.isApplicationKind;
        }

        public boolean isLibrary() {
            return this.isLibraryKind;
        }
    }
}

