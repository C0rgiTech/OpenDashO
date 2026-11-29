package com.preemptive.dasho;

import com.preemptive.dasho.CategorizedTypeReferences;
import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.MemberDescriptor;
import java.util.Collection;
import java.util.Set;

public interface RuleSetProvider {
    public Set<ClassName> getSymbols();

    public boolean containsAnySymbol(Collection<CategorizedTypeReferences> var1);

    public Collection<MemberDescriptor> getReferences();

    public String getScopeName();
}

