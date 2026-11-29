package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.io.BytecodeSink;

public class TypeAdapterFactory
implements MessageWriterFactory<HttpResponse3> {
    public static final TypeAdapterFactory INSTANCE = new TypeAdapterFactory();
    private final HttpLineFormatter defaultFactory;

    public TypeAdapterFactory(HttpLineFormatter param1) {
        this.defaultFactory = param1 != null ? param1 : HttpLineGenerator.INSTANCE;
    }

    public TypeAdapterFactory() {
        this(null);
    }

    @Override
    public MessageWriter<HttpResponse3> createWriter(BytecodeSink param1) {
        return new ResponseProcessingHandler(param1, this.defaultFactory);
    }
}
