package com.preemptive.dasho.engine;

import com.preemptive.dasho.support.io.AbstractClassArchive;
import com.preemptive.dasho.bytecode.model.AbstractMemberInfo;
import com.preemptive.dasho.app.ApplicationScopeListener;
import com.preemptive.dasho.support.io.ArchiveEntryType;
import com.preemptive.dasho.support.io.ArchiveRepository;
import com.preemptive.dasho.engine.resources.AssetManagerClassRewriter;
import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.constantpool.ClassConstant2;
import com.preemptive.dasho.support.io.ClassFileSource2;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.bytecode.analysis.ClassMemberRegistry;
import com.preemptive.dasho.project.model.ClassModel;
import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.bytecode.model.ClassReference;
import com.preemptive.dasho.bytecode.model.ClassReferenceImpl;
import com.preemptive.dasho.project.rules.ClassRuleFormatter;
import com.preemptive.dasho.bytecode.asm.ClassTransformer2;
import com.preemptive.dasho.bytecode.constantpool.ConstantEntry;
import com.preemptive.dasho.support.io.HostInputStreamProvider;
import com.preemptive.dasho.bytecode.asm.InstrumentationClassVisitor;
import com.preemptive.dasho.support.logging.InvalidInputException;
import com.preemptive.dasho.support.io.JmodFileArchive;
import com.preemptive.dasho.support.collections.ListenerRegistry;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.bytecode.model.ModuleInfoRule;
import com.preemptive.dasho.bytecode.asm.ModuleInfoScanner;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.bytecode.model.BytecodeFieldModel;
import com.preemptive.dasho.project.rules.PatternRuleMatcher;
import com.preemptive.dasho.project.rules.PatternSpec;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.engine.protection.ReflectiveCallSiteInjector;
import com.preemptive.dasho.engine.rename.RenameRegistry;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.support.text.TextAndEscape;
import com.preemptive.dasho.support.json.TypeAdapterCodec;
import com.preemptive.dasho.support.logging.UnsupportedFormatException;
import com.preemptive.dasho.support.io.WarArchive;
import com.preemptive.dasho.project.xml.XmlDocument;
import com.preemptive.exception.DashOClassNotFoundException;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.DashOException;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Set;
import java.util.Stack;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.jar.Attributes;
import java.util.jar.Manifest;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class DashOClassPool
extends TypeAdapterCodec<ClassInfo>
implements ClassRepository,
ApplicationScopeListener {
    private static final ClassName TOKEN_CLASS = new ClassName("com.preemptive.instrumentation.Token");
    private static final ClassName WRAPPER_CLASS = new ClassName("com.preemptive.dasho.decryptlib.Wrapper");
    private static final ClassName DECRYPT_CLASS = new ClassName("com.preemptive.common.Bootstrap");
    private static final List<String> libraryFiles = Collections.unmodifiableList(Arrays.asList("Automatic-Module-Name", "Add-Opens", "Add-Exports"));
    private final ArchiveRepository outputOptions;
    private final ArchiveRepository inputOptions;
    private final Map<String, ClassInfo> classesByName = new HashMap<String, ClassInfo>();
    private final Set<ClassInfo> excludedClasses = new TreeSet<ClassInfo>((param0, param1) -> {
        int n;
        int v2 = param0.getSimpleName().compareTo(param1.getSimpleName());
        if (v2 != 0) {
            n = v2;
            return n;
        }
        n = Integer.compare(param0.getClassId(), param1.getClassId());
        return n;
    });
    private final Map<ClassInfo, AbstractClassArchive> classesByType = Collections.synchronizedMap(new IdentityHashMap());
    private final LogPrintStream logStream;
    private final ProjectConfig project;
    private final ClassTransformer2 renameTransform;
    private final ClassTransformer2 removalTransform;
    private final ClassTransformer2 stringEncryptionTransform;
    private final Set<String> entryPointNames = new TreeSet<String>();
    private final Set<PatternSpec> referencedNames;
    private final Stack<ClassInfo> scopeStack = new Stack();
    private final List<ClassInfo> classNames = new ArrayList<ClassInfo>();
    private final List<ClassInfo> sortedClasses = new ArrayList<ClassInfo>();
    private final Set<ClassReferenceImpl> libraryClassNames = new HashSet<ClassReferenceImpl>();
    private Map<String, ClassInfo> classesByEntry;
    private boolean dirty = false;
    private boolean reloadable;
    private ClassTransformer2 instrumentTransform;
    private RenameRegistry config = null;
    private boolean androidMode = true;
    private int classVersion = 0;
    private boolean sealed = false;
    private boolean obfuscateStrings = false;
    private Set<ClassReferenceImpl> allClassNames = new HashSet<ClassReferenceImpl>();
    private Map<String, Integer> packagesByName = new HashMap<String, Integer>();
    private Set<String> syntheticClasses = new HashSet<String>();
    private final Map<String, Map<Integer, ClassInfo>> membersByClass = new LinkedHashMap<String, Map<Integer, ClassInfo>>();
    private final Set<String> keptClasses = new LinkedHashSet<String>();

    public DashOClassPool(LogPrintStream param1, ProjectConfig param2) throws DashOException {
        this(param1, param2, new ArchiveRepository(param1), new ArchiveRepository(param1));
    }

    private DashOClassPool(LogPrintStream param12, ProjectConfig param2, ArchiveRepository param3, ArchiveRepository param4) throws DashOException {
        super(new HostInputStreamProvider(param3), new ClassFileSource2(param4));
        this.outputOptions = param3;
        this.inputOptions = param4;
        this.referencedNames = param2.getAnnotationSet();
        this.logStream = param12;
        this.project = param2;
        ClassTransformer2 v5 = null;
        ListenerRegistry.register(this, ArchiveEntryType.CSV);
        ListenerRegistry.register(this, ArchiveEntryType.JSON);
        switch (param2.getLogLevelConfig()) {
            case INJECTION_ENABLED: {
                v5 = InstrumentationClassVisitor.create(param12, param2);
                if (!param12.isVerboseEnabled()) break;
                param12.printMessage(new InvalidInputException("Check injection enabled."));
                break;
            }
            case INJECTION_DISABLED: {
                if (!param12.isVerboseEnabled()) break;
                param12.printMessage(new InvalidInputException("Check injection disabled."));
                break;
            }
            default: {
                param12.printMessage(new UnsupportedFormatException("Check injection enabled, but no checks or responses are specified, and existing code annotations not set to be honored nor stripped."));
            }
        }
        this.renameTransform = v5;
        ReflectiveCallSiteInjector v6 = null;
        AssetManagerClassRewriter v7 = null;
        if (param2.isMappingDisabled() && param2.isNameMappingLoaded()) {
            if (param2.isRemapRequired() || param2.isAnnotationProcessed()) {
                TaskProgressReporter.reportError(Messages.RESOURCE_ENCRYPTION_ENABLED);
                v6 = new ReflectiveCallSiteInjector(param12, param2);
                v7 = new AssetManagerClassRewriter(param12, param2, v6);
            } else {
                param12.printMessage(new UnsupportedFormatException("Resource Encryption is enabled, but neither Asset Encryption nor Raw Resource Encryption are enabled: no resources will be encrypted."));
            }
        }
        this.removalTransform = v6;
        this.stringEncryptionTransform = v7;
        this.invalidate();
        this.pruneUnusedClasses();
        this.rebuildIndex();
        this.reloadAll();
    }

    public static DashOClassPool create(LogPrintStream param0, ProjectConfig param1) throws DashOException {
        return param1.isMappingDisabled() ? new ModuleInfoRule(param0, param1) : new DashOClassPool(param0, param1);
    }

    public static String toResourceName(String param0) {
        assert param0 != null && param0.charAt(0) != '[' && param0.charAt(param0.length() - 1) != ';' : param0;

        if (param0.indexOf(46) < 0 && param0.indexOf(92) < 0) {
            return param0;
        }
        StringBuilder v1 = new StringBuilder(param0);
        if (param0.endsWith(".class")) {
            v1.setLength(v1.length() - 6);
        }
        int v2 = 0;
        while (v2 < v1.length()) {
            char v3 = v1.charAt(v2);
            if (v3 == '.' || v3 == '\\') {
                v1.setCharAt(v2, '/');
            }
            ++v2;
        }
        return v1.toString();
    }

    public static boolean isExcluded(ClassInfo param0) {
        return DashOClassPool.isLibraryClass(param0.getOriginalName());
    }

    public static boolean isLibraryClass(String param0) {
        return ClassInfo.isInstrumentationName(param0);
    }

    private static boolean isSyntheticClass(String param0) {
        return param0 != null && param0.indexOf(91) < 0 && param0.charAt(param0.length() - 1) != ';' && param0.indexOf(46) < 0;
    }

    private static String findCommonPrefix(List<ClassName> param0) {
        StringBuilder v1 = new StringBuilder();
        Iterator<ClassName> v2 = param0.iterator();
        while (true) {
            if (!v2.hasNext()) {
                v1.append(param0.get(0).getDottedName());
                return v1.toString();
            }
            ClassName v3 = v2.next();
            v1.append(v3.getDottedName()).append(" -> ");
        }
    }

    @Override
    public ClassInfo getClassByName(String param1) {
        assert (DashOClassPool.isSyntheticClass(param1)) : param1;
        return this.classesByName.get(param1);
    }

    @Override
    public ClassInfo findClassByType(ClassName param1) {
        return this.classesByName.get(param1.getInternalName());
    }

    public Map<String, Map<Integer, ClassInfo>> getClassesByName() {
        return Collections.unmodifiableMap(this.membersByClass);
    }

    public Set<String> getClassNames() {
        return Collections.unmodifiableSet(this.keptClasses);
    }

    public void clear() {
        for (Map.Entry<String, Map<Integer, ClassInfo>> v2 : this.membersByClass.entrySet()) {
            String v3 = v2.getKey();
            if (this.classesByName.containsKey(v3)) continue;
            for (ClassInfo v5 : v2.getValue().values()) {
                if (!v5.isReferenced()) continue;
                this.classesByName.put(v3, v5);
                break;
            }
        }
    }

    @Override
    public ClassInfo findClass(String param1) throws DashOException {
        ClassInfo v2 = this.getClassByName(param1 = DashOClassPool.toResourceName(param1));
        if (v2 == null) {
            v2 = this.createRule(param1);
        }
        return v2;
    }

    public ClassInfo findClassWithFlags(String param1, int param2) throws DashOException {
        param1 = DashOClassPool.toResourceName(param1);
        if (param2 > 0) {
            Map<Integer, ClassInfo> v3 = this.membersByClass.get(param1);
            if (v3 instanceof NavigableMap) {
                NavigableMap v4 = (NavigableMap)v3;
                if (v4.containsKey(param2)) {
                    return (ClassInfo)v4.get(param2);
                }
                Map.Entry v5 = v4.floorEntry(param2);
                if (v5 != null) {
                    return (ClassInfo)v5.getValue();
                }
            }
        }
        ClassInfo v6 = this.getClassByName(param1);
        if (v6 != null) {
            return v6;
        }
        return this.createRule(param1);
    }

    @Override
    public ModuleInfoScanner getConstantPoolClass(ClassReferenceImpl param1) throws DashOException {
        ModuleInfoScanner v2 = new ModuleInfoScanner(param1);
        try {
            v2.scanModules();
        }
        catch (IOException v3) {
            throw new DashOException(v3);
        }
        return v2;
    }

    @Override
    public ClassInfo parseRuleName(String param1) throws DashOException {
        return this.findClass(param1);
    }

    @Override
    public ClassInfo loadClassByType(ClassName param1) throws DashOException {
        return this.findClass(param1.getInternalName());
    }

    @Override
    public ClassInfo createRuleFromModel(ClassName param1) throws DashOException {
        return this.findClass(param1.getInternalName());
    }

    @Override
    public ClassInfo resolveClass(String name) throws DashOException {
        String internalName = toResourceName(name);
        ClassInfo original = this.classesByName.get(internalName);
        if (original != null) { return original; }
        // Renamed classes may be referenced while output is being emitted, before
        // the ordinary class index has been rebuilt.
        for (ClassInfo type : this.excludedClasses) {
            if (type.getResolvedRef().getInternalName().equals(internalName)) {
                return type;
            }
        }
        return this.findClass(internalName);
    }

    public ClassInfo getSuperclass(ClassInfo param1) throws DashOException {
        ClassName v2 = param1.getSuperClassRef();
        if (v2 == null) {
            return null;
        }
        ClassInfo classInfo = this.loadClassByType(v2);
        return classInfo;
    }

    public int size() {
        return this.classVersion;
    }

    @Override
    public boolean hasClass(String param1) {
        assert (DashOClassPool.isSyntheticClass(param1)) : "Invalid class name: " + param1;
        return this.entryPointNames.contains(param1);
    }

    public boolean containsClass(ClassInfo param1) {
        assert (param1 != null);
        return this.excludedClasses.contains(param1);
    }

    @Override
    public boolean containsClassForType(ClassName param1) {
        return this.hasClass(param1.getInternalName());
    }

    public Set<ClassInfo> getEntryPointNames() {
        return this.getAllClassNames();
    }

    public Set<ClassInfo> getReferencedNames() {
        LinkedHashSet<ClassInfo> v1 = new LinkedHashSet<ClassInfo>();
        for (ClassInfo v3 : this.excludedClasses) {
            if (!v3.isReferenced()) continue;
            if (v3.getClassId() != 0 && this.classesByName.get(v3.getOriginalName()) != v3) continue;
            v1.add(v3);
        }
        return Collections.unmodifiableSet(v1);
    }

    public void addClasses(Collection<ClassInfo> param1) {
        for (ClassInfo v3 : param1) {
            this.excludedClasses.add(v3);
            this.classesByName.put(v3.getBinaryName(), v3);
        }
    }

    public void addRuntimeClasses(Collection<ClassInfo> param1) {
        Iterator<ClassInfo> v2 = param1.iterator();
        while (v2.hasNext()) {
            ClassInfo v3 = v2.next();
            TaskProgressReporter.onClassStart(v3);
            this.excludedClasses.add(v3);
            this.classesByName.put(v3.getBinaryName(), v3);
            TaskProgressReporter.onClassDone(v3, false);
        }
        return;
    }

    public RenameRegistry getConfig() {
        if (this.config == null) {
            this.config = new RenameRegistry();
            for (String v2 : this.entryPointNames) {
                AbstractClassArchive v3 = this.outputOptions.getArchiveForClassName(v2);
                this.config.put(v3.getFile().getAbsolutePath(), new ClassName(v2));
            }
        }
        return this.config;
    }

    @Override
    public ClassInfo resolveBytes(ClassName param1, byte[] param2) throws DashOException {
        return this.defineClass(param1, param2);
    }

    public ClassInfo defineClass(ClassName param1, byte[] param2) throws DashOException {
        boolean v4;
        boolean v3;
        block11: {
            block12: {
                v3 = DashOClassPool.isLibraryClass(param1.getInternalName());
                v4 = this.containsClassForType(param1);
                if (v3 || !this.logStream.isVerboseEnabled()) break block11;
                if (this.reloadable && v4) break block12;
                this.logStream.println("Loading " + param1.getName());
                break block11;
            }
            this.logStream.printMessage(new UnsupportedFormatException("Input class " + param1.getName() + " loaded after analysis" + (this.project.isMultiDexEnabled() ? ", it may not get renamed." : ".")));
        }
        try {
            List<ClassTransformer2> v9 = new ArrayList<ClassTransformer2>();
            int v5 = param2.length;
            if (v4 && !v3) {
                TaskProgressReporter.onArchiveStart(param1);
                if (this.stringEncryptionTransform != null) {
                    v9.add(this.stringEncryptionTransform);
                    v9.add(this.removalTransform);
                }
                if (this.renameTransform != null) {
                    v9.add(this.renameTransform);
                }
                if (this.instrumentTransform != null) {
                    v9.add(this.instrumentTransform);
                }
                param2 = ClassTransformer2.transform(v9, param2, this.project.getNativeLibraryEntries(), this.project);
                TaskProgressReporter.onArchiveDone(param1, v5, this.instrumentTransform != null);
            }
            ClassInfo v6 = ClassInfo.fromBytes(param1, param2);
            String v7 = v6.getBinaryName();
            if (this.classesByName.containsKey(v7)) {
                throw new DashOException("Attempt to add duplicate: " + v7);
            }
            this.classesByName.put(v7, v6);
            TaskProgressReporter.onClassesLoaded(v5, param1);
            if (v4) {
                this.excludedClasses.add(v6);
                AbstractClassArchive v8 = this.outputOptions.getArchiveForClassName(v7);
                if (v8 != null) {
                    this.classesByType.put(v6, v8);
                }
                this.addClassEntry(v6);
            } else {
                v6.clearAttributes();
            }
            v6.computeSignatures();
            return v6;
        }
        catch (DashOError | DashOException v5) {
            throw v5;
        }
        catch (Exception v5) {
            throw new DashOException("Error reading " + param1.getName() + ": " + v5.getLocalizedMessage(), v5);
        }
    }

    public void addLibraryClass(String param1) {
        this.entryPointNames.add(param1);
    }

    public ClassInfo createRule(String param1) throws DashOException {
        return this.resolveName(this.createAdapter(new ClassName(param1)), param1);
    }

    public ClassInfo resolveName(ClassInfo param1, String param2) throws DashOException {
        if (this.hasClass(param2)) {
            this.androidMode = true;
            this.classNames.add(param1);
            this.removeClass(param1);
        }
        this.reloadClass(param1);
        this.removeFromIndex(param1);
        if (param1.testAccess(this)) {
            this.scopeStack.push(param1);
        }
        return param1;
    }

    public List<ClassInfo> getClassFiles() {
        return this.classNames;
    }

    public boolean isDirty() {
        return this.androidMode;
    }

    public void setDirty(boolean param1) {
        this.androidMode = param1;
    }

    public Stack<ClassInfo> getScopeStack() {
        return this.scopeStack;
    }

    public void reset() {
        this.dirty = true;
    }

    public List<ClassInfo> getSortedClasses() {
        return Collections.unmodifiableList(this.sortedClasses);
    }

    public List<ClassInfo> getExcludedClasses() {
        return Collections.unmodifiableList(this.getReferencedNames().stream().filter(ClassInfo::isVerified).collect(Collectors.toList()));
    }

    public void initialize() {
        this.sortedClasses.clear();
        this.getAllClassNames().stream().filter(ClassInfo::isVerified).forEach(this.sortedClasses::add);
    }

    public void setLibraryMode(boolean param1, List<ClassInfo> param2) throws DashOException {
        Iterator<ClassInfo> v3 = param2.iterator();
        while (v3.hasNext()) {
            ClassInfo v4 = v3.next();
            if (!this.containsClass(v4)) continue;
            this.setClassKept(param1, v4);
        }
        return;
    }

    @Override
    public void scopeChanged(ArchiveEntryType param1) {
        if (param1 == ArchiveEntryType.CSV) {
            this.sealed = true;
        }
        if (param1 != ArchiveEntryType.JSON) {
            return;
        }
        this.obfuscateStrings = true;
    }

    public boolean isAndroidMode() {
        return this.sealed;
    }

    public boolean isInitialized() {
        return this.obfuscateStrings;
    }

    public boolean acceptsFile(List<PatternRuleMatcher> param1, ClassReferenceImpl param2) {
        PatternRuleMatcher v4;
        if (param2.getClassReference().getInternalName().startsWith("com/preemptive/annotation/")) {
            return true;
        }
        if (param1.isEmpty()) {
            return false;
        }
        Iterator<PatternRuleMatcher> v3 = param1.iterator();
        do {
            if (v3.hasNext()) continue;
            return false;
        } while (!(v4 = v3.next()).matchesRule(param2));
        return true;
    }

    public void removeClass(ClassInfo param1) {
        for (BytecodeFieldModel v3 : param1.getMethods()) {
            String v4 = v3.getOriginalName();
            if (!v4.equals("serialVersionUID") && !v4.equals("serialPersistentFields")) continue;
            v3.clearRenames();
            v3.incrementReferenceCount();
            if (this.logStream.isVerboseEnabled()) {
                this.logStream.printMessage(new InvalidInputException("Field " + v4 + " retained in " + param1.getSimpleName()));
            }
        }
    }

    public final void detectClasses() {
        this.outputOptions.closeAll();
        this.inputOptions.closeAll();
    }

    public final void markDirty() {
        this.reloadable = true;
    }

    public final ArchiveRepository getInputOptions() {
        return this.outputOptions;
    }

    public final ArchiveRepository getOutputOptions() {
        return this.inputOptions;
    }

    public final AbstractClassArchive getArchiveEntry(ClassInfo param1) {
        return this.classesByType.get(param1);
    }

    public final Set<ClassInfo> getSyntheticClasses() {
        return Collections.unmodifiableSet(new LinkedHashSet<ClassInfo>(this.excludedClasses));
    }

    public final Set<ClassReferenceImpl> getKeptClasses() {
        return Collections.unmodifiableSet(this.libraryClassNames);
    }

    public final Set<ClassInfo> getAllClassNames() {
        return Collections.unmodifiableSet(this.excludedClasses.stream().filter(AbstractMemberInfo::isReferenced).collect(Collectors.toSet()));
    }

    public final List<ClassInfo> getClassNamesInOrder() {
        return Collections.unmodifiableList(new ArrayList<ClassInfo>(this.classesByName.values()));
    }

    public final int getClassVersion() {
        return this.classesByName.size();
    }

    public final boolean isKeptName(String param1) {
        assert (DashOClassPool.isSyntheticClass(param1)) : param1;
        return this.classesByName.containsKey(param1);
    }

    public final boolean hasClassForType(ClassName param1) {
        return this.isKeptName(param1.getInternalName());
    }

    public final Set<String> getPackages() {
        return Collections.unmodifiableSet(this.entryPointNames);
    }

    public final Set<ClassReferenceImpl> getLibraryPackages() {
        return Collections.unmodifiableSet(this.allClassNames);
    }

    public final void setRenameTransform(ClassTransformer2 param1) {
        this.instrumentTransform = param1;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public final List<File> sortClasses(List<File> param1) {
        String v2 = this.project.getProject().getDefaultEncoding() + File.separator;
        ArrayList<File> v3 = new ArrayList<File>();
        for (File v5 : param1) {
            if (!v5.isFile() || !v5.exists()) continue;
            boolean v6 = false;
            WarArchive v7 = null;
            try {
                v7 = new WarArchive(v5, new ClassMemberRegistry(), true);
                v7.setValidating(true);
                v7.readEntries();
                v6 = v7.isSpringBoot();
            }
            catch (IOException v8) {
                v8.printStackTrace();
            }
            if (!v5.getName().toUpperCase().endsWith("WAR") && !v6) {
                if (!v5.getName().toUpperCase().endsWith("JAR")) continue;
                try {
                    new JmodFileArchive(v5, new ClassMemberRegistry());
                }
                catch (IOException v9) {
                    v9.printStackTrace();
                }
                continue;
            }
            try {
                if (v7 == null) {
                    v7 = new WarArchive(v5, new ClassMemberRegistry(), false);
                    v7.setValidating(true);
                    v7.readEntries();
                }
                v3.add(new File(v2 + v7.getInnerArchive().getJarPath()));
                for (XmlDocument v10 : v7.getResources()) {
                    v3.add(new File(v2 + v10.getJarFile()));
                }
                for (XmlDocument v11 : v7.getAllResources()) {
                    v3.add(new File(v2 + v11.getJarFile()));
                }
            }
            catch (IOException v12) {
                v12.printStackTrace();
            }
        }
        return v3;
    }

    public final void reloadClass(ClassInfo param1) throws DashOException {
        ClassName v2 = param1.getSuperClassRef();
        this.addToIndex(param1);
        LinkedHashSet<ClassName> v3 = new LinkedHashSet<ClassName>();
        while (v2 != null) {
            if (PatternSpec.containsMatch(this.referencedNames, v2)) {
                param1.addAnnotation(v2);
            }
            ClassInfo v4;
            try {
                v4 = this.loadClassByType(v2);
            }
            catch (DashOClassNotFoundException v5) {
                throw new DashOClassNotFoundException(v5, "; super class of " + param1.getSimpleName());
            }
            this.addToIndex(v4);
            param1.addAnnotations(v4.getReferencedClasses());
            v2 = v4.getSuperClassRef();
            this.collectTypeHierarchy(v2, v3, "Recursive class definition found: ");
            v3.add(v2);
        }
    }

    @NonNull
    private final Map<String, ClassInfo> getMembersByClass() {
        HashMap<String, ClassInfo> v1 = new HashMap<String, ClassInfo>();
        for (ClassInfo v3 : this.excludedClasses) {
            v1.put(v3.getBinaryName(), v3);
        }
        return Collections.unmodifiableMap(v1);
    }

    private final void invalidate() throws DashOException {
        for (File v2 : this.project.getModifiedEntries()) {
            DashOClassPool dashOClassPool = this;
            dashOClassPool.readClassFile(dashOClassPool.inputOptions, v2);
        }
        for (File v2 : this.sortClasses(this.project.getPathEntries())) {
            DashOClassPool dashOClassPool = this;
            dashOClassPool.readClassFile(dashOClassPool.inputOptions, v2);
        }
        for (File v2 : this.project.getPathEntries()) {
            DashOClassPool dashOClassPool = this;
            dashOClassPool.readClassFile(dashOClassPool.outputOptions, v2);
        }
        if (this.renameTransform != null && !this.outputOptions.containsClass(TOKEN_CLASS) && !this.inputOptions.containsClass(TOKEN_CLASS)) {
            this.readClassFile(this.outputOptions, this.project.getSecondaryReportFile());
        }
        if (this.renameTransform != null && !this.outputOptions.containsClass(DECRYPT_CLASS) && !this.inputOptions.containsClass(DECRYPT_CLASS)) {
            this.readClassFile(this.outputOptions, this.project.getCacheFile());
        }
        if (this.stringEncryptionTransform != null && !this.outputOptions.containsClass(WRAPPER_CLASS) && !this.inputOptions.containsClass(WRAPPER_CLASS)) {
            this.readClassFile(this.outputOptions, this.project.getStatisticsFile());
        }
        this.addClassFile("Using inputpath:", this.outputOptions);
        this.addClassFile("Using classpath:", this.inputOptions);
    }

    private final void reloadAll() throws DashOException {
        List<File> v1 = this.project.getSourceFiles();
        if (!v1.isEmpty()) {
            if (this.logStream.isVerboseEnabled()) {
                this.logStream.printMessage(new InvalidInputException("Adding " + v1.size() + " additional classpath entr" + (v1.size() == 1 ? "y" : "ies") + " to Support classpath"));
            }
            for (File v3 : v1) {
                if (v3 == null || !v3.exists()) continue;
                this.readClassFile(this.inputOptions, v3);
                if (!this.logStream.isVerboseEnabled()) continue;
                this.logStream.printMessage(new InvalidInputException("  Added to Support: " + v3.getName() + " (" + v3.length() + " bytes)"));
            }
        }
    }

    private final void addClassFile(String param1, ArchiveRepository param2) {
        if (this.logStream.isVerboseEnabled() && param2.getArchiveCount() > 0) {
            this.logStream.println(param1);
            param2.clear();
        }
    }

    private final void readClassFile(ArchiveRepository param1, File param2) {
        try {
            param1.openArchive(param2, this.project);
            return;
        }
        catch (DashOException v3) {
            if (!this.project.getProperty("${WARN_ON_MISSING_SUPPORT_ENTRY:-}").equalsIgnoreCase("true")) {
                throw new DashOError("Unable to add to path: " + param2.getPath() + ": " + v3.getMessage(), v3);
            }
            this.logStream.printMessage(new UnsupportedFormatException("Unable to add to path: " + param2.getPath() + ": " + v3.getMessage()));
        }
    }

    private final void rebuildIndex() throws DashOException {
        Object v32;
        ArrayList<PatternRuleMatcher> v1 = new ArrayList<PatternRuleMatcher>();
        for (Object v32a : this.project.getLibraryEntries()) {
            this.collectClasses((TextAndEscape)v32a, v1);
        }
        List<? extends ClassModel<?>> v2 = this.project.getPluginEntries();
        v32 = this.project.getNativeLibraryEntries();
        Iterator<ClassReferenceImpl> v4 = this.outputOptions.getAllClassReferences().iterator();
        while (v4.hasNext()) {
            ClassReferenceImpl v5 = v4.next();
            if (this.acceptsFile(v1, v5) || this.addEntriesFrom(v2, v5, (List<? extends ClassModel<?>>)v32)) continue;
            if (this.project.isKeepEnumNamesEnabled()) {
                if (v5.getClassReference().getSimpleName().equals("module-info")) {
                    this.allClassNames.add(v5);
                    continue;
                }
            } else {
                this.entryPointNames.add(v5.getClassReference().getInternalName());
                continue;
            }
            this.entryPointNames.add(v5.getClassReference().getInternalName());
        }
        return;
    }

    private final boolean addEntriesFrom(@NonNull List<? extends ClassModel<?>> param1, @NonNull ClassReferenceImpl param2, @NonNull List<? extends ClassModel<?>> param3) {
        block2: {
            for (ClassModel<?> v5 : param1) {
                if (!v5.matchesType(param2)) continue;
                this.libraryClassNames.add(param2);
                for (ClassModel<?> v7 : param3) {
                    if (!v7.matchesType(param2)) continue;
                    this.logStream.printMessage(new UnsupportedFormatException(String.format("Globally Excluded Class (%s) was configured to both update references (%s) and not update references (%s).\nReferences will not be updated in this class.", param2.getClassReference().getDottedName(), ClassRuleFormatter.formatRule(v7), ClassRuleFormatter.formatRule(v5))));
                }
                break block2;
            }
            return false;
        }
        return true;
    }

    /*
     * Exception decompiling
     */
   private final void pruneUnusedClasses() throws com.preemptive.exception.DashOException {
      if (!this.project.isMappingDisabled()) {
         for (AbstractClassArchive v2 : this.outputOptions) {
            Manifest v3 = v2.getManifest();
            if (v3 == null) {
               continue;
            }
            Attributes v4 = v3.getMainAttributes();
            if (Boolean.parseBoolean(v4.getValue("Multi-release"))) {
               try {
                  File v5 = v2.getFile();
                  if (v5 != null && v5.isFile()) {
                     try (ZipFile v6 = new ZipFile(v5)) {
                        this.readArchive(v6);
                        this.readArchiveEntry(v6, v2);
                     }
                  }
               } catch (IOException var19) {
                  throw new com.preemptive.exception.DashOException("Error scanning Multi-Release JAR: " + v2.getFile(), var19);
               }
            }
            for (String var21 : libraryFiles) {
               if (v4.getValue(var21) != null) {
                  break;
               }
            }
         }
      }
   }

    private final void collectClasses(TextAndEscape param1, List<PatternRuleMatcher> param2) {
        if (param1.getEscapedText().length() == 0) {
            throw new DashOError("Blank class removal patterns are not supported");
        }
        try {

            param2.add(new PatternRuleMatcher(param1));
            if (!this.logStream.isVerboseEnabled()) return;
            StringBuilder stringBuilder = new StringBuilder("Excluding: ");
            StringBuilder v3 = stringBuilder.append(param1.getEscapedText());
            String v4 = param1.escapeSource();
            if (!StringUtils.isNumeric(v4)) {
                v3.append(" with annotations matching \"").append(v4).append('\"');
            }
            this.logStream.println(v3);
            return;
        }
        catch (PatternSyntaxException v3) {
            throw new DashOError("Invalid regular expressions are not supported: " + v3.getPattern() + " : " + v3.getDescription(), v3);
        }
    }

    private final void removeFromIndex(ClassInfo param1) throws DashOException {
        DashOClassNotFoundException dashOClassNotFoundException;
        ConstantEntry v2 = param1.getPrimaryInterface();
        if (v2 == null) return;
        var v3 = v2.getSecondReference();
        if (!(v3 instanceof ClassConstant2)) return;
        try {
            this.findClass(((ClassConstant2)v3).getClassName());
            return;
        }
        catch (DashOClassNotFoundException v4) {
            dashOClassNotFoundException = new DashOClassNotFoundException(v4, "; outer class of " + param1.getSimpleName());
        }
        throw dashOClassNotFoundException;
    }

    private final void addToIndex(ClassInfo param1) throws DashOException {
        this.collectSupertypes(param1, new LinkedHashSet<ClassName>());
    }

    private final void collectSupertypes(ClassInfo param1, LinkedHashSet<ClassName> param2) throws DashOException {
        List<ClassReference> v3 = param1.getAttributeList();
        Iterator<ClassReference> v4 = v3.iterator();
        while (v4.hasNext()) {
            ClassReference v5 = v4.next();
            ClassInfo v6 = v5.getResolvedClass();
            if (v6 != null) {
                this.collectSupertypes(v6, param2);
            } else {
                ClassName v7 = v5.getReference().toClassRef();
                if (PatternSpec.containsMatch(this.referencedNames, v7)) {
                    param1.addAnnotation(v7);
                }
                try {
                    this.collectTypeHierarchy(v7, param2, "Recursive interface definition found: ");
                    param2.add(v7);
                    v6 = this.loadClassByType(v7);
                    this.collectSupertypes(v6, param2);
                    param2.remove(v7);
                }
                catch (DashOClassNotFoundException v8) {
                    throw new DashOClassNotFoundException(v8, "; super interface of " + param1.getSimpleName());
                }
            }
            param1.addAnnotations(v6.getReferencedClasses());
        }
    }

    private final void collectTypeHierarchy(ClassName param1, LinkedHashSet<ClassName> param2, String param3) throws DashOException {
        if (!param2.contains(param1)) {
            return;
        }
        ArrayList<ClassName> v4 = new ArrayList<ClassName>(param2);
        List<ClassName> v5 = v4.subList(v4.indexOf(param1), v4.size());
        throw new DashOException(param3 + DashOClassPool.findCommonPrefix(v5));
    }

   private final void setClassKept(boolean param1, ClassInfo param2) throws com.preemptive.exception.DashOException {
      List<BytecodeMethodModel> v3 = param2.getUnusedMembers();
      v3.clear();
      if (this.logStream.isEnabled()) {
         this.logStream.println("** lsearch(" + param1 + ", " + param2.getSimpleName() + ")");
      }

      this.updateHierarchy(param1, param2, param2, v3);
      ClassName v4 = param2.getSuperClassRef();

      while (v4 != null) {
         ClassInfo v5 = this.loadClassByType(v4);

         for (BytecodeMethodModel v7 : v5.getFields()) {
            if ((!param1 || v7.isReferenced()) && !v7.isPrivate() && !v7.isEmpty() && !v7.isStatic() && !v3.contains(v7)) {
               v3.add(v7);
               v7.addReferencedClass(param2);
            }
         }

         this.updateHierarchy(param1, param2, v5, v3);
         v4 = v5.getSuperClassRef();
      }
   }

    private final void updateHierarchy(boolean param1, ClassInfo param2, ClassInfo param3, List<BytecodeMethodModel> param4) {
        this.removeFromHierarchy(param1, param2, param3, param4, new HashSet<ClassInfo>());
    }

   private final void removeFromHierarchy(boolean param1, ClassInfo param2, ClassInfo param3, List<BytecodeMethodModel> param4, Set<ClassInfo> param5) {
      if (this.logStream.isEnabled()) {
         this.logStream.println("** ilsearch(" + param1 + ", " + param3.getSimpleName() + ")");
      }

      for (ClassReference v8 : param3.getAttributeList()) {
         ClassInfo v9 = v8.getResolvedClass();
         if (v9 == null) {
            v9 = this.findClassByType(v8.getOwnerClass());
         }

         if (v9 != null && !param5.contains(v9)) {
            param5.add(v9);
            this.removeFromHierarchy(param1, param2, v9, param4, param5);

            for (BytecodeMethodModel v11 : v9.getFields()) {
               if ((!param1 || v11.isReferenced()) && !param4.contains(v11)) {
                  param4.add(v11);
                  v11.addReferencedClass(param2);
               }
            }
         }
      }
   }

    private final void addClassEntry(ClassInfo param1) {
        if (this.classVersion >= 70) {
            return;
        }
        int v2 = param1.getMajorVersion();
        if (v2 > this.classVersion) {
            this.classVersion = v2;
        }
    }

    private final void readArchive(ZipFile param1) throws IOException {
        Enumeration<? extends ZipEntry> v2 = param1.entries();
        Pattern v3 = Pattern.compile("META-INF/versions/(\\d+)/(.+)");
        while (v2.hasMoreElements()) {
            ZipEntry v4 = v2.nextElement();
            String v5 = v4.getName();
            Matcher v6 = v3.matcher(v5);
            if (v6.matches()) {
                int v7 = Integer.parseInt(v6.group(1));
                String v8 = v6.group(2);
                if (!v8.endsWith(".class")) continue;
                this.packagesByName.put(v8, v7);
                continue;
            }
            if (!v5.endsWith(".class") || v5.startsWith("META-INF/")) continue;
            this.syntheticClasses.add(v5);
        }
    }

   private final void readArchiveEntry(ZipFile param1, AbstractClassArchive param2) throws IOException {
      var v3 = Pattern.compile("META-INF/versions/(\\d+)/(.+\\.class)");
      var v4 = param1.entries();
      int v5 = 0;

      while (v4.hasMoreElements()) {
         var v6 = (ZipEntry)v4.nextElement();
         var v7 = v6.getName();
         var v8 = v3.matcher(v7);
         if (v8.matches()) {
            int v9 = Integer.parseInt(v8.group(1));
            var v10 = v8.group(2);
            var v11 = param1.getEntry(v10);
            if (v11 == null) {
               var v12 = v10.substring(0, v10.length() - 6);
               this.keptClasses.add(v12);
            }

            try {
               boolean var25 = false /* VF: Semaphore variable */;

               try (InputStream v13 = param1.getInputStream(v6)) {
                  byte[] v14 = this.readStream(v13);
                  String v15 = v10.substring(0, v10.length() - 6);
                  ClassName v16 = new ClassName(v15);
                  List<ClassTransformer2> v17 = new ArrayList<ClassTransformer2>();
                  if (this.stringEncryptionTransform != null) {
                     v17.add(this.stringEncryptionTransform);
                     v17.add(this.removalTransform);
                  }
                  if (this.renameTransform != null) {
                     v17.add(this.renameTransform);
                  }
                  if (this.instrumentTransform != null) {
                     v17.add(this.instrumentTransform);
                  }
                  if (!v17.isEmpty()) {
                     v14 = ClassTransformer2.transform(v17, v14, this.project.getNativeLibraryEntries(), this.project);
                  }
                  ClassInfo v18 = ClassInfo.fromBytes(v16, v14);
                  v18.setClassId(v9);
                  this.classesByType.put(v18, param2);
                  v18.computeSignatures();
                  this.addClassEntry(v18);
                  this.membersByClass.computeIfAbsent(v15, param0 -> new TreeMap<>()).put(v9, v18);
                  this.excludedClasses.add(v18);
                  v5++;
                  if (this.logStream.isVerboseEnabled()) {
                     this.logStream.println("[MRJAR] Loaded versioned class: " + v15 + " v" + v9 + " (" + v7 + ")");
                  }
               }
            } catch (Exception var29) {
               throw new IOException("Error loading versioned class " + v7, var29);
            }
         }
      }

      if (this.logStream.isVerboseEnabled() && v5 > 0) {
         this.logStream.println("[MRJAR] Loaded " + v5 + " versioned classes from " + param2.getFile());
      }
   }

    private final byte[] readStream(InputStream param1) throws IOException {
        ByteArrayOutputStream v2 = new ByteArrayOutputStream();
        byte[] v3 = new byte[16384];
        int v4;
        while ((v4 = param1.read(v3, 0, 16384)) != -1) {
            v2.write(v3, 0, v4);
        }
        return v2.toByteArray();
    }
}
