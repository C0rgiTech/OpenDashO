package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.gui.wizard.AndroidGradleWizard;
import com.preemptive.dasho.support.logging.DiagnosticReporter;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.android.GradleBuildTypesParser;
import com.preemptive.dasho.android.GradleProjectCallVisitor;
import com.preemptive.dasho.android.GradleProjectFiles;
import com.preemptive.dasho.support.text.HtmlTextUtils;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.app.licensing.ProductInfo;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.rules.ProjectScopeScanner;
import com.preemptive.dasho.gui.wizard.ProjectWizardPage;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.engine.TaskProgressReporter;
import com.preemptive.dasho.support.logging.UserMessageListener;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.JOptionPane;

public class GradleBuildScriptPatcher
extends AndroidGradleWizard {
    private static final Pattern dashoBlockPattern = Pattern.compile("^dasho\\s*\\{.*$");

    public GradleBuildScriptPatcher(UserMessageListener param1, ProductInfo param2) {
        super(param1, param2);
    }

    public Object finish(Map param1) {
        TaskProgressReporter.reportError(Messages.NEW_PROJECT_WIZARD_DASH_O_GRADLE_PLUGIN_FOR_ANDROID);
        this.setProjectData(param1);
        this.refresh();
        String v2 = ProjectWizardPage.getInputNameFromMap(param1);
        File v3 = new File(v2);
        File v4 = v3.getParentFile();
        try {
            this.writePatchedScript(v3, v4, ProjectWizardPage.isAndroidLibraryProjectFlag(param1));
            this.deleteOldProjectDox(v3);
            if (ProjectWizardPage.isAndroidLibraryProjectFlag(param1)) {
                this.writeLibraryRules(v3);
            }
            this.copyGitIgnore(v3, v4);
        }
        catch (Exception v5) {
            JOptionPane.showMessageDialog(null, "Error integrating DashO. Please see the Console for details.", "Error", 0);
            this.handleException(v5);
        }
        return this;
    }

    public static String buildDashoBlock(boolean param0) {
        if (param0) {
            return "android { buildTypes { getByName(\"release\") { isMinifyEnabled = true } } }";
        }
        return "android { buildTypes { release { minifyEnabled true } } }";
    }

    private final void writePatchedScript(File param1, File param2, boolean param3) throws IOException {
        boolean v12;
        boolean v11;
        File v4 = GradleProjectFiles.findBuildFile(param1);
        if (v4 == null) {
            throw new IOException("Could not find build.gradle or build.gradle.kts in " + param1);
        }
        String v5 = GradleProjectFiles.readFileText(param1);
        List<String> v6 = Files.readAllLines(v4.toPath(), StandardCharsets.UTF_8);
        File v7 = null;
        if (param2 != null) {
            v7 = GradleProjectFiles.findBuildFile(param2);
        }
        GradleBuildTypesParser v8 = new GradleBuildTypesParser("release");
        new GradleProjectCallVisitor(v5, v8).reset();
        boolean v9 = this.hasReleaseBlock(v6);
        boolean v10 = this.containsLine(v6, null);
        boolean bl = v11 = !v8.hasMinifyEnabled();
        if (v11) {
            v6.add("");
            v12 = "build.gradle.kts".equals(v4.getName());
            v6.add(GradleBuildScriptPatcher.buildDashoBlock(v12));
        }
        v12 = false;
        if (param3) {
            v12 = this.containsAnyPattern(ANDROID_RELEASE_PATTERN, v6, new String[]{"", this.buildReleaseBlock(v6)});
        }
        boolean v13 = this.containsAnyPattern(dashoBlockPattern, v6, new String[]{"", "dasho {", "    // debug false", "    // doxFilename \"project.dox\"", "    // enabledBuildVariants \"release\"", "    // excludeFromProtection null //See docs for details", "    " + this.getKotlinVersion(), "    // javaOptions \"-Xmx1024M\", \"-Xms512M\" //Normally has no default values", "    // libraryAssetDirs //See docs for details", "    // libraryResourceDirs //See docs for details", "    " + this.getSearchVersion(), "    // verbose false", "}"});
        if (v9 || v10 || v13 || v11 || v12) {
            this.writeSupportJar(v4, v6);
        }
        this.patchBuildScript(param1, v7, v9, v10);
    }

    private final void deleteOldProjectDox(File param1) throws IOException {
        this.resultFile = new File(param1, "project.dox");
        if (this.resultFile.exists()) {
            FileUtils.createBackup(this.resultFile);
            if (!this.resultFile.delete()) {
                throw new IOException("Failed to delete old project.dox.");
            }
            this.setAnalyzerInstance("Replacing " + this.resultFile.getPath());
        }
        Project v2 = new Project(this.resultFile);
        v2.setSeInputSeOutput();
        v2.setProperty();
    }

    private static String extractKey(String param0) {
        Pattern v1 = Pattern.compile("val\\s+(\\w+)\\s*=");
        Matcher v2 = v1.matcher(param0);
        if (v2.find()) {
            return v2.group(1);
        }
        return null;
    }

    private static String extractValue(String param0) {
        int v1 = param0.indexOf("=");
        if (v1 == -1) {
            return null;
        }
        return param0.substring(v1 + 1).trim();
    }

    private static int countParentheses(String param0) {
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

    private static Set<String> collectBlockKeys(String param0) {
        HashSet<String> v1 = new HashSet<String>();
        Pattern v2 = Pattern.compile("\\b([a-zA-Z_][a-zA-Z0-9_]*)\\b");
        Matcher v3 = v2.matcher(param0);
        while (v3.find()) {
            String v4 = v3.group(1);
            if (GradleBuildScriptPatcher.isReservedKey(v4)) continue;
            v1.add(v4);
        }
        return v1;
    }

    private static boolean isReservedKey(String param0) {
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

    private final boolean isTaskConfigured(String param1, Map<String, String> param2) {
        Set<String> v3 = GradleBuildScriptPatcher.collectBlockKeys(param1);
        for (String v5 : v3) {
            String v6 = param2.get(v5);
            if (v6 == null || !this.containsDashoTask(v6)) continue;
            return true;
        }
        return false;
    }

    private final boolean containsDashoTask(String param1) {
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
        for (int v12 = 0; v12 < v2; ++v12) {
            String v13 = param1.get(v12);
            String v14 = HtmlTextUtils.stripProtocolPrefix(HtmlTextUtils.nullToEmpty(v13)).trim();
            if (v3) {
                int v17;
                String v162;
                String v152;
                if (v14.contains("{")) {
                    ++v7;
                }
                if (v14.contains("}")) {
                    v7 += -1;
                }
                if (v9 != null) {
                    v10.append(" ").append(v14);
                    int v11 = GradleBuildScriptPatcher.countParentheses(v10.toString());
                    if (v11 == 0) {
                        v8.put(v9, v10.toString());
                        v9 = null;
                        v10 = new StringBuilder();
                    }
                } else if (v14.contains("val ") && v14.contains("=") && !v13.trim().startsWith("//") && (v152 = GradleBuildScriptPatcher.extractKey(v14)) != null && (v162 = GradleBuildScriptPatcher.extractValue(v14)) != null) {
                    v17 = GradleBuildScriptPatcher.countParentheses(v162);
                    if (v17 > 0) {
                        v9 = v152;
                        v10.append(v162);
                    } else if (v17 == 0) {
                        v8.put(v152, v162);
                    }
                }
                if (!v5 && (v14.startsWith("maven") || v14.startsWith("jcenter()"))) {
                    v5 = true;
                    int v15 = GradleBuildScriptPatcher.findLineIndex(param1, v12);
                    if (v15 == -1) {
                        if (!v14.toLowerCase(Locale.ROOT).contains("maven.preemptive.com")) {
                            param1.add(v12, HtmlTextUtils.leadingWhitespace(v13) + "maven { url 'https://maven.preemptive.com/' }");
                            ++v2;
                            ++v12;
                        }
                    } else {
                        boolean v16 = false;
                        for (v17 = v12; v17 < v15; ++v17) {
                            if (!HtmlTextUtils.stripProtocolPrefix(HtmlTextUtils.nullToEmpty(param1.get(v17))).toLowerCase(Locale.ROOT).contains("maven.preemptive.com")) continue;
                            v16 = true;
                            break;
                        }
                        if (!v16) {
                            param1.add(v15, HtmlTextUtils.leadingWhitespace(v13) + "maven { url 'https://maven.preemptive.com/' }");
                            ++v2;
                            v12 = v15;
                        }
                    }
                } else if (!v4 && v14.startsWith("classpath") && v14.contains("com.preemptive") && v14.contains("dasho-android")) {
                    v4 = true;
                } else if (!v4 && v14.startsWith("classpath") && v14.contains("com.android.tools.build") && v14.contains("gradle")) {
                    v4 = true;
                    if (param1.size() <= v12 + 1 || !param1.get(v12 + 1).toLowerCase(Locale.ROOT).contains("com.preemptive")) {
                        v152 = this.getBuildScript();
                        param1.add(v12 + 1, HtmlTextUtils.leadingWhitespace(v13) + String.format("classpath 'com.preemptive.dasho:dasho-android:%s'", v152 == null ? "1.5.+" : v152) + GradleBuildScriptPatcher.detectGradleVersion((String)v152));
                        ++v2;
                        ++v12;
                    }
                } else if (!v4 && v14.startsWith("classpath") && this.isTaskConfigured(v14, v8)) {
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
        ScriptToken v3 = new ScriptToken(param2);
        new ProjectScopeScanner(param1, v3).scan();
        int v4 = v3.depth;
        if (v4 >= 0 && v4 < param1.size()) {
            if (v3.inDashoBlock) {
                if (!param1.get(v4 + 1).contains("id 'com.preemptive.dasho.android'")) {
                    param1.add(v4 + 1, HtmlTextUtils.leadingWhitespace(param1.get(v4)) + "id 'com.preemptive.dasho.android'");
                }
            } else if (!param1.get(v4 + 1).contains("apply plugin: 'com.preemptive.dasho.android'")) {
                param1.add(v4 + 1, HtmlTextUtils.leadingWhitespace(param1.get(v4)) + "apply plugin: 'com.preemptive.dasho.android'");
            }
            return true;
        }
        return false;
    }

    private static class ScriptToken
    implements DiagnosticReporter {
        private final String text;
        private int depth = -1;
        private boolean inDashoBlock = false;

        public ScriptToken(String param1) {
            this.text = param1;
        }

        @Override
        public boolean matches(int param1, String param2, String param3) {
            if (!StringUtils.contains(this.text, param3)) {
                return false;
            }
            GradleProjectFiles.GradleModuleType v4 = GradleProjectFiles.detectTypeFromText(param2);
            if (v4 != GradleProjectFiles.GradleModuleType.UNKNOWN) {
                this.depth = param1;
                this.inDashoBlock = v4.isLibrary();
                return true;
            }
            return false;
        }
    }
}
