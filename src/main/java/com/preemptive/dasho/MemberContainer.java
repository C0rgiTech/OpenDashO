package com.preemptive.dasho;

import com.preemptive.dasho.MemberReferenceEntry;
import com.preemptive.dasho.NonNull;
import java.util.List;
import javax.annotation.Nullable;

public interface MemberContainer<EH extends MemberReferenceEntry> {
    public int getStartAddress();

    public int getInstructionCount();

    @NonNull
    public List<? extends EH> getHandlers();

    public boolean equals(@Nullable Object var1);
}

