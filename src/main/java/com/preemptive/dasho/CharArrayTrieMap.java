package com.preemptive.dasho;

import com.preemptive.dasho.CachedAttribute;
import com.preemptive.dasho.SaturatingArithmetic;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class CharArrayTrieMap<V>
extends CachedAttribute<V> {
    private static final int[] NON_ASCII_FLAGS = new int[]{-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, 31, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, 26, -1, 27, 30, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, 28, 29, -1, -1, -1, -1, -1, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, -1, -1, -1, -1, -1, -1, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, -1, -1, -1, -1, -1};
    private final char[] keys;
    private final String[] values;
    private final V[] valueArray;
    private char[][] prefixTable;
    private char defaultChar;

    public CharArrayTrieMap() {
        this(128);
    }

    public CharArrayTrieMap(int param1) {
        super(true);
        if (param1 > 65534) {
            throw new IllegalArgumentException("Capacity " + param1 + " > " + 65534);
        }
        this.valueArray = (V[])new Object[param1 + 1];
        this.keys = new char[param1 + 1 << 5];
        this.values = new String[param1 + 1];
    }

    @Override
    public void clear() {
        this.defaultChar = '\u0000';
        Arrays.fill(this.valueArray, null);
        Arrays.fill(this.keys, '\u0000');
        Arrays.fill(this.values, null);
    }

   public boolean put(String param1, V param2) {
      int v3 = 0;
      int v4 = param1.length();
      if (v4 > 65534) {
         return false;
      } else {
         for (int v5 = 0; v5 < v4; v5++) {
            int v6 = param1.charAt(v5);
            int v7 = NON_ASCII_FLAGS[v6 & 127];
            if (v7 >= 0) {
               var v8 = (v3 << 5) + v7;
               v3 = this.keys[v8];
               if (v3 == 0) {
                  this.defaultChar = (char)SaturatingArithmetic.addSaturatingAtMost(this.defaultChar, 1, this.valueArray.length);
                  if (this.defaultChar == this.valueArray.length) {
                     return false;
                  }

                  v3 = this.keys[v8] = this.defaultChar;
               }
            } else {
               if (v6 > 127) {
                  throw new IllegalArgumentException("non ascii character");
               }

               if (this.prefixTable == null) {
                  this.prefixTable = new char[this.valueArray.length][];
               }

               if (v3 >= this.prefixTable.length) {
                  return false;
               }

               var var9 = this.prefixTable[v3];
               if (var9 == null) {
                  var9 = this.prefixTable[v3] = new char[128];
               }

               v3 = var9[v6];
               if (v3 == 0) {
                  this.defaultChar = (char)SaturatingArithmetic.addSaturatingAtMost(this.defaultChar, 1, this.valueArray.length);
                  if (this.defaultChar == this.valueArray.length) {
                     return false;
                  }

                  v3 = var9[v6] = this.defaultChar;
               }
            }
         }

         if (v3 >= this.values.length) {
            this.defaultChar = (char)this.values.length;
            return false;
         } else {
            this.values[v3] = param2 == null ? null : param1;
            this.valueArray[v3] = (V)param2;
            return true;
         }
      }
   }

    @Override
   public V getSubstring(String param1, int param2, int param3) {
      int v4 = 0;

      for (int v5 = 0; v5 < param3; v5++) {
         int v6 = param1.charAt(param2 + v5);
         if (v6 > 127) {
            return null;
         }

         int v7 = NON_ASCII_FLAGS[v6 & 127];
         if (v7 >= 0) {
            var v8 = (v4 << 5) + v7;
            v4 = this.keys[v8];
            if (v4 == 0) {
               return null;
            }
         } else {
            var var9 = this.prefixTable == null ? null : this.prefixTable[v4];
            if (var9 == null) {
               return null;
            }

            v4 = var9[v6 & 127];
            if (v4 == 0) {
               return null;
            }
         }
      }

      return this.valueArray[v4];
   }

    @Override
    public V readFromBuffer(ByteBuffer param1, int param2, int param3) {
        if (param1.hasArray()) {
            return this.getBytes(0, param1.array(), param1.arrayOffset() + param1.position() + param2, param3);
        }
        return this.getFromBufferAt(0, param1, param2, param3);
    }

    @Override
    public V getSubsequence(String param1, int param2, int param3) {
        return this.getCharsAt(0, param1, param2, param3);
    }

   private final V getCharsAt(int param1, String param2, int param3, int param4) {
      int v5 = param3;

      for (int v6 = 0; v6 < param4; v6++) {
         int v7 = param2.charAt(v5++);
         int v8 = NON_ASCII_FLAGS[v7 & 127];
         char v10;
         if (v8 >= 0) {
            var v9 = (param1 << 5) + v8;
            v10 = this.keys[v9];
            if (v10 == 0) {
               break;
            }
         } else {
            var var11 = this.prefixTable == null ? null : this.prefixTable[param1];
            if (var11 == null) {
               break;
            }

            v10 = var11[v7];
            if (v10 == 0) {
               break;
            }
         }

         if (this.values[param1] != null) {
            var var12 = this.getCharsAt(v10, param2, param3 + v6 + 1, param4 - v6 - 1);
            if (var12 != null) {
               return (V)var12;
            }

            return this.valueArray[param1];
         }

         param1 = v10;
      }

      return this.valueArray[param1];
   }

   private final V getBytes(int param1, byte[] param2, int param3, int param4) {
      for (int v5 = 0; v5 < param4; v5++) {
         int v6 = param2[param3 + v5];
         int v7 = NON_ASCII_FLAGS[v6 & 127];
         char v9;
         if (v7 >= 0) {
            var v8 = (param1 << 5) + v7;
            v9 = this.keys[v8];
            if (v9 == 0) {
               break;
            }
         } else {
            var var10 = this.prefixTable == null ? null : this.prefixTable[param1];
            if (var10 == null) {
               break;
            }

            v9 = var10[v6];
            if (v9 == 0) {
               break;
            }
         }

         if (this.values[param1] != null) {
            var var11 = this.getBytes(v9, param2, param3 + v5 + 1, param4 - v5 - 1);
            if (var11 != null) {
               return (V)var11;
            }
            break;
         }

         param1 = v9;
      }

      return this.valueArray[param1];
   }

    private final V getFromBufferAt(int param1, ByteBuffer param2, int param3, int param4) {
        block9: {
            int v6;
            int v5;
            block8: {
                v5 = param2.position() + param3;
                v6 = 0;
                if (!true) break block8;
                if (v6 >= param4) return this.valueArray[param1];
                if (v5 >= param2.limit()) break block9;
            }
            do {
                int v10;
                byte v7;
                int v8;
                if ((v8 = NON_ASCII_FLAGS[(v7 = param2.get(v5++)) & 0x7F]) >= 0) {
                    int v9 = (param1 << 5) + v8;
                    v10 = this.keys[v9];
                    if (v10 == 0) {
                        return this.valueArray[param1];
                    }
                } else {
                    char[] v9 = this.prefixTable == null ? null : this.prefixTable[param1];
                    if (v9 == null) {
                        return this.valueArray[param1];
                    }
                    v10 = v9[v7];
                    if (v10 == 0) {
                        return this.valueArray[param1];
                    }
                    param1 = v10;
                }
                if (this.values[param1] != null) {
                    V v9 = this.getFromBufferAt(v10, param2, param3 + v6 + 1, param4 - v6 - 1);
                    if (v9 == null) return this.valueArray[param1];
                    return v9;
                }
                param1 = v10;
                ++v6;
                if (v6 >= param4) return this.valueArray[param1];
            } while (v5 < param2.limit());
        }
        return null;
    }

    public String toString() {
        int v1 = this.defaultChar;
        if (v1 == 0) {
            return "{}";
        }
        StringBuilder v2 = new StringBuilder();
        int v3 = 123;
        int v4 = 0;
        while (true) {
            if (v4 > v1) {
                v2.append('}');
                return v2.toString();
            }
            String v5 = this.values[v4];
            if (v5 != null) {
                v2.append((char)v3).append(v5).append('=').append(this.valueArray[v4]);
                v3 = 44;
            }
            ++v4;
        }
    }

    @Override
    public Set<String> keySet() {
        HashSet<String> v1 = new HashSet<String>();
        for (String v5 : this.values) {
            if (v5 == null) continue;
            v1.add(v5);
        }
        return v1;
    }

    @Override
    public boolean isEmpty() {
        if (this.defaultChar < this.values.length) return false;
        return true;
    }
}

