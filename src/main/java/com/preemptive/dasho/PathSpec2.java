package com.preemptive.dasho;

import com.preemptive.dasho.AbstractDebugItemView;
import com.preemptive.dasho.PathMatchInfo;
import com.preemptive.dasho.PathMatchMode;
import com.preemptive.dasho.PathSpec;
import com.preemptive.dasho.RegexPathSpec;
import java.util.Objects;

public interface PathSpec2
extends Comparable<PathSpec2> {
    public static PathSpec2 from(String param0) {
        AbstractDebugItemView abstractDebugItemView;
        Objects.requireNonNull(param0, "null PathSpec not supported");
        if (param0.length() == 0) {
            return new PathSpec("");
        }
        if (param0.charAt(0) == '^') {
            abstractDebugItemView = new RegexPathSpec(param0);
            return abstractDebugItemView;
        }
        abstractDebugItemView = new PathSpec(param0);
        return abstractDebugItemView;
    }

    public int getMatcherIndex();

    public PathMatchMode getGroup();

    public String getDeclaration();

    public String getPrefix();

    public String getSuffix();

    public PathMatchInfo match(String var1);
}

