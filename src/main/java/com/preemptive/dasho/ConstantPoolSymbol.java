package com.preemptive.dasho;

import com.preemptive.dasho.BytecodeConstants;
import com.preemptive.dasho.CodeItem;
import com.preemptive.dasho.CompactDexReader;
import com.preemptive.dasho.DexBackedClassDef;
import com.preemptive.dasho.DexBuffer2;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.DexInstructionReader;
import com.preemptive.dasho.NonNull;

public class ConstantPoolSymbol
extends CodeItem {
    public ConstantPoolSymbol(@NonNull DexFileReader param1, @NonNull DexBackedClassDef param2, int param3) {
        super(param1, param2, param3);
    }

    public int getTag() {
        int v1 = this.codeBuffer.getProtoIds().readUshort(this.offset) >> BytecodeConstants.SIZE_EIGHT & 0xF;
        if ((this.getFlagMask() & BytecodeConstants.ACC_PRIVATE) == 0) return v1;
        int v2 = 1;
        if ((this.getFlagMask() & BytecodeConstants.ACC_FINAL) != 0) {
            v2 = 3;
        }
        if ((this.getFlagMask() & BytecodeConstants.ACC_PUBLIC) != 0) {
            ++v2;
        }
        return v1 += this.codeBuffer.getProtoIds().readUshort(this.offset - 2 * v2);
    }

    @Override
    public int getRegistersSize() {
        int v1 = this.codeBuffer.getProtoIds().readUshort(this.offset) >> BytecodeConstants.SIZE_TWELVE & 0xF;
        v1 += this.getTag();
        if ((this.getFlagMask() & BytecodeConstants.ACC_PUBLIC) != 0) {
            int v2 = 1;
            if ((this.getFlagMask() & BytecodeConstants.ACC_FINAL) > 0) {
                v2 = 3;
            }
            v1 += this.codeBuffer.getProtoIds().readUshort(this.offset - 2 * v2);
        }
        return v1;
    }

    @Override
    public int getBootstrapIndex() {
        int v1 = this.codeBuffer.getProtoIds().readUshort(this.offset + BytecodeConstants.OPCODE_BASE) >> BytecodeConstants.OPCODE_STEP;
        if ((this.getFlagMask() & BytecodeConstants.ACC_FINAL) != 0) {
            v1 += this.codeBuffer.getProtoIds().readUshort(this.offset - 2);
            v1 += this.codeBuffer.getProtoIds().readUshort(this.offset - 4) << 16;
        }
        return v1;
    }

    @Override
    public int getFirstInstructionOffset() {
        return this.offset + 4;
    }

    private final int getFlagMask() {
        return this.codeBuffer.getProtoIds().readUshort(this.offset + BytecodeConstants.OPCODE_BASE) & BytecodeConstants.CHAR_MASK;
    }

    @Override
    public int getDescriptorIndex() {
        int v1 = this.codeBuffer.getProtoIds().readUshort(this.offset) >> BytecodeConstants.SIZE_ZERO & 0xF;
        if ((this.getFlagMask() & BytecodeConstants.ACC_STATIC) != 0) {
            int v2 = Integer.bitCount(this.getFlagMask());
            if ((this.getFlagMask() & BytecodeConstants.ACC_FINAL) != 0) {
                ++v2;
            }
            v1 += this.codeBuffer.getProtoIds().readUshort(this.offset - 2 * v2);
        }
        return v1;
    }

    @Override
    public int getDebugInfoOffset() {
        CompactDexReader v1 = (CompactDexReader)this.codeBuffer;
        int v2 = this.method.typeIndex / 16 << 2;
        int v3 = this.method.typeIndex % 16;
        int v4 = v1.getTypeCount();
        int v5 = v4 + v1.getProtoCount();
        int v6 = v1.getProtoIds().readSmallUint(v5 + v2);
        DexInstructionReader<? extends DexBuffer2> v7 = v1.getProtoIds().sliceAt(v4 + v6);
        int v8 = v7.readStringIndex() << 8;
        if (((v8 += v7.readStringIndex()) & 1 << v3) == 0) {
            return 0;
        }
        int v9 = Integer.bitCount(v8 & 65535 >> 16 - v3);
        int v10 = v1.getFieldCount();
        for (int v11 = 0; v11 < v9; ++v11) {
            v10 += v7.readVarLong();
        }
        return v10 += v7.readVarLong();
    }
}

