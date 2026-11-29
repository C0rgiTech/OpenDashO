package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.android.AndroidApiLevelMapper;
import com.preemptive.dasho.android.dex.DexBuffer2;

public class DexVersionResolver {
    private static final byte[] dexVersion = new byte[]{100, 101, 120, 10, 0, 0, 0, 0};

    public static byte[] encodeVersion(int param0) {
        return DexVersionResolver.encodeCompatVersion(AndroidApiLevelMapper.levelToBucket(param0));
    }

    public static byte[] encodeCompatVersion(int param0) {
        byte[] v1 = (byte[])dexVersion.clone();
        if (param0 >= 0 && param0 <= 999) {
            int v2 = 6;
            while (true) {
                if (v2 < 4) {
                    return v1;
                }
                int v3 = param0 % 10;
                v1[v2] = (byte)(48 + v3);
                param0 /= 10;
                v2 += -1;
            }
        }
        throw new IllegalArgumentException("dexVersion must be within [0, 999]");
    }

    public static boolean isVersion(byte[] param0, int param1) {
        int v2;
        block6: {
            if (param0.length - param1 < 8) {
                return false;
            }
            v2 = 0;
            boolean bl = true;
            do {
                if (!bl || (bl = false) || !true) {
                    ++v2;
                }
                if (v2 >= 4) break block6;
            } while (param0[param1 + v2] == dexVersion[v2]);
            return false;
        }
        v2 = 4;
        while (true) {
            if (v2 >= 7) {
                if (param0[param1 + 7] == dexVersion[7]) return true;
                return false;
            }
            if (param0[param1 + v2] < 48) return false;
            if (param0[param1 + v2] > 57) {
                return false;
            }
            ++v2;
        }
    }

    public static int readVersion(byte[] param0, int param1) {
        if (!DexVersionResolver.isVersion(param0, param1)) {
            return -1;
        }
        return DexVersionResolver.patchVersion(param0, param1);
    }

    private static int patchVersion(byte[] param0, int param1) {
        int v2 = (param0[param1 + 4] - 48) * 100;
        v2 += (param0[param1 + 5] - 48) * 10;
        return v2 += param0[param1 + 6] - 48;
    }

    public static boolean isValidVersion(int param0) {
        if (AndroidApiLevelMapper.bucketToLevel(param0) == -1) return false;
        return true;
    }

    public static int findVersion(byte[] param0, int param1) {
        DexBuffer2 v2 = new DexBuffer2(param0);
        return v2.readInt(param1 + 40);
    }
}
