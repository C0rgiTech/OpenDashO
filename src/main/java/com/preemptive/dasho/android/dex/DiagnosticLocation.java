package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.PriorityValue;
import java.util.List;
import javax.annotation.Nullable;

public interface DiagnosticLocation
extends DexReference {
    @NonNull
    public String getCode();

    @NonNull
    public IndexedTypeItem getSeverity();

    @NonNull
    public String getDescriptor();

    @NonNull
    public QualifiedName getLocation();

    @NonNull
    public List<? extends PriorityValue> getEntryList();

    public int hashCode();

    public boolean equals(@Nullable Object var1);
}
