package com.preemptive.dasho;

import com.preemptive.dasho.Format;
import com.preemptive.dasho.Function;
import com.preemptive.dasho.ImmutableList;
import com.preemptive.dasho.Lists;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.SourcePosition;
import com.preemptive.dasho.SourceRangeInfo;
import com.preemptive.dasho.SwitchCaseEntry;
import com.preemptive.dasho.SwitchPayloadInstruction;
import java.util.List;
import javax.annotation.Nullable;

public class SwitchInstruction
extends SourceRangeInfo
implements SwitchPayloadInstruction {
    public static final Opcode OPCODE = Opcode.SPARSE_SWITCH_PAYLOAD;
    @NonNull
    public final List<SourcePosition> caseEntries;

    public SwitchInstruction(@Nullable List<? extends SwitchCaseEntry> param1) {
        super(OPCODE);
        if (param1 == null) {
            this.caseEntries = ImmutableList.asList2();
            return;
        }
        this.caseEntries = Lists.transformList(param1, new Function<SwitchCaseEntry, SourcePosition>(){

            @Nullable
            public SourcePosition apply(@Nullable SwitchCaseEntry param1) {
                assert (param1 != null);
                return new SourcePosition(SwitchInstruction.this, param1.key, param1.targetLabel);
            }
        });
    }

    @NonNull
    public List<SourcePosition> getItems() {
        return this.caseEntries;
    }

    @Override
    public int getSize() {
        return 2 + (this.caseEntries.size() << 2);
    }

    @Override
    public Format getFormat() {
        return SwitchInstruction.OPCODE.format;
    }
}

