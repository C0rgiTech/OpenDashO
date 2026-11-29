package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.text.TextFragmentParser;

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
