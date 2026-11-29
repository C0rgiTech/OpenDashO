package com.preemptive.dasho.support.collections;

public final class HashCodeHelper {
    public static int hash(int param0, int param1) {
        return param0 * 37 + param1;
    }

    public static int hashBoolean(int param0, boolean param1) {
        int n;
        if (param1) {
            n = 1;
            return HashCodeHelper.hash(param0, n);
        }
        n = 0;
        return HashCodeHelper.hash(param0, n);
    }

    public static int hashObject(int param0, Object param1) {
        int n;
        if (param1 != null) {
            n = param1.hashCode();
            return HashCodeHelper.hash(param0, n);
        }
        n = 0;
        return HashCodeHelper.hash(param0, n);
    }

    public static boolean equals(Object param0, Object param1) {
        boolean bl;
        if (param0 == null) {
            bl = param1 == null;
        }
        bl = param0.equals(param1);
        return bl;
    }

    public static boolean arrayEquals(Object[] param0, Object[] param1) {
        block4: {
            int v2;
            block3: {
                if (param0 == null) {
                    if (param1 != null) return false;
                    return true;
                }
                if (param1 == null) return false;
                if (param0.length != param1.length) return false;
                v2 = 0;
                if (!true) break block3;
                if (v2 >= param0.length) return true;
                if (!HashCodeHelper.equals(param0[v2], param1[v2])) break block4;
            }
            do {
                ++v2;
                if (v2 >= param0.length) return true;
            } while (HashCodeHelper.equals(param0[v2], param1[v2]));
        }
        return false;
    }
}
