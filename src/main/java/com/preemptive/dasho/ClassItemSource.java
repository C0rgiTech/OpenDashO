package com.preemptive.dasho;

import com.preemptive.dasho.ClassTypeInfo;
import com.preemptive.dasho.NonNull;
import java.util.Set;

public interface ClassItemSource {
    @NonNull
    public Set<? extends ClassTypeInfo> getClassItems();
}

