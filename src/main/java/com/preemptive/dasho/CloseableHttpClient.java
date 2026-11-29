package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.BodySourceWriter;
import com.preemptive.dasho.DexBuffer;
import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.HttpTransportException;
import com.preemptive.dasho.HttpUriRequest;
import com.preemptive.dasho.ProgressEventListener;
import com.preemptive.dasho.TypeResolverRegistry;
import com.preemptive.dasho.UriUtils;
import java.io.Closeable;
import java.io.IOException;
import java.net.URI;

public abstract class CloseableHttpClient
implements BodySourceWriter,
Closeable {
    private final ProgressEventListener LOG = TypeResolverRegistry.getResolver(this.getClass());

    public abstract DexBuffer executeInternal(HostPort2 var1, HttpResponse3 var2, HttpContext var3) throws IOException, HttpTransportException;

    public DexBuffer execute(HttpUriRequest param1, HttpContext param2) throws IOException, HttpTransportException {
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

    public DexBuffer execute(HttpUriRequest param1) throws IOException, HttpTransportException {
        return this.execute(param1, null);
    }
}

