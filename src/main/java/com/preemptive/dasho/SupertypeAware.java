package com.preemptive.dasho;

import com.preemptive.dasho.NamedFeature;
import com.preemptive.dasho.PatternSpec;
import java.util.Collection;

public interface SupertypeAware
extends NamedFeature {
    default public boolean containsAllTypes(Collection<PatternSpec> param1) {
        throw new IllegalStateException("Supertype information not yet loaded for " + this.getName2() + ".");
    }

    default public boolean hasResolvedSupertypes() {
        return false;
    }
}

