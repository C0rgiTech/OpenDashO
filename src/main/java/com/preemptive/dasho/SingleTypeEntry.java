package com.preemptive.dasho;

import com.preemptive.dasho.AbstractPatternRule;
import com.preemptive.dasho.PatternSpec;
import com.preemptive.dasho.SupertypeAware;
import java.util.Collection;

public class SingleTypeEntry
implements SupertypeAware {
    private final AbstractPatternRule typeInfo;

    public SingleTypeEntry(AbstractPatternRule<?> param1) {
        assert (param1 != null && !param1.isInterface() && !param1.hasPattern());
        this.typeInfo = param1;
    }

    @Override
    public String getName2() {
        return this.typeInfo.getName();
    }

    @Override
    public int getSize() {
        return 0;
    }

    @Override
    public boolean hasResolvedSupertypes() {
        if (this.typeInfo.getRuleKind() == null) return false;
        return true;
    }

    @Override
    public boolean containsAllTypes(Collection<PatternSpec> param1) {
        return this.typeInfo.getRuleKind().getAttributeNames().containsAll(param1);
    }
}

