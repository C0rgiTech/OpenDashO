package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;
import java.util.Set;

public interface ClassItemSource {
    @NonNull
    public Set<? extends ClassTypeInfo> getClassItems();
}
