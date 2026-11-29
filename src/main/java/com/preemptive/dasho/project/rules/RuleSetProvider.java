package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.support.collections.CategorizedTypeReferences;
import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.bytecode.model.MemberDescriptor;
import java.util.Collection;
import java.util.Set;

public interface RuleSetProvider {
    public Set<ClassName> getSymbols();

    public boolean containsAnySymbol(Collection<CategorizedTypeReferences> var1);

    public Collection<MemberDescriptor> getReferences();

    public String getScopeName();
}
