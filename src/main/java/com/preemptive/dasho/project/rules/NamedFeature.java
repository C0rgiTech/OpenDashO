package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.annotations.NonNull;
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
