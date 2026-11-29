package com.preemptive.dasho;

import com.preemptive.dasho.DefaultHttpResponseFactory;
import com.preemptive.dasho.ElementBuilder;
import com.preemptive.dasho.HttpResponse;
import com.preemptive.dasho.HttpVersionParser;
import com.preemptive.dasho.MessageConstraints;
import com.preemptive.dasho.MessageReader;
import com.preemptive.dasho.MessageReaderFactory;
import com.preemptive.dasho.RequestRetryStrategy;
import com.preemptive.dasho.SessionInputBuffer;
import com.preemptive.dasho.TextFragmentParser;

public class SimpleResponseReaderFactory
implements MessageReaderFactory<HttpResponse> {
    public static final SimpleResponseReaderFactory INSTANCE = new SimpleResponseReaderFactory();
    private final TextFragmentParser params;
    private final ElementBuilder responseFactory;

    public SimpleResponseReaderFactory(TextFragmentParser param1, ElementBuilder param2) {
        this.params = param1 != null ? param1 : HttpVersionParser.INSTANCE;
        this.responseFactory = param2 != null ? param2 : DefaultHttpResponseFactory.INSTANCE;
    }

    public SimpleResponseReaderFactory() {
        this(null, null);
    }

    @Override
    public MessageReader<HttpResponse> create(SessionInputBuffer param1, MessageConstraints param2) {
        return new RequestRetryStrategy(param1, this.params, this.responseFactory, param2);
    }
}

