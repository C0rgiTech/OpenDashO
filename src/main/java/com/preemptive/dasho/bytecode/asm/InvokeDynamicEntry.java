package com.preemptive.dasho.bytecode.asm;

import java.util.Arrays;
import org.objectweb.asm.Handle;

public final class InvokeDynamicEntry {
    private final String name;
    private final String descriptor;
    private final Handle bootstrapMethod;
    private final Object[] bootstrapArgs;

    public InvokeDynamicEntry(String param1, String param2, Handle param3, Object ... param4) {
        this.name = param1;
        this.descriptor = param2;
        this.bootstrapMethod = param3;
        this.bootstrapArgs = param4;
    }

    public String getName() {
        return this.name;
    }

    public String getDescriptor() {
        return this.descriptor;
    }

    public Handle getBootstrapMethod() {
        return this.bootstrapMethod;
    }

    public int getBootstrapArgumentCount() {
        return this.bootstrapArgs.length;
    }

    public Object getBootstrapArgument(int param1) {
        return this.bootstrapArgs[param1];
    }

    public final Object[] getBootstrapArguments() {
        return this.bootstrapArgs;
    }

    public int getArity() {
        char v1 = this.descriptor.charAt(0);
        if (v1 == 'J') return 2;
        if (v1 != 'D') return 1;
        return 2;
    }

    public boolean equals(Object param1) {
        if (param1 == this) {
            return true;
        }
        if (!(param1 instanceof InvokeDynamicEntry)) {
            return false;
        }
        InvokeDynamicEntry v2 = (InvokeDynamicEntry)param1;
        if (!this.name.equals(v2.name)) return false;
        if (!this.descriptor.equals(v2.descriptor)) return false;
        if (!this.bootstrapMethod.equals(v2.bootstrapMethod)) return false;
        if (Arrays.equals(this.bootstrapArgs, v2.bootstrapArgs)) return true;
        return false;
    }

    public int hashCode() {
        return this.name.hashCode() ^ Integer.rotateLeft(this.descriptor.hashCode(), 8) ^ Integer.rotateLeft(this.bootstrapMethod.hashCode(), 16) ^ Integer.rotateLeft(Arrays.hashCode(this.bootstrapArgs), 24);
    }

    public String toString() {
        return InvokeDynamicEntry.formatSignature(this.name, this.descriptor, String.valueOf(this.bootstrapMethod), Arrays.toString(this.bootstrapArgs));
    }

    private static /* synthetic */ String formatSignature(String param0, String param1, String param2, String param3) {
        return param0 + " : " + param1 + " " + param2 + " " + param3;
    }
}
