package com.preemptive.dasho;

import com.preemptive.dasho.ClassConstant2;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.CompactMap;
import com.preemptive.dasho.ConstantPool;
import com.preemptive.dasho.ConstantPoolItem;
import com.preemptive.dasho.Utf8Constant2;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public class ConstantEntry {
    public Object firstReference;
    private Object secondReference;
    private Utf8Constant2 typeReference;
    private short tag;

    public ConstantEntry(DataInput param1, ConstantPool param2) throws IOException {
        this.firstReference = ConstantEntry.readReference(param1, param2);
        this.secondReference = ConstantEntry.readReference(param1, param2);
        this.typeReference = (Utf8Constant2)ConstantEntry.readReference(param1, param2);
        this.tag = param1.readShort();
    }

    public Object getFirstReference() {
        return this.firstReference;
    }

    public Object getSecondReference() {
        return this.secondReference;
    }

    public void writeTo(DataOutput param1) throws IOException {
        if (this.firstReference instanceof ClassInfo) {
            this.firstReference = ((ClassInfo)this.firstReference).getConstantPool();
        }
        param1.writeShort(((ClassConstant2)this.firstReference).getIndex());
        if (this.secondReference != null) {
            if (this.secondReference instanceof ClassInfo) {
                this.secondReference = ((ClassInfo)this.secondReference).getConstantPool();
            }
            param1.writeShort(((ClassConstant2)this.secondReference).getIndex());
        } else {
            param1.writeShort(0);
        }
        param1.writeShort(this.typeReference == null ? 0 : this.typeReference.getIndex());
        param1.writeShort(this.tag);
    }

    public void resolve(ClassRepository param1) {
        if (this.firstReference instanceof ClassInfo) {
            return;
        }
        String v2 = ((ClassConstant2)this.firstReference).getClassName();
        if (!param1.hasClass(v2)) {
            return;
        }
        ClassInfo v3 = param1.getClassByName(v2);
        if (v3 != null) {
            this.firstReference = v3;
        }
        if (this.secondReference == null) return;
        if (this.secondReference instanceof ClassInfo) {
            return;
        }
        v2 = ((ClassConstant2)this.secondReference).getClassName();
        if (param1.hasClass(v2)) {
            v3 = param1.getClassByName(v2);
            if (v3 == null) return;
            this.secondReference = v3;
            return;
        }
    }

    public void resolveReferences(ClassRepository param1, CompactMap param2) {
        ConstantPoolItem v3;
        block2: {
            int v62;
            String v52;
            block4: {
                block3: {
                    block1: {
                        if (!(this.firstReference instanceof ClassInfo)) break block1;
                        v3 = ((ClassInfo)this.firstReference).getConstantPool();
                        if (this.typeReference == null) break block2;
                        Utf8Constant2 v4 = ((ClassConstant2)v3).getUtf8Constant();
                        v52 = v4.getValue();
                        v62 = v52.lastIndexOf("$");
                        if (v62 != -1) break block3;
                        v62 = v52.lastIndexOf("+");
                        break block3;
                    }
                    v3 = (ConstantPoolItem)this.firstReference;
                    if (this.typeReference == null) break block2;
                    Utf8Constant2 v4 = ((ClassConstant2)this.firstReference).getUtf8Constant();
                    v52 = v4.getValue();
                    v62 = v52.lastIndexOf("$");
                    if (v62 != -1) break block4;
                    v62 = v52.lastIndexOf("+");
                    break block4;
                }
                v52 = v52.substring(v62 + 1);
                this.typeReference = Utf8Constant2.intern(v52);
                break block2;
            }
            v52 = v52.substring(v62 + 1);
            this.typeReference = Utf8Constant2.intern(v52);
        }
        v3.accept(param1, param2);
        if (this.secondReference != null) {
            v3 = this.secondReference instanceof ClassInfo ? ((ClassInfo)this.secondReference).getConstantPool() : (ConstantPoolItem)this.secondReference;
            v3.accept(param1, param2);
        }
        if (this.typeReference == null) return;
        this.typeReference.accept(param1, param2);
    }

    private static ConstantPoolItem readReference(DataInput param0, ConstantPool param1) throws IOException {
        int v2 = param0.readUnsignedShort();
        if (v2 == 0) {
            return null;
        }
        ConstantPoolItem constantPoolItem = param1.getEntry(v2);
        return constantPoolItem;
    }
}

