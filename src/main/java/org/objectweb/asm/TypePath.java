package org.objectweb.asm;

import org.objectweb.asm.ByteVector;

public final class TypePath {
    private final byte[] pathContainer;
    private final int pathOffset;

    public TypePath(byte[] param1, int param2) {
        this.pathContainer = param1;
        this.pathOffset = param2;
    }

    public int getLength() {
        return this.pathContainer[this.pathOffset];
    }

    public int getStepKind(int param1) {
        return this.pathContainer[this.pathOffset + 2 * param1 + 1];
    }

    public int getStepArgument(int param1) {
        return this.pathContainer[this.pathOffset + 2 * param1 + 2];
    }

    public String toString() {
        int v1 = this.getLength();
        StringBuilder v2 = new StringBuilder(v1 << 1);
        int v3 = 0;
        boolean bl = true;
        block6: while (true) {
            if (!bl || (bl = false) || !true) {
                ++v3;
            }
            if (v3 >= v1) return v2.toString();
            switch (this.getStepKind(v3)) {
                case 1: {
                    v2.append('.');
                    continue block6;
                }
                case 2: {
                    v2.append('*');
                    continue block6;
                }
                default: {
                    throw new AssertionError();
                }
                case 3: {
                    v2.append(this.getStepArgument(v3)).append(';');
                    continue block6;
                }
                case 0: 
            }
            v2.append('[');
        }
    }

    public static void put(TypePath param0, ByteVector param1) {
        if (param0 == null) {
            param1.putByte(0);
        } else {
            int v2 = (param0.pathContainer[param0.pathOffset] << 1) + 1;
            param1.putByteArray(param0.pathContainer, param0.pathOffset, v2);
        }
    }
}

