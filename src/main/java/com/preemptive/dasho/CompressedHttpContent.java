package com.preemptive.dasho;

import com.preemptive.dasho.AbstractResourceHandle;
import com.preemptive.dasho.ContentEncoding;
import com.preemptive.dasho.HttpFieldHeader;
import com.preemptive.dasho.OptionLookup;
import com.preemptive.dasho.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.ReadableByteChannel;
import java.util.Map;
import org.eclipse.jetty.http.HttpHeader;

public class CompressedHttpContent
implements Resource {
    private final Resource content;
    private final Resource encodedContent;
    private final ContentEncoding compressionFormat;

    public CompressedHttpContent(Resource param1, Resource param2, ContentEncoding param3) {
        this.content = param1;
        this.encodedContent = param2;
        this.compressionFormat = param3;
        if (this.encodedContent == null || this.compressionFormat == null) {
            throw new NullPointerException("Missing compressed content and/or format");
        }
    }

    public int hashCode() {
        return this.content.hashCode();
    }

    public boolean equals(Object param1) {
        return this.content.equals(param1);
    }

    @Override
    public AbstractResourceHandle getPath() {
        return this.content.getPath();
    }

    @Override
    public HttpFieldHeader getContentLengthField() {
        return new HttpFieldHeader(HttpHeader.ETAG, this.getContentLengthText());
    }

    @Override
    public String getContentLengthText() {
        return this.content.getPath().decode(this.compressionFormat.getSuffix());
    }

    @Override
    public HttpFieldHeader getLastModifiedField() {
        return this.content.getLastModifiedField();
    }

    @Override
    public String getLastModified() {
        return this.content.getLastModified();
    }

    @Override
    public HttpFieldHeader getContentTypeField() {
        return this.content.getContentTypeField();
    }

    @Override
    public String getContentType() {
        return this.content.getContentType();
    }

    @Override
    public HttpFieldHeader getETagField() {
        return this.compressionFormat.getVaryHeader();
    }

    @Override
    public String getRealPath() {
        return this.compressionFormat.getVaryHeader().getName();
    }

    @Override
    public String getMimeType() {
        return this.content.getMimeType();
    }

    @Override
    public OptionLookup.OptionKind getHttpVersion() {
        return this.content.getHttpVersion();
    }

    @Override
    public void release() {
        this.content.release();
    }

    @Override
    public ByteBuffer getMappedBuffer() {
        return this.encodedContent.getMappedBuffer();
    }

    @Override
    public ByteBuffer getIndirectBuffer() {
        return this.encodedContent.getIndirectBuffer();
    }

    @Override
    public HttpFieldHeader getContentLengthLongField() {
        return this.encodedContent.getContentLengthLongField();
    }

    @Override
    public long getContentLength() {
        return this.encodedContent.getContentLength();
    }

    @Override
    public InputStream getInputStream() throws IOException {
        return this.encodedContent.getInputStream();
    }

    @Override
    public ReadableByteChannel getReadableByteChannel() throws IOException {
        return this.encodedContent.getReadableByteChannel();
    }

    public String toString() {
        return String.format("%s@%x{e=%s,r=%s|%s,lm=%s|%s,ct=%s}", this.getClass().getSimpleName(), this.hashCode(), this.compressionFormat, this.content.getPath(), this.encodedContent.getPath(), this.content.getPath().getSize(), this.encodedContent.getPath().getSize(), this.getContentTypeField());
    }

    public Map<ContentEncoding, Resource> getChildren() {
        return null;
    }
}

