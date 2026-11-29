package com.preemptive.dasho.bytecode.model;

public class AnnotationOrigin {
    public static final AnnotationOrigin EMBEDDED = new AnnotationOrigin(Kind.EMBEDDED, null);
    public static final AnnotationOrigin JAVAX_API = new AnnotationOrigin(Kind.JAVAX_API, null);
    public Kind origin;
    public String detail;

    public AnnotationOrigin(Kind param1, String param2) {
        if (param1 == null) {
            throw new IllegalArgumentException("Origin is null");
        }
        this.origin = param1;
        this.detail = param2;
    }

    public Kind getKind() {
        return this.origin;
    }

    public String toString() {
        return (Object)((Object)this.origin) + ":" + this.detail;
    }

    public static enum Kind {
        EMBEDDED,
        JAVAX_API,
        DESCRIPTOR,
        ANNOTATION;

    }
}
