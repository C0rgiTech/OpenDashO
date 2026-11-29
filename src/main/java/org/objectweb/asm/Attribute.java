package org.objectweb.asm;

import org.objectweb.asm.ByteVector;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Label;
import org.objectweb.asm.SymbolTable;

public class Attribute {
    public final String type;
    private ByteVector content;
    public Attribute nextAttribute;

    public Attribute(String param1) {
        this.type = param1;
    }

    public boolean isUnknown() {
        return false;
    }

    public Attribute read(ClassReader param1, int param2, int param3, char[] param4, int param5, Label[] param6) {
        Attribute v7 = new Attribute(this.type);
        v7.content = new ByteVector(param1.readBytes(param2, param3));
        return v7;
    }

    private final ByteVector computeContent(ClassWriter param1, byte[] param2, int param3, int param4, int param5) {
        if (this.content != null) {
            return this.content;
        }
        this.content = this.write(param1, param2, param3, param4, param5);
        return this.content;
    }

    public ByteVector write(ClassWriter param1, byte[] param2, int param3, int param4, int param5) {
        return this.content;
    }

    public final int getCount() {
        int v1 = 0;
        Attribute v2 = this;
        while (v2 != null) {
            ++v1;
            v2 = v2.nextAttribute;
        }
        return v1;
    }

    public final int getSize(SymbolTable param1) {
        return this.computeSize(param1, null, 0, -1, -1);
    }

    public final int computeSize(SymbolTable param1, byte[] param2, int param3, int param4, int param5) {
        ClassWriter v6 = param1.classWriter;
        int v7 = 0;
        Attribute v8 = this;
        while (v8 != null) {
            param1.addUtf8Constant(v8.type);
            v7 += 6 + v8.computeContent((ClassWriter)v6, (byte[])param2, (int)param3, (int)param4, (int)param5).length;
            v8 = v8.nextAttribute;
        }
        return v7;
    }

    public static int computeCommonAttributesSize(SymbolTable param0, int param1, int param2) {
        int v3 = 0;
        if ((param1 & 0x1000) != 0 && param0.getMajorVersion() < 49) {
            param0.addUtf8Constant("Synthetic");
            v3 = 6;
        }
        if (param2 != 0) {
            param0.addUtf8Constant("Signature");
            v3 += 8;
        }
        if ((param1 & 0x20000) == 0) return v3;
        param0.addUtf8Constant("Deprecated");
        return v3 += 6;
    }

    public final void putAttributes(SymbolTable param1, ByteVector param2) {
        this.putAttribute(param1, null, 0, -1, -1, param2);
    }

    public final void putAttribute(SymbolTable param1, byte[] param2, int param3, int param4, int param5, ByteVector param6) {
        ClassWriter v7 = param1.classWriter;
        Attribute v8 = this;
        while (v8 != null) {
            ByteVector v9 = v8.computeContent(v7, param2, param3, param4, param5);
            param6.putShort(param1.addUtf8Constant(v8.type)).putInt(v9.length);
            param6.putByteArray(v9.data, 0, v9.length);
            v8 = v8.nextAttribute;
        }
    }

    public static void putCommonAttributes(SymbolTable param0, int param1, int param2, ByteVector param3) {
        if ((param1 & 0x1000) != 0 && param0.getMajorVersion() < 49) {
            param3.putShort(param0.addUtf8Constant("Synthetic")).putInt(0);
        }
        if (param2 != 0) {
            param3.putShort(param0.addUtf8Constant("Signature")).putInt(2).putShort(param2);
        }
        if ((param1 & 0x20000) == 0) return;
        param3.putShort(param0.addUtf8Constant("Deprecated")).putInt(0);
    }
}

