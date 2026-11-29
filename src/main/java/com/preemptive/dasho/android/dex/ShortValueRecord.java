package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.bytecode.attributes.SerializedEntry;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public final class ShortValueRecord
extends SerializedEntry {
    private final int value;

    public ShortValueRecord(DataInput param1, int param2) throws IOException {
        super(param2);
        this.value = param1.readUnsignedShort();
    }

    @Override
    public void write(DataOutput param1) throws IOException {
        super.write(param1);
        param1.writeShort(this.value);
    }
}
