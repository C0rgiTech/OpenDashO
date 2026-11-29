package com.preemptive.dasho;

import com.preemptive.dasho.AabEntryFile;
import com.preemptive.dasho.ApkEntryFile;
import com.preemptive.dasho.ArchiveEntryVisitor;
import com.preemptive.dasho.ArchiveReader;
import com.preemptive.dasho.ArchiveType;
import com.preemptive.dasho.ClassFileSource;
import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.ClassReferenceImpl;
import com.preemptive.dasho.ExtensionFileFilter;
import com.preemptive.dasho.FileSystemArchive;
import com.preemptive.dasho.FileUtils;
import com.preemptive.dasho.JarFileReference;
import com.preemptive.dasho.JdkHomeLayout;
import com.preemptive.dasho.JmodSource;
import com.preemptive.dasho.JvmNameConstants;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PathMapConfig;
import com.preemptive.dasho.ProjectConfig;
import com.preemptive.dasho.UnsupportedFormatException;
import com.preemptive.dasho.ZipArchiveReader;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.DashOException;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.jar.Manifest;
import java.util.zip.ZipFile;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;

public abstract class AbstractClassArchive
implements Comparable<AbstractClassArchive> {
    public final LogPrintStream log;
    public final ProjectConfig configuration;
    public final File file;
    private final File rootFile;

    public static AbstractClassArchive open(LogPrintStream param0, ProjectConfig param1, File param2) throws DashOException {
        if (param2 == null) {
            throw new IllegalArgumentException();
        }
        if (!param2.exists()) {
            throw new DashOException(param2.getPath() + " cannot be located");
        }
        if (!param2.canRead()) {
            throw new DashOException(param2.getPath() + " is not readable");
        }
        ArchiveType v3 = ArchiveType.create(param2);
        switch (v3) {
            case DIRECTORY:
                return new FileSystemArchive(param0, param1, param2);
            case OTHER:
                return new ZipArchiveReader(param0, param1, param2, FileUtils.nullSafe(param2.listFiles(ExtensionFileFilter.JMOD_FILTER)));
            case JMOD:
                return new JmodSource(param0, param1, param2);
            case APK:
                return new ApkEntryFile(param0, param1, param2);
            case AAB:
                if (param1.getOutputDirectory() == null) {
                    param1.setOutputDirectory(param2);
                }
                return new AabEntryFile(param0, param1, param2);
            default:
                return new ArchiveReader(param0, param1, param2);
        }
    }

    public AbstractClassArchive(LogPrintStream param1, ProjectConfig param2, File param3) {
        this.log = param1;
        this.configuration = param2;
        this.file = FileUtils.getCanonicalFile(param3);
        this.rootFile = param3;
    }

    public File getFile() {
        return this.file;
    }

    public final File getRootFile() {
        return this.rootFile;
    }

    @Override
    public int compareTo(@NonNull AbstractClassArchive param1) {
        return this.file.getPath().compareTo(param1.file.getPath());
    }

    public abstract ZipFile getZipFile();

    public abstract char getPathSeparator();

    public abstract void close() throws IOException;

    public boolean acceptEntries(ArchiveEntryVisitor param1) throws DashOException {
        return this.acceptEntry(param1, true);
    }

    public abstract boolean acceptEntry(ArchiveEntryVisitor var1, boolean var2) throws DashOException;

    public boolean acceptEntry(ArchiveEntryVisitor param1, ClassFileSource param2, boolean param3) throws DashOException {
        if (this.isClassFileEntry(param2) && (!param2.isModuleInfo() || param3)) {
            param1.visitEntry(param2);
            return true;
        }
        return false;
    }

    public boolean isClassEntryName(String param1) {
        return param1.endsWith(".class");
    }

    public Manifest getManifest() {
        return null;
    }

    public abstract InputStream openEntry(String var1) throws IOException;

    public abstract void collectEntries(Map<ClassName, List<ClassName>> var1, Map<ClassName, ClassReferenceImpl> var2) throws DashOException;

    public boolean isClassFileEntry(ClassFileSource param1) {
        try (InputStream v2 = param1.openStream()) {
            byte[] v4 = new byte[4];
            int v5 = v2.read(v4);
            if (v5 == 4 && v4[0] == -54 && v4[1] == -2 && v4[2] == -70 && v4[3] == -66) {
                return true;
            }
        }
        catch (IOException v2) {
            this.log.printErrorException(v2);
        }
        throw new DashOError(param1.toString() + " is not a valid class file");
    }

    public String getEntryPath(String param1) {
        char v2 = this.getPathSeparator();
        boolean v3 = !param1.endsWith(".class");
        int v4 = param1.length() - (v3 ? 0 : 6);
        StringBuilder v5 = new StringBuilder(param1);
        int v6 = 0;
        while (true) {
            if (v6 >= v4) {
                if (v5.charAt(0) == v2) {
                    v5.deleteCharAt(0);
                }
                if (!v3) return v5.toString();
                v5.append(".class");
                return v5.toString();
            }
            char v7 = v5.charAt(v6);
            if (v7 == '.' || v7 == '/' || v7 == '\\') {
                v5.setCharAt(v6, v2);
            }
            ++v6;
        }
    }

    protected class AnnotationCollector
    implements ArchiveEntryVisitor {
        private final AbstractClassArchive archive;
        private final Map<ClassName, List<ClassName>> classReferences;
        private final Map<ClassName, ClassReferenceImpl> annotationTypes;
        private final boolean recursive;

        public AnnotationCollector(AbstractClassArchive param2, Map<ClassName, List<ClassName>> param3, Map<ClassName, ClassReferenceImpl> param4, ProjectConfig param5) {
            this.archive = param2;
            this.classReferences = param3;
            this.annotationTypes = param4;
            this.recursive = param5 != null && param5.isMappingDisabled();
        }

        @Override
        public void visitEntry(final ClassFileSource param1) throws DashOException {
            if (this.recursive && param1.getClassName().toLowerCase().startsWith("meta-inf/versions/")) {
                return;
            }
            AnnotationCollector annotationCollector = this;
            final Set<String> v2 = annotationCollector.getAnnotationTypeNames(AbstractClassArchive.this.configuration.getPathMapConfig());
            try {
                InputStream v3 = param1.openStream();
                Throwable v4 = null;
                try {
                        new ClassReader(v3).accept(new ClassVisitor(589824){
                            private ClassName className;

                            @Override
                            public void visit(int param12, int param2, String param3, String param4, String param5, String[] param6) {
                                this.className = new ClassName(param3);
                                ClassReferenceImpl v7 = (ClassReferenceImpl)AnnotationCollector.this.annotationTypes.get(this.className);
                                if (v7 == null) {
                                    AnnotationCollector.this.annotationTypes.put(this.className, new ClassReferenceImpl(AnnotationCollector.this.archive, this.className, param2, new String[0]));
                                    ClassName v8 = new ClassName(param3);
                                    AnnotationCollector.this.recordAnnotationType(v8, ClassName.createguy(param5));
                                    int v10 = param6.length;
                                    int v11 = 0;
                                    while (v11 < v10) {
                                        String v12 = param6[v11];
                                        AnnotationCollector.this.recordAnnotationType(v8, new ClassName(v12));
                                        ++v11;
                                    }
                                    return;
                                }
                                File v8 = ((AnnotationCollector)AnnotationCollector.this).archive.file;
                                File v9 = v7.getClassNode().file;
                                String v10 = param1.getClassName().toLowerCase();
                                if (v10.startsWith("meta-inf/versions/")) {
                                    return;
                                }
                                if (JdkHomeLayout.hasJmodsIn(v8) && JdkHomeLayout.hasJmodsIn(v9)) {
                                    return;
                                }
                                if (v2.contains(v8.getPath().toLowerCase(Locale.ROOT)) && v2.contains(v9.getPath().toLowerCase(Locale.ROOT))) {
                                    return;
                                }
                                if (AbstractClassArchive.this.configuration.isSignedJar()) return;
                                if (AbstractClassArchive.this.configuration.isKotlinProject()) return;
                                String v11 = param3.replace('/', '.');
                                if (param3.equals("module-info")) return;
                                AbstractClassArchive v12 = v7.getClassNode();
                                String v13 = String.format("Duplicate class %s in %s ignored; using version from %s", v11, AnnotationCollector.this.archive, v12);
                                AbstractClassArchive.this.log.printMessage(new UnsupportedFormatException(v13));
                            }

                            @Override
                            public AnnotationVisitor visitAnnotation(String param12, boolean param2) {
                                final ClassReferenceImpl v3 = (ClassReferenceImpl)AnnotationCollector.this.annotationTypes.get(this.className);
                                if (v3 != null) {
                                    v3.addInterface(ClassName.fromDescriptor(param12).getDottedName());
                                    return new AnnotationVisitor(589824){
                                        public boolean hasNestedValue;

                                        @Override
                                        public AnnotationVisitor visitAnnotation(String param1, String param2) {
                                            if (this.hasNestedValue) {
                                                v3.addInterface(ClassName.fromDescriptor(param2).getDottedName());
                                            }
                                            return super.visitAnnotation(param1, param2);
                                        }

                                        @Override
                                        public AnnotationVisitor visitArray(String param1) {
                                            if (param1.equals("value")) {
                                                this.hasNestedValue = true;
                                                return this;
                                            }
                                            return super.visitArray(param1);
                                        }
                                    };
                                }
                                return super.visitAnnotation(param12, param2);
                            }
                        }, 7);
                    }
                catch (Throwable v5) {
                    v4 = v5;
                    throw v5;
                }
                finally {
                    if (v3 != null) {
                        if (v4 != null) {
                            try {
                                v3.close();
                            }
                            catch (Throwable v7) {
                                v4.addSuppressed(v7);
                            }
                        }
                        else {
                            v3.close();
                        }
                    }
                }
            }
            catch (IllegalArgumentException illegalArgumentException) {
                throw new DashOException("Error reading " + param1.toString() + ":  Class Version Error.  Please recompile with a supported JDK or check for an update to DashO which supports the new version.");
            }
            catch (RuntimeException v3) {
                throw new RuntimeException("Error reading " + param1.toString(), v3);
            }
            catch (IOException v3) {
                throw new DashOException(v3);
            }
        }

        private final Set<String> getAnnotationTypeNames(PathMapConfig param1) {
            HashSet<String> v2 = new HashSet<String>();
            if (param1 == null) {
                return v2;
            }
            Iterator<JarFileReference> v3 = param1.getInputPaths().iterator();
            while (v3.hasNext()) {
                JarFileReference v4 = v3.next();
                Set<String> v5 = v4.getLibraryTypes();
                if (v5 == null || !v5.contains("BOOT")) continue;
                v2.add(v4.getLibraryFile().getPath().toLowerCase(Locale.ROOT));
            }
            return v2;
        }

        private final void recordAnnotationType(ClassName param1, ClassName param2) {
            if (param2 == null) return;
            if (JvmNameConstants.isJavaLangObject(param2.getInternalName())) {
                return;
            }
            List<ClassName> v3 = this.classReferences.get(param2);
            if (v3 == null) {
                v3 = new ArrayList<ClassName>();
                this.classReferences.put(param2, v3);
            }
            v3.add(param1);
        }
    }
}

