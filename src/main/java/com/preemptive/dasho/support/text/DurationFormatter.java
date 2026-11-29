package com.preemptive.dasho.support.text;

import java.text.NumberFormat;

public abstract class DurationFormatter {
    public static String formatSeconds(float param0) {
        if (param0 > 0.0f) {
            if (param0 < 1.0f) {
                return Integer.toString((int)(param0 * 1000.0f)) + " us";
            }
            if (param0 < 1000.0f) {
                return Integer.toString((int)param0) + " ms";
            }
        }
        if (param0 < 60000.0f) {
            return Integer.toString((int)(param0 / 1000.0f)) + "." + DurationFormatter.formatElapsed((int)(param0 % 1000.0f), 3) + " sec";
        }
        int v2 = (int)(param0 / 3600000.0f);
        float v1 = param0 - (float)v2 * 3600000.0f;
        int v3 = (int)(v1 / 60000.0f);
        int v4 = (int)((v1 -= (float)v3 * 60000.0f) / 1000.0f);
        if (!(param0 < 3600000.0f)) {
            return Integer.toString(v2) + ":" + DurationFormatter.formatDuration(v3, 2) + ":" + DurationFormatter.formatDuration(v4, 2) + "." + DurationFormatter.formatElapsed((int)(param0 % 1000.0f), 3);
        }
        return Integer.toString(v3) + ":" + DurationFormatter.formatDuration(v4, 2) + "." + DurationFormatter.formatElapsed((int)(param0 % 1000.0f), 3) + " min";
    }

    private static String formatDuration(int param0, int param1) {
        NumberFormat v2 = NumberFormat.getIntegerInstance();
        v2.setMinimumIntegerDigits(param1);
        v2.setMaximumIntegerDigits(param1);
        return v2.format(param0);
    }

    private static String formatElapsed(int param0, int param1) {
        if (param0 == 0) {
            return "0";
        }
        NumberFormat v2 = NumberFormat.getIntegerInstance();
        v2.setMinimumIntegerDigits(1);
        v2.setMaximumIntegerDigits(param1);
        String v3 = v2.format(param0);
        while (v3.endsWith("0")) {
            v3 = v3.substring(0, v3.length() - 1);
        }
        return v3;
    }
}
