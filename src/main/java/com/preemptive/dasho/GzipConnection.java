package com.preemptive.dasho;

import com.preemptive.dasho.AbstractLifeCycle;
import com.preemptive.dasho.AbstractTask;
import com.preemptive.dasho.AsyncOperationListener;
import com.preemptive.dasho.ByteBufferUtil;
import com.preemptive.dasho.CompressionHandler;
import com.preemptive.dasho.ContentEncoding;
import com.preemptive.dasho.HttpChannel;
import com.preemptive.dasho.HttpFieldHeader;
import com.preemptive.dasho.HttpOutput;
import com.preemptive.dasho.HttpResponse2;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.MutableHttpFields;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.ZipExtraField;
import java.nio.ByteBuffer;
import java.nio.channels.WritePendingException;
import java.util.concurrent.atomic.AtomicReference;
import java.util.zip.CRC32;
import java.util.zip.Deflater;
import org.eclipse.jetty.http.HttpHeader;

public class GzipConnection
implements HttpOutput.OutputInterceptor {
    public static Logger LOG = ResourceLoader.getLogger(GzipConnection.class);
    private static final byte[] GZIP_HEADER = new byte[]{31, -117, 8, 0, 0, 0, 0, 0, 0, 0};
    public static final HttpFieldHeader ACCEPT_ENCODING_GZIP_DEFLATE = new ZipExtraField(HttpHeader.VARY, (Object)((Object)HttpHeader.ACCEPT_ENCODING) + ", " + (Object)((Object)HttpHeader.USER_AGENT));
    public static final HttpFieldHeader CONTENT_ENCODING_GZIP = new ZipExtraField(HttpHeader.VARY, HttpHeader.ACCEPT_ENCODING.getHeaderName());
    private final AtomicReference<CompressionState> compressionState = new AtomicReference<CompressionState>(CompressionState.MIGHT_COMPRESS);
    private final CRC32 crc32 = new CRC32();
    private final CompressionHandler configuration;
    private final HttpOutput.OutputInterceptor connection;
    private final HttpChannel httpChannel;
    private final HttpFieldHeader contentField;
    private final int compressionLevel;
    private final boolean compressionEnabled;
    private Deflater deflater;
    private ByteBuffer buffer;

    public GzipConnection(CompressionHandler param1, HttpFieldHeader param2, HttpChannel param3, HttpOutput.OutputInterceptor param4, boolean param5) {
        this(param1, param2, param3.getHttpConfiguration().getOutputBufferSize(), param3, param4, param5);
    }

    public GzipConnection(CompressionHandler param1, HttpFieldHeader param2, int param3, HttpChannel param4, HttpOutput.OutputInterceptor param5, boolean param6) {
        this.configuration = param1;
        this.httpChannel = param4;
        this.connection = param5;
        this.contentField = param2;
        this.compressionLevel = param3;
        this.compressionEnabled = param6;
    }

    @Override
    public HttpOutput.OutputInterceptor getTransportConnection() {
        return this.connection;
    }

    @Override
    public boolean isOptimizedForFillInterest() {
        return false;
    }

    @Override
    public void write(ByteBuffer param1, boolean param2, AsyncOperationListener param3) {
        switch (this.compressionState.get().ordinal()) {
            case 2: {
                this.connection.write(param1, param2, param3);
                return;
            }
            case 3: {
                param3.onFailure(new WritePendingException());
                return;
            }
            case 1: {
                this.writeCompressed(param1, param2, param3);
                return;
            }
            default: {
                param3.onFailure(new IllegalStateException("state=" + (Object)((Object)this.compressionState.get())));
                return;
            }
            case 4: 
        }
        this.writeWithoutCompression(param1, param2, param3);
    }

    private final void failed() {
        ByteBufferUtil.limit(this.buffer, (int)this.crc32.getValue());
        ByteBufferUtil.limit(this.buffer, this.deflater.getTotalIn());
    }

    private final void writeWithoutCompression(ByteBuffer param1, boolean param2, AsyncOperationListener param3) {
        block2: {
            block1: {
                if (!param1.hasRemaining() && !param2) break block1;
                break block2;
            }
            param3.onComplete();
            return;
        }
        new CompressWriteCallback(param1, param2, param3).stop();
    }

    public void writeCompressed(ByteBuffer param1, boolean param2, AsyncOperationListener param3) {
        long v9;
        String v72 = null;
        HttpResponse2 v4 = this.httpChannel.getParser();
        int v5 = v4.getStatus();
        if (v5 <= 0 || v5 >= 200 && v5 != 204 && v5 != 205 && v5 < 300) {
            String v6 = v4.getContentType();
            if (v6 != null && !this.configuration.isCompressibleMimeType((String)(v72 = MutableHttpFields.getStringValue(v6, null)))) {
                LOG.debug("{} exclude by mimeType {}", this, v6);
                this.complete();
                this.connection.write(param1, param2, param3);
                return;
            }
        } else {
            LOG.debug("{} exclude by status {}", this, v5);
            this.complete();
            if (v5 == 304) {
                String v8;
                String v6 = (String)this.httpChannel.getConnection().getAttribute("o.e.j.s.h.gzip.GzipHandler.etag");
                if (v6 != null && v72 != null && v6.contains(v8 = this.getHeaderValue(v72))) {
                    v4.getHttpFields().put(HttpHeader.ETAG, v8);
                }
            }
            this.connection.write(param1, param2, param3);
            return;
        }
        MutableHttpFields v73 = v4.getHttpFields();
        String v8 = v73.getValue(HttpHeader.CONTENT_ENCODING);
        if (v8 != null) {
            LOG.debug("{} exclude by content-encoding {}", this, v8);
            this.complete();
            this.connection.write(param1, param2, param3);
            return;
        }
        if (!this.compressionState.compareAndSet(CompressionState.MIGHT_COMPRESS, CompressionState.COMMITTING)) {
            param3.onFailure(new WritePendingException());
            return;
        }
        if (this.contentField != null) {
            if (v73.containsHeader(HttpHeader.VARY)) {
                v73.addValues(HttpHeader.VARY, this.contentField.getValues());
            } else {
                v73.addDateField(this.contentField);
            }
        }
        if ((v9 = v4.getContentLengthLong()) < 0L && param2) {
            v9 = param1.remaining();
        }
        this.deflater = this.configuration.acquireDeflater(this.httpChannel.getConnection(), v9);
        if (this.deflater == null) {
            LOG.debug("{} exclude no deflater", this);
            this.compressionState.set(CompressionState.NOT_COMPRESSING);
            this.connection.write(param1, param2, param3);
            return;
        }
        v73.addField(ContentEncoding.GZIP.getVaryHeader());
        this.crc32.reset();
        v4.setContentLength(-1);
        String v11 = v73.getValue(HttpHeader.ETAG);
        if (v11 != null) {
            v73.put(HttpHeader.ETAG, this.getHeaderValue(v11));
        }
        LOG.debug("{} compressing {}", this, this.deflater);
        this.compressionState.set(CompressionState.COMPRESSING);
        if (ByteBufferUtil.hasArray(param1)) {
            this.connection.write(ByteBufferUtil.EMPTY_BUFFER, param2, param3);
            return;
        }
        this.writeWithoutCompression(param1, param2, param3);
    }

    private final String getHeaderValue(String param1) {
        return ContentEncoding.GZIP.addSuffix(param1);
    }

    @Override
    public void complete() {
        do {
            switch (this.compressionState.get()) {
                case NOT_COMPRESSING: {
                    return;
                }
                default: {
                    throw new IllegalStateException(this.compressionState.get().toString());
                }
                case MIGHT_COMPRESS: 
            }
        } while (!this.compressionState.compareAndSet(CompressionState.MIGHT_COMPRESS, CompressionState.NOT_COMPRESSING));
    }

    public static /* synthetic */ Deflater accessSetDeflater(GzipConnection param0, Deflater param1) {
        param0.deflater = param1;
        return param1;
    }

    public static /* synthetic */ ByteBuffer accessSetBuffer(GzipConnection param0, ByteBuffer param1) {
        param0.buffer = param1;
        return param1;
    }

    private class CompressWriteCallback
    extends AbstractTask {
        private ByteBuffer buffer;
        private final ByteBuffer compressedBuffer;
        private final boolean written;

        public CompressWriteCallback(ByteBuffer param2, boolean param3, AsyncOperationListener param4) {
            super(param4);
            this.compressedBuffer = param2;
            this.written = param3;
        }

        @Override
        public void failed(Throwable param1) {
            GzipConnection.this.configuration.releaseDeflater(GzipConnection.this.deflater);
            GzipConnection.accessSetDeflater(GzipConnection.this, null);
            super.failed(param1);
        }

        @Override
        public AbstractLifeCycle.LifeCycleState process() throws Exception {
            if (GzipConnection.this.deflater == null) {
                if (GzipConnection.this.buffer != null) {
                    GzipConnection.this.httpChannel.getRequest().release(GzipConnection.this.buffer);
                    GzipConnection.accessSetBuffer(GzipConnection.this, null);
                }
                if (this.buffer != null) {
                    GzipConnection.this.httpChannel.getRequest().release(this.buffer);
                    this.buffer = null;
                }
                return AbstractLifeCycle.LifeCycleState.SUCCEEDED;
            }
            if (GzipConnection.this.buffer == null) {
                GzipConnection gzipConnection = GzipConnection.this;
                GzipConnection.accessSetBuffer(gzipConnection, gzipConnection.httpChannel.getRequest().acquire(GzipConnection.this.compressionLevel, false));
                ByteBufferUtil.readBytes(GzipConnection.this.buffer, GZIP_HEADER, 0, GZIP_HEADER.length);
            } else {
                ByteBufferUtil.rewind(GzipConnection.this.buffer);
            }
            if (!GzipConnection.this.deflater.finished()) {
                int v3;
                if (GzipConnection.this.deflater.needsInput()) {
                    if (ByteBufferUtil.hasArray(this.compressedBuffer)) {
                        if (!this.written) {
                            return AbstractLifeCycle.LifeCycleState.SUCCEEDED;
                        }
                        GzipConnection.this.deflater.finish();
                    } else {
                        ByteBuffer v1;
                        if (this.compressedBuffer.hasArray()) {
                            v1 = this.compressedBuffer;
                        } else {
                            if (this.buffer == null) {
                                this.buffer = GzipConnection.this.httpChannel.getRequest().acquire(GzipConnection.this.compressionLevel, false);
                            } else {
                                ByteBufferUtil.rewind(this.buffer);
                            }
                            v1 = this.buffer;
                            ByteBufferUtil.contentEqualsRelative(this.buffer, this.compressedBuffer);
                        }
                        byte[] v2 = v1.array();
                        v3 = v1.arrayOffset() + v1.position();
                        int v4 = v1.remaining();
                        GzipConnection.this.crc32.update(v2, v3, v4);
                        GzipConnection.this.deflater.setInput(v2, v3, v4);
                        v1.position(v1.position() + v4);
                        if (this.written && ByteBufferUtil.hasArray(this.compressedBuffer)) {
                            GzipConnection.this.deflater.finish();
                        }
                    }
                }
                int v1 = GzipConnection.this.buffer.arrayOffset() + GzipConnection.this.buffer.limit();
                int v2 = ByteBufferUtil.hashCode(GzipConnection.this.buffer);
                v3 = GzipConnection.this.deflater.deflate(GzipConnection.this.buffer.array(), v1, v2, GzipConnection.this.compressionEnabled ? 2 : 0);
                GzipConnection.this.buffer.limit(GzipConnection.this.buffer.limit() + v3);
            }
            if (GzipConnection.this.deflater.finished() && ByteBufferUtil.hashCode(GzipConnection.this.buffer) >= 8) {
                GzipConnection.this.failed();
                GzipConnection.this.configuration.releaseDeflater(GzipConnection.this.deflater);
                GzipConnection.accessSetDeflater(GzipConnection.this, null);
            }
            GzipConnection.this.connection.write(GzipConnection.this.buffer, GzipConnection.this.deflater == null, this);
            return AbstractLifeCycle.LifeCycleState.SCHEDULED;
        }

        @Override
        public String toString() {
            return String.format("%s[content=%s last=%b copy=%s buffer=%s deflate=%s %s]", super.toString(), ByteBufferUtil.toAsciiString(this.compressedBuffer), this.written, ByteBufferUtil.toAsciiString(this.buffer), ByteBufferUtil.toAsciiString(GzipConnection.this.buffer), GzipConnection.this.deflater, GzipConnection.this.deflater != null && GzipConnection.this.deflater.finished() ? "(finished)" : "");
        }
    }

    private static enum CompressionState {
        MIGHT_COMPRESS,
        NOT_COMPRESSING,
        COMMITTING,
        COMPRESSING,
        FINISHED;

    }

    public static Deflater accessDeflater(GzipConnection inst) {
        return inst.deflater;
    }

    public static CompressionHandler accessConfiguration(GzipConnection inst) {
        return inst.configuration;
    }

    public static ByteBuffer accessBuffer(GzipConnection inst) {
        return inst.buffer;
    }

    public static HttpChannel accessHttpChannel(GzipConnection inst) {
        return inst.httpChannel;
    }

    public static int accessCompressionLevel(GzipConnection inst) {
        return inst.compressionLevel;
    }

    public static byte[] accessGzipHeader() {
        return GZIP_HEADER;
    }

    public static CRC32 accessCrc32(GzipConnection inst) {
        return inst.crc32;
    }

    public static boolean accessCompressionEnabled(GzipConnection inst) {
        return inst.compressionEnabled;
    }

    public static HttpOutput.OutputInterceptor accessConnection(GzipConnection inst) {
        return inst.connection;
    }
}
