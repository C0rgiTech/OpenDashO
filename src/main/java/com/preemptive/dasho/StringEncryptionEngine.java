package com.preemptive.dasho;

import com.preemptive.dasho.AbstractPatternRule;
import com.preemptive.dasho.BlockFrameBuilder;
import com.preemptive.dasho.BytecodeInstruction;
import com.preemptive.dasho.BytecodeMethodModel;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassMemberCollector;
import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.ClassReferenceTable;
import com.preemptive.dasho.ConstantFactory;
import com.preemptive.dasho.ConstantPoolItem;
import com.preemptive.dasho.DynamicConstantEntry;
import com.preemptive.dasho.InjectionPlan;
import com.preemptive.dasho.InstructionBlockList;
import com.preemptive.dasho.InstrumentedClassLoader;
import com.preemptive.dasho.InvokeDynamicEntry2;
import com.preemptive.dasho.JvmNameConstants;
import com.preemptive.dasho.LocalVariableRebuilder;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.MemberRefConstant2;
import com.preemptive.dasho.MemberRefItem;
import com.preemptive.dasho.MethodNodeList;
import com.preemptive.dasho.MethodTransformer;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.ProgramMember;
import com.preemptive.dasho.ProjectConfig;
import com.preemptive.dasho.ReferenceEntryTable;
import com.preemptive.dasho.RenameRegistry;
import com.preemptive.dasho.StringConstant;
import com.preemptive.dasho.StringDecrypterConfigurator;
import com.preemptive.dasho.StringEncryptor;
import com.preemptive.dasho.StringUtils;
import com.preemptive.dasho.TaskProgressReporter;
import com.preemptive.dasho.UnsupportedFormatException;
import com.preemptive.exception.CustomEncryptionException;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.DashOException;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.regex.Pattern;

public final class StringEncryptionEngine
implements MethodTransformer {
    private static final ClassName classReference = new ClassName("java/lang/invoke/StringConcatFactory");
    private static final Pattern stringConcatPattern = Pattern.compile("\u0001+");
    private final List<? extends AbstractPatternRule<?>> encryptedConstants;
    private final List<? extends AbstractPatternRule<?>> candidates;
    private final List<? extends AbstractPatternRule<?>> cipherNames;
    private final Map<String, List<InjectionPlan>> cipherMap;
    private final InstrumentedClassLoader stringEncryptor;
    private final LogPrintStream logStream;
    private final Random random = new Random();
    private final RenameRegistry optionContext;
    private final StringDecrypterConfigurator cipherConfig;
    private final boolean enabled;
    private final Set<BytecodeMethodModel> processedClasses = new HashSet<BytecodeMethodModel>();
    private final Set<BytecodeMethodModel> failedClasses = new HashSet<BytecodeMethodModel>();
    private boolean hasFailure = true;
    private final String failureLocation;

    public StringEncryptionEngine(@NonNull ProjectConfig param1, LogPrintStream param2, Map<String, List<InjectionPlan>> param3, InstrumentedClassLoader param4, RenameRegistry param5, StringDecrypterConfigurator param6, boolean param7) {
        if ((param3 == null || param3.isEmpty()) && !param4.isInstrumented()) {
            throw new DashOError("Cipher map is empty and no custom cipher is configured");
        }
        this.stringEncryptor = param4;
        this.logStream = param2;
        this.optionContext = param5;
        this.cipherConfig = param6;
        this.enabled = param7;
        this.encryptedConstants = param1.getResourceShrinkEntries();
        this.candidates = param1.getManifestEntries();
        this.cipherNames = param1.getApplicationIconEntries();
        this.cipherMap = param3;
        var v8 = param3.keySet().iterator();
        while (v8.hasNext()) {
            String v9 = v8.next();
            for (InjectionPlan v11 : param3.get(v9)) {
                this.processedClasses.add(v11.getPrimaryName());
            }
        }
        if (param4.isInstrumented()) {
            this.processedClasses.add(param4.getMember());
        }
        String failureVariant = param1.isMultiDexEnabled() ? param1.getBuildVariant() : null;
        this.failureLocation = failureVariant == null
                ? "a"
                : (StringUtils.isNumeric((CharSequence)failureVariant) ? "a" : failureVariant.substring(0, 1));
    }

    @Override
   public boolean apply(ClassMemberCollector param1, ClassInfo param2, BytecodeMethodModel param3, MethodNodeList param4) {
      TaskProgressReporter.startPhase(TaskProgressReporter.TaskPhase.STRING_ENCRYPTION);
      Object v5;
      if (this.shouldEncrypt(param2, param3)) {
         v5 = this.stringEncryptor;
      } else {
         v5 = this.createMetadata(param2);
         if (v5 == null) {
            throw new DashOError("Unable to find a string encryption cipher to use for: " + param2.getSimpleName());
         }
      }

      java.util.Collection<String> v6 = null;
      if (this.cipherConfig.isCustomEncryptionConfigured() || !AbstractPatternRule.matchesAnyEntry(this.encryptedConstants, this.candidates, param3)) {
         v6 = this.cipherConfig.getExcludedNames().get(param3.getDisplayName());
      }

      boolean v7 = param2.isJava11OrLater() && v6 == null;
      boolean v8 = param2.isJava9OrLater() && !v7 && v6 == null;
      boolean v9 = false;
      boolean v10 = false;

      for (InstructionBlockList v12 : param4.getBlocks()) {
         int v13 = 0;

         while (v13 < v12.size()) {
            var v14 = v12.getEntry(v13);
            int v15 = v14.opcode;
            if (v8 && this.hasFailure && v15 == 186) {
               this.isEncryptable(param3, v14);
            }

            if (v15 != 19
               || !(v14.constant instanceof StringConstant)
               || ((StringConstant)v14.constant).getStringValue().length() <= 1
               || v6 != null && !v6.contains(v14.getStringConstant())) {
               if (v7 && (v15 == 19 || v15 == 20 || v15 == 186) && v14.constant instanceof ProgramMember) {
                  var v16 = (ProgramMember)v14.constant;
                  var v17 = param2.getBootstrapMethods();

                  try {
                     this.isEncryptable(param3, v14);
                     v9 = this.processMethod(v16, param1, param2, param1.getVisitedTypes(), (StringEncryptor)v5, v17);
                  } catch (com.preemptive.exception.DashOException var19) {
                     throw new DashOError("Unable to encrypt string constant bootstrap method argument", var19);
                  }
               }

               v13++;
            } else {
               v10 = true;
               v13 = this.encryptConstant(param3.getDisplayName(), (StringEncryptor)v5, v12, v13);
            }
         }
      }

      if (v10) {
         param4.setOwner(param3);
         var var20 = new BlockFrameBuilder(param3, param4);
         var20.hasFailed();
         param3.getAttributes().setMaxStack(var20.getMaxStack());
      }

      TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.STRING_ENCRYPTION);
      return v10 || v9;
   }

    private final int encryptConstant(String param1, StringEncryptor param2, InstructionBlockList param3, int param4) {
        DashOError dashOError;
        this.cipherConfig.getCipherSettings().addName(param1, param3.getEntry(param4).getStringConstant());
        try {
            return param2.processStringConstants(param3, param4, this.logStream);
        }
        catch (CustomEncryptionException v5) {
            throw new DashOError("Unable to encrypt string: " + v5.getLocalizedMessage(), v5);
        }
    }

    private final boolean isEncryptable(BytecodeMethodModel param1, BytecodeInstruction param2) {
        ConstantPoolItem v3 = param2.constant;
        if (!(v3 instanceof InvokeDynamicEntry2)) {
            throw new DashOError("invokedynamic instruction references something other than an InvokeDynamic const pool entry in: " + param1.getName());
        }
        InvokeDynamicEntry2 v4 = (InvokeDynamicEntry2)v3;
        ReferenceEntryTable v5 = v4.getAnnotations();
        MemberRefConstant2 v6 = v5.getPool().getReference();
        if (!v6.getClassName().equals(classReference.getInternalName())) return false;
        if (!v6.getNameAndType().getKey().equals("makeConcatWithConstants")) {
            return false;
        }
        ConstantPoolItem[] v7 = v5.getEntries();
        if (!(v7[0] instanceof StringConstant)) {
            throw new DashOError("recipe passed to " + classReference.getDottedName() + "." + "makeConcatWithConstants" + "() was not a string in: " + param1.getName());
        }
        String v8 = ((StringConstant)v7[0]).getStringValue();
        if (v7.length != 1 || !stringConcatPattern.matcher(v8).matches()) {
            String v9 = String.format("Some strings could not be encrypted, see the \"Troubleshooting\" page of the User Guide for more information. First found in: %s.", param1.getName());
            this.logStream.printMessage(new UnsupportedFormatException(v9));
            this.hasFailure = false;
            return true;
        }
        return false;
    }

    private final boolean processMethod(ProgramMember param1, ClassMemberCollector param2, ClassInfo param3, Set<ProgramMember> param4, StringEncryptor param5, ClassReferenceTable param6) throws DashOException {
        if (param4.contains(param1)) {
            return false;
        }
        param4.add(param1);
        boolean v7 = false;
        ConstantPoolItem[] v8 = param1.getAnnotations().getEntries();
        int v9 = 0;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                ++v9;
            }
            if (v9 >= v8.length) {
                return v7;
            }
            ConstantPoolItem v10 = v8[v9];
            if (v10 instanceof DynamicConstantEntry) {
                this.processMethod((DynamicConstantEntry)v10, param2, param3, param4, param5, param6);
            }
            if (!(v10 instanceof StringConstant) || StringEncryptionEngine.isStringConcatCall(param1, v10)) continue;
            v7 = true;
            v8[v9] = this.createCipher(param2, param3, param5, param6, (StringConstant)v10);
        }
    }

    private final DynamicConstantEntry createCipher(ClassMemberCollector param1, ClassInfo param2, StringEncryptor param3, ClassReferenceTable param4, StringConstant param5) throws DashOException {
        BytecodeMethodModel v6 = StringDecrypterConfigurator.createDecrypterName(param2, this.failureLocation, this.random);
        this.failedClasses.add(v6);
        LocalVariableRebuilder v7 = param1.createItem(v6);
        MethodNodeList v8 = v7.getWordStack();
        InstructionBlockList v9 = (InstructionBlockList)v8.getBlocks().get(0);
        BytecodeInstruction v10 = v9.getEntries().get(0);
        v10.constant = param5;
        this.encryptConstant(null, param3, v9, 0);
        v8.setOwner(v6);
        MemberRefItem v11 = ConstantFactory.createTypedConstant(6, v6);
        ReferenceEntryTable v12 = new ReferenceEntryTable(param4, v11);
        param4.getMethodEntries().add(v12);
        v12.clearVisited();
        DynamicConstantEntry v13 = new DynamicConstantEntry();
        v13.setAnnotations(v12);
        v13.setNameAndType(ConstantFactory.createNameAndTypeConstant(this.failureLocation, JvmNameConstants.JAVA_LANG_STRING_DESCRIPTOR));
        v13.markProcessed();
        v13.canonicalize();
        return v13;
    }

    private final InjectionPlan createMetadata(ClassInfo param1) {
        String v2 = "GLOBAL";
        String v3 = this.enabled ? this.optionContext.lookup(new ClassName(param1.getOriginalName())) : null;
        if (this.enabled) {
            if (v3 == null) {
                return null;
            }
            v2 = v3;
        }
        List<InjectionPlan> v4 = this.cipherMap.get(v2);
        if (v4 != null && v4.size() != 0) {
            return v4.get(this.random.nextInt(v4.size()));
        }
        return null;
    }

    @Override
    public boolean shouldTransformMethod(BytecodeMethodModel param1) {
        if (this.cipherConfig.getExcludedNames().containsKey(param1.getDisplayName())) return true;
        if (!this.cipherConfig.hasConfiguredDecrypters()) return false;
        if (param1.isAbstract()) return false;
        if (param1.isNative()) return false;
        if (this.processedClasses.contains(param1)) return false;
        if (this.failedClasses.contains(param1)) return false;
        if (!AbstractPatternRule.matchesAnyEntry(this.encryptedConstants, this.candidates, param1)) return false;
        return true;
    }

    private final boolean shouldEncrypt(ClassInfo param1, BytecodeMethodModel param2) {
        if (this.cipherConfig.isCustomEncryptionConfigured()) return false;
        if (!this.stringEncryptor.isInstrumented()) return false;
        if (!AbstractPatternRule.matchesEntryList(this.cipherNames, param2)) return false;
        if (param1.equals(this.stringEncryptor.getClassModel())) return false;
        return true;
    }

    private static boolean isStringConcatCall(ProgramMember param0, ConstantPoolItem param1) {
        return param0.getAnnotations().getPool().getReference().getNameAndType().getKey().contains("makeConcatWithConstants") && StringEncryptionEngine.isEncryptableString(param1.getCodeRange().toString());
    }

    private static boolean isEncryptableString(String param0) {
        if (param0 == null) return false;
        if (param0.isEmpty()) {
            return false;
        }
        char[] v1 = param0.toCharArray();
        int v2 = v1.length;
        int v3 = 0;
        while (v3 < v2) {
            char v4 = v1[v3];
            if (StringEncryptionEngine.isValidRecipeChar(v4)) {
                return true;
            }
            ++v3;
        }
        return false;
    }

    private static boolean isValidRecipeChar(char param0) {
        if (param0 >= '\u0000') {
            if (param0 <= '\u001f') return true;
        }
        if (param0 != '\u007f') return false;
        return true;
    }
}

