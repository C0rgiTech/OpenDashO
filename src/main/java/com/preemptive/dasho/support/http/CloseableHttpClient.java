package com.preemptive.dasho.support.http;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.io.BodySourceWriter;
import com.preemptive.dasho.support.logging.ProgressEventListener;
import com.preemptive.dasho.bytecode.analysis.TypeResolverRegistry;
import java.io.Closeable;
import java.io.IOException;
import java.net.URI;

public abstract class CloseableHttpClient
implements BodySourceWriter,
Closeable {
    private final ProgressEventListener LOG = TypeResolverRegistry.getResolver(this.getClass());

    public abstract CloseableHttpResponse executeInternal(HostPort2 var1, HttpResponse3 var2, HttpContext var3) throws IOException, HttpTransportException;

    public CloseableHttpResponse execute(HttpUriRequest param1, HttpContext param2) throws IOException, HttpTransportException {
        ArgumentAssertions.checkNotNull(param1, "HTTP request");
        return this.executeInternal(CloseableHttpClient.determineTarget(param1), param1, param2);
    }

    private static HostPort2 determineTarget(HttpUriRequest param0) throws HttpTransportException {
        HostPort2 v1 = null;
        URI v2 = param0.getUri();
        if (v2.isAbsolute() && (v1 = UriUtils.extractHost(v2)) == null) {
            throw new HttpTransportException("URI does not specify a valid host name: " + v2);
        }
        return v1;
    }

    public CloseableHttpResponse execute(HttpUriRequest param1) throws IOException, HttpTransportException {
        return this.execute(param1, null);
    }
}
