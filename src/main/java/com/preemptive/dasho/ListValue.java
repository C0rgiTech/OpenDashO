package com.preemptive.dasho;

import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
import java.util.List;
import javax.annotation.Nullable;

public interface ListValue
extends PriorityValue {
    @NonNull
    public List<? extends PriorityValue> getEntries();

    public int hashCode();

    public boolean equals(@Nullable Object var1);

    @Override
    public int compareTo(@NonNull PriorityValue var1);
}

