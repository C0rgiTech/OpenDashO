package com.preemptive.dasho;

import com.preemptive.dasho.BuilderDebugItem;
import com.preemptive.dasho.MethodSignature;
import com.preemptive.dasho.PackageName;
import com.preemptive.dasho.TypeName;
import javax.annotation.Nullable;

public class MemberDeclaration
extends BuilderDebugItem
implements MethodSignature {
    private final int modifiers;
    @Nullable
    private final TypeName memberName;
    @Nullable
    private final PackageName memberType;
    @Nullable
    private final TypeName memberDescriptor;

    public MemberDeclaration(int param1, @Nullable TypeName param2, @Nullable PackageName param3, @Nullable TypeName param4) {
        this.modifiers = param1;
        this.memberName = param2;
        this.memberType = param3;
        this.memberDescriptor = param4;
    }

    @Override
    public int getAccessFlags() {
        return this.modifiers;
    }

    @Override
    @Nullable
    public TypeName getDeclaringType() {
        return this.memberName;
    }

    @Override
    @Nullable
    public PackageName getDeclaringTypeRef() {
        return this.memberType;
    }

    @Override
    @Nullable
    public TypeName getDescriptorReference() {
        return this.memberDescriptor;
    }

    @Override
    @Nullable
    public String getOwner() {
        return this.memberName == null ? null : this.memberName.getClassName();
    }

    @Override
    @Nullable
    public String getName() {
        if (this.memberType == null) {
            return null;
        }
        String string = this.memberType.getName();
        return string;
    }

    @Override
    @Nullable
    public String getDescriptor() {
        return this.memberDescriptor == null ? null : this.memberDescriptor.getClassName();
    }

    @Override
    public int getDebugItemType() {
        return 3;
    }
}

