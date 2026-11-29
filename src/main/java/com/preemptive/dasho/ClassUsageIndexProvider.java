package com.preemptive.dasho;

import com.preemptive.dasho.CategorizedTypeReferences;
import java.util.Collection;

public interface ClassUsageIndexProvider {
    public Collection<CategorizedTypeReferences> getUsageIndexes();
}

