package com.preemptive.dasho;

import com.preemptive.dasho.HttpStatusLine;
import com.preemptive.dasho.ResourceArchive;

public interface HttpResponse3
extends ResourceArchive {
    public HttpStatusLine getRequestLine();
}

