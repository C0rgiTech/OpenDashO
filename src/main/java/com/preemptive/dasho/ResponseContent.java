package com.preemptive.dasho;

import com.preemptive.dasho.HttpFieldHeader;
import com.preemptive.dasho.HttpUri;
import com.preemptive.dasho.HttpVersion;
import com.preemptive.dasho.MutableHttpFields;
import java.util.Collections;
import java.util.Iterator;
import java.util.function.Supplier;
import org.eclipse.jetty.http.HttpHeader;

public class ResponseContent
implements Iterable<HttpFieldHeader> {
    private HttpVersion frame;
    private final MutableHttpFields byteBufferPool;
    private long contentLength;
    private Supplier<MutableHttpFields> byteBufferPoolSupplier;

    public ResponseContent(HttpVersion param1, MutableHttpFields param2, long param3) {
        this.frame = param1;
        this.byteBufferPool = param2;
        this.contentLength = param3;
    }

    public void reset() {
        this.frame = null;
        if (this.byteBufferPool != null) {
            this.byteBufferPool.clear();
        }
        this.contentLength = Long.MIN_VALUE;
    }

    public HttpVersion getFrame() {
        return this.frame;
    }

    public void setFrame(HttpVersion param1) {
        this.frame = param1;
    }

    public MutableHttpFields getByteBufferPool() {
        return this.byteBufferPool;
    }

    public Supplier<MutableHttpFields> getByteBufferPoolSupplier() {
        return this.byteBufferPoolSupplier;
    }

    public void setByteBufferPoolSupplier(Supplier<MutableHttpFields> param1) {
        this.byteBufferPoolSupplier = param1;
    }

    public long getContentLength() {
        if (this.contentLength == Long.MIN_VALUE && this.byteBufferPool != null) {
        } else {
            return this.contentLength;
        }
        HttpFieldHeader v1 = this.byteBufferPool.getFieldByHeader(HttpHeader.CONTENT_LENGTH);
        this.contentLength = v1 == null ? -1L : v1.getLongValue();
        return this.contentLength;
    }

    @Override
    public Iterator<HttpFieldHeader> iterator() {
        Iterator<HttpFieldHeader> iterator;
        MutableHttpFields v1 = this.getByteBufferPool();
        if (v1 == null) {
            iterator = Collections.emptyIterator();
            return iterator;
        }
        iterator = v1.iterator();
        return iterator;
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder();
        Iterator<HttpFieldHeader> v2 = this.iterator();
        while (v2.hasNext()) {
            HttpFieldHeader v3 = v2.next();
            v1.append(v3).append(System.lineSeparator());
        }
        return v1.toString();
    }

    public static class FileContent
    extends ResponseContent {
        private int fileSize;
        private String fileName;

        public FileContent() {
            this(null, 0, null);
        }

        public FileContent(HttpVersion param1, int param2, MutableHttpFields param3) {
            this(param1, param2, param3, Long.MIN_VALUE);
        }

        public FileContent(HttpVersion param1, int param2, MutableHttpFields param3, long param4) {
            super(param1, param3, param4);
            this.fileSize = param2;
        }

        public FileContent(HttpVersion param1, int param2, String param3, MutableHttpFields param4, long param5) {
            super(param1, param4, param5);
            this.fileName = param3;
            this.fileSize = param2;
        }

        public int getFileSize() {
            return this.fileSize;
        }

        public String getFileName() {
            return this.fileName;
        }

        @Override
        public String toString() {
            MutableHttpFields v1 = this.getByteBufferPool();
            return String.format("%s{s=%d,h=%d,cl=%d}", new Object[]{this.getFrame(), this.getFileSize(), v1 == null ? -1 : v1.size(), this.getContentLength()});
        }
    }

    public static class StreamContent
    extends ResponseContent {
        private String contentType;
        private HttpUri inputStream;

        public StreamContent(MutableHttpFields param1) {
            this(null, null, null, param1);
        }

        public StreamContent(String param1, HttpUri param2, HttpVersion param3, MutableHttpFields param4) {
            this(param1, param2, param3, param4, Long.MIN_VALUE);
        }

        public StreamContent(String param1, HttpUri param2, HttpVersion param3, MutableHttpFields param4, long param5) {
            super(param3, param4, param5);
            this.contentType = param1;
            this.inputStream = param2;
        }

        @Override
        public void reset() {
            super.reset();
            this.contentType = null;
            if (this.inputStream != null) {
                this.inputStream.parse();
            }
        }

        public String getContentType() {
            return this.contentType;
        }

        public void setContentType(String param1) {
            this.contentType = param1;
        }

        public HttpUri getInputStream() {
            return this.inputStream;
        }

        public String getContentString() {
            if (this.inputStream == null) {
                return null;
            }
            String string = this.inputStream.toString();
            return string;
        }

        public void setInputStream(HttpUri param1) {
            this.inputStream = param1;
        }

        @Override
        public String toString() {
            MutableHttpFields v1 = this.getByteBufferPool();
            return String.format("%s{u=%s,%s,h=%d,cl=%d}", new Object[]{this.getContentType(), this.getInputStream(), this.getFrame(), v1 == null ? -1 : v1.size(), this.getContentLength()});
        }
    }
}

