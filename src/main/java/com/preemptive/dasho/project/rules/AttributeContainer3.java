package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.annotations.NonNull;
import java.util.Set;

public interface AttributeContainer3 {
    @NonNull
    public String getSupertype();

    public Set<PatternSpec> getAttributeNames();

    public void setSupertype(String var1);

    public boolean containsAttribute(SupertypeAware var1);

    public boolean isRegex();
}
