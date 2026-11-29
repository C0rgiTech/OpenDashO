package com.preemptive.dasho;

import com.preemptive.dasho.ImmutableHashSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public enum HiddenApiRestriction {
    whitelist(0, "whitelist", false),
    greylist(1, "greylist", false),
    blacklist(2, "blacklist", false),
    GREYLIST_MAX_O(3, "greylist-max-o", false),
    GREYLIST_MAX_P(4, "greylist-max-p", false),
    GREYLIST_MAX_Q(5, "greylist-max-q", false),
    CORE_PLATFORM_API(8, "core-platform-api", true),
    TEST_API(16, "test-api", true);

    private static final HiddenApiRestriction[] BASE_FLAGS;
    private static final HiddenApiRestriction[] EXTENDED_FLAGS;
    private static final Map<String, HiddenApiRestriction> BY_NAME;
    private final int mask;
    private final String value;
    private final boolean extended;

    private HiddenApiRestriction(int param3, String param4, boolean param5) {
        this.mask = param3;
        this.value = param4;
        this.extended = param5;
    }

    public String toString() {
        return this.value;
    }

    public int getMask() {
        return this.mask;
    }

    public boolean matches(int param1) {
        if (this.extended) {
            if ((param1 & this.mask) == 0) return false;
            return true;
        }
        if ((param1 & 7) != this.mask) return false;
        return true;
    }

    public static Set<HiddenApiRestriction> fromMask(int param0) {
        HiddenApiRestriction v1 = BASE_FLAGS[param0 & 7];
        int v2 = param0 & 0xFFFFFFF8;
        if (v2 == 0) {
            return ImmutableHashSet.ofSingle(v1);
        }
        ImmutableHashSet.Builder v3 = ImmutableHashSet.builder();
        v3.add((Object)v1);
        HiddenApiRestriction[] v4 = EXTENDED_FLAGS;
        int v5 = v4.length;
        int v6 = 0;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                ++v6;
            }
            if (v6 >= v5) {
                return v3.build();
            }
            HiddenApiRestriction v7 = v4[v6];
            if (!v7.matches(param0)) continue;
            v3.add((Object)v7);
        }
    }

    public static int toMask(Iterable<HiddenApiRestriction> param0) {
        boolean v1 = false;
        int v2 = 0;
        Iterator<HiddenApiRestriction> v3 = param0.iterator();
        while (v3.hasNext()) {
            HiddenApiRestriction v4 = v3.next();
            if (v4.extended) {
                v2 += v4.mask;
                continue;
            }
            if (v1) {
                throw new IllegalArgumentException("Cannot combine multiple flags for hidden api restrictions");
            }
            v1 = true;
            v2 += v4.mask;
        }
        return v2;
    }

    static {
        BASE_FLAGS = new HiddenApiRestriction[]{whitelist, greylist, blacklist, GREYLIST_MAX_O, GREYLIST_MAX_P, GREYLIST_MAX_Q};
        EXTENDED_FLAGS = new HiddenApiRestriction[]{CORE_PLATFORM_API, TEST_API};
        BY_NAME = new HashMap<String, HiddenApiRestriction>();
        HiddenApiRestriction[] v0 = HiddenApiRestriction.values();
        int v1 = v0.length;
        int v2 = 0;
        while (v2 < v1) {
            HiddenApiRestriction v3 = v0[v2];
            BY_NAME.put(v3.toString(), v3);
            ++v2;
        }
    }
}

