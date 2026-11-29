package com.preemptive.dasho;

import com.preemptive.dasho.TextCodec2;

public final class AlphabetLicenseKey
extends TextCodec2 {
    private String alphabet;
    private int bitsPerChar;
    private int[] charIndex = new int[256];

    public AlphabetLicenseKey(String param1, String param2, int param3, String param4) {
        super(param1, param2, param3);
        this.alphabet = param4;
        this.bitsPerChar = (int)Math.ceil(Math.log(param4.length()) / 0.6931471805599453);
        int v5 = 0;
        while (v5 < param4.length()) {
            this.charIndex[param4.charAt((int)v5)] = v5;
            ++v5;
        }
        return;
    }

    @Override
    public String getCharacterSetName() {
        return this.alphabet;
    }

    @Override
    public int getEncodingKind() {
        return this.bitsPerChar;
    }

    @Override
   public byte[] encode(String param1) {
      var v2 = new byte[(param1.length() * this.bitsPerChar + 1) / 8 + 1];
      int v3 = 0;
      int v4 = 0;

      for (int v5 = 0; v5 < param1.length(); v5++) {
         int v6 = param1.charAt(v5);
         int v7 = this.charIndex[v6];
         int v8 = 1;

         for (int v9 = 0; v9 < this.bitsPerChar; v9++) {
            int v10 = v8 & v7;
            v8 <<= 1;
            if (v10 > 0) {
               v2[v4] |= (byte)(1 << v3);
            }

            if (++v3 > 7) {
               v3 = 0;
               v4++;
            }
         }
      }

      return v2;
   }

    @Override
    public String decode(byte[] param1) {
        return this.decodeSlice(param1, 0, param1.length);
    }

   public String decodeSlice(byte[] param1, int param2, int param3) {
      if (param2 >= 0 && param3 >= 0 && param2 + param3 <= param1.length) {
         var v4 = new char[((param3 << 3) + 1) / this.bitsPerChar];
         int v5 = 0;
         int v6 = 0;
         int v7 = 0;

         for (int v8 = param2; v8 < param2 + param3; v8++) {
            for (int v9 = 0; v9 < 8; v9++) {
               int v10 = param1[v8] & 1 << v9;
               if (v10 > 0) {
                  v7 |= 1 << v5;
               }

               if (++v5 >= this.bitsPerChar) {
                  v4[v6++] = this.alphabet.charAt(v7);
                  v7 = 0;
                  v5 = 0;
               }
            }
         }

         return new String(v4);
      } else {
         throw new RuntimeException("Can't decode to string. Bad startByte " + param2 + " or length " + param3);
      }
   }

    @Override
    public int getMaxEncodedLength(String param1) {
        int v2 = param1.length();
        for (int v3 = 0; v3 < v2; ++v3) {
            if (this.alphabet.indexOf(param1.charAt(v3)) != -1) continue;
            return v3;
        }
        return -1;
    }
}

