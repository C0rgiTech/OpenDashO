package com.preemptive.dasho;

import com.preemptive.dasho.AccessScope;
import com.preemptive.dasho.AnnotationExpression;
import com.preemptive.dasho.BooleanOption;
import com.preemptive.dasho.ClassMemberReference;
import com.preemptive.dasho.ClassMemberRegistry;
import com.preemptive.dasho.ClassModel;
import com.preemptive.dasho.ClassPathResourceEntry;
import com.preemptive.dasho.ConflictOption;
import com.preemptive.dasho.DoxClassEntry;
import com.preemptive.dasho.EnabledState;
import com.preemptive.dasho.ExcludeClass;
import com.preemptive.dasho.FieldReferenceItem;
import com.preemptive.dasho.FieldTypeProperty;
import com.preemptive.dasho.FileUtils;
import com.preemptive.dasho.HtmlTextUtils;
import com.preemptive.dasho.JavaTypeProperty;
import com.preemptive.dasho.JdkPreferenceSaver;
import com.preemptive.dasho.LibraryEntry;
import com.preemptive.dasho.LibraryFileLocation;
import com.preemptive.dasho.LibraryPathElement;
import com.preemptive.dasho.MemberDescriptor;
import com.preemptive.dasho.ObfuscationEntry;
import com.preemptive.dasho.ParsedMethodDescriptor2;
import com.preemptive.dasho.PatternMatcher;
import com.preemptive.dasho.Project;
import com.preemptive.dasho.ProjectConfig;
import com.preemptive.dasho.ResourceBundleHelper;
import com.preemptive.dasho.RuleSetProvider;
import com.preemptive.dasho.StringUtils;
import com.preemptive.dasho.UserMessageListener;
import com.preemptive.dasho.WarArchive;
import com.preemptive.dasho.XmlDocument;
import com.preemptive.dasho.dox.model.LibraryType;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.Nullable;

public class ProjectAssembler
implements UserMessageListener {
    private final Project project = new Project();
    private final XmlDocument analyzerInstance;
    private final String lastMessage;
    private final UserMessageListener wizardCallback;

    public ProjectAssembler(XmlDocument param1, String param2, UserMessageListener param3) {
        this.analyzerInstance = param1;
        this.lastMessage = param2;
        this.wizardCallback = param3;
        this.project.setProjectFile(FileUtils.toCanonicalFileFromPath(param2));
    }

    @Override
    public void setAnalyzerInstance(String param1) {
        this.wizardCallback.setAnalyzerInstance(param1);
    }

    @Override
    public void handleException(Exception param1) {
        this.wizardCallback.handleException(param1);
    }

    public Project getProject() {
        return this.project;
    }

    public void setOutputDir(String param1) {
        this.setAnalyzerInstance("Updating output");
        this.project.setDirPath(param1);
        this.setAnalyzerInstance("\tOutput set to " + param1);
    }

    public void setDefaultOutput() {
        this.setOutputDir("obfuscated");
        this.project.setOutputForBoolean(false);
    }

    public void applyInputPath(Collection param1, Collection param2) {
        this.addInputValues(null, param1, param2, false);
    }

    public void addInputValues(String param12, Collection param2, Collection param3, boolean param4) {
        this.setAnalyzerInstance("Updating inputpath");
        if (param4) {
            List<String> v5 = this.collectInputFiles(this.project.getLocation(), param12, param2, param3);
            List<LibraryPathElement> v6 = this.project.getClassPathEntries();
            for (String v8 : v5) {
                LibraryPathElement v9 = new LibraryPathElement(v8, null);
                if (this.addInputPath(v8)) {
                    v9.setHandler(ResourceBundleHelper.getString("InputPathElementPropEditor.SpringBoot.text"));
                }
                if (v6.stream().anyMatch(param1 -> param1.getHandler().equalsIgnoreCase(v8))) continue;
                v6.add(v9);
            }
        } else {
            this.project.setClassPathEntriesForList(this.collectInputFiles(this.project.getLocation(), param12, param2, param3));
        }
        this.setAnalyzerInstance("Updating classpath");
        this.project.setEmptyClasspath(this.collectInputFiles(this.project.getPathelementOrDirOrJarLocation(), param12, param3, param2));
    }

    public boolean addInputPath(String param1) {
        ProjectConfig v2 = new ProjectConfig(this.project);
        String v3 = v2.getProperty(param1);
        File v4 = FileUtils.getFileOrNull(v2.getProjectFile(), v3);
        try {
            WarArchive v5 = new WarArchive(v4.getAbsoluteFile(), new ClassMemberRegistry(), true);
            v5.readEntries();
            return v5.isSpringBoot();
        }
        catch (IOException v5) {
            v5.printStackTrace();
            return false;
        }
    }

    public void applyEntryPoints(AccessScope param1) {
        if (param1 != null) {
            this.project.acceptRemovalExclude(param1);
        }
    }

    public void applyLibraryPaths(Collection<String> param1) {
        this.setAnalyzerInstance("Adding values to classpath");
        List<String> v2 = this.project.getPathelementOrDirOrJarLocation();
        for (String v4 : param1) {
            File v5 = new File(v4).getAbsoluteFile();
            if (v5.exists()) {
                v4 = this.resolveOutputFile(null, v5);
            }
            if (v2.contains(v4)) continue;
            v2.add(v4);
            this.setAnalyzerInstance("\tAdded " + v4);
        }
        this.project.setEmptyClasspath(v2);
    }

    private final List<String> collectInputFiles(List<String> param1, String param2, Collection param3, Collection param4) {
        XmlDocument v7;
        for (Object v6 : param3) {
            v7 = this.getAnalyzerName(v6);
            if (v7 == null || FileUtils.hasExtensionName(v6.toString(), ".apk")) {
                this.addInputEntry(param1, v6.toString());
                continue;
            }
            this.addInputFile(param1, param2, v7.getJarFile());
        }
        for (Object v6 : param4) {
            v7 = this.getAnalyzerName(v6);
            if (v7 == null) {
                this.removeInputEntry(param1, v6.toString());
                continue;
            }
            this.removeInputFile(param1, param2, v7.getJarFile());
        }
        return param1;
    }

    private final void removeInputFile(List param1, String param2, File param3) {
        if (param3 != null) {
            String v4 = this.resolveOutputFile(param2, param3);
            if (param1.remove(v4)) {
                this.setAnalyzerInstance("\tRemoved " + v4);
            }
            if (param1.remove(param3.getPath())) {
                this.setAnalyzerInstance("\tRemoved " + param3.getPath());
            }
        }
    }

    private final void addInputFile(List<String> param1, String param2, File param3) {
        String v4;
        if (param3 != null && !param1.contains(v4 = this.resolveOutputFile(param2, param3)) && !param1.contains(param3.getPath())) {
            param1.add(v4);
            this.setAnalyzerInstance("\tAdded " + v4);
        }
    }

    private final void removeInputEntry(List<String> param1, String param2) {
        if (param1.remove(param2)) {
            this.setAnalyzerInstance("\tRemoved " + param2);
        }
    }

    private final void addInputEntry(List<String> param1, String param2) {
        if (!param1.contains(param2)) {
            param1.add(param2);
            this.setAnalyzerInstance("\tAdded " + param2);
        }
    }

    private final XmlDocument getAnalyzerName(Object param1) {
        if (param1 == null) {
            return null;
        }
        if (param1 instanceof XmlDocument) {
            return (XmlDocument)param1;
        }
        if (param1 instanceof String) {
            return this.analyzerInstance.getElementById((String)param1);
        }
        throw new IllegalStateException(param1.getClass().getName());
    }

    public void applySourceSets(Collection<MemberDescriptor> param1, Collection<ClassMemberReference> param2, Collection<RuleSetProvider> param3) {
        this.applyOutputSettings(null, param1, param2, param3);
    }

    public void applyOutputSettings(String param1, Collection<MemberDescriptor> param2, Collection<ClassMemberReference> param3, Collection<RuleSetProvider> param4) {
        this.setAnalyzerInstance("Updating entry points");
        List<ObfuscationEntry> v5 = this.project.getMethodCallRemovals();
        List<DoxClassEntry> v6 = this.project.getEntryClassEntries();
        List<LibraryType> v7 = this.project.getLibraries();
        ArrayList<MemberDescriptor> v8 = new ArrayList<MemberDescriptor>(param2);
        v8.addAll(param3.stream().map(ClassMemberReference::getMemberReference).collect(Collectors.toList()));
        v8.addAll(param4.stream().flatMap(param0 -> param0.getReferences().stream()).collect(Collectors.toList()));
        for (MemberDescriptor v10 : v8) {
            if (v10 instanceof ParsedMethodDescriptor2) {
                this.applyExcludeEntries(v6, (ParsedMethodDescriptor2)v10);
                continue;
            }
            if (v10 instanceof ClassPathResourceEntry) {
                ProjectAssembler.applySupportEntries(v5, (ClassPathResourceEntry)v10);
                continue;
            }
            if (v10 instanceof LibraryFileLocation) {
                this.applyManifestEntries(param1, v7, (LibraryFileLocation)v10);
                continue;
            }
            if (v10 instanceof LibraryEntry) {
                this.applyResourceEntries(v7, (LibraryEntry)v10);
                continue;
            }
            if (v10 instanceof FieldReferenceItem) {
                this.applyLibraryEntries(v6, (FieldReferenceItem)v10);
                continue;
            }
            throw new IllegalStateException(v10.getClass().getName());
        }
        this.project.setEmpty(v5);
        this.project.setEntryClassEntries(v6);
        this.project.setLibraries(v7);
    }

    private static String joinPath(String param0, String param1) {
        return param0 == null || param0.length() == 0 ? param1 : param0 + param1;
    }

    private final String resolveOutputFile(String param1, File param2) {
        if (!param2.isAbsolute()) {
            return ProjectAssembler.joinPath(param1, param2.getPath());
        }
        return FileUtils.getRelativePathOrAbsolute(this.project.getDoxFile(), param2);
    }

    private final void applyManifestEntries(String param1, List param2, LibraryFileLocation param3) {
        String v4 = this.resolveOutputFile(param1, param3.getFile());
        Iterator v5 = param2.iterator();
        while (v5.hasNext()) {
            String v6 = Project.getJarPathForLibraryType((LibraryType)v5.next());
            if (!v6.equals(param3.getFile().getPath()) && !v6.equals(v4)) continue;
            return;
        }
        param2.add(this.project.getPathDirPathJar(v4, false));
        this.setAnalyzerInstance("\tAdded " + param3.toString());
    }

    private final void applyResourceEntries(List param1, LibraryEntry param2) {
        Iterator v3 = param1.iterator();
        while (v3.hasNext()) {
            String v4 = Project.getJarPathForLibraryType((LibraryType)v3.next());
            if (!v4.equals(param2.getLibraryName())) continue;
            return;
        }
        param1.add(this.project.getPathJarPathDir(param2.getLibraryName(), param2.isRequiredLibrary(), param2.isOptionalLibrary()));
    }

    private static void applySupportEntries(List param0, ClassPathResourceEntry param1) {
        ObfuscationEntry v2 = param1.getClassFileEntry();
        if (v2 == null) {
            v2 = new ObfuscationEntry(param1.getClassName(), param1.modifiers, param1.getMemberName(), param1.getDescriptor(), false, param1.isStatic(), param1.directory);
        }
        if (!param0.contains(v2)) {
            param0.add(v2);
        }
    }

    private static ClassModel createPathElement(List param0, String param1, String param2, boolean param3) {
        for (Object v5o : param0) {
            ClassModel v5 = (ClassModel)v5o;
            BooleanOption v6 = v5.asBooleanOption();
            if (!v5.getName().equals(param1) || !ProjectAssembler.isProjectFile(param2, v5.getJavaType()) || v5.isInterface() || v6 != null && v6.isOptionEnabled() != param3) continue;
            return v5;
        }
        return null;
    }

    private final void applyLibraryEntries(List param1, FieldReferenceItem param2) {
        ClassModel v3 = ProjectAssembler.createPathElement(param1, param2.getClassName(), param2.getMemberName(), param2.isRequired());
        if (v3 == null) {
            v3 = this.project.createEntryClassEntry(null, param2.getClassName(), HtmlTextUtils.emptyToNull(param2.getMemberName()), null, false, param2.isRequired(), param2.isStatic());
            param1.add(v3);
        }
        FieldTypeProperty v4 = null;
        for (Object v6o : v3.getEntries()) {
            PatternMatcher v6 = (PatternMatcher)v6o;
            FieldTypeProperty v7;
            if (!(v6 instanceof FieldTypeProperty) || !(v7 = (FieldTypeProperty)v6).getName().equals(param2.memberName) || !ProjectAssembler.isProjectFile(param2.getDescription(), v6.getJavaType())) continue;
            v4 = v7;
            break;
        }
        if (v4 == null) {
            v4 = v3.createField(param2.getDescription(), param2.owner, param2.memberName);
            ((EnabledState)((Object)v4)).setIncludeInherited(param2.isIncluded);
            this.setAnalyzerInstance("\tAdded " + param2.toString());
        }
    }

    private final void applyExcludeEntries(List param1, ParsedMethodDescriptor2 param2) {
        ClassModel v3 = ProjectAssembler.createPathElement(param1, param2.getClassName(), param2.getMemberName(), param2.isRequired());
        if (v3 == null) {
            v3 = this.project.createEntryClassEntry(null, param2.getClassName(), param2.getMemberName(), null, false, param2.isRequired(), param2.isStatic());
            param1.add(v3);
            if (param2.name == null) {
                this.setAnalyzerInstance("\tAdded " + param2.toString());
            }
        }
        if (param2.name != null) {
            JavaTypeProperty v4 = null;
            for (Object v6o : v3.getEntries()) {
            PatternMatcher v6 = (PatternMatcher)v6o;
                JavaTypeProperty v7;
                if (!(v6 instanceof JavaTypeProperty) || !(v7 = (JavaTypeProperty)v6).getName().equals(param2.name) || !v7.getSignature().equals(param2.descriptor.getParameters()) || !ProjectAssembler.isProjectFile(param2.getDisplayName(), v7.getJavaType())) continue;
                v4 = v7;
                break;
            }
            if (v4 == null) {
                v4 = v3.createMethod(param2.getDisplayName(), param2.owner, param2.name, param2.descriptor.getParameters());
                ((EnabledState)((Object)v4)).setIncludeInherited(param2.isStatic);
                this.setAnalyzerInstance("\tAdded " + param2.toString());
            }
        }
    }

    private static boolean isProjectFile(@Nullable String param0, @Nullable AnnotationExpression param1) {
        String v2 = null;
        if (param1 != null) {
            v2 = StringUtils.reverse(param1.getExpression());
        }
        return Objects.equals(v2, StringUtils.reverse(param0));
    }

    public void removeProjectFile(String param1) {
        this.project.setJDKHome(param1);
        this.project.setUseJDKHome(true);
        JdkPreferenceSaver.saveJdk(this.project);
    }

    public void applyFlagSets(Set<String> param1, Set<String> param2) {
        ArrayList<ExcludeClass> v3 = new ArrayList<ExcludeClass>();
        for (String v5 : param1) {
            v3.add(this.project.createGlobalExclude("", v5, null, false, true));
        }
        for (String v5 : param2) {
            v3.add(this.project.createGlobalExclude("", v5, null, true, true));
        }
        this.project.setGlobalProcessingExclude(v3);
    }

    public void addProjectFileConflict(ConflictOption param1) throws IOException {
        File v2 = this.project.getProjectDirectory();
        if (param1 == ConflictOption.REPLACE_OPTION && v2.exists()) {
            FileUtils.createBackup(v2);
            this.setAnalyzerInstance("Replacing " + v2.getPath());
        }
        if (param1 == ConflictOption.NO_CONFLICT_OPTION) {
            this.setAnalyzerInstance("Creating " + v2.getPath());
        }
        this.project.resetToDefaults();
        this.project.setProperty();
    }

    public void saveProject() throws IOException {
        this.setAnalyzerInstance("Saving " + this.project.getProjectDirectory().getPath());
        this.project.setProperty();
    }
}

