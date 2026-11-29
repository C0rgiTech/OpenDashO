package com.preemptive.dasho;

import com.preemptive.dasho.DebugItem2;
import com.preemptive.dasho.Instruction;
import com.preemptive.dasho.MemberContainer;
import com.preemptive.dasho.MemberReferenceEntry;
import com.preemptive.dasho.NonNull;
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

