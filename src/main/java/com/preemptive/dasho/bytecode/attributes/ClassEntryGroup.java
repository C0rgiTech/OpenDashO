package com.preemptive.dasho.bytecode.attributes;

import com.preemptive.dasho.bytecode.constantpool.ClassConstant2;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.bytecode.model.ClassReference;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.support.collections.CompactMap;
import com.preemptive.dasho.bytecode.constantpool.ConstantPool;
import com.preemptive.dasho.bytecode.constantpool.Utf8Constant2;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ClassEntryGroup
extends ClassFileAttribute {
    private List<ClassEntry> classEntries = new ArrayList<ClassEntry>();

    public ClassEntryGroup(Utf8Constant2 param1, int param2, DataInput param3, ConstantPool param4) throws IOException {
        super(param1, param2);
        int v5 = param3.readUnsignedShort();
        for (int v6 = 0; v6 < v5; ++v6) {
            this.classEntries.add(new ClassEntry(param3, param4));
        }
    }

    @Override
    public void write(DataOutput param1, ConstantPool param2) throws IOException {
        if (this.classEntries.size() == 0) {
            return;
        }
        this.attributeLength = 2 + 2 * this.classEntries.size();
        super.write(param1, param2);
        param1.writeShort(this.classEntries.size());
        Iterator<ClassEntry> v3 = this.classEntries.iterator();
        while (v3.hasNext()) {
            ClassEntry v4 = v3.next();
            v4.writeClassRef(param1);
        }
        return;
    }

    @Override
    public void resolve(ClassRepository param1) {
        for (ClassEntry v3 : this.classEntries) {
            v3.registerClass(param1);
        }
    }

    @Override
    public boolean isResolved() {
        if (!super.isResolved()) return false;
        if (this.classEntries.size() <= 0) return false;
        return true;
    }

    @Override
    public void accept(ClassRepository param1, CompactMap param2) {
        if (this.isResolved()) {
            ArrayList<ClassEntry> v3 = new ArrayList<ClassEntry>();
            Iterator<ClassEntry> v4 = this.classEntries.iterator();
            while (true) {
                if (!v4.hasNext()) {
                    this.classEntries.removeAll(v3);
                    if (this.classEntries.size() <= 0) break;
                    super.accept(param1, param2);
                    break;
                }
                ClassEntry v5 = v4.next();
                if (v5.resolveClass(param1, param2)) continue;
                v3.add(v5);
            }
        }
    }

    public List<ClassInfo> getClassInfos() {
        ArrayList<ClassInfo> v1 = new ArrayList<ClassInfo>();
        for (ClassEntry v3 : this.classEntries) {
            v1.add(v3.getClassInfo());
        }
        return v1;
    }

    private static class ClassEntry {
        private ClassReference classFile;

        public ClassEntry(DataInput param1, ConstantPool param2) throws IOException {
            int v3 = param1.readUnsignedShort();
            this.classFile = new ClassReference((ClassConstant2)param2.getEntry(v3));
        }

        public final void registerClass(ClassRepository param1) {
            ClassName v2 = this.classFile.getOwnerClass();
            if (this.classFile.getResolvedClass() != null || !param1.containsClassForType(v2)) {
                return;
            }
            this.classFile.setResolvedClass(param1.findClassByType(v2));
        }

        public final boolean resolveClass(ClassRepository param1, CompactMap param2) {
            if (this.classFile.getResolvedClass() == null && param1.containsClassForType(this.classFile.getOwnerClass())) {
                ClassInfo v3 = param1.findClassByType(this.classFile.getOwnerClass());
                if (v3 == null) {
                    return false;
                }
                this.classFile.setResolvedClass(v3);
            }
            this.classFile.getReference().accept(param1, param2);
            return true;
        }

        public final void writeClassRef(DataOutput param1) throws IOException {
            param1.writeShort(this.classFile.getReference().getIndex());
        }

        public final ClassInfo getClassInfo() {
            return this.classFile.getResolvedClass();
        }
    }
}
