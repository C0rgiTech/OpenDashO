package com.preemptive.dasho.support.text;

import com.preemptive.dasho.support.crypto.HexFormatter;
import com.preemptive.dasho.annotations.NonNull;
import javax.annotation.Nullable;

public final class CharDecoder {
    private static final ThreadLocal<char[]> CHAR_BUFFER = new ThreadLocal<char[]>(){

        @Override
        public char[] initialValue() {
            return new char[256];
        }
    };

   public static String decode(@NonNull byte[] param0, int param1, int param2, @Nullable int[] param3) {
      var v4 = CHAR_BUFFER.get();
      if (v4 == null || v4.length < param2) {
         v4 = new char[param2];
         CHAR_BUFFER.set(v4);
      }

      int v5 = 0;

      int v6;
      for (v6 = param1; param2 > 0; param2 += -1) {
         int v7 = param0[v6] & 255;
         char v8;
         switch (v7 >> 4) {
            case 0:
            case 1:
            case 2:
            case 3:
            case 4:
            case 5:
            case 6:
            case 7:
               if (v7 == 0) {
                  return toHex(v7, v6);
               }

               v8 = (char)v7;
               v6++;
               break;
            case 8:
            case 9:
            case 10:
            case 11:
            default:
               return toHex(v7, v6);
            case 12:
            case 13:
               int var12 = param0[v6 + 1] & 255;
               if ((var12 & 192) != 128) {
                  return toHex(var12, v6 + 1);
               }

               int var13 = (v7 & 31) << 6 | var12 & 63;
               if (var13 != 0 && var13 < 128) {
                  return toHex(var12, v6 + 1);
               }

               v8 = (char)var13;
               v6 += 2;
               break;
            case 14:
               int v9 = param0[v6 + 1] & 255;
               if ((v9 & 192) != 128) {
                  return toHex(v9, v6 + 1);
               }

               int v10 = param0[v6 + 2] & 255;
               if ((v10 & 192) != 128) {
                  return toHex(v10, v6 + 2);
               }

               int v11 = (v7 & 15) << 12 | (v9 & 63) << 6 | v10 & 63;
               if (v11 < 2048) {
                  return toHex(v10, v6 + 2);
               }

               v8 = (char)v11;
               v6 += 3;
         }

         v4[v5] = v8;
         v5++;
      }

      if (param3 != null && param3.length > 0) {
         param3[0] = v6 - param1;
         param3[0] = v6 - param1;
      }

      return new String(v4, 0, v5);
   }

    private static String toHex(int param0, int param1) {
        throw new IllegalArgumentException("bad utf-8 byte " + HexFormatter.toHex2(param0) + " at offset " + HexFormatter.toHex8(param1));
    }
}
