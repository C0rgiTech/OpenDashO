package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.app.SupportKitLoader;
import java.util.Random;

public class UniqueIdGenerator {
    private static final Random random = new Random();
    private static final char[] HEX_CHARS = new char[]{'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};
    private static final String PREFIX = UniqueIdGenerator.appendHexShort(new StringBuffer(), (short)(random.nextInt(65535) & 0x3FFF | 0x8000)).toString();
    private static long EPOCH = System.currentTimeMillis();
    private static short counter = 0;
    private static final int instanceTag = random.nextInt() & 0xFFF;
    private static final String DEFAULT_ID;
    private final String value;

    public static boolean isUuid(String param0) {
        if (param0 == null) return false;
        if (param0.length() != 36) {
            return false;
        }
        if (!UniqueIdGenerator.isHexRange(param0, 0, 8)) return false;
        if (param0.charAt(8) != '-') return false;
        if (!UniqueIdGenerator.isHexRange(param0, 9, 4)) return false;
        if (param0.charAt(13) != '-') return false;
        if (!UniqueIdGenerator.isHexRange(param0, 14, 4)) return false;
        if (param0.charAt(18) != '-') return false;
        if (!UniqueIdGenerator.isHexRange(param0, 19, 4)) return false;
        if (param0.charAt(23) != '-') return false;
        if (!UniqueIdGenerator.isHexRange(param0, 24, 12)) return false;
        return true;
    }

    public UniqueIdGenerator() {
        this(true, DEFAULT_ID);
    }

    public UniqueIdGenerator(String param1) {
        if (!UniqueIdGenerator.isUuid(param1)) {
            throw new IllegalArgumentException();
        }
        this.value = param1;
    }

    public String toString() {
        return this.value;
    }

    public int hashCode() {
        return this.value.hashCode();
    }

    public boolean equals(Object param1) {
        if (param1 instanceof UniqueIdGenerator) {
            return this.value.equals(((UniqueIdGenerator)param1).value);
        }
        return this.value.equals(param1);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private UniqueIdGenerator(boolean param1, String param2) {
        long v3;
        short v5;
        block5: {
            if (!param1) {
                throw new IllegalArgumentException();
            }
            v5 = 0;
            String v6 = PREFIX;
            synchronized (v6) {
                block4: {
                    v3 = System.currentTimeMillis();
                    if (v3 != EPOCH) break block4;
                    v5 = counter = (short)(counter + 1);
                    break block5;
                }
                EPOCH = v3;
                counter = 0;
            }
        }
        short v6 = (short)(v3 >> 20 & 0xFFFL | 0x1000L);
        short v7 = (short)(v3 >> 4);
        int v8 = (int)v3 << 28 | v5 << 12 | instanceTag;
        StringBuffer v9 = new StringBuffer();
        UniqueIdGenerator.appendHexInt(v9, v8).append('-');
        UniqueIdGenerator.appendHexShort(v9, v7).append('-');
        this.value = UniqueIdGenerator.appendHexShort(v9, v6).append('-').append(PREFIX).append('-').append(param2).toString();
    }

    private static String toHex(byte[] param0) {
        StringBuffer v1 = new StringBuffer();
        for (int v2 = 0; v2 < param0.length && v1.length() < 12; ++v2) {
            UniqueIdGenerator.appendHexByte(v1, param0[v2]);
        }
        while (v1.length() < 12) {
            v1.append(HEX_CHARS[random.nextInt(16)]);
        }
        return v1.toString();
    }

    private static StringBuffer appendHexByte(StringBuffer param0, byte param1) {
        return param0.append(HEX_CHARS[param1 >> 4 & 0xF]).append(HEX_CHARS[param1 & 0xF]);
    }

    private static StringBuffer appendHexShort(StringBuffer param0, short param1) {
        return param0.append(HEX_CHARS[param1 >> 12 & 0xF]).append(HEX_CHARS[param1 >> 8 & 0xF]).append(HEX_CHARS[param1 >> 4 & 0xF]).append(HEX_CHARS[param1 & 0xF]);
    }

    private static StringBuffer appendHexInt(StringBuffer param0, int param1) {
        return param0.append(HEX_CHARS[param1 >> 28 & 0xF]).append(HEX_CHARS[param1 >> 24 & 0xF]).append(HEX_CHARS[param1 >> 20 & 0xF]).append(HEX_CHARS[param1 >> 16 & 0xF]).append(HEX_CHARS[param1 >> 12 & 0xF]).append(HEX_CHARS[param1 >> 8 & 0xF]).append(HEX_CHARS[param1 >> 4 & 0xF]).append(HEX_CHARS[param1 & 0xF]);
    }

    private static byte[] randomBytes() {
        byte[] v0 = new byte[6];
        int v1 = 0;
        while (true) {
            if (v1 >= 6) {
                v0[0] = (byte)(v0[0] | 1);
                return v0;
            }
            v0[v1] = (byte)random.nextInt(256);
            ++v1;
        }
    }

    private static boolean isHexRange(String param0, int param1, int param2) {
        boolean v3 = true;
        boolean bl = true;
        while (true) {
            boolean bl2 = false;
            if (!bl || (bl = false) || !true) {
                v3 = bl2;
            }
            if (!v3) return v3;
            int n = param2;
            param2 += -1;
            if (n <= 0) {
                return v3;
            }
            if (Character.digit(param0.charAt(param1++), 16) < 0) return false;
            bl2 = true;
        }
    }

    static {
        byte[] v0 = SupportKitLoader.getSupportKit().getFingerprint();
        DEFAULT_ID = UniqueIdGenerator.toHex(v0 == null ? UniqueIdGenerator.randomBytes() : v0);
    }
}
