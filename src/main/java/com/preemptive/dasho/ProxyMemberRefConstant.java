package com.preemptive.dasho;

import com.preemptive.dasho.AbstractMemberInfo;
import com.preemptive.dasho.ClassConstant2;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.MemberRefConstant2;
import com.preemptive.dasho.NameAndTypeConstant;
import com.preemptive.dasho.Utf8Constant2;

public abstract class ProxyMemberRefConstant
extends MemberRefConstant2 {
    public final ClassInfo memberContainer;

    public ProxyMemberRefConstant(ClassInfo param1, final AbstractMemberInfo param2) {
        this.memberContainer = param1;
        this.nameAndType = new NameAndTypeConstant(null, null){

            @Override
            public Utf8Constant2 getDescriptorRef() {
                return param2.getReturnType();
            }

            @Override
            public Utf8Constant2 getDescriptor() {
                return param2.getDescriptor();
            }
        };
        this.setIndex(-1);
    }

    @Override
    public abstract byte getTag();

    @Override
    public ClassConstant2 getClassReference() {
        return this.memberContainer.getConstantPool();
    }

    public ClassInfo getMemberContainer() {
        return this.memberContainer;
    }

    @Override
    public NameAndTypeConstant getNameAndType() {
        return (NameAndTypeConstant)this.nameAndType.canonicalize();
    }

    @Override
    public void setClassReference(ClassConstant2 param1) {
    }

    @Override
    public void setNameAndType(NameAndTypeConstant param1) {
    }

    @Override
    public boolean equals(Object param1) {
        if (!(param1 instanceof ProxyMemberRefConstant)) {
            return false;
        }
        ProxyMemberRefConstant v2 = (ProxyMemberRefConstant)param1;
        if (this == v2) return true;
        if (!this.getClassReference().equals(v2.getClassReference())) return false;
        if (!this.nameAndType.equals(v2.nameAndType)) return false;
        return true;
    }

    public abstract String getConstantTypeName();

    @Override
    public String getConstantTypeName2() {
        return this.getConstantTypeName() + "(proxy)";
    }
}

