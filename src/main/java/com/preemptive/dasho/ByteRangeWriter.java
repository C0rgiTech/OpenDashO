package com.preemptive.dasho;

import com.preemptive.dasho.ByteRangeCopier;
import com.preemptive.dasho.StreamRedirector;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class ByteRangeWriter
implements ByteRangeCopier {
    private final ByteRange range;
    private boolean closed = false;
    private InputStream input;
    private long written;

    public ByteRangeWriter(ByteRange param1) {
        this.range = param1;
    }

    @Override
    public void close() throws IOException {
        this.closed = true;
        if (this.input != null) {
            this.input.close();
        }
    }

    @Override
   public void writeRangeTo(OutputStream param1, long param2, long param4) throws IOException {
      if (this.closed) {
         throw new IOException("RangeWriter is closed");
      } else {
         if (this.input == null) {
            this.input = this.range.getInputStream();
            this.written = 0L;
         }

         if (param2 < this.written) {
            this.input.close();
            this.input = this.range.getInputStream();
            this.written = 0L;
         }

         if (this.written < param2) {
            long v6 = this.written;
            int v8 = 3;

            while (v8 > 0 && v6 < param2) {
               long v9 = this.input.skip(param2 - v6);
               if (v9 == 0L) {
                  v8 += -1;
               } else {
                  if (v9 <= 0L) {
                     throw new IOException("EOF reached before InputStream skip destination");
                  }

                  v6 += v9;
                  v8 = 3;
               }
            }

            if (v8 <= 0) {
               throw new IOException("No progress made to reach InputStream skip position " + (param2 - this.written));
            }

            this.written = param2;
         }

         StreamRedirector.copyWithTimeout(this.input, param1, param4);
         this.written += param4;
      }
   }

    public static interface ByteRange {
        public InputStream getInputStream() throws IOException;
    }
}

