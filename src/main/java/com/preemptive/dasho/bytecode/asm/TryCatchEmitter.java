package com.preemptive.dasho.bytecode.asm;

import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.support.logging.LogSink;
import com.preemptive.dasho.support.logging.UnsupportedServiceHandler;
import org.objectweb.asm.Label;
import org.objectweb.asm.Type;

public class TryCatchEmitter
extends UnsupportedServiceHandler {
    private Label startLabel;
    private Label handlerLabel;
    private Label endLabel;
    private Type exceptionType;

    public TryCatchEmitter(ClassName param1, InstrumentationGeneratorAdapter param2) {
        this.applyRule(param2);
        this.startLabel = this.newLabelRef();
        this.handlerLabel = this.newLabelRef();
        this.endLabel = this.newLabelRef();
        this.visitTryCatchBlock(this.startLabel, this.handlerLabel, this.endLabel, param1.getInternalName());
        this.exceptionType = Type.getType(param1.getTypeDescriptor());
    }

    public TryCatchEmitter beginTry() {
        this.markLabel(this.startLabel);
        return this;
    }

    public void endTry() {
        this.endTryCatch(null);
    }

    public void endTryCatch(LogSink param1) {
        Label v2 = this.newLabelRef();
        this.visitJump(v2);
        this.markLabel(this.handlerLabel);
        this.throwException(this.exceptionType);
        TryCatchEmitter tryCatchEmitter = this;
        tryCatchEmitter.markLabel(tryCatchEmitter.endLabel);
        if (param1 == null) {
            this.logDashOMessage();
        } else {
            param1.runTimer();
        }
        this.popValue();
        this.markLabel(v2);
    }
}
