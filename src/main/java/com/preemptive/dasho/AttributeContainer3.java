package com.preemptive.dasho;

import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PatternSpec;
import com.preemptive.dasho.SupertypeAware;
import java.util.Set;

public interface AttributeContainer3 {
    @NonNull
    public String getSupertype();

    public Set<PatternSpec> getAttributeNames();

    public void setSupertype(String var1);

    public boolean containsAttribute(SupertypeAware var1);

    public boolean isRegex();
}

