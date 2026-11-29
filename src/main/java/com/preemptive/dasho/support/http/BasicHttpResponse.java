package com.preemptive.dasho.support.http;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.logging.LocalizedMessageResolver;
import com.preemptive.dasho.support.io.ResourceHandleStub;
import java.util.Locale;

public class BasicHttpResponse
extends AbstractHttpMessage
implements HttpResponse {
    private HttpRequestLine statusLine;
    private ProtocolVersion protocolVersion;
    private int statusCode;
    private String reasonPhrase;
    private ResourceHandleStub entity;
    private final LocalizedMessageResolver params;
    private Locale locale;

    public BasicHttpResponse(HttpRequestLine param1, LocalizedMessageResolver param2, Locale param3) {
        this.statusLine = ArgumentAssertions.checkNotNull(param1, "Status line");
        this.protocolVersion = param1.getProtocolVersion();
        this.statusCode = param1.getStatusCode();
        this.reasonPhrase = param1.getReasonPhrase();
        this.params = param2;
        this.locale = param3;
    }

    @Override
    public ProtocolVersion getProtocolVersion() {
        return this.protocolVersion;
    }

    @Override
    public HttpRequestLine getStatusLine() {
        if (this.statusLine != null) return this.statusLine;
        this.statusLine = new BasicStatusLine(this.protocolVersion != null ? this.protocolVersion : HttpProtocolVersion.HTTP_1_1, this.statusCode, this.reasonPhrase != null ? this.reasonPhrase : this.getStatusText(this.statusCode));
        return this.statusLine;
    }

    @Override
    public ResourceHandleStub getEntity() {
        return this.entity;
    }

    @Override
    public void setEntity(ResourceHandleStub param1) {
        this.entity = param1;
    }

    public String getStatusText(int param1) {
        if (this.params == null) return null;
        String string = this.params.getStatusText(param1, this.locale != null ? this.locale : Locale.getDefault());
        return string;
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder();
        v1.append(this.getStatusLine());
        v1.append(' ');
        v1.append(this.headerGroup);
        if (this.entity != null) {
            v1.append(' ');
            v1.append(this.entity);
        }
        return v1.toString();
    }
}
