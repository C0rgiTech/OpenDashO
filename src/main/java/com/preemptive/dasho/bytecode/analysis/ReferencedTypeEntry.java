package com.preemptive.dasho.bytecode.analysis;

import com.preemptive.dasho.project.model.AbstractRenameRule;
import com.preemptive.dasho.project.rules.NamedCheckable;
import com.preemptive.dasho.project.rules.SupertypeAware;

public class ReferencedTypeEntry
implements NamedCheckable {
    private SupertypeAware type;
    private AbstractRenameRule nameInfo;

    public ReferencedTypeEntry(SupertypeAware param1, AbstractRenameRule param2) {
        assert (param2 != null && !param2.isEnabled() && !param2.hasPattern());
        this.type = param1;
        this.nameInfo = param2;
    }

    @Override
    public SupertypeAware getClassDefinition() {
        return this.type;
    }

    @Override
    public String getName2() {
        return this.nameInfo.getName();
    }

    @Override
    public int getSize() {
        return 0;
    }

    @Override
    public String getMethodDescriptor() {
        return this.nameInfo.getSignature();
    }
}
