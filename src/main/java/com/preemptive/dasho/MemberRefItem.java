package com.preemptive.dasho;

import com.preemptive.dasho.BytecodeMethodModel;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.CompactMap;
import com.preemptive.dasho.ConstantPool;
import com.preemptive.dasho.ConstantPoolItem;
import com.preemptive.dasho.DashoEntity;
import com.preemptive.dasho.InterfaceMethodrefConstant;
import com.preemptive.dasho.MemberRefConstant2;
import com.preemptive.dasho.MethodrefConstant;
import com.preemptive.dasho.NameAndTypeConstant;
import com.preemptive.dasho.NameMapper;
import com.preemptive.dasho.ObfuscationRule;
import com.preemptive.dasho.Utf8Constant2;
import com.preemptive.dasho.fieldrefconstant_0;
import com.preemptive.exception.DashOException;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/*
 * Duplicate member names - consider using --renamedupmembers true
 */
public final class MemberRefItem
extends ConstantPoolItem
implements DashoEntity {
    private static final List<String> OWNER_NAMES = Collections.unmodifiableList(Arrays.asList("", "REF_getField", "REF_getStatic", "REF_putField", "REF_putStatic", "REF_invokeVirtual", "REF_invokeStatic", "REF_invokeSpecial", "REF_newInvokeSpecial", "REF_invokeInterface"));
    private final int tag;
    private int flags;
    private MemberRefConstant2 reference;
    private BytecodeMethodModel member;
    private ObfuscationRule rule;

    public MemberRefItem(int param1, MemberRefConstant2 param2, BytecodeMethodModel param3) {
        this.tag = param1;
        this.reference = param2;
        this.member = param3;
    }

    public MemberRefItem(DataInput param1) throws IOException {
        this.tag = param1.readUnsignedByte();
        this.flags = param1.readUnsignedShort();
    }

    public boolean equals(Object param1) {
        if (!(param1 instanceof MemberRefItem)) {
            return false;
        }
        MemberRefItem v2 = (MemberRefItem)param1;
        if (v2.tag != this.tag) return false;
        if (!v2.reference.equals(this.reference)) return false;
        return true;
    }

    public int hashCode() {
        return this.reference.hashCode() + this.tag;
    }

    @Override
    public void write(DataOutput param1) throws IOException {
        param1.writeByte(15);
        param1.writeByte(this.tag);
        // NOTE(deobf): route child slots through the pool currently being written
        param1.writeShort(ConstantPool.slotOf(this.reference));
    }

    @Override
    public final void resolve(ConstantPool param1) {
        this.reference = (MemberRefConstant2)param1.getEntry(this.flags);
        this.flags = -1;
    }

    public void resolve(ClassRepository param1, ClassInfo param2) {
        String v3;
        if (this.tag != 1) {
            if (this.tag < 5) return;
            if (this.tag > 9) {
                return;
            }
        }
        if (!param1.hasClass(v3 = this.reference.getClassName())) {
            return;
        }
        ClassInfo v4 = param2 != null && param2.getClassId() > 0 && param2.getOriginalName().equals(v3) ? param2 : param1.getClassByName(v3);
        if (v4 == null) {
            return;
        }
        NameAndTypeConstant v5 = this.reference.getNameAndType();
        if (this.tag == 1) {
            ObfuscationRule v6 = v4.findMethodByName(v5.getKey());
            if (v6 == null) return;
            this.rule = v6;
            return;
        }
        BytecodeMethodModel v6 = v4.findField(v5.getKey(), v5.getDisplayName());
        if (v6 == null) return;
        this.member = v6;
    }

    @Override
    public final void accept(ClassRepository param1, CompactMap param2) {
        super.accept(param1, param2);
        this.getReference().accept(param1, param2);
    }

    public void setNameMapper(NameMapper param1) throws DashOException {
        String v3;
        String v2;
        if (this.member == null && this.rule == null) {
            return;
        }
        if (this.rule == null) {
            v2 = this.member.getRenamedName();
            if (v2 == null) {
                v2 = this.member.computeOriginalName();
            }
            v3 = this.member.getDescriptorText();
        } else {
            v2 = this.rule.getRenamedName();
            if (v2 == null) {
                v2 = this.rule.computeOriginalName();
            }
            v3 = this.rule.getDescriptorText();
        }
        Utf8Constant2 v4 = Utf8Constant2.intern(v2);
        Utf8Constant2 v5 = Utf8Constant2.intern(param1.expandName(v3));
        NameAndTypeConstant v6 = (NameAndTypeConstant)new NameAndTypeConstant(v4, v5).canonicalize();
        if (this.reference instanceof InterfaceMethodrefConstant) {
            this.reference = (MemberRefConstant2)new InterfaceMethodrefConstant(this.member.ownerClass.getConstantPool(), v6).canonicalize();
            return;
        }
        if (this.reference instanceof fieldrefconstant_0) {
            this.reference = (MemberRefConstant2)new fieldrefconstant_0(this.rule.ownerClass.getConstantPool(), v6).canonicalize();
            return;
        }
        this.reference = (MemberRefConstant2)new MethodrefConstant(this.member.ownerClass.getConstantPool(), v6).canonicalize();
    }

    public MemberRefConstant2 getReference() {
        return this.reference;
    }

    public void setReference(MemberRefConstant2 param1) {
        this.reference = param1;
    }

    public byte getTag() {
        return 15;
    }

    @Override
    public String getConstantTypeName2() {
        return "MethodHandle";
    }

    @Override
    public String getSuffix() {
        return String.format("%d:#%d", this.tag, this.reference.getIndex());
    }

    @Override
    public String formatValue() {
        return String.format("%s %s", OWNER_NAMES.get(this.tag), this.reference.formatValue());
    }
}

