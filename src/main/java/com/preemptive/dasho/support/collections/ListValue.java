package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.annotations.NonNull;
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
