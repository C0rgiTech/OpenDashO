package com.preemptive.dasho.engine.strings;

import com.preemptive.dasho.bytecode.model.*;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.engine.DashoCommandRuntime;
import com.preemptive.dasho.engine.TaskProgressReporter;
import com.preemptive.dasho.engine.protection.ShelfLifeConstants;
import com.preemptive.dasho.engine.rename.RenameRegistry;
import com.preemptive.dasho.project.model.AbstractPatternRule;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.project.rules.PatternRuleMatcher;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.support.logging.UnsupportedFormatException;
import com.preemptive.dasho.support.text.TextAndEscape;
import com.preemptive.exception.CustomEncryptionException;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.DashOException;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;

import java.io.*;
import java.util.*;
import java.util.regex.PatternSyntaxException;

public class StringDecrypterConfigurator {
    private static final Comparator<ClassInfo> DEFAULT_EXCLUDED_PREFIXES = (param0, param1) -> {
        int v2 = param0.getBinaryName().length() - param1.getBinaryName().length();
        if (v2 == 0 && (v2 = param1.getFields().size() - param0.getFields().size()) == 0) {
            v2 = param1.getInnerClassCount() - param0.getInnerClassCount();
        }
        return v2;
    };
    private static final List<String> REPLACEABLE_STRING_METHODS = Collections.unmodifiableList(Arrays.asList("concat", "copyValueOf", "endsWith", "equals", "getChars", "indexOf", "insert", "lastIndexOf", "regionMatches", "replace", "split", "startsWith", "subSequence", "substring", "toString", "valueOf"));
    private final ProjectConfig decrypterFactory;
    private final LogPrintStream logStream;
    private final RenameRegistry randomSource;
    private final InstrumentedClassLoader decompiler;
    private final DecrypterTypeModel classPool;
    private final Map<String, List<InjectionPlan>> configuredDecrypters;
    private ClassInfo[] generatedClasses;
    private final Map<String, List<ClassInfo>> decrypterClasses;
    private final List<FieldItem> stringCipherConfigs;
    private final boolean customEncryptionConfigured;
    private final int decrypterLevel;
    private final int encryptionKeyLength;
    private final StringLengthStatistics cipherSettings;
    private final Map<String, Set<String>> excludedNames;
    private static final List<Integer> KEY_LENGTH_CHOICES = Collections.unmodifiableList(Arrays.asList(1, 2, 1, 2, 3, 4, 3, 4, 3, 4));

    public StringDecrypterConfigurator(ProjectConfig param1, LogPrintStream param2, RenameRegistry param3) {
        boolean v4;
        block8:
        {
            block6:
            {
                block7:
                {
                    block5:
                    {
                        this.configuredDecrypters = new HashMap<String, List<InjectionPlan>>();
                        this.decrypterClasses = new HashMap<String, List<ClassInfo>>();
                        this.stringCipherConfigs = new ArrayList<FieldItem>();
                        this.cipherSettings = new StringLengthStatistics(this);
                        this.excludedNames = new HashMap<String, Set<String>>();
                        this.decrypterFactory = param1;
                        this.logStream = param2;
                        this.randomSource = param3;
                        this.decompiler = new InstrumentedClassLoader(param1.isClassPoolReady(), param1.getClassPoolFile(), param1.getMainClassName(), param1.getApplicationName(), param1.getApplicationTitle(), param1.getApplicationVersion());
                        if (this.hasConfiguredDecrypters()) {
                            this.decrypterLevel = param1.getWatermarkSize();
                            this.encryptionKeyLength = param1.getWatermarkSeed();
                        } else {
                            this.decrypterLevel = 2;
                            this.encryptionKeyLength = 10;
                        }
                        v4 = false;
                        if (!this.isStringCipherEnabled()) break block5;
                        this.classPool = param1.getWatermarkConfig();
                        if (this.classPool.getName() != null && !this.isDecrypterDisabled()) break block6;
                        break block7;
                    }
                    this.classPool = null;
                    break block8;
                }
                this.classPool.setName("**");
                this.classPool.setRegex(false);
                if (this.classPool.getModifierText() == null) {
                    this.classPool.setModifierText("public class");
                }
                break block8;
            }
            v4 = true;
        }
        this.customEncryptionConfigured = Boolean.parseBoolean(param1.getProperty("${INJECT_DECRYPTERS_GLOBALLY:-}")) || param1.isRenamingEnabled() || param1.getLibraryDirectory() == null || param1.isMappingDisabled() || v4;
        boolean v5 = false;
        File v6 = param1.getReportFile();
        if (this.hasConfiguredDecrypters() && !param1.isMappingDisabled() && v6 != null) {
            v5 = this.writeCipherClassFile(v6);
        }
        if (this.isStringCipherEnabled() && !v5) {
            this.shuffleKeyLengths();
        }
        this.resolveConfiguredDecrypters();
    }

    public void configure() {
        TaskProgressReporter.startPhase(TaskProgressReporter.TaskPhase.STRING_ENCRYPTION_DECRYPTERS);
        if (this.isEmptyConfig()) {
            var v1 = new StringBuilder();

            for (String v3 : this.decrypterClasses.keySet()) {
                List<ClassInfo> v4 = this.decrypterClasses.get(v3);
                if (v4.isEmpty()) {
                    throw new DashOError("No suitable place to insert string decrypter method : " + this.classPool.toString());
                }

                for (InjectionPlan v7 : this.configuredDecrypters.get(v3)) {
                    ClassInfo v8 = this.createDecrypterClass(v3, v7);
                    TaskProgressReporter.onClassStart(v8);
                    if (v8 == null) {
                        throw new DashOError("No suitable place to insert string decrypter " + v7.toString());
                    }

                    var v9 = v7.createStringPool(v8);
                    this.logStream.warn("Added string decrypter " + v9.getName());
                    if (!v8.isPublic()) {
                        if (this.decrypterFactory.isInnerClassRenamingEnabled()) {
                            this.logStream.printMessage(new UnsupportedFormatException("String decrypter " + v9.getName() + " placed in non-public class"));
                        } else {
                            v8.makePublic();
                        }
                    }

                    if (v8.isInterface()) {
                        throw new DashOError("String decrypter " + v9.getName() + " placed in an interface.");
                    }

                    var v10 = v7.getReport();
                    v10.setOwner(v8);

                    for (FieldItem v12 : this.stringCipherConfigs) {
                        if (v12.getOwner() == v8) {
                            String v13 = v12.getDescriptor();
                            if (!v13.equals(v8.getBinaryName())) {
                                throw new DashOError(
                                        "The new name for the configured String Decrypter "
                                                + v12.getTypeName()
                                                + ", "
                                                + v8.getRenamedName()
                                                + ", does not match the previous name "
                                                + v12.getDescriptor()
                                                + "."
                                );
                            }
                            break;
                        }
                    }

                    v10.setName(v8.getBinaryName());
                    v1.append(v10.getSignature());
                    TaskProgressReporter.onClassDone(v8, false);
                }

                if (this.decompiler.isInstrumented()) {
                    v1.append(this.decompiler.getClassFile().getSignature());
                }
            }

            if (!this.decrypterFactory.isMappingDisabled()) {
                this.writeCipherClass(v1.toString());
            }
        }

        TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.STRING_ENCRYPTION_DECRYPTERS);
    }

    private final void writeCipherClass(String param1) {
        if (this.isCustomEncryptionConfigured()) {
            return;
        }

        BufferedWriter v2 = null;
        try {
            File v3 = this.decrypterFactory.getSyntheticFile();
            if (!v3.exists()) {
                FileUtils.createParentDirectories(v3);
            }
            v2 = new BufferedWriter(new FileWriter(v3));
            v2.write(param1);
        } catch (FileNotFoundException v3) {
            throw new DashOError("Unable to find file: " + this.decrypterFactory.getSyntheticFile(), v3);
        } catch (IOException v3) {
            throw new DashOError("Error writing to: " + this.decrypterFactory.getSyntheticFile(), v3);
        } catch (NullPointerException v3) {
            this.logStream.printMessage(new UnsupportedFormatException("Unable to find the string encryption output map file. This file will be required to recreate the encryptions for an incremental obfuscation.  Please configure it."));
        } finally {
            if (v2 != null) {
                try {
                    v2.close();
                } catch (IOException iOException) {
                }
            }
        }
    }

    public List<ClassInfo> createDecrypters(Set<ClassInfo> param1) {
        List<ClassInfo> v2 = new ArrayList<ClassInfo>();
        if (!this.isEmptyConfig()) {
            return v2;
        } else {
            if (!this.stringCipherConfigs.isEmpty()) {
                for (ClassInfo var14 : param1) {
                    for (FieldItem var21 : this.stringCipherConfigs) {
                        if (var21.getTypeName().equals(var14.getResolvedRef())) {
                            var21.setOwner(var14);
                            if (!var14.isPublic() && this.decrypterFactory.isInnerClassRenamingEnabled() && !this.classPool.matchesType(var14)) {
                                throw new DashOError("Configured String Decrypter class '" + var14.getSimpleName() + "' no longer matches criteria and is not public.");
                            }

                            if (var14.isInterface() && !this.classPool.matchesType(var14)) {
                                throw new DashOError(
                                        "Configured String Decrypter class '" + var14.getSimpleName() + "' no longer matches criteria and is now an interface."
                                );
                            }

                            this.registerDecrypter(var14);
                        }
                    }
                }

                for (FieldItem var15 : this.stringCipherConfigs) {
                    if (var15.getOwner() == null) {
                        for (ClassInfo var22 : v2) {
                            if (var22.getBinaryName().equals(var15.getTypeName().getInternalName())) {
                                var15.setOwner(var22);
                                break;
                            }
                        }

                        if (var15.getOwner() == null) {
                            var var20 = this.createDecrypterFromConfig(var15);
                            v2.add(var20);
                            this.registerDecrypter(var20);
                        }
                    }
                }
            } else {
                var v3 = this.decrypterFactory.getNativeLibraryEntries();

                for (ClassInfo v5 : param1) {
                    if (!this.isExcluded(v5)
                            && !v5.getBinaryName().contains("$")
                            && !this.classPool.isExcludedPackage(v5.getInternalName())
                            && (this.classPool.matchesType(v5) || isMainClass(v5))
                            && !AbstractPatternRule.matchesTypeList(v3, v5)
                            && (!this.decrypterFactory.isMappingDisabled() || !v5.getBinaryName().endsWith("/R"))) {
                        this.registerDecrypter(v5);
                    }
                }

                if (this.customEncryptionConfigured) {
                    List<ClassInfo> var12 = this.decrypterClasses.get("GLOBAL");
                    if (var12 == null || var12.isEmpty()) {
                        throw new DashOError("Unable to add string decrypters, decrypter criteria matched no input classes: " + this.classPool);
                    }
                } else {
                    boolean var13 = false;

                    for (String v6 : this.getUsedClassNames()) {
                        var v7 = this.decrypterClasses.get(v6);
                        if (v7 != null && !v7.isEmpty()) {
                            var13 = true;
                        } else {
                            var v8 = new File(v6);
                            if (!ShelfLifeConstants.SHELF_LIFE_JARS.contains(v8.getName())) {
                                this.logStream
                                        .printMessage(
                                                new UnsupportedFormatException(
                                                        "Unable to add string decrypters for '"
                                                                + FileUtils.getRelativePath(this.decrypterFactory.getProjectFile(), v8)
                                                                + "', decrypter criteria matched no input classes: "
                                                                + this.classPool
                                                )
                                        );
                            }
                        }
                    }

                    if (!var13) {
                        throw new DashOError("Unable to add string decrypters, decrypter criteria matched no input classes: " + this.classPool);
                    }
                }

                v2.addAll(this.generateDecrypterClasses());
            }

            for (List<ClassInfo> var16 : this.decrypterClasses.values()) {
                var16.sort(DEFAULT_EXCLUDED_PREFIXES);
            }

            return v2;
        }
    }

    private static boolean isMainClass(ClassInfo param0) {
        BytecodeMethodModel v2;
        Iterator<BytecodeMethodModel> v1 = param0.getFields().iterator();
        do {
            if (v1.hasNext()) continue;
            return false;
        } while (!"main".equals((v2 = v1.next()).computeOriginalName()));
        return true;
    }

    private final boolean isExcluded(ClassInfo param1) {
        if (!param1.isInstrumentationClass()) return false;
        if (!this.customEncryptionConfigured) return false;
        return true;
    }

    private final List<ClassInfo> generateDecrypterClasses() {
        var v1 = new ArrayList();
        var v2 = new HashSet();

        for (String v4 : this.getUsedClassNames()) {
            var v5 = new ArrayList();
            var v6 = this.configuredDecrypters.get(v4);
            var v7 = this.decrypterClasses.get(v4);
            if (v7 != null) {
                int v8 = 0;

                for (int v9 = 0; v9 < v6.size(); v9++) {
                    var v10 = (ClassInfo) v7.get(v8);
                    var v11 = this.composeClassName(v10.getBinaryName(), v2);
                    if (v11 == null) {
                        v7.remove(v8);
                        if (v7.isEmpty()) {
                            throw new DashOError("Unable to create decryption classes");
                        }

                        v8 %= v7.size();
                    } else {
                        v2.add(v11);
                        var v12 = readGeneratedClass(new ClassName(v11));
                        v5.add(v12);
                        v8 = (v8 + 1) % v7.size();
                    }
                }

                this.decrypterClasses.put(v4, v5);
                v1.addAll(v5);
            }
        }

        return v1;
    }

    private final String composeClassName(String param1, Set<String> param2) {
        StringBuilder v3 = new StringBuilder();
        String v4 = null;
        ClassRepository v5 = DashoCommandRuntime.getClassRepository();
        v3.append(param1).append('$');
        int v6 = v3.length();
        int v7 = 1;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                ++v7;
            }
            if (v7 >= 1000) break;
            v3.setLength(v6);
            v3.append(v7);
            v4 = v3.toString();
            if (param2.contains(v4)) continue;
            try {
                v5.findClass(v4);
                continue;
            } catch (DashOException dashOException) {
            }
            break;
        }
        if (v7 < 1000) {
            return v4;
        }
        return null;
    }

    private final ClassInfo createDecrypterClass(String param1, InjectionPlan param2) {
        ClassInfo v3 = null;
        if (this.stringCipherConfigs.size() > 0) {
            FieldItem v4 = null;
            Iterator<FieldItem> v5 = this.stringCipherConfigs.iterator();
            while (v5.hasNext()) {
                FieldItem v6 = v5.next();
                if (v6.getValue() != param2) continue;
                v4 = v6;
                v3 = v6.getOwner();
                break;
            }
            if (v4 == null) {
                throw new DashOError("Error finding targetClass to restore cipher: " + param2.getReport().getSignature());
            }
            if (v3 != null) {
                String v7 = param2.getMode();
                String v8 = param2.getName();
                if (!StringDecrypterConfigurator.isNameAvailable(v3, v8, v7)) {
                    return v3;
                }
                throw new DashOError("Can't recreate cipher in " + v3.getBinaryName() + " due to a conflict with method '" + v7 + "'");
            }
            throw new DashOError(v4.getTypeName() + " has been removed.  Unable to restore cipher: " + param2.getReport().getSignature());
        }
        String v4 = param2.getMode();
        String v5 = param2.getName();
        List<ClassInfo> v6 = (List<ClassInfo>) this.decrypterClasses.get(param1);
        for (ClassInfo v8 : v6) {
            if (v8.findField(v4, v5) != null) continue;
            v3 = v8;
            break;
        }
        if (v3 == null) {
            return v3;
        }
        v6.remove(v3);
        v6.add(v3);
        return v3;
    }

    public MethodTransformer collectUnusedDecrypters() {
        for (List<InjectionPlan> v2 : this.configuredDecrypters.values()) {
            ArrayList<InjectionPlan> v3 = new ArrayList<InjectionPlan>();
            for (InjectionPlan v5 : v2) {
                if (v5.isEnabled()) continue;
                v3.add(v5);
            }
            v2.removeAll(v3);
        }
        boolean bl = !this.customEncryptionConfigured;
        return new StringEncryptionEngine(this.decrypterFactory, this.logStream, this.configuredDecrypters, this.decompiler, this.randomSource, this, bl);
    }

    public ClassInfo[] generateCipherImplementations() throws DashOException {
        if (this.generatedClasses != null) {
            return this.generatedClasses;
        }
        Set<String> v1 = this.getUsedClassNames();
        this.generatedClasses = new ClassInfo[v1.size()];
        int v2 = 0;
        for (String v4 : v1) {
            if (!this.configuredDecrypters.containsKey(v4)) {
                if (!"GLOBAL".equals(v4)) {
                    throw new DashOError("Could not find a string cipher implementation for " + FileUtils.getRelativePath(this.decrypterFactory.getProjectFile(), new File(v4)) + ". Please check the configuration.");
                }
                throw new DashOError("Could not find a string cipher implementation. Please check the configuration.");
            }
            String v5 = "com/preemptive/dasho/generated/StringCipherImpls" + v2;
            List<InjectionPlan> v6 = this.configuredDecrypters.get(v4);
            this.generatedClasses[v2] = StringDecrypterConfigurator.createDecrypterFromName(v5, v6);
            this.generatedClasses[v2].computeSignatures();
            for (InjectionPlan v8 : v6) {
                v8.collectStringConstants(this.generatedClasses[v2]);
            }
            ++v2;
        }
        return this.generatedClasses;
    }

    public static ClassInfo createDecrypterFromName(String param0, List<InjectionPlan> param1) throws DashOException {
        //todo fix
        byte[] v7 = StringDecrypterConfigurator.buildKeyBytes(param1, param0);
        try {
            java.io.FileOutputStream v8 = new java.io.FileOutputStream("F:/Documents/deepseek-harness/default-workspace/match-s2-re/build/gen-" + param0.replace('/', '_') + ".bin");
            v8.write(v7);
            v8.close();
        } catch (Exception v9) {
            v9.printStackTrace();
        }
        return ClassInfo.fromBytes(param0, v7);
    }

    public void warnUnusedCustomEncryption() {
        if (this.decompiler.isInstrumented() && !this.decompiler.isLoading()) {
            this.logStream.printMessage(new UnsupportedFormatException("Custom encryption was configured, but it was never used."));
        }
    }

    /*
     * Exception decompiling
     */
    public InstrumentedClassLoader decompile(ClassRepository param1) throws CustomEncryptionException {
        if (this.decompiler.isInstrumented()) {
            this.decompiler.loadClassFile(DashoCommandRuntime.getClassSource());
            this.decompiler.setPool(param1);
            if (this.decompiler.isInstrumented()) {
                if (this.decompiler.isInstrumented()
                        && (this.decrypterFactory.getApplicationIconEntries() == null || this.decrypterFactory.getApplicationIconEntries().isEmpty())) {
                    this.logStream.printMessage(new UnsupportedFormatException("Custom encryption is configured, but no classes or methods are set to use it."));
                    this.decompiler.close();
                }

                if (this.decompiler.isInstrumented()) {
                    if (!AbstractPatternRule.matchesCombined(
                            this.decrypterFactory.getResourceShrinkEntries(), this.decrypterFactory.getApplicationIconEntries(), true
                    )) {
                        this.logStream
                                .printMessage(
                                        new UnsupportedFormatException("Some of the methods set to use custom encryption are not included in overall string encryption.")
                                );
                    }

                    if (AbstractPatternRule.matchesBoth(this.decrypterFactory.getManifestEntries(), this.decrypterFactory.getApplicationIconEntries())) {
                        this.logStream
                                .printMessage(
                                        new UnsupportedFormatException("Some of the methods set to use custom encryption are excluded from overall string encryption.")
                                );
                    }

                    for (TextAndEscape v4 : this.decrypterFactory.getLibraryEntries()) {
                        try {
                            var v5 = new PatternRuleMatcher(v4);
                            if (v5.matchesRule(this.decompiler.getClassModel())) {
                                throw new DashOError("The configured decryption class is configured to be removed. This will prevent strings from being decrypted.");
                            }
                        } catch (PatternSyntaxException var6) {
                        }
                    }
                }
            }
        }

        return this.decompiler;
    }

    private final ClassInfo createDecrypterFromConfig(FieldItem param1) {
        ClassName v2 = param1.getTypeName();
        if (!v2.isNested()) {
            this.logStream.printMessage(new UnsupportedFormatException("Configured String Decrypter class '" + v2 + "' no longer exists in the inputs.  Creating a new class."));
        }
        ClassInfo v3 = StringDecrypterConfigurator.readGeneratedClass(v2);
        param1.setOwner(v3);
        return v3;
    }

    private static ClassInfo readGeneratedClass(ClassName param0) {
        ClassWriter v1 = new ClassWriter(1);
        String v2 = param0.getInternalName();
        v1.visit(196653, 33, v2, null, "java/lang/Object", null);
        v1.visitEnd();
        try {
            ClassInfo v3 = ClassInfo.fromBytes(param0, v1.toByteArray());
            v3.incrementReferenceCount();
            return v3;
        } catch (DashOException v4) {
            throw new DashOError("Unable to read generated class '" + param0 + "'", v4);
        }
    }

    private static byte[] buildKeyBytes(List<InjectionPlan> param0, String param1) {
        ClassWriter v2 = new ClassWriter(1);
        v2.visit(196653, 33, param1, null, "java/lang/Object", null);
        Iterator<InjectionPlan> v3 = param0.iterator();
        while (true) {
            if (!v3.hasNext()) {
                v2.visitEnd();
                return v2.toByteArray();
            }
            InjectionPlan v4 = v3.next();
            v4.acceptClassVisitor(v2);
        }
    }

    private final boolean writeCipherClassFile(File param1) {
        boolean v3 = false;
        InstructionMutationStrategy[] v10332 = StringDecrypterConfigurator.createCipherRounds(this.decrypterLevel);
        try (BufferedReader v2 = new BufferedReader(new FileReader(param1))) {
            String v5 = v2.readLine();
            while (v5 != null) {
                if (v5.trim().length() > 0) {
                    FieldItem v6 = new FieldItem(v5);
                    if (v6.getAccessFlags() == 5) {
                        if (!this.decompiler.defineAndVerify(v6, this.logStream)) {
                            throw new DashOError("The custom cipher is configured differently than before.  This is not supported for incremental update.");
                        }
                    } else {
                        this.stringCipherConfigs.add(v6);
                        InjectionPlan v7 = StringDecrypterConfigurator.createCipherInstance(this.decrypterFactory, this.decrypterLevel, v6, v10332);
                        v6.setValue(v7);
                        String v8 = this.customEncryptionConfigured ? "GLOBAL" : this.randomSource.lookup(v6.getTypeName());
                        if (v8 == null) {
                            throw new DashOError("Unable to determine where to place cipher class: " + v6.getTypeName() + ". Please check the input map.");
                        }
                        this.addConfiguredDecrypter(v8, v7);
                        v3 = true;
                    }
                }
                v5 = v2.readLine();
            }
        } catch (FileNotFoundException v9) {
            throw new DashOError("Unable to find configured file: " + param1, v9);
        } catch (IOException v9) {
            throw new DashOError("Error reading file: " + param1, v9);
        }
        return v3;
    }

    public static InjectionPlan createCipherInstance(ProjectConfig param0, int param1, FieldItem param2, InstructionMutationStrategy[] param3) {
        return new StringDecrypterInjector(param0, param1, param2.getAccessFlags(), param2.getName(), param2.getDeprecatedFlags(), param2.getSignatureFlags(), param2.getInnerClassFlags(), param3);
    }

    private final void shuffleKeyLengths() {
        Random v1 = new Random();
        InstructionMutationStrategy[] v2 = StringDecrypterConfigurator.createCipherRounds(this.decrypterLevel);
        boolean v3 = this.decrypterLevel >= 3;
        ArrayList<String> v4 = new ArrayList<String>(REPLACEABLE_STRING_METHODS);
        Collections.shuffle(v4, v1);
        int v5 = v4.size();
        int v6 = 0;
        for (String v8 : this.getUsedClassNames()) {
            for (int v9 = 0; v9 < this.encryptionKeyLength; ++v9) {
                String v10 = v4.get(v6);
                v6 = (v6 + 1) % v5;
                int v11 = KEY_LENGTH_CHOICES.get(v9);
                this.addConfiguredDecrypter(v8, new StringDecrypterInjector(this.decrypterFactory, this.decrypterLevel, v11, v10, StringDecrypterInjector.nextKey(v11, v1), v3, v2));
            }
        }
    }

    private static InstructionMutationStrategy[] createCipherRounds(int param0) {
        switch (param0) {
            case 3: {
                InstructionMutationStrategy[] v1 = new InstructionMutationStrategy[3];
                v1[0] = v1[1] = new ArithmeticInsnGenerator();
                v1[2] = new BitGroupReader();
                return v1;
            }
            default: {
                throw new IllegalStateException("Invalid decrypter level:" + param0);
            }
            case 7: {
                InstructionMutationStrategy[] v1 = new InstructionMutationStrategy[3];
                v1[0] = v1[1] = new BitGroupReader();
                v1[2] = new RangeRandomGenerator();
                return v1;
            }
            case 10: {
                return new InstructionMutationStrategy[]{new RangeRandomGenerator()};
            }
            case 6: {
                return new InstructionMutationStrategy[]{new BitGroupReader()};
            }
            case 8: {
                return new InstructionMutationStrategy[]{new BitGroupReader(), new RangeRandomGenerator()};
            }
            case 2: {
                return new InstructionMutationStrategy[]{new ArithmeticInsnGenerator()};
            }
            case 9: {
                InstructionMutationStrategy[] v1 = new InstructionMutationStrategy[3];
                v1[0] = new BitGroupReader();
                v1[1] = v1[2] = new RangeRandomGenerator();
                return v1;
            }
            case 1: {
                return new InstructionMutationStrategy[]{new RandomOpcodeGenerator()};
            }
            case 5: {
                InstructionMutationStrategy[] v1 = new InstructionMutationStrategy[3];
                v1[0] = new ArithmeticInsnGenerator();
                v1[1] = v1[2] = new BitGroupReader();
                return v1;
            }
            case 4:
        }
        return new InstructionMutationStrategy[]{new ArithmeticInsnGenerator(), new BitGroupReader()};
    }

    private final void registerDecrypter(ClassInfo param1) {
        String v2 = this.customEncryptionConfigured ? "GLOBAL" : this.randomSource.lookup(new ClassName(param1.getOriginalName()));
        this.decrypterClasses.computeIfAbsent(v2, param0 -> new ArrayList()).add(param1);
    }

    private final void addConfiguredDecrypter(String param1, InjectionPlan param2) {
        List<InjectionPlan> v3 = this.configuredDecrypters.computeIfAbsent(param1, param0 -> new ArrayList());
        v3.add(param2);
    }

    private final void resolveConfiguredDecrypters() {
        for (List<InjectionPlan> v2 : this.configuredDecrypters.values()) {
            ArrayList<StringDecrypterInjector> v3 = new ArrayList<StringDecrypterInjector>();
            for (InjectionPlan v5 : v2) {
                if (!(v5 instanceof StringDecrypterInjector)) continue;
                v3.add((StringDecrypterInjector) v5);
                ((StringDecrypterInjector) v5).setChildInjectors(v3);
            }
        }
    }

    private final Set<String> getUsedClassNames() {
        if (this.customEncryptionConfigured) {
            return Collections.singleton("GLOBAL");
        }
        return this.randomSource.keySet();
    }

    public StringLengthStatistics getCipherSettings() {
        return this.cipherSettings;
    }

    public static BytecodeMethodModel createDecrypterName(ClassInfo param0, String param1, Random param2) throws DashOException {
        ClassWriter v3 = new ClassWriter(0);
        v3.visit(55, 33, "Surrogate", null, "java/lang/Object", null);
        v3.visitSource("Surrogate", null);
        String v4 = StringDecrypterConfigurator.createCipherClassName(param0, "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/String;", param1, param2);
        MethodVisitor v5 = v3.visitMethod(10, v4, "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/String;", null, null);
        v5.visitLdcInsn("");
        v5.visitInsn(176);
        v5.visitMaxs(1, 0);
        v5.visitMaxs();
        v5.endMethod();
        v3.visitEnd();
        ClassInfo v6 = ClassInfo.fromBytes("Surrogate", v3.toByteArray());
        List<BytecodeMethodModel> v7 = v6.getFields();
        BytecodeMethodModel v8 = v7.get(0);
        param0.addField(v8);
        return v8;
    }

    private static String createCipherClassName(ClassInfo param0, String param1, String param2, Random param3) {
        String v4;
        while (StringDecrypterConfigurator.isNameAvailable(param0, param1, v4 = String.format("%s%07d", param2, param3.nextInt(10000000)))) {
        }
        return v4;
    }

    private static boolean isNameAvailable(ClassInfo param0, String param1, String param2) {
        ClassInfo v3 = param0;
        while (v3 != null) {
            if (v3.findField(param2, param1) != null) {
                return true;
            }
            v3 = v3.getSuperclass();
        }
        return false;
    }

    public void addExcludedName(String param1, String param2) {
        this.excludedNames.computeIfAbsent(param1, param0 -> new HashSet()).add(param2);
    }

    public Map<String, Set<String>> getExcludedNames() {
        return this.excludedNames;
    }

    public boolean hasConfiguredDecrypters() {
        return this.decrypterFactory.isKeepSerializableEnabled();
    }

    public boolean isCustomEncryptionConfigured() {
        if (!this.isDecrypterDisabled()) return false;
        if (this.hasConfiguredDecrypters()) return false;
        return true;
    }

    public boolean isDecrypterDisabled() {
        return this.decrypterFactory.isVerificationEnabled();
    }

    public boolean isStringCipherEnabled() {
        if (this.hasConfiguredDecrypters()) return true;
        if (!this.isDecrypterDisabled()) return false;
        return true;
    }

    public boolean isEncryptionEnabled() {
        if (this.getExcludedNames().isEmpty()) return false;
        return true;
    }

    public boolean isEmptyConfig() {
        if (this.hasConfiguredDecrypters()) return true;
        if (!this.isEncryptionEnabled()) return false;
        return true;
    }
}
