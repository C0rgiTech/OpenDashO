package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.logging.ParseException;
import java.io.IOException;

public interface HttpRequestExecutor {
    public CloseableHttpResponse execute(HttpRouteImpl var1, RequestWrapper var2, RequestConfig var3, HttpExecutionAware var4) throws IOException, ParseException;
}
