package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.ByteAccumulator;
import com.preemptive.dasho.CharsetWhitespaceUtil;
import java.io.Serializable;
import java.nio.CharBuffer;

/*
 * Duplicate member names - consider using --renamedupmembers true
 */
public final class GrowableCharBuffer
implements CharSequence,
Serializable {
    private static final long serialVersionUID = -6208952725094867135L;
    private char[] buffer;
    private int count;

    public GrowableCharBuffer(int param1) {
        ArgumentAssertions.checkNonNegativeInt(param1, "Buffer capacity");
        this.buffer = new char[param1];
    }

    private final void ensureCapacity(int param1) {
        char[] v2 = new char[Math.max(this.buffer.length << 1, param1)];
        System.arraycopy(this.buffer, 0, v2, 0, this.count);
        this.buffer = v2;
    }

    public void appendChars(char[] param1, int param2, int param3) {
        if (param1 == null) {
            return;
        }
        if (param2 < 0 || param2 > param1.length || param3 < 0 || param2 + param3 < 0 || param2 + param3 > param1.length) {
            throw new IndexOutOfBoundsException("off: " + param2 + " len: " + param3 + " b.length: " + param1.length);
        }
        if (param3 == 0) {
            return;
        }
        int v4 = this.count + param3;
        if (v4 > this.buffer.length) {
            this.ensureCapacity(v4);
        }
        System.arraycopy(param1, param2, this.buffer, this.count, param3);
        this.count = v4;
    }

    public void appendString(String param1) {
        String v2 = param1 != null ? param1 : "null";
        int v3 = v2.length();
        int v4 = this.count + v3;
        if (v4 > this.buffer.length) {
            this.ensureCapacity(v4);
        }
        v2.getChars(0, v3, this.buffer, this.count);
        this.count = v4;
    }

    public void appendBuffer(GrowableCharBuffer param1, int param2, int param3) {
        if (param1 == null) {
            return;
        }
        this.appendChars(param1.buffer, param2, param3);
    }

    public void appendChar(char param1) {
        int v2 = this.count + 1;
        if (v2 > this.buffer.length) {
            this.ensureCapacity(v2);
        }
        this.buffer[this.count] = param1;
        this.count = v2;
    }

    public void appendBytes(byte[] param1, int param2, int param3) {
        if (param1 == null) {
            return;
        }
        if (param2 < 0) throw new IndexOutOfBoundsException("off: " + param2 + " len: " + param3 + " b.length: " + param1.length);
        if (param2 > param1.length) throw new IndexOutOfBoundsException("off: " + param2 + " len: " + param3 + " b.length: " + param1.length);
        if (param3 < 0) throw new IndexOutOfBoundsException("off: " + param2 + " len: " + param3 + " b.length: " + param1.length);
        if (param2 + param3 < 0) throw new IndexOutOfBoundsException("off: " + param2 + " len: " + param3 + " b.length: " + param1.length);
        if (param2 + param3 > param1.length) {
            throw new IndexOutOfBoundsException("off: " + param2 + " len: " + param3 + " b.length: " + param1.length);
        }
        if (param3 == 0) {
            return;
        }
        int v4 = this.count;
        int v5 = v4 + param3;
        if (v5 > this.buffer.length) {
            this.ensureCapacity(v5);
        }
        int v6 = param2;
        int v7 = v4;
        while (true) {
            if (v7 >= v5) {
                this.count = v5;
                return;
            }
            this.buffer[v7] = (char)(param1[v6] & 0xFF);
            ++v6;
            ++v7;
        }
    }

    public void appendCoderResult(ByteAccumulator param1, int param2, int param3) {
        if (param1 == null) {
            return;
        }
        this.appendBytes(param1.toByteArray(), param2, param3);
    }

    public void clear() {
        this.count = 0;
    }

    @Override
    public char charAt(int param1) {
        return this.buffer[param1];
    }

    public char[] getChars() {
        return this.buffer;
    }

    @Override
    public int length() {
        return this.count;
    }

    public void setLength(int param1) {
        if (param1 <= 0) {
            return;
        }
        int v2 = this.buffer.length - this.count;
        if (param1 > v2) {
            this.ensureCapacity(this.count + param1);
        }
    }

    @Override
    public boolean isEmpty() {
        if (this.count != 0) return false;
        return true;
    }

    public int indexOf(int param1, int param2, int param3) {
        int v5;
        int v4 = param2;
        if (v4 < 0) {
            v4 = 0;
        }
        if ((v5 = param3) > this.count) {
            v5 = this.count;
        }
        if (v4 > v5) {
            return -1;
        }
        int v6 = v4;
        while (v6 < v5) {
            if (this.buffer[v6] == param1) {
                return v6;
            }
            ++v6;
        }
        return -1;
    }

    public int lastIndexOf(int param1) {
        return this.indexOf(param1, 0, this.count);
    }

    public String substring(int param1, int param2) {
        if (param1 < 0) {
            throw new IndexOutOfBoundsException("Negative beginIndex: " + param1);
        }
        if (param2 > this.count) {
            throw new IndexOutOfBoundsException("endIndex: " + param2 + " > length: " + this.count);
        }
        if (param1 <= param2) {
            return new String(this.buffer, param1, param2 - param1);
        }
        throw new IndexOutOfBoundsException("beginIndex: " + param1 + " > endIndex: " + param2);
    }

    @Override
    public String subSequence(int param1, int param2) {
        int v3;
        if (param1 < 0) {
            throw new IndexOutOfBoundsException("Negative beginIndex: " + param1);
        }
        if (param2 > this.count) {
            throw new IndexOutOfBoundsException("endIndex: " + param2 + " > length: " + this.count);
        }
        if (param1 > param2) {
            throw new IndexOutOfBoundsException("beginIndex: " + param1 + " > endIndex: " + param2);
        }
        int v4 = param2;
        for (v3 = param1; v3 < param2 && CharsetWhitespaceUtil.isWhitespace(this.buffer[v3]); ++v3) {
        }
        while (v4 > v3 && CharsetWhitespaceUtil.isWhitespace(this.buffer[v4 - 1])) {
            v4 += -1;
        }
        return new String(this.buffer, v3, v4 - v3);
    }

    @Override
    public String toString() {
        return new String(this.buffer, 0, this.count);
    }
}

