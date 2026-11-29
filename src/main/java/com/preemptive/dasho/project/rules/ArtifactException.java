package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.support.http.HttpResponse;
import com.preemptive.dasho.support.logging.ParseException;

public class ArtifactException
extends ParseException {
    private static final long serialVersionUID = -8646722842745617323L;
    private final HttpResponse artifact;

    public ArtifactException(String param1, HttpResponse param2) {
        super(param1);
        this.artifact = param2;
    }

    public HttpResponse getArtifact() {
        return this.artifact;
    }
}
