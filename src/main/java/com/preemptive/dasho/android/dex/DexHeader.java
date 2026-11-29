package com.preemptive.dasho.android.dex;

public class DexHeader {
    private static final byte[] DEX_MAGIC = new byte[]{99, 100, 101, 120, 0, 0, 0, 0};
    private static final int[] SUPPORTED_VERSIONS = new int[]{1};

   public static boolean isDexFile(byte[] param0, int param1) {
      if (param0.length - param1 < 8) {
         return false;
      } else {
         for (int v2 = 0; v2 < 4; v2++) {
            if (param0[param1 + v2] != DEX_MAGIC[v2]) {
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

    public static int getDexVersion(byte[] param0, int param1) {
        if (!DexHeader.isDexFile(param0, param1)) {
            return -1;
        }
        return DexHeader.getHeaderSize(param0, param1);
    }

    private static int getHeaderSize(byte[] param0, int param1) {
        int v2 = (param0[param1 + 4] - 48) * 100;
        v2 += (param0[param1 + 5] - 48) * 10;
        return v2 += param0[param1 + 6] - 48;
    }

    public static boolean isSupportedVersion(int param0) {
        int v1 = 0;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v1;
            }
            if (v1 < SUPPORTED_VERSIONS.length) continue;
            return false;
        } while (SUPPORTED_VERSIONS[v1] != param0);
        return true;
    }
}
