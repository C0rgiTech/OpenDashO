package com.preemptive.dasho.bytecode.attributes;

import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.support.collections.CompactMap;
import com.preemptive.dasho.bytecode.constantpool.ConstantPool;
import com.preemptive.dasho.engine.rename.NameMapper;
import com.preemptive.dasho.bytecode.constantpool.Utf8Constant2;
import com.preemptive.exception.DashOException;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;

public final class LocalVariableTableAttribute
extends ClassFileAttribute
implements Iterable<LocalVariableTableAttribute.LocalVariable> {
    private ArrayList<LocalVariable> names = new ArrayList();

    public LocalVariableTableAttribute(Utf8Constant2 param1, int param2, DataInput param3, ConstantPool param4) throws IOException {
        super(param1, param2);
        int v5 = param3.readUnsignedShort();
        while (v5 > 0) {
            this.names.add(new LocalVariable(param3, param4));
            v5 += -1;
        }
        this.names.trimToSize();
    }

    @Override
    public Iterator<LocalVariable> iterator() {
        return this.names.iterator();
    }

    @Override
    public void accept(NameMapper param1) throws DashOException {
        Iterator<LocalVariable> v2 = this.names.iterator();
        while (v2.hasNext()) {
            LocalVariable v3 = v2.next();
            v3.accept(param1);
        }
        return;
    }

    @Override
    public void write(DataOutput param1, ConstantPool param2) throws IOException {
        super.write(param1, param2);
        param1.writeShort(this.names.size());
        Iterator<LocalVariable> v3 = this.names.iterator();
        while (v3.hasNext()) {
            LocalVariable v4 = v3.next();
            v4.write(param1);
        }
        return;
    }

    @Override
    public void accept(ClassRepository param1, CompactMap param2) {
        if (!this.isResolved()) return;
        super.accept(param1, param2);
        Iterator<LocalVariable> v3 = this.names.iterator();
        while (v3.hasNext()) {
            LocalVariable v4 = v3.next();
            v4.applyOffset(param1, param2);
        }
        return;
    }

    public void refresh() {
        this.names.trimToSize();
        this.attributeLength = 2 + 10 * this.names.size();
    }

    @Override
    public String getName() {
        return "LocalVariableTable";
    }

    public static final class LocalVariable
    implements LengthWindow {
        private int startPc;
        private int length;
        private Utf8Constant2 nameRef;
        private Utf8Constant2 descriptorRef;
        private final int slotIndex;

        public LocalVariable(DataInput param1, ConstantPool param2) throws IOException {
            this.startPc = param1.readUnsignedShort();
            this.length = param1.readUnsignedShort();
            try {
                this.nameRef = (Utf8Constant2)param2.getEntry(param1.readUnsignedShort());
                this.descriptorRef = (Utf8Constant2)param2.getEntry(param1.readUnsignedShort());
            }
            catch (Exception v3) {
                throw new IOException("Invalid LocalVariableTable", v3);
            }
            this.slotIndex = param1.readUnsignedShort();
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

        public void accept(NameMapper param1) throws DashOException {
            String v2 = this.descriptorRef.getValue();
            try {
                v2 = param1.expandName(v2);
            }
            catch (DashOException v3) {
                throw new DashOException("refreshRef() failed descriptor: " + v2, v3);
            }
            this.descriptorRef = Utf8Constant2.intern(v2);
        }

        public final void applyOffset(ClassRepository param1, CompactMap param2) {
            this.nameRef.accept(param1, param2);
            this.descriptorRef.accept(param1, param2);
        }

        public final void write(DataOutput param1) throws IOException {
            param1.writeShort(this.startPc);
            param1.writeShort(this.length);
            param1.writeShort(this.nameRef.getIndex());
            param1.writeShort(this.descriptorRef.getIndex());
            param1.writeShort(this.slotIndex);
        }
    }
}
