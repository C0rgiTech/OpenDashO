package com.preemptive.dasho;

import com.preemptive.dasho.ArrayPayloadInstruction;
import com.preemptive.dasho.BoundedElement;
import com.preemptive.dasho.ByteBranchInstruction;
import com.preemptive.dasho.CallSiteArrayLookup;
import com.preemptive.dasho.DexReference;
import com.preemptive.dasho.DiagnosticLocation;
import com.preemptive.dasho.DiagnosticMessage2;
import com.preemptive.dasho.FieldInstruction;
import com.preemptive.dasho.FieldReference2;
import com.preemptive.dasho.FieldReferenceIndex;
import com.preemptive.dasho.FiveRegisterDoubleReferenceInstruction;
import com.preemptive.dasho.FiveRegisterInstruction;
import com.preemptive.dasho.HashHelper;
import com.preemptive.dasho.ImmutableList;
import com.preemptive.dasho.IndexedElement;
import com.preemptive.dasho.IndexedItem;
import com.preemptive.dasho.IndexedTypeItem;
import com.preemptive.dasho.InstructionWithReference;
import com.preemptive.dasho.InstructionWithSecondReference;
import com.preemptive.dasho.IntBranchInstruction;
import com.preemptive.dasho.InvokeDynamicInstruction;
import com.preemptive.dasho.ItemSection;
import com.preemptive.dasho.MessageException;
import com.preemptive.dasho.MethodHandleResolver;
import com.preemptive.dasho.MethodInstruction;
import com.preemptive.dasho.MethodReferenceResolver;
import com.preemptive.dasho.NamedElement;
import com.preemptive.dasho.NibbleLiteralInstruction;
import com.preemptive.dasho.NoOperandInstruction;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.OneRegisterInstruction2;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.OpcodeMetadata;
import com.preemptive.dasho.Ordering;
import com.preemptive.dasho.PackageName;
import com.preemptive.dasho.PositionedDataOutputStream;
import com.preemptive.dasho.ProtoKeyResolver;
import com.preemptive.dasho.QualifiedName;
import com.preemptive.dasho.ReferenceOffsetInstruction;
import com.preemptive.dasho.RegisterHigh16LiteralInstruction;
import com.preemptive.dasho.RegisterIndexInstruction;
import com.preemptive.dasho.RegisterRangeInstruction2;
import com.preemptive.dasho.RegisterReferenceInstruction;
import com.preemptive.dasho.RegisterShortLiteralInstruction;
import com.preemptive.dasho.RegisterShortLiteralInstruction2;
import com.preemptive.dasho.SectionSpan;
import com.preemptive.dasho.ShortBranchInstruction;
import com.preemptive.dasho.ShortLiteralInstruction;
import com.preemptive.dasho.SingleRegisterInstruction2;
import com.preemptive.dasho.StringPoolIndexer;
import com.preemptive.dasho.SwitchEntryItem;
import com.preemptive.dasho.SwitchPayloadInstruction;
import com.preemptive.dasho.ThreeRegisterInstruction2;
import com.preemptive.dasho.TwoNibbleRegisterInstruction;
import com.preemptive.dasho.TwoRegisterBranchInstruction;
import com.preemptive.dasho.TwoRegisterOffsetInstruction;
import com.preemptive.dasho.TwoRegisterReferenceInstruction;
import com.preemptive.dasho.TwoWideRegisterInstruction;
import com.preemptive.dasho.TypeInstruction;
import com.preemptive.dasho.TypeKeyRegistry;
import com.preemptive.dasho.TypeName;
import com.preemptive.dasho.TypedElement;
import java.io.IOException;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

public class BytecodeWriter {
    @NonNull
    private final OpcodeMetadata classFileContext;
    @NonNull
    private final PositionedDataOutputStream output;
    @NonNull
    private final StringPoolIndexer<?, TypeName> stringRefMapper;
    @NonNull
    private final TypeKeyRegistry<?, ?, PackageName> typeRefMapper;
    @NonNull
    private final FieldReferenceIndex<?, ?, FieldReference2, ?> fieldRefMapper;
    @NonNull
    private final MethodReferenceResolver<?, ?, ?, DiagnosticMessage2, ?> methodRefMapper;
    @NonNull
    private final ProtoKeyResolver<?, ?, QualifiedName, ?> protoRefMapper;
    @NonNull
    private final MethodHandleResolver<IndexedTypeItem, ?, ?> methodHandleMapper;
    @NonNull
    private final CallSiteArrayLookup<DiagnosticLocation, ?> callSiteMapper;
    private final Comparator<SectionSpan> itemComparator = new Comparator<SectionSpan>(){

        @Override
        public int compare(SectionSpan param1, SectionSpan param2) {
            return HashHelper.compareInts(param1.getLabelIndex(), param2.getLabelIndex());
        }
    };

    @NonNull
    public static BytecodeWriter create(@NonNull OpcodeMetadata param0, @NonNull PositionedDataOutputStream param1, @NonNull StringPoolIndexer<?, TypeName> param2, @NonNull TypeKeyRegistry<?, ?, PackageName> param3, @NonNull FieldReferenceIndex<?, ?, FieldReference2, ?> param4, @NonNull MethodReferenceResolver<?, ?, ?, DiagnosticMessage2, ?> param5, @NonNull ProtoKeyResolver<?, ?, QualifiedName, ?> param6, @NonNull MethodHandleResolver<IndexedTypeItem, ?, ?> param7, @NonNull CallSiteArrayLookup<DiagnosticLocation, ?> param8) {
        return new BytecodeWriter(param0, param1, param2, param3, param4, param5, param6, param7, param8);
    }

    public BytecodeWriter(@NonNull OpcodeMetadata param1, @NonNull PositionedDataOutputStream param2, @NonNull StringPoolIndexer<?, TypeName> param3, @NonNull TypeKeyRegistry<?, ?, PackageName> param4, @NonNull FieldReferenceIndex<?, ?, FieldReference2, ?> param5, @NonNull MethodReferenceResolver<?, ?, ?, DiagnosticMessage2, ?> param6, @NonNull ProtoKeyResolver<?, ?, QualifiedName, ?> param7, @NonNull MethodHandleResolver<IndexedTypeItem, ?, ?> param8, @NonNull CallSiteArrayLookup<DiagnosticLocation, ?> param9) {
        this.classFileContext = param1;
        this.output = param2;
        this.stringRefMapper = param3;
        this.typeRefMapper = param4;
        this.fieldRefMapper = param5;
        this.methodRefMapper = param6;
        this.protoRefMapper = param7;
        this.methodHandleMapper = param8;
        this.callSiteMapper = param9;
    }

    private final short getValidatedOpcode(Opcode param1) {
        Short v2 = this.classFileContext.indexOfOperand(param1);
        if (v2 == null) {
            throw new MessageException("Instruction %s is invalid for api %d", param1.opcodeName, this.classFileContext.minValue);
        }
        return v2;
    }

    public void writeSimpleInstruction(@NonNull ByteBranchInstruction param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(param1.getOperandIndex());
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeNoOperandInstruction(@NonNull NoOperandInstruction param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(0);
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeConditionalBranchInstruction(@NonNull NibbleLiteralInstruction param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(BytecodeWriter.combineOffset(param1.getRegisterA(), param1.getLiteral()));
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeIntInstruction(@NonNull OneRegisterInstruction2 param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(param1.getRegisterA());
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeGotoInstruction(@NonNull TwoNibbleRegisterInstruction param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(BytecodeWriter.combineOffset(param1.getRegisterA(), param1.getRegisterB()));
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeIndexedInstruction(@NonNull IndexedItem param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(param1.getVerificationErrorType());
            this.output.writeUnsignedShort(this.getOpcode(param1));
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeByteInstruction(@NonNull IntBranchInstruction param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(0);
            this.output.writeShort(param1.getOperandIndex());
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeShortInstruction(@NonNull RegisterReferenceInstruction param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(param1.getRegisterA());
            this.output.writeUnsignedShort(this.getOpcode(param1));
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeShortPairInstruction(@NonNull RegisterShortLiteralInstruction param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(param1.getRegisterA());
            this.output.writeShort(param1.getNarrowLiteral());
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeShortTripleInstruction(@NonNull RegisterHigh16LiteralInstruction param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(param1.getRegisterA());
            this.output.writeShort(param1.getNarrowLiteral());
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeCompoundInstruction(@NonNull ShortLiteralInstruction param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(param1.getRegisterA());
            this.output.writeShort(param1.getLiteral());
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeSwitchEntryInstruction(@NonNull SwitchEntryItem param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(param1.getRegisterA());
            this.output.writeShort(param1.getOperandIndex());
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeTableInstruction(@NonNull InvokeDynamicInstruction param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(param1.getRegisterA());
            this.output.write(param1.getRegisterB());
            this.output.write(param1.getLiteral());
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeLabelInstruction(@NonNull TwoRegisterReferenceInstruction param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(BytecodeWriter.combineOffset(param1.getRegisterA(), param1.getRegisterB()));
            this.output.writeUnsignedShort(this.getOpcode(param1));
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeConstantInstruction(@NonNull TwoRegisterOffsetInstruction param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(BytecodeWriter.combineOffset(param1.getRegisterA(), param1.getRegisterB()));
            this.output.writeUnsignedShort(param1.getRegisterCount());
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeFieldInstruction(@NonNull NamedElement param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(BytecodeWriter.combineOffset(param1.getRegisterA(), param1.getRegisterB()));
            this.output.writeShort(param1.getLiteral());
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeTypeInstruction(@NonNull TwoRegisterBranchInstruction param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(BytecodeWriter.combineOffset(param1.getRegisterA(), param1.getRegisterB()));
            this.output.writeShort(param1.getOperandIndex());
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeStringInstruction(@NonNull RegisterIndexInstruction param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(param1.getRegisterA());
            this.output.writeUnsignedShort(param1.getRegisterB());
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeMethodInstruction(@NonNull ThreeRegisterInstruction2 param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(param1.getRegisterA());
            this.output.write(param1.getRegisterB());
            this.output.write(param1.getRegisterC());
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeInvokeInstruction(@NonNull ShortBranchInstruction param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(0);
            this.output.writeInt(param1.getOperandIndex());
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeInterfaceMethodInstruction(@NonNull TypedElement param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(param1.getRegisterA());
            this.output.writeInt(this.getOpcode(param1));
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeMethodHandleInstruction(@NonNull RegisterShortLiteralInstruction2 param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(param1.getRegisterA());
            this.output.writeInt(param1.getLiteral());
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeConstantDynamicInstruction(@NonNull SingleRegisterInstruction2 param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(param1.getRegisterA());
            this.output.writeInt(param1.getOperandIndex());
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeTypeOperandInstruction(@NonNull TwoWideRegisterInstruction param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(0);
            this.output.writeUnsignedShort(param1.getRegisterA());
            this.output.writeUnsignedShort(param1.getRegisterB());
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeAnnotationInstruction(@NonNull FiveRegisterInstruction param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(BytecodeWriter.combineOffset(param1.getSixthOperand(), param1.getRegisterCount()));
            this.output.writeUnsignedShort(this.getOpcode(param1));
            this.output.write(BytecodeWriter.combineOffset(param1.getSecondOperand(), param1.getThirdOperand()));
            this.output.write(BytecodeWriter.combineOffset(param1.getFourthOperand(), param1.getFifthOperand()));
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeAnnotationValueInstruction(@NonNull MethodInstruction param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(BytecodeWriter.combineOffset(param1.getSixthOperand(), param1.getRegisterCount()));
            this.output.writeUnsignedShort(param1.getVerificationError());
            this.output.write(BytecodeWriter.combineOffset(param1.getSecondOperand(), param1.getThirdOperand()));
            this.output.write(BytecodeWriter.combineOffset(param1.getFourthOperand(), param1.getFifthOperand()));
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeRecordComponentInstruction(@NonNull IndexedElement param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(BytecodeWriter.combineOffset(param1.getSixthOperand(), param1.getRegisterCount()));
            this.output.writeUnsignedShort(param1.getCodeOffset());
            this.output.write(BytecodeWriter.combineOffset(param1.getSecondOperand(), param1.getThirdOperand()));
            this.output.write(BytecodeWriter.combineOffset(param1.getFourthOperand(), param1.getFifthOperand()));
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeFrameInstruction(@NonNull ReferenceOffsetInstruction param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(param1.getRegisterCount());
            this.output.writeUnsignedShort(this.getOpcode(param1));
            this.output.writeUnsignedShort(param1.getRegisterCount2());
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeLocalVariableInstruction(@NonNull RegisterRangeInstruction2 param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(param1.getRegisterCount());
            this.output.writeUnsignedShort(param1.getVerificationError());
            this.output.writeUnsignedShort(param1.getRegisterCount2());
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeTryCatchInstruction(@NonNull FieldInstruction param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(param1.getRegisterCount());
            this.output.writeUnsignedShort(param1.getCodeOffset());
            this.output.writeUnsignedShort(param1.getRegisterCount2());
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeLineNumberInstruction(@NonNull FiveRegisterDoubleReferenceInstruction param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(BytecodeWriter.combineOffset(param1.getSixthOperand(), param1.getRegisterCount()));
            this.output.writeUnsignedShort(this.getOpcode(param1));
            this.output.write(BytecodeWriter.combineOffset(param1.getSecondOperand(), param1.getThirdOperand()));
            this.output.write(BytecodeWriter.combineOffset(param1.getFourthOperand(), param1.getFifthOperand()));
            this.output.writeUnsignedShort(this.getConstantIndex(param1));
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeSourceFileInstruction(@NonNull TypeInstruction param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(param1.getRegisterCount());
            this.output.writeUnsignedShort(this.getOpcode(param1));
            this.output.writeUnsignedShort(param1.getRegisterCount2());
            this.output.writeUnsignedShort(this.getConstantIndex(param1));
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeInnerClassInstruction(@NonNull BoundedElement param1) {
        try {
            this.output.write(this.getValidatedOpcode(param1.getOpcode()));
            this.output.write(param1.getRegisterA());
            this.output.writeByteValue(param1.getWideLiteral());
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

   public void writeNestHostInstruction(@NonNull ArrayPayloadInstruction param1) {
      try {
         this.output.writeUnsignedShort(this.getValidatedOpcode(param1.getOpcode()));
         this.output.writeUnsignedShort(param1.getElementWidth());
         var v2 = param1.getArrayElements();
         this.output.writeInt(v2.size());
         switch (param1.getElementWidth()) {
            case 1:
               for (Number var11 : v2) {
                  this.output.write(var11.byteValue());
               }
               break;
            case 2:
               for (Number var10 : v2) {
                  this.output.writeShort(var10.shortValue());
               }
            case 3:
            case 5:
            case 6:
            case 7:
            default:
               break;
            case 4:
               for (Number var9 : v2) {
                  this.output.writeInt(var9.intValue());
               }
               break;
            case 8:
               for (Number v4 : v2) {
                  this.output.writeByteValue(v4.longValue());
               }
         }

         if ((this.output.getPosition() & 1) != 0) {
            this.output.write(0);
         }
      } catch (IOException var5) {
         throw new RuntimeException(var5);
      }
   }

    public void writePermissionInstruction(@NonNull SwitchPayloadInstruction param1) {
        try {
            this.output.writeByte(0);
            this.output.writeByte(this.getValidatedOpcode(param1.getOpcode()) >> 8);
            List<SectionSpan> v2 = Ordering.from(this.itemComparator).sortedCopy((List<SectionSpan>)param1.getItems());
            this.output.writeUnsignedShort(v2.size());
            for (SectionSpan v4 : v2) {
                this.output.writeInt(v4.getLabelIndex());
            }
            for (SectionSpan v4 : v2) {
                this.output.writeInt(v4.getColumnOffset());
            }
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeClassInstruction(@NonNull ItemSection param1) {
        try {
            this.output.writeByte(0);
            this.output.writeByte(this.getValidatedOpcode(param1.getOpcode()) >> 8);
            List<? extends SectionSpan> v2 = param1.getItems();
            this.output.writeUnsignedShort(v2.size());
            if (v2.size() != 0) {
                this.output.writeInt(v2.get(0).getLabelIndex());
                Iterator<? extends SectionSpan> v3 = v2.iterator();
                while (v3.hasNext()) {
                    SectionSpan v4 = v3.next();
                    this.output.writeInt(v4.getColumnOffset());
                }
                return;
            }
            this.output.writeInt(0);
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    private static int combineOffset(int param0, int param1) {
        return param1 << 4 | param0;
    }

    private final int getOpcode(InstructionWithReference param1) {
        return this.getOperandSize(param1.getReferenceType(), param1.getReference());
    }

    private final int getConstantIndex(InstructionWithSecondReference param1) {
        return this.getOperandSize(param1.getSecondReferenceIndex(), param1.getSecondReference());
    }

    private final int getOperandSize(int param1, DexReference param2) {
        switch (param1) {
            case 1: {
                return this.typeRefMapper.getTypeId((PackageName)param2);
            }
            default: {
                throw new MessageException("Unknown reference type: %d", param1);
            }
            case 4: {
                return this.protoRefMapper.indexOf((QualifiedName)param2);
            }
            case 2: {
                return this.fieldRefMapper.indexOf((FieldReference2)param2);
            }
            case 6: {
                return this.methodHandleMapper.indexOf((IndexedTypeItem)param2);
            }
            case 0: {
                return this.stringRefMapper.getStringIndex((TypeName)param2);
            }
            case 3: {
                return this.methodRefMapper.indexOf((DiagnosticMessage2)param2);
            }
            case 5: 
        }
        return this.callSiteMapper.indexOf((DiagnosticLocation)param2);
    }
}

