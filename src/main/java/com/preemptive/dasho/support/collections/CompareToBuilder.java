package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.support.io.EquivalenceSink;
import java.util.Comparator;

public class CompareToBuilder
implements EquivalenceSink<Integer> {
    private int comparison = 0;

    public CompareToBuilder appendObject(Object param1, Object param2) {
        return this.appendWithComparator(param1, param2, null);
    }

    public CompareToBuilder appendWithComparator(Object param1, Object param2, Comparator<?> param3) {
        if (this.comparison != 0) {
            return this;
        }
        if (param1 == param2) {
            return this;
        }
        if (param1 == null) {
            this.comparison = -1;
            return this;
        }
        if (param2 == null) {
            this.comparison = 1;
            return this;
        }
        if (param1.getClass().isArray()) {
            this.appendInternal(param1, param2, param3);
            return this;
        }
        if (param3 != null) {
            this.comparison = ((java.util.Comparator)param3).compare(param1, param2);
            return this;
        }
        Comparable v4 = (Comparable)param1;
        this.comparison = v4.compareTo(param2);
        return this;
    }

    private final void appendInternal(Object param1, Object param2, Comparator<?> param3) {
        if (param1 instanceof long[]) {
            this.appendLongArray((long[])param1, (long[])param2);
            return;
        }
        if (param1 instanceof int[]) {
            this.appendIntArray((int[])param1, (int[])param2);
            return;
        }
        if (param1 instanceof short[]) {
            this.appendShortArray((short[])param1, (short[])param2);
            return;
        }
        if (param1 instanceof char[]) {
            this.appendCharArray((char[])param1, (char[])param2);
            return;
        }
        if (param1 instanceof byte[]) {
            this.appendByteArray((byte[])param1, (byte[])param2);
            return;
        }
        if (param1 instanceof double[]) {
            this.appendDoubleArray((double[])param1, (double[])param2);
            return;
        }
        if (param1 instanceof float[]) {
            this.appendFloatArray((float[])param1, (float[])param2);
            return;
        }
        if (param1 instanceof boolean[]) {
            this.appendBooleanArray((boolean[])param1, (boolean[])param2);
            return;
        }
        this.appendObjectArray((Object[])param1, (Object[])param2, param3);
    }

    public CompareToBuilder appendLong(long param1, long param3) {
        if (this.comparison != 0) {
            return this;
        }
        this.comparison = Long.compare(param1, param3);
        return this;
    }

    public CompareToBuilder appendInt(int param1, int param2) {
        if (this.comparison != 0) {
            return this;
        }
        this.comparison = Integer.compare(param1, param2);
        return this;
    }

    public CompareToBuilder appendShort(short param1, short param2) {
        if (this.comparison != 0) {
            return this;
        }
        this.comparison = Short.compare(param1, param2);
        return this;
    }

    public CompareToBuilder appendChar(char param1, char param2) {
        if (this.comparison != 0) {
            return this;
        }
        this.comparison = Character.compare(param1, param2);
        return this;
    }

    public CompareToBuilder appendByte(byte param1, byte param2) {
        if (this.comparison != 0) {
            return this;
        }
        this.comparison = Byte.compare(param1, param2);
        return this;
    }

    public CompareToBuilder appendDouble(double param1, double param3) {
        if (this.comparison != 0) {
            return this;
        }
        this.comparison = Double.compare(param1, param3);
        return this;
    }

    public CompareToBuilder appendFloat(float param1, float param2) {
        if (this.comparison != 0) {
            return this;
        }
        this.comparison = Float.compare(param1, param2);
        return this;
    }

    public CompareToBuilder appendBoolean(boolean param1, boolean param2) {
        if (this.comparison != 0) {
            return this;
        }
        if (param1 == param2) {
            return this;
        }
        if (param1) {
            this.comparison = 1;
            return this;
        }
        this.comparison = -1;
        return this;
    }

    public CompareToBuilder appendObjectArray(Object[] param1, Object[] param2, Comparator<?> param3) {
        if (this.comparison != 0) {
            return this;
        }
        if (param1 == param2) {
            return this;
        }
        if (param1 == null) {
            this.comparison = -1;
            return this;
        }
        if (param2 == null) {
            this.comparison = 1;
            return this;
        }
        if (param1.length != param2.length) {
            this.comparison = param1.length < param2.length ? -1 : 1;
            return this;
        }
        int v4 = 0;
        while (v4 < param1.length && this.comparison == 0) {
            this.appendWithComparator(param1[v4], param2[v4], param3);
            ++v4;
        }
        return this;
    }

    public CompareToBuilder appendLongArray(long[] param1, long[] param2) {
        if (this.comparison != 0) {
            return this;
        }
        if (param1 == param2) {
            return this;
        }
        if (param1 == null) {
            this.comparison = -1;
            return this;
        }
        if (param2 == null) {
            this.comparison = 1;
            return this;
        }
        if (param1.length != param2.length) {
            this.comparison = param1.length < param2.length ? -1 : 1;
            return this;
        }
        int v3 = 0;
        while (v3 < param1.length && this.comparison == 0) {
            this.appendLong(param1[v3], param2[v3]);
            ++v3;
        }
        return this;
    }

    public CompareToBuilder appendIntArray(int[] param1, int[] param2) {
        if (this.comparison != 0) {
            return this;
        }
        if (param1 == param2) {
            return this;
        }
        if (param1 == null) {
            this.comparison = -1;
            return this;
        }
        if (param2 == null) {
            this.comparison = 1;
            return this;
        }
        if (param1.length != param2.length) {
        } else {
            for (int v3 = 0; v3 < param1.length && this.comparison == 0; ++v3) {
                this.appendInt(param1[v3], param2[v3]);
            }
            return this;
        }
        this.comparison = param1.length < param2.length ? -1 : 1;
        return this;
    }

    public CompareToBuilder appendShortArray(short[] param1, short[] param2) {
        if (this.comparison != 0) {
            return this;
        }
        if (param1 == param2) {
            return this;
        }
        if (param1 == null) {
            this.comparison = -1;
            return this;
        }
        if (param2 == null) {
            this.comparison = 1;
            return this;
        }
        if (param1.length != param2.length) {
            this.comparison = param1.length < param2.length ? -1 : 1;
            return this;
        }
        int v3 = 0;
        while (v3 < param1.length && this.comparison == 0) {
            this.appendShort(param1[v3], param2[v3]);
            ++v3;
        }
        return this;
    }

    public CompareToBuilder appendCharArray(char[] param1, char[] param2) {
        if (this.comparison != 0) {
            return this;
        }
        if (param1 == param2) {
            return this;
        }
        if (param1 == null) {
            this.comparison = -1;
            return this;
        }
        if (param2 == null) {
            this.comparison = 1;
            return this;
        }
        if (param1.length != param2.length) {
        } else {
            for (int v3 = 0; v3 < param1.length && this.comparison == 0; ++v3) {
                this.appendChar(param1[v3], param2[v3]);
            }
            return this;
        }
        this.comparison = param1.length < param2.length ? -1 : 1;
        return this;
    }

    public CompareToBuilder appendByteArray(byte[] param1, byte[] param2) {
        if (this.comparison != 0) {
            return this;
        }
        if (param1 == param2) {
            return this;
        }
        if (param1 == null) {
            this.comparison = -1;
            return this;
        }
        if (param2 == null) {
            this.comparison = 1;
            return this;
        }
        if (param1.length != param2.length) {
            this.comparison = param1.length < param2.length ? -1 : 1;
            return this;
        }
        int v3 = 0;
        while (v3 < param1.length && this.comparison == 0) {
            this.appendByte(param1[v3], param2[v3]);
            ++v3;
        }
        return this;
    }

    public CompareToBuilder appendDoubleArray(double[] param1, double[] param2) {
        block5: {
            if (this.comparison != 0) {
                return this;
            }
            if (param1 == param2) {
                return this;
            }
            if (param1 == null) {
                this.comparison = -1;
                return this;
            }
            if (param2 == null) {
                this.comparison = 1;
                return this;
            }
            if (param1.length != param2.length) {
                this.comparison = param1.length < param2.length ? -1 : 1;
                return this;
            }
        }
        for (int v3 = 0; v3 < param1.length && this.comparison == 0; ++v3) {
            this.appendDouble(param1[v3], param2[v3]);
        }
        return this;
    }

    public CompareToBuilder appendFloatArray(float[] param1, float[] param2) {
        block5: {
            if (this.comparison != 0) {
                return this;
            }
            if (param1 == param2) {
                return this;
            }
            if (param1 == null) {
                this.comparison = -1;
                return this;
            }
            if (param2 == null) {
                this.comparison = 1;
                return this;
            }
            if (param1.length != param2.length) {
                this.comparison = param1.length < param2.length ? -1 : 1;
                return this;
            }
        }
        for (int v3 = 0; v3 < param1.length && this.comparison == 0; ++v3) {
            this.appendFloat(param1[v3], param2[v3]);
        }
        return this;
    }

    public CompareToBuilder appendBooleanArray(boolean[] param1, boolean[] param2) {
        if (this.comparison != 0) {
            return this;
        }
        if (param1 == param2) {
            return this;
        }
        if (param1 == null) {
            this.comparison = -1;
            return this;
        }
        if (param2 == null) {
            this.comparison = 1;
            return this;
        }
        if (param1.length != param2.length) {
            this.comparison = param1.length < param2.length ? -1 : 1;
            return this;
        }
        int v3 = 0;
        while (v3 < param1.length && this.comparison == 0) {
            this.appendBoolean(param1[v3], param2[v3]);
            ++v3;
        }
        return this;
    }

    public int toComparison() {
        return this.comparison;
    }
}
