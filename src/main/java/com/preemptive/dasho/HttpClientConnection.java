package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.BasicHttpEntity;
import com.preemptive.dasho.BytecodeSink;
import com.preemptive.dasho.ChunkedEncodingFields;
import com.preemptive.dasho.ChunkedInputStream;
import com.preemptive.dasho.ConnectionClosedException;
import com.preemptive.dasho.ContentLengthInputStream2;
import com.preemptive.dasho.ContentLengthStrategy;
import com.preemptive.dasho.DualCounter;
import com.preemptive.dasho.EmptyInputStream;
import com.preemptive.dasho.HexDumpOutputStream;
import com.preemptive.dasho.HttpInetConnection;
import com.preemptive.dasho.LongAccumulator;
import com.preemptive.dasho.MessageConstraints;
import com.preemptive.dasho.OutputStreamBytecodeSink;
import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.ResourceArchive;
import com.preemptive.dasho.ResourceHandleStub;
import com.preemptive.dasho.SessionInputBuffer;
import com.preemptive.dasho.SessionInputBufferImpl;
import com.preemptive.dasho.SessionInputBufferStream;
import com.preemptive.dasho.SessionOutputStream;
import com.preemptive.dasho.SessionOutputStream2;
import com.preemptive.dasho.SocketAddressFormatter;
import com.preemptive.dasho.TransferEncodingFields;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CharsetEncoder;
import java.util.concurrent.atomic.AtomicReference;

public class HttpClientConnection
implements HttpInetConnection {
    private final SessionInputBufferImpl endPoint;
    private final OutputStreamBytecodeSink connector;
    private final MessageConstraints sslContextFactory;
    private final DualCounter scheduler;
    private final ContentLengthStrategy inBufferPool;
    private final ContentLengthStrategy outBufferPool;
    private final AtomicReference<Socket> socketRef;

    public HttpClientConnection(int param1, int param2, CharsetDecoder param3, CharsetEncoder param4, MessageConstraints param5, ContentLengthStrategy param6, ContentLengthStrategy param7) {
        ArgumentAssertions.checkPositiveInt(param1, "Buffer size");
        LongAccumulator v8 = new LongAccumulator();
        LongAccumulator v9 = new LongAccumulator();
        this.endPoint = new SessionInputBufferImpl(v8, param1, -1, param5 != null ? param5 : MessageConstraints.DEFAULT, param3);
        this.connector = new OutputStreamBytecodeSink(v9, param1, param2, param4);
        this.sslContextFactory = param5;
        this.scheduler = new DualCounter(v8, v9);
        this.inBufferPool = param6 != null ? param6 : TransferEncodingFields.INSTANCE;
        this.outBufferPool = param7 != null ? param7 : ChunkedEncodingFields.INSTANCE;
        this.socketRef = new AtomicReference();
    }

    public void open() throws IOException {
        Socket v1 = this.socketRef.get();
        if (v1 == null) {
            throw new ConnectionClosedException();
        }
        if (!this.endPoint.isBound()) {
            this.endPoint.bindStream(this.getInputStream(v1));
        }
        if (this.connector.isOpen()) {
            return;
        }
        this.connector.writeTo(this.getOutputStream(v1));
    }

    public InputStream getInputStream(Socket param1) throws IOException {
        return param1.getInputStream();
    }

    public OutputStream getOutputStream(Socket param1) throws IOException {
        return param1.getOutputStream();
    }

    public void bind(Socket param1) throws IOException {
        ArgumentAssertions.checkNotNull(param1, "Socket");
        this.socketRef.set(param1);
        this.endPoint.bindStream(null);
        this.connector.writeTo(null);
    }

    public SessionInputBuffer getParser() {
        return this.endPoint;
    }

    public BytecodeSink getGenerator() {
        return this.connector;
    }

    public void flush() throws IOException {
        this.connector.flush();
    }

    @Override
    public boolean hasRemaining() {
        if (this.socketRef.get() == null) return false;
        return true;
    }

    public Socket getSocket() {
        return this.socketRef.get();
    }

    public OutputStream createContentOutputStream(long param1, BytecodeSink param3) {
        if (param1 == -2L) {
            return new HexDumpOutputStream(2048, param3);
        }
        if (param1 == -1L) {
            return new SessionOutputStream2(param3);
        }
        return new SessionOutputStream(param3, param1);
    }

    public OutputStream getRequestOutputStream(ResourceArchive param1) throws ParseException {
        long v2 = this.outBufferPool.parseTransferEncoding(param1);
        return this.createContentOutputStream(v2, this.connector);
    }

    public InputStream createContentInputStream(long param1, SessionInputBuffer param3) {
        if (param1 == -2L) {
            return new ChunkedInputStream(param3, this.sslContextFactory);
        }
        if (param1 == -1L) {
            return new SessionInputBufferStream(param3);
        }
        if (param1 != 0L) {
            return new ContentLengthInputStream2(param3, param1);
        }
        return EmptyInputStream.INSTANCE;
    }

    public ResourceHandleStub getResponse(ResourceArchive param1) throws ParseException {
        AttributeValue v7;
        AttributeValue v6;
        BasicHttpEntity v2 = new BasicHttpEntity();
        long v3 = this.inBufferPool.parseTransferEncoding(param1);
        InputStream v5 = this.createContentInputStream(v3, this.endPoint);
        if (v3 == -2L) {
            v2.setChunked(true);
            v2.setContentLength(-1L);
            v2.setContent(v5);
        } else if (v3 == -1L) {
            v2.setChunked(false);
            v2.setContentLength(-1L);
            v2.setContent(v5);
        } else {
            v2.setChunked(false);
            v2.setContentLength(v3);
            v2.setContent(v5);
        }
        if ((v6 = param1.getFirstHeader("Content-Type")) != null) {
            v2.setContentType(v6);
        }
        if ((v7 = param1.getFirstHeader("Content-Encoding")) == null) return v2;
        v2.setContentEncoding(v7);
        return v2;
    }

    @Override
    public InetAddress getRemoteAddress() {
        Socket v1 = this.socketRef.get();
        return v1 != null ? v1.getInetAddress() : null;
    }

    @Override
    public int getRemotePort() {
        Socket v1 = this.socketRef.get();
        return v1 != null ? v1.getPort() : -1;
    }

    @Override
    public void setReadTimeout(int param1) {
        Socket v2 = this.socketRef.get();
        if (v2 == null) return;
        try {
            v2.setSoTimeout(param1);
            return;
        }
        catch (SocketException socketException) {
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
   public void shutdownConnection() throws IOException {
      var v1 = this.socketRef.getAndSet(null);
      if (v1 != null) {
         try {
            v1.setSoLinger(true, 0);
         } catch (IOException var5) {
         } finally {
            v1.close();
         }
      }
   }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void close() throws IOException {
        Socket v1 = this.socketRef.getAndSet(null);
        if (v1 == null) return;
        try {
            this.endPoint.clearBuffer();
            this.connector.flush();
        }
        finally {
            v1.close();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private final int fillWithTimeout(int param1) throws IOException {
        Socket v2 = this.socketRef.get();
        int v3 = v2.getSoTimeout();
        int v4;
        try {
            v2.setSoTimeout(param1);
            v4 = this.endPoint.fillBuffer();
        }
        catch (Throwable v52) {
            v2.setSoTimeout(v3);
            throw v52;
        }
        v2.setSoTimeout(v3);
        return v4;
    }

    public boolean fillInterested(int param1) throws IOException {
        if (this.endPoint.hasBufferedData()) {
            return true;
        }
        this.fillWithTimeout(param1);
        return this.endPoint.hasBufferedData();
    }

    @Override
    public boolean isClosed() {
        if (!this.hasRemaining()) {
            return true;
        }
        try {
            int v1 = this.fillWithTimeout(1);
            if (v1 >= 0) return false;
            return true;
        }
        catch (IOException iOException) {
            return true;
        }
    }

    public void stopClient() {
        this.scheduler.incrementPrimary();
    }

    public void startClient() {
        this.scheduler.incrementSecondary();
    }

    public String toString() {
        StringBuilder v2;
        Socket v1 = this.socketRef.get();
        if (v1 != null) {
            v2 = new StringBuilder();
            SocketAddress v3 = v1.getRemoteSocketAddress();
            SocketAddress v4 = v1.getLocalSocketAddress();
            if (v3 != null && v4 != null) {
                SocketAddressFormatter.appendAddress(v2, v4);
                v2.append("<->");
                SocketAddressFormatter.appendAddress(v2, v3);
            }
        } else {
            return "[Not bound]";
        }
        return v2.toString();
    }
}

