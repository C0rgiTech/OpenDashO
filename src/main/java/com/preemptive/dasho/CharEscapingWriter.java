package com.preemptive.dasho;

import com.preemptive.dasho.BufferedTokenWriter;
import com.preemptive.dasho.HttpOutput;
import java.io.IOException;

public class CharEscapingWriter
extends BufferedTokenWriter {
    public CharEscapingWriter(HttpOutput param1) {
        super(param1);
    }

    @Override
   public void write(char[] param1, int param2, int param3) throws IOException {
      var v4 = this.outputStream;
      if (param3 == 1) {
         int var10 = param1[param2];
         v4.write(var10 < 256 ? var10 : 63);
      } else {
         while (param3 > 0) {
            this.tokenFormatter.reset();
            int v5 = Math.min(param3, 512);
            var v6 = this.tokenFormatter.getBuffer();
            int v7 = this.tokenFormatter.getCount();
            if (v5 > v6.length - v7) {
               v5 = v6.length - v7;
            }

            for (int v8 = 0; v8 < v5; v8++) {
               int v9 = param1[param2 + v8];
               v6[v7++] = (byte)(v9 < 256 ? v9 : 63);
            }

            if (v7 >= 0) {
               this.tokenFormatter.setCount(v7);
            }

            this.tokenFormatter.writeTo(v4);
            param3 -= v5;
            param2 += v5;
         }
      }
   }
}

