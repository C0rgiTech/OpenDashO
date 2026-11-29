package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.AttributeContainer2;
import com.preemptive.dasho.support.text.Format;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.Opcode;
import com.preemptive.dasho.support.validation.Preconditions2;
import javax.annotation.Nullable;

/*
 * Duplicate member names - consider using --renamedupmembers true
 */
public abstract class AbstractInstruction
implements Instruction {
    @NonNull
    public final Opcode owner;
    @Nullable
    public AttributeContainer2 location;

    public AbstractInstruction(@NonNull Opcode param1) {
        Preconditions2.checkOpcode(param1, this.getFormat());
        this.owner = param1;
    }

    @Override
    @NonNull
    public Opcode getOpcode() {
        return this.owner;
    }

    @Override
    public int getSize() {
        return this.getFormat().size / 2;
    }

    @NonNull
    public abstract Format getFormat();

    @NonNull
    public AttributeContainer2 getLocation() {
        if (this.location == null) {
            throw new IllegalStateException("Cannot get the location of an instruction that hasn't been added to a method.");
        }
        return this.location;
    }
}
