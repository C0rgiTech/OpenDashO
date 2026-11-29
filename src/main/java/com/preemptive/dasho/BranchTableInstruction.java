package com.preemptive.dasho;

import com.preemptive.dasho.AbstractConstraint;
import com.preemptive.dasho.ImmutableList;
import com.preemptive.dasho.LabelInstruction;
import com.preemptive.dasho.NamedLabelEntry;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PackageName;
import java.util.List;
import javax.annotation.Nullable;

public class BranchTableInstruction
extends AbstractConstraint<NamedLabelEntry> {
    @NonNull
    public final NamedLabelEntry caseLabels;
    @NonNull
    public final LabelInstruction defaultLabel;
    @NonNull
    public final LabelInstruction endLabel;

    public BranchTableInstruction(@NonNull LabelInstruction param1, @NonNull LabelInstruction param2, @Nullable PackageName param3, @NonNull LabelInstruction param4) {
        this.defaultLabel = param1;
        this.endLabel = param2;
        this.caseLabels = NamedLabelEntry.withType(param3, param4);
    }

    @Override
    public int getStartAddress() {
        return this.defaultLabel.getOffset();
    }

    @Override
    public int getInstructionCount() {
        return this.endLabel.getOffset() - this.defaultLabel.getOffset();
    }

    @Override
    @NonNull
    public List<? extends NamedLabelEntry> getHandlers() {
        return ImmutableList.ofOne(this.caseLabels);
    }
}

