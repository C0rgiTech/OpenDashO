package com.preemptive.dasho.project.rules;

import java.util.Arrays;

public class BytePattern {
    private final int[] shiftTable = new int[256];
    private final byte[] pattern;

    public static BytePattern compile(byte[] param0) {
        return new BytePattern(Arrays.copyOf(param0, param0.length));
    }

    private BytePattern(byte[] param1) {
        this.pattern = param1;
        if (param1.length == 0) {
            throw new IllegalArgumentException("Empty Pattern");
        }
        Arrays.fill(this.shiftTable, param1.length);
        int v2 = 0;
        while (v2 < param1.length - 1) {
            this.shiftTable[0xFF & param1[v2]] = param1.length - 1 - v2;
            ++v2;
        }
        return;
    }

   public int indexOf(byte[] param1, int param2, int param3) {
      this.checkRange(param1, param2, param3);

      for (int v4 = param2; v4 <= param2 + param3 - this.pattern.length; v4 += this.shiftTable[255 & param1[v4 + this.pattern.length - 1]]) {
         for (int v5 = this.pattern.length - 1; param1[v4 + v5] == this.pattern[v5]; v5 += -1) {
            if (v5 == 0) {
               return v4;
            }
         }
      }

      return -1;
   }

   public int lastIndexOf(byte[] param1, int param2, int param3) {
      this.checkRange(param1, param2, param3);

      for (int v4 = this.pattern.length <= param3 ? param2 + param3 - this.pattern.length : param2; v4 < param2 + param3; v4++) {
         for (int v5 = param2 + param3 - 1 - v4; param1[v4 + v5] == this.pattern[v5]; v5 += -1) {
            if (v5 == 0) {
               return param2 + param3 - v4;
            }
         }
      }

      return 0;
   }

    public int matchPartial(byte[] param1, int param2, int param3, int param4) {
        this.checkRange(param1, param2, param3);
        int v5 = 0;
        for (int v6 = 0; v6 < this.pattern.length - param4 && v6 < param3; ++v6) {
            if (param1[param2 + v6] == this.pattern[v6 + param4]) {
                ++v5;
                continue;
            }
            return 0;
        }
        return param4 + v5;
    }

    private final void checkRange(byte[] param1, int param2, int param3) {
        if (param2 < 0) {
            throw new IllegalArgumentException("offset was negative");
        }
        if (param3 < 0) {
            throw new IllegalArgumentException("length was negative");
        }
        if (param2 + param3 <= param1.length) {
            return;
        }
        throw new IllegalArgumentException("(offset+length) out of bounds of data[]");
    }

    public int patternLength() {
        return this.pattern.length;
    }
}
