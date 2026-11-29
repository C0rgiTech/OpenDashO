package com.preemptive.dasho;

import com.preemptive.dasho.AbstractMemberInfo;
import com.preemptive.dasho.ClassFileAttribute;

public interface AttributeVisitor {
    public void visitMemberAttribute(AbstractMemberInfo var1, ClassFileAttribute var2);

    public void visitAttributeChange(ClassFileAttribute var1, ClassFileAttribute var2);
}

