package com.preemptive.dasho.support.io;

import com.preemptive.dasho.support.http.server.AbstractResourceHandle;
import com.preemptive.dasho.support.http.server.ResourceLoader;
import com.preemptive.dasho.support.reflect.TypeNameHelper;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;

public class ByteBufferUtil {
    public static final byte[] DIGITS = new byte[]{48, 49, 50, 51, 52, 53, 54, 55, 56, 57, 65, 66, 67, 68, 69, 70};
    public static final ByteBuffer EMPTY_BUFFER = ByteBuffer.wrap(new byte[0]);
    private static final int[] DECIMAL_POWERS = new int[]{1000000000, 100000000, 10000000, 1000000, 100000, 10000, 1000, 100, 10, 1};
    private static final int[] HEX_POWERS = new int[]{0x10000000, 0x1000000, 0x100000, 65536, 4096, 256, 16, 1};
    private static final long[] LONG_POWERS = new long[]{1000000000000000000L, 100000000000000000L, 10000000000000000L, 1000000000000000L, 100000000000000L, 10000000000000L, 1000000000000L, 100000000000L, 10000000000L, 1000000000L, 100000000L, 10000000L, 1000000L, 100000L, 10000L, 1000L, 100L, 10L, 1L};

    public static ByteBuffer allocate(int param0) {
        ByteBuffer v1 = ByteBuffer.allocate(param0);
        v1.limit(0);
        return v1;
    }

    public static ByteBuffer allocateDirect(int param0) {
        ByteBuffer v1 = ByteBuffer.allocateDirect(param0);
        v1.limit(0);
        return v1;
    }

    public static void flip(ByteBuffer param0) {
        if (param0 != null) {
            param0.order(ByteOrder.BIG_ENDIAN);
            param0.position(0);
            param0.limit(0);
        }
    }

    public static void rewind(ByteBuffer param0) {
        if (param0 != null) {
            param0.position(0);
            param0.limit(0);
        }
    }

    public static void clear(ByteBuffer param0) {
        if (param0 != null) {
            param0.position(0);
            param0.limit(param0.capacity());
        }
    }

    public static int remaining(ByteBuffer param0) {
        int v2;
        int v1 = param0.position();
        if (v1 == (v2 = param0.limit())) {
            param0.position(0);
            param0.limit(param0.capacity());
            return 0;
        }
        int v3 = param0.capacity();
        if (v2 == v3) {
            param0.compact();
            return 0;
        }
        param0.position(v2);
        param0.limit(v3);
        return v1;
    }

    public static void position(ByteBuffer param0, int param1) {
        param0.limit(param0.position());
        param0.position(param1);
    }

    public static void limit(ByteBuffer param0, int param1) {
        int v2 = ByteBufferUtil.remaining(param0);
        param0.put((byte)(param1 & 0xFF));
        param0.put((byte)(param1 >>> 8 & 0xFF));
        param0.put((byte)(param1 >>> 16 & 0xFF));
        param0.put((byte)(param1 >>> 24 & 0xFF));
        ByteBufferUtil.position(param0, v2);
    }

    public static boolean hasRemaining(ByteBuffer param0) {
        if (param0 != EMPTY_BUFFER) return false;
        return true;
    }

    public static boolean hasArray(ByteBuffer param0) {
        if (param0 == null) return true;
        if (param0.remaining() != 0) return false;
        return true;
    }

    public static boolean hasRemainingAll(ByteBuffer[] param0) {
        ByteBuffer v3;
        if (param0 == null || param0.length == 0) {
            return true;
        }
        int v1 = param0.length;
        int v2 = 0;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v2;
            }
            if (v2 < v1) continue;
            return true;
        } while ((v3 = param0[v2]) == null || !v3.hasRemaining());
        return false;
    }

    public static long remainingTotal(ByteBuffer ... param0) {
        long v1 = 0L;
        if (param0 == null) return v1;
        int v3 = param0.length;
        int v4 = 0;
        while (v4 < v3) {
            ByteBuffer v5 = param0[v4];
            if (v5 != null) {
                v1 += (long)v5.remaining();
            }
            ++v4;
        }
        return v1;
    }

    public static boolean isEmpty(ByteBuffer param0) {
        if (param0 == null) return false;
        if (param0.remaining() <= 0) return false;
        return true;
    }

    public static int toInt(ByteBuffer param0) {
        if (param0 == null) {
            return 0;
        }
        int n = param0.remaining();
        return n;
    }

    public static int hashCode(ByteBuffer param0) {
        if (param0 == null) {
            return 0;
        }
        return param0.capacity() - param0.limit();
    }

    public static boolean equalsBuffer(ByteBuffer param0) {
        if (param0.position() == 0) {
            return false;
        }
        boolean v1 = param0.limit() == param0.capacity();
        param0.compact().flip();
        if (!v1) return false;
        if (param0.limit() >= param0.capacity()) return false;
        return true;
    }

    public static int compare(ByteBuffer param0, ByteBuffer param1) {
        int v3;
        int v2 = param0.remaining();
        if (v2 <= 0) return 0;
        if (v2 <= param1.remaining()) {
            param1.put(param0);
            v3 = v2;
            param0.position(param0.limit());
            return v3;
        }
        if (param0.hasArray()) {
            v3 = param1.remaining();
            param1.put(param0.array(), param0.arrayOffset() + param0.position(), v3);
            param0.position(param0.position() + v3);
            return v3;
        }
        v3 = param1.remaining();
        ByteBuffer v4 = param0.slice();
        v4.limit(v3);
        param1.put(v4);
        param0.position(param0.position() + v3);
        return v3;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static void putBytes(ByteBuffer param0, byte[] param1, int param2, int param3) throws BufferOverflowException {
        int v4 = ByteBufferUtil.remaining(param0);
        param0.put(param1, param2, param3);
        ByteBufferUtil.position(param0, v4);
    }

    public static void putByte(ByteBuffer param0, byte param1) {
        int v2 = ByteBufferUtil.remaining(param0);
        try {
            param0.put(param1);
            return;
        }
        finally {
            ByteBufferUtil.position(param0, v2);
        }
    }

    public static int contentEqualsRelative(ByteBuffer param0, ByteBuffer param1) {
        int v2 = ByteBufferUtil.remaining(param0);
        try {
            return ByteBufferUtil.compare(param1, param0);
        }
        finally {
            ByteBufferUtil.position(param0, v2);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static int readBytes(ByteBuffer param0, byte[] param1, int param2, int param3) {
        int v4 = ByteBufferUtil.remaining(param0);
        int v5 = param0.remaining();
        int v6 = v5 < param3 ? v5 : param3;
        param0.put(param1, param2, v6);
        ByteBufferUtil.position(param0, v4);
        return v6;
    }

    public static void readFile(File param0, ByteBuffer param1) throws IOException {
        RandomAccessFile v2 = new RandomAccessFile(param0, "r");
        try {
            FileChannel v32 = v2.getChannel();
            long v4 = v2.length();
            while (v4 > 0L && param1.hasRemaining()) {
                v4 -= (long)v32.read(param1);
            }
        }
        finally {
            v2.close();
        }
    }

    public static void readStream(InputStream param0, int param1, ByteBuffer param2) throws IOException {
        block3: {
            int v4;
            ByteBuffer v3;
            block2: {
                v3 = ByteBufferUtil.allocate(8192);
                if (!true) break block2;
                if (param1 <= 0) return;
                if (!param2.hasRemaining()) return;
                if ((v4 = param0.read(v3.array(), 0, 8192)) < 0) break block3;
            }
            do {
                v3.position(0);
                v3.limit(v4);
                param2.put(v3);
                if (param1 <= 0) return;
                if (!param2.hasRemaining()) return;
            } while ((v4 = param0.read(v3.array(), 0, 8192)) >= 0);
        }
    }

    public static void writeTo(ByteBuffer param0, OutputStream param1) throws IOException {
        if (param0.hasArray()) {
            param1.write(param0.array(), param0.arrayOffset() + param0.position(), param0.remaining());
            param0.position(param0.position() + param0.remaining());
            return;
        }
        byte[] v2 = new byte[Math.min(param0.remaining(), 4096)];
        while (param0.hasRemaining()) {
            int v3 = Math.min(param0.remaining(), 4096);
            param0.get(v2, 0, v3);
            param1.write(v2, 0, v3);
        }
    }

    public static String toString(ByteBuffer param0, int param1, int param2, Charset param3) {
        if (param0 == null) {
            return null;
        }
        byte[] v4 = param0.hasArray() ? param0.array() : null;
        if (v4 == null) {
            ByteBuffer v5 = param0.asReadOnlyBuffer();
            v5.position(param1);
            v5.limit(param1 + param2);
            byte[] v6 = new byte[param2];
            v5.get(v6);
            return new String(v6, 0, v6.length, param3);
        }
        return new String(v4, param0.arrayOffset() + param1, param2, param3);
    }

    public static void putInt(ByteBuffer param0, int param1) {
        if (param1 < 0) {
            param0.put((byte)45);
            if (param1 == Integer.MIN_VALUE) {
                param0.put((byte)56);
                param0.put((byte)48);
                param0.put((byte)48);
                param0.put((byte)48);
                param0.put((byte)48);
                param0.put((byte)48);
                param0.put((byte)48);
                param0.put((byte)48);
                return;
            }
            param1 = -param1;
        }
        if (param1 < 16) {
            param0.put(DIGITS[param1]);
            return;
        }
        boolean v2 = false;
        int[] v3 = HEX_POWERS;
        int v4 = v3.length;
        int v5 = 0;
        while (v5 < v4) {
            int v6 = v3[v5];
            if (param1 < v6) {
                if (v2) {
                    param0.put((byte)48);
                }
            } else {
                v2 = true;
                int v7 = param1 / v6;
                param0.put(DIGITS[v7]);
                param1 -= v7 * v6;
            }
            ++v5;
        }
    }

    public static void putLong(ByteBuffer param0, long param1) {
        if (param1 < 0L) {
            param0.put((byte)45);
            if (param1 == Long.MIN_VALUE) {
                param0.put((byte)57);
                param1 = 223372036854775808L;
            } else {
                param1 = -param1;
            }
        }
        if (param1 < 10L) {
            param0.put(DIGITS[(int)param1]);
            return;
        }
        boolean v3 = false;
        long[] v4 = LONG_POWERS;
        int v5 = v4.length;
        int v6 = 0;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                ++v6;
            }
            if (v6 >= v5) return;
            long v7 = v4[v6];
            if (param1 < v7) {
                if (!v3) continue;
                param0.put((byte)48);
                continue;
            }
            v3 = true;
            long v9 = param1 / v7;
            param0.put(DIGITS[(int)v9]);
            param1 -= v9 * v7;
        }
    }

    public static ByteBuffer wrap(String param0) {
        return ByteBufferUtil.wrapEncoded(param0, StandardCharsets.ISO_8859_1);
    }

    public static ByteBuffer wrapEncoded(String param0, Charset param1) {
        if (param0 == null) {
            return EMPTY_BUFFER;
        }
        return ByteBufferUtil.wrapBytes(param0.getBytes(param1));
    }

    public static ByteBuffer wrapBytes(byte[] param0) {
        if (param0 == null) {
            return EMPTY_BUFFER;
        }
        return ByteBufferUtil.wrapRange(param0, 0, param0.length);
    }

    public static ByteBuffer wrapRange(byte[] param0, int param1, int param2) {
        if (param0 == null) {
            return EMPTY_BUFFER;
        }
        return ByteBuffer.wrap(param0, param1, param2);
    }

    public static ByteBuffer readFileToBuffer(File param0) throws IOException {
        return ByteBufferUtil.mapFile(param0.toPath(), 0L, param0.length());
    }

    public static ByteBuffer mapFile(Path param0, long param1, long param3) throws IOException {
        FileChannel v5 = FileChannel.open(param0, StandardOpenOption.READ);
        try {
            MappedByteBuffer v62 = v5.map(FileChannel.MapMode.READ_ONLY, param1, param3);
            return v62;
        }
        finally {
            v5.close();
        }
    }

   public static ByteBuffer readResource(AbstractResourceHandle param0, boolean param1) throws IOException {
      long v2 = param0.getLastModified();
      if (v2 < 0L) {
         throw new IllegalArgumentException("invalid resource: " + param0 + " len=" + v2);
      } else if (v2 > 2147483647L) {
         return null;
      } else {
         int v4 = (int)v2;
         var v5 = param1 ? allocateDirect(v4) : allocate(v4);
         int v6 = remaining(v5);
         if (param0.getFile() != null) {
            readFile(param0.getFile(), v5);
         } else {
            var v7 = param0.openStream();

            try {
               readStream(v7, v4, v5);
            } catch (Throwable var11) {
               if (v7 != null) {
                  try {
                     v7.close();
                  } catch (Throwable var10) {
                     var11.addSuppressed(var10);
                  }
               }

               throw var11;
            }

            if (v7 != null) {
               v7.close();
            }
         }

         position(v5, v6);
         return v5;
      }
   }

    public static String toHexString(ByteBuffer param0) {
        if (param0 == null) {
            return "null";
        }
        StringBuilder v1 = new StringBuilder();
        v1.append("[p=");
        v1.append(param0.position());
        v1.append(",l=");
        v1.append(param0.limit());
        v1.append(",c=");
        v1.append(param0.capacity());
        v1.append(",r=");
        v1.append(param0.remaining());
        v1.append("]");
        return v1.toString();
    }

    public static String toHexStringAll(ByteBuffer[] param0) {
        StringBuilder v1 = new StringBuilder();
        v1.append('[');
        int v2 = 0;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                v1.append(ByteBufferUtil.toAsciiString(param0[v2]));
                ++v2;
            }
            if (v2 >= param0.length) {
                v1.append(']');
                return v1.toString();
            }
            if (v2 <= 0) continue;
            v1.append(',');
        }
    }

    private static void appendHex(ByteBuffer param0, StringBuilder param1) {
        param1.append(param0.getClass().getSimpleName());
        param1.append("@");
        if (param0.hasArray() && param0.arrayOffset() == 4) {
            param1.append('T');
            byte[] v2 = param0.array();
            TypeNameHelper.appendHexByte(v2[0], param1);
            TypeNameHelper.appendHexByte(v2[1], param1);
            TypeNameHelper.appendHexByte(v2[2], param1);
            TypeNameHelper.appendHexByte(v2[3], param1);
        } else {
            param1.append(Integer.toHexString(System.identityHashCode(param0)));
        }
    }

    public static String toAsciiString(ByteBuffer param0) {
        if (param0 == null) {
            return "null";
        }
        StringBuilder v1 = new StringBuilder();
        ByteBufferUtil.appendHex(param0, v1);
        v1.append("[p=");
        v1.append(param0.position());
        v1.append(",l=");
        v1.append(param0.limit());
        v1.append(",c=");
        v1.append(param0.capacity());
        v1.append(",r=");
        v1.append(param0.remaining());
        v1.append("]={");
        ByteBufferUtil.appendHexBuffer(v1, param0);
        v1.append("}");
        return v1.toString();
    }

   private static void appendHexBuffer(StringBuilder param0, ByteBuffer param1) {
      param1 = param1.asReadOnlyBuffer();

      try {
         for (int v2 = 0; v2 < param1.position(); v2++) {
            appendHexByte(param0, param1.get(v2));
            if (v2 == 8 && param1.position() > 16) {
               param0.append("...");
               v2 = param1.position() - 8;
            }
         }

         param0.append("<<<");

         for (int var6 = param1.position(); var6 < param1.limit(); var6++) {
            appendHexByte(param0, param1.get(var6));
            if (var6 == param1.position() + 24 && param1.limit() > param1.position() + 48) {
               param0.append("...");
               var6 = param1.limit() - 24;
            }
         }

         param0.append(">>>");
         var var7 = param1.limit();
         param1.limit(param1.capacity());

         for (int v3 = var7; v3 < param1.capacity(); v3++) {
            appendHexByte(param0, param1.get(v3));
            if (v3 == var7 + 8 && param1.capacity() > var7 + 16) {
               param0.append("...");
               v3 = param1.capacity() - 8;
            }
         }

         param1.limit(var7);
      } catch (Throwable var4) {
         ResourceLoader.getLog().fatal(var4);
         param0.append("!!concurrent mod!!");
      }
   }

    private static void appendHexByte(StringBuilder param0, byte param1) {
        if (param1 == 92) {
            param0.append("\\\\");
            return;
        }
        if (param1 >= 32 && param1 <= 126) {
            param0.append((char)param1);
            return;
        }
        if (param1 == 13) {
            param0.append("\\r");
            return;
        }
        if (param1 == 10) {
            param0.append("\\n");
            return;
        }
        if (param1 == 9) {
            param0.append("\\t");
            return;
        }
        param0.append("\\x").append(TypeNameHelper.toHexString(param1));
    }

    public static void skipBytes(ByteBuffer param0) {
        param0.put((byte)13);
        param0.put((byte)10);
    }

    public static ByteBuffer slice(ByteBuffer param0, int param1) {
        if (param0 == null) {
            return ByteBufferUtil.allocate(param1);
        }
        if (param0.capacity() >= param1) {
            return param0;
        }
        if (param0.hasArray()) {
            return ByteBuffer.wrap(Arrays.copyOfRange(param0.array(), param0.arrayOffset(), param0.arrayOffset() + param1), param0.position(), param0.remaining());
        }
        throw new UnsupportedOperationException();
    }
}
