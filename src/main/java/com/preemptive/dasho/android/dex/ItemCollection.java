package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.android.dex.instructions.Instruction;
import com.preemptive.dasho.annotations.NonNull;
import java.util.List;

public interface ItemCollection {
    public int getRegistersSize();

    @NonNull
    public Iterable<? extends Instruction> getInstructions();

    @NonNull
    public List<? extends MemberContainer<? extends MemberReferenceEntry>> getSwitchEntries();

    @NonNull
    public Iterable<? extends DebugItem2> getSecondaryItems();
}
