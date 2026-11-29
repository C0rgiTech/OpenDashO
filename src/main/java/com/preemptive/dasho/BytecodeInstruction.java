package com.preemptive.dasho;

import com.preemptive.dasho.AsmType;
import com.preemptive.dasho.BlockReference;
import com.preemptive.dasho.ByteArrayReader;
import com.preemptive.dasho.ConstantPoolItem;
import com.preemptive.dasho.InstructionBlockList;
import com.preemptive.dasho.IntList;
import com.preemptive.dasho.MethodNodeList;
import com.preemptive.dasho.OpcodeDescriptor;
import com.preemptive.dasho.StringConstant;
import com.preemptive.dasho.Utf8Constant2;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class BytecodeInstruction {
    public int opcode;
    public IntList operands;
    public int offset;
    public boolean isJumpTarget;
    private final int originalOpcode;
    public ConstantPoolItem constant;
    private Object payload;
    private int lineNumber;
    private boolean consumed;

    public BytecodeInstruction(int param1, int param2) {
        this.opcode = param1;
        this.offset = param2;
        this.originalOpcode = param2;
    }

    public static BytecodeInstruction create(int param0) {
        BytecodeInstruction v1 = new BytecodeInstruction(param0, 0);
        int v2 = OpcodeDescriptor.forOpcode((int)param0).operandCount;
        while ((v2 += -1) > 0) {
            v1.addOperandByte(0);
        }
        return v1;
    }

    public BytecodeInstruction withLocalVariable(BlockReference param1) {
        this.setLocalVariablePayload(param1);
        return this;
    }

    public BytecodeInstruction withLabel(InstructionBlockList param1) {
        this.setLabelPayload(param1);
        return this;
    }

    public BytecodeInstruction withOperandInstruction(BytecodeInstruction param1) {
        this.setInstructionPayload(param1);
        return this;
    }

    public BytecodeInstruction withOperand(int param1, int param2) {
        this.setOperand(param1, param2);
        return this;
    }

    public BytecodeInstruction withOperandByte(int param1) {
        this.setOperand(0, param1);
        return this;
    }

    public BytecodeInstruction withShortOperand(int param1) {
        this.setShortOperand(param1);
        return this;
    }

    public BytecodeInstruction withConstant(ConstantPoolItem param1) {
        this.constant = param1;
        return this;
    }

    public void setLineNumber(int param1) {
        this.lineNumber = param1;
    }

    public int getLineNumber() {
        return this.lineNumber;
    }

    public int getOriginalOpcode() {
        return this.originalOpcode;
    }

    public final int getShortOperand() {
        return this.operands.get(0) << 8 | this.operands.get(1);
    }

    public final OpcodeDescriptor getOpcodeInfo() {
        return OpcodeDescriptor.forOpcode(this.opcode);
    }

    public boolean isStoreInstruction() {
        if (this.isStoreOpcode(this.opcode)) return true;
        if (this.opcode != 196) return false;
        if (!this.isStoreOpcode(this.getFirstOperand())) return false;
        return true;
    }

    private final boolean isStoreOpcode(int param1) {
        return param1 > 53 && param1 < 79;
    }

    public boolean isLoadInstruction() {
        return this.isLoadOpcode(this.opcode) || this.opcode == 196 && this.isLoadOpcode(this.getFirstOperand());
    }

    public boolean isInvokeInstruction() {
        return this.opcode == 186 || this.opcode == 185 || this.opcode == 183 || this.opcode == 184 || this.opcode == 182;
    }

    public boolean isBranchInstruction() {
        return this.opcode == 167 || this.opcode == 200 || this.opcode == 172 || this.opcode == 173 || this.opcode == 174 || this.opcode == 175 || this.opcode == 176 || this.opcode == 177 || this.opcode == 169 || this.opcode == 191 || this.opcode == 170 || this.opcode == 171;
    }

    private final boolean isLoadOpcode(int param1) {
        if (param1 <= 20) return false;
        if (param1 >= 46) return false;
        return true;
    }

    public int getStoreKind() {
        if (this.opcode == 196) {
            return this.getOperand(1);
        }
        switch (this.opcode) {
            case 60: 
            case 64: 
            case 68: 
            case 72: 
            case 76: {
                return 1;
            }
            case 61: 
            case 65: 
            case 69: 
            case 73: 
            case 77: {
                return 2;
            }
            default: {
                return -1;
            }
            case 54: 
            case 55: 
            case 56: 
            case 57: 
            case 58: {
                return this.getFirstOperand();
            }
            case 59: 
            case 63: 
            case 67: 
            case 71: 
            case 75: {
                return 0;
            }
            case 62: 
            case 66: 
            case 70: 
            case 74: 
            case 78: 
        }
        return 3;
    }

    public int getLoadKind() {
        if (this.opcode == 196) {
            return this.getOperand(1);
        }
        switch (this.opcode) {
            case 27: 
            case 31: 
            case 35: 
            case 39: 
            case 43: {
                return 1;
            }
            case 21: 
            case 22: 
            case 23: 
            case 24: 
            case 25: {
                return this.getFirstOperand();
            }
            case 26: 
            case 30: 
            case 34: 
            case 38: 
            case 42: {
                return 0;
            }
            case 29: 
            case 33: 
            case 37: 
            case 41: 
            case 45: {
                return 3;
            }
            default: {
                return -1;
            }
            case 28: 
            case 32: 
            case 36: 
            case 40: 
            case 44: 
        }
        return 2;
    }

    public AsmType getOperandType() {
        int v1 = this.opcode;
        if (v1 == 196) {
            v1 = this.getFirstOperand();
        }
        switch (v1) {
            case 56: 
            case 67: 
            case 68: 
            case 69: 
            case 70: {
                return AsmType.FLOAT_TYPE;
            }
            case 58: 
            case 75: 
            case 76: 
            case 77: 
            case 78: {
                return AsmType.OBJECT_KIND;
            }
            case 55: 
            case 63: 
            case 64: 
            case 65: 
            case 66: {
                return AsmType.LONG_TYPE;
            }
            case 54: 
            case 59: 
            case 60: 
            case 61: 
            case 62: {
                return AsmType.INT_TYPE;
            }
            case 57: 
            case 71: 
            case 72: 
            case 73: 
            case 74: {
                return AsmType.DOUBLE_TYPE;
            }
        }
        return this.getOpcodeInfo().getOperandType();
    }

    public final boolean isSpecialOpcode() {
        return OpcodeDescriptor.forOpcode(this.opcode).isWide();
    }

    public final boolean equalsInstruction(BytecodeInstruction param1) {
        boolean v2 = false;
        if (param1.opcode != this.opcode) return v2;
        if (this.operands != null) return this.operands.equals(param1.operands);
        if (param1.operands != null) return false;
        return true;
    }

    public String getStringConstant() {
        return ((StringConstant)this.constant).getStringValue();
    }

    public void setStringConstant(String param1) {
        this.constant = new StringConstant(Utf8Constant2.intern(param1)).canonicalize();
    }

    public final void setOpcode(int param1) {
        this.opcode = param1;
        this.clearOperands();
        this.constant = null;
        this.payload = null;
    }

    public final void setOpcodeAndOperand(int param1, int param2) {
        this.setOpcode(param1);
        this.addOperandByte(param2);
    }

    public final void setOpcodeWithOperands(int param1) {
        this.opcode = param1;
        this.clearOperands();
        int v2 = OpcodeDescriptor.forOpcode((int)this.opcode).operandCount;
        while ((v2 += -1) > 0) {
            this.addOperandByte(0);
        }
    }

    public final void addOperandByte(int param1) {
        if (this.operands == null) {
            this.operands = new IntList();
        }
        this.operands.add(param1);
    }

    public final void setOperand(int param1, int param2) {
        this.operands.set(param1, param2);
    }

    public void setShortOperand(int param1) {
        this.operands.set(0, param1 >> 8 & 0xFF);
        this.operands.set(1, param1 & 0xFF);
    }

    public final int getFirstOperand() {
        return this.operands.get(0);
    }

    public final int getOperand(int param1) {
        return this.operands.get(param1);
    }

    public final void clearOperands() {
        this.operands = null;
    }

    public final int getOperandCount() {
        if (this.operands == null) {
            return 0;
        }
        int n = this.operands.size();
        return n;
    }

    public boolean isConsumed() {
        return this.consumed;
    }

    public boolean isReservedOpcode() {
        return OpcodeDescriptor.forOpcode((int)this.opcode).description;
    }

    public final int getExpectedOperandCount() {
        if (this.opcode != 170 && this.opcode != 171 && this.opcode != 196) {
            return OpcodeDescriptor.forOpcode((int)this.opcode).operandCount;
        }
        return this.getOperandCount() + 1;
    }

    public void setSwitchData(ByteArrayReader param1) {
        OpcodeDescriptor v2 = OpcodeDescriptor.forOpcode(this.opcode);
        assert (v2 != null) : "BAD BYTE CODE " + this.opcode;
        int v3 = v2.operandCount - 1;
        while (true) {
            int n = v3;
            v3 += -1;
            if (n <= 0) {
                return;
            }
            this.addOperandByte(param1.readUnsignedByte());
        }
    }

    public void remapOperands(MethodNodeList param1) {
        if (this.payload == null) {
            return;
        }
        if (!(this.payload instanceof List)) {
            this.payload = param1.insertInstruction((BytecodeInstruction)this.payload);
            return;
        }
        ArrayList<InstructionBlockList> v2 = new ArrayList<InstructionBlockList>();
        List v3 = (List)this.payload;
        Iterator v4 = v3.iterator();
        while (true) {
            if (!v4.hasNext()) {
                v2.trimToSize();
                this.payload = v2;
                return;
            }
            BytecodeInstruction v5 = (BytecodeInstruction)v4.next();
            v2.add(param1.insertInstruction(v5));
        }
    }

    public void flattenOperands() {
        if (this.payload == null) {
            return;
        }
        if (!(this.payload instanceof List)) {
            if (!(this.payload instanceof InstructionBlockList)) return;
            this.setInstructionPayload(((InstructionBlockList)this.payload).getEntry(0));
            return;
        }
        List v1 = (List)this.payload;
        ArrayList<BytecodeInstruction> v2 = new ArrayList<BytecodeInstruction>(v1.size());
        Iterator v3 = v1.iterator();
        while (true) {
            if (!v3.hasNext()) {
                v2.trimToSize();
                this.setInstructionListPayload(v2);
                return;
            }
            InstructionBlockList v4 = (InstructionBlockList)v3.next();
            v2.add(v4.getEntry(0));
        }
    }

    public Object getPayload() {
        return this.payload;
    }

    public void setLabelPayload(InstructionBlockList param1) {
        this.payload = param1;
    }

    public void setInstructionPayload(BytecodeInstruction param1) {
        this.payload = param1;
        param1.consumed = true;
    }

    public void setLocalVariablePayload(BlockReference param1) {
        this.payload = param1;
    }

    public void setInstructionListPayload(List<BytecodeInstruction> param1) {
        this.payload = param1;
        for (BytecodeInstruction v3 : param1) {
            v3.consumed = true;
        }
    }

    public void setLabelListPayload(List<InstructionBlockList> param1) {
        this.payload = param1;
    }

    public void addInstructionPayload(BytecodeInstruction param1) {
        if (this.payload == null) {
            this.payload = new ArrayList();
        }
        ((List)this.payload).add(param1);
        param1.consumed = true;
    }

    public void updateJumpOffset() {
        int v1 = ((BytecodeInstruction)this.payload).offset - this.offset;
        int v2 = this.operands.size();
        switch (v2) {
            case 2: {
                if (v1 > Short.MAX_VALUE) throw new RuntimeException("Jump out of range: " + this + " (relJump=" + v1 + ")");
                if (v1 >= Short.MIN_VALUE) {
                    this.setOperand(0, v1 >> 8 & 0xFF);
                    this.setOperand(1, v1 & 0xFF);
                    return;
                }
                throw new RuntimeException("Jump out of range: " + this + " (relJump=" + v1 + ")");
            }
            case 4: {
                this.setOperand(0, v1 >> 24 & 0xFF);
                this.setOperand(1, v1 >> 16 & 0xFF);
                this.setOperand(2, v1 >> 8 & 0xFF);
                this.setOperand(3, v1 & 0xFF);
                return;
            }
        }
        throw new AssertionError((Object)("Bad operand length: " + this + " (len=" + v2 + ")"));
    }

    public void resolveJumpTarget(List<BytecodeInstruction> param1) {
        int v2 = this.operands.size();
        assert (v2 == 2 || v2 == 4) : "Bad operand length: " + this + " (len=" + v2 + ")";
        this.setInstructionPayload(BytecodeInstruction.findByOffset(v2 == 2 ? this.getRelativeTarget() : this.getAbsoluteTarget(), param1));
    }

    public static BytecodeInstruction findByOffset(int param0, List<BytecodeInstruction> param1) {
        BytecodeInstruction v2 = param1.get(BytecodeInstruction.indexOfOffset(param0, param1));
        v2.isJumpTarget = true;
        return v2;
    }

    public static int indexOfOffset(int param0, List<BytecodeInstruction> param1) {
        int v2 = 0;
        while (true) {
            if (v2 < param1.size()) {
                if (param1.get((int)v2).offset == param0) {
                    return v2;
                }
            } else {
                throw new IllegalStateException("bytecode with offset " + param0 + " not found");
            }
            ++v2;
        }
    }

    public final String toString() {
        StringBuilder v1 = new StringBuilder().append(this.offset).append(": ").append(OpcodeDescriptor.forOpcode((int)this.opcode).characteristic);
        if (this.operands != null) {
            v1.append("\t");
            int v2 = 0;
            if (this.payload != null) {
                v1.append(" [").append(Integer.toHexString(this.payload.hashCode())).append(']');
            } else {
                while (v2 < this.operands.size()) {
                    v1.append(' ').append(this.getOperand(v2++));
                }
            }
        }
        if (this.lineNumber != 0) {
            v1.append("\t(#line ").append(this.lineNumber).append(')');
        }
        return v1.toString();
    }

    private final int getRelativeTarget() {
        int v1 = this.operands.get(0) << 8 | this.operands.get(1);
        if (v1 > Short.MAX_VALUE) {
            v1 -= 65536;
        }
        return v1 + this.offset;
    }

    private final int getAbsoluteTarget() {
        return (this.getOperand(0) << 24 | this.getOperand(1) << 16 | this.getOperand(2) << 8 | this.getOperand(3)) + this.offset;
    }
}

