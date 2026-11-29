package com.preemptive.dasho;

import com.preemptive.dasho.StringTransformer;

public abstract class SurrogatePairHelper
implements StringTransformer {
    private static final ThreadLocal<char[]> BUFFER = new ThreadLocal<char[]>(){

        @Override
        public char[] initialValue() {
            return new char[1024];
        }
    };

    public abstract char[] escapeOctet(int var1);

   public int nextEscapeIndex(CharSequence param1, int param2, int param3) {
      int v4 = param2;

      while (v4 < param3) {
         int v5 = validCodePointAt(param1, v4, param3);
         if (v5 < 0 || this.escapeOctet(v5) != null) {
            break;
         }

         v4 += Character.isSupplementaryCodePoint(v5) ? 2 : 1;
      }

      return v4;
   }

    @Override
    public String escapeSurrogates(String param1) {
        String string;
        int v2 = param1.length();
        int v3 = this.nextEscapeIndex(param1, 0, v2);
        if (v3 == v2) {
            string = param1;
            return string;
        }
        string = this.toValidIndex(param1, v3);
        return string;
    }

    public final String toValidIndex(String param1, int param2) {
        int v3 = param1.length();
        char[] v4 = BUFFER.get();
        int v5 = 0;
        int v6 = 0;
        while (true) {
            int v7;
            if (param2 < v3) {
                v7 = SurrogatePairHelper.validCodePointAt(param1, param2, v3);
                if (v7 < 0) {
                    throw new IllegalArgumentException("Trailing high surrogate at end of input");
                }
            } else {
                v7 = v3 - v6;
                if (v7 <= 0) return new String(v4, 0, v5);
                int v8 = v5 + v7;
                if (v4.length < v8) {
                    v4 = SurrogatePairHelper.copyChars(v4, v5, v8);
                }
                param1.getChars(v6, v3, v4, v5);
                v5 = v8;
                return new String(v4, 0, v5);
            }
            char[] v8 = this.escapeOctet(v7);
            if (v8 != null) {
                int v9 = param2 - v6;
                int v10 = v5 + v9 + v8.length;
                if (v4.length < v10) {
                    int v11 = v10 + (v3 - param2) + 32;
                    v4 = SurrogatePairHelper.copyChars(v4, v5, v11);
                }
                if (v9 > 0) {
                    param1.getChars(v6, param2, v4, v5);
                    v5 += v9;
                }
                if (v8.length > 0) {
                    System.arraycopy(v8, 0, v4, v5, v8.length);
                    v5 += v8.length;
                }
            }
            v6 = param2 + (Character.isSupplementaryCodePoint(v7) ? 2 : 1);
            param2 = this.nextEscapeIndex(param1, v6, v3);
        }
    }

    public static final int validCodePointAt(CharSequence param0, int param1, int param2) {
        char v3;
        if (param1 >= param2) throw new IndexOutOfBoundsException("Index exceeds specified range");
        if ((v3 = param0.charAt(param1++)) < '\ud800') return v3;
        if (v3 > '\udfff') {
            return v3;
        }
        if (v3 > '\udbff') throw new IllegalArgumentException("Unexpected low surrogate character '" + v3 + "' with value " + v3 + " at index " + (param1 - 1));
        if (param1 != param2) {
            char v4 = param0.charAt(param1);
            if (!Character.isLowSurrogate(v4)) throw new IllegalArgumentException("Expected low surrogate but got char '" + v4 + "' with value " + v4 + " at index " + param1);
            return Character.toCodePoint(v3, v4);
        }
        return -v3;
    }

    private static final char[] copyChars(char[] param0, int param1, int param2) {
        char[] v3 = new char[param2];
        if (param1 > 0) {
            System.arraycopy(param0, 0, v3, 0, param1);
        }
        return v3;
    }
}

