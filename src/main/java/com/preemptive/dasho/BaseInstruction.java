package com.preemptive.dasho;

import com.preemptive.dasho.ByteConstantEntry;
import com.preemptive.dasho.ClassConstantEntry;
import com.preemptive.dasho.CodeAttribute;
import com.preemptive.dasho.DexBuffer2;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.DexInstructionReader;
import com.preemptive.dasho.DoubleConstantEntry;
import com.preemptive.dasho.DynamicInvokeInstruction;
import com.preemptive.dasho.FieldAttribute;
import com.preemptive.dasho.FloatConstantEntry;
import com.preemptive.dasho.FloatConstantInstruction;
import com.preemptive.dasho.Instruction;
import com.preemptive.dasho.Instruction12x;
import com.preemptive.dasho.Instruction21t;
import com.preemptive.dasho.Instruction22c;
import com.preemptive.dasho.Instruction22t;
import com.preemptive.dasho.Instruction22x;
import com.preemptive.dasho.Instruction31t;
import com.preemptive.dasho.Instruction51l;
import com.preemptive.dasho.IntConstantEntry;
import com.preemptive.dasho.IntConstantInstruction;
import com.preemptive.dasho.InvokeCustomInstruction;
import com.preemptive.dasho.InvokePolymorphicInstruction;
import com.preemptive.dasho.LocalVariableInstruction2;
import com.preemptive.dasho.LocalVariableTableAttribute2;
import com.preemptive.dasho.LongConstantEntry;
import com.preemptive.dasho.LongConstantInstruction;
import com.preemptive.dasho.LookupSwitchInstruction;
import com.preemptive.dasho.MessageException;
import com.preemptive.dasho.MethodAttribute;
import com.preemptive.dasho.MethodHandleConstantEntry;
import com.preemptive.dasho.NarrowLiteralReader;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.OpcodeFormatReader;
import com.preemptive.dasho.PackedTwoRegisterReader;
import com.preemptive.dasho.RegisterReferenceOffsetInstruction;
import com.preemptive.dasho.ShortConstantEntry;
import com.preemptive.dasho.SpreadTwoRegisterReader;
import com.preemptive.dasho.StringConstantEntry;
import com.preemptive.dasho.StringConstantInstruction;
import com.preemptive.dasho.TableSwitchInstruction;
import com.preemptive.dasho.TypeReferenceInstruction;
import com.preemptive.dasho.UnresolvedInstruction;
import javax.annotation.Nullable;

public abstract class BaseInstruction
implements Instruction {
    @NonNull
    public final DexFileReader location;
    @NonNull
    public final Opcode opcode;
    public final int offset;

    public BaseInstruction(@NonNull DexFileReader param1, @NonNull Opcode param2, int param3) {
        this.location = param1;
        this.opcode = param2;
        this.offset = param3;
    }

    @Override
    @NonNull
    public Opcode getOpcode() {
        return this.opcode;
    }

    @Override
    public int getSize() {
        return this.opcode.format.size / 2;
    }

    @NonNull
    public static Instruction withAddress(DexFileReader param0, @NonNull DexInstructionReader param1) {
        int v2 = param1.readUnsignedShort();
        if (v2 == 0) {
            v2 = param1.readLong();
        }
        Opcode v3 = param0.getSourceFile().operandCount(v2);
        BaseInstruction v4 = BaseInstruction.create(param0, v3, param1.readByte() + ((DexBuffer2)param1.constants).getBaseOffset() - param0.getTypeIds().getBaseOffset() - param0.getStringCount());
        param1.setPosition(v4.getSize() << 1);
        return v4;
    }

   private static BaseInstruction create(@NonNull DexFileReader param0, @Nullable Opcode param1, int param2) {
      if (param1 == null) {
         return new UnresolvedInstruction(param0, param2);
      } else {
         switch (param1.format) {
            case Format10t:
               return new IntConstantInstruction(param0, param1, param2);
            case Format10x:
               return new OpcodeFormatReader(param0, param1, param2);
            case Format11n:
               return new IntConstantEntry(param0, param1, param2);
            case Format11x:
               return new LongConstantInstruction(param0, param1, param2);
            case Format12x:
               return new Instruction12x(param0, param1, param2);
            case Format20bc:
               return new LocalVariableInstruction2(param0, param1, param2);
            case Format20t:
               return new FloatConstantInstruction(param0, param1, param2);
            case Format21c:
               return new MethodAttribute(param0, param1, param2);
            case Format21ih:
               return new NarrowLiteralReader(param0, param1, param2);
            case Format21lh:
               return new LongConstantEntry(param0, param1, param2);
            case Format21s:
               return new FloatConstantEntry(param0, param1, param2);
            case Format21t:
               return new Instruction21t(param0, param1, param2);
            case Format22b:
               return new SpreadTwoRegisterReader(param0, param1, param2);
            case Format22c:
               return new Instruction22c(param0, param1, param2);
            case Format22cs:
               return new ShortConstantEntry(param0, param1, param2);
            case Format22s:
               return new PackedTwoRegisterReader(param0, param1, param2);
            case Format22t:
               return new ByteConstantEntry(param0, param1, param2);
            case Format22x:
               return new Instruction22t(param0, param1, param2);
            case Format23x:
               return new MethodHandleConstantEntry(param0, param1, param2);
            case Format30t:
               return new StringConstantInstruction(param0, param1, param2);
            case Format31c:
               return new FieldAttribute(param0, param1, param2);
            case Format31i:
               return new DoubleConstantEntry(param0, param1, param2);
            case Format31t:
               return new Instruction31t(param0, param1, param2);
            case Format32x:
               return new Instruction22x(param0, param1, param2);
            case Format35c:
               return new CodeAttribute(param0, param1, param2);
            case Format35ms:
               return new InvokeCustomInstruction(param0, param1, param2);
            case Format35mi:
               return new InvokePolymorphicInstruction(param0, param1, param2);
            case Format3rc:
               return new RegisterReferenceOffsetInstruction(param0, param1, param2);
            case Format3rmi:
               return new StringConstantEntry(param0, param1, param2);
            case Format3rms:
               return new ClassConstantEntry(param0, param1, param2);
            case Format45cc:
               return new DynamicInvokeInstruction(param0, param1, param2);
            case Format4rcc:
               return new TypeReferenceInstruction(param0, param1, param2);
            case Format51l:
               return new Instruction51l(param0, param1, param2);
            case SparseSwitchPayload:
               return new LookupSwitchInstruction(param0, param2);
            case ArrayPayload:
               return new TableSwitchInstruction(param0, param2);
            case PackedSwitchPayload:
               return new LocalVariableTableAttribute2(param0, param2);
            default:
               throw new MessageException("Unexpected opcode format: %s", param1.format.toString());
         }
      }
   }
}

