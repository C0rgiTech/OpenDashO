package com.preemptive.dasho.bytecode.attributes;

import com.preemptive.dasho.project.rules.SupertypeAware;
import java.util.Collections;
import java.util.Set;

public class NamedAttributeSet
implements SupertypeAware {
    private final String name;
    private final int flags;
    private final Set<String> values;

    public NamedAttributeSet(String param1, int param2, Set<String> param3) {
        this.values = param3;
        this.name = param1;
        this.flags = param2;
    }

    public NamedAttributeSet(String param1) {
        this(param1, 0, Collections.emptySet());
    }

    @Override
    public String getName2() {
        return this.name;
    }

    @Override
    public int getSize() {
        return this.flags;
    }

    @Override
    public Set<String> getClassNames() {
        return this.values;
    }
}
