package com.preemptive.dasho.bytecode.attributes;

import com.preemptive.dasho.bytecode.constantpool.ClassConstantEntry2;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.support.collections.CompactMap;
import com.preemptive.dasho.bytecode.constantpool.ConstantPool;
import com.preemptive.dasho.android.dex.ShortValueRecord;
import com.preemptive.exception.DashOException;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public class SerializedEntry {
    private final int entryType;

    public static SerializedEntry read(DataInput param0, ConstantPool param1) throws IOException {
        int v2 = param0.readUnsignedByte();
        switch (v2) {
            case 8: {
                return new ShortValueRecord(param0, v2);
            }
            case 0:
            case 1:
            case 2:
            case 3:
            case 4:
            case 5:
            case 6: {
                return new SerializedEntry(v2);
            }
            default: {
                return null;
            }
            case 7:
        }
        return new ClassConstantEntry2(param0, param1, v2);
    }

    public int getType() {
        if (this.entryType == 7) return 3;
        if (this.entryType != 8) return 1;
        return 3;
    }

    public SerializedEntry(int param1) {
        this.entryType = param1;
    }

    public void write(DataOutput param1) throws IOException {
        param1.writeByte((byte)this.entryType);
    }

    public void resolve(ClassRepository param1, CompactMap param2) {
    }

    public void register(ClassRepository param1) throws DashOException {
    }
}
