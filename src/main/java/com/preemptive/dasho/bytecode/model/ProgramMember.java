package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.bytecode.constantpool.ClassConstant2;
import com.preemptive.dasho.bytecode.constantpool.ClassReferenceTable;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.support.collections.CompactMap;
import com.preemptive.dasho.bytecode.constantpool.ConstantPool;
import com.preemptive.dasho.bytecode.constantpool.ConstantPoolItem;
import com.preemptive.dasho.bytecode.constantpool.MemberRefItem;
import com.preemptive.dasho.bytecode.constantpool.NameAndTypeConstant;
import com.preemptive.dasho.engine.rename.NameMapper;
import com.preemptive.dasho.bytecode.constantpool.RefConstant;
import com.preemptive.dasho.bytecode.constantpool.ReferenceEntryTable;
import com.preemptive.dasho.bytecode.constantpool.Utf8Constant2;
import com.preemptive.exception.DashOException;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public abstract class ProgramMember
extends RefConstant
implements DashoEntity {
    private boolean processed = false;
    private ReferenceEntryTable annotations;

    public ProgramMember() {
    }

    public ProgramMember(DataInput param1) throws IOException {
        super(param1);
    }

    @Override
    public NameAndTypeConstant getNameAndType() {
        return this.nameAndType;
    }

    public ReferenceEntryTable getAnnotations() {
        return this.annotations;
    }

    public void setAnnotations(ReferenceEntryTable param1) {
        this.annotations = param1;
    }

    @Override
    public void setNameAndType(NameAndTypeConstant param1) {
        this.nameAndType = param1;
    }

    @Override
    public void write(DataOutput param1) throws IOException {
        param1.writeByte(this.getTag());
        param1.writeShort(this.getAnnotations().computeSize());
        param1.writeShort(this.getNameAndType().getIndex());
    }

    @Override
    public final void resolve(ConstantPool param1) {
        this.setNameAndType((NameAndTypeConstant)param1.getEntry(this.nameAndTypeIndex));
        this.nameAndTypeIndex = -1;
    }

    public final void resolve(ClassReferenceTable param1) {
        this.setAnnotations(param1.getMethodEntries().get(this.classIndex));
        this.classIndex = -1;
    }

    @Override
    public final void accept(ClassRepository param1, CompactMap param2) {
        super.accept(param1, param2);
        this.getAnnotations().getPool().getReference().getClassReference().accept(param1, param2);
        this.getAnnotations().resolveEntries(param1, param2);
    }

    public void markProcessed() {
        this.processed = true;
    }

    public boolean isProcessed() {
        return this.processed;
    }

    @Override
    public ClassConstant2 getClassReference() {
        ConstantPoolItem[] v1 = this.getAnnotations().getEntries();
        int v2 = v1.length;
        int v3 = 0;
        while (true) {
            if (v3 < v2) {
                ConstantPoolItem v4 = v1[v3];
                if (v4 instanceof MemberRefItem) {
                    return ((MemberRefItem)v4).getReference().getClassReference();
                }
            } else {
                return this.getAnnotations().getPool().getReference().getClassReference();
            }
            ++v3;
        }
    }

    @Override
    public void setClassReference(ClassConstant2 param1) {
        this.getAnnotations().getPool().getReference().setClassReference(param1);
    }

    public abstract AbstractMemberInfo getMemberReference();

    public void collectConstants(NameMapper param1) throws DashOException {
        String v3;
        if (!this.isProcessed()) {
            return;
        }
        AbstractMemberInfo v2 = this.getMemberReference();
        if (v2 != null) {
            v3 = v2.getRenamedName();
            if (v3 == null) {
                v3 = v2.getOriginalName();
            }
        } else {
            v3 = this.nameAndType.getKey();
        }
        Utf8Constant2 v4 = Utf8Constant2.intern(param1.expandName(this.nameAndType.getDisplayName()));
        Utf8Constant2 v5 = Utf8Constant2.intern(v3);
        NameAndTypeConstant v6 = new NameAndTypeConstant(v5, v4);
        this.setNameAndType((NameAndTypeConstant)v6.canonicalize());
    }

    @Override
    public int hashCode() {
        return this.nameAndType.hashCode();
    }

    @Override
    public boolean equals(Object param1) {
        if (!(param1 instanceof ProgramMember)) {
            return false;
        }
        ProgramMember v2 = (ProgramMember)param1;
        if (this == param1) {
            return true;
        }
        if (!v2.nameAndType.equals(this.nameAndType)) {
            return false;
        }
        if (this.annotations != null && v2.annotations != null) {
            return this.annotations.equals(v2.annotations);
        }
        if (this.classIndex != v2.classIndex) return false;
        return true;
    }

    @Override
    public String formatValue() {
        return String.format("#%d:%s:%s", this.getClassReference().getIndex(), this.nameAndType.getDescriptorRef().getValue(), this.nameAndType.getDescriptor().getValue());
    }
}
