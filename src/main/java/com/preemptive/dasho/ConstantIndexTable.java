package com.preemptive.dasho;

import com.preemptive.dasho.ClassFileAttribute;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.CompactMap;
import com.preemptive.dasho.ConstantPool;
import com.preemptive.dasho.Utf8Constant2;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;

public final class ConstantIndexTable
extends ClassFileAttribute
implements Iterable<ConstantIndexTable.ConstantIndexEntry> {
    private final ArrayList<ConstantIndexTable.ConstantIndexEntry> entries = new ArrayList();

    public ConstantIndexTable(Utf8Constant2 param1, int param2, DataInput param3, ConstantPool param4) throws IOException {
        super(param1, param2);
        int v5 = param3.readUnsignedByte();
        int v6 = 0;
        while (v6 < v5) {
            this.entries.add(ConstantIndexEntry.read(param3, param4));
            ++v6;
        }
        this.entries.trimToSize();
    }

    @Override
    public void accept(ClassRepository param1, CompactMap param2) {
        if (!this.isResolved() || this.entries.isEmpty()) return;
        super.accept(param1, param2);
        Iterator<ConstantIndexEntry> v3 = this.entries.iterator();
        while (v3.hasNext()) {
            ConstantIndexEntry v4 = v3.next();
            v4.getConstant().accept(param1, param2);
        }
        return;
    }

    @Override
    public void write(DataOutput param1, ConstantPool param2) throws IOException {
        if (!this.entries.isEmpty()) {
            super.write(param1, param2);
            param1.writeByte(this.entries.size());
            for (ConstantIndexEntry v4 : this.entries) {
                v4.write(param1);
            }
        }
    }

    @Override
    public Iterator<ConstantIndexEntry> iterator() {
        return this.entries.iterator();
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder(this.getConstantPool().getValue()).append(":\n");
        for (ConstantIndexEntry v3 : this.entries) {
            v1.append(v3.toString()).append('\n');
        }
        return v1.toString();
    }

    public static final class ConstantIndexEntry {
        private Utf8Constant2 constant;
        private int index;

        public ConstantIndexEntry(Utf8Constant2 param1, int param2) {
            this.constant = param1;
            this.index = param2;
        }

        public static ConstantIndexEntry read(DataInput param0, ConstantPool param1) throws IOException {
            Utf8Constant2 utf8Constant2;
            int v2 = param0.readUnsignedShort();
            if (v2 == 0) {
                utf8Constant2 = Utf8Constant2.EMPTY;
                return new ConstantIndexEntry(utf8Constant2, param0.readUnsignedShort());
            }
            utf8Constant2 = (Utf8Constant2)param1.getEntry(v2);
            return new ConstantIndexEntry(utf8Constant2, param0.readUnsignedShort());
        }

        public final void write(DataOutput param1) throws IOException {
            param1.writeShort(this.constant.getIndex());
            param1.writeShort(this.index);
        }

        public Utf8Constant2 getConstant() {
            return this.constant;
        }

        public String toString() {
            return "param_name: " + this.constant.getValue() + " access : " + this.index;
        }
    }
}

