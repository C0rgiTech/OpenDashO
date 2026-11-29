package com.preemptive.dasho;

import com.preemptive.dasho.BytecodeSink;
import com.preemptive.dasho.HttpLineFormatter;
import com.preemptive.dasho.HttpLineGenerator;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.MessageWriter;
import com.preemptive.dasho.MessageWriterFactory;
import com.preemptive.dasho.ResponseProcessingHandler;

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

