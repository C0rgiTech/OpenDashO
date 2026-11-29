package com.preemptive.dasho;

import com.preemptive.dasho.ClassConstant2;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.ClassReferenceTable;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.CompactMap;
import com.preemptive.dasho.ConstantPool;
import com.preemptive.dasho.ConstantPoolItem;
import com.preemptive.dasho.DashoEntity;
import com.preemptive.dasho.MemberRefItem;
import com.preemptive.dasho.MethodTypeConstant;
import com.preemptive.dasho.NameMapper;
import com.preemptive.dasho.TypeDescriptorScanner;
import com.preemptive.dasho.Utf8Constant2;
import com.preemptive.exception.DashOException;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;

public class ReferenceEntryTable
implements DashoEntity {
    private final MemberRefItem pool;
    private final ConstantPoolItem[] entries;
    private final ClassReferenceTable container;
    private boolean visited = false;

    public ReferenceEntryTable(ClassReferenceTable param1, MemberRefItem param2) {
        this.container = param1;
        this.entries = new ConstantPoolItem[0];
        this.pool = param2;
    }

    public ReferenceEntryTable(ClassReferenceTable param1, DataInput param2, ConstantPool param3) throws IOException {
        this.container = param1;
        this.pool = (MemberRefItem)ReferenceEntryTable.readFrom(param2, param3);
        int v4 = param2.readUnsignedShort();
        this.entries = new ConstantPoolItem[v4];
        int v5 = 0;
        while (v5 < v4) {
            this.entries[v5] = ReferenceEntryTable.readFrom(param2, param3);
            ++v5;
        }
    }

    public MemberRefItem getPool() {
        return this.pool;
    }

    public ConstantPoolItem[] getEntries() {
        return this.entries;
    }

    public int getSize() {
        return 4 + (this.entries.length << 1);
    }

    public void writeTo(DataOutput param1) throws IOException {
        param1.writeShort(this.pool.getIndex());
        param1.writeShort(this.entries.length);
        for (ConstantPoolItem v5 : this.entries) {
            param1.writeShort(v5.getIndex());
        }
    }

    public void resolveEntry(ClassRepository param1, ClassInfo param2) {
        this.pool.resolve(param1, param2);
        ConstantPoolItem[] v3 = this.entries;
        int v4 = v3.length;
        int v5 = 0;
        while (true) {
            if (v5 < v4) {
                ConstantPoolItem v6 = v3[v5];
                if (v6 instanceof MemberRefItem) {
                    ((MemberRefItem)v6).resolve(param1, param2);
                }
            } else {
                return;
            }
            ++v5;
        }
    }

    public void resolveEntries(ClassRepository param1, CompactMap param2) {
        if (!this.visited) {
            return;
        }
        this.pool.accept(param1, param2);
        ConstantPoolItem[] v3 = this.entries;
        int v4 = v3.length;
        int v5 = 0;
        while (v5 < v4) {
            ConstantPoolItem v6 = v3[v5];
            v6.accept(param1, param2);
            ++v5;
        }
        return;
    }

    public int computeSize() {
        ArrayList<ReferenceEntryTable> v1 = this.container.getMethodEntries();
        int v2 = 0;
        Iterator<ReferenceEntryTable> v3 = v1.iterator();
        while (v3.hasNext()) {
            ReferenceEntryTable v4 = v3.next();
            if (v4 == this) {
                return v2;
            }
            if (!v4.isVisited()) continue;
            ++v2;
        }
        return -1;
    }

    private static ConstantPoolItem readFrom(DataInput param0, ConstantPool param1) throws IOException {
        int v2 = param0.readUnsignedShort();
        if (v2 == 0) {
            return null;
        }
        ConstantPoolItem constantPoolItem = param1.getEntry(v2);
        return constantPoolItem;
    }

    public void visit(NameMapper param1) throws DashOException {
        this.pool.setNameMapper(param1);
        int v2 = 0;
        while (v2 < this.entries.length) {
            ConstantPoolItem v4;
            ConstantPoolItem v3 = this.entries[v2];
            if (v3 instanceof MethodTypeConstant) {
                v4 = (MethodTypeConstant)v3;
                this.entries[v2] = new MethodTypeConstant(Utf8Constant2.intern(param1.expandName(((MethodTypeConstant)v4).getDescriptor()))).canonicalize();
            } else if (v3 instanceof MemberRefItem) {
                ((MemberRefItem)v3).setNameMapper(param1);
            } else if (v3 instanceof ClassConstant2) {
                v4 = (ClassConstant2)v3;
                String v5 = ((ClassConstant2)v4).getClassName();
                boolean v6 = false;
                if (!v5.startsWith("[") || !v5.endsWith(";")) {
                    v5 = new ClassName(v5).getTypeDescriptor();
                    v6 = true;
                }
                String v7 = param1.expandName(v5);
                Utf8Constant2 v8 = Utf8Constant2.intern(v6 ? TypeDescriptorScanner.extractClassName(v7) : v7);
                this.entries[v2] = new ClassConstant2(v8).canonicalize();
            }
            ++v2;
        }
        return;
    }

    public boolean isVisited() {
        return this.visited;
    }

    public void clearVisited() {
        this.visited = true;
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder();
        v1.append(this.pool);
        for (ConstantPoolItem v5 : this.entries) {
            v1.append("  \n").append(v5);
        }
        return v1.toString();
    }
}

