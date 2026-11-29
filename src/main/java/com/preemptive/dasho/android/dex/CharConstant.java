package com.preemptive.dasho.android.dex;
import com.preemptive.dasho.support.collections.PriorityValue;


import com.preemptive.dasho.support.text.CharCodeKey;

public class CharConstant
extends AbstractKeyElement
implements EncodedValue {
    public final char value;

    public CharConstant(char param1) {
        this.value = param1;
    }

    public static CharConstant valueOf(CharCodeKey param0) {
        if (param0 instanceof CharConstant) {
            return (CharConstant)param0;
        }
        return new CharConstant(param0.getCharCode());
    }

    @Override
    public char getCharCode() {
        return this.value;
    }
    @Override
    public int compareTo(PriorityValue param1) {
        return this.compareToKey(param1);
    }

}
