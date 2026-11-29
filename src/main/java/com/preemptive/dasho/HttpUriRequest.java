package com.preemptive.dasho;

import com.preemptive.dasho.HttpResponse3;
import java.net.URI;

public interface HttpUriRequest
extends HttpResponse3 {
    public URI getUri();

    public boolean isAborted();
}

