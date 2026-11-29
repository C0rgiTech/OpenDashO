package com.preemptive.dasho;

import com.preemptive.dasho.AbstractHttpEntity;
import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.CharsetWhitespaceUtil;
import com.preemptive.dasho.MimeType;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.nio.charset.UnsupportedCharsetException;

public class ByteArrayEntity
extends AbstractHttpEntity
implements Cloneable {
    public final byte[] content;

    public ByteArrayEntity(String param1, MimeType param2) throws UnsupportedCharsetException {
        ArgumentAssertions.checkNotNull(param1, "Source string");
        Charset v3 = param2 != null ? param2.getCharset() : null;
        if (v3 == null) {
            v3 = CharsetWhitespaceUtil.UTF_8;
        }
        this.content = param1.getBytes(v3);
        if (param2 != null) {
            this.setContentTypeHeader(param2.toString());
        }
    }

    @Override
    public boolean isRepeatable() {
        return true;
    }

    @Override
    public long getContentLength() {
        return this.content.length;
    }

    @Override
    public InputStream getContent() throws IOException {
        return new ByteArrayInputStream(this.content);
    }

    @Override
    public void writeTo(OutputStream param1) throws IOException {
        ArgumentAssertions.checkNotNull(param1, "Output stream");
        param1.write(this.content);
        param1.flush();
    }

    @Override
    public boolean isStreaming() {
        return false;
    }

    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}

