package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.text.TextFragmentParser;

public class DefaultResponseReaderFactory
implements MessageReaderFactory<HttpResponse> {
    public static final DefaultResponseReaderFactory INSTANCE = new DefaultResponseReaderFactory();
    private final TextFragmentParser params;
    private final ElementBuilder responseFactory;

    public DefaultResponseReaderFactory(TextFragmentParser param1, ElementBuilder param2) {
        this.params = param1 != null ? param1 : HttpVersionParser.INSTANCE;
        this.responseFactory = param2 != null ? param2 : DefaultHttpResponseFactory.INSTANCE;
    }

    public DefaultResponseReaderFactory() {
        this(null, null);
    }

    @Override
    public MessageReader<HttpResponse> create(SessionInputBuffer param1, MessageConstraints param2) {
        return new DefaultHttpResponseParser(param1, this.params, this.responseFactory, param2);
    }
}
