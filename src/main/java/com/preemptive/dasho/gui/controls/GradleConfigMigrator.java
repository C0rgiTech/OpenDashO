package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.gui.wizard.AndroidGradleWizard;
import com.preemptive.dasho.support.logging.DiagnosticReporter;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.android.GradleProjectFiles;
import com.preemptive.dasho.support.text.HtmlTextUtils;
import com.preemptive.dasho.gui.panels.MainWindow;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.app.licensing.ProductInfo;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.rules.ProjectScopeScanner;
import com.preemptive.dasho.gui.wizard.ProjectWizardPage;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.engine.TaskProgressReporter;
import com.preemptive.dasho.support.logging.UserMessageListener;
import com.preemptive.exception.SchemaException;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.JOptionPane;

public class GradleConfigMigrator
extends AndroidGradleWizard {
    private static final Pattern MAX_HEAP_PATTERN = Pattern.compile("(\\s*)maxHeap\\s*(?:=\\s*)?((\"|'|)([0-9]+)(G|g|M|m|K|k|B|b|)\\3)?(.*)");
    private static final Pattern DASHO_PLUGIN_PATTERN = Pattern.compile("\\s*apply\\s+plugin\\s*:.*com\\.preemptive\\.dasho\\.android.*");

    public GradleConfigMigrator(UserMessageListener param1, ProductInfo param2) {
        super(param1, param2);
    }

    public Object finish(Map param1) {
        TaskProgressReporter.reportError(Messages.NEW_PROJECT_WIZARD_MIGRATION_TO_DASH_O_GRADLE_PLUGIN_FOR_ANDROID);
        this.setProjectData(param1);
        this.refresh();
        String v2 = ProjectWizardPage.getInputNameFromMap(param1);
        File v3 = new File(v2);
        File v4 = v3.getParentFile();
        File v5 = v4.getParentFile();
        try {
            this.migrateFile(v4, v5, ProjectWizardPage.isAndroidLibraryProjectFlag(param1));
            Project v6 = this.migrate(v3);
            if (ProjectWizardPage.isAndroidLibraryProjectFlag(param1)) {
                this.writeLibraryRules(v4);
            }
            this.copyGitIgnore(v4, v5);
            this.resultFile = v3;
            MainWindow.saveProject(v6, v3);
        }
        catch (Exception v6) {
            JOptionPane.showMessageDialog(null, "Error integrating DashO. Please see the Console for details.", "Error", 0);
            this.handleException(v6);
        }
        return this;
    }

    private final Project migrate(File param1) throws IOException, SchemaException {
        this.setAnalyzerInstance("Migrating config file: " + param1);
        FileUtils.createBackup(param1);
        Project v2 = new Project(param1);
        v2.read();
        v2.refreshRemoval();
        this.setAnalyzerInstance("Writing the updated config file: " + param1);
        v2.setProperty();
        return v2;
    }

    private final void migrateFile(File param1, File param2, boolean param3) throws IOException {
        File v12;
        List<String> v13;
        boolean v14;
        Object v6;
        boolean v4 = false;
        File v5 = new File(param1, "dasho.gradle");
        if (v5.exists() && (v4 = this.patchConfig((List<String>)(v6 = Files.readAllLines(v5.toPath(), StandardCharsets.UTF_8))))) {
            this.writeSupportJar(v5, (List)v6);
        }
        if ((v6 = GradleProjectFiles.findBuildFile(param1)) == null) {
            throw new IOException("Could not find build.gradle or build.gradle.kts in " + param1);
        }
        List<String> v7 = Files.readAllLines(((File)v6).toPath(), StandardCharsets.UTF_8);
        boolean v8 = this.hasReleaseBlock(v7);
        boolean v9 = false;
        if (param3) {
            v9 = this.containsAnyPattern(ANDROID_RELEASE_PATTERN, v7, new String[]{"", this.buildReleaseBlock(v7)});
        }
        boolean v10 = this.containsLine(v7, null);
        if (!v4) {
            this.setAnalyzerInstance("Did not find dashOConfig { } in dasho.gradle, looking in build.gradle.");
            v4 = this.patchConfig(v7);
        }
        if (v8 || v10 || v4 || v9) {
            this.writeSupportJar((File)v6, v7);
        }
        File v11 = null;
        if (param2 != null) {
            v11 = GradleProjectFiles.findBuildFile(param2);
        }
        if (v14 = this.disableR8(v13 = (v12 = new File(v11 != null && v11.exists() ? param2 : param1, "gradle.properties")).exists() ? Files.readAllLines(v12.toPath(), StandardCharsets.UTF_8) : new ArrayList<String>())) {
            this.writeSupportJar(v12, v13);
        }
        this.patchBuildScript(param1, v11, v8, v10);
    }

    private final boolean patchConfig(List<String> param1) {
        boolean v2 = false;
        boolean v3 = false;
        boolean v4 = false;
        String v5 = null;
        int v6 = 0;
        for (int v7 = 0; v7 < param1.size(); ++v7) {
            String v8 = param1.get(v7);
            String v9 = HtmlTextUtils.stripProtocolPrefix(HtmlTextUtils.nullToEmpty(v8)).trim();
            if (v9.isEmpty()) continue;
            v6 += StringUtils.indexOfChar(v9, '{') - StringUtils.indexOfChar(v9, '}');
            if (!v3 && v9.startsWith("dashOConfig")) {
                v2 = true;
                v3 = true;
                param1.set(v7, v8.replace("dashOConfig", "dasho"));
                continue;
            }
            if (!v3) continue;
            if (v6 == 0) {
                if (this.isAndroidProject()) {
                    param1.add(v7, (v5 == null ? HtmlTextUtils.leadingWhitespace(v8) + "    " : v5) + this.getSearchVersion());
                }
                v3 = false;
                v4 = false;
                continue;
            }
            if (v4) {
                param1.set(v7, this.commentLine(v8, null));
                if (!v9.contains("]")) continue;
                v4 = false;
                continue;
            }
            v5 = HtmlTextUtils.leadingWhitespace(v8);
            if (v9.startsWith("dashOHome")) {
                param1.set(v7, v5 + this.getKotlinVersion());
                continue;
            }
            if (v9.startsWith("maxHeap")) {
                param1.set(v7, GradleConfigMigrator.buildJavaOptions(v8));
                continue;
            }
            if (v9.startsWith("generateProGuardMap")) {
                param1.set(v7, this.commentLine(v8, "automatically generated by R8"));
                continue;
            }
            if (v9.startsWith("skipManifestProcessing") || v9.startsWith("transformName")) {
                param1.set(v7, this.commentLine(v8, "no longer relevant"));
                continue;
            }
            if (!v9.startsWith("includeAsInputs") && !v9.startsWith("dexExcluded")) continue;
            v4 = v9.contains("[") && !v9.contains("]");
            param1.set(v7, this.commentLine(v8, "no longer relevant"));
        }
        return v2;
    }

    public static String buildJavaOptions(String param0) {
        Matcher v1 = MAX_HEAP_PATTERN.matcher(param0);
        if (v1.matches()) {
            if (v1.group(2) == null) {
                return v1.group(1) + "javaOptions '-Xmx' + " + v1.group(6);
            }
            String v2 = v1.group(5);
            v2 = v2.equals("") ? "M" : (v2.equals("B") ? "" : v2);
            String v3 = v1.group(4) + v2;
            return v1.group(1) + "javaOptions '-Xms" + v3 + "', '-Xmx" + v3 + "'" + v1.group(6);
        }
        return HtmlTextUtils.leadingWhitespace(param0) + "// " + param0.trim() + " // could not parse value";
    }

    private final String commentLine(String param1, String param2) {
        return HtmlTextUtils.leadingWhitespace(param1) + "// " + param1.trim() + (param2 == null ? "" : " // " + param2);
    }

    private final boolean disableR8(List<String> param1) {
        for (int v2 = param1.size() - 1; v2 >= 0; v2 += -1) {
            String v3 = param1.get(v2);
            String v4 = v3.trim();
            if (!v4.startsWith("android.enableR8")) continue;
            if (v4.contains("true")) {
                return false;
            }
            param1.set(v2, HtmlTextUtils.leadingWhitespace(v3) + "android.enableR8=true");
            return true;
        }
        param1.add("android.enableR8=true");
        return true;
    }

    private static String extractValue(String param0) {
        Pattern v1 = Pattern.compile("val\\s+(\\w+)\\s*=");
        Matcher v2 = v1.matcher(param0);
        if (v2.find()) {
            return v2.group(1);
        }
        return null;
    }

    private static String splitAssignment(String param0) {
        int v1 = param0.indexOf("=");
        if (v1 == -1) {
            return null;
        }
        return param0.substring(v1 + 1).trim();
    }

    private static int countQuotes(String param0) {
        int v1 = 0;
        boolean v2 = false;
        boolean v3 = false;
        boolean v4 = false;
        for (int v5 = 0; v5 < param0.length(); ++v5) {
            char v6 = param0.charAt(v5);
            if (v4) {
                v4 = false;
                continue;
            }
            if (v6 == '\\') {
                v4 = true;
                continue;
            }
            if (v6 == '\"' && !v3) {
                v2 = !v2;
                continue;
            }
            if (v6 == '\'' && !v2) {
                v3 = !v3;
                continue;
            }
            if (v2 || v3) continue;
            if (v6 == '(') {
                ++v1;
                continue;
            }
            if (v6 != ')') continue;
            v1 += -1;
        }
        return v1;
    }

    private static Set<String> extractIdentifiers(String param0) {
        HashSet<String> v1 = new HashSet<String>();
        Pattern v2 = Pattern.compile("\\b([a-zA-Z_][a-zA-Z0-9_]*)\\b");
        Matcher v3 = v2.matcher(param0);
        while (v3.find()) {
            String v4 = v3.group(1);
            if (GradleConfigMigrator.isMapLiteral(v4)) continue;
            v1.add(v4);
        }
        return v1;
    }

    private static boolean isMapLiteral(String param0) {
        int v1 = -1;
        switch (param0.hashCode()) {
            case 97434231: {
                if (!param0.equals("files")) break;
                v1 = 0;
                break;
            }
            case 3143036: {
                if (!param0.equals("file")) break;
                v1 = 1;
                break;
            }
            case 103663699: {
                if (!param0.equals("mapOf")) break;
                v1 = 2;
                break;
            }
            case -8875619: {
                if (!param0.equals("classpath")) break;
                v1 = 3;
                break;
            }
            case 3357: {
                if (!param0.equals("if")) break;
                v1 = 4;
                break;
            }
            case 3116345: {
                if (!param0.equals("else")) break;
                v1 = 5;
                break;
            }
            case 101577: {
                if (!param0.equals("for")) break;
                v1 = 6;
                break;
            }
            case 113101617: {
                if (!param0.equals("while")) break;
                v1 = 7;
                break;
            }
            case -1140683591: {
                if (!param0.equals("buildscript")) break;
                v1 = 8;
                break;
            }
            case 503774505: {
                if (!param0.equals("dependencies")) break;
                v1 = 9;
                break;
            }
            case 2113732968: {
                if (!param0.equals("repositories")) break;
                v1 = 10;
                break;
            }
            case 116513: {
                if (!param0.equals("val")) break;
                v1 = 11;
                break;
            }
            case 99333: {
                if (!param0.equals("def")) break;
                v1 = 12;
                break;
            }
            case 3569038: {
                if (!param0.equals("true")) break;
                v1 = 13;
                break;
            }
            case 97196323: {
                if (!param0.equals("false")) break;
                v1 = 14;
            }
        }
        switch (v1) {
            case 0:
            case 1:
            case 2:
            case 3:
            case 4:
            case 5:
            case 6:
            case 7:
            case 8:
            case 9:
            case 10:
            case 11:
            case 12:
            case 13:
            case 14: {
                return true;
            }
        }
        return false;
    }

    private final boolean hasLegacyKey(String param1, Map<String, String> param2) {
        Set<String> v3 = GradleConfigMigrator.extractIdentifiers(param1);
        for (String v5 : v3) {
            String v6 = param2.get(v5);
            if (v6 == null || !this.isDashoAndroidJar(v6)) continue;
            return true;
        }
        return false;
    }

    private final boolean isDashoAndroidJar(String param1) {
        return param1.contains("dasho-android") && param1.contains(".jar");
    }

    @Override
    public boolean hasReleaseBlock(List<String> param1) {
        if (param1 == null) {
            return false;
        }
        int v2 = param1.size();
        boolean v3 = false;
        boolean v4 = false;
        boolean v5 = false;
        boolean v6 = false;
        int v7 = 0;
        HashMap<String, String> v8 = new HashMap<String, String>();
        String v9 = null;
        StringBuilder v10 = new StringBuilder();
        for (int v12 = 0; !(v12 >= v2 || v5 && v4); ++v12) {
            String v13 = param1.get(v12);
            String v14 = HtmlTextUtils.stripProtocolPrefix(HtmlTextUtils.nullToEmpty(v13)).trim();
            if (v3) {
                String v16;
                String v15;
                v7 += StringUtils.indexOfChar(v14, '{') - StringUtils.indexOfChar(v14, '}');
                if (v9 != null) {
                    v10.append(" ").append(v14);
                    int v11 = GradleConfigMigrator.countQuotes(v10.toString());
                    if (v11 == 0) {
                        v8.put(v9, v10.toString());
                        v9 = null;
                        v10 = new StringBuilder();
                    }
                } else if (v14.contains("val ") && v14.contains("=") && !v13.trim().startsWith("//") && (v15 = GradleConfigMigrator.extractValue(v14)) != null && (v16 = GradleConfigMigrator.splitAssignment(v14)) != null) {
                    int v17 = GradleConfigMigrator.countQuotes(v16);
                    if (v17 > 0) {
                        v9 = v15;
                        v10.append(v16);
                    } else if (v17 == 0) {
                        v8.put(v15, v16);
                    }
                }
                if (!v5) {
                    v15 = v14.toLowerCase(Locale.ROOT);
                    if (v14.startsWith("flatDir ") && v15.contains("dasho")) {
                        this.insertRepository(param1, v12, HtmlTextUtils.leadingWhitespace(v13));
                        v5 = true;
                        continue;
                    }
                    if (v14.startsWith("maven") && v14.contains("maven.preemptive.com")) {
                        v5 = true;
                        continue;
                    }
                }
                if (!v4 && v14.startsWith("classpath")) {
                    if (v14.contains("com.preemptive:dasho")) {
                        v15 = this.getBuildScript();
                        param1.set(v12, HtmlTextUtils.leadingWhitespace(v13) + String.format("classpath 'com.preemptive.dasho:dasho-android:%s'", v15 == null ? "1.5.+" : v15) + GradleConfigMigrator.detectGradleVersion((String)v15));
                        v4 = true;
                        continue;
                    }
                    if (v14.contains("com.preemptive.dasho:dasho-android")) {
                        v4 = true;
                        continue;
                    }
                } else if (!v4 && v14.startsWith("classpath") && this.hasLegacyKey(v14, v8)) {
                    v4 = true;
                }
                if (v7 != 0) continue;
                v3 = false;
                v8.clear();
                v9 = null;
                v10 = new StringBuilder();
                continue;
            }
            if (v14.startsWith("buildscript")) {
                v3 = true;
                if (!v14.contains("{")) continue;
                ++v7;
                continue;
            }
            if (!v14.startsWith("plugins")) continue;
            v6 = true;
        }
        if (!v4 && !v5 && v6) {
            return true;
        }
        return v4 && v5;
    }

    @Override
    public boolean containsLine(List<String> param1, String param2) {
        if (param1 == null) {
            return false;
        }
        LineMatch v3 = new LineMatch(param2);
        new ProjectScopeScanner(param1, v3).scan();
        int v4 = v3.start;
        if (v3.end == -1 && v4 != -1) {
            param1.add(v4 + 1, HtmlTextUtils.leadingWhitespace(param1.get(v4)) + "apply plugin: 'com.preemptive.dasho.android'");
        }
        return v4 != -1;
    }

    private final void insertRepository(List<String> param1, int param2, String param3) {
        int v4 = GradleConfigMigrator.findLineIndex(param1, (int)param2);
        if (v4 == -1) {
            param1.set(param2, param3 + "maven { url 'https://maven.preemptive.com/' }");
        } else {
            param1.remove(param2);
            param1.add(v4 - 1, param3 + "maven { url 'https://maven.preemptive.com/' }");
        }
    }

    private static class LineMatch
    implements DiagnosticReporter {
        private final String line;
        private int start = -1;
        private int end = -1;

        public LineMatch(String param1) {
            this.line = param1;
        }

        @Override
        public boolean matches(int param1, String param2, String param3) {
            if (!StringUtils.contains(this.line, param3)) {
                return false;
            }
            if (this.start == -1 && GradleProjectFiles.detectTypeFromText(param2) != GradleProjectFiles.GradleModuleType.UNKNOWN) {
                this.start = param1;
            }
            if (this.end == -1 && DASHO_PLUGIN_PATTERN.matcher(param2).matches()) {
                this.end = param1;
            }
            return false;
        }
    }
}
