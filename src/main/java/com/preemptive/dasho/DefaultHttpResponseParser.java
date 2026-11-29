package com.preemptive.dasho;

import com.preemptive.dasho.AbstractElement;
import com.preemptive.dasho.BoundsCounter;
import com.preemptive.dasho.DefaultHttpResponseFactory;
import com.preemptive.dasho.ElementBuilder;
import com.preemptive.dasho.GrowableCharBuffer;
import com.preemptive.dasho.HttpRequestLine;
import com.preemptive.dasho.HttpResponse;
import com.preemptive.dasho.MessageConstraints;
import com.preemptive.dasho.NoHttpResponseException;
import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.ProgressEventListener;
import com.preemptive.dasho.SessionInputBuffer;
import com.preemptive.dasho.SessionInputParser;
import com.preemptive.dasho.TextFragmentParser;
import com.preemptive.dasho.TypeResolverRegistry;
import java.io.IOException;

public class DefaultHttpResponseParser
extends SessionInputParser<HttpResponse> {
    private final ProgressEventListener lineParser = TypeResolverRegistry.getResolver(this.getClass());
    private final ElementBuilder constraints;
    private final GrowableCharBuffer lineBuffer;

    public DefaultHttpResponseParser(SessionInputBuffer param1, TextFragmentParser param2, ElementBuilder param3, MessageConstraints param4) {
        super(param1, param2, param4);
        this.constraints = param3 != null ? param3 : DefaultHttpResponseFactory.INSTANCE;
        this.lineBuffer = new GrowableCharBuffer(128);
    }

    public HttpResponse parseResponse(SessionInputBuffer param1) throws IOException, ParseException {
        int v2 = 0;
        while (true) {
            this.lineBuffer.clear();
            int v42 = param1.readLine(this.lineBuffer);
            if (v42 == -1 && v2 == 0) {
                throw new NoHttpResponseException("The target server failed to respond");
            }
            BoundsCounter v3 = new BoundsCounter(0, this.lineBuffer.length());
            if (this.endPoint.isVersionPresent(this.lineBuffer, v3)) {
                return this.constraints.newHttpResponse(this.endPoint.parseRequestLine(this.lineBuffer, v3), null);
            }
            if (v42 == -1) throw new AbstractElement("The server failed to respond with a valid HTTP response");
            if (this.hasGarbageAfterHeaders(this.lineBuffer, v2)) {
                throw new AbstractElement("The server failed to respond with a valid HTTP response");
            }
            if (this.lineParser.isProcessRunning()) {
                this.lineParser.processData("Garbage in response: " + this.lineBuffer.toString());
            }
            ++v2;
        }
    }

    @Override
    public HttpResponse retryRequestBridge(SessionInputBuffer param1) throws IOException, ParseException, ScanRuntimeException {
        return this.parseResponse(param1);
    }

    public boolean hasGarbageAfterHeaders(GrowableCharBuffer param1, int param2) {
        return false;
    }
}

