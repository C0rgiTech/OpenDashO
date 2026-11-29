package com.preemptive.dasho;

import com.preemptive.dasho.HttpContext;
import java.io.IOException;

public interface HttpRequestRetryHandler {
    public boolean retryRequest(IOException var1, int var2, HttpContext var3);
}

