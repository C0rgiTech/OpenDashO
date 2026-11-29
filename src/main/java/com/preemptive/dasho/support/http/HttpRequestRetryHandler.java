package com.preemptive.dasho.support.http;

import java.io.IOException;

public interface HttpRequestRetryHandler {
    public boolean retryRequest(IOException var1, int var2, HttpContext var3);
}
