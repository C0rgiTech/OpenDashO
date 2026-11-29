package com.preemptive.dasho;

import com.preemptive.dasho.AbstractIndexedList;
import com.preemptive.dasho.BaseInstruction;
import com.preemptive.dasho.BitAlignment;
import com.preemptive.dasho.DebugItem2;
import com.preemptive.dasho.DexBackedClassDef;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.DexInstructionReader;
import com.preemptive.dasho.DexTryBlock;
import com.preemptive.dasho.ImmutableList;
import com.preemptive.dasho.Instruction;
import com.preemptive.dasho.ItemCollection;
import com.preemptive.dasho.MemberEnumerator;
import com.preemptive.dasho.MessageException;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PoolCursorIterator;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;

public class CodeItem
implements ItemCollection {
    @NonNull
    public final DexFileReader codeBuffer;
    @NonNull
    public final DexBackedClassDef method;
    public final int offset;

    public CodeItem(@NonNull DexFileReader param1, @NonNull DexBackedClassDef param2, int param3) {
        this.codeBuffer = param1;
        this.method = param2;
        this.offset = param3;
    }

    @Override
    public int getRegistersSize() {
        return this.codeBuffer.getProtoIds().readUshort(this.offset);
    }

    public int getBootstrapIndex() {
        return this.codeBuffer.getProtoIds().readSmallUint(this.offset + 12);
    }

    public int getFirstInstructionOffset() {
        return this.offset + 16;
    }

    @Override
    @NonNull
    public Iterable<? extends Instruction> getInstructions() {
        int v1 = this.getBootstrapIndex();
        final int v2 = this.getFirstInstructionOffset();
        final int v3 = v2 + (v1 << 1);
        return new Iterable<Instruction>(){

            @Override
            public Iterator<Instruction> iterator() {
                return new PoolCursorIterator<Instruction>(CodeItem.this.codeBuffer.getProtoIds(), v2){

                    public Instruction readInstructionBridge(@NonNull DexInstructionReader param1) {
                        if (param1.readByte() >= v3) {
                            return (Instruction)CodeItem.this.getDebugInfo();
                        }
                        Instruction v2 = BaseInstruction.withAddress(CodeItem.this.codeBuffer, param1);
                        int v3 = param1.readByte();
                        if (v3 > v3 || v3 < 0) {
                            throw new MessageException("The last instruction in method %s is truncated", CodeItem.this.method);
                        }
                        return v2;
                    }
                };
            }
        };
    }

    public int getDescriptorIndex() {
        return this.codeBuffer.getProtoIds().readUshort(this.offset + 6);
    }

    @NonNull
    public List<? extends DexTryBlock> getSwitchEntries() {
        final int v1 = this.getDescriptorIndex();
        if (v1 > 0) {
            int v2 = this.getBootstrapIndex();
            final int v3 = BitAlignment.alignUp(this.getFirstInstructionOffset() + (v2 << 1), 4);
            final int v4 = v3 + (v1 << 3);
            return new AbstractIndexedList<DexTryBlock>(){

                @Override
                @NonNull
                public DexTryBlock getValue(int param1) {
                    return new DexTryBlock(CodeItem.this.codeBuffer, v3 + (param1 << 3), v4);
                }

                @Override
                public int size() {
                    return v1;
                }
            };
        }
        return ImmutableList.asList2();
    }

    public int getDebugInfoOffset() {
        return this.codeBuffer.getProtoIds().readInt(this.offset + 8);
    }

    @NonNull
    private final MemberEnumerator getDebugInfo() {
        int v1 = this.getDebugInfoOffset();
        if (v1 != -1 && v1 != 0) {
            if (v1 < 0) {
                System.err.println(String.format("%s: Invalid debug offset", this.method));
                return MemberEnumerator.create(this.codeBuffer, 0, this);
            }
            if (v1 + this.codeBuffer.getStringCount() >= this.codeBuffer.getTypeIds().buf.length) {
                System.err.println(String.format("%s: Invalid debug offset", this.method));
                return MemberEnumerator.create(this.codeBuffer, 0, this);
            }
            return MemberEnumerator.create(this.codeBuffer, v1, this);
        }
        return MemberEnumerator.create(this.codeBuffer, 0, this);
    }

    @Override
    @NonNull
    public Iterable<? extends DebugItem2> getSecondaryItems() {
        return this.getDebugInfo();
    }

    @NonNull
    public Iterator<String> getDebugStrings(@Nullable DexInstructionReader param1) {
        return this.getDebugInfo().iterator(param1);
    }
}

