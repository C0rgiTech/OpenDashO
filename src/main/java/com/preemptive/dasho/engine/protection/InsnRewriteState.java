package com.preemptive.dasho.engine.protection;

import com.preemptive.dasho.bytecode.asm.BytecodeEmitter;
import com.preemptive.dasho.bytecode.asm.InstrumentationGeneratorAdapter;

public abstract class InsnRewriteState
extends BytecodeEmitter {
    public InsnRewriteState(String param1, boolean param2) {
        super(param1, param2);
    }

    public final void rewriteFieldAccess(InstrumentationGeneratorAdapter param1) {
        try {
            this.applyRule(param1);
            if (!this.isRewriteEnabled()) return;
            int v2 = this.getRewriteCount();
            if (v2 != 0) {
                if (v2 != 2) return;
            }
            this.emitSuperCall();
            return;
        }
        finally {
            this.applyRule(null);
        }
    }

    public final void rewriteMethodAccess(InstrumentationGeneratorAdapter param1) {
        try {
            int v2;
            this.applyRule(param1);
            if (this.isRewriteEnabled() && ((v2 = this.getRewriteCount()) == 1 || v2 == 2)) {
                this.emitSuperCall();
            }
            return;
        }
        finally {
            this.applyRule(null);
        }
    }

    public boolean isRewriteEnabled() {
        return this.newLabelOffset().hasFeature(this.stringEncryptionClassName);
    }

    public int getRewriteCount() {
        return this.newLabelOffset().getFeatureIndex(this.stringEncryptionClassName);
    }
}
