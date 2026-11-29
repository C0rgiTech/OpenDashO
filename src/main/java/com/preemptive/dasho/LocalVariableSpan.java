package com.preemptive.dasho;

import com.preemptive.dasho.AbstractInstruction;
import com.preemptive.dasho.LabelInstruction;
import com.preemptive.dasho.MessageException;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.RegisterCountInstruction;

public abstract class LocalVariableSpan
extends AbstractInstruction
implements RegisterCountInstruction {
    @NonNull
    public final LabelInstruction variableInfo;

    public LocalVariableSpan(@NonNull Opcode param1, @NonNull LabelInstruction param2) {
        super(param1);
        this.variableInfo = param2;
    }

    @Override
    public int getOperandIndex() {
        int v1;
        block3: {
            block2: {
                block1: {
                    v1 = this.getEndOffset();
                    if (this.getSize() != 1) break block1;
                    if (v1 >= -128 && v1 <= 127) break block2;
                    break block3;
                }
                if (this.getSize() == 2 && (v1 < Short.MIN_VALUE || v1 > Short.MAX_VALUE)) {
                    throw new MessageException("Invalid instruction offset: %d. Offset must be in [-32768, 32767]", v1);
                }
            }
            return v1;
        }
        throw new MessageException("Invalid instruction offset: %d. Offset must be in [-128, 127]", v1);
    }

    public final int getEndOffset() {
        return this.variableInfo.getOffset() - this.getLocation().getKey();
    }

    @NonNull
    public LabelInstruction getVariableDescriptor() {
        return this.variableInfo;
    }
}

