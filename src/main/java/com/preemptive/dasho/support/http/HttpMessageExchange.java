package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.io.CloseableBuffer;
import com.preemptive.dasho.support.logging.ParseException;
import java.io.IOException;

public interface HttpMessageExchange
extends CloseableBuffer {
    public boolean isResponseAvailable(int var1) throws IOException;

    public void receiveResponseEntity(HttpResponse3 var1) throws ParseException, IOException;

    public void sendRequestEntity(HttpEntityEnclosingRequest var1) throws ParseException, IOException;

    public HttpResponse receiveResponseHeader() throws ParseException, IOException;

    public void receiveResponseEntity(HttpResponse var1) throws ParseException, IOException;

    public void flush() throws IOException;
}
