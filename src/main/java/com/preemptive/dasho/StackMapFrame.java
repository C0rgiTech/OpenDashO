package com.preemptive.dasho;

import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.CompactMap;
import com.preemptive.dasho.ConstantPool;
import com.preemptive.dasho.SerializedEntry;
import com.preemptive.exception.DashOException;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public class StackMapFrame {
    public int frameType;
    public int offsetDelta;
    public int localCount;
    public SerializedEntry[] locals;
    public int stackCount;
    public SerializedEntry[] stack;
    private StackMapFrame parent;
    public int byteSize;
    public int deltaOffset;

    public StackMapFrame(DataInput param1, ConstantPool param2, StackMapFrame param3) throws IOException {
        this.parent = param3;
        this.frameType = param1.readUnsignedByte();
        if (this.frameType >= 0 && this.frameType <= 63) {
            this.offsetDelta = this.frameType;
            this.stackCount = 0;
            this.deltaOffset = 1;
        } else if (this.frameType >= 64 && this.frameType <= 127) {
            this.stackCount = 1;
            this.stack = new SerializedEntry[1];
            this.stack[0] = SerializedEntry.read(param1, param2);
            this.deltaOffset = 1 + this.stack[0].getType();
            this.offsetDelta = this.frameType - 64;
        } else if (this.frameType < 128 || this.frameType > 246) {
            int v4;
            if (this.frameType == 247) {
                this.offsetDelta = param1.readUnsignedShort();
                this.stackCount = 1;
                this.stack = new SerializedEntry[1];
                this.stack[0] = SerializedEntry.read(param1, param2);
                this.deltaOffset = 3 + this.stack[0].getType();
            } else if (this.frameType >= 248 && this.frameType <= 250) {
                this.offsetDelta = param1.readUnsignedShort();
                this.deltaOffset = 3;
            } else if (this.frameType == 251) {
                this.offsetDelta = param1.readUnsignedShort();
                this.deltaOffset = 3;
            } else if (this.frameType >= 252 && this.frameType <= 254) {
                SerializedEntry v6;
                this.offsetDelta = param1.readUnsignedShort();
                this.localCount = v4 = this.frameType - 251;
                this.locals = new SerializedEntry[v4];
                this.deltaOffset = 3;
                for (int v5 = 0; v5 < v4; this.deltaOffset += v6.getType(), ++v5) {
                    this.locals[v5] = v6 = SerializedEntry.read(param1, param2);
                }
            } else if (this.frameType == 255) {
                SerializedEntry v5;
                this.offsetDelta = param1.readUnsignedShort();
                this.localCount = param1.readUnsignedShort();
                this.locals = new SerializedEntry[this.localCount];
                this.deltaOffset = 7;
                for (v4 = 0; v4 < this.localCount; this.deltaOffset += v5.getType(), ++v4) {
                    this.locals[v4] = v5 = SerializedEntry.read(param1, param2);
                }
                this.stackCount = param1.readUnsignedShort();
                this.stack = new SerializedEntry[this.stackCount];
                for (v4 = 0; v4 < this.stackCount; this.deltaOffset += v5.getType(), ++v4) {
                    this.stack[v4] = v5 = SerializedEntry.read(param1, param2);
                }
            }
        }
        StackMapFrame v4 = this.parent;
        this.byteSize = this.offsetDelta;
        if (this.parent != null) {
            while (v4 != null) {
                this.byteSize = 1 + this.byteSize + v4.getSize();
                v4 = v4.parent;
            }
        }
    }

    public void write(DataOutput param1) throws IOException {
        SerializedEntry v32 = null;
        int v22 = 0;
        block13: {
            param1.writeByte(this.frameType);
            if (this.frameType >= 0 && this.frameType <= 63) {
                return;
            }
            if (this.frameType < 64 || this.frameType > 127) {
                if (this.frameType >= 128 && this.frameType <= 246) {
                    return;
                }
                if (this.frameType != 247) {
                    if (this.frameType >= 248 && this.frameType <= 250) {
                        param1.writeShort(this.offsetDelta);
                        return;
                    }
                    if (this.frameType == 251) {
                        param1.writeShort(this.offsetDelta);
                        return;
                    }
                    break block13;
                } else {
                    param1.writeShort(this.offsetDelta);
                    while (v22 < this.stackCount) {
                        v32.write(param1);
                        ++v22;
                    }
                    return;
                }
            }
            while (v22 < this.stackCount) {
                v32.write(param1);
                ++v22;
            }
            return;
        }
        if (this.frameType >= 252 && this.frameType <= 254) {
            param1.writeShort(this.offsetDelta);
            while (v22 < this.localCount) {
                v32.write(param1);
                ++v22;
            }
            return;
        }
        if (this.frameType != 255) return;
        param1.writeShort(this.offsetDelta);
        param1.writeShort(this.localCount);
        for (v22 = 0; v22 < this.localCount; ++v22) {
            v32 = this.locals[v22];
            v32.write(param1);
        }
        param1.writeShort(this.stackCount);
        v22 = 0;
        while (v22 < this.stackCount) {
            v32 = this.stack[v22];
            v32.write(param1);
            ++v22;
        }
    }

    public void accept(ClassRepository param1, CompactMap param2) {
        int v3;
        for (v3 = 0; v3 < this.localCount; ++v3) {
            this.locals[v3].resolve(param1, param2);
        }
        v3 = 0;
        while (v3 < this.stackCount) {
            this.stack[v3].resolve(param1, param2);
            ++v3;
        }
        return;
    }

    public void remapTypes(ClassRepository param1) throws DashOException {
        SerializedEntry v3;
        int v2;
        for (v2 = 0; v2 < this.localCount; ++v2) {
            v3 = this.locals[v2];
            v3.register(param1);
        }
        v2 = 0;
        while (v2 < this.stackCount) {
            v3 = this.stack[v2];
            v3.register(param1);
            ++v2;
        }
        return;
    }

    public int getSize() {
        return this.offsetDelta;
    }
}

