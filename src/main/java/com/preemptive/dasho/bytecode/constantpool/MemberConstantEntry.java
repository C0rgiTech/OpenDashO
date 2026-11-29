package com.preemptive.dasho.bytecode.constantpool;

import com.preemptive.dasho.bytecode.model.AbstractMemberInfo;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.project.rules.TargetCondition;

public abstract class MemberConstantEntry<T extends AbstractMemberInfo>
extends TargetCondition {
    public final T owner;
    public final boolean isConditional;
    public final boolean isLibrary;

    public MemberConstantEntry(T param1, boolean param2, boolean param3) {
        this.owner = param1;
        this.isConditional = param2;
        this.isLibrary = param3;
    }

    @Override
    public final ClassInfo getTarget() {
        return ((AbstractMemberInfo)this.owner).ownerClass;
    }
}
