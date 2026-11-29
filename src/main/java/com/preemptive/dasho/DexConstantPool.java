package com.preemptive.dasho;

import com.preemptive.dasho.CachedAttribute;
import com.preemptive.dasho.SaturatingArithmetic;
import com.preemptive.dasho.StringCache;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class DexConstantPool<V>
extends CachedAttribute<V> {
    private static int stringCount = 1;
    private static int typeCount = 2;
    private static int fieldCount = 3;
    private final char[] shortBuffer;
    private final String[] strings;
    private final V[] values;
    private char typeChar;

    public DexConstantPool() {
        this(128);
    }

    public DexConstantPool(boolean param1) {
        this(param1, 128);
    }

    public DexConstantPool(int param1) {
        this(true, param1);
    }

    public DexConstantPool(boolean param1, int param2) {
        super(param1);
        if (param2 > 65534) {
            throw new IllegalArgumentException("Capacity " + param2 + " > " + 65534);
        }
        this.values = (V[])new Object[param2 + 1];
        this.shortBuffer = new char[param2 + 1 << 2];
        this.strings = new String[param2 + 1];
    }

    public DexConstantPool(DexConstantPool<V> param1, double param2) {
        super(param1.isEnabled());
        int v4 = (int)((double)param1.values.length * param2);
        if (v4 > 65534) {
            throw new IllegalArgumentException("Capacity " + v4 + " > " + 65534);
        }
        this.typeChar = param1.typeChar;
        this.values = Arrays.copyOf(param1.values, v4);
        this.shortBuffer = Arrays.copyOf(param1.shortBuffer, v4 << 2);
        this.strings = Arrays.copyOf(param1.strings, v4);
    }

    @Override
    public void clear() {
        this.typeChar = '\u0000';
        Arrays.fill(this.values, null);
        Arrays.fill(this.shortBuffer, '\u0000');
        Arrays.fill(this.strings, null);
    }

    public boolean put(String param1, V param2) {
        char v3 = '\u0000';
        int v4 = param1.length();
        if (v4 > 65534) {
            return false;
        }
        int v6 = 0;
        boolean bl = true;
        int v5;
        int v8;
        int v10 = 0;
        while (true) {
            block16: {
                block15: {
                    block13: {
                        block14: {
                            char v7 = '\0';
                            block12: {
                                block11: {
                                    block10: {
                                        block9: {
                                            if (bl && !(bl = false) && true) break block9;
                                            if (v10 != 0) break block10;
                                            ++v6;
                                        }
                                        if (v6 >= v4) break block11;
                                        v7 = param1.charAt(v6);
                                        if (this.isEnabled() && v7 < '\u0080') {
                                            v7 = StringCache.CHAR_MAP[v7];
                                        }
                                    }
                                    if (this.typeChar == '\ufffe') {
                                        return false;
                                    }
                                    v8 = 4 * v3;
                                    if (v3 == this.typeChar) {
                                        this.typeChar = (char)SaturatingArithmetic.addSaturatingAtMost(this.typeChar, 1, this.strings.length);
                                        if (this.typeChar == this.strings.length) {
                                            return false;
                                        }
                                        this.shortBuffer[v8] = v7;
                                    }
                                    break block12;
                                }
                                if (v3 != this.typeChar) break block13;
                                if (this.typeChar == this.strings.length) {
                                    return false;
                                }
                                break block14;
                            }
                            char v9 = this.shortBuffer[v8];
                            v10 = v9 - v7;
                            if (v10 != 0) break block15;
                            v5 = v8 + 2;
                            v3 = this.shortBuffer[v5];
                            break block16;
                        }
                        this.typeChar = (char)(this.typeChar + '\u0001');
                    }
                    this.strings[v3] = param2 == null ? null : param1;
                    this.values[v3] = param2;
                    return true;
                }
                if (v10 < 0) {
                    v5 = v8 + 1;
                    v3 = this.shortBuffer[v5];
                } else {
                    v5 = v8 + 3;
                    v3 = this.shortBuffer[v5];
                }
            }
            if (v3 != '\u0000') continue;
            v3 = this.typeChar;
            this.shortBuffer[v5] = v3;
        }
    }

    @Override
    public V getSubstring(String param1, int param2, int param3) {
        int v4 = 0;
        int v5 = 0;
        block0: while (true) {
            int v9;
            int v7 = 0;
            if (v5 >= param3) {
                return this.values[v4];
            }
            char v6 = param1.charAt(param2 + v5++);
            if (this.isEnabled() && v6 < '\u0080') {
                v6 = StringCache.CHAR_MAP[v6];
            }
            do {
                char v8;
                if ((v9 = (v8 = this.shortBuffer[v7 = 4 * v4]) - v6) != 0) continue;
                v4 = this.shortBuffer[v7 + 2];
                if (v4 != 0) continue block0;
                return null;
            } while ((v4 = this.shortBuffer[v7 + DexConstantPool.indexOfType(v9)]) != 0);
            break;
        }
        return null;
    }

    @Override
    public V getSubsequence(String param1, int param2, int param3) {
        return this.resolveValue(0, param1, param2, param3);
    }

    private final V resolveValue(int param1, String param2, int param3, int param4) {
        int v8;
        int v5 = param1;
        int v6 = param3 + param4;
        boolean bl = true;
        do {
            char v9;
            int v10 = 0;
            if (!bl || (bl = false) || !true) {
                if (this.strings[param1] != null) {
                    v5 = param1;
                    V v11 = this.resolveValue(param1, param2, param3, param4);
                    if (v11 != null) {
                        return v11;
                    }
                }
            }
            if (param3 >= v6) return this.values[v5];
            char v7 = param2.charAt(param3++);
            param4 += -1;
            if (this.isEnabled() && v7 < '\u0080') {
                v7 = StringCache.CHAR_MAP[v7];
            }
            while ((v10 = (v9 = this.shortBuffer[v8 = 4 * param1]) - v7) != 0) {
                param1 = this.shortBuffer[v8 + DexConstantPool.indexOfType(v10)];
                if (param1 != 0) continue;
                return this.values[v5];
            }
        } while ((param1 = this.shortBuffer[v8 + 2]) != 0);
        return this.values[v5];
    }

    @Override
    public V readFromBuffer(ByteBuffer param1, int param2, int param3) {
        if (param1.hasArray()) {
            return this.readValueFromBytes(0, param1.array(), param1.arrayOffset() + param1.position() + param2, param3);
        }
        return this.readTypedValue(0, param1, param2, param3);
    }

    private final V readValueFromBytes(int param1, byte[] param2, int param3, int param4) {
        int v5 = param1;
        int v6 = param3 + param4;
        boolean bl = true;
        while (true) {
            byte v7 = (byte)0;
            if (!bl || (bl = false) || !true) {
                int v8 = 4 * param1;
                char v9 = this.shortBuffer[v8];
                int v10 = v9 - v7;
                if (v10 == 0) {
                    param1 = this.shortBuffer[v8 + 2];
                    if (param1 == 0) {
                        return this.values[v5];
                    }
                } else {
                    param1 = this.shortBuffer[v8 + DexConstantPool.indexOfType(v10)];
                    if (param1 != 0) continue;
                    return this.values[v5];
                }
                if (this.strings[param1] != null) {
                    v5 = param1;
                    V v11 = this.readValueFromBytes(param1, param2, param3, param4);
                    if (v11 != null) {
                        return v11;
                    }
                }
            }
            if (param3 >= v6) return this.values[v5];
            v7 = (byte)(param2[param3++] & 0x7F);
            param4 += -1;
            if (!this.isEnabled()) continue;
            v7 = (byte)StringCache.CHAR_MAP[v7];
        }
    }

    private final V readTypedValue(int param1, ByteBuffer param2, int param3, int param4) {
        int v5 = param1;
        int v6 = param3 + param2.position();
        int v7 = 0;
        boolean bl = true;
        block0: while (true) {
            int v11;
            int v9;
            if (!bl || (bl = false) || !true) {
                if (this.strings[param1] != null) {
                    v5 = param1;
                    V v12 = this.readTypedValue(param1, param2, param3 + v7 + 1, param4 - v7 - 1);
                    if (v12 != null) {
                        return v12;
                    }
                }
                ++v7;
            }
            if (v7 >= param4) return this.values[v5];
            if (v6 + v7 >= param2.limit()) {
                return null;
            }
            byte v8 = (byte)(param2.get(v6 + v7) & 0x7F);
            if (this.isEnabled()) {
                v8 = (byte)StringCache.CHAR_MAP[v8];
            }
            do {
                char v10 = '\0';
                if ((v11 = (v10 = this.shortBuffer[v9 = 4 * param1]) - v8) != 0) continue;
                param1 = this.shortBuffer[v9 + 2];
                if (param1 != 0) continue block0;
                return this.values[v5];
            } while ((param1 = this.shortBuffer[v9 + DexConstantPool.indexOfType(v11)]) != 0);
            break;
        }
        return this.values[v5];
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder();
        int v2 = 0;
        while (true) {
            if (v2 >= this.typeChar) {
                if (v1.length() == 0) {
                    return "{}";
                }
                v1.setCharAt(0, '{');
                v1.append('}');
                return v1.toString();
            }
            if (this.strings[v2] != null && this.values[v2] != null) {
                v1.append(',');
                v1.append(this.strings[v2]);
                v1.append('=');
                v1.append(this.values[v2].toString());
            }
            ++v2;
        }
    }

    @Override
    public Set<String> keySet() {
        HashSet<String> v1 = new HashSet<String>();
        int v2 = 0;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                ++v2;
            }
            if (v2 >= this.typeChar) {
                return v1;
            }
            if (this.strings[v2] == null || this.values[v2] == null) continue;
            v1.add(this.strings[v2]);
        }
    }

    @Override
    public boolean isEmpty() {
        return this.typeChar == this.strings.length;
    }

    public static int indexOfType(int param0) {
        return 1 + (param0 | Integer.MAX_VALUE) / 0x3FFFFFFF;
    }
}

