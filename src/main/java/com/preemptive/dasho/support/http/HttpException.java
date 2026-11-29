package com.preemptive.dasho.support.http;

public class HttpException
extends RuntimeException {
    public final int statusCode;
    public final String reasonPhrase;

    public HttpException() {
        this(400, null);
    }

    public HttpException(int param1) {
        this(param1, null);
    }

    public HttpException(String param1) {
        this(400, param1);
    }

    public HttpException(String param1, Throwable param2) {
        this(400, param1, param2);
    }

    public HttpException(int param1, String param2) {
        this(param1, param2, null);
    }

    public HttpException(int param1, String param2, Throwable param3) {
        super(param1 + ": " + param2, param3);
        this.statusCode = param1;
        this.reasonPhrase = param2;
    }

    public int getStatusCode() {
        return this.statusCode;
    }

    public String getReasonPhrase() {
        return this.reasonPhrase;
    }
}
