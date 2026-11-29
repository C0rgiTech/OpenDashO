package com.preemptive.dasho;

import com.preemptive.dasho.AbstractResourceHandle;
import com.preemptive.dasho.ContentEncoding;
import com.preemptive.dasho.HttpFieldHeader;
import com.preemptive.dasho.OptionLookup;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.ReadableByteChannel;
import java.util.Map;

public interface Resource {
    public HttpFieldHeader getContentTypeField();

    public String getContentType();

    public String getMimeType();

    public OptionLookup.OptionKind getHttpVersion();

    public HttpFieldHeader getETagField();

    public String getRealPath();

    public HttpFieldHeader getContentLengthLongField();

    public long getContentLength();

    public HttpFieldHeader getLastModifiedField();

    public String getLastModified();

    public HttpFieldHeader getContentLengthField();

    public String getContentLengthText();

    public ByteBuffer getMappedBuffer();

    public ByteBuffer getIndirectBuffer();

    public AbstractResourceHandle getPath();

    public InputStream getInputStream() throws IOException;

    public ReadableByteChannel getReadableByteChannel() throws IOException;

    public void release();

    public Map<ContentEncoding, ? extends Resource> getChildren();

    public static interface Factory {
        public Resource createResource(String var1, int var2) throws IOException;
    }
}

