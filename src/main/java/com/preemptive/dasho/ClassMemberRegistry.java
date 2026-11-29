package com.preemptive.dasho;

import com.preemptive.dasho.CategorizedTypeReferences;
import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.ClassUsageIndexProvider;
import com.preemptive.dasho.MemberType;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class ClassMemberRegistry
implements ClassUsageIndexProvider {
    private final Map<ClassName, CategorizedTypeReferences> membersByClass = new HashMap<ClassName, CategorizedTypeReferences>();

    private final synchronized CategorizedTypeReferences getOrCreateEntry(ClassName param1) {
        return this.membersByClass.computeIfAbsent(param1, CategorizedTypeReferences::new);
    }

    public void addMember(ClassName param1, ClassName param2, MemberType param3) {
        CategorizedTypeReferences v4 = this.getOrCreateEntry(param1);
        v4.addValue(param2.getPackageName(), param3);
    }

    @Override
    public Collection<CategorizedTypeReferences> getUsageIndexes() {
        return this.membersByClass.values();
    }
}

