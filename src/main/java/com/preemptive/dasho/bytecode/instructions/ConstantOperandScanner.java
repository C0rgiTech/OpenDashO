package com.preemptive.dasho.bytecode.instructions;

import com.preemptive.dasho.bytecode.attributes.CodeAttribute2;
import com.preemptive.dasho.support.collections.IntList;
import com.preemptive.exception.DashOException;

public class ConstantOperandScanner {
    public final IntList buffer = new IntList();
    public final IntList writeBuffer = new IntList();
    public final IntList readBuffer = new IntList();
    public final byte[] byteBuffer;

    public ConstantOperandScanner(CodeAttribute2 param1) throws DashOException {
        if (param1 == null) {
            this.byteBuffer = null;
        } else {
            this.byteBuffer = param1.getCode();
            this.reset();
        }
        this.buffer.trim();
        this.writeBuffer.trim();
        this.readBuffer.trim();
    }

    public int readByte(int param1) {
        int v2 = this.readInt(param1);
        return v2 == 18 ? this.readInt(param1 + 1) : this.readInt(param1 + 1) << 8 | this.readInt(param1 + 2);
    }

    public int readInt(int param1) {
        return this.byteBuffer[param1] & 0xFF;
    }

    public void writeInt(int param1, int param2) {
        this.byteBuffer[param1] = (byte)param2;
    }

    public byte[] toByteArray() {
        return this.byteBuffer;
    }

    public void reset() throws DashOException {
        int v1 = 0;
        while (v1 < this.byteBuffer.length) {
            OpcodeDescriptor v4;
            int v2 = v1;
            int v3 = this.byteBuffer[v1];
            if (v3 < 0) {
                v3 += 256;
            }
            if ((v4 = OpcodeDescriptor.forOpcode(v3)) == null) {
                throw new DashOException("Illegal Bytecode Encountered " + v3 + " at " + v1);
            }
            v1 += v4.operandCount;
            switch (v3) {
                case 170: {
                    ++v1;
                    v1 = this.readUnsignedShort(v1);
                    break;
                }
                case 171: {
                    ++v1;
                    v1 = this.readLong(v1);
                    break;
                }
                case 196: {
                    ++v1;
                    v1 = this.readShort(v1);
                    break;
                }
                case 178:
                case 179:
                case 180:
                case 181: {
                    this.writeBuffer.add(v2);
                    break;
                }
                case 18:
                case 19:
                case 20:
                case 187:
                case 189:
                case 192:
                case 193:
                case 197: {
                    this.readBuffer.add(v2);
                    break;
                }
                case 182:
                case 183:
                case 184:
                case 185:
                case 186: {
                    this.buffer.add(v2);
                    break;
                }
            }
        }
        return;
    }

    private final int readShort(int param1) {
        int n;
        int v2;
        int n2;
        block3: {
            block2: {
                if (this.byteBuffer[param1] >= 0) break block2;
                n2 = this.byteBuffer[param1] + 256;
                break block3;
            }
            n2 = this.byteBuffer[param1];
        }
        if ((v2 = n2) != 132) {
            n = 3;
            return param1 + n;
        }
        n = 5;
        return param1 + n;
    }

    private final int readLong(int param1) {
        while (param1 % 4 != 0) {
            ++param1;
        }
        int v2 = this.byteBuffer[param1 += 4] < 0 ? 256 + this.byteBuffer[param1] : this.byteBuffer[param1];
        v2 <<= 8;
        v2 |= this.byteBuffer[++param1] < 0 ? 256 + this.byteBuffer[param1] : this.byteBuffer[param1];
        v2 <<= 8;
        v2 |= this.byteBuffer[++param1] < 0 ? 256 + this.byteBuffer[param1] : this.byteBuffer[param1];
        v2 <<= 8;
        int n = this.byteBuffer[++param1] < 0 ? 256 + this.byteBuffer[param1] : this.byteBuffer[param1];
        ++param1;
        return param1 += (v2 |= n) << 3;
    }

    private final int readUnsignedShort(int param1) {
        while (param1 % 4 != 0) {
            ++param1;
        }
        int v2 = this.byteBuffer[param1 += 4] < 0 ? 256 + this.byteBuffer[param1] : this.byteBuffer[param1];
        v2 <<= 8;
        v2 |= this.byteBuffer[++param1] < 0 ? 256 + this.byteBuffer[param1] : this.byteBuffer[param1];
        v2 <<= 8;
        v2 |= this.byteBuffer[++param1] < 0 ? 256 + this.byteBuffer[param1] : this.byteBuffer[param1];
        v2 <<= 8;
        v2 |= this.byteBuffer[++param1] < 0 ? 256 + this.byteBuffer[param1] : this.byteBuffer[param1];
        int v3 = this.byteBuffer[++param1] < 0 ? 256 + this.byteBuffer[param1] : this.byteBuffer[param1];
        v3 <<= 8;
        v3 |= this.byteBuffer[++param1] < 0 ? 256 + this.byteBuffer[param1] : this.byteBuffer[param1];
        v3 <<= 8;
        v3 |= this.byteBuffer[++param1] < 0 ? 256 + this.byteBuffer[param1] : this.byteBuffer[param1];
        v3 <<= 8;
        v3 |= this.byteBuffer[++param1] < 0 ? 256 + this.byteBuffer[param1] : this.byteBuffer[param1];
        ++param1;
        v3 = v3 - v2 + 1;
        return param1 += v3 << 2;
    }
}
