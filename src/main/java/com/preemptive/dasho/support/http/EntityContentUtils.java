package com.preemptive.dasho.support.http;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.text.CharsetWhitespaceUtil;
import com.preemptive.dasho.support.io.GrowableCharBuffer;
import com.preemptive.dasho.support.io.ResourceHandleStub;
import com.preemptive.dasho.support.logging.ScanRuntimeException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.Charset;

public final class EntityContentUtils {
    public static void closeQuietly(ResourceHandleStub param0) throws IOException {
        InputStream v1;
        if (param0 == null) {
            return;
        }
        if (param0.isStreaming() && (v1 = param0.getContent()) != null) {
            v1.close();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static String toStringContent(ResourceHandleStub param0, MimeType param1) throws IOException {
        int v8;
        Object v5;
        boolean bl;
        InputStream v2 = param0.getContent();
        if (v2 == null) {
            return null;
        }
        try {
            bl = param0.getContentLength() <= Integer.MAX_VALUE;
        }
        finally {
            v2.close();
        }
        ArgumentAssertions.checkState(bl, "HTTP entity too large to be buffered in memory");
        int v3 = (int)param0.getContentLength();
        if (v3 < 0) {
            v3 = 4096;
        }
        Charset v4 = null;
        if (param1 != null && (v4 = param1.getCharset()) == null) {
            v5 = MimeType.fromName(param1.getValue());
            Charset charset = v4 = v5 == null ? null : ((MimeType)v5).getCharset();
        }
        if (v4 == null) {
            v4 = CharsetWhitespaceUtil.UTF_8;
        }
        v5 = new InputStreamReader(v2, v4);
        GrowableCharBuffer v6 = new GrowableCharBuffer(v3);
        char[] v7 = new char[1024];
        while ((v8 = ((Reader)v5).read(v7)) != -1) {
            v6.appendChars(v7, 0, v8);
        }
        String v9 = v6.toString();
        v2.close();
        return v9;
    }

    public static String readContent(ResourceHandleStub param0) throws IOException, ScanRuntimeException {
        ArgumentAssertions.checkNotNull(param0, "Entity");
        return EntityContentUtils.toStringContent(param0, MimeType.withCharset(param0));
    }
}
