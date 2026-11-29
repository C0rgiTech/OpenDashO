package org.objectweb.asm;

public class ByteVector {
    public byte[] data;
    public int length;

    public ByteVector() {
        this.data = new byte[64];
    }

    public ByteVector(int param1) {
        this.data = new byte[param1];
    }

    public ByteVector(byte[] param1) {
        this.data = param1;
        this.length = param1.length;
    }

    public ByteVector putByte(int param1) {
        int v2 = this.length;
        if (v2 + 1 > this.data.length) {
            this.enlarge(1);
        }
        this.data[v2++] = (byte)param1;
        this.length = v2;
        return this;
    }

    public final ByteVector putBytePair(int param1, int param2) {
        int v3 = this.length;
        if (v3 + 2 > this.data.length) {
            this.enlarge(2);
        }
        byte[] v4 = this.data;
        v4[v3++] = (byte)param1;
        v4[v3++] = (byte)param2;
        this.length = v3;
        return this;
    }

    public ByteVector putShort(int param1) {
        int v2 = this.length;
        if (v2 + 2 > this.data.length) {
            this.enlarge(2);
        }
        byte[] v3 = this.data;
        v3[v2++] = (byte)(param1 >>> 8);
        v3[v2++] = (byte)param1;
        this.length = v2;
        return this;
    }

    public final ByteVector putByteShort(int param1, int param2) {
        int v3 = this.length;
        if (v3 + 3 > this.data.length) {
            this.enlarge(3);
        }
        byte[] v4 = this.data;
        v4[v3++] = (byte)param1;
        v4[v3++] = (byte)(param2 >>> 8);
        v4[v3++] = (byte)param2;
        this.length = v3;
        return this;
    }

    public final ByteVector putByteByteShort(int param1, int param2, int param3) {
        int v4 = this.length;
        if (v4 + 4 > this.data.length) {
            this.enlarge(4);
        }
        byte[] v5 = this.data;
        v5[v4++] = (byte)param1;
        v5[v4++] = (byte)param2;
        v5[v4++] = (byte)(param3 >>> 8);
        v5[v4++] = (byte)param3;
        this.length = v4;
        return this;
    }

    public ByteVector putInt(int param1) {
        int v2 = this.length;
        if (v2 + 4 > this.data.length) {
            this.enlarge(4);
        }
        byte[] v3 = this.data;
        v3[v2++] = (byte)(param1 >>> 24);
        v3[v2++] = (byte)(param1 >>> 16);
        v3[v2++] = (byte)(param1 >>> 8);
        v3[v2++] = (byte)param1;
        this.length = v2;
        return this;
    }

    public final ByteVector putByteShortShort(int param1, int param2, int param3) {
        int v4 = this.length;
        if (v4 + 5 > this.data.length) {
            this.enlarge(5);
        }
        byte[] v5 = this.data;
        v5[v4++] = (byte)param1;
        v5[v4++] = (byte)(param2 >>> 8);
        v5[v4++] = (byte)param2;
        v5[v4++] = (byte)(param3 >>> 8);
        v5[v4++] = (byte)param3;
        this.length = v4;
        return this;
    }

    public ByteVector putLong(long param1) {
        int v3 = this.length;
        if (v3 + 8 > this.data.length) {
            this.enlarge(8);
        }
        byte[] v4 = this.data;
        int v5 = (int)(param1 >>> 32);
        v4[v3++] = (byte)(v5 >>> 24);
        v4[v3++] = (byte)(v5 >>> 16);
        v4[v3++] = (byte)(v5 >>> 8);
        v4[v3++] = (byte)v5;
        v5 = (int)param1;
        v4[v3++] = (byte)(v5 >>> 24);
        v4[v3++] = (byte)(v5 >>> 16);
        v4[v3++] = (byte)(v5 >>> 8);
        v4[v3++] = (byte)v5;
        this.length = v3;
        return this;
    }

    public ByteVector putUTF8(String param1) {
        int v2 = param1.length();
        if (v2 > 65535) {
            throw new IllegalArgumentException("UTF8 string too large");
        }
        int v3 = this.length;
        if (v3 + 2 + v2 > this.data.length) {
            this.enlarge(2 + v2);
        }
        byte[] v4 = this.data;
        v4[v3++] = (byte)(v2 >>> 8);
        v4[v3++] = (byte)v2;
        int v5 = 0;
        while (true) {
            if (v5 >= v2) {
                this.length = v3;
                return this;
            }
            char v6 = param1.charAt(v5);
            if (v6 < '\u0001' || v6 > '\u007f') break;
            v4[v3++] = (byte)v6;
            ++v5;
        }
        this.length = v3;
        return this.putUTF8Range(param1, v5, 65535);
    }

   public final ByteVector putUTF8Range(String param1, int param2, int param3) {
      int v4 = param1.length();
      int v5 = param2;

      for (int v6 = param2; v6 < v4; v6++) {
         int v7 = param1.charAt(v6);
         if (v7 >= 1 && v7 <= 127) {
            v5++;
         } else if (v7 <= 2047) {
            v5 += 2;
         } else {
            v5 += 3;
         }
      }

      if (v5 > param3) {
         throw new IllegalArgumentException("UTF8 string too large");
      } else {
         int var10 = this.length - param2 - 2;
         if (var10 >= 0) {
            this.data[var10] = (byte)(v5 >>> 8);
            this.data[var10 + 1] = (byte)v5;
         }

         if (this.length + v5 - param2 > this.data.length) {
            this.enlarge(v5 - param2);
         }

         int var11 = this.length;

         for (int v8 = param2; v8 < v4; v8++) {
            int v9 = param1.charAt(v8);
            if (v9 >= 1 && v9 <= 127) {
               this.data[var11++] = (byte)v9;
            } else if (v9 <= 2047) {
               this.data[var11++] = (byte)(192 | v9 >> 6 & 31);
               this.data[var11++] = (byte)(128 | v9 & '?');
            } else {
               this.data[var11++] = (byte)(224 | v9 >> '\f' & 15);
               this.data[var11++] = (byte)(128 | v9 >> 6 & 63);
               this.data[var11++] = (byte)(128 | v9 & '?');
            }
         }

         this.length = var11;
         return this;
      }
   }

    public ByteVector putByteArray(byte[] param1, int param2, int param3) {
        if (this.length + param3 > this.data.length) {
            this.enlarge(param3);
        }
        if (param1 != null) {
            System.arraycopy(param1, param2, this.data, this.length, param3);
        }
        this.length += param3;
        return this;
    }

    private final void enlarge(int param1) {
        if (this.length > this.data.length) {
            throw new AssertionError((Object)"Internal error");
        }
        int v2 = 2 * this.data.length;
        int v3 = this.length + param1;
        byte[] v4 = new byte[v2 > v3 ? v2 : v3];
        System.arraycopy(this.data, 0, v4, 0, this.length);
        this.data = v4;
    }
}

