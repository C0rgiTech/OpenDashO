package com.preemptive.dasho;

import com.preemptive.dasho.AbstractInstruction;
import com.preemptive.dasho.ArrayPayloadInstruction;
import com.preemptive.dasho.Format;
import com.preemptive.dasho.ImmutableList;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import java.util.List;
import javax.annotation.Nullable;

public class PackedSwitchPayload
extends AbstractInstruction
implements ArrayPayloadInstruction {
    public static final Opcode OPCODE = Opcode.ARRAY_PAYLOAD;
    public final int firstKey;
    @NonNull
    public final List<Number> targets;

    public PackedSwitchPayload(int param1, @Nullable List<Number> param2) {
        super(OPCODE);
        this.firstKey = param1;
        this.targets = param2 == null ? ImmutableList.asList2() : param2;
    }

    @Override
    public int getElementWidth() {
        return this.firstKey;
    }

    @Override
    @NonNull
    public List<Number> getArrayElements() {
        return this.targets;
    }

    @Override
    public int getSize() {
        return 4 + (this.firstKey * this.targets.size() + 1) / 2;
    }

    @Override
    public Format getFormat() {
        return PackedSwitchPayload.OPCODE.format;
    }
}

