package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.GrowableCharBuffer;
import java.io.Serializable;

public final class ByteAccumulator
implements Serializable {
    private static final long serialVersionUID = 4359112959524048036L;
    private byte[] bytes;
    private int length;

    public ByteAccumulator(int param1) {
        ArgumentAssertions.checkNonNegativeInt(param1, "Buffer capacity");
        this.bytes = new byte[param1];
    }

    private final void setOffset(int param1) {
        byte[] v2 = new byte[Math.max(this.bytes.length << 1, param1)];
        System.arraycopy(this.bytes, 0, v2, 0, this.length);
        this.bytes = v2;
    }

    public void writeBytes(byte[] param1, int param2, int param3) {
        if (param1 == null) {
            return;
        }
        if (param2 < 0) throw new IndexOutOfBoundsException("off: " + param2 + " len: " + param3 + " b.length: " + param1.length);
        if (param2 > param1.length) throw new IndexOutOfBoundsException("off: " + param2 + " len: " + param3 + " b.length: " + param1.length);
        if (param3 < 0) throw new IndexOutOfBoundsException("off: " + param2 + " len: " + param3 + " b.length: " + param1.length);
        if (param2 + param3 < 0) throw new IndexOutOfBoundsException("off: " + param2 + " len: " + param3 + " b.length: " + param1.length);
        if (param2 + param3 > param1.length) {
            throw new IndexOutOfBoundsException("off: " + param2 + " len: " + param3 + " b.length: " + param1.length);
        }
        if (param3 == 0) {
            return;
        }
        int v4 = this.length + param3;
        if (v4 > this.bytes.length) {
            this.setOffset(v4);
        }
        System.arraycopy(param1, param2, this.bytes, this.length, param3);
        this.length = v4;
    }

    public void setLength(int param1) {
        int v2 = this.length + 1;
        if (v2 > this.bytes.length) {
            this.setOffset(v2);
        }
        this.bytes[this.length] = (byte)param1;
        this.length = v2;
    }

   public void writeChars(char[] param1, int param2, int param3) {
      if (param1 != null) {
         if (param2 >= 0 && param2 <= param1.length && param3 >= 0 && param2 + param3 >= 0 && param2 + param3 <= param1.length) {
            if (param3 != 0) {
               int v4 = this.length;
               int v5 = v4 + param3;
               if (v5 > this.bytes.length) {
                  this.setOffset(v5);
               }

               int v6 = param2;

               for (int v7 = v4; v7 < v5; v7++) {
                  int v8 = param1[v6];
                  if ((v8 < ' ' || v8 > '~') && (v8 < 160 || v8 > 255) && v8 != '\t') {
                     this.bytes[v7] = 63;
                  } else {
                     this.bytes[v7] = (byte)v8;
                  }

                  v6++;
               }

               this.length = v5;
            }
         } else {
            throw new IndexOutOfBoundsException("off: " + param2 + " len: " + param3 + " b.length: " + param1.length);
         }
      }
   }

    public void appendTo(GrowableCharBuffer param1, int param2, int param3) {
        if (param1 == null) {
            return;
        }
        this.writeChars(param1.getChars(), param2, param3);
    }

    public void resetBuffer() {
        this.length = 0;
    }

    public int toInt(int param1) {
        return this.bytes[param1];
    }

    public int getOffset() {
        return this.bytes.length;
    }

    public int getLength() {
        return this.length;
    }

    public byte[] toByteArray() {
        return this.bytes;
    }

    public boolean isEmpty() {
        if (this.length != 0) return false;
        return true;
    }

    public boolean isReady() {
        return this.length == this.bytes.length;
    }
}

