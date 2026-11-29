package com.preemptive.dasho;

import com.preemptive.dasho.AbstractResourceHandle;
import com.preemptive.dasho.ByteBufferUtil;
import com.preemptive.dasho.CompressedHttpContent;
import com.preemptive.dasho.ContentEncoding;
import com.preemptive.dasho.HttpDateFormatter;
import com.preemptive.dasho.HttpFieldHeader;
import com.preemptive.dasho.OptionLookup;
import com.preemptive.dasho.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.ReadableByteChannel;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import org.eclipse.jetty.http.HttpHeader;

public class PathResource2
implements Resource {
    public final AbstractResourceHandle path;
    public final String contentType;
    public final int maxBufferSize;
    public Map<ContentEncoding, Resource> children;

    public PathResource2(AbstractResourceHandle param1, String param2, int param3) {
        this(param1, param2, param3, null);
    }

    public PathResource2(AbstractResourceHandle param1, String param2, int param3, Map<ContentEncoding, Resource> param4) {
        this.path = param1;
        this.contentType = param2;
        this.maxBufferSize = param3;
        if (param4 == null) {
            this.children = null;
            return;
        }
        this.children = new HashMap<ContentEncoding, Resource>(param4.size());
        Iterator<Map.Entry<ContentEncoding, Resource>> v5 = param4.entrySet().iterator();
        while (v5.hasNext()) {
            Map.Entry<ContentEncoding, Resource> v6 = v5.next();
            this.children.put(v6.getKey(), new CompressedHttpContent(this, v6.getValue(), v6.getKey()));
        }
        return;
    }

    @Override
    public String getContentType() {
        return this.contentType;
    }

    @Override
    public HttpFieldHeader getContentTypeField() {
        if (this.contentType == null) {
            return null;
        }
        HttpFieldHeader httpFieldHeader = new HttpFieldHeader(HttpHeader.CONTENT_TYPE, this.contentType);
        return httpFieldHeader;
    }

    @Override
    public HttpFieldHeader getETagField() {
        return null;
    }

    @Override
    public String getRealPath() {
        return null;
    }

    @Override
    public String getMimeType() {
        return this.contentType == null ? null : OptionLookup.getShortName(this.contentType);
    }

    @Override
    public OptionLookup.OptionKind getHttpVersion() {
        return this.contentType == null ? null : OptionLookup.valueParser.getFirst(OptionLookup.getOptionKey(this.contentType));
    }

    @Override
    public HttpFieldHeader getLastModifiedField() {
        long v1 = this.path.getSize();
        return v1 >= 0L ? new HttpFieldHeader(HttpHeader.LAST_MODIFIED, HttpDateFormatter.formatDate(v1)) : null;
    }

    @Override
    public String getLastModified() {
        long v1 = this.path.getSize();
        if (v1 < 0L) return null;
        String string = HttpDateFormatter.formatDate(v1);
        return string;
    }

    @Override
    public ByteBuffer getIndirectBuffer() {
        if (this.path.getLastModified() <= 0L) return null;
        if (this.maxBufferSize > 0 && this.path.getLastModified() > (long)this.maxBufferSize) {
            return null;
        }
        try {
            return ByteBufferUtil.readResource(this.path, true);
        }
        catch (IOException v1) {
            throw new RuntimeException(v1);
        }
    }

    @Override
    public HttpFieldHeader getContentLengthField() {
        return new HttpFieldHeader(HttpHeader.ETAG, this.getContentLengthText());
    }

    @Override
    public String getContentLengthText() {
        return this.path.getName();
    }

    @Override
    public ByteBuffer getMappedBuffer() {
        if (this.path.getLastModified() <= 0L || this.maxBufferSize > 0 && this.path.getLastModified() > (long)this.maxBufferSize) return null;
        try {
            return ByteBufferUtil.readResource(this.path, false);
        }
        catch (IOException v1) {
            throw new RuntimeException(v1);
        }
    }

    @Override
    public HttpFieldHeader getContentLengthLongField() {
        long v1 = this.path.getLastModified();
        return v1 == -1L ? null : new HttpFieldHeader.LongHttpFieldHeader(HttpHeader.CONTENT_LENGTH, v1);
    }

    @Override
    public long getContentLength() {
        return this.path.getLastModified();
    }

    @Override
    public InputStream getInputStream() throws IOException {
        return this.path.openStream();
    }

    @Override
    public ReadableByteChannel getReadableByteChannel() throws IOException {
        return this.path.getReadableByteChannel();
    }

    @Override
    public AbstractResourceHandle getPath() {
        return this.path;
    }

    @Override
    public void release() {
        this.path.close();
    }

    public String toString() {
        return String.format("%s@%x{r=%s,ct=%s,c=%b}", this.getClass().getSimpleName(), this.hashCode(), this.path, this.contentType, this.children != null);
    }

    public Map<ContentEncoding, Resource> getChildren() {
        return this.children;
    }
}

