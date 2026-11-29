package com.preemptive.dasho;

import com.preemptive.dasho.AttributeVisitor;
import com.preemptive.dasho.ClassFileAttribute;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.CompactMap;
import com.preemptive.dasho.ConstantPool;
import com.preemptive.dasho.DiscardedByteArrayEntry;
import com.preemptive.dasho.LineNumberTableAttribute;
import com.preemptive.dasho.LocalVariableTableAttribute;
import com.preemptive.dasho.LocalVariableTableAttribute3;
import com.preemptive.dasho.MethodIdItem;
import com.preemptive.dasho.NameMapper;
import com.preemptive.dasho.StackMapTableAttribute;
import com.preemptive.dasho.Utf8Constant2;
import com.preemptive.exception.DashOException;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class CodeAttribute2
extends ClassFileAttribute {
    private int maxStack;
    private int maxLocals;
    private byte[] code;
    private final ArrayList<MethodIdItem> exceptionTable = new ArrayList();
    private final ArrayList<ClassFileAttribute> attributes = new ArrayList();

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public CodeAttribute2(Utf8Constant2 param1, int param2, DataInput param3, ConstantPool param4) throws IOException, DashOException {
        super(param1, param2);
        int v6;
        this.maxStack = param3.readUnsignedShort();
        this.maxLocals = param3.readUnsignedShort();
        this.code = new byte[param3.readInt()];
        param3.readFully(this.code);
        int v5 = param3.readUnsignedShort();
        for (v6 = 0; v6 < v5; ++v6) {
            this.exceptionTable.add(new MethodIdItem(param3, param4));
        }
        v6 = param3.readUnsignedShort();
        int v7 = 0;
        while (true) {
            if (v7 >= v6) {
                return;
            }
            try {
                ClassFileAttribute v8 = ClassFileAttribute.read(param3, param4);
                if (!(v8 instanceof DiscardedByteArrayEntry)) {
                    this.attributes.add(v8);
                }
            }
            catch (IOException v9) {
                if (!v9.getMessage().startsWith("Invalid")) {
                    throw v9;
                }
            }
            ++v7;
        }
    }

    @Override
    public boolean isResolved() {
        return true;
    }

    public void setCode(byte[] param1) {
        this.code = param1;
    }

    @Override
    public int getLength() {
        int v1 = this.code.length + 12 + (this.exceptionTable.size() << 3);
        for (ClassFileAttribute v3 : this.attributes) {
            if (!v3.isResolved()) continue;
            v1 += v3.getLength() + 6;
        }
        return v1;
    }

    public void setExceptionTable(List<MethodIdItem> param1) {
        this.exceptionTable.clear();
        this.exceptionTable.addAll(param1);
    }

    @Override
    public void write(DataOutput param1, ConstantPool param2) throws IOException {
        Iterator<ClassFileAttribute> v42;
        this.attributeLength = this.getLength();
        super.write(param1, param2);
        param1.writeShort(this.maxStack);
        param1.writeShort(this.maxLocals);
        param1.writeInt(this.code.length);
        param1.write(this.code);
        param1.writeShort(this.exceptionTable.size());
        for (MethodIdItem v4 : this.exceptionTable) {
            v4.writeTo(param1);
        }
        int v3 = 0;
        for (ClassFileAttribute v5 : this.attributes) {
            if (!v5.isResolved()) continue;
            ++v3;
        }
        param1.writeShort(v3);
        v42 = this.attributes.iterator();
        while (v42.hasNext()) {
            ClassFileAttribute v5;
            v5 = v42.next();
            if (!v5.isResolved()) continue;
            v5.write(param1, param2);
        }
        return;
    }

    @Override
    public void resolve(ClassRepository param1) throws DashOException {
        for (MethodIdItem methodIdItem : this.exceptionTable) {
            methodIdItem.resolveReference(param1);
        }
        Iterator<ClassFileAttribute> v2 = this.attributes.iterator();
        while (v2.hasNext()) {
            ClassFileAttribute classFileAttribute = v2.next();
            if (!(classFileAttribute instanceof StackMapTableAttribute)) continue;
            classFileAttribute.resolve(param1);
        }
        return;
    }

    public LineNumberTableAttribute getExceptions() {
        ClassFileAttribute v2;
        Iterator<ClassFileAttribute> v1 = this.attributes.iterator();
        do {
            if (v1.hasNext()) continue;
            return null;
        } while (!((v2 = v1.next()) instanceof LineNumberTableAttribute));
        return (LineNumberTableAttribute)v2;
    }

    public LocalVariableTableAttribute getLineNumbers() {
        for (ClassFileAttribute v2 : this.attributes) {
            if (!(v2 instanceof LocalVariableTableAttribute)) continue;
            return (LocalVariableTableAttribute)v2;
        }
        return null;
    }

    public LocalVariableTableAttribute3 getLocalVariables() {
        ClassFileAttribute v2;
        Iterator<ClassFileAttribute> v1 = this.attributes.iterator();
        do {
            if (v1.hasNext()) continue;
            return null;
        } while (!((v2 = v1.next()) instanceof LocalVariableTableAttribute3));
        return (LocalVariableTableAttribute3)v2;
    }

    @Override
    public void accept(ClassRepository param1, CompactMap param2) {
        if (this.isResolved()) {
            super.accept(param1, param2);
            for (MethodIdItem methodIdItem : this.exceptionTable) {
                methodIdItem.internReferences(param1, param2);
            }
            for (ClassFileAttribute classFileAttribute : this.attributes) {
                if (!classFileAttribute.isResolved()) continue;
                classFileAttribute.accept(param1, param2);
            }
        }
    }

    public int getMaxLocals() {
        return this.maxLocals;
    }

    public void setMaxLocals(int param1) {
        this.maxLocals = param1;
    }

    public void setMaxStack(int param1) {
        this.maxStack = param1;
    }

    public byte[] getCode() {
        return this.code;
    }

    public ArrayList<MethodIdItem> getExceptionTable() {
        return this.exceptionTable;
    }

    public List<ClassFileAttribute> getAttributes() {
        return this.attributes;
    }

    @Override
    public void accept(NameMapper param1) throws DashOException {
        super.accept(param1);
        for (ClassFileAttribute v3 : this.attributes) {
            v3.accept(param1);
        }
    }

    public void visitAttributes(AttributeVisitor param1) {
        Iterator<ClassFileAttribute> v2 = this.attributes.iterator();
        while (v2.hasNext()) {
            ClassFileAttribute v3 = v2.next();
            param1.visitAttributeChange(this, v3);
        }
        return;
    }
}

