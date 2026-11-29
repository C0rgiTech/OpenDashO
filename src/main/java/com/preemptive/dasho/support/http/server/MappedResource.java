package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.io.PathSpec2;
import org.eclipse.jetty.util.annotation.ManagedAttribute;
import org.eclipse.jetty.util.annotation.ManagedObject;

@ManagedObject(value="Mapped Resource")
public class MappedResource<E>
implements Comparable<MappedResource<E>> {
    private final PathSpec2 pathSpec;
    private final E resource;

    public MappedResource(PathSpec2 param1, E param2) {
        this.pathSpec = param1;
        this.resource = param2;
    }

    @Override
    public int compareTo(MappedResource<E> param1) {
        return this.pathSpec.compareTo(param1.pathSpec);
    }

    public boolean equals(Object param1) {
        if (this == param1) {
            return true;
        }
        if (param1 == null) {
            return false;
        }
        if (this.getClass() != param1.getClass()) {
            return false;
        }
        MappedResource v2 = (MappedResource)param1;
        if (this.pathSpec != null) return this.pathSpec.equals(v2.pathSpec);
        if (v2.pathSpec != null) return false;
        return true;
    }

    @ManagedAttribute(value="path spec", readonly=true)
    public PathSpec2 getPathSpec() {
        return this.pathSpec;
    }

    @ManagedAttribute(value="resource", readonly=true)
    public E getResource() {
        return this.resource;
    }

    public int hashCode() {
        int v1 = 1;
        v1 = 31 + (this.pathSpec == null ? 0 : this.pathSpec.hashCode());
        return v1;
    }

    public String toString() {
        return String.format("MappedResource[pathSpec=%s,resource=%s]", this.pathSpec, this.resource);
    }
}
