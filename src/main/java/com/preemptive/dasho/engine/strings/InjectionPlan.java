package com.preemptive.dasho.engine.strings;

import com.preemptive.dasho.bytecode.instructions.BytecodeInstruction;
import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.bytecode.constantpool.ConstantFactory;
import com.preemptive.dasho.bytecode.model.FieldItem;
import com.preemptive.dasho.bytecode.instructions.InstructionBlockList;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.bytecode.constantpool.MethodrefConstant;
import java.util.Random;
import org.objectweb.asm.ClassVisitor;

public abstract class InjectionPlan
implements StringEncryptor {
    public static final Random RANDOM = new Random();
    public final String name;
    public final String mode = "onsite";
    public final String ownerName;
    public final String STRING_FACTORY_DESCRIPTOR = "(Ljava/lang/String;)Ljava/lang/String;";
    private final InstructionMutationStrategy[] injections;
    private final int injectionCount;
    private BytecodeMethodModel primaryName;
    private BytecodeMethodModel secondaryName;
    private MethodrefConstant primaryMember;
    private MethodrefConstant secondaryMember;
    public boolean enabled;

    public InjectionPlan(String param1, String param2, InstructionMutationStrategy[] param3) {
        this.name = param1;
        this.ownerName = param2;
        this.injections = param3;
        this.injectionCount = param3.length;
    }

    public abstract void acceptClassVisitor(ClassVisitor var1);

    @Override
    public abstract int processStringConstants(InstructionBlockList var1, int var2, LogPrintStream var3);

    public String toString() {
        String string;
        if (this.primaryName == null) {
            string = this.name + ":" + this.ownerName;
            return string;
        }
        string = this.primaryName.getNameWithPrefix(false);
        return string;
    }

    public String getMode() {
        return this.name;
    }

    public String getName() {
        return this.ownerName;
    }

    public BytecodeMethodModel getPrimaryName() {
        return this.primaryName;
    }

    public void collectStringConstants(ClassInfo param1) {
        this.primaryName = param1.findField(this.name, this.ownerName);
        this.secondaryName = param1.findField("onsite", "(Ljava/lang/String;)Ljava/lang/String;");
        if (this.primaryName == null) {
            throw new IllegalStateException(this.name + this.ownerName + " not found");
        }
        if (this.secondaryName == null) {
            throw new IllegalStateException(this.secondaryName + "(Ljava/lang/String;)Ljava/lang/String;" + " not found");
        }
    }

    public BytecodeMethodModel createStringPool(ClassInfo param1) {
        if (this.isEnabled()) {
            throw new IllegalStateException("decrypter already inserted into " + this.primaryName.getSimpleName());
        }
        this.primaryMember = this.getMemberName(param1, this.primaryName);
        this.secondaryMember = this.getMemberName(param1, this.secondaryName);
        return this.primaryName;
    }

    public MethodrefConstant getMemberName(ClassInfo param1, BytecodeMethodModel param2) {
        if (param2 == null) {
            return null;
        }
        param1.addField(param2);
        return ConstantFactory.createMemberConstant(param2.ownerClass.getBinaryName(), param2.computeOriginalName(), param2.getDescriptorText());
    }

    public boolean isEnabled() {
        if (this.primaryMember == null) return false;
        return true;
    }

    public int getInjectionOffset(InstructionBlockList param1, int param2) {
        // NOTE(deobf): plan without a member - a plan that never had createStringPool() called on
        // it has no method to call. Emitting invokestatic against a null constant writes pool
        // index 0xFFFF and the verifier rejects the class, so emit nothing at all.
        if (this.primaryMember == null) {
            return param2;
        }
        param1.setEntry(param2++, BytecodeInstruction.create(184).withConstant(this.primaryMember));
        return param2;
    }

    public InstructionMutationStrategy getInjection() {
        InstructionMutationStrategy instructionMutationStrategy;
        if (this.injectionCount == 1) {
            instructionMutationStrategy = this.injections[0];
            return instructionMutationStrategy;
        }
        instructionMutationStrategy = this.injections[RANDOM.nextInt(this.injectionCount)];
        return instructionMutationStrategy;
    }

    public abstract FieldItem getReport();
}
