package com.preemptive.dasho.support.http;

import java.net.URI;

public interface HttpUriRequest
extends HttpResponse3 {
    public URI getUri();

    public boolean isAborted();
}
