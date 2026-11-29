package com.preemptive.dasho;

import com.preemptive.dasho.NonNull;
import java.util.Collections;
import java.util.Set;

public interface NamedFeature {
    public static final Set<String> EMPTY_SET = Collections.emptySet();

    public String getName2();

    @NonNull
    default public Set<String> getClassNames() {
        return EMPTY_SET;
    }

    public int getSize();
}

