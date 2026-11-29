package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.support.collections.CategorizedTypeReferences;
import java.util.Collection;

public interface ClassUsageIndexProvider {
    public Collection<CategorizedTypeReferences> getUsageIndexes();
}
