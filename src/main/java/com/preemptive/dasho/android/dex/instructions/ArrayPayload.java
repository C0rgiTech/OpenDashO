package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.support.text.Format;
import com.preemptive.dasho.android.dex.ImmutableList;
import com.preemptive.dasho.android.dex.LabelInstruction;
import com.preemptive.dasho.support.collections.Lists;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.Opcode;
import com.preemptive.dasho.bytecode.model.SourcePosition;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;

public class ArrayPayload
extends SourceRangeInfo
implements ItemSection {
    public static final Opcode OPCODE = Opcode.PACKED_SWITCH_PAYLOAD;
    @NonNull
    public final List<SourcePosition> arrayElements;

    public ArrayPayload(int param1, @Nullable List<? extends LabelInstruction> param2) {
        super(OPCODE);
        if (param2 == null) {
            this.arrayElements = ImmutableList.asList2();
            return;
        }
        this.arrayElements = Lists.newArrayList();
        int v3 = param1;
        Iterator<? extends LabelInstruction> v4 = param2.iterator();
        while (v4.hasNext()) {
            LabelInstruction v5 = v4.next();
            this.arrayElements.add(new SourcePosition(this, v3++, v5));
        }
        return;
    }

    @NonNull
    public List<SourcePosition> getItems() {
        return this.arrayElements;
    }

    @Override
    public int getSize() {
        return 4 + (this.arrayElements.size() << 1);
    }
    public Format getFormat() {
        return ArrayPayload.OPCODE.format;
    }
}
