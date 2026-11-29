package com.preemptive.dasho;

import com.preemptive.dasho.PathMatchInfo;
import com.preemptive.dasho.PathSpec2;

public class MappedResource2<E> {
    private final E resource;
    private final PathSpec2 pathSpec;
    private final PathMatchInfo mapping;

    public MappedResource2(E param1, PathSpec2 param2, PathMatchInfo param3) {
        this.resource = param1;
        this.pathSpec = param2;
        this.mapping = param3;
    }

    public PathSpec2 getPathSpec() {
        return this.pathSpec;
    }

    public E getResource() {
        return this.resource;
    }

    public String getPathMatch() {
        return this.mapping.getPathMatch();
    }

    public String getPathInfo() {
        return this.mapping.getPathInfo();
    }
}

