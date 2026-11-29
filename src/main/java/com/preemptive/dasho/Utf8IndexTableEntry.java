package com.preemptive.dasho;

import com.preemptive.dasho.ClassConstant2;
import com.preemptive.dasho.ClassFileAttribute;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.CompactMap;
import com.preemptive.dasho.ConstantPool;
import com.preemptive.dasho.NameMapper;
import com.preemptive.dasho.Utf8Constant2;
import com.preemptive.exception.DashOException;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

public class Utf8IndexTableEntry
extends ClassFileAttribute {
    private List<ClassConstant2> readEntries = new ArrayList<ClassConstant2>();
    private List<ClassConstant2> writeEntries = new ArrayList<ClassConstant2>();
    private HashMap<ClassConstant2, ClassInfo> resolvedClasses = new HashMap();

    public Utf8IndexTableEntry(Utf8Constant2 param1, int param2, DataInput param3, ConstantPool param4) throws IOException, DashOException {
        super(param1, param2);
        int v5 = param3.readUnsignedShort();
        int v6 = 0;
        while (v6 < v5) {
            this.readEntries.add((ClassConstant2)param4.getEntry(param3.readUnsignedShort()));
            ++v6;
        }
        return;
    }

    @Override
    public void write(DataOutput param1, ConstantPool param2) throws IOException {
        super.write(param1, param2);
        param1.writeShort(this.writeEntries.size());
        for (ClassConstant2 v4 : this.writeEntries) {
            param1.writeShort(v4.getIndex());
        }
    }

    @Override
    public void accept(ClassRepository param1, CompactMap param2) {
        super.accept(param1, param2);
        for (ClassConstant2 v4 : this.writeEntries) {
            v4.accept(param1, param2);
        }
    }

    @Override
    public void resolve(ClassRepository param1) throws DashOException {
        super.resolve(param1);
        Iterator<ClassConstant2> v2 = this.readEntries.iterator();
        while (v2.hasNext()) {
            ClassConstant2 v3 = v2.next();
            ClassInfo v4 = param1.getClassByName(v3.getClassName());
            if (v4 == null) continue;
            this.resolvedClasses.put(v3, v4);
        }
        return;
    }

    @Override
    public void accept(NameMapper param1) throws DashOException {
        super.accept(param1);
        Iterator<ClassConstant2> v2 = this.resolvedClasses.keySet().iterator();
        while (v2.hasNext()) {
            ClassConstant2 v3 = v2.next();
            String v4 = this.resolvedClasses.get(v3).getRenamedName();
            if (v4 != null) {
                v3 = (ClassConstant2)new ClassConstant2(Utf8Constant2.intern(v4)).canonicalize();
            }
            this.writeEntries.add(v3);
        }
        return;
    }
}

