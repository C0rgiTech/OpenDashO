package com.preemptive.dasho.bytecode.attributes;

import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.support.collections.CompactMap;
import com.preemptive.dasho.bytecode.constantpool.ConstantPool;
import com.preemptive.dasho.bytecode.constantpool.Utf8Constant2;
import com.preemptive.exception.DashOException;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class CompositeEntry
extends ClassFileAttribute {
    private List<EntryRange> entries = new ArrayList<EntryRange>();

    public CompositeEntry(Utf8Constant2 param1, int param2, DataInput param3, ConstantPool param4) throws IOException, DashOException {
        super(param1, param2);
        int v5 = param3.readUnsignedShort();
        int v6 = 0;
        while (v6 < v5) {
            this.entries.add(new EntryRange(param3, param4));
            ++v6;
        }
        return;
    }

    @Override
    public void write(DataOutput param1, ConstantPool param2) throws IOException {
        if (this.entries.size() == 0) {
            return;
        }
        this.attributeLength = 2 + this.getEntryCount();
        super.write(param1, param2);
        param1.writeShort(this.entries.size());
        Iterator<EntryRange> v3 = this.entries.iterator();
        while (v3.hasNext()) {
            EntryRange v4 = v3.next();
            v4.writeRange(param1, param2);
        }
        return;
    }

    private final int getEntryCount() {
        int v1 = 0;
        Iterator<EntryRange> v2 = this.entries.iterator();
        boolean bl = true;
        while (true) {
            Iterator v4 = null;
            if (!bl || (bl = false) || !true) {
                if (v4.hasNext()) {
                    ClassFileAttribute v5 = (ClassFileAttribute)v4.next();
                    v1 += 6 + v5.getLength();
                    continue;
                }
            }
            if (!v2.hasNext()) {
                return v1;
            }
            EntryRange v3 = v2.next();
            v1 += 6;
            v4 = v3.entries.iterator();
        }
    }

    @Override
    public boolean isResolved() {
        if (!super.isResolved()) return false;
        if (this.entries.size() <= 0) return false;
        return true;
    }

    @Override
    public void accept(ClassRepository param1, CompactMap param2) {
        if (!this.isResolved()) return;
        ArrayList<EntryRange> v3 = new ArrayList<EntryRange>();
        Iterator<EntryRange> v4 = this.entries.iterator();
        while (true) {
            if (!v4.hasNext()) {
                this.entries.removeAll(v3);
                if (this.entries.size() <= 0) return;
                super.accept(param1, param2);
                return;
            }
            EntryRange v5 = v4.next();
            if (v5.resolveRange(param1, param2)) continue;
            v3.add(v5);
        }
    }

    private static class EntryRange {
        private Utf8Constant2 firstEntry;
        private Utf8Constant2 lastEntry;
        private List<ClassFileAttribute> entries = new ArrayList<ClassFileAttribute>();

        public EntryRange(DataInput param1, ConstantPool param2) throws IOException, DashOException {
            this.firstEntry = (Utf8Constant2)param2.getEntry(param1.readUnsignedShort());
            this.lastEntry = (Utf8Constant2)param2.getEntry(param1.readUnsignedShort());
            int v3 = param1.readUnsignedShort();
            for (int v4 = 0; v4 < v3; ++v4) {
                this.entries.add(ClassFileAttribute.read(param1, param2));
            }
        }

        public final boolean resolveRange(ClassRepository param1, CompactMap param2) {
            this.firstEntry.accept(param1, param2);
            this.lastEntry.accept(param1, param2);
            for (ClassFileAttribute v4 : this.entries) {
                v4.resolve();
                v4.accept(param1, param2);
            }
            return true;
        }

        public final void writeRange(DataOutput param1, ConstantPool param2) throws IOException {
            param1.writeShort(this.firstEntry.getIndex());
            param1.writeShort(this.lastEntry.getIndex());
            param1.writeShort(this.entries.size());
            Iterator<ClassFileAttribute> v3 = this.entries.iterator();
            while (v3.hasNext()) {
                ClassFileAttribute v4 = v3.next();
                v4.write(param1, param2);
            }
            return;
        }
    }
}
