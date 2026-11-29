package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.project.rules.IncludeExcludeFilter;
import java.util.Set;

public class SetFactory<ITEM>
extends IncludeExcludeFilter<ITEM, ITEM> {
    public SetFactory() {
    }

    public <SET extends Set<ITEM>> SetFactory(Class<SET> param1) {
        super(param1);
    }
}
