package com.preemptive.dasho.support.io;

import com.preemptive.dasho.support.logging.MessageException;
import com.preemptive.dasho.annotations.NonNull;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStream;

public class PositionedDataOutputStream
extends BufferedOutputStream {
    private int position;
    private byte[] scratchLong = new byte[8];
    private byte[] scratchSmall = new byte[3];

    public PositionedDataOutputStream(@NonNull OutputStream param1, int param2) {
        this(param1, param2, 262144);
    }

    public PositionedDataOutputStream(@NonNull OutputStream param1, int param2, int param3) {
        super(param1, param3);
        this.position = param2;
    }

    @Override
    public void write(int param1) throws IOException {
        ++this.position;
        super.write(param1);
    }

    @Override
    public void write(byte[] param1) throws IOException {
        this.write(param1, 0, param1.length);
    }

    @Override
    public void write(byte[] param1, int param2, int param3) throws IOException {
        this.position += param3;
        super.write(param1, param2, param3);
    }

    public void writeByteValue(long param1) throws IOException {
        this.writeInt((int)param1);
        this.writeInt((int)(param1 >> 32));
    }

    public static void writeByteStatic(OutputStream param0, int param1) throws IOException {
        param0.write(param1);
        param0.write(param1 >> 8);
        param0.write(param1 >> 16);
        param0.write(param1 >> 24);
    }

    public void writeInt(int param1) throws IOException {
        PositionedDataOutputStream.writeByteStatic(this, param1);
    }

    public void writeShort(int param1) throws IOException {
        if (param1 < Short.MIN_VALUE || param1 > Short.MAX_VALUE) {
            throw new MessageException("Short value out of range: %d", param1);
        }
        this.write(param1);
        this.write(param1 >> 8);
    }

    public void writeUnsignedShort(int param1) throws IOException {
        if (param1 < 0 || param1 > 65535) {
            throw new MessageException("Unsigned short value out of range: %d", param1);
        }
        this.write(param1);
        this.write(param1 >> 8);
    }

    public void writeByte(int param1) throws IOException {
        if (param1 < 0 || param1 > 255) {
            throw new MessageException("Unsigned byte value out of range: %d", param1);
        }
        this.write(param1);
    }

    public static void writeUnsignedVarIntStatic(OutputStream param0, int param1) throws IOException {
        while (((long)param1 & 0xFFFFFFFFL) > 127L) {
            param0.write(param1 & 0x7F | 0x80);
            param1 >>>= 7;
        }
        param0.write(param1);
    }

    public void writeSignedVarInt(int param1) throws IOException {
        PositionedDataOutputStream.writeUnsignedVarIntStatic(this, param1);
    }

    public static void writeSignedVarIntStatic(OutputStream param0, int param1) throws IOException {
        if (param1 >= 0) {
            while (true) {
                if (param1 <= 63) {
                    param0.write(param1 & 0x7F);
                    return;
                }
                param0.write(param1 & 0x7F | 0x80);
                param1 >>>= 7;
            }
        }
        while (param1 < -64) {
            param0.write(param1 & 0x7F | 0x80);
            param1 >>= 7;
        }
        param0.write(param1 & 0x7F);
    }

    public void writeVarInt(int param1) throws IOException {
        PositionedDataOutputStream.writeSignedVarIntStatic(this, param1);
    }

    public void writePackedByte(int param1, int param2) throws IOException {
        this.write(param1 | param2 << 5);
    }

    public void writePackedShort(int param1, int param2) throws IOException {
        int v3 = 0;
        if (param2 < 0) {
            while (param2 < -128) {
                this.scratchLong[v3++] = (byte)param2;
                param2 >>= 8;
            }
        } else {
            while (param2 > 127) {
                this.scratchLong[v3++] = (byte)param2;
                param2 >>= 8;
            }
        }
        this.scratchLong[v3++] = (byte)param2;
        this.writePackedByte(param1, v3 - 1);
        PositionedDataOutputStream positionedDataOutputStream = this;
        positionedDataOutputStream.write(positionedDataOutputStream.scratchLong, 0, v3);
    }

    public void writePackedLong(int param1, long param2) throws IOException {
        int v4 = 0;
        if (param2 < 0L) {
            while (param2 < -128L) {
                this.scratchLong[v4++] = (byte)param2;
                param2 >>= 8;
            }
        } else {
            while (param2 > 127L) {
                this.scratchLong[v4++] = (byte)param2;
                param2 >>= 8;
            }
        }
        this.scratchLong[v4++] = (byte)param2;
        this.writePackedByte(param1, v4 - 1);
        this.write(this.scratchLong, 0, v4);
    }

    public void writePackedInt(int param1, int param2) throws IOException {
        int v3 = 0;
        do {
            this.scratchLong[v3++] = (byte)param2;
        } while ((param2 >>>= 8) != 0);
        this.writePackedByte(param1, v3 - 1);
        this.write(this.scratchLong, 0, v3);
    }

    public void writeFloatAt(int param1, float param2) throws IOException {
        this.writeIntAt(param1, Float.floatToRawIntBits(param2));
    }

    public void writeIntAt(int param1, int param2) throws IOException {
        int v3 = 3;
        do {
            int n = v3;
            v3 += -1;
            this.scratchLong[n] = (byte)((param2 & 0xFF000000) >>> 24);
        } while ((param2 <<= 8) != 0);
        int v4 = v3 + 1;
        int v5 = 4 - v4;
        this.writePackedByte(param1, v5 - 1);
        this.write(this.scratchLong, v4, v5);
    }

    public void writeDoubleAt(int param1, double param2) throws IOException {
        this.writeLongAt(param1, Double.doubleToRawLongBits(param2));
    }

    public void writeLongAt(int param1, long param2) throws IOException {
        int v4 = 7;
        do {
            int n = v4;
            v4 += -1;
            this.scratchLong[n] = (byte)((param2 & 0xFF00000000000000L) >>> 56);
        } while ((param2 <<= 8) != 0L);
        int v5 = v4 + 1;
        int v6 = 8 - v5;
        this.writePackedByte(param1, v6 - 1);
        this.write(this.scratchLong, v5, v6);
    }

   public void writeUtf8(String param1) throws IOException {
      int v2 = param1.length();
      if (this.scratchLong.length <= param1.length() * 3) {
         this.scratchLong = new byte[param1.length() * 3];
      }

      var v3 = this.scratchLong;
      int v4 = 0;

      for (int v5 = 0; v5 < v2; v5++) {
         int v6 = param1.charAt(v5);
         if (v6 != 0 && v6 < 128) {
            v3[v4++] = (byte)v6;
         } else if (v6 < 2048) {
            v3[v4++] = (byte)(v6 >> 6 & 31 | 192);
            v3[v4++] = (byte)(v6 & '?' | 128);
         } else {
            v3[v4++] = (byte)(v6 >> '\f' & 15 | 224);
            v3[v4++] = (byte)(v6 >> 6 & 63 | 128);
            v3[v4++] = (byte)(v6 & '?' | 128);
         }
      }

      this.write(v3, 0, v4);
   }

    public void alignOutput() throws IOException {
        int v1 = -this.getPosition() & 3;
        if (v1 > 0) {
            this.write(this.scratchSmall, 0, v1);
        }
    }

    public int getPosition() {
        return this.position;
    }
}
