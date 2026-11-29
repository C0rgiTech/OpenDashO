package com.preemptive.dasho;

import com.preemptive.dasho.AbstractConnectionFactory;
import com.preemptive.dasho.ChunkedStream;
import com.preemptive.dasho.Connector;
import com.preemptive.dasho.HttpCompliance;
import com.preemptive.dasho.HttpConfiguration;
import com.preemptive.dasho.HttpConnection2;
import com.preemptive.dasho.HttpVersion;
import com.preemptive.dasho.NetworkConnection;
import org.eclipse.jetty.util.annotation.Name;

public class HttpConnectionFactory2
extends AbstractConnectionFactory
implements HttpConfiguration.FormEncodedConfiguration {
    private final HttpConfiguration configuration;
    private HttpCompliance compliance;
    private boolean secure = false;

    public HttpConnectionFactory2() {
        this(new HttpConfiguration());
    }

    public HttpConnectionFactory2(@Name(value="config") HttpConfiguration param1) {
        this(param1, null);
    }

    public HttpConnectionFactory2(@Name(value="config") HttpConfiguration param1, @Name(value="compliance") HttpCompliance param2) {
        super(HttpVersion.HTTP_1_1.asString());
        this.configuration = param1;
        HttpCompliance httpCompliance = this.compliance = param2 == null ? HttpCompliance.RFC7230 : param2;
        if (param1 != null) {
            this.addBean(this.configuration);
            return;
        }
        throw new IllegalArgumentException("Null HttpConfiguration");
    }

    public boolean isSecure() {
        return this.secure;
    }

    @Override
    public ChunkedStream newConnection(Connector param1, NetworkConnection param2) {
        HttpConnection2 v3 = new HttpConnection2(this.configuration, param1, param2, this.compliance, this.isSecure());
        this.newConnection(v3, param1, param2);
        return v3;
    }
}

