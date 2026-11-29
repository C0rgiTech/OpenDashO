package org.objectweb.asm;

import org.objectweb.asm.Type;

public abstract class Symbol {
    public final int index;
    public final int tag;
    public final String owner;
    public final String name;
    public final String descriptor;
    public final long data;
    public int cachedArgumentsAndReturnSizes;

    public Symbol(int param1, int param2, String param3, String param4, String param5, long param6) {
        this.index = param1;
        this.tag = param2;
        this.owner = param3;
        this.name = param4;
        this.descriptor = param5;
        this.data = param6;
    }

    public final int getArgumentsAndReturnSizes() {
        if (this.cachedArgumentsAndReturnSizes != 0) {
            return this.cachedArgumentsAndReturnSizes;
        }
        this.cachedArgumentsAndReturnSizes = Type.getArgumentsAndReturnSizes(this.descriptor);
        return this.cachedArgumentsAndReturnSizes;
    }
}

