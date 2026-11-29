package com.preemptive.dasho.support.validation;

import com.preemptive.dasho.support.logging.ErrorCodeTable;
import com.preemptive.dasho.support.text.Format;
import com.preemptive.dasho.android.dex.Opcode;

public class Preconditions2 {
    public static void checkOpcode(Opcode param0, Format param1) {
        if (param0.format != param1) {
            throw new IllegalArgumentException(String.format("Invalid opcode %s for %s", param0.opcodeName, param1.name()));
        }
    }

    public static int checkRegisterNibble(int param0) {
        if ((param0 & 0xFFFFFFF0) != 0) {
            throw new IllegalArgumentException(String.format("Invalid register: v%d. Must be between v0 and v15, inclusive.", param0));
        }
        return param0;
    }

    public static int checkRegisterByte(int param0) {
        if ((param0 & 0xFFFFFF00) != 0) {
            throw new IllegalArgumentException(String.format("Invalid register: v%d. Must be between v0 and v255, inclusive.", param0));
        }
        return param0;
    }

    public static int checkRegisterShort(int param0) {
        if ((param0 & 0xFFFF0000) != 0) {
            throw new IllegalArgumentException(String.format("Invalid register: v%d. Must be between v0 and v65535, inclusive.", param0));
        }
        return param0;
    }

    public static int checkLiteralNibble(int param0) {
        if (param0 >= -8 && param0 <= 7) {
            return param0;
        }
        throw new IllegalArgumentException(String.format("Invalid literal value: %d. Must be between -8 and 7, inclusive.", param0));
    }

    public static int checkLiteralByte(int param0) {
        if (param0 >= -128 && param0 <= 127) {
            return param0;
        }
        throw new IllegalArgumentException(String.format("Invalid literal value: %d. Must be between -128 and 127, inclusive.", param0));
    }

    public static int checkLiteralShort(int param0) {
        if (param0 < Short.MIN_VALUE || param0 > Short.MAX_VALUE) {
            throw new IllegalArgumentException(String.format("Invalid literal value: %d. Must be between -32768 and 32767, inclusive.", param0));
        }
        return param0;
    }

    public static int checkLiteralInt(int param0) {
        if ((param0 & 0xFFFF) != 0) {
            throw new IllegalArgumentException(String.format("Invalid literal value: %d. Low 16 bits must be zeroed out.", param0));
        }
        return param0;
    }

    public static long checkLiteralLong(long param0) {
        if ((param0 & 0xFFFFFFFFFFFFL) != 0L) {
            throw new IllegalArgumentException(String.format("Invalid literal value: %d. Low 48 bits must be zeroed out.", param0));
        }
        return param0;
    }

    public static int checkRegisterRange(int param0) {
        if (param0 < 0 || param0 > 5) {
            throw new IllegalArgumentException(String.format("Invalid register count: %d. Must be between 0 and 5, inclusive.", param0));
        }
        return param0;
    }

    public static int checkRegisterCount(int param0) {
        if ((param0 & 0xFFFFFF00) != 0) {
            throw new IllegalArgumentException(String.format("Invalid register count: %d. Must be between 0 and 255, inclusive.", param0));
        }
        return param0;
    }

    public static void checkValueArg(int param0, int param1) {
        if (param0 > param1) {
            if (param1 == 0) {
                throw new IllegalArgumentException(String.format("Invalid value_arg value %d for an encoded_value. Expecting 0", param0));
            }
            throw new IllegalArgumentException(String.format("Invalid value_arg value %d for an encoded_value. Expecting 0..%d, inclusive", param0, param1));
        }
    }

    public static int checkVerificationError(int param0) {
        if (!ErrorCodeTable.isValidCode(param0)) {
            throw new IllegalArgumentException(String.format("Invalid verification error value: %d. Must be between 1 and 9, inclusive", param0));
        }
        return param0;
    }
}
