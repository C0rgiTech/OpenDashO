package com.preemptive.dasho;

import com.preemptive.dasho.AbstractClassArchive;
import com.preemptive.dasho.AccessScope;
import com.preemptive.dasho.AttributeSelection2;
import com.preemptive.dasho.BuildContext;
import com.preemptive.dasho.CheckLocationTypeAdapter;
import com.preemptive.dasho.ClassAndMethodKey;
import com.preemptive.dasho.ClassModel;
import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.ClassNamePropertyEditor;
import com.preemptive.dasho.ClassPathEntry;
import com.preemptive.dasho.DashoCommandRuntime;
import com.preemptive.dasho.DashoInstallation;
import com.preemptive.dasho.DebugInfoConfig;
import com.preemptive.dasho.DecrypterTypeModel;
import com.preemptive.dasho.DoxClassEntry;
import com.preemptive.dasho.EntryPointType;
import com.preemptive.dasho.ExcludeClass;
import com.preemptive.dasho.FileLibraryEntry;
import com.preemptive.dasho.FileUtils;
import com.preemptive.dasho.InjectionSettings;
import com.preemptive.dasho.JdkHomeLayout;
import com.preemptive.dasho.ModuleInfoScanner;
import com.preemptive.dasho.ObfuscationEntry;
import com.preemptive.dasho.PathMapConfig;
import com.preemptive.dasho.PatternSpec;
import com.preemptive.dasho.Platform;
import com.preemptive.dasho.PlatformUtils;
import com.preemptive.dasho.Project;
import com.preemptive.dasho.ProjectClass;
import com.preemptive.dasho.ProjectSettings;
import com.preemptive.dasho.ProjectStep;
import com.preemptive.dasho.PropertyResolver;
import com.preemptive.dasho.ProviderRegistry;
import com.preemptive.dasho.RemovalExcludeClassesOption;
import com.preemptive.dasho.ShelfLifeSettings;
import com.preemptive.dasho.ShelfLifeTarget;
import com.preemptive.dasho.StringKeyMapper;
import com.preemptive.dasho.StringUtils;
import com.preemptive.dasho.SuppliedValueNode;
import com.preemptive.dasho.TextAndEscape;
import com.preemptive.dasho.UnusedMemberMode;
import com.preemptive.dasho.dox.model.CopyType;
import com.preemptive.dasho.dox.model.LibraryType;
import com.preemptive.exception.DashOException;
import com.preemptive.exception.SchemaException;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.regex.Pattern;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ModuleVisitor;

public class ProjectConfig
implements StringKeyMapper {
    private static final Platform LOGGER = PlatformUtils.getInstance();
    private static List<File> cachedFiles;
    private static boolean verbose;
    private final Project project;
    private final PropertyResolver classPool;
    private final List<ClassAndMethodKey> filters = new ArrayList<ClassAndMethodKey>();
    private PathMapConfig pathMapConfig = null;
    private String outputFileName;
    private Collection<ProjectStep> filterCollection;
    private Set<ModuleInfoScanner> annotationSet = new HashSet<ModuleInfoScanner>();
    private File outputDirectory;
    private final List<File> sourceFiles = new ArrayList<File>();
    private File logFile;
    private boolean incremental = false;
    private final List<String> fileNameList = new ArrayList<String>();
    private final List<Pattern> patternList = new ArrayList<Pattern>();

    public File getOutputDirectory() {
        return this.outputDirectory;
    }

    public void setOutputDirectory(File param1) {
        this.outputDirectory = param1;
    }

    public void setLogFile(File param1) {
        this.logFile = param1;
    }

    public File getLogFile() {
        return this.logFile;
    }

    public void addSourceFile(File param1) {
        if (param1 != null && param1.exists() && !this.sourceFiles.contains(param1)) {
            this.sourceFiles.add(param1);
        }
    }

    public List<File> getSourceFiles() {
        return new ArrayList<File>(this.sourceFiles);
    }

    private final void initializeProject() {
        ArrayList<ProjectStep> v1 = new ArrayList<ProjectStep>();
        BooleanSupplier v2 = () -> true;
        v1.add(new ProviderRegistry("Entry Points", v2, this::getIncludePatternEntries));
        v1.add(new ProviderRegistry("Removal", this.project::isRuleSupported, this::getIncludedMemberEntries));
        v1.add(new ProviderRegistry("Global Exclude", v2, this::getDexEntries));
        v1.add(new ProviderRegistry("Control Flow", this::isLicensingEnabled, this::getRemovalEntries, this::getClassEntries));
        v1.add(new ProviderRegistry("Renaming", this::isMultiDexEnabled, this::getAndroidPermissions));
        v1.add(new ProviderRegistry("String Encryption", this::isKeepSerializableEnabled, this::getResourceShrinkEntries, this::getAssetEntries));
        v1.add(new ProviderRegistry("Custom String Encryption", () -> {
            if (!this.isKeepSerializableEnabled()) return false;
            if (!this.isClassPoolReady()) return false;
            return true;
        }, this::getApplicationIconEntries));
        v1.add(new ProviderRegistry("Make Synthetic", () -> {
            if (this.getSecurityConfig() == AccessScope.NONE) return false;
            return true;
        }, this::getSecurityChecks));
        v1.add(new ProviderRegistry("Optimization", this::isMethodRenamingEnabled, this::getGlobalExcludeEntries, this::getEntryPointEntries));
        v1.add(new ProviderRegistry("Checks", this::isVerificationEnabled, this::getRegisteredClassEntries));
        v1.add(new SuppliedValueNode("Special Class Entry Points", v2, this::getMappingExclusionEntries));
        this.filterCollection = v1;
    }

    public static void setVerbose(boolean param0) {
        verbose = param0;
    }

    public boolean isDebugOutputEnabled() {
        return this.project.isInitialized();
    }

    public static String getProductVersion() {
        return Project.getCurrentJavaVersionText();
    }

    public ProjectConfig(Project param1, PathMapConfig param2) {
        if (param1 == null) {
            throw new IllegalArgumentException();
        }
        this.project = param1;
        this.classPool = param1.getPropertyResolver();
        this.pathMapConfig = param2;
        this.initializeProject();
    }

    public ProjectConfig(Project param1) {
        this(param1, null);
    }

    public void reloadSettings() throws IOException, SchemaException {
        this.project.read();
        this.classPool.setProperties(this.project.getPropertyNameValue());
    }

    public File getProjectFile() {
        return this.project.getDoxFile();
    }

    public String getRenamedFieldName(ClassName param1, ClassName param2) {
        return this.isMappingDisabled() ? null : new ClassNamePropertyEditor(this.classPool, param1, param2, LOGGER).getProperty(this.project.getConstpooltag());
    }

    public String getRenamedMethodName(ClassName param1, ClassName param2) {
        return this.isMappingDisabled() ? null : new ClassNamePropertyEditor(this.classPool, param1, param2, LOGGER).getProperty(this.project.getOutput());
    }

    public List<? extends ClassModel<?>> getClassEntries() {
        return this.project.getIncludelistClasses();
    }

    public List<? extends ClassModel<?>> getRemovalEntries() {
        return this.project.getExcludelistClassesForDefault5();
    }

    public List<? extends ClassModel<?>> getFilteredRemovalEntries() {
        return this.copyEntries(this.project.getExcludelistClassesForDefault5());
    }

    @Override
    public String getProperty(String param1) {
        return this.classPool.getProperty(param1);
    }

    public boolean isRenamingEnabled() {
        return this.project.isMerge();
    }

    public boolean isControlFlowEnabled() {
        return this.project.isAutocopy();
    }

    public boolean isStringEncryptionEnabled() {
        return this.project.isZipAlign();
    }

    public boolean isOptimizationEnabled() {
        return this.project.isAaptVersion();
    }

    public File getJarFile() {
        if (this.getPathMapConfig() != null) {
            return null;
        }
        return FileUtils.getFileOrNull(this.project.getDoxFile(), this.getProperty(this.project.getJarPath()));
    }

    public File getProjectDirectory() {
        if (this.getPathMapConfig() != null) {
            return null;
        }
        String v1 = this.project.getWarPath();
        if (this.isSignedJar() && this.isProjectSaved()) {
            v1 = this.project.getJarPath();
        }
        return FileUtils.getFileOrNull(this.project.getDoxFile(), this.getProperty(v1));
    }

    public File getSourceDirectory() {
        return FileUtils.getFileOrNull(this.project.getDoxFile(), this.getProperty(this.project.getJarManifest()));
    }

    public boolean isChecksEnabled() {
        return this.project.isFilesonly();
    }

    public boolean isMakeSyntheticEnabled() {
        return this.project.isCompress();
    }

    public int getOptimizationLevel() {
        return this.project.getOutputForDefault();
    }

    public boolean isIncrementalEnabled() {
        if (this.isMappingDisabled()) return true;
        if (!this.project.isIncludeNonClassJars()) return false;
        return true;
    }

    public File getLibraryDirectory() {
        if (this.getPathMapConfig() != null) {
            return null;
        }
        return FileUtils.getFileOrNull(this.project.getDoxFile(), this.getProperty(this.project.getDirPath()));
    }

    public File getResourceDirectory() {
        if (this.getPathMapConfig() != null) {
            return null;
        }
        return FileUtils.getFileOrNull(this.project.getDoxFile(), this.getProperty(this.project.getApkPath()));
    }

    public File getTempDirectory() {
        if (this.getPathMapConfig() != null) {
            return null;
        }
        return FileUtils.getFileOrNull(this.project.getDoxFile(), this.getProperty(this.project.getAabPath()));
    }

    public List<TextAndEscape> getLibraryEntries() {
        ArrayList<TextAndEscape> v1 = new ArrayList<TextAndEscape>();
        if (this.isMappingDisabled()) {
            return v1;
        }
        List<TextAndEscape> v2 = this.project.getGlobalExcludes();
        if (!v2.isEmpty()) {
            for (TextAndEscape v4 : v2) {
                v1.add(new TextAndEscape(v4.escapeSource(), this.getProperty(v4.getEscapedText())));
            }
        }
        return v1;
    }

    public List<CopyType> getCopyEntries() {
        List<CopyType> v1 = this.project.getCopy();
        Iterator<CopyType> v2 = v1.iterator();
        while (v2.hasNext()) {
            CopyType v3 = v2.next();
            File v4 = FileUtils.getFileOrNull(this.project.getDoxFile(), this.getProperty(v3.getSource()));
            if (v4 != null) {
                v3.setSource(v4.getPath());
            } else {
                v3.setSource(null);
            }
            v3.setRelativedest(this.getProperty(v3.getRelativedest()));
        }
        return v1;
    }

    public File getMapFile() {
        return FileUtils.getFileOrNull(this.project.getDoxFile(), this.getProperty(this.project.getMappingMapinputPath()));
    }

    public String getMapFileName() {
        return this.getProperty(this.project.getMappingMapinputSuffix());
    }

    public File getReportFile() {
        return FileUtils.getFileOrNull(this.project.getDoxFile(), this.getProperty(this.project.getSeInputPath()));
    }

    public File getBackupFile() {
        return FileUtils.getFileOrNull(this.project.getDoxFile(), this.getProperty(this.project.getMappingMapreportPath()));
    }

    public List<? extends ClassModel<?>> getEntryPointEntries() {
        return this.project.getIncludelistClassesForDefault2();
    }

    public List<? extends ClassModel<?>> getGlobalExcludeEntries() {
        return this.project.getExcludelistClasses();
    }

    public List<? extends ClassModel<?>> getFilteredExcludeEntries() {
        return this.copyEntries(this.project.getExcludelistClasses());
    }

    public File getStringEncryptionFile() {
        return FileUtils.getFileOrNull(this.project.getDoxFile(), this.getProperty(this.project.getMappingMapoutputPath()));
    }

    public File getCustomEncryptionFile() {
        return FileUtils.getFileOrNull(this.project.getDoxFile(), this.getProperty(this.project.getRenaming()));
    }

    public File getSyntheticFile() {
        return FileUtils.getFileOrNull(this.project.getDoxFile(), this.getProperty(this.project.getSeOutputPath()));
    }

    public String getStringEncryptionFileName() {
        return this.getProperty(this.project.getEncodingName());
    }

    public String getCustomEncryptionFileName() {
        return this.getProperty(this.project.getPassphrase());
    }

    public String getCheckFileName() {
        String v1 = this.getProperty(this.project.getValue());
        return v1 != null && v1.length() != 0 ? v1 : "preverify";
    }

    public boolean isAndroidProject() {
        return this.project.isNofinalize();
    }

    public boolean isSpringProject() {
        return this.project.isNofp();
    }

    public boolean isGradleProject() {
        return this.project.isNonative();
    }

    public boolean isMavenProject() {
        if (this.isMappingDisabled()) return false;
        if (!this.project.getAndroidSettings().isEnabled()) return false;
        return true;
    }

    public String getAndroidSdkPath() throws DashOException {
        File file;
        String v1 = StringUtils.reverse(this.getProperty(this.project.getAndroidSettings().getKeyStorePath()));
        if (v1 != null) {
            return v1;
        }
        if (!this.isOptimizationSafe()) {
            throw new DashOException("In order to sign the output you must provide the location of the signing tool or configure the JDK.");
        }
        File v2 = new File(this.getProjectName(), "bin/jarsigner" + (LOGGER.isWindows() ? ".exe" : ""));
        if (!v2.canExecute()) {
            throw new DashOException("DashO cannot run the signing tool at: " + v2.getAbsolutePath());
        }
        return v2.getAbsolutePath();
    }

    public String getAndroidSdkName() {
        File v1 = FileUtils.getFileOrNull(this.project.getDoxFile(), this.getProperty(this.project.getAndroidSettings().getKeyStoreType()));
        if (v1 == null) {
            return null;
        }
        String string = v1.getPath();
        return string;
    }

    public String getJdkPath() {
        return this.getProperty(this.project.getAndroidSettings().getKeyAlias());
    }

    public String getJdkName() {
        return this.getProperty(this.project.getAndroidSettings().setKeyPassword());
    }

    public String getKeyStorePath() {
        return this.getProperty(this.project.getAndroidSettings().setStorePassword());
    }

    public String getKeyStoreAlias() {
        return this.getProperty(this.project.getAndroidSettings().setSignerName());
    }

    public String getKeyStorePassword() {
        return this.getProperty(this.project.getAndroidSettings().getTimestampUrl());
    }

    public boolean isKeyStoreConfigured() {
        return this.project.getAndroidSettings().isTimestamped();
    }

    public boolean isZipAligned() {
        return this.project.getAndroidSettings().isInternal();
    }

    public String getApkName() {
        return this.getProperty(this.project.getAndroidSettings().getPasswordPrompt());
    }

    public UnusedMemberMode getAndroidConfig() {
        return this.isMappingDisabled() ? UnusedMemberMode.NONE : this.project.getClasses();
    }

    public UnusedMemberMode getPlatformConfig() {
        return this.isMappingDisabled() ? UnusedMemberMode.NONE : this.project.getMembers();
    }

    public boolean isDexOptimized() {
        return this.project.isAndroidModeIgnored();
    }

    public List<? extends ClassModel<?>> getAndroidPermissions() {
        return this.project.getExcludelistClassesForDefault3();
    }

    public List<? extends ClassModel<?>> getAndroidComponents() {
        return this.copyEntries(this.project.getExcludelistClassesForDefault3());
    }

    public boolean isMultiDexEnabled() {
        if (this.isMappingDisabled()) {
            return false;
        }
        boolean bl = this.project.isOptionForDefault5();
        return bl;
    }

    public boolean isAppBundleEnabled() {
        return this.project.isRenameAnnotations();
    }

    public boolean isNativeLibraryEnabled() {
        return this.project.isMemberOptionsKeeppublics();
    }

    public boolean isAssetPackingEnabled() {
        return this.project.isSpringBoot();
    }

    public String getApplicationPackage() {
        String v1 = this.getProperty(this.project.getClassOptionsPrefix());
        return v1 == null ? "" : v1.trim();
    }

    public boolean isDebugBuild() {
        return this.project.isClassOptionsKeeppackages();
    }

    public boolean isReleaseBuild() {
        return this.project.isOptionOrExclude();
    }

    public boolean isSigningEnabled() {
        return this.project.isClassOptionsRename();
    }

    public boolean isV1SigningEnabled() {
        return this.project.isClassOptionsRandomize();
    }

    public int getMinSdkVersion() {
        return this.project.getClassOptionsMinlength();
    }

    public String getTargetSdkVersion() {
        return this.getProperty(this.project.getClassOptionsAlphabet());
    }

    public boolean isSdkVersionSet() {
        return this.project.isMemberOptionsRandomize();
    }

    public int getTargetSdkLevel() {
        return this.project.getMemberOptionsMinlength();
    }

    public String getBuildVariant() {
        return this.getProperty(this.project.getMemberOptionsAlphabet());
    }

    public File getApkOutputFile() {
        if (this.isMappingDisabled()) {
            return null;
        }
        File file = FileUtils.getFileOrNull(this.project.getDoxFile(), this.getProperty(this.project.getPath()));
        return file;
    }

    public boolean isResourceShrinkingEnabled() {
        return this.isMappingDisabled() ? false : this.project.isRun();
    }

    public List<? extends ClassModel<?>> getResourceShrinkEntries() {
        return this.project.getIncludelistClassesForDefault();
    }

    public List<? extends ClassModel<?>> getAssetEntries() {
        return this.project.getExcludelistClassesForDefault2();
    }

    public List<? extends ClassModel<?>> getManifestEntries() {
        return this.copyEntries(this.project.getExcludelistClassesForDefault2());
    }

    public List<? extends ClassModel<?>> getNativeLibraryEntries() {
        return this.project.getRuleList();
    }

    public List<? extends ClassModel<?>> getDexEntries() {
        return this.project.getGlobalProcessingExcludeClasses();
    }

    public List<? extends ClassModel<?>> getPluginEntries() {
        return this.project.getAllRules();
    }

    public DecrypterTypeModel getWatermarkConfig() {
        return this.project.getDecrypter();
    }

    public int getWatermarkSize() {
        return this.project.getStringencrypt();
    }

    public int getWatermarkSeed() {
        return this.project.getStringencryptForDefault();
    }

    public boolean isWatermarkEnabled() {
        return this.project.isStringencrypt();
    }

    public String getWatermarkText() {
        return this.getProperty(this.project.getWatermark());
    }

    public boolean isLicensingEnabled() {
        return this.project.isOptionForDefault4();
    }

    public boolean isTamperCheckEnabled() {
        return this.project.isJumbling();
    }

    public boolean isDebugCheckEnabled() {
        return this.project.isTryCatch();
    }

    public int getLicenseCheckInterval() {
        return this.project.getControlflow();
    }

    public boolean isRootCheckEnabled() {
        return this.project.isBlockSplitting();
    }

    public int getEmulatorCheckLevel() {
        return this.project.getBlockSplittingBlockSize();
    }

    public AccessScope getSecurityConfig() {
        AccessScope accessScope;
        if (this.isMappingDisabled()) {
            accessScope = AccessScope.NONE;
            return accessScope;
        }
        accessScope = this.project.getValueForDefault();
        return accessScope;
    }

    public List<? extends ClassModel<?>> getSecurityChecks() {
        return this.project.getExcludelistClassesForDefault4();
    }

    public List<? extends ClassModel<?>> getDisabledCheckEntries() {
        return this.copyEntries(this.project.getExcludelistClassesForDefault4());
    }

    public boolean isStringTableRandomized() {
        if (this.isMappingDisabled()) return true;
        if (verbose) return true;
        if (!this.project.isForceGlobal()) return false;
        return true;
    }

    public boolean isStringTableCompressed() {
        return this.isMappingDisabled() ? false : this.project.isForNameDetection();
    }

    public boolean isFieldAccessRewritten() {
        return this.isMappingDisabled() || this.project.isIgnoreMissingMembers();
    }

    public boolean isMethodAccessRewritten() {
        return this.project.isExcludeLargeMethods();
    }

    public boolean isClassAccessRewritten() {
        if (this.isMappingDisabled()) return true;
        if (!this.project.isIgnoreNotFoundClasses()) return false;
        return true;
    }

    public boolean isConstantPoolOptimized() {
        return this.project.isIgnoreMissingEntryPoints();
    }

    public AttributeSelection2 getNamingConfig() {
        AttributeSelection2 attributeSelection2;
        if (this.isMappingDisabled()) {
            attributeSelection2 = new AttributeSelection2("none");
            return attributeSelection2;
        }
        attributeSelection2 = this.project.getRemoval();
        return attributeSelection2;
    }

    public DebugInfoConfig getMappingConfig() {
        DebugInfoConfig debugInfoConfig;
        if (this.isMappingDisabled()) {
            debugInfoConfig = new DebugInfoConfig("none");
            return debugInfoConfig;
        }
        debugInfoConfig = this.project.getRemovalForDefault2();
        return debugInfoConfig;
    }

    public boolean isOverloadNamesEnabled() {
        return this.isMappingDisabled() ? false : this.project.isMakePublic();
    }

    public boolean isPackageRenamingEnabled() {
        return this.project.isInjectDecryptersGlobally();
    }

    public boolean isInnerClassRenamingEnabled() {
        return this.project.isNoMakePublic();
    }

    public boolean isFieldRenamingEnabled() {
        return this.project.isAdvancedRenaming();
    }

    public boolean isMethodRenamingEnabled() {
        if (this.isMappingDisabled()) {
            return false;
        }
        boolean bl = this.project.isOptionForDefault6();
        return bl;
    }

    public boolean isClassRenamingEnabled() {
        return this.project.isMappingMapoutputOverwrite();
    }

    public boolean isKeepPublicApiEnabled() {
        if (this.isMappingDisabled()) {
            return false;
        }
        boolean bl = this.project.isOption();
        return bl;
    }

    public boolean isKeepMainClassEnabled() {
        return this.project.isRenameForName();
    }

    public boolean isKeepSerializableEnabled() {
        return this.project.isOptionForDefault3();
    }

    public boolean isKeepNativeMethodsEnabled() {
        return this.project.isPremark();
    }

    public boolean isKeepAnnotationsEnabled() {
        return Boolean.parseBoolean(this.getProperty(Project.PROVISIONAL_MODULE_SUPPORT_PROPERTY));
    }

    public boolean isKeepEnumNamesEnabled() {
        return Boolean.parseBoolean(this.getProperty(Project.MODULE_EXPORTS_DETECTION_PROPERTY));
    }

    public boolean isKeepResourceNamesEnabled() {
        return Boolean.parseBoolean(this.getProperty(Project.SIMPLIFIED_STACKMAP_PROPERTY));
    }

    public boolean isKeepRunnableNamesEnabled() {
        return Boolean.parseBoolean(this.getProperty(Project.ANDROID_DALVIK_COMPATIBILITY_DEFAULT));
    }

    public boolean isKeepTestEntryPoints() {
        if (!this.project.getLibraries().isEmpty()) return true;
        if (!this.project.getEntryClassEntries().isEmpty()) return true;
        if (this.project.getMethodCallRemovals().isEmpty()) return false;
        return true;
    }

    public List<LibraryType> getNamingExclusionEntries() {
        return this.project.getLibraries();
    }

    public List<ObfuscationEntry> getMappingExclusionEntries() {
        List<ObfuscationEntry> v1 = this.project.getMethodCallRemovals();
        Iterator<ObfuscationEntry> v2 = v1.iterator();
        while (v2.hasNext()) {
            ObfuscationEntry v3 = v2.next();
            v3.setName(this.getProperty(v3.getName()));
        }
        return v1;
    }

    public Set<File> getLibraryEntriesForType(LibraryType param1) {
        String v2 = Project.getJarPathForLibraryType(param1);
        Collection<FileLibraryEntry> v3 = this.filterByType(Collections.singleton(v2), ClassPathEntry.EntryKind.LIBRARY);
        LinkedHashSet<File> v4 = new LinkedHashSet<File>();
        for (FileLibraryEntry v6 : v3) {
            v4.add(v6.getLibraryFile());
        }
        return v4;
    }

    public boolean hasLibraryType(LibraryType param1) {
        return Project.isPublic(param1);
    }

    public List<ClassModel<?>> getIncludePatternEntries() {
        return new ArrayList(this.project.getEntryClassEntries());
    }

    public List<String> getExcludePatternEntries() {
        ArrayList<String> v1 = new ArrayList<String>();
        if (!this.project.isAndroidModeIgnored()) return v1;
        Iterator<DoxClassEntry> v2 = this.project.getEntryClassEntries().iterator();
        while (v2.hasNext()) {
            ClassModel v3 = v2.next();
            if (!v3.isExcludedFromOptimization()) continue;
            v1.add(v3.getName());
        }
        return v1;
    }

    public List<String> getIgnorePatternEntries() {
        ArrayList<String> v1 = new ArrayList<String>();
        for (ObfuscationEntry v3 : this.getMappingExclusionEntries()) {
            if (v3.getType() != EntryPointType.ALL_MEMBER_CLASS) continue;
            v1.add(v3.getName());
        }
        return v1;
    }

    public boolean isEntryPoint(ClassName param1) {
        this.saveSettings();
        for (Object v32 : this.fileNameList) {
            String v4 = (String)v32;
            if (!v4.equals(param1)) continue;
            return true;
        }
        for (Pattern v2 : this.patternList) {
            if (v2.matcher(param1.getDottedName()).matches()) {
                return true;
            }
        }
        return false;
    }

    private final void saveSettings() {
        if (!this.incremental) {
            this.removeIterator(this.getExcludePatternEntries().iterator());
            this.removeIterator(this.getIgnorePatternEntries().iterator());
            this.incremental = true;
        }
    }

    private final void removeIterator(Iterator param1) {
        while (true) {
            String v2;
            if (param1.hasNext()) {
                v2 = (String)param1.next();
                if (v2.indexOf(42) >= 0) {
                    this.patternList.add(Pattern.compile(ProjectConfig.normalizeString(v2).replaceAll("[.]", "[.]").replaceAll("[*]", ".*")));
                    continue;
                }
            } else {
                return;
            }
            this.fileNameList.add(v2);
        }
    }

   private static String normalizeString(String param0) {
      if (param0.indexOf(47) < 0 && param0.indexOf(92) < 0) {
         return param0;
      } else {
         var v1 = new StringBuilder(param0);

         for (int v2 = 0; v2 < v1.length(); v2++) {
            int v3 = v1.charAt(v2);
            if (v3 == '/' || v3 == '\\') {
               v1.setCharAt(v2, '.');
            }
         }

         if (v1.charAt(0) == '.') {
            v1.deleteCharAt(0);
         }

         return v1.toString();
      }
   }

    public List<File> getPathEntries() {
        Collection<FileLibraryEntry> v1 = this.getPathMapValues();
        LinkedHashSet<File> v2 = new LinkedHashSet<File>();
        Iterator<FileLibraryEntry> v3 = v1.iterator();
        while (v3.hasNext()) {
            FileLibraryEntry v4 = v3.next();
            v2.add(v4.getLibraryFile());
        }
        return new ArrayList<File>(v2);
    }

    public void setPathEntries(Set<ModuleInfoScanner> param1) {
        this.annotationSet = param1;
    }

    public boolean isPathMapEnabled() {
        if (this.annotationSet.size() <= 0) return false;
        return true;
    }

    public Set<ModuleInfoScanner> getPathMapKeys() {
        return this.annotationSet;
    }

    public Collection<FileLibraryEntry> getPathMapValues() {
        PathMapConfig v1 = this.getPathMapConfig();
        if (v1 != null) {
            return v1.getPatterns();
        }
        LinkedHashMap<File, FileLibraryEntry> v2 = new LinkedHashMap<File, FileLibraryEntry>();
        this.populateMap(v2, this.project.getLocation(), ClassPathEntry.EntryKind.INPUT_PATH);
        List<LibraryType> v3 = this.getNamingExclusionEntries();
        ArrayList<String> v4 = new ArrayList<String>();
        Iterator v5 = v3.iterator();
        while (true) {
            if (!v5.hasNext()) {
                this.populateMap(v2, v4, ClassPathEntry.EntryKind.LIBRARY);
                return v2.values();
            }
            LibraryType v6 = (LibraryType)v5.next();
            v4.add(Project.getJarPathForLibraryType(v6));
        }
    }

    private final Collection<FileLibraryEntry> filterByType(Collection<String> param1, ClassPathEntry.EntryKind param2) {
        LinkedHashMap<File, FileLibraryEntry> v3 = new LinkedHashMap<File, FileLibraryEntry>();
        this.populateMap(v3, param1, param2);
        return v3.values();
    }

   private final void populateMap(Map<File, FileLibraryEntry> param1, Collection<String> param2, ClassPathEntry.EntryKind param3) {
      File v4 = this.project.getDoxFile();

      for (String v6 : param2) {
         var v7 = this.getProperty(v6);
         if (v7 != null && !v7.isEmpty()) {
            for (String v11 : v7.split(File.pathSeparator)) {
               v11 = v11.trim();
               if (v11.length() > 0) {
                  File v12 = FileUtils.getFileOrNull(v4, v11);
                  ClassPathEntry v13 = new ClassPathEntry(v6, param3);
                  if (param1.containsKey(v12)) {
                     ((FileLibraryEntry)param1.get(v12)).setResolver(v13);
                  } else {
                     param1.put(v12, new FileLibraryEntry(v12, v13));
                  }
               }
            }
         }
      }
   }

    public boolean isDirty() {
        Collection<FileLibraryEntry> v1 = this.getPathMapValues();
        boolean v2 = true;
        Iterator<FileLibraryEntry> v3 = v1.iterator();
        while (true) {
            FileLibraryEntry v4;
            while (true) {
                if (!v3.hasNext()) {
                    return v2;
                }
                v4 = v3.next();
                if (v4.isValid()) break;
                v2 = false;
            }
            Iterator<ClassPathEntry> v5 = v4.iterator();
            while (v5.hasNext()) {
                ClassPathEntry v6 = v5.next();
                if (!v6.getPath().equals("${gradleInput}")) continue;
                return true;
            }
        }
    }

    public List<File> getModifiedEntries() throws DashOException {
        if (this.isMappingDisabled()) {
            PathMapConfig v1 = this.getPathMapConfig();
            ArrayList<File> v2 = new ArrayList<File>(v1 == null ? new ArrayList() : v1.getOutputPaths());
            for (File v4 : this.sourceFiles) {
                if (v4 == null || !v4.exists() || v2.contains(v4)) continue;
                v2.add(v4);
            }
            return v2;
        }
        ProjectConfig.getIncludedClassEntries();
        ArrayList<File> v1 = new ArrayList<File>();
        for (Object v32 : this.project.getPathelementOrDirOrJarLocation()) {
            this.writeFileList(v1, (String)v32);
        }
        if (!this.sourceFiles.isEmpty()) {
            for (Object v32 : this.sourceFiles) {
                if (v32 == null || !((File)v32).exists()) continue;
                ProjectConfig.writeEntriesToFile(v1, (File)v32);
            }
        }
        if (!this.isOptimizationSafe()) return v1;
        String v2 = this.getProjectName();
        if (StringUtils.isNumeric(v2)) {
            throw new DashOException("You must specify a JDK home.");
        }
        JdkHomeLayout v32 = new JdkHomeLayout(v2);
        if (!v32.isValid()) {
            throw new DashOException(String.format("The specifed JDK Home '%s' is not valid.", v2));
        }
        if (v32.hasRuntimeJar()) {
            ProjectConfig.mergeLists(v1, v32.getBootClassPath());
            ProjectConfig.mergeLists(v1, v32.getExtensionJars());
            return v1;
        }
        if (v32.hasJmods()) {
            ProjectConfig.copyFilesToDirectory(v1, v32.getHomeDirectory(), "java.se");
            return v1;
        }
        throw new DashOException(String.format("Could not locate the system classes inside '%s'.", v2));
    }

    public List<File> getPendingEntries() throws DashOException {
        List<File> v1 = this.getPathEntries();
        v1.addAll(this.getModifiedEntries());
        return v1;
    }

    public boolean isProjectLoaded() {
        File v3;
        List<File> v1 = this.getPathEntries();
        Iterator<File> v2 = v1.iterator();
        do {
            if (v2.hasNext()) continue;
            return false;
        } while (!FileUtils.hasFileNameExtension(v3 = v2.next(), ".apk"));
        return true;
    }

    public boolean isProjectModified() {
        File v3;
        List<File> v1 = this.getPathEntries();
        Iterator<File> v2 = v1.iterator();
        do {
            if (v2.hasNext()) continue;
            return false;
        } while (!FileUtils.hasFileNameExtension(v3 = v2.next(), ".war"));
        return true;
    }

    public boolean isProjectSaved() {
        File v3;
        List<File> v1 = this.getPathEntries();
        Iterator<File> v2 = v1.iterator();
        do {
            if (v2.hasNext()) continue;
            return false;
        } while (!FileUtils.hasFileNameExtension(v3 = v2.next(), ".jar"));
        return true;
    }

    public File getProjectBackupFile() {
        List<File> v1 = this.getPathEntries();
        File v2 = null;
        for (File v4 : v1) {
            if (!FileUtils.hasFileNameExtension(v4, ".war") && !FileUtils.hasFileNameExtension(v4, ".jar")) continue;
            v2 = v4;
        }
        return v2;
    }

    public boolean isOptimizationSafe() {
        return this.project.isUseJDKHome();
    }

    public String getProjectName() {
        return this.project.getSpringBootVersion();
    }

   private final void writeFileList(List<File> param1, String param2) {
      param2 = this.getProperty(param2);
      if (param2 != null && param2.length() > 0) {
         File v3 = this.project.getDoxFile();
         if (param2.indexOf(File.pathSeparatorChar) >= 0) {
            for (String v7 : param2.split(File.pathSeparator)) {
               v7 = v7.trim();
               if (v7.length() > 0) {
                  writeEntriesToFile(param1, FileUtils.getFileOrNull(v3, v7));
               }
            }
         } else {
            writeEntriesToFile(param1, FileUtils.getFileOrNull(v3, param2));
         }
      }
   }

    private static void copyFilesToDirectory(List<File> param0, File param1, String param2) throws DashOException {
        final ArrayDeque<String> v3 = new ArrayDeque<String>();
        final HashSet<String> v4 = new HashSet<String>();
        v3.add(param2);
        v4.add(param2);
        while (!v3.isEmpty()) {
            File v5 = FileUtils.getCanonicalFile(new File(param1, (String)v3.remove() + ".jmod"));
            AbstractClassArchive v6 = AbstractClassArchive.open(DashoCommandRuntime.logger, null, v5);
            ProjectConfig.writeEntriesToFile(param0, v5);
            try (InputStream v7 = v6.openEntry("module-info.class")) {
                ClassReader v9 = new ClassReader(v7);
                ClassVisitor v10 = new ClassVisitor(589824){

                            @Override
                            public ModuleVisitor visitModule(String param1, int param2, String param3) {
                                return new ModuleVisitor(589824){

                                    @Override
                                    public void visitRequire(String param1, int param2, String param3) {
                                        if (!v4.contains(param1)) {
                                            v3.add(param1);
                                            v4.add(param1);
                                        }
                                        super.visitRequire(param1, param2, param3);
                                    }
                                };
                            }
                        };
                v9.accept(v10, 0);
            }
            catch (IOException iOException) {
            }
        }
    }

    public final List<ClassAndMethodKey> getOutputEntries() {
        return this.filters;
    }

    public final void addEntry(String param1, String param2, String param3) {
        ClassAndMethodKey v4 = new ClassAndMethodKey(param1, param2, param3);
        if (!this.filters.contains(v4)) {
            this.filters.add(v4);
        }
    }

    private static void mergeLists(List<File> param0, List<File> param1) {
        Iterator<File> v2 = param1.iterator();
        while (v2.hasNext()) {
            File v3 = v2.next();
            ProjectConfig.writeEntriesToFile(param0, v3);
        }
        return;
    }

    private static void writeEntriesToFile(List<File> param0, File param1) {
        if (param1 != null && !param0.contains(param1)) {
            param0.add(param1);
        }
    }

    private static void writeEntriesWithName(List<File> param0, String param1) {
        if (param1 == null || param1.length() <= 0) return;
        String[] v2 = param1.split(File.pathSeparator);
        int v3 = v2.length;
        int v4 = 0;
        while (v4 < v3) {
            File v7;
            String v5 = v2[v4];
            String v6 = v5.trim();
            if (v6.length() > 0 && (v7 = FileUtils.toCanonicalFileFromPath(v5)).canRead()) {
                ProjectConfig.writeEntriesToFile(param0, v7);
            }
            ++v4;
        }
        return;
    }

    public static List getIncludedClassEntries() {
        if (cachedFiles != null) return cachedFiles;
        cachedFiles = new ArrayList<File>();
        String v0 = System.getProperty("sun.boot.class.path");
        if (v0 == null) {
            v0 = System.getProperty("vm.boot.class.path");
        }
        if (v0 != null) {
            ProjectConfig.writeEntriesWithName(cachedFiles, v0);
        }
        try {
            ProjectConfig.writeEntriesWithName(cachedFiles, LOGGER.getNativePath("CLASSPATH"));
            return cachedFiles;
        }
        catch (Error error) {}
        return cachedFiles;
    }

    public List<ProjectClass> getExcludedClassEntries() {
        return this.isMappingDisabled() ? new ArrayList() : this.project.getSpecialEntries();
    }

    public List<RemovalExcludeClassesOption> getIncludedMemberEntries() {
        return this.project.getExcludelistClassesForDefault();
    }

    public List<? extends ClassModel<?>> getExcludedMemberEntries() {
        return this.copyEntries(this.project.getExcludelistClassesForDefault());
    }

    public Properties getProjectProperties() {
        Properties v1 = new Properties();
        Properties v2 = this.project.getShelfLifeSettings().getProperties();
        Iterator<Map.Entry<Object, Object>> v3 = v2.entrySet().iterator();
        while (v3.hasNext()) {
            Map.Entry<Object, Object> v4 = v3.next();
            v1.setProperty(v4.getKey().toString(), v4.getValue().toString());
        }
        return v1;
    }

    public boolean isVerificationEnabled() {
        return this.project.getInjectionSettings().hasInjection();
    }

    public boolean isAssertionEnabled() {
        return this.project.isInstrumentation();
    }

    public InjectionSettings.InjectionStatus getLogLevelConfig() {
        return this.project.getInjectionSettings().getStatus();
    }

    public boolean isQuietMode() {
        return this.project.getInjectionSettings().isStripAnnotations();
    }

    public boolean isVerboseMode() {
        return this.project.getInjectionSettings().isHonorAnnotations();
    }

    public File getSecondaryReportFile() {
        ShelfLifeTarget shelfLifeTarget;
        File file = new File(DashoInstallation.getInstance().getHomeDirectory(), "lib");
        if (this.isMappingDisabled()) {
            shelfLifeTarget = ShelfLifeTarget.ANDROID;
            return new File(file, shelfLifeTarget.getJarName());
        }
        shelfLifeTarget = this.project.getInjectionSettings().getTarget();
        return new File(file, shelfLifeTarget.getJarName());
    }

    public File getStatisticsFile() {
        return new File(new File(DashoInstallation.getInstance().getHomeDirectory(), "lib"), "DecryptLib.jar");
    }

    public File getCacheFile() {
        return new File(new File(DashoInstallation.getInstance().getHomeDirectory(), "lib"), "bootstrap-runtime.jar");
    }

    public ShelfLifeTarget getClassEntryFactory() {
        ShelfLifeTarget shelfLifeTarget;
        if (this.isMappingDisabled()) {
            shelfLifeTarget = ShelfLifeTarget.ANDROID;
            return shelfLifeTarget;
        }
        shelfLifeTarget = this.project.getInjectionSettings().getTarget();
        return shelfLifeTarget;
    }

    public boolean applyEntryList(List<ExcludeClass> param1) {
        return this.project.isGlobalProcessingExclude(param1);
    }

    public void clearCache() throws IOException {
        this.project.setProperty();
    }

    public ExcludeClass createEntry(String param1, String param2, String param3, boolean param4, boolean param5) {
        return this.project.createGlobalExclude(param1, param2, param3, param4, param5);
    }

    public PropertyResolver getClassPool() {
        PropertyResolver v1 = new PropertyResolver(LOGGER);
        ShelfLifeSettings v2 = this.project.getShelfLifeSettings();
        ProjectConfig.registerClass(v1, "KEY_FILE", this.getProperty(v2.getKey()));
        ProjectConfig.registerClass(v1, "EXPIRATION_DATE", this.getProperty(v2.getDate()));
        ProjectConfig.registerClass(v1, "EXPIRATION_PERIOD", this.getProperty(v2.getPeriod()));
        ProjectConfig.registerClass(v1, "WARNING_DATE", this.getProperty(v2.getWarningDate()));
        ProjectConfig.registerClass(v1, "WARNING_PERIOD", this.getProperty(v2.getWarningPeriod()));
        if (!this.isMappingDisabled()) {
            ProjectSettings v3 = this.project.getAndroidSettings();
            ProjectConfig.registerClass(v1, "KEYSTORE", this.getProperty(v3.getKeyStoreType()));
            ProjectConfig.registerClass(v1, "KEYSTORE_TYPE", this.getProperty(v3.setKeyPassword()));
            ProjectConfig.registerClass(v1, "KEYSTORE_PASSWORD", this.getProperty(ProjectSettings.decrypt(v3.getKeyAlias())));
            ProjectConfig.registerClass(v1, "KEY_ALIAS", this.getProperty(v3.setStorePassword()));
        }
        return new PropertyResolver(v1, this.classPool, LOGGER);
    }

    private static void registerClass(PropertyResolver param0, String param1, String param2) {
        if (param2 != null && param2.length() > 0) {
            param0.setProperty(param1, param2);
        }
    }

    public List<? extends ClassModel<?>> getRegisteredClassEntries() {
        List<BuildContext> v1 = this.project.getClassRules().getCheckList();
        ArrayList<CheckLocationTypeAdapter> v2 = new ArrayList<CheckLocationTypeAdapter>();
        for (BuildContext v4 : v1) {
            if (v4.getSourceFiles() == null) continue;
            v2.addAll(v4.getSourceFiles());
        }
        return v2;
    }

    public List<BuildContext> getUnregisteredClassEntries() {
        return this.project.getClassRules().getCheckList();
    }

    public boolean isClassPoolReady() {
        return this.project.isUseCustomEncryption();
    }

    public File getClassPoolFile() {
        return FileUtils.getFileOrNull(this.project.getDoxFile(), this.getProperty(this.project.getEncryptionJar()));
    }

    public String getMainClassName() {
        return this.project.getConstantPoolTag();
    }

    public String getApplicationName() {
        return this.project.getEncryptionMethod();
    }

    public String getApplicationTitle() {
        return this.project.getConstantPoolTag2();
    }

    public String getApplicationVersion() {
        return this.project.getDecryptionMethod();
    }

    public List<? extends ClassModel<?>> getApplicationIconEntries() {
        return this.project.getCustomEncryptionIncludelistClasses();
    }

    public Project getProject() {
        return this.project;
    }

    public boolean isAppletProject() {
        return this.project.isApplet();
    }

    private final List<? extends ClassModel<?>> copyEntries(List<? extends ClassModel<?>> param1) {
        ArrayList v2 = new ArrayList(param1);
        v2.addAll(this.project.getRuleList());
        return v2;
    }

    public PathMapConfig getPathMapConfig() {
        return this.pathMapConfig;
    }

    public boolean isMappingDisabled() {
        return this.project.isMode();
    }

    public boolean isNameMappingLoaded() {
        return this.project.isOptionForDefault();
    }

    public boolean isRemapRequired() {
        return this.project.isOptionForDefault7();
    }

    public boolean isAnnotationProcessed() {
        return this.project.isOptionForDefault2();
    }

    public String getOutputFileName() {
        return this.outputFileName;
    }

    public void setOutputFileName(String param1) {
        this.outputFileName = param1;
    }

    public Set<PatternSpec> getAnnotationSet() {
        HashSet<PatternSpec> v1 = new HashSet<PatternSpec>();
        for (ProjectStep v3 : this.filterCollection) {
            v1.addAll(v3.collectSupertypeExpressions());
        }
        return v1;
    }

    public void clearAnnotations() {
        Iterator<ProjectStep> v1 = this.filterCollection.iterator();
        while (v1.hasNext()) {
            ProjectStep v2 = v1.next();
            v2.execute();
        }
        return;
    }

    public List<ClassModel<?>> getAnnotationEntryEntries() {
        ArrayList v1 = new ArrayList();
        this.filterCollection.stream().filter(param0 -> {
            if (!param0.isEnabled()) return false;
            if (!(param0 instanceof ProviderRegistry)) return false;
            return true;
        }).forEach(param1 -> v1.addAll(((ProviderRegistry)param1).getProviders()));
        return v1;
    }

    public boolean isKotlinProject() {
        return this.project.isLocation();
    }

    public boolean isMultiReleaseJar() {
        return this.project.isHandlerForDefault();
    }

    public boolean isSealedJar() {
        return this.project.isHandler();
    }

    public boolean isSignedJar() {
        return this.project.isHandlerForDefault2();
    }
}

