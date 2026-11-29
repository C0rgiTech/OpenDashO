package com.preemptive.dasho.engine;

import com.preemptive.dasho.android.dex.instructions.AndroidToolRunner;
import com.preemptive.dasho.android.dex.AnnotationValueCollector;
import com.preemptive.dasho.support.io.ArchiveType;
import com.preemptive.dasho.gui.controls.ClassModelInfo;
import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.support.io.DashoInstallation;
import com.preemptive.dasho.support.io.DirectoryCopier;
import com.preemptive.dasho.project.rules.FileLibraryEntry;
import com.preemptive.dasho.gui.controls.GroupNodeRef;
import com.preemptive.dasho.gui.controls.InfoModule;
import com.preemptive.dasho.support.io.JarFileReference;
import com.preemptive.dasho.support.io.JarProcessor;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.support.collections.MutableBoolean;
import com.preemptive.dasho.project.rules.PathMapConfig;
import com.preemptive.dasho.app.PlatformUtils;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.bytecode.analysis.SupertypeResolver;
import com.preemptive.dasho.bytecode.analysis.TypeHierarchyResolver;
import com.preemptive.exception.DashOException;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.jar.JarEntry;
import java.util.jar.JarInputStream;
import java.util.stream.Collectors;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.ModuleVisitor;
import org.objectweb.asm.RecordComponentVisitor;

public final class LibraryScanner
implements Iterable<InfoModule> {
    public final TreeSet<InfoModule> classes = new TreeSet();
    public final TreeSet<GroupNodeRef> packages = new TreeSet();
    private final LogPrintStream logStream;
    private final ProjectConfig classPath;
    private final AndroidToolRunner librarySet;
    private final SupertypeResolver library;
    private String name;

    public SupertypeResolver getLibrary() {
        return this.library;
    }

    public LibraryScanner(LogPrintStream param1, ProjectConfig param2, ClassResolver param3) {
        this.logStream = param1;
        this.classPath = param2;
        this.librarySet = new AndroidToolRunner(PlatformUtils.getInstance(), param2, param1, DashoInstallation.getInstance());
        this.library = param3 == null ? null : new SupertypeResolver(new TypeHierarchyResolver(param3));
    }

    public boolean scan(File param1) {
        if (param1.exists()) {
            if (param1.canRead()) {
                if (param1.isFile()) {
                    ArchiveType v2 = ArchiveType.create(param1);
                    if (v2 == ArchiveType.APK) {
                        return this.scanDirectory(param1);
                    }
                    if (v2 == ArchiveType.AAB) {
                        return this.scanDirectory(param1);
                    }
                    return this.scanArchive(param1);
                }
                if (param1.isDirectory()) {
                    return this.scanFile(param1);
                }
            } else {
                this.logStream.println(param1.getPath() + " is not readable");
            }
        } else {
            this.logStream.println(param1.getPath() + " does not exist");
        }
        return false;
    }

    private final boolean scanFile(File param1) {
        final MutableBoolean v2 = new MutableBoolean();
        try {
            new DirectoryCopier(){

                @Override
                public void fileCopied(File param1, File param2) throws IOException {
                    if (param2.isFile()) {
                        if (param2.getName().equals("module-info.class")) {
                            InputStream v3 = Files.newInputStream(param2.toPath(), new OpenOption[0]);
                            ClassReader v4 = new ClassReader(v3);
                            ClassVisitor v5 = new ClassVisitor(589824){

                                @Override
                                public ModuleVisitor visitModule(String param1, int param2, String param3) {
                                    LibraryScanner.qualifyName(LibraryScanner.this, param1);
                                    return new ModuleVisitor(589824, super.visitModule(param1, param2, param3)){

                                        @Override
                                        public void visitEnd() {
                                            super.visitEnd();
                                        }
                                    };
                                }
                            };
                            v4.accept(v5, null, 0);
                        }
                        if (param2.getName().toLowerCase(Locale.ROOT).endsWith(".class")) {
                            this.parse(new BufferedInputStream(new FileInputStream(param2), 512), new ClassReferenceCollector(), 7, param2.getName());
                            v2.setValue(true);
                        }
                    }
                }
            }.copyFile(param1);
        }
        catch (IOException v3) {
            this.addError(v3);
        }
        return v2.isTrue();
    }

    private final boolean scanArchive(File param1) {
        try {
            new JarProcessor(){

                @Override
                public void processEntry(JarEntry param1) throws IOException {
                    if (param1.getName().equals("module-info.class")) {
                        ClassReader v2 = new ClassReader(this.openEntry(param1));
                        ClassVisitor v3 = new ClassVisitor(589824){

                            @Override
                            public ModuleVisitor visitModule(String param1, int param2, String param3) {
                                LibraryScanner.qualifyName(LibraryScanner.this, param1);
                                return new ModuleVisitor(589824, super.visitModule(param1, param2, param3)){

                                    @Override
                                    public void visitEnd() {
                                        super.visitEnd();
                                    }
                                };
                            }
                        };
                        v2.accept(v3, null, 0);
                    }
                }
            }.processStream(new JarInputStream((InputStream)new BufferedInputStream(new FileInputStream(param1), 512), false));
            return this.scanStream(new FileInputStream(param1));
        }
        catch (IOException v2) {
            this.addError(v2);
            return false;
        }
    }

    private final boolean scanStream(InputStream param1) throws IOException {
        final MutableBoolean v2 = new MutableBoolean();
        try {
            new JarProcessor(){
                public String entryName = null;

                public boolean acceptEntry(String param1) {
                    if (this.entryName == null && this.getManifest() != null && this.getManifest().getMainAttributes().getValue("Spring-Boot-Classes") != null) {
                        this.entryName = this.getManifest().getMainAttributes().getValue("Spring-Boot-Classes");
                    }
                    return this.entryName == null || param1.startsWith(this.getManifest().getMainAttributes().getValue("Spring-Boot-Classes").toLowerCase(Locale.ROOT));
                }

                @Override
                public void processEntry(JarEntry param1) throws IOException {
                    String v22;
                    if (!param1.isDirectory() && (v22 = param1.getName().toLowerCase(Locale.ROOT)).endsWith(".class") && this.acceptEntry(v22)) {
                        this.parse(this.openEntry(param1), new ClassReferenceCollector(), 7, param1.getName());
                        v2.setValue(true);
                    }
                }
            }.processStream(new JarInputStream((InputStream)new BufferedInputStream(param1, 512), false));
        }
        catch (IOException v3) {
            this.addError(v3);
        }
        return v2.isTrue();
    }

    private final boolean scanDirectory(File param1) {
        try {
            File v2 = this.librarySet.getParentDirectory(param1);
            if (v2 != null) {
                return this.scanArchive(v2);
            }
        }
        catch (DashOException v2) {
            this.addError(v2);
        }
        return false;
    }

    @Override
    public Iterator<InfoModule> iterator() {
        return this.classes.iterator();
    }

    public InfoModule getResource(String param1) {
        for (InfoModule v3 : this.classes) {
            if (!v3.name.equals(param1)) continue;
            return v3;
        }
        InfoModule v2 = new InfoModule(param1);
        this.classes.add(v2);
        return v2;
    }

    public GroupNodeRef findClass(String param1) {
        for (GroupNodeRef v3 : this.packages) {
            if (!v3.name.equals(param1)) continue;
            return v3;
        }
        GroupNodeRef v2 = new GroupNodeRef(param1);
        this.packages.add(v2);
        return v2;
    }

    public Collection<FileLibraryEntry> getEntries() {
        if (this.classPath == null) {
            return null;
        }
        return this.classPath.getPathMapValues();
    }

    public List<JarFileReference> getClassNames() {
        if (this.classPath == null) {
            return null;
        }
        PathMapConfig v1 = this.classPath.getPathMapConfig();
        if (v1 == null) {
            return null;
        }
        return v1.getInputPaths();
    }

    public ProjectConfig getClassPath() {
        return this.classPath;
    }

    private final void addError(Exception param1) {
        if (this.logStream.isDebugEnabled()) {
            this.logStream.printErrorException(param1);
        } else {
            this.logStream.print(param1.toString());
        }
    }

    public static /* synthetic */ String qualifyName(LibraryScanner param0, String param1) {
        param0.name = param1;
        return param1;
    }

    private class ClassReferenceCollector
    extends ClassVisitor {
        private ClassModelInfo annotationSink;
        private Set<String> referencedNames;

        public ClassReferenceCollector() {
            super(589824);
            this.referencedNames = new HashSet<String>();
        }

        @Override
        public void visit(int param1, int param2, String param3, String param4, String param5, String[] param6) {
            if (LibraryScanner.this.library != null) {
                LibraryScanner.this.library.linkSupertypes(new ClassName(param3), ClassName.createguy(param5), Arrays.stream(param6).map(ClassName::new).collect(Collectors.toList()));
            }
            String v7 = "";
            int v8 = param3.lastIndexOf(47);
            if (v8 >= 0) {
                param3 = param3.replace('/', '.');
                v7 = param3.substring(0, v8);
            }
            if (LibraryScanner.this.name != null && LibraryScanner.this.getClassPath().isKeepEnumNamesEnabled()) {
                if (!param3.equals("module-info")) {
                    LibraryScanner libraryScanner = LibraryScanner.this;
                    this.annotationSink = libraryScanner.getResource(libraryScanner.name).findMethod(v7).buildGroupNode(this.referencedNames, (short)param2, LibraryScanner.this.name + "." + param3, param3.substring(v8 + 1));
                }
                if (param3.equals("module-info")) {
                    LibraryScanner libraryScanner = LibraryScanner.this;
                    this.annotationSink = libraryScanner.getResource(libraryScanner.name).createMethod(this.referencedNames, (short)param2, LibraryScanner.this.name + "." + param3, param3.substring(v8 + 1));
                }
            } else {
                this.annotationSink = LibraryScanner.this.findClass(v7).buildGroupNode(this.referencedNames, (short)param2, param3, param3.substring(v8 + 1));
            }
        }

        @Override
        public AnnotationVisitor visitAnnotation(String param12, boolean param2) {
            this.referencedNames.add(ClassName.fromDescriptor(param12).getDottedName());
            return new AnnotationValueCollector(param1 -> this.referencedNames.add(ClassName.fromDescriptor(param1).getDottedName()));
        }

        @Override
        public FieldVisitor visitField(int param1, String param2, String param3, String param4, Object param5) {
            final HashSet<String> v6 = new HashSet<String>();
            this.annotationSink.addField(v6, (short)param1, param2, param3);
            return new FieldVisitor(589824){

                @Override
                public AnnotationVisitor visitAnnotation(String param12, boolean param2) {
                    v6.add(ClassName.fromDescriptor(param12).getDottedName());
                    return new AnnotationValueCollector(param1 -> v6.add(ClassName.fromDescriptor(param1).getDottedName()));
                }
            };
        }

        @Override
        public RecordComponentVisitor visitRecordComponent(String param1, String param2, String param3) {
            final HashSet v4 = new HashSet();
            this.annotationSink.markProcessed();
            return new RecordComponentVisitor(589824){

                @Override
                public AnnotationVisitor visitAnnotation(String param12, boolean param2) {
                    v4.add(ClassName.fromDescriptor(param12).getDottedName());
                    return new AnnotationValueCollector(param1 -> v4.add(ClassName.fromDescriptor(param1).getDottedName()));
                }
            };
        }

        @Override
        public MethodVisitor visitMethod(int param1, String param2, String param3, String param4, String[] param5) {
            final HashSet<String> v6 = new HashSet<String>();
            this.annotationSink.addMethod(v6, (short)param1, param2, param3);
            return new MethodVisitor(589824){

                @Override
                public AnnotationVisitor visitAnnotation(String param12, boolean param2) {
                    v6.add(ClassName.fromDescriptor(param12).getDottedName());
                    return new AnnotationValueCollector(param1 -> v6.add(ClassName.fromDescriptor(param1).getDottedName()));
                }
            };
        }
    }
}
