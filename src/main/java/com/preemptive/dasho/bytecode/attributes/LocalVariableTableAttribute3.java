package com.preemptive.dasho.bytecode.attributes;

import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.support.collections.CompactMap;
import com.preemptive.dasho.bytecode.constantpool.ConstantPool;
import com.preemptive.dasho.bytecode.model.DashoEntity;
import com.preemptive.dasho.engine.rename.NameMapper;
import com.preemptive.dasho.bytecode.constantpool.Utf8Constant2;
import com.preemptive.exception.DashOException;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;

public final class LocalVariableTableAttribute3
extends ClassFileAttribute
implements Iterable<LocalVariableTableAttribute3.LocalVariableEntry> {
    private final ArrayList<LocalVariableEntry> entries = new ArrayList();

    public LocalVariableTableAttribute3(Utf8Constant2 param1, int param2, DataInput param3, ConstantPool param4) throws IOException {
        super(param1, param2);
        int v5 = param3.readUnsignedShort();
        while (true) {
            if (v5 <= 0) {
                this.entries.trimToSize();
                return;
            }
            this.entries.add(new LocalVariableEntry(param3, param4));
            v5 += -1;
        }
    }

    @Override
    public Iterator<LocalVariableEntry> iterator() {
        return this.entries.iterator();
    }

    @Override
    public void write(DataOutput param1, ConstantPool param2) throws IOException {
        super.write(param1, param2);
        param1.writeShort(this.entries.size());
        for (LocalVariableEntry v4 : this.entries) {
            v4.write(param1);
        }
    }

    @Override
    public void accept(ClassRepository param1, CompactMap param2) {
        if (this.isResolved()) {
            super.accept(param1, param2);
            for (LocalVariableEntry v4 : this.entries) {
                v4.accept(param1, param2);
            }
        }
    }

    @Override
    public void accept(NameMapper param1) throws DashOException {
        for (LocalVariableEntry v3 : this.entries) {
            v3.refreshReferences(param1);
        }
    }

    public static class LocalVariableEntry
    implements DashoEntity,
    LengthWindow {
        private int startPc;
        private int length;
        private final Utf8Constant2 nameReference;
        private Utf8Constant2 descriptorReference;
        private final int index;

        public LocalVariableEntry(DataInput param1, ConstantPool param2) throws IOException {
            this.startPc = param1.readUnsignedShort();
            this.length = param1.readUnsignedShort();
            this.nameReference = (Utf8Constant2)param2.getEntry(param1.readUnsignedShort());
            this.descriptorReference = (Utf8Constant2)param2.getEntry(param1.readUnsignedShort());
            this.index = param1.readUnsignedShort();
        }

        @Override
        public void setRange(int param1, int param2) {
            this.startPc = param1;
            this.length = param2;
        }

        @Override
        public int getStartPc() {
            return this.startPc;
        }

        @Override
        public int getLength() {
            return this.length;
        }

        public final void write(DataOutput param1) throws IOException {
            param1.writeShort(this.startPc);
            param1.writeShort(this.length);
            param1.writeShort(this.nameReference.getIndex());
            param1.writeShort(this.descriptorReference.getIndex());
            param1.writeShort(this.index);
        }

        public final void accept(ClassRepository param1, CompactMap param2) {
            this.nameReference.accept(param1, param2);
            this.descriptorReference.accept(param1, param2);
        }

        public void refreshReferences(NameMapper param1) throws DashOException {
            String v2 = this.descriptorReference.getValue();
            try {
                v2 = param1.expandName(v2);
            }
            catch (DashOException v3) {
                throw new DashOException("refreshRef() failed descriptor: " + v2, v3);
            }
            this.descriptorReference = Utf8Constant2.intern(v2);
        }
    }
}
