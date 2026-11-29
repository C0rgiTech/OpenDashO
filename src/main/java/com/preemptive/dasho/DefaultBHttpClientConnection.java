package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.ContentLengthStrategy;
import com.preemptive.dasho.HttpClientConnection;
import com.preemptive.dasho.HttpEntityEnclosingRequest;
import com.preemptive.dasho.HttpMessageExchange;
import com.preemptive.dasho.HttpResponse;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.MessageConstraints;
import com.preemptive.dasho.MessageReader;
import com.preemptive.dasho.MessageReaderFactory;
import com.preemptive.dasho.MessageWriter;
import com.preemptive.dasho.MessageWriterFactory;
import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.ResourceHandleStub;
import com.preemptive.dasho.SimpleResponseReaderFactory;
import com.preemptive.dasho.TypeAdapterFactory;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CharsetEncoder;

public class DefaultBHttpClientConnection
extends HttpClientConnection
implements HttpMessageExchange {
    private final MessageReader<HttpResponse> responseParser;
    private final MessageWriter<HttpResponse3> requestWriter;

    public DefaultBHttpClientConnection(int param1, int param2, CharsetDecoder param3, CharsetEncoder param4, MessageConstraints param5, ContentLengthStrategy param6, ContentLengthStrategy param7, MessageWriterFactory<HttpResponse3> param8, MessageReaderFactory<HttpResponse> param9) {
        super(param1, param2, param3, param4, param5, param6, param7);
        this.requestWriter = (param8 != null ? param8 : TypeAdapterFactory.INSTANCE).createWriter(this.getGenerator());
        this.responseParser = (param9 != null ? param9 : SimpleResponseReaderFactory.INSTANCE).create(this.getParser(), param5);
    }

    public void onResponseParsed(HttpResponse param1) {
    }

    public void onRequestSent(HttpResponse3 param1) {
    }

    @Override
    public void bind(Socket param1) throws IOException {
        super.bind(param1);
    }

    @Override
    public boolean isResponseAvailable(int param1) throws IOException {
        this.open();
        try {
            return this.fillInterested(param1);
        }
        catch (SocketTimeoutException socketTimeoutException) {
            return false;
        }
    }

    @Override
    public void receiveResponseEntity(HttpResponse3 param1) throws ParseException, IOException {
        ArgumentAssertions.checkNotNull(param1, "HTTP request");
        this.open();
        this.requestWriter.writeMessage(param1);
        this.onRequestSent(param1);
        this.stopClient();
    }

    @Override
    public void sendRequestEntity(HttpEntityEnclosingRequest param1) throws ParseException, IOException {
        ArgumentAssertions.checkNotNull(param1, "HTTP request");
        this.open();
        ResourceHandleStub v2 = param1.getEntity();
        if (v2 == null) {
            return;
        }
        OutputStream v3 = this.getRequestOutputStream(param1);
        v2.writeTo(v3);
        v3.close();
    }

    @Override
    public HttpResponse receiveResponseHeader() throws ParseException, IOException {
        this.open();
        HttpResponse v1 = this.responseParser.getCurrentState();
        this.onResponseParsed(v1);
        if (v1.getStatusLine().getStatusCode() >= 200) {
            this.startClient();
        }
        return v1;
    }

    @Override
    public void receiveResponseEntity(HttpResponse param1) throws ParseException, IOException {
        ArgumentAssertions.checkNotNull(param1, "HTTP response");
        this.open();
        ResourceHandleStub v2 = this.getResponse(param1);
        param1.setEntity(v2);
    }

    @Override
    public void flush() throws IOException {
        this.open();
        this.flush();
    }
}

