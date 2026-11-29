package com.preemptive.dasho.gui.wizard;

import com.preemptive.dasho.support.io.DashoInstallation;
import com.preemptive.dasho.support.io.FileUtilities;
import com.preemptive.dasho.support.text.HtmlTextUtils;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.Pair;
import com.preemptive.dasho.app.PlatformUtils;
import com.preemptive.dasho.app.PluginVersion;
import com.preemptive.dasho.app.licensing.ProductInfo;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.support.logging.UserMessageListener;
import com.preemptive.exception.DashOError;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public abstract class AndroidGradleWizard
extends SupportJarWizard {
    public static final Pattern ANDROID_RELEASE_PATTERN = Pattern.compile("^android\\s*\\{\\s*buildTypes\\s*\\{\\s*release\\s*\\{\\s*proguardFile.*'library-rules.pro'.*$");
    private static final Pattern ANDROID_BUILD_TYPES_PATTERN = Pattern.compile(".*android.*\\{.*buildTypes.*\\{.*release.*\\{.*proguardFile.*");
    private Map projectData;
    private boolean androidProject = false;
    private String buildScriptPath;
    private static final Pattern QUOTE_PATTERN = Pattern.compile("([\\\\'])");
    private static final List<Pair<PluginVersion, GradleConfig>> gradleConfigs;

    public AndroidGradleWizard(UserMessageListener param1, ProductInfo param2) {
        super(param1, param2);
    }

    public void setProjectData(Map param1) {
        this.projectData = param1;
    }

    public boolean isAndroidProject() {
        return this.androidProject;
    }

    public String getBuildScript() {
        return this.buildScriptPath;
    }

    public void copyGitIgnore(File param1, File param2) throws IOException {
        List<String> v6;
        File v4;
        File v5;
        Iterator<File> v3 = Arrays.asList(param1, param2).iterator();
        while (!(!v3.hasNext() || (v5 = new File(v4 = v3.next(), ".gitignore")).exists() && this.appendRules(v5, v6 = Files.readAllLines(v5.toPath(), StandardCharsets.UTF_8)))) {
        }
    }

    public void writeLibraryRules(File param1) throws IOException {
        File v2 = new File(param1, "library-rules.pro");
        if (v2.exists()) {
            return;
        }
        InputStream v3 = this.getClass().getResourceAsStream("/com/preemptive/resources/library-rules.pro");
        Throwable v4 = null;
        try {
            FileUtilities.writeStream(v3, v2);
            if (v3 == null) return;
        }
        catch (Throwable v5) {
            try {
                v4 = v5;
                throw v5;
            }
            catch (Throwable v6) {
                if (v3 == null) throw v6;
                if (v4 != null) {
                    try {
                        v3.close();
                        throw v6;
                    }
                    catch (Throwable v7) {
                        v4.addSuppressed(v7);
                    }
                    throw v6;
                } else {
                    v3.close();
                }
                throw v6;
            }
        }
        v3.close();
        return;
    }

    private final boolean appendRules(File param1, List<String> param2) throws IOException {
        if (param2 == null) {
            return false;
        }
        for (String v4 : param2) {
            if (!v4.contains(".dasho/")) continue;
            return true;
        }
        param2.add("");
        param2.add("# DashO Cache Directory");
        param2.add(".dasho/");
        this.appendRules(param1, param2);
        return true;
    }

    public String getKotlinVersion() {
        DashoInstallation v1 = DashoInstallation.getInstance();
        File v2 = v1.getHomeDirectory();
        if (v2 == null) {
            throw new DashOError("Internal error");
        }
        boolean v3 = v1.setHomeDirectory(v2);
        if (!v3) {
            this.androidProject = false;
        }
        String v4 = v2.getPath();
        v4 = PlatformUtils.getInstance().isWindows() ? v4.replace('\\', '/') : v4;
        return String.format("%shome %s // %s", v3 ? "// " : "", this.quote(v4), "for more information about DashO Home see the User Guide");
    }

    public String getSearchVersion() {
        return String.format("%ssearchVersion \"%d\"", this.isAndroidProject() ? "" : "// ", this.entryPoints.getMajorVersion());
    }

    private final String quote(String param1) {
        return "'" + QUOTE_PATTERN.matcher(param1).replaceAll("\\\\$1") + "'";
    }

    public abstract boolean hasReleaseBlock(List<String> var1);

    public abstract boolean containsLine(List<String> var1, String var2);

    public void patchBuildScript(File param1, File param2, boolean param3, boolean param4) throws IOException {
        boolean v5 = false;
        List<String> v6 = null;
        if (!param3) {
            this.setAnalyzerInstance("Did not find Gradle buildscript, looking in parent directory.");
            if (param2 != null && param2.exists() && this.hasReleaseBlock(v6 = Files.readAllLines(param2.toPath(), StandardCharsets.UTF_8))) {
                param3 = true;
                v5 = true;
            }
            if (!param3) {
                String v7 = param2 != null && param2.exists() ? param2.getName() : "build.gradle";
                throw new IOException("The Wizard was not able to locate the buildscript section of " + v7 + ". You may need to manually incorporate the DashO Gradle Plugin for Android.");
            }
        }
        if (!param4) {
            this.setAnalyzerInstance("Did not find where to apply the DashO Gradle Plugin for Android, looking in parent directory.");
            if (param2 != null && param2.exists()) {
                if (v6 == null) {
                    v6 = Files.readAllLines(param2.toPath(), StandardCharsets.UTF_8);
                }
                if (this.containsLine(v6, param1.getName())) {
                    param4 = true;
                    v5 = true;
                }
            }
            if (!param4) {
                throw new IOException("The Wizard was not able to determine where to apply the DashO Gradle Plugin for Android. You may need to manually configure the plugin.");
            }
        }
        if (v5) {
            this.appendRules(param2, v6);
        }
    }

    public boolean containsAnyPattern(Pattern param1, List<String> param2, String ... param3) {
        if (param2 == null) {
            return false;
        }
        for (String v5 : param2) {
            if (!param1.matcher(v5 = HtmlTextUtils.stripProtocolPrefix(v5).trim()).matches()) continue;
            return false;
        }
        param2.addAll(Arrays.asList(param3));
        return true;
    }

    public String buildReleaseBlock(List<String> param1) {
        StringBuilder v2 = new StringBuilder();
        for (String v4 : param1) {
            v2.append(HtmlTextUtils.stripProtocolPrefix(v4));
        }
        return ANDROID_BUILD_TYPES_PATTERN.matcher(v2.toString()).matches() ? "android { buildTypes { release { proguardFile 'library-rules.pro' } } }" : "android { buildTypes { release { proguardFiles getDefaultProguardFile('proguard-android.txt'), 'library-rules.pro' } } }";
    }

    public static int findLineIndex(@NonNull List<String> param0, int param1) {
        int v2 = 1;
        if (param1 <= 0 || param1 >= param0.size()) {
            return -1;
        }
        for (int v3 = param1; v3 < param0.size(); ++v3) {
            String v4 = HtmlTextUtils.stripProtocolPrefix(HtmlTextUtils.nullToEmpty(param0.get(v3))).trim();
            if ((v2 += StringUtils.indexOfChar(v4, '{') - StringUtils.indexOfChar(v4, '}')) == 0) {
                return v3;
            }
            if (v2 >= 0) continue;
            return -1;
        }
        return -1;
    }

    private static PluginVersion createVersion(int param0, int param1) {
        return new PluginVersion(param0, param1, -1, -1, null);
    }

    public void refresh() {
        PluginVersion v1 = ProjectWizardPage.getAgpPluginVersion(this.projectData);
        if (v1 == null) {
            return;
        }
        GradleConfig v2 = null;
        for (Pair<PluginVersion, GradleConfig> v4 : gradleConfigs) {
            if (v1.compareTo(v4.getLeft()) < 0) break;
            v2 = v4.getRight();
        }
        if (v2 == null) {
            throw new DashOError("The Android integration requires Android Gradle Plugin version 3.2.0 or later. Please upgrade your project to use at least version 3.2.0 and try again.");
        }
        this.androidProject = v2.present;
        this.buildScriptPath = v2.configText;
    }

    public static String detectGradleVersion(String param0) {
        return param0 == null ? " // Could not detect Android Gradle Plugin version, assuming at least version 3.3.0 is being used" : "";
    }

    static {
        ArrayList<Pair<PluginVersion, GradleConfig>> v0 = new ArrayList<Pair<PluginVersion, GradleConfig>>();
        v0.add(Pair.createc9y(AndroidGradleWizard.createVersion(3, 2), new GradleConfig("1.0.+", true)));
        v0.add(Pair.createc9y(AndroidGradleWizard.createVersion(3, 3), new GradleConfig("1.4.+", false)));
        v0.add(Pair.createc9y(AndroidGradleWizard.createVersion(7, 4), new GradleConfig("1.5.+", false)));
        gradleConfigs = Collections.unmodifiableList(v0);
    }

    private static class GradleConfig {
        public final String configText;
        public final boolean present;

        public GradleConfig(String param1, boolean param2) {
            this.configText = param1;
            this.present = param2;
        }
    }
}
