package com.preemptive.dasho.support.text;

import java.util.logging.Level;
import java.util.logging.Logger;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public final class LenientFormatter {
    public static String lenientFormat(@NullableDecl String param0, Object ... param1) {
        int v5;
        param0 = String.valueOf(param0);
        if (param1 == null) {
            param1 = new Object[]{"(Object[])null"};
        } else {
            for (int v2 = 0; v2 < param1.length; ++v2) {
                param1[v2] = LenientFormatter.toStringHelper(param1[v2]);
            }
        }
        StringBuilder v2 = new StringBuilder(param0.length() + 16 * param1.length);
        int v3 = 0;
        int v4 = 0;
        while (v4 < param1.length && (v5 = param0.indexOf("%s", v3)) != -1) {
            v2.append(param0, v3, v5);
            v2.append(param1[v4++]);
            v3 = v5 + 2;
        }
        v2.append(param0, v3, param0.length());
        if (v4 >= param1.length) return v2.toString();
        v2.append(" [");
        v2.append(param1[v4++]);
        while (true) {
            if (v4 >= param1.length) {
                v2.append(']');
                return v2.toString();
            }
            v2.append(", ");
            v2.append(param1[v4++]);
        }
    }

    private static String toStringHelper(@NullableDecl Object param0) {
        String v2;
        Exception v1 = null;
        try {
            return String.valueOf(param0);
        }
        catch (Exception v1x) {
            v1 = v1x;
            v2 = param0.getClass().getName() + '@' + Integer.toHexString(System.identityHashCode(param0));
        }
        Logger.getLogger("a.za").log(Level.WARNING, "Exception during lenientFormat for " + v2, v1);
        return "<" + v2 + " threw " + v1.getClass().getName() + ">";
    }
}
