package com.preemptive.dasho.gui.wizard;

import com.preemptive.dasho.support.io.ArchiveType;
import com.preemptive.dasho.bytecode.model.ClassMemberReference;
import com.preemptive.dasho.bytecode.analysis.ClassMemberRegistry;
import com.preemptive.dasho.project.rules.ConflictOption;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.support.io.JmodFileArchive;
import com.preemptive.dasho.bytecode.model.MemberDescriptor;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.app.PlatformUtils;
import com.preemptive.dasho.app.licensing.ProductInfo;
import com.preemptive.dasho.project.model.ProjectAssembler;
import com.preemptive.dasho.project.rules.PropertyResolver;
import com.preemptive.dasho.engine.TaskProgressReporter;
import com.preemptive.dasho.engine.optimize.UnusedMemberMode;
import com.preemptive.dasho.support.logging.UserMessageListener;
import com.preemptive.dasho.support.io.WarArchive;
import com.preemptive.dasho.project.xml.XmlDocument;
import com.preemptive.dasho.dox.model.EntryClassesType;
import com.preemptive.dasho.dox.model.EntryFieldType;
import com.preemptive.dasho.dox.model.EntryMethodType;
import com.preemptive.dasho.dox.model.FieldType;
import com.preemptive.dasho.dox.model.MethodType;
import com.preemptive.dasho.dox.model.RemovalExcludeClassesType;
import com.preemptive.dasho.dox.model.RenamingClassesType;
import com.preemptive.dasho.dox.model.SupertypeClassesType;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import javax.swing.JOptionPane;

public class SpringProjectWizard
extends SupportJarWizard {

    private WarArchive project;
    private final List<XmlDocument> inputEntries = new ArrayList<XmlDocument>();
    private final List<XmlDocument> excludedEntries = new ArrayList<XmlDocument>();
    private final List<String> propertyFiles = new ArrayList<String>();
    private final Set<MemberDescriptor> referencedClasses = new TreeSet<MemberDescriptor>();
    private String projectName;
    private File outputDirectory;
    private String templateName;

    public SpringProjectWizard(UserMessageListener param1, ProductInfo param2) {
        super(param1, param2);
    }

    public Object finish(Map param1) {
        this.project = (WarArchive)ProjectWizardPage.getAnalyzerInstanceFromMap(param1);
        if (this.project.isSpringBoot()) {
            if (ArchiveType.create(this.project.getJarFile()).equals((Object)ArchiveType.WAR)) {
                TaskProgressReporter.reportError(Messages.NEW_PROJECT_WIZARD_SPRING_BOOT_WAR);
            } else {
                TaskProgressReporter.reportError(Messages.NEW_PROJECT_WIZARD_SPRING_BOOT_JAR);
            }
        } else {
            TaskProgressReporter.reportError(Messages.NEW_PROJECT_WIZARD_WAR);
        }
        this.outputDirectory = FileUtils.toCanonicalFileFromPath(ProjectWizardPage.getOutDirName(param1));
        if (!this.outputDirectory.exists()) {
            if (this.outputDirectory.mkdirs()) {
                this.setAnalyzerInstance("Created " + this.outputDirectory.getPath());
            } else {
                throw new RuntimeException("Could not create " + this.outputDirectory.getPath());
            }
        }
        this.inputEntries.addAll(ProjectWizardPage.getSelectedJarsFromMap(param1));
        this.addPropertyFiles(param1);
        this.collectReferencedClasses(param1);
        String v2 = ProjectWizardPage.getInputNameFromMap(param1);
        this.projectName = new File(v2).getName();
        int v3 = this.projectName.indexOf(46);
        if (v3 >= 0) {
            this.projectName = this.projectName.substring(0, v3);
        }
        this.templateName = ProjectWizardPage.getJdkHome(param1);
        this.produceResult(v2, this.inputEntries, this.excludedEntries, this.referencedClasses, Collections.emptySet(), Collections.emptySet());
        this.createProject(param1);
        this.resultCollection = ProjectWizardPage.getWorkingDirectory(param1);
        return this;
    }

    private final void createProject(Map param1) {
        ProjectAssembler v2 = new ProjectAssembler(this.project, new File(this.outputDirectory, this.projectName + ".dox").getPath(), this);
        ConflictOption v3 = ProjectWizardPage.getProjectFileConflictFromMap(param1);
        File v4 = this.project.getJarFile();
        String v5 = v4.getName();
        try {
            v2.addProjectFileConflict(v3);
            v2.getProject().setRemovalForMe(UnusedMemberMode.UNUSED);
            int v6 = v5.lastIndexOf(".");
            String v7 = "{obfuscated}";
            if (v6 > 0) {
                v7 = v5.substring(0, v6) + "-obfuscated" + v5.substring(v6);
            }
            if (ArchiveType.create(v4).equals((Object)ArchiveType.WAR)) {
                v2.getProject().setWarPath(v7);
            } else {
                v2.getProject().setJarPath(v7);
            }
            v2.addInputValues("${input}" + File.separator, this.inputEntries, this.excludedEntries, true);
            v2.applyLibraryPaths(this.propertyFiles);
            v2.applyOutputSettings("${input}" + File.separator, this.referencedClasses, Collections.emptySet(), Collections.emptySet());
            if (this.project.isSpringBoot()) {
                String v8 = this.project.getMainAttributes().getValue("Start-Class");
                String v9 = "";
                v9 = v8.lastIndexOf(".") > 0 ? v8.substring(0, v8.lastIndexOf(".")).replace(".", "\\.") + ".*" : "\\.*";
                v2.getProject().setEntryClassEntriesForList(this.createEntryClasses(v9));
                v2.getProject().setClassesExcludelist(this.createRemovalExcludes(v9));
                v2.getProject().setOptionClassesExcludelistKeeppackagesClassOptions(this.createRenamingRules(v9));
                v2.getProject().setValueClassesExcludelist(this.createSupertypeClasses(v9));
            }
            v2.removeProjectFile(this.templateName);
            v2.saveProject();
            this.resultFile = v2.getProject().getProjectDirectory();
        }
        catch (Exception v6) {
            JOptionPane.showMessageDialog(null, "Error creating project.  Please see the Console for details.", "Error", 0);
            this.handleException(v6);
        }
    }

    private final void addPropertyFiles(Map param1) {
        if (ProjectWizardPage.getSupportListFromMap(param1) != null) {
            this.propertyFiles.addAll(ProjectWizardPage.getSupportListFromMap(param1));
        }
        PropertyResolver v2 = new PropertyResolver(PlatformUtils.getInstance());
        ArrayList<JmodFileArchive> v3 = new ArrayList<JmodFileArchive>();
        Iterator<String> v4 = this.propertyFiles.iterator();
        while (v4.hasNext()) {
            File v5 = FileUtils.getFileOrNull(this.outputDirectory, v2.getProperty(v4.next()));
            try {
                JmodFileArchive v6 = new JmodFileArchive(v5, new ClassMemberRegistry());
                v6.readEntries();
                v3.add(v6);
            }
            catch (IOException iOException) {}
        }
    }

    private final List<EntryClassesType> createEntryClasses(String param1) {
        ArrayList<EntryClassesType> v2 = new ArrayList<EntryClassesType>();
        EntryClassesType v3 = new EntryClassesType();
        v3.setRegex(Boolean.valueOf(true));
        v3.setRename(Boolean.valueOf(false));
        v3.setName(param1);
        v3.setAnnotations("org\\.springframework\\..*|(?:javax|jakarta)\\.persistence\\..*");
        EntryMethodType v4 = new EntryMethodType();
        v4.setSignature(".*");
        v4.setName(".*");
        v3.getMethodOrField().add(v4);
        EntryFieldType v5 = new EntryFieldType();
        v5.setName(".*");
        v3.getMethodOrField().add(v5);
        EntryClassesType v6 = new EntryClassesType();
        v6.setRegex(Boolean.valueOf(true));
        v6.setRename(Boolean.valueOf(true));
        v6.setName(param1);
        EntryMethodType v7 = new EntryMethodType();
        v7.setSignature(".*");
        v7.setAnnotations("org\\.springframework.*|javax\\.persistence.*|javax\\.persistence.*|jakarta\\.persistence.*");
        v7.setName(".*");
        EntryFieldType v8 = new EntryFieldType();
        v8.setAnnotations("org\\.springframework.*|javax\\.persistence.*|javax\\.persistence.*|jakarta\\.persistence.*");
        v8.setName(".*");
        v6.getMethodOrField().add(v7);
        v6.getMethodOrField().add(v8);
        v2.add(v3);
        v2.add(v6);
        return v2;
    }

    private final List<RemovalExcludeClassesType> createRemovalExcludes(String param1) {
        ArrayList<RemovalExcludeClassesType> v2 = new ArrayList<RemovalExcludeClassesType>();
        RemovalExcludeClassesType v3 = new RemovalExcludeClassesType();
        v3.setName(param1);
        v3.setAnnotations("org\\.springframework.*|javax\\.persistence.*|javax\\.persistence.*|jakarta\\.persistence.*");
        v3.setRegex(Boolean.valueOf(true));
        MethodType v4 = new MethodType();
        v4.setSignature(".*");
        v4.setName(".*");
        v3.getMethodOrField().add(v4);
        FieldType v5 = new FieldType();
        v5.setName(".*");
        v3.getMethodOrField().add(v5);
        RemovalExcludeClassesType v6 = new RemovalExcludeClassesType();
        v6.setName(".*");
        v6.setSupertype("org\\.springframework.*");
        v6.setRegex(Boolean.valueOf(true));
        v6.setSelectsClass(Boolean.valueOf(false));
        MethodType v7 = new MethodType();
        v7.setSignature(".*");
        v7.setName(".*");
        v7.setAnnotations("Override");
        v6.getMethodOrField().add(v7);
        v2.add(v3);
        v2.add(v6);
        return v2;
    }

    private final List<RenamingClassesType> createRenamingRules(String param1) {
        ArrayList<RenamingClassesType> v2 = new ArrayList<RenamingClassesType>();
        RenamingClassesType v3 = new RenamingClassesType();
        v3.setName(".*");
        v3.setSupertype("org\\.springframework\\.data\\.repository.*");
        v3.setRegex(Boolean.valueOf(true));
        v3.setExcludeclass(Boolean.valueOf(false));
        MethodType v4 = new MethodType();
        v4.setSignature(".*");
        v4.setName(".*");
        v4.setModifiers("!private");
        v3.getMethodOrField().add(v4);
        RenamingClassesType v5 = new RenamingClassesType();
        v5.setName(".*");
        v5.setSupertype("org\\.springframework.*");
        v5.setRegex(Boolean.valueOf(true));
        v5.setExcludeclass(Boolean.valueOf(false));
        MethodType v6 = new MethodType();
        v6.setName(".*");
        v6.setAnnotations("Override");
        v6.setSignature(".*");
        v5.getMethodOrField().add(v6);
        v2.add(v3);
        v2.add(v5);
        return v2;
    }

    private final List<SupertypeClassesType> createSupertypeClasses(String param1) {
        ArrayList<SupertypeClassesType> v2 = new ArrayList<SupertypeClassesType>();
        SupertypeClassesType v3 = new SupertypeClassesType();
        v3.setName(param1);
        v3.setAnnotations("org\\.springframework.*|javax\\.persistence.*|javax\\.persistence.*|jakarta\\.persistence.*");
        v3.setRegex(Boolean.valueOf(true));
        MethodType v4 = new MethodType();
        v4.setName(".*");
        v4.setSignature(".*");
        v3.getMethodOrField().add(v4);
        FieldType v5 = new FieldType();
        v5.setName(".*");
        v3.getMethodOrField().add(v5);
        v2.add(v3);
        return v2;
    }

    private final void collectReferencedClasses(Map<?, ?> param1) {
        this.project.clear();
        this.referencedClasses.addAll(this.project.getElementNames());
        for (XmlDocument xmlDocument : this.inputEntries) {
            xmlDocument.clear();
            this.referencedClasses.addAll(xmlDocument.getElementNames());
        }
        this.referencedClasses.addAll(ProjectWizardPage.getAnnotationEntryPointsFromMap(param1).stream().map(ClassMemberReference::getMemberReference).collect(Collectors.toList()));
        this.referencedClasses.addAll(ProjectWizardPage.getAnnotationFrameworksFromMap(param1).stream().flatMap(param0 -> param0.getReferences().stream()).collect(Collectors.toList()));
        XmlDocument.removeElements(this.referencedClasses);
        java.util.Iterator<MemberDescriptor> v2 = this.referencedClasses.iterator();
        block1: while (v2.hasNext()) {
            MemberDescriptor memberDescriptor = (MemberDescriptor)v2.next();
            if (memberDescriptor.getClassName() == null) continue;
            for (XmlDocument v5 : this.excludedEntries) {
                if (!v5.hasElement(memberDescriptor.getClassName())) continue;
                v2.remove();
                continue block1;
            }
        }
    }
}
