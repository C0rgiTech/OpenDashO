package com.preemptive.dasho.bytecode.constantpool;

import com.preemptive.dasho.support.io.BufferedTokenWriter;
import com.preemptive.dasho.support.http.server.HttpOutput;
import java.io.IOException;

public class Utf8Writer
extends BufferedTokenWriter {
    public int pendingChar = 0;

    public Utf8Writer(HttpOutput param1) {
        super(param1);
    }

    @Override
   public void write(char[] param1, int param2, int param3) throws IOException {
      var v4 = this.outputStream;

      while (param3 > 0) {
         this.tokenFormatter.reset();
         int v5 = Math.min(param3, 512);
         var v6 = this.tokenFormatter.getBuffer();
         int v7 = this.tokenFormatter.getCount();
         if (v7 + v5 > v6.length) {
            v5 = v6.length - v7;
         }

         for (int v8 = 0; v8 < v5; v8++) {
            int v9 = param1[param2 + v8];
            if (this.pendingChar == 0) {
               if (Character.isHighSurrogate((char)v9)) {
                  this.pendingChar = v9;
                  continue;
               }
            } else if (Character.isLowSurrogate((char)v9)) {
               v9 = Character.toCodePoint((char)this.pendingChar, (char)v9);
            } else {
               v9 = this.pendingChar;
               this.pendingChar = 0;
               v8 += -1;
            }

            if ((v9 & -128) == 0) {
               if (v7 >= v6.length) {
                  v5 = v8;
                  break;
               }

               v6[v7++] = (byte)v9;
            } else {
               if ((v9 & -2048) == 0) {
                  if (v7 + 2 > v6.length) {
                     v5 = v8;
                     break;
                  }

                  v6[v7++] = (byte)(192 | v9 >> 6);
                  v6[v7++] = (byte)(128 | v9 & 63);
               } else if ((v9 & -65536) == 0) {
                  if (v7 + 3 > v6.length) {
                     v5 = v8;
                     break;
                  }

                  v6[v7++] = (byte)(224 | v9 >> 12);
                  v6[v7++] = (byte)(128 | v9 >> 6 & 63);
                  v6[v7++] = (byte)(128 | v9 & 63);
               } else if ((v9 & -14680064) == 0) {
                  if (v7 + 4 > v6.length) {
                     v5 = v8;
                     break;
                  }

                  v6[v7++] = (byte)(240 | v9 >> 18);
                  v6[v7++] = (byte)(128 | v9 >> 12 & 63);
                  v6[v7++] = (byte)(128 | v9 >> 6 & 63);
                  v6[v7++] = (byte)(128 | v9 & 63);
               } else if ((v9 & -201326592) == 0) {
                  if (v7 + 5 > v6.length) {
                     v5 = v8;
                     break;
                  }

                  v6[v7++] = (byte)(248 | v9 >> 24);
                  v6[v7++] = (byte)(128 | v9 >> 18 & 63);
                  v6[v7++] = (byte)(128 | v9 >> 12 & 63);
                  v6[v7++] = (byte)(128 | v9 >> 6 & 63);
                  v6[v7++] = (byte)(128 | v9 & 63);
               } else if ((v9 & -2147483648) == 0) {
                  if (v7 + 6 > v6.length) {
                     v5 = v8;
                     break;
                  }

                  v6[v7++] = (byte)(252 | v9 >> 30);
                  v6[v7++] = (byte)(128 | v9 >> 24 & 63);
                  v6[v7++] = (byte)(128 | v9 >> 18 & 63);
                  v6[v7++] = (byte)(128 | v9 >> 12 & 63);
                  v6[v7++] = (byte)(128 | v9 >> 6 & 63);
                  v6[v7++] = (byte)(128 | v9 & 63);
               } else {
                  v6[v7++] = 63;
               }

               this.pendingChar = 0;
               if (v7 == v6.length) {
                  v5 = v8 + 1;
                  break;
               }
            }
         }

         this.tokenFormatter.setCount(v7);
         this.tokenFormatter.writeTo(v4);
         param3 -= v5;
         param2 += v5;
      }
   }
}
