package com.preemptive.dasho.bytecode.attributes;

import com.preemptive.dasho.bytecode.model.AbstractMemberInfo;

public interface AttributeVisitor {
    public void visitMemberAttribute(AbstractMemberInfo var1, ClassFileAttribute var2);

    public void visitAttributeChange(ClassFileAttribute var1, ClassFileAttribute var2);
}
