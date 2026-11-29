package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.support.validation.TraitFlag;

public enum OverrideReadOnlyOption implements TraitFlag
{
    OVERRIDE_READ_ONLY;

    public static boolean contains(TraitFlag[] param0) {
        block4: {
            TraitFlag v3;
            int v2;
            int v1;
            block3: {
                if (param0 == null) return false;
                if (param0.length == 0) {
                    return false;
                }
                v1 = param0.length;
                v2 = 0;
                if (!true) break block3;
                if (v2 >= v1) return false;
                if ((v3 = param0[v2]) == OVERRIDE_READ_ONLY) break block4;
            }
            do {
                ++v2;
                if (v2 >= v1) return false;
            } while ((v3 = param0[v2]) != OVERRIDE_READ_ONLY);
        }
        return true;
    }
}
