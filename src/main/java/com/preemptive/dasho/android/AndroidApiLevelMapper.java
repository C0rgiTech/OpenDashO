package com.preemptive.dasho.android;

public class AndroidApiLevelMapper {
    public static int bucketToLevel(int param0) {
        switch (param0) {
            case 39: {
                return 28;
            }
            case 35: {
                return 23;
            }
            case 37: {
                return 25;
            }
            default: {
                return -1;
            }
            case 38:
        }
        return 27;
    }

    public static int levelToBucket(int param0) {
        if (param0 <= 23) {
            return 35;
        }
        if (param0 <= 25) {
            return 37;
        }
        if (param0 <= 27) {
            return 38;
        }
        return 39;
    }

    public static int classifyApiLevel(int param0) {
        if (param0 >= 170) {
            return 29;
        }
        if (param0 >= 138) {
            return 28;
        }
        if (param0 >= 131) {
            return 27;
        }
        if (param0 >= 124) {
            return 26;
        }
        if (param0 >= 79) {
            return 24;
        }
        if (param0 >= 64) {
            return 23;
        }
        if (param0 >= 45) {
            return 22;
        }
        if (param0 >= 39) {
            return 21;
        }
        return 19;
    }

    public static int bucketToThreshold(int param0) {
        if (param0 < 19) {
            return -1;
        }
        switch (param0) {
            case 22: {
                return 45;
            }
            case 29: {
                return 170;
            }
            default: {
                return 178;
            }
            case 24:
            case 25: {
                return 79;
            }
            case 26: {
                return 124;
            }
            case 27: {
                return 131;
            }
            case 23: {
                return 64;
            }
            case 21: {
                return 39;
            }
            case 28: {
                return 138;
            }
            case 19:
            case 20:
        }
        return 7;
    }
}
