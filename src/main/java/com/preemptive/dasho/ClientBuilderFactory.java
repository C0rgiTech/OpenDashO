package com.preemptive.dasho;

import com.preemptive.dasho.HttpClientBuilder;

public class ClientBuilderFactory {
    public static HttpClientBuilder createClientBuilder() {
        return HttpClientBuilder.create();
    }
}

