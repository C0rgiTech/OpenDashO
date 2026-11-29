package com.preemptive.dasho;

import com.preemptive.dasho.DexReference;
import com.preemptive.dasho.IndexedTypeItem;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
import com.preemptive.dasho.QualifiedName;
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

