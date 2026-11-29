package com.preemptive.dasho;

import com.preemptive.dasho.InstrumentationGeneratorAdapter;
import com.preemptive.dasho.UnsupportedServiceHandler;
import org.objectweb.asm.Label;
import org.objectweb.asm.Type;

public class CounterIncrementEmitter
extends UnsupportedServiceHandler {
    private int counterLocal;
    private final int step;
    private Label bodyLabel;
    private Label branchLabel;
    private Label endLabel;

    public static CounterIncrementEmitter newWithCounter(int param0, int param1, InstrumentationGeneratorAdapter param2) {
        CounterIncrementEmitter v3 = new CounterIncrementEmitter(param2, 1);
        v3.pushInt(param1);
        int v4 = v3.newLocal(Type.INT_TYPE);
        v3.emitCompare(param0, v4, 156);
        return v3;
    }

    public static CounterIncrementEmitter newWithGivenCounter(int param0, int param1, InstrumentationGeneratorAdapter param2) {
        CounterIncrementEmitter v3 = new CounterIncrementEmitter(param2, 1);
        v3.emitCompare(param0, param1, 156);
        return v3;
    }

    private CounterIncrementEmitter(InstrumentationGeneratorAdapter param1, int param2) {
        this.applyRule(param1);
        this.bodyLabel = this.newLabelRef();
        this.branchLabel = this.newLabelRef();
        this.endLabel = this.newLabelRef();
        this.step = param2;
    }

    private final void emitCompare(int param1, int param2, int param3) {
        this.pushInt(param1);
        this.counterLocal = this.newLocal(Type.INT_TYPE);
        this.markLabel(this.bodyLabel);
        this.getLocalType(this.counterLocal, Type.INT_TYPE);
        this.getLocalType(param2, Type.INT_TYPE);
        this.visitInsn(param3, this.branchLabel);
    }

    public void emitIncrement() {
        this.markLabel(this.endLabel);
        CounterIncrementEmitter counterIncrementEmitter = this;
        counterIncrementEmitter.visitIincInsn(counterIncrementEmitter.counterLocal, this.step);
        this.visitJump(this.bodyLabel);
        this.markLabel(this.branchLabel);
    }

    public int getCounterLocal() {
        return this.counterLocal;
    }

    public Label getBranchLabel() {
        return this.branchLabel;
    }

    public Label getEndLabel() {
        return this.endLabel;
    }
}

