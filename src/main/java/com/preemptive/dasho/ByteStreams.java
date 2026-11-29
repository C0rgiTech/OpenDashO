package com.preemptive.dasho;

import com.preemptive.dasho.BZip2BlockDecoder;
import com.preemptive.dasho.Preconditions;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayDeque;
import java.util.Deque;

public final class ByteStreams {
    private static final OutputStream NULL_OUTPUT_STREAM = new OutputStream(){

        @Override
        public void write(int param1) {
        }

        @Override
        public void write(byte[] param1) {
            Preconditions.checkNotNull(param1);
        }

        @Override
        public void write(byte[] param1, int param2, int param3) {
            Preconditions.checkNotNull(param1);
        }

        public String toString() {
            return "ByteStreams.nullOutputStream()";
        }
    };

    public static byte[] createBuffer() {
        return new byte[8192];
    }

   private static byte[] toByteArray(InputStream param0, Deque<byte[]> param1, int param2) throws IOException {
      for (int v3 = 8192; param2 < 2147483639; v3 = BZip2BlockDecoder.decodeBits(v3, 2)) {
         var v4 = new byte[Math.min(v3, 2147483639 - param2)];
         param1.add(v4);
         int v5 = 0;

         while (v5 < v4.length) {
            int v6 = param0.read(v4, v5, v4.length - v5);
            if (v6 == -1) {
               return combineBuffers(param1, param2);
            }

            v5 += v6;
            param2 += v6;
         }
      }

      if (param0.read() == -1) {
         return combineBuffers(param1, 2147483639);
      } else {
         throw new OutOfMemoryError("input is too large to fit in a byte array");
      }
   }

    private static byte[] combineBuffers(Deque<byte[]> param0, int param1) {
        int v5;
        byte[] v2 = new byte[param1];
        for (int v3 = param1; v3 > 0; v3 -= v5) {
            byte[] v4 = param0.removeFirst();
            v5 = Math.min(v3, v4.length);
            int v6 = param1 - v3;
            System.arraycopy(v4, 0, v2, v6, v5);
        }
        return v2;
    }

    public static byte[] readAllBytes(InputStream param0) throws IOException {
        Preconditions.checkNotNull(param0);
        return ByteStreams.toByteArray(param0, new ArrayDeque<byte[]>(20), 0);
    }

    public static void readFully(InputStream param0, byte[] param1) throws IOException {
        ByteStreams.read(param0, param1, 0, param1.length);
    }

    public static void read(InputStream param0, byte[] param1, int param2, int param3) throws IOException {
        int v4 = ByteStreams.readIntoBuffer(param0, param1, param2, param3);
        if (v4 != param3) {
            throw new EOFException("reached end of stream after reading " + v4 + " bytes; " + param3 + " bytes expected");
        }
    }

    public static void skipFully(InputStream param0, long param1) throws IOException {
        long v3 = ByteStreams.skip(param0, param1);
        if (v3 < param1) {
            throw new EOFException("reached end of stream after skipping " + v3 + " bytes; " + param1 + " bytes expected");
        }
    }

    public static long skip(InputStream param0, long param1) throws IOException {
        int v10;
        long v6;
        long v8;
        long v3 = 0L;
        byte[] v5 = ByteStreams.createBuffer();
        while (v3 < param1 && ((v8 = ByteStreams.skipBytes(param0, v6 = param1 - v3)) != 0L || (v8 = (long)param0.read(v5, 0, v10 = (int)Math.min(v6, (long)v5.length))) != -1L)) {
            v3 += v8;
        }
        return v3;
    }

    private static long skipBytes(InputStream param0, long param1) throws IOException {
        int v3 = param0.available();
        if (v3 == 0) {
            return 0L;
        }
        long l = param0.skip(Math.min((long)v3, param1));
        return l;
    }

    public static int readIntoBuffer(InputStream param0, byte[] param1, int param2, int param3) throws IOException {
        int v4;
        block4: {
            int v5;
            block3: {
                Preconditions.checkNotNull(param0);
                Preconditions.checkNotNull(param1);
                if (param3 < 0) {
                    throw new IndexOutOfBoundsException("len is negative");
                }
                v4 = 0;
                if (!true) break block3;
                if (v4 >= param3) return v4;
                if ((v5 = param0.read(param1, param2 + v4, param3 - v4)) == -1) break block4;
            }
            do {
                v4 += v5;
                if (v4 >= param3) return v4;
            } while ((v5 = param0.read(param1, param2 + v4, param3 - v4)) != -1);
        }
        return v4;
    }
}

