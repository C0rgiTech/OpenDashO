package com.preemptive.dasho.bytecode.instructions;

import com.preemptive.dasho.android.dex.BooleanValue;
import com.preemptive.dasho.android.dex.ByteCodeKey;
import com.preemptive.dasho.support.text.CharCodeKey;
import com.preemptive.dasho.android.dex.DoubleValue;
import com.preemptive.dasho.android.dex.FloatCodeKey;
import com.preemptive.dasho.android.dex.IntCodeKey;
import com.preemptive.dasho.android.dex.LongCodeKey;
import com.preemptive.dasho.support.collections.PriorityValue;
import com.preemptive.dasho.android.dex.ShortCodeKey;

public final class InstructionValueUtil {
    public static boolean isZero(PriorityValue param0) {
        switch (param0.getTypeId()) {
            case 0: {
                if (((ByteCodeKey)param0).getByteCode() != 0) return false;
                return true;
            }
            case 6: {
                if (((LongCodeKey)param0).getLongCode() != 0L) return false;
                return true;
            }
            case 2: {
                if (((ShortCodeKey)param0).getShortCode() != 0) return false;
                return true;
            }
            case 31: {
                if (((BooleanValue)param0).getBoolean()) return false;
                return true;
            }
            case 16: {
                if (((FloatCodeKey)param0).getFloatCode() != 0.0f) return false;
                return true;
            }
            case 4: {
                if (((IntCodeKey)param0).getIntCode() != 0) return false;
                return true;
            }
            default: {
                return false;
            }
            case 3: {
                if (((CharCodeKey)param0).getCharCode() != '\u0000') return false;
                return true;
            }
            case 30: {
                return true;
            }
            case 17:
        }
        if (((DoubleValue)param0).getDouble() != 0.0) return false;
        return true;
    }
}
