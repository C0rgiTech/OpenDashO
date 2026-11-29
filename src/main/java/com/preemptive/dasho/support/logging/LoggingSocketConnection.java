package com.preemptive.dasho.support.logging;

import com.preemptive.dasho.support.http.AttributeValue;
import com.preemptive.dasho.support.http.ContentLengthStrategy;
import com.preemptive.dasho.support.http.DefaultHttpConnection;
import com.preemptive.dasho.support.http.HttpResponse;
import com.preemptive.dasho.support.http.HttpResponse3;
import com.preemptive.dasho.support.io.InstrumentedInputStream;
import com.preemptive.dasho.support.io.InstrumentedOutputStream;
import com.preemptive.dasho.support.http.MessageConstraints;
import com.preemptive.dasho.support.http.MessageReaderFactory;
import com.preemptive.dasho.support.http.MessageWriterFactory;
import com.preemptive.dasho.support.http.Wire;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CharsetEncoder;

public class LoggingSocketConnection
extends DefaultHttpConnection {
    private final ProgressEventListener readTimeoutHandler;
    private final ProgressEventListener writeHandler;
    private final Wire socketFactory;

    public LoggingSocketConnection(String param1, ProgressEventListener param2, ProgressEventListener param3, ProgressEventListener param4, int param5, int param6, CharsetDecoder param7, CharsetEncoder param8, MessageConstraints param9, ContentLengthStrategy param10, ContentLengthStrategy param11, MessageWriterFactory<HttpResponse3> param12, MessageReaderFactory<HttpResponse> param13) {
        super(param1, param5, param6, param7, param8, param9, param10, param11, param12, param13);
        this.readTimeoutHandler = param2;
        this.writeHandler = param3;
        this.socketFactory = new Wire(param4, param1);
    }

    @Override
    public void close() throws IOException {
        if (super.hasRemaining()) {
            if (this.readTimeoutHandler.isProcessRunning()) {
                this.readTimeoutHandler.processData(this.getHost() + ": Close connection");
            }
        } else {
            return;
        }
        super.close();
    }

    @Override
    public void setReadTimeout(int param1) {
        if (this.readTimeoutHandler.isProcessRunning()) {
            this.readTimeoutHandler.processData(this.getHost() + ": set socket timeout to " + param1);
        }
        super.setReadTimeout(param1);
    }

    @Override
    public void shutdownConnection() throws IOException {
        if (this.readTimeoutHandler.isProcessRunning()) {
            this.readTimeoutHandler.processData(this.getHost() + ": Shutdown connection");
        }
        super.shutdownConnection();
    }

    @Override
    public InputStream getInputStream(Socket param1) throws IOException {
        InputStream v2 = super.getInputStream(param1);
        if (this.socketFactory.isEnabled()) {
            v2 = new InstrumentedInputStream(v2, this.socketFactory);
        }
        return v2;
    }

    @Override
    public OutputStream getOutputStream(Socket param1) throws IOException {
        OutputStream v2 = super.getOutputStream(param1);
        if (this.socketFactory.isEnabled()) {
            v2 = new InstrumentedOutputStream(v2, this.socketFactory);
        }
        return v2;
    }

    @Override
    public void onResponseParsed(HttpResponse param1) {
        if (param1 != null && this.writeHandler.isProcessRunning()) {
            this.writeHandler.processData(this.getHost() + " << " + param1.getStatusLine().toString());
            for (AttributeValue v5 : param1.getAllHeaders()) {
                this.writeHandler.processData(this.getHost() + " << " + v5.toString());
            }
        }
    }

    @Override
    public void onRequestSent(HttpResponse3 param1) {
        if (param1 != null && this.writeHandler.isProcessRunning()) {
            this.writeHandler.processData(this.getHost() + " >> " + param1.getRequestLine().toString());
            for (AttributeValue v5 : param1.getAllHeaders()) {
                this.writeHandler.processData(this.getHost() + " >> " + v5.toString());
            }
        }
    }
}
