package com.preemptive.dasho.support.http;

import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MultiPartOutputStream
extends FilterOutputStream {
    private static final byte[] CRLF = new byte[]{13, 10};
    private static final byte[] DASH_DASH = new byte[]{45, 45};
    private final String boundary = "jetty" + System.identityHashCode(this) + Long.toString(System.currentTimeMillis(), 36);
    private final byte[] boundaryBytes = this.boundary.getBytes(StandardCharsets.ISO_8859_1);
    private boolean firstPart = false;

    public MultiPartOutputStream(OutputStream param1) throws IOException {
        super(param1);
    }

    @Override
    public void close() throws IOException {
        try {
            if (this.firstPart) {
                this.out.write(CRLF);
            }
            this.out.write(DASH_DASH);
            this.out.write(this.boundaryBytes);
            this.out.write(DASH_DASH);
            this.out.write(CRLF);
            this.firstPart = false;
            return;
        }
        finally {
            super.close();
        }
    }

    public String getBoundary() {
        return this.boundary;
    }

    public void startPart(String param1, String[] param2) throws IOException {
        if (this.firstPart) {
            this.out.write(CRLF);
        }
        this.firstPart = true;
        this.out.write(DASH_DASH);
        this.out.write(this.boundaryBytes);
        this.out.write(CRLF);
        if (param1 != null) {
            this.out.write(("Content-Type: " + param1).getBytes(StandardCharsets.ISO_8859_1));
            this.out.write(CRLF);
        }
        int v3 = 0;
        while (true) {
            if (param2 == null || v3 >= param2.length) {
                this.out.write(CRLF);
                return;
            }
            this.out.write(param2[v3].getBytes(StandardCharsets.ISO_8859_1));
            this.out.write(CRLF);
            ++v3;
        }
    }

    @Override
    public void write(byte[] param1, int param2, int param3) throws IOException {
        this.out.write(param1, param2, param3);
    }
}
