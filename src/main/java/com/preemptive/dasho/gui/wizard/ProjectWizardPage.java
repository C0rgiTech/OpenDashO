package com.preemptive.dasho.gui.wizard;

import com.preemptive.dasho.bytecode.model.ClassMemberReference;
import com.preemptive.dasho.project.rules.ConflictOption;
import com.preemptive.dasho.support.io.DocumentFileType;
import com.preemptive.dasho.gui.controls.FileChooserHelper;
import com.preemptive.dasho.bytecode.model.MemberDescriptor;
import com.preemptive.dasho.app.PluginVersion;
import com.preemptive.dasho.project.rules.RuleSetProvider;
import com.preemptive.dasho.project.xml.XmlDocument;
import com.preemptive.exception.DashOError;
import java.awt.Component;
import java.io.File;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;
import org.netbeans.spi.wizard.Wizard;
import org.netbeans.spi.wizard.WizardPage;
import org.netbeans.spi.wizard.WizardPanelNavResult;

public class ProjectWizardPage
extends WizardPage {
    public ProjectWizardPage(String param1, String param2) {
        super(param1, param2);
    }

    public static File getWorkingDirectory(Map param0) {
        return (File)param0.get("cwd");
    }

    private static ConflictOption checkProjectFileConflict(String param0, boolean param1) {
        Object[] v2 = new String[2];
        v2[1] = "Cancel";
        v2[0] = param1 ? "Replace Project Files" : "Replace Project File";
        String v3 = param1 ? "Existing Project Files" : "Project File Exists";
        int v4 = JOptionPane.showOptionDialog(null, param0, v3, 2, 2, null, v2, v2[0]);
        return ConflictOption.fromDialogResult(v4);
    }

    public File getWorkingDirectoryFromStore() {
        return (File)this.getWizardData("cwd");
    }

    public void setWorkingDirectory(File param1) {
        this.putWizardData("cwd", param1);
    }

    public static String getInputNameFromMap(Map param0) {
        return (String)param0.get("inputName");
    }

    public String getInputName() {
        return (String)this.getWizardData("inputName");
    }

    public XmlDocument getAnalyzerInstance() {
        return (XmlDocument)this.getWizardData("analyzerInstance");
    }

    public static XmlDocument getAnalyzerInstanceFromMap(Map param0) {
        return (XmlDocument)param0.get("analyzerInstance");
    }

    public void setAnalyzerInstance(XmlDocument param1) {
        this.putWizardData("analyzerInstance", param1);
    }

    public List<String> getInputList() {
        return (List)this.getWizardData("inputList");
    }

    public static List<String> getInputListFromMap(Map param0) {
        return (List)param0.get("inputList");
    }

    public void setProjectFileConflict(ConflictOption param1) {
        this.putWizardData("projectFileConflict", (Object)param1);
    }

    public static ConflictOption getProjectFileConflictFromMap(Map param0) {
        return (ConflictOption)((Object)param0.get("projectFileConflict"));
    }

    public ConflictOption getProjectFileConflict() {
        return (ConflictOption)((Object)this.getWizardData("projectFileConflict"));
    }

    public void setInputList(List<String> param1) {
        this.putWizardData("inputList", param1);
    }

    public List<String> getSupportList() {
        return (List)this.getWizardData("supportList");
    }

    public static List<String> getSupportListFromMap(Map<?, ?> param0) {
        return (List)param0.get("supportList");
    }

    public void setSupportList(List<String> param1) {
        this.putWizardData("supportList", param1);
    }

    public List<XmlDocument> getSelectedJars() {
        return ProjectWizardPage.getSelectedJarsFromMap(this.getWizardDataMap());
    }

    public static List<XmlDocument> getSelectedJarsFromMap(Map<?, ?> param0) {
        return (List)param0.get("selectedJars");
    }

    public void setSelectedJars(List<XmlDocument> param1) {
        this.putWizardData("selectedJars", param1);
    }

    public List<MemberDescriptor> getAnnotationEntryPoints() {
        return ProjectWizardPage.getEntryPointsFromMap(this.getWizardDataMap());
    }

    public Collection<ClassMemberReference> getAnnotationFrameworks() {
        return ProjectWizardPage.getAnnotationEntryPointsFromMap(this.getWizardDataMap());
    }

    public static Collection<ClassMemberReference> getAnnotationEntryPointsFromMap(Map<?, ?> param0) {
        return (Collection)param0.get("annotationEntryPoints");
    }

    public Collection<RuleSetProvider> getEntryPoints() {
        return ProjectWizardPage.getAnnotationFrameworksFromMap(this.getWizardDataMap());
    }

    public static Collection<RuleSetProvider> getAnnotationFrameworksFromMap(Map<?, ?> param0) {
        return (Collection)param0.get("annotationFrameworks");
    }

    public static List<MemberDescriptor> getEntryPointsFromMap(Map<?, ?> param0) {
        return (List)param0.get("entryPoints");
    }

    public static String getJdkHome(Map<?, ?> param0) {
        return (String)param0.get("jdkHome");
    }

    public void setJdkHomeValid(boolean param1) {
        this.putWizardData("jdkHomeValid", param1);
    }

    public void setEntryPoints(List<MemberDescriptor> param1) {
        this.putWizardData("entryPoints", param1);
    }

    public void setAnnotationEntryPoints(Collection<ClassMemberReference> param1) {
        this.putWizardData("annotationEntryPoints", param1);
    }

    public void setAnnotationFrameworks(Collection<RuleSetProvider> param1) {
        this.putWizardData("annotationFrameworks", param1);
    }

    public void enableAndroidSystemFlag() {
        this.putWizardData("androidSystemFlag", Boolean.FALSE);
    }

    public void disableAndroidSystemFlag() {
        this.putWizardData("androidSystemFlag", Boolean.TRUE);
    }

    public boolean isAndroidSystemFlag() {
        return ProjectWizardPage.isFlagSet("androidSystemFlag", this.getWizardDataMap());
    }

    public void setAndroidLibraryProjectFlag(boolean param1) {
        this.putWizardData("androidLibraryProjectFlag", param1);
    }

    public static boolean isAndroidLibraryProjectFlag(Map param0) {
        return ProjectWizardPage.isFlagSet("androidLibraryProjectFlag", param0);
    }

    public String getProjectFileName() {
        String v1 = (String)this.getWizardData("projectFileName");
        if (v1 == null || v1.length() == 0) {
            v1 = (String)this.getWizardData("defaultProjectFileName");
        }
        return v1;
    }

    public static String getProjectFileNameFromMap(Map param0) {
        String v1 = (String)param0.get("projectFileName");
        if (v1 == null) {
            return null;
        }
        return v1.toLowerCase().endsWith(".dox") ? v1 : v1 + ".dox";
    }

    public void setDefaultProjectFileName(String param1) {
        this.putWizardData("defaultProjectFileName", param1);
    }

    public static String getOutDirName(Map param0) {
        return (String)param0.get("outDirName");
    }

    public static String getAndroidDoxFile(Map param0) {
        String v1 = (String)param0.get("androidDoxFile");
        if (v1 == null || v1.trim().isEmpty()) {
            v1 = "project.dox";
        }
        return v1;
    }

    public void reportError(Throwable param1) {
        if (param1 == null) {
            this.setProblem("Unknown exception");
        } else {
            this.setProblem(param1.getClass().getName() + ": " + param1.getLocalizedMessage());
        }
    }

    public void setAgpPluginVersion(PluginVersion param1) {
        this.putWizardData("agpPluginVersion", param1);
    }

    public static PluginVersion getAgpPluginVersion(Map param0) {
        if (param0 == null) {
            return null;
        }
        var v1 = param0.get("agpPluginVersion");
        if (v1 == null) {
            return null;
        }
        if (!(v1 instanceof PluginVersion)) {
            throw new DashOError("Unexpected type in Wizard Data");
        }
        return (PluginVersion)v1;
    }

    public WizardPanelNavResult storeAndFinish(String param1, Map param2, Wizard param3, boolean param4, String param5, boolean param6) {
        if (param4) {
            String v7 = param5 + (param6 ? " contains project files. \nWould you like to replace them?" : " already exists. \nWould you like to replace the file?\nThe original file will be backed up.");
            ConflictOption v8 = ProjectWizardPage.checkProjectFileConflict(v7, param6);
            this.setProjectFileConflict(v8);
            if (this.getProjectFileConflict() == ConflictOption.CANCEL_OPTION || this.getProjectFileConflict() == ConflictOption.CLOSED_OPTION) {
                return WizardPanelNavResult.REMAIN_ON_PAGE;
            }
        } else {
            this.setProjectFileConflict(ConflictOption.NO_CONFLICT_OPTION);
        }
        return super.allowFinish(param1, param2, param3);
    }

    private final File confirmProjectFile(String param1, File param2, DocumentFileType param3, boolean param4, boolean param5) {
        File v6 = FileChooserHelper.chooseFileWithOverwriteCheck(param1, param2, param3, null, param4, param5, (Component)((Object)this));
        if (v6 != null) {
            this.setWorkingDirectory(v6.getParentFile());
        }
        return v6;
    }

    public String resolveInputPath(String param1, String param2, DocumentFileType param3) {
        File v4 = FileChooserHelper.chooseOpenFile(param1, param3, new File(param2), (Component)((Object)this));
        if (v4 == null) {
            return param2;
        }
        return v4.getPath();
    }

    public String resolveSupportPath(String param1, String param2, DocumentFileType param3) {
        File v4 = FileChooserHelper.chooseExistingFile(param1, new File(param2), param3, null, true, (Component)((Object)this));
        if (v4 == null) {
            return param2;
        }
        return v4.getPath();
    }

    public String resolveOutputPath(String param1, String param2, DocumentFileType param3) {
        File v4 = this.confirmProjectFile(param1, new File(param2), param3, false, false);
        if (v4 == null) {
            return param2;
        }
        return v4.getPath();
    }

    public String resolveEntryPointPath(String param1, String param2, DocumentFileType param3) {
        return this.resolveLibraryPath(param1, param2, param3, param2);
    }

    public String resolveLibraryPath(String param1, String param2, DocumentFileType param3, String param4) {
        File v5 = this.confirmProjectFile(param1, new File(param2), param3, true, false);
        if (v5 == null) {
            return param4;
        }
        return v5.getPath();
    }

    public File[] collectInputFiles(String param1, DocumentFileType param2, boolean param3) {
        return FileChooserHelper.chooseMultipleFiles(param1, null, param2, null, param3, (Component)((Object)this));
    }

    public static boolean equalsPath(String param0, String param1) {
        if (param0 == null) {
            return param1 != null;
        }
        return !param0.equals(param1);
    }

    public static boolean isFlagSet(String param0, Map param1) {
        var v2 = param1.get(param0);
        return v2 instanceof Boolean && (Boolean)v2 != false;
    }

    public void populateEntryPoints(XmlDocument param1, List<String> param2, List<String> param3) {
        if (param1.isIncludeJars()) {
            param2.add(param1.getJarFile().getName());
        }
        for (String v5 : param1.getDeclaredNames()) {
            XmlDocument v6 = param1.getElementById(v5);
            if (v6 != null && v6.isIncludeJars()) {
                param2.add(v5);
                continue;
            }
            param3.add(v5);
        }
    }
}
