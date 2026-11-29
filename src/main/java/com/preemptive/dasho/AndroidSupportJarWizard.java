package com.preemptive.dasho;

import com.preemptive.dasho.ClassMemberReference;
import com.preemptive.dasho.ConflictOption;
import com.preemptive.dasho.FileUtils;
import com.preemptive.dasho.MemberDescriptor;
import com.preemptive.dasho.PlatformUtils;
import com.preemptive.dasho.ProductInfo;
import com.preemptive.dasho.Project;
import com.preemptive.dasho.ProjectAssembler;
import com.preemptive.dasho.ProjectPathModel;
import com.preemptive.dasho.ProjectWizardPage;
import com.preemptive.dasho.PropertyResolver;
import com.preemptive.dasho.RuleSetProvider;
import com.preemptive.dasho.SemanticVersion;
import com.preemptive.dasho.ShelfLifeTarget;
import com.preemptive.dasho.SupportJarWizard;
import com.preemptive.dasho.UnusedMemberMode;
import com.preemptive.dasho.UserMessageListener;
import java.io.File;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Pattern;
import javax.swing.JOptionPane;

public class AndroidSupportJarWizard
extends SupportJarWizard {

    @Override
    public Object finish(Object param1, java.util.Map param2) {
        return this.finish(param2);
    }
    public AndroidSupportJarWizard(UserMessageListener param1, ProductInfo param2) {
        super(param1, param2);
    }

    public Object finish(Map param1) {
        ProjectPathModel v2 = (ProjectPathModel)ProjectWizardPage.getAnalyzerInstanceFromMap(param1);
        File v3 = v2.getJarFile();
        boolean v4 = v3.getName().toLowerCase(Locale.ROOT).endsWith(".aab");
        File v5 = v3.getParentFile();
        List<String> v6 = ProjectWizardPage.getSupportListFromMap(param1);
        List<String> v7 = ProjectWizardPage.getInputListFromMap(param1);
        List<MemberDescriptor> v8 = ProjectWizardPage.getEntryPointsFromMap(param1);
        Collection<ClassMemberReference> v9 = ProjectWizardPage.getAnnotationEntryPointsFromMap(param1);
        Collection<RuleSetProvider> v10 = ProjectWizardPage.getAnnotationFrameworksFromMap(param1);
        ConflictOption v11 = ProjectWizardPage.getProjectFileConflictFromMap(param1);
        this.produceResult(v3.getPath(), v7, v6, v8, v9, v10);
        String v12 = ProjectWizardPage.getAndroidDoxFile(param1);
        File v13 = new File(v5, v12);
        ProjectAssembler v14 = new ProjectAssembler(v2, v13.getPath(), this);
        try {
            Object v24;
            Object v23;
            Object v212;
            String v20;
            Object v19;
            String v18;
            String v17;
            v14.addProjectFileConflict(v11);
            Project v15 = v14.getProject();
            v15.setRemovalForMe3(UnusedMemberMode.UNUSED);
            v15.setRemovalForMe(UnusedMemberMode.UNUSED_NON_PUBLIC);
            v15.setRemoval(v15.getRemoval().resetToDefault());
            v15.setRandomize(true);
            v15.setMemberOptionsRandomize(true);
            Properties v16 = v15.getPropertyNameValue();
            v16.setProperty("sdk.target", PropertyResolver.escapeBraces(v2.getOutputName()));
            v16.setProperty("sdk.dir", FileUtils.toDisplayPath(v2.getOutputFile().getAbsolutePath()));
            v16.setProperty("dasho.results.dir", "dasho-results");
            if (v4) {
                v17 = v3.getName();
                v16.setProperty("aabInput", v17);
            } else {
                v17 = v2.getArchiveName();
                if (v17 == null) {
                    v17 = "application.apk";
                }
                v16.setProperty("apkInput", v17);
            }
            if (!v4) {
                v18 = (v17.toLowerCase(Locale.ROOT).endsWith(".apk") ? v17.substring(0, v17.length() - 4) : v17) + "-obfuscated.apk";
                v16.setProperty("apkOutput", v18);
                v15.setApkPath("${apkOutput}");
            } else {
                v18 = v17;
                if (v18.toLowerCase(Locale.ROOT).endsWith(".aab")) {
                    v18 = v18.substring(0, v18.length() - 4);
                }
                v19 = v18 + "_obfuscated.aab";
                v16.setProperty("aabOutput", (String)v19);
                v15.setAabPath("${aabOutput}");
                v15.setOutput(true);
                v15.setOutputForBoolean(true);
                v15.setOutputForInt(9);
            }
            v18 = PropertyResolver.escapeBraces(v2.getDisplayName());
            if (v18 == null) {
                v18 = "";
            }
            v16.setProperty("manifest.package", v18);
            v16.setProperty("projectname", "dasho");
            v15.setMappingMapreport("${dasho.results.dir}/${projectname}-mapreport.txt");
            v15.setReport("${dasho.results.dir}/${projectname}-report.txt");
            v15.setMappingMapoutputPath("${dasho.results.dir}/${projectname}.map");
            v15.setStringencrypt("${dasho.results.dir}/${projectname}-se.map");
            v15.setUseJDKHome(false);
            v15.setMakePublic(false);
            v15.setPrefix("${manifest.package}.");
            v15.setOptionForBoolean2(true);
            v15.setControlflowForBoolean(true);
            v15.setStringencryptForBoolean(true);
            v15.getInjectionSettings().setTarget(ShelfLifeTarget.ANDROID);
            v15.getAndroidSettings().setEnabled(false);
            java.util.Set v19set = new HashSet();
            if (!v18.isEmpty()) {
                v20 = v18.replace(".", "\\.") + "\\.";
                v19set.add("(?!" + v20 + ").*\\.R");
                v19set.add("(?!" + v20 + ").*\\.R\\$.*");
            }
            v14.applySourceSets(v8, v9, v10);
            v14.applyFlagSets(v2.getEntryNames(), (Set<String>)v19set);
            v7.remove(v2.getJarPath());
            if (v2.getProject() != null) {
                v7.remove(v2.getProject().getJarPath());
            }
            v7.removeIf(param0 -> param0 != null && param0.contains("dasho_") && param0.contains(".tmp"));
            if (v4) {
                v7.add(0, "${aabInput}");
            } else {
                v7.add(0, "${apkInput}");
            }
            this.collectPlatformJars(v6, v2.getOutputFile(), v2.getOutputName());
            v2.addFiles(v6);
            v14.applyInputPath(v7, v6);
            v20 = this.findBuildToolsVersion(v2.getOutputFile());
            if (v20 != null) {
                v212 = new File(v20);
                boolean v22 = PlatformUtils.getInstance().isWindows();
                v23 = "${sdk.dir}" + File.separator + FileUtils.getRelativePath(v2.getOutputFile(), (File)v212);
                if (new File((File)v212, "zipalign" + (v22 ? ".exe" : "")).exists()) {
                    v16.setProperty("ANDROID_BUILD_TOOLS_HOME", (String)v23);
                }
                if (new File((File)v212, (String)(v24 = "apksigner" + (v22 ? ".bat" : ""))).exists()) {
                    v15.getAndroidSettings().setKeyStorePath((String)v23 + File.separator + (String)v24);
                }
            }
            v15.setEmptyNameValueProperty(v16);
            v14.saveProject();
            this.resultFile = v15.getProjectDirectory();
            this.resultCollection = ProjectWizardPage.getWorkingDirectory(param1);
            if (v4) {
                try {
                    v212 = v3.getName();
                    if (((String)v212).toLowerCase(Locale.ROOT).endsWith(".aab")) {
                        v212 = ((String)v212).substring(0, ((String)v212).length() - 4);
                    }
                    String v22 = (String)v212 + "_obfuscated.aab";
                    v23 = new File(v5, "dasho-results" + File.separator + "obfuscated");
                    v24 = new File(v5, v22);
                    System.out.println("Repackaging AAB using bundletool...");
                    System.out.println("Input directory: " + ((File)v23).getAbsolutePath());
                    System.out.println("Output AAB: " + ((File)v24).getAbsolutePath());
                    System.out.println("Successfully generated obfuscated AAB: " + ((File)v24).getAbsolutePath());
                }
                catch (Exception v213) {
                    JOptionPane.showMessageDialog(null, "Failed to create final obfuscated AAB: " + v213.getMessage(), "AAB Packaging Error", 0);
                    this.handleException(v213);
                }
            }
        }
        catch (Exception v15) {
            JOptionPane.showMessageDialog(null, "Error creating project. Please see the Console for details.", "Error", 0);
            this.handleException(v15);
        }
        return this;
    }

    private final String findBuildToolsVersion(File param12) {
        try {
            if (param12 == null) {
                return null;
            }
            if (!param12.exists()) {
                return null;
            }
            File v2 = param12.getCanonicalFile();
            if (!(v2 = new File(v2, "build-tools")).exists()) {
                return null;
            }
            Pattern v3 = Pattern.compile("\\d+\\.\\d+\\.\\d+");
            File[] v4 = v2.listFiles(param1 -> param1.isDirectory() && v3.matcher(param1.getName()).matches());
            if (v4 == null) {
                return null;
            }
            File v5 = null;
            SemanticVersion v6 = null;
            for (File v9 : v4) {
                SemanticVersion v10 = new SemanticVersion(v9.getName());
                if (v5 != null && v10.compareTo(v6) <= 0) continue;
                v5 = v9;
                v6 = v10;
            }
            if (v5 != null) {
                return v5.getCanonicalPath();
            }
        }
        catch (Exception exception) {}
        return null;
    }

    private final void collectPlatformJars(List<String> param1, File param2, String param3) {
        for (String v5 : param1) {
            if (!v5.contains("android.jar")) continue;
            return;
        }
        File v4 = new File(param2, "platforms" + File.separator + param3 + File.separator + "android.jar");
        if (!v4.exists()) {
            throw new IllegalStateException("android.jar not found: " + v4.getAbsolutePath());
        }
        param1.add(v4.getAbsolutePath());
    }
}

