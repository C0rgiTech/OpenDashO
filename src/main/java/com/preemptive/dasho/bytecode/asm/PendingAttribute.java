package com.preemptive.dasho.bytecode.asm;

import java.util.ArrayList;
import java.util.List;
import org.objectweb.asm.Attribute;
import org.objectweb.asm.ByteVector;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Label;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public final class PendingAttribute
extends Attribute {
    public String type;
    public List<String> pendingValues;
    public List<byte[]> labelRefs;

    public PendingAttribute(String param1, List<String> param2, List<byte[]> param3) {
        super("ModuleHashes");
        this.type = param1;
        this.pendingValues = param2;
        this.labelRefs = param3;
    }

    public PendingAttribute() {
        this(null, null, null);
    }

    @Override
    public Attribute read(ClassReader param1, int param2, int param3, char[] param4, int param5, Label[] param6) {
        String v8 = param1.readUTF8(param2, param4);
        int v7 = param2 + 2;
        int v9 = param1.readUnsignedShort(v7);
        v7 += 2;
        ArrayList<String> v10 = new ArrayList<String>(v9);
        ArrayList<byte[]> v11 = new ArrayList<byte[]>(v9);
        int v12 = 0;
        boolean bl = true;
        while (true) {
            byte[] v15 = null;
            int v14 = 0;
            int v16 = 0;
            if (!bl || (bl = false) || !true) {
                if (v16 < v14) {
                    v15[v16] = (byte)param1.readByte(v7);
                    ++v7;
                    ++v16;
                    continue;
                }
                v11.add(v15);
                ++v12;
            }
            if (v12 >= v9) {
                return new PendingAttribute(v8, v10, v11);
            }
            String v13 = param1.readModuleName(v7, param4);
            v10.add(v13);
            v14 = param1.readUnsignedShort(v7 += 2);
            v7 += 2;
            v15 = new byte[v14];
            v16 = 0;
        }
    }

    @Override
    public ByteVector write(ClassWriter param1, byte[] param2, int param3, int param4, int param5) {
        ByteVector v6 = new ByteVector();
        v6.putShort(param1.newUTF8(this.type));
        if (this.pendingValues == null) {
            v6.putShort(0);
            return v6;
        }
        int v7 = this.pendingValues.size();
        v6.putShort(v7);
        int v8 = 0;
        while (v8 < v7) {
            String v9 = this.pendingValues.get(v8);
            byte[] v10 = this.labelRefs.get(v8);
            v6.putShort(param1.newClass(v9)).putShort(v10.length).putByteArray(v10, 0, v10.length);
            ++v8;
        }
        return v6;
    }
}
