package com.preemptive.dasho;

import com.preemptive.dasho.MemberContainer;
import com.preemptive.dasho.MemberReferenceEntry;

public abstract class AbstractConstraint<EH extends MemberReferenceEntry>
implements MemberContainer<EH> {
    @Override
    public boolean equals(Object param1) {
        if (!(param1 instanceof MemberContainer)) return false;
        MemberContainer v2 = (MemberContainer)param1;
        if (this.getStartAddress() != v2.getStartAddress()) return false;
        if (this.getInstructionCount() != v2.getInstructionCount()) return false;
        if (!this.getHandlers().equals(v2.getHandlers())) return false;
        return true;
    }
}

