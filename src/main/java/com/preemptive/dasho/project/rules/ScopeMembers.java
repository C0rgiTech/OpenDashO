package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.support.collections.CategorizedTypeReferences;
import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.bytecode.model.MemberDescriptor;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class ScopeMembers
implements RuleSetProvider {
    private final Set<ClassName> symbols;
    private final Collection<MemberDescriptor> references;
    private final String scopeName;

    public ScopeMembers(Collection<ClassName> param1, Collection<MemberDescriptor> param2, String param3) {
        this.symbols = Collections.unmodifiableSet(new HashSet<ClassName>(param1));
        this.references = Collections.unmodifiableCollection(param2);
        this.scopeName = param3;
    }

    @Override
    public Set<ClassName> getSymbols() {
        return this.symbols;
    }

    @Override
    public boolean containsAnySymbol(Collection<CategorizedTypeReferences> param12) {
        return param12.parallelStream().anyMatch(param1 -> this.symbols.contains(param1.getType()));
    }

    @Override
    public Collection<MemberDescriptor> getReferences() {
        return this.references;
    }

    @Override
    public String getScopeName() {
        return this.scopeName;
    }
}
