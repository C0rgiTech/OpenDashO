package com.preemptive.dasho.support.io;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PushbackInputStream;
import java.io.Reader;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;

public class BomAwareReader
extends Reader {
    private static final Charset utf8 = Charset.forName("UTF-8");
    private static final Charset utf16be = Charset.forName("UTF-16BE");
    private static final Charset utf16le = Charset.forName("UTF-16LE");
    public PushbackInputStream inputStream;
    public InputStreamReader reader = null;

    public BomAwareReader(InputStream param1) {
        this.inputStream = new PushbackInputStream(param1, 3);
    }

    public void detectCharset() throws IOException {
        if (this.reader != null) {
            return;
        }
        byte[] v1 = new byte[3];
        int v2 = this.inputStream.read(v1, 0, 3);
        Charset v3 = utf8;
        if (v2 > 0) {
            this.inputStream.unread(v1, v2 - v2, v2);
        }
        CharsetDecoder v4 = v3.newDecoder().onUnmappableCharacter(CodingErrorAction.REPORT);
        this.reader = new InputStreamReader((InputStream)this.inputStream, v4);
    }

    @Override
    public void close() throws IOException {
        this.detectCharset();
        this.reader.close();
    }

    @Override
    public int read(char[] param1, int param2, int param3) throws IOException {
        this.detectCharset();
        return this.reader.read(param1, param2, param3);
    }
}
