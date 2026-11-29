package com.preemptive.dasho.bytecode.attributes;

import com.preemptive.dasho.bytecode.instructions.BytecodeInstruction;
import com.preemptive.dasho.bytecode.instructions.CodeBlock;
import com.preemptive.dasho.bytecode.instructions.InstructionBlockList;
import com.preemptive.dasho.bytecode.instructions.InstructionLocation;
import com.preemptive.dasho.bytecode.instructions.MethodNodeList;
import java.util.ArrayList;
import java.util.List;

public final class MethodDebugInfo {
    private final ExceptionTableEntry lineNumberTable;
    private final int startPc;
    private final int endPc;
    private final int lineNumber;
    private CodeBlock localVariables;

    public MethodDebugInfo(InstructionLocation param1, List<BytecodeInstruction> param2) {
        this.lineNumberTable = param1;
        this.startPc = param2.indexOf(param1.getStartInstruction());
        this.endPc = param2.indexOf(param1.getEndInstruction());
        this.lineNumber = param2.indexOf(param1.getOriginInstruction());
    }

    public MethodDebugInfo(ExceptionTableEntry param1, List<BytecodeInstruction> param2, int param3) {
        this.lineNumberTable = param1;
        this.startPc = BytecodeInstruction.indexOfOffset(param1.getClassIndex(), param2);
        int v4 = param1.getProtoIndex();
        this.endPc = v4 == param3 ? param2.size() : BytecodeInstruction.indexOfOffset(v4, param2);
        this.lineNumber = BytecodeInstruction.indexOfOffset(param1.getNameIndex(), param2);
    }

    public final ExceptionTableEntry getLineNumbers() {
        return this.lineNumberTable;
    }

    public final int getStartPc() {
        return this.lineNumberTable.getClassIndex();
    }

    public final int getEndPc() {
        return this.lineNumberTable.getProtoIndex();
    }

    public final String getSourceFile() {
        return this.lineNumberTable.getName();
    }

    public final int getFirstLine() {
        return this.startPc;
    }

    public final int getLastLine() {
        return this.endPc;
    }

    public final void collectLocalVariables(MethodNodeList param1, ArrayList<BytecodeInstruction> param2) {
        this.localVariables = param1.insertInstruction(param2.get(this.lineNumber));
        this.localVariables.addProtectedRange(this);
        assert (this.localVariables != null);
    }

    public final void collectScopes(MethodNodeList param1, List<InstructionBlockList> param2) {
        int v7;
        InstructionBlockList v6;
        List v3 = param1.getBlocks();
        int v4 = ((InstructionBlockList)v3.get((int)0)).getFirstInstruction().offset;
        InstructionBlockList v5 = (InstructionBlockList)v3.get(v3.size() - 1);
        if (v5 == (v6 = param2.get(param2.size() - 1))) {
            BytecodeInstruction v8 = v6.getLastInstruction();
            v7 = v8.offset;
            if (v8.opcode == 171 || v8.opcode == 170) {
                while ((v7 + 1) % 4 != 0) {
                    ++v7;
                }
            }
            v7 += v8.getExpectedOperandCount();
        } else {
            v7 = param2.get((int)(param2.indexOf((Object)v5) + 1)).getFirstInstruction().offset;
        }
        this.lineNumberTable.setPosition(v4, v7, this.localVariables.getFirstInstruction().offset);
    }

    public final boolean containsOffset(int param1, int param2) {
        if (this.startPc < param1) return false;
        if (this.endPc > param2) {
            return false;
        }
        if (this.startPc == param1) {
            if (this.endPc >= param2) return false;
            return true;
        }
        if (this.endPc != param2) return true;
        if (this.startPc <= param1) return false;
        return true;
    }
}
