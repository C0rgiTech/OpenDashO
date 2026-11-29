package com.preemptive.dasho.support.http;


public class ClientBuilderFactory {
    public static HttpClientBuilder createClientBuilder() {
        return HttpClientBuilder.create();
    }
}
