package com.preemptive.dasho;

import com.preemptive.dasho.DefaultHttpResponseFactory;
import com.preemptive.dasho.DefaultHttpResponseParser;
import com.preemptive.dasho.ElementBuilder;
import com.preemptive.dasho.HttpResponse;
import com.preemptive.dasho.HttpVersionParser;
import com.preemptive.dasho.MessageConstraints;
import com.preemptive.dasho.MessageReader;
import com.preemptive.dasho.MessageReaderFactory;
import com.preemptive.dasho.SessionInputBuffer;
import com.preemptive.dasho.TextFragmentParser;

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

