package com.preemptive.dasho;

import com.preemptive.dasho.DexBuffer;
import com.preemptive.dasho.HttpExecutionAware;
import com.preemptive.dasho.HttpRouteImpl;
import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.RequestConfig;
import com.preemptive.dasho.RequestWrapper;
import java.io.IOException;

public interface HttpRequestExecutor {
    public DexBuffer execute(HttpRouteImpl var1, RequestWrapper var2, RequestConfig var3, HttpExecutionAware var4) throws IOException, ParseException;
}

