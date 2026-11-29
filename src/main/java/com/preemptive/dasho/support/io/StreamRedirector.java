package com.preemptive.dasho.support.io;

import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.http.server.ResourceLoader;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.Reader;
import java.io.Writer;

public class StreamRedirector {
    private static final Logger timeout = ResourceLoader.getLogger(StreamRedirector.class);
    public static final byte[] buffer = new byte[]{13, 10};
    private static CapturingOutputStream capturingStream = new CapturingOutputStream();
    private static CapturingInputStream capturingInput = new CapturingInputStream();
    private static CapturingWriter capturingWriter = new CapturingWriter();
    private static PrintWriter writer = new PrintWriter(capturingWriter);

    public static void copy(InputStream param0, OutputStream param1) throws IOException {
        StreamRedirector.copyWithTimeout(param0, param1, -1L);
    }

    public static void copyWithTimeout(InputStream param0, OutputStream param1, long param2) throws IOException {
        byte[] v4 = new byte[65536];
        if (param2 >= 0L) {
            while (param2 > 0L) {
                int v5;
                if (param2 < 65536L) {
                    v5 = param0.read(v4, 0, (int)param2);
                } else {
                    v5 = param0.read(v4, 0, 65536);
                }
                if (v5 == -1) {
                    break;
                }
                param2 -= (long)v5;
                param1.write(v4, 0, v5);
            }
        } else {
            while (true) {
                int v5 = param0.read(v4, 0, 65536);
                if (v5 == -1) {
                    break;
                }
                param1.write(v4, 0, v5);
            }
        }
    }

   public static void copyTextWithTimeout(Reader param0, Writer param1, long param2) throws IOException {
      var v4 = new char[65536];
      if (param2 >= 0L) {
         while (param2 > 0L) {
            int var8;
            if (param2 < 65536L) {
               var8 = param0.read(v4, 0, (int)param2);
            } else {
               var8 = param0.read(v4, 0, 65536);
            }

            if (var8 == -1) {
               break;
            }

            param2 -= var8;
            param1.write(v4, 0, var8);
         }
      } else if (param1 instanceof PrintWriter) {
         var v6 = (PrintWriter)param1;

         while (!v6.checkError()) {
            int var7 = param0.read(v4, 0, 65536);
            if (var7 == -1) {
               break;
            }

            param1.write(v4, 0, var7);
         }
      } else {
         while (true) {
            int v5 = param0.read(v4, 0, 65536);
            if (v5 == -1) {
               break;
            }

            param1.write(v4, 0, v5);
         }
      }
   }

    public static void closeQuietly(Closeable param0) {
        try {
            if (param0 != null) {
                param0.close();
            }
        }
        catch (IOException v1) {
            timeout.fatal(v1);
        }
    }

    public static void setInput(InputStream param0) {
        StreamRedirector.closeQuietly(param0);
    }

    public static void setOutput(OutputStream param0) {
        StreamRedirector.closeQuietly(param0);
    }

    public static InputStream getInput() {
        return capturingInput;
    }

    public static PrintWriter getWriter() {
        return writer;
    }

    private static class CapturingWriter
    extends Writer {
        private CapturingWriter() {
        }

        @Override
        public void close() {
        }

        @Override
        public void flush() {
        }

        @Override
        public void write(char[] param1) {
        }

        @Override
        public void write(char[] param1, int param2, int param3) {
        }

        @Override
        public void write(int param1) {
        }

        @Override
        public void write(String param1) {
        }

        @Override
        public void write(String param1, int param2, int param3) {
        }

    }

    private static class CapturingInputStream
    extends InputStream {
        private CapturingInputStream() {
        }

        @Override
        public int read() throws IOException {
            return -1;
        }

    }

    private static class CapturingOutputStream
    extends OutputStream {
        private CapturingOutputStream() {
        }

        @Override
        public void close() {
        }

        @Override
        public void flush() {
        }

        @Override
        public void write(byte[] param1) {
        }

        @Override
        public void write(byte[] param1, int param2, int param3) {
        }

        @Override
        public void write(int param1) {
        }

    }
}
