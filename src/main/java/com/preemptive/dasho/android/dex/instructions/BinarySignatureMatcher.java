package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.DexBuffer2;

public class BinarySignatureMatcher {
    private static final byte[] SIGNATURE = new byte[]{100, 101, 121, 10, 0, 0, 0, 0};
    private static final int[] MARKER_BYTES = new int[]{35, 36};

   public static boolean matchesAt(byte[] param0, int param1) {
      if (param0.length - param1 < 8) {
         return false;
      } else {
         for (int v2 = 0; v2 < 4; v2++) {
            if (param0[param1 + v2] != SIGNATURE[v2]) {
               return false;
            }
         }

         for (int var3 = 4; var3 < 7; var3++) {
            if (param0[param1 + var3] < 48 || param0[param1 + var3] > 57) {
               return false;
            }
         }

         return param0[param1 + 7] == 0;
      }
   }

    public static int indexOf(byte[] param0, int param1) {
        if (!BinarySignatureMatcher.matchesAt(param0, param1)) {
            return -1;
        }
        return BinarySignatureMatcher.indexOfFrom(param0, param1);
    }

    private static int indexOfFrom(byte[] param0, int param1) {
        int v2 = (param0[param1 + 4] - 48) * 100;
        v2 += (param0[param1 + 5] - 48) * 10;
        return v2 += param0[param1 + 6] - 48;
    }

    public static boolean isMarkerByte(int param0) {
        int v1 = 0;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v1;
            }
            if (v1 < MARKER_BYTES.length) continue;
            return false;
        } while (MARKER_BYTES[v1] != param0);
        return true;
    }

    public static int lastIndexOf(byte[] param0) {
        DexBuffer2 v1 = new DexBuffer2(param0);
        return v1.readSmallUint(8);
    }
}
