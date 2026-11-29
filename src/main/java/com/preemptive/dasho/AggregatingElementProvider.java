package com.preemptive.dasho;

import com.preemptive.dasho.CategorizedTypeReferences;
import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.ClassUsageIndexProvider;
import java.util.Collection;
import java.util.HashMap;

public class AggregatingElementProvider
implements ClassUsageIndexProvider {
    private final Collection<ClassUsageIndexProvider> providers;

    public AggregatingElementProvider(Collection<ClassUsageIndexProvider> param1) {
        this.providers = param1;
    }

    @Override
    public Collection<CategorizedTypeReferences> getUsageIndexes() {
        HashMap<ClassName, CategorizedTypeReferences> v1 = new HashMap<ClassName, CategorizedTypeReferences>();
        for (ClassUsageIndexProvider v3 : this.providers) {
            for (CategorizedTypeReferences v5 : v3.getUsageIndexes()) {
                CategorizedTypeReferences v6 = v1.computeIfAbsent(v5.getType(), CategorizedTypeReferences::new);
                v6.mergeFrom(v5);
            }
        }
        return v1.values();
    }
}

