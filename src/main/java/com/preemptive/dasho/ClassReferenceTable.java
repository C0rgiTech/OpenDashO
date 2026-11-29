package com.preemptive.dasho;

import com.preemptive.dasho.ClassFileAttribute;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.CompactMap;
import com.preemptive.dasho.ConstantPool;
import com.preemptive.dasho.DashoEntity;
import com.preemptive.dasho.NameMapper;
import com.preemptive.dasho.ProgramMember;
import com.preemptive.dasho.ReferenceEntryTable;
import com.preemptive.dasho.Utf8Constant2;
import com.preemptive.exception.DashOException;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;

public final class ClassReferenceTable
extends ClassFileAttribute {
    private final ArrayList<ReferenceEntryTable> methodEntries = new ArrayList();
    private final ArrayList<ProgramMember> classEntries = new ArrayList();

    public ClassReferenceTable(Utf8Constant2 param1, int param2, DataInput param3, ConstantPool param4) throws IOException {
        super(param1, param2);
        int v5 = param3.readUnsignedShort();
        for (int v6 = 0; v6 < v5; ++v6) {
            this.methodEntries.add(new ReferenceEntryTable(this, param3, param4));
        }
        this.methodEntries.trimToSize();
        Iterator<Object> v6 = param4.getEntries().iterator();
        while (v6.hasNext()) {
            var v7 = v6.next();
            if (!(v7 instanceof ProgramMember)) continue;
            ProgramMember v8 = (ProgramMember)v7;
            this.classEntries.add(v8);
            v8.resolve(this);
        }
        return;
    }

    public ArrayList<ReferenceEntryTable> getMethodEntries() {
        return this.methodEntries;
    }

    @Override
    public void write(DataOutput param1, ConstantPool param2) throws IOException {
        this.attributeLength = this.getLength();
        super.write(param1, param2);
        int v3 = 0;
        for (ReferenceEntryTable v5 : this.methodEntries) {
            if (!v5.isVisited()) continue;
            ++v3;
        }
        param1.writeShort(v3);
        Iterator<ReferenceEntryTable> v4 = this.methodEntries.iterator();
        while (v4.hasNext()) {
            ReferenceEntryTable v5;
            v5 = v4.next();
            if (!v5.isVisited()) continue;
            v5.writeTo(param1);
        }
        return;
    }

    @Override
    public void resolve(ClassRepository param1) throws DashOException {
        this.addMethodEntry(param1, null);
    }

    public void addMethodEntry(ClassRepository param1, ClassInfo param2) throws DashOException {
        for (ReferenceEntryTable v4 : this.methodEntries) {
            v4.resolveEntry(param1, param2);
        }
    }

    @Override
    public void accept(ClassRepository param1, CompactMap param2) {
        super.accept(param1, param2);
        for (ReferenceEntryTable v4 : this.methodEntries) {
            v4.resolveEntries(param1, param2);
        }
    }

    @Override
    public void accept(NameMapper param1) throws DashOException {
        super.accept(param1);
        for (DashoEntity v3 : this.methodEntries) {
            ((ReferenceEntryTable)v3).visit(param1);
        }
        Iterator<ProgramMember> v2 = this.classEntries.iterator();
        while (v2.hasNext()) {
            ProgramMember v3;
            v3 = v2.next();
            v3.collectConstants(param1);
        }
        return;
    }

    @Override
    public int getLength() {
        int v1 = 2;
        Iterator<ReferenceEntryTable> v2 = this.methodEntries.iterator();
        while (v2.hasNext()) {
            ReferenceEntryTable v3 = v2.next();
            if (!v3.isVisited()) continue;
            v1 += v3.getSize();
        }
        return v1;
    }
}

