package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.io.BytecodeSink;
import java.io.IOException;

public class ResponseProcessingHandler
extends AbstractMessageWriter<HttpResponse3> {
    public ResponseProcessingHandler(BytecodeSink param1, HttpLineFormatter param2) {
        super(param1, param2);
    }

    public void completeResponse(HttpResponse3 param1) throws IOException {
        this.lineFormatter.generateRequestLine(this.buffer, param1.getRequestLine());
        this.sessionBuffer.writeEntry(this.buffer);
    }

    @Override
    public void preProcessRequest(HttpResponse3 param1) throws IOException {
    }
}
