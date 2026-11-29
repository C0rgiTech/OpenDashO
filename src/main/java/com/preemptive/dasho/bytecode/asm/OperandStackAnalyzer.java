package com.preemptive.dasho.bytecode.asm;

import org.objectweb.asm.Type;

public final class OperandStackAnalyzer {
    private int stackSize = 0;
    private int maxStackSize = 0;

    public final int getMaxStackSize() {
        return this.maxStackSize;
    }

    public final int getStackSize() {
        return this.stackSize;
    }

    public final void pushSingle() {
        this.addStackSize(1);
    }

    public final void pushDouble() {
        this.addStackSize(2);
    }

    public final void pushType(Type param1) {
        this.addStackSize(param1.BYTE_TYPE());
    }

    public final int analyzeOpcode(int param1) {
        if (param1 == 177) {
            return 0;
        }
        if (param1 != 175 && param1 != 173) {
            this.pushSingle();
            return 1;
        }
        this.pushDouble();
        return 2;
    }

    public final void popSingle() {
        this.addStackSize(-1);
    }

    public final void reset() {
        this.addStackSize(-2);
    }

    public final void popType(Type param1) {
        this.addStackSize(-param1.BYTE_TYPE());
    }

    public final void popTypes(Type[] param1) {
        int v2 = param1.length;
        int v3 = 0;
        while (v3 < v2) {
            Type v4 = param1[v3];
            this.popType(v4);
            ++v3;
        }
        return;
    }

    public final void setStackSize(int param1) {
        block2: {
            block3: {
                block1: {
                    if (param1 == 177) break block1;
                    if (param1 != 175 && param1 != 173) break block2;
                    break block3;
                }
                return;
            }
            this.reset();
            return;
        }
        this.popSingle();
    }

    private final void addStackSize(int param1) {
        this.stackSize += param1;
        assert (this.stackSize >= 0);
        this.maxStackSize = Math.max(this.maxStackSize, this.stackSize);
    }
}
