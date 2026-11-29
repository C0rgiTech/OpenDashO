package com.preemptive.dasho.engine.strings;

import com.preemptive.dasho.bytecode.instructions.BytecodeInstruction;
import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.bytecode.constantpool.ConstantFactory;
import com.preemptive.dasho.support.collections.FakeDataGenerator;
import com.preemptive.dasho.bytecode.model.FieldItem;
import com.preemptive.dasho.support.collections.IdGenerator;
import com.preemptive.dasho.bytecode.instructions.InstructionBlockList;
import com.preemptive.dasho.bytecode.constantpool.JvmNameConstants;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.bytecode.constantpool.MethodrefConstant;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.engine.flow.RandomInstructionInjector;
import com.preemptive.exception.DashOError;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;

public class StringDecrypterInjector
extends InjectionPlan {
    private static final FakeDataGenerator SHARED_CACHE = new FakeDataGenerator();
    private final DecrypterKind decrypterKind;
    private final int keyOffset;
    private final int keyMultiplier;
    private final InstructionMutationStrategy stringCipher;
    private final boolean enabled;
    private final boolean androidSupported;
    private BytecodeMethodModel stringPool;
    private MethodrefConstant pendingVisitor;
    private List<StringDecrypterInjector> childInjectors;

    public StringDecrypterInjector(ProjectConfig param1, int param2, int param3, String param4, int param5, boolean param6, InstructionMutationStrategy[] param7) {
        this(param1, param2, param3, param4, param5, param6 ? RANDOM.nextInt(32) - 16 : 0, param6 ? (RANDOM.nextInt(16) - 8 << 1) + 1 : 1, param7);
    }

    public StringDecrypterInjector(ProjectConfig param1, int param2, int param3, String param4, int param5, int param6, int param7, InstructionMutationStrategy[] param8) {
        super(param4, DecrypterKind.fromKindAndParam(param3, param5).descriptor, param8);
        boolean v9 = param1.isKeepSerializableEnabled();
        this.decrypterKind = DecrypterKind.fromKindAndParam(param3, param5);
        this.keyOffset = param6;
        this.keyMultiplier = param7;
        this.stringCipher = this.decrypterKind.hasIntParam() ? new RandomOpcodeGenerator() : null;
        this.enabled = v9 && param1.isWatermarkEnabled();
        this.androidSupported = !v9 || param2 >= 2;
    }

    @Override
    public void acceptClassVisitor(ClassVisitor param1) {
        this.emitHelperClass(param1);
        this.emitDecrypterClass(param1);
        if (this.androidSupported) {
            this.transformClass(param1);
        }
    }

    private final void emitHelperClass(ClassVisitor param1) {
        int v5;
        MethodVisitor v2 = param1.visitMethod(9, this.name, this.ownerName, null, null);
        IdGenerator v3 = new IdGenerator(this.decrypterKind.minStack);
        ArrayList<Integer> v4 = new ArrayList<Integer>();
        for (v5 = 0; v5 < 4; ++v5) {
            v4.add(v3.nextId());
        }
        Collections.shuffle(v4, RANDOM);
        v5 = (Integer)v4.get(0);
        int v6 = (Integer)v4.get(1);
        int v7 = (Integer)v4.get(2);
        int v8 = (Integer)v4.get(3);
        Label v9 = new Label();
        Label v10 = new Label();
        if (RANDOM.nextInt(3) == 1) {
            v2.visitVarInsn(5);
            v2.visitVarInsn(89);
            v2.visitVarInsn(96);
        } else {
            v2.visitVarInsn(7);
        }
        v2.visitVarInsn(89);
        v2.visitVarInsn(4);
        if (RANDOM.nextBoolean()) {
            v2.visitVarInsn(95);
        }
        v2.visitVarInsn(96);
        v2.visitVarInsn(3);
        v2.visitVarInsn(25, this.decrypterKind.refIndex);
        if (this.keyOffset != 0) {
            v2.visitIincInsn(this.decrypterKind.objectIndex, this.keyOffset);
        }
        v2.visitMethodInsn(182, JvmNameConstants.JAVA_LANG_STRING_NAME, "toCharArray", "()[C", false);
        v2.visitVarInsn(89);
        v2.visitVarInsn(190);
        v2.visitVarInsn(54, v6);
        v2.visitVarInsn(58, v5);
        v2.visitVarInsn(54, v7);
        v2.visitVarInsn(120);
        switch (RANDOM.nextInt(4)) {
            case 2: {
                v2.visitVarInsn(4);
                v2.visitVarInsn(100);
                break;
            }
            case 1: {
                v2.visitVariable(16, -1);
                v2.visitVarInsn(96);
                break;
            }
            default: {
                v2.visitVarInsn(2);
                v2.visitVarInsn(96);
            }
        }
        v2.visitVariable(16, 32);
        v2.visitVarInsn(130);
        v2.visitVarInsn(54, v8);
        v2.visitLabel(v9);
        v2.visitVarInsn(25, v5);
        v2.visitVarInsn(21, v7);
        v2.visitVarInsn(21, v6);
        v2.visitJumpInsn(159, v10);
        v2.visitVarInsn(21, v7);
        v2.visitVarInsn(92);
        v2.visitVarInsn(52);
        v2.visitVarInsn(21, this.decrypterKind.objectIndex);
        v2.visitVarInsn(21, v8);
        v2.visitVarInsn(126);
        if (RANDOM.nextBoolean()) {
            v2.visitVarInsn(95);
        }
        v2.visitVarInsn(130);
        if (this.decrypterKind.hasIntParam()) {
            v2.visitVarInsn(21, this.decrypterKind.objectIndex);
            v2.visitVarInsn(21, this.decrypterKind.intIndex);
            v2.visitVarInsn(96);
            v2.visitVarInsn(54, this.decrypterKind.objectIndex);
        } else {
            v2.visitIincInsn(this.decrypterKind.objectIndex, this.keyMultiplier);
        }
        v2.visitIincInsn(v7, 1);
        v2.visitVarInsn(146);
        v2.visitVarInsn(85);
        v2.visitJumpInsn(167, v9);
        v2.visitLabel(v10);
        boolean v11 = RANDOM.nextBoolean();
        if (v11) {
            v2.visitVarInsn(21, v7);
            v2.visitVarInsn(95);
        }
        v2.visitVarInsn(3);
        v2.visitVarInsn(21, v6);
        v2.visitMethodInsn(184, JvmNameConstants.JAVA_LANG_STRING_NAME, "valueOf", "([CII)Ljava/lang/String;", false);
        if (this.enabled) {
            v2.visitMethodInsn(182, JvmNameConstants.JAVA_LANG_STRING_NAME, "intern", "()Ljava/lang/String;", false);
        }
        if (v11) {
            v2.visitVarInsn(95);
            v2.visitVarInsn(87);
        }
        v2.visitVarInsn(176);
        v2.visitMaxs();
        v2.visitMaxs(0, 0);
        v2.endMethod();
    }

    public void emitDecrypterClass(ClassVisitor param1) {
        MethodVisitor v2 = param1.visitMethod(9, "onsite", "(Ljava/lang/String;)Ljava/lang/String;", null, null);
        v2.visitVarInsn(6);
        v2.visitVarInsn(54, 1);
        v2.visitTypeInsn(187, "java/lang/StringBuilder");
        v2.visitVarInsn(89);
        v2.visitMethodInsn(183, "java/lang/StringBuilder", "<init>", "()V", false);
        v2.visitVarInsn(58, 2);
        v2.visitVarInsn(3);
        v2.visitVarInsn(54, 3);
        v2.visitVarInsn(25, 0);
        v2.visitMethodInsn(182, "java/lang/String", "length", "()I", false);
        v2.visitVarInsn(54, 4);
        Label v3 = new Label();
        v2.visitLabel(v3);
        Label v4 = new Label();
        v2.visitVarInsn(21, 3);
        v2.visitVarInsn(21, 4);
        v2.visitJumpInsn(162, v4);
        v2.visitVarInsn(25, 0);
        v2.visitVarInsn(21, 3);
        v2.visitMethodInsn(182, "java/lang/String", "charAt", "(I)C", false);
        v2.visitVarInsn(54, 5);
        Label v5 = new Label();
        Label v6 = new Label();
        Label v7 = new Label();
        v2.visitVarInsn(21, 5);
        v2.visitVariable(16, 97);
        v2.visitJumpInsn(161, v5);
        v2.visitVarInsn(21, 5);
        v2.visitVariable(16, 122);
        v2.visitJumpInsn(163, v5);
        v2.visitVarInsn(21, 5);
        v2.visitVariable(16, 97);
        v2.visitVarInsn(100);
        v2.visitVarInsn(21, 1);
        v2.visitVarInsn(96);
        v2.visitVariable(16, 26);
        v2.visitVarInsn(96);
        v2.visitVariable(16, 26);
        v2.visitVarInsn(112);
        v2.visitVariable(16, 97);
        v2.visitVarInsn(96);
        v2.visitVarInsn(146);
        v2.visitVarInsn(54, 5);
        v2.visitJumpInsn(167, v7);
        v2.visitLabel(v5);
        v2.visitVarInsn(21, 5);
        v2.visitVariable(16, 65);
        v2.visitJumpInsn(161, v6);
        v2.visitVarInsn(21, 5);
        v2.visitVariable(16, 90);
        v2.visitJumpInsn(163, v6);
        v2.visitVarInsn(21, 5);
        v2.visitVariable(16, 65);
        v2.visitVarInsn(100);
        v2.visitVarInsn(21, 1);
        v2.visitVarInsn(96);
        v2.visitVariable(16, 26);
        v2.visitVarInsn(96);
        v2.visitVariable(16, 26);
        v2.visitVarInsn(112);
        v2.visitVariable(16, 65);
        v2.visitVarInsn(96);
        v2.visitVarInsn(146);
        v2.visitVarInsn(54, 5);
        v2.visitJumpInsn(167, v7);
        v2.visitLabel(v6);
        v2.visitLabel(v7);
        v2.visitVarInsn(25, 2);
        v2.visitVarInsn(21, 5);
        v2.visitMethodInsn(182, "java/lang/StringBuilder", "append", "(C)Ljava/lang/StringBuilder;", false);
        v2.visitVarInsn(87);
        v2.visitIincInsn(3, 1);
        v2.visitJumpInsn(167, v3);
        v2.visitLabel(v4);
        v2.visitVarInsn(25, 2);
        v2.visitMethodInsn(182, "java/lang/StringBuilder", "toString", "()Ljava/lang/String;", false);
        v2.visitVarInsn(176);
        v2.visitMaxs(0, 0);
        v2.visitMaxs();
        v2.endMethod();
    }

    private final void transformClass(ClassVisitor param1) {
        MethodVisitor v2 = param1.visitMethod(9, this.name, "()I", null, null);
        v2.visitTypeInsn(187, "java/util/Random");
        v2.visitVarInsn(89);
        v2.visitMethodInsn(183, "java/util/Random", "<init>", "()V", false);
        v2.visitVariable(16, 75);
        v2.visitMethodInsn(182, "java/util/Random", "nextInt", "(I)I", false);
        v2.visitVarInsn(4);
        v2.visitVarInsn(96);
        v2.visitVarInsn(172);
        v2.visitMaxs(2, 0);
        v2.visitMaxs();
        v2.endMethod();
    }

    @Override
    public int processStringConstants(InstructionBlockList param1, int param2, LogPrintStream param3) {
        return this.emitDecryptCall(param1, param2, this.getInjection(), this.stringCipher, this.androidSupported);
    }

    private final int emitDecryptCall(InstructionBlockList param1, int param2, InstructionMutationStrategy param3, InstructionMutationStrategy param4, boolean param5) {
        int v6 = this.keyMultiplier;
        if (this.decrypterKind.hasIntParam()) {
            v6 = param4.generateValue();
        }
        BytecodeInstruction v7 = param1.getEntry(param2);
        String v8 = this.applyKeyTransform(v7.getStringConstant(), param3.generateValue(), v6);
        param2 = this.emitEncryptedString(param1, param2, v8, param3, param4, param5);
        return this.getInjectionOffset(param1, param2);
    }

    @Override
    public void collectStringConstants(ClassInfo param1) {
        super.collectStringConstants(param1);
        if (this.androidSupported) {
            this.stringPool = param1.findField(this.name, "()I");
            if (this.stringPool == null) {
                throw new IllegalStateException(this.name + "()I" + " not found");
            }
        }
    }

    @Override
    public BytecodeMethodModel createStringPool(ClassInfo param1) {
        BytecodeMethodModel v2 = super.createStringPool(param1);
        this.pendingVisitor = super.getMemberName(param1, this.stringPool);
        return v2;
    }

   private final int emitEncryptedString(
      InstructionBlockList param1, int param2, String param3, InstructionMutationStrategy param4, InstructionMutationStrategy param5, boolean param6
   ) {
      for (DecrypterParamType v8 : this.decrypterKind.params) {
         switch (v8) {
            case objectDescriptor:
               param2 = this.processString(param1, param2, param3, param6);
               break;
            case intDescriptor:
               param2 = this.processFieldConstant(param1, param2, param4);
               break;
            case referenceDescriptor:
               param2 = this.processFieldConstant(param1, param2, param5);
               break;
            default:
               throw new DashOError("Unsupported decrypter parameter: " + v8);
         }
      }

      return param2;
   }

    private final int processString(InstructionBlockList param1, int param2, String param3, boolean param4) {
        BytecodeInstruction v9;
        // NOTE(deobf): no pending visitor - a child injector copied from a sibling plan may never
        // have had createStringPool() called on it, so there is no method to call. Emitting
        // invokestatic with a null constant produces index 0xFFFF and the verifier rejects the
        // class, so fall back to the plain string constant in that case.
        if (!param4 || this.pendingVisitor == null) {
            this.resolveStringEntry(param1, param2++, param3);
            return param2;
        }
        param1.setEntry(param2++, BytecodeInstruction.create(184).withConstant(this.pendingVisitor));
        param2 = new RandomInstructionInjector(RANDOM).inject(param1, param2);
        boolean v5 = RANDOM.nextBoolean();
        BytecodeInstruction v6 = BytecodeInstruction.create(v5 ? 154 : 153);
        param1.setEntry(param2++, v6);
        if (v5) {
            this.resolveStringEntry(param1, param2++, param3);
        } else {
            param2 = this.countStringConstants(param1, param2);
        }
        BytecodeInstruction v7 = BytecodeInstruction.create(167);
        param1.setEntry(param2++, v7);
        if (v5) {
            int v8 = param2;
            param2 = this.countStringConstants(param1, param2);
            v9 = param1.getEntry(v8);
        } else {
            v9 = this.resolveStringEntry(param1, param2++, param3);
        }
        v6.setInstructionPayload(v9);
        BytecodeInstruction v8 = BytecodeInstruction.create(0);
        param1.setEntry(param2++, v8);
        v7.setInstructionPayload(v8);
        return param2;
    }

    private final BytecodeInstruction resolveStringEntry(InstructionBlockList param1, int param2, String param3) {
        BytecodeInstruction v4 = param1.getEntry(param2);
        v4.setStringConstant(param3);
        return v4;
    }

    private final int countStringConstants(InstructionBlockList param1, int param2) {
        String v3 = SHARED_CACHE.nextValue();
        param1.setEntry(param2, BytecodeInstruction.create(19).withConstant(ConstantFactory.createTypeConstant(v3)));
        param2 = this.copy().emitDecryptCall(param1, param2, new RandomOpcodeGenerator(), new RandomOpcodeGenerator(), false);
        return param2;
    }

    private final int processFieldConstant(InstructionBlockList param1, int param2, InstructionMutationStrategy param3) {
        return param3.writeInstructions(param1, param2);
    }

    public int getRandomSeed() {
        return this.decrypterKind.kindId;
    }

    private final String applyKeyTransform(String param1, int param2, int param3) {
        int v4 = param1.length();
        char[] v5 = param1.toCharArray();
        param2 += this.keyOffset;
        int v6 = 0;
        while (v6 < v4) {
            v5[v6] = (char)(v5[v6] ^ param2 & 0x5F);
            param2 += param3;
            ++v6;
        }
        return new String(v5);
    }

    private final StringDecrypterInjector copy() {
        if (this.childInjectors != null) {
            return this.childInjectors.get(RANDOM.nextInt(this.childInjectors.size()));
        }
        return this;
    }

    public void setChildInjectors(List<StringDecrypterInjector> param1) {
        this.childInjectors = param1;
    }

    @Override
    public FieldItem getReport() {
        return new FieldItem(this.name, this.getRandomSeed(), this.keyOffset, this.keyMultiplier, this.decrypterKind.objectIndex, this);
    }

    public static int nextKey(int param0, Random param1) {
        switch (param0) {
            case 2: {
                return 0;
            }
            case 1: {
                return 1;
            }
            case 3: {
                return param1.nextInt(2) + 1;
            }
            default: {
                throw new DashOError("Unknown decrypter descriptor ID: " + param0);
            }
            case 4:
        }
        return param1.nextInt(2);
    }

    private static enum DecrypterKind {
        category(1, DecrypterParamType.objectDescriptor, DecrypterParamType.intDescriptor),
        stackSize(2, DecrypterParamType.intDescriptor, DecrypterParamType.objectDescriptor),
        slotCount(3, DecrypterParamType.objectDescriptor, DecrypterParamType.intDescriptor, DecrypterParamType.referenceDescriptor),
        paramCount(3, DecrypterParamType.objectDescriptor, DecrypterParamType.referenceDescriptor, DecrypterParamType.intDescriptor),
        intParamIndex(4, DecrypterParamType.intDescriptor, DecrypterParamType.referenceDescriptor, DecrypterParamType.objectDescriptor),
        refType(4, DecrypterParamType.referenceDescriptor, DecrypterParamType.intDescriptor, DecrypterParamType.objectDescriptor);

        private final List<DecrypterParamType> params;
        private final String descriptor;
        private final int kindId;
        private final int refIndex;
        private final int objectIndex;
        private final int intIndex;
        private final int minStack;

        private DecrypterKind(int param3, DecrypterParamType ... param4) {
            int n;
            List<DecrypterParamType> v6;
            this.kindId = param3;
            StringBuilder v5 = new StringBuilder("(");
            int v7 = param4.length;
            int v8 = 0;
            while (true) {
                if (v8 >= v7) {
                    this.descriptor = v5.append(")").append(JvmNameConstants.JAVA_LANG_STRING_DESCRIPTOR).toString();
                    v6 = Arrays.asList(param4);
                    this.refIndex = v6.indexOf((Object)DecrypterParamType.objectDescriptor);
                    this.objectIndex = v6.indexOf((Object)DecrypterParamType.intDescriptor);
                    this.intIndex = v6.indexOf((Object)DecrypterParamType.referenceDescriptor);
                    if (this.hasIntParam()) {
                        n = 3;
                        break;
                    }
                    n = 2;
                    break;
                }
                DecrypterParamType v9 = param4[v8];
                v5.append(v9.descriptor);
                ++v8;
            }
            this.minStack = n;
            this.params = Collections.unmodifiableList(v6);
        }

        private static DecrypterKind fromKindAndParam(int param0, int param1) {
            DecrypterKind[] v2 = DecrypterKind.values();
            int v3 = v2.length;
            int v4 = 0;
            while (true) {
                if (v4 < v3) {
                    DecrypterKind v5 = v2[v4];
                    if (v5.kindId == param0 && v5.objectIndex == param1) {
                        return v5;
                    }
                } else {
                    throw new DashOError(String.format("Unknown decrypter type: %d %d", param0, param1));
                }
                ++v4;
            }
        }

        private final boolean hasIntParam() {
            return this.intIndex >= 0;
        }
    }

    public static enum DecrypterParamType {
        objectDescriptor(JvmNameConstants.JAVA_LANG_STRING_DESCRIPTOR),
        intDescriptor("I"),
        referenceDescriptor("I");

        private final String descriptor;

        private DecrypterParamType(String param3) {
            this.descriptor = param3;
        }
    }
}
