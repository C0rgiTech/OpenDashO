package com.preemptive.dasho;

import com.preemptive.dasho.ChunkedEncodingFields;
import com.preemptive.dasho.ContentLengthStrategy;
import com.preemptive.dasho.DefaultHttpConnection;
import com.preemptive.dasho.DefaultResponseReaderFactory;
import com.preemptive.dasho.HttpResponse;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.HttpRouteImpl;
import com.preemptive.dasho.LoggingSocketConnection;
import com.preemptive.dasho.ManagedHttpClientConnection;
import com.preemptive.dasho.MessageHandlingConfig;
import com.preemptive.dasho.MessageReaderFactory;
import com.preemptive.dasho.MessageWriterFactory;
import com.preemptive.dasho.ProgressEventListener;
import com.preemptive.dasho.RecordCreator;
import com.preemptive.dasho.TransferEncodingFields;
import com.preemptive.dasho.TypeAdapterFactory;
import com.preemptive.dasho.TypeResolverRegistry;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CharsetEncoder;
import java.nio.charset.CodingErrorAction;
import java.util.concurrent.atomic.AtomicLong;

public class HttpClientFactory
implements RecordCreator<HttpRouteImpl, ManagedHttpClientConnection> {
    private static final AtomicLong COUNTER = new AtomicLong();
    public static final HttpClientFactory INSTANCE = new HttpClientFactory();
    private final ProgressEventListener classLogger = TypeResolverRegistry.getResolver(DefaultHttpConnection.class);
    private final ProgressEventListener headerLogger = TypeResolverRegistry.lookup("org.apache.http.headers");
    private final ProgressEventListener wireLogger = TypeResolverRegistry.lookup("org.apache.http.wire");
    private final MessageWriterFactory<HttpResponse3> responseParserFactory;
    private final MessageReaderFactory<HttpResponse> requestWriterFactory;
    private final ContentLengthStrategy requestContentStrategy;
    private final ContentLengthStrategy responseContentStrategy;

    public HttpClientFactory(MessageWriterFactory<HttpResponse3> param1, MessageReaderFactory<HttpResponse> param2, ContentLengthStrategy param3, ContentLengthStrategy param4) {
        this.responseParserFactory = param1 != null ? param1 : TypeAdapterFactory.INSTANCE;
        this.requestWriterFactory = param2 != null ? param2 : DefaultResponseReaderFactory.INSTANCE;
        this.requestContentStrategy = param3 != null ? param3 : TransferEncodingFields.INSTANCE;
        this.responseContentStrategy = param4 != null ? param4 : ChunkedEncodingFields.INSTANCE;
    }

    public HttpClientFactory(MessageWriterFactory<HttpResponse3> param1, MessageReaderFactory<HttpResponse> param2) {
        this(param1, param2, null, null);
    }

    public HttpClientFactory() {
        this(null, null);
    }

    @Override
    public ManagedHttpClientConnection createClient(HttpRouteImpl param1, MessageHandlingConfig param2) {
        return this.createHttpClient(param1, param2);
    }

    public ManagedHttpClientConnection createHttpClient(HttpRouteImpl param1, MessageHandlingConfig param2) {
        CodingErrorAction v8;
        MessageHandlingConfig v3 = param2 != null ? param2 : MessageHandlingConfig.DEFAULT;
        CharsetDecoder v4 = null;
        CharsetEncoder v5 = null;
        Charset v6 = v3.getCharset();
        CodingErrorAction v7 = v3.getMalformedInputAction() != null ? v3.getMalformedInputAction() : CodingErrorAction.REPORT;
        CodingErrorAction codingErrorAction = v8 = v3.getUnmappableInputAction() != null ? v3.getUnmappableInputAction() : CodingErrorAction.REPORT;
        if (v6 != null) {
            v4 = v6.newDecoder();
            v4.onMalformedInput(v7);
            v4.onUnmappableCharacter(v8);
            v5 = v6.newEncoder();
            v5.onMalformedInput(v7);
            v5.onUnmappableCharacter(v8);
        }
        String v9 = "http-outgoing-" + Long.toString(COUNTER.getAndIncrement());
        return new LoggingSocketConnection(v9, this.classLogger, this.headerLogger, this.wireLogger, v3.getBufferSize(), v3.getFragmentSizeHint(), v4, v5, v3.getMessageConstraints(), this.requestContentStrategy, this.responseContentStrategy, this.responseParserFactory, this.requestWriterFactory);
    }
}

