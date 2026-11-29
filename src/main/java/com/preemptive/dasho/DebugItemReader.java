package com.preemptive.dasho;

import com.preemptive.dasho.ArrayPayloadInstruction2;
import com.preemptive.dasho.ClassIdentity;
import com.preemptive.dasho.DebugItem2;
import com.preemptive.dasho.EpilogueBeginDebugItem;
import com.preemptive.dasho.FunctionConverter;
import com.preemptive.dasho.InstructionDebugItem;
import com.preemptive.dasho.LineNumberDebugItem;
import com.preemptive.dasho.LineNumberDebugItem3;
import com.preemptive.dasho.LocalVariableDebugItem;
import com.preemptive.dasho.MessageException;
import com.preemptive.dasho.MethodHandleEntry;
import com.preemptive.dasho.MethodSignature;
import com.preemptive.dasho.MethodTypeEntry;
import com.preemptive.dasho.NamedNode;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PrologueEndDebugItem2;
import com.preemptive.dasho.SetSourceFileDebugItem2;
import com.preemptive.dasho.SwitchElement;

public abstract class DebugItemReader
implements DebugItem2 {
    public final int itemType;
    private static final FunctionConverter<DebugItemReader, DebugItem2> itemSize = new FunctionConverter<DebugItemReader, DebugItem2>(){

        @Override
        public boolean test(@NonNull DebugItem2 param1) {
            return param1 instanceof DebugItemReader;
        }

        @Override
        @NonNull
        public DebugItemReader apply(@NonNull DebugItem2 param1) {
            return DebugItemReader.readItem(param1);
        }
    };

    public DebugItemReader(int param1) {
        this.itemType = param1;
    }

    @NonNull
    public static DebugItemReader readItem(DebugItem2 param0) {
        if (param0 instanceof DebugItemReader) {
            return (DebugItemReader)param0;
        }
        switch (param0.getDebugItemType()) {
            case 10: {
                return LineNumberDebugItem.createb11((LineNumberDebugItem3)param0);
            }
            case 6: {
                return MethodHandleEntry.createFrom((InstructionDebugItem)param0);
            }
            case 5: {
                return MethodTypeEntry.createFrom((LocalVariableDebugItem)param0);
            }
            case 9: {
                return SetSourceFileDebugItem2.creategp1((NamedNode)param0);
            }
            case 8: {
                return EpilogueBeginDebugItem.convert((ArrayPayloadInstruction2)param0);
            }
            case 7: {
                return PrologueEndDebugItem2.convert((SwitchElement)param0);
            }
            default: {
                throw new MessageException("Invalid debug item type: %d", param0.getDebugItemType());
            }
            case 3: 
        }
        return ClassIdentity.from((MethodSignature)param0);
    }

    @Override
    public int getCodeAddress() {
        return this.itemType;
    }
}

