package com.preemptive.dasho;

import com.preemptive.dasho.Charsets;
import com.preemptive.dasho.FastByteArrayOutputStream;
import com.preemptive.dasho.StringBuilderWriter2;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.Charset;

public class StreamUtils {
    private static final byte[] copyBuffer = new byte[0];
    public static final char lineSeparatorChar = File.separatorChar;
    @Deprecated
    public static final String lineSeparator = System.lineSeparator();
    private static final byte[] byteBuffer = new byte[8192];

    public static int copy(InputStream param0, OutputStream param1) throws IOException {
        long v2 = StreamUtils.copyStream(param0, param1);
        if (v2 > Integer.MAX_VALUE) {
            return -1;
        }
        return (int)v2;
    }

    public static long copyLarge(InputStream param0, OutputStream param1, int param2) throws IOException {
        return StreamUtils.copyLargeBuffered(param0, param1, new byte[param2]);
    }

    public static void copyToString(InputStream param0, Writer param1, Charset param2) throws IOException {
        InputStreamReader v3 = new InputStreamReader(param0, Charsets.toCharset(param2));
        StreamUtils.copyReader(v3, param1);
    }

    public static int copyReader(Reader param0, Writer param1) throws IOException {
        long v2 = StreamUtils.copyLargeReader(param0, param1);
        if (v2 > Integer.MAX_VALUE) {
            return -1;
        }
        return (int)v2;
    }

    public static long copyStream(InputStream param0, OutputStream param1) throws IOException {
        return StreamUtils.copyLarge(param0, param1, 8192);
    }

    public static long copyLargeBuffered(InputStream param0, OutputStream param1, byte[] param2) throws IOException {
        long v3 = 0L;
        if (param0 != null) {
            int v5;
            while (-1 != (v5 = param0.read(param2))) {
                param1.write(param2, 0, v5);
                v3 += (long)v5;
            }
        }
        return v3;
    }

    public static long copyLargeReader(Reader param0, Writer param1) throws IOException {
        return StreamUtils.copyReaderBuffered(param0, param1, new char[8192]);
    }

    public static long copyReaderBuffered(Reader param0, Writer param1, char[] param2) throws IOException {
        long v3 = 0L;
        int v5;
        while (-1 != (v5 = param0.read(param2))) {
            param1.write(param2, 0, v5);
            v3 += (long)v5;
        }
        return v3;
    }

    public static byte[] toByteArray(InputStream param0) throws IOException {
        FastByteArrayOutputStream v1 = new FastByteArrayOutputStream();
        try {
            StreamUtils.copy(param0, v1);
            return v1.toByteArray();
        }
        finally {
            v1.close();
        }
    }

    public static String readString(InputStream param0, Charset param1) throws IOException {
        StringBuilderWriter2 v2 = new StringBuilderWriter2();
        try {
            StreamUtils.copyToString(param0, v2, param1);
            return v2.toString();
        }
        finally {
            v2.close();
        }
    }
}

