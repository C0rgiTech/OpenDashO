package com.preemptive.dasho.bytecode.attributes;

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

public final class LineNumberTableAttribute
extends ClassFileAttribute
implements Iterable<LineNumberTableAttribute.LineNumberEntry> {
    private final ArrayList<LineNumberEntry> entries = new ArrayList();

    public LineNumberTableAttribute(Utf8Constant2 param1, int param2, DataInput param3) throws IOException {
        super(param1, param2);
        int v4 = param3.readUnsignedShort();
        for (int v5 = 0; v5 < v4; ++v5) {
            this.entries.add(LineNumberEntry.read(param3));
        }
        this.entries.trimToSize();
    }

    @Override
    public void accept(ClassRepository param1, CompactMap param2) {
        if (this.isResolved() && !this.entries.isEmpty()) {
            super.accept(param1, param2);
        }
    }

    @Override
    public void write(DataOutput param1, ConstantPool param2) throws IOException {
        if (!this.entries.isEmpty()) {
            super.write(param1, param2);
            param1.writeShort(this.entries.size());
            for (LineNumberEntry v4 : this.entries) {
                v4.write(param1);
            }
        }
    }

    @Override
    public Iterator<LineNumberEntry> iterator() {
        return this.entries.iterator();
    }

    public int getFirstLine() {
        return this.entries.get(0).lineNumber;
    }

    public void setEntries(List<LineNumberEntry> param1) {
        assert (param1 != null);
        this.entries.clear();
        this.entries.addAll(param1);
        this.entries.trimToSize();
        this.attributeLength = 2 + (this.entries.size() << 2);
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder(this.getConstantPool().getValue()).append(":\n");
        for (LineNumberEntry v3 : this.entries) {
            v1.append(v3.toString()).append('\n');
        }
        return v1.toString();
    }

    public int getLineNumber(int param1) {
        assert (param1 >= 0);
        if (this.entries.isEmpty()) {
            return 0;
        }
        int v2 = this.entries.size() - 1;
        while (v2 >= 0) {
            LineNumberEntry v3 = this.entries.get(v2);
            if (param1 >= v3.startPc) {
                return v3.lineNumber;
            }
            v2 += -1;
        }
        return this.getFirstLine();
    }

    public static final class LineNumberEntry {
        private int startPc;
        private int lineNumber;

        public LineNumberEntry(int param1, int param2) {
            this.startPc = param1;
            this.lineNumber = param2;
        }

        public static LineNumberEntry read(DataInput param0) throws IOException {
            return new LineNumberEntry(param0.readUnsignedShort(), param0.readUnsignedShort());
        }

        public final void write(DataOutput param1) throws IOException {
            param1.writeShort(this.startPc);
            param1.writeShort(this.lineNumber);
        }

        public void setStartPc(int param1) {
            this.startPc = param1;
        }

        public int getStartPc() {
            return this.startPc;
        }

        public String toString() {
            return "line " + this.lineNumber + ": " + this.startPc;
        }
    }
}
