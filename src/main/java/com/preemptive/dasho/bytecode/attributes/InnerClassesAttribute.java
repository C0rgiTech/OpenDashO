package com.preemptive.dasho.bytecode.attributes;

import com.preemptive.dasho.bytecode.model.ClassPoolAware;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.support.collections.CompactMap;
import com.preemptive.dasho.bytecode.constantpool.ConstantPool;
import com.preemptive.dasho.bytecode.constantpool.Utf8Constant2;
import com.preemptive.exception.DashOException;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public abstract class InnerClassesAttribute
extends ClassFileAttribute
implements ClassPoolAware {
    private final InnerClassEntry[] entries;

    public InnerClassesAttribute(Utf8Constant2 param1, int param2, DataInput param3, ConstantPool param4) throws IOException {
        super(param1, param2);
        this.entries = new InnerClassEntry[param3.readUnsignedByte()];
        int v5 = 0;
        while (v5 < this.entries.length) {
            this.entries[v5] = new InnerClassEntry(param3, param4);
            ++v5;
        }
    }

    @Override
    public final void write(DataOutput param1, ConstantPool param2) throws IOException {
        super.write(param1, param2);
        param1.writeByte(this.entries.length);
        InnerClassEntry[] v3 = this.entries;
        int v4 = v3.length;
        int v5 = 0;
        while (v5 < v4) {
            InnerClassEntry v6 = v3[v5];
            v6.write(param1, param2);
            ++v5;
        }
    }

    @Override
    public final void collectClasses(ClassRepository param1) throws DashOException {
        InnerClassEntry[] v2 = this.entries;
        int v3 = v2.length;
        int v4 = 0;
        while (v4 < v3) {
            InnerClassEntry v5 = v2[v4];
            v5.resolveInner(param1);
            ++v4;
        }
    }

    @Override
    public final void resolve(ClassRepository param1) throws DashOException {
        InnerClassEntry[] v2 = this.entries;
        int v3 = v2.length;
        int v4 = 0;
        while (v4 < v3) {
            InnerClassEntry v5 = v2[v4];
            v5.resolveOuter(param1);
            ++v4;
        }
        return;
    }

    @Override
    public final void accept(ClassRepository param1, CompactMap param2) {
        if (this.isResolved()) {
            super.accept(param1, param2);
            InnerClassEntry[] v3 = this.entries;
            int v4 = v3.length;
            int v5 = 0;
            while (v5 < v4) {
                InnerClassEntry v6 = v3[v5];
                v6.link(param1, param2);
                ++v5;
            }
        }
    }

    private static final class InnerClassEntry {
        private final AnnotationElements[] innerClasses;

        public InnerClassEntry(DataInput param1, ConstantPool param2) throws IOException {
            this.innerClasses = new AnnotationElements[param1.readUnsignedShort()];
            int v3 = 0;
            while (v3 < this.innerClasses.length) {
                this.innerClasses[v3] = new AnnotationElements(param1, param2);
                ++v3;
            }
            return;
        }

        public void write(DataOutput param1, ConstantPool param2) throws IOException {
            param1.writeShort(this.innerClasses.length);
            AnnotationElements[] v3 = this.innerClasses;
            int v4 = v3.length;
            int v5 = 0;
            while (v5 < v4) {
                AnnotationElements v6 = v3[v5];
                v6.write(param1, param2);
                ++v5;
            }
        }

        public void resolveInner(ClassRepository param1) throws DashOException {
            AnnotationElements[] v2 = this.innerClasses;
            int v3 = v2.length;
            int v4 = 0;
            while (v4 < v3) {
                AnnotationElements v5 = v2[v4];
                v5.resolve(param1);
                ++v4;
            }
            return;
        }

        public void resolveOuter(ClassRepository param1) throws DashOException {
            AnnotationElements[] v2 = this.innerClasses;
            int v3 = v2.length;
            int v4 = 0;
            while (v4 < v3) {
                AnnotationElements v5 = v2[v4];
                v5.denormalize(param1);
                ++v4;
            }
        }

        public void link(ClassRepository param1, CompactMap param2) {
            AnnotationElements[] v3 = this.innerClasses;
            int v4 = v3.length;
            int v5 = 0;
            while (v5 < v4) {
                AnnotationElements v6 = v3[v5];
                v6.accept(param1, param2);
                ++v5;
            }
            return;
        }
    }
}
