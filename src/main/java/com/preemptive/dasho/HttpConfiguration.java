package com.preemptive.dasho;

import com.preemptive.dasho.AnnotationValue;
import com.preemptive.dasho.Connector;
import com.preemptive.dasho.CookieSpec;
import com.preemptive.dasho.DumpRecord;
import com.preemptive.dasho.HeaderMap;
import com.preemptive.dasho.HostPort;
import com.preemptive.dasho.HttpMethodName;
import com.preemptive.dasho.HttpScheme;
import com.preemptive.dasho.JettyVersion;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.MultipartSpec;
import com.preemptive.dasho.Request;
import com.preemptive.dasho.ResourceLoader;
import java.io.IOException;
import java.net.SocketAddress;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.eclipse.jetty.util.annotation.ManagedAttribute;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.component.Dumpable;

@ManagedObject(value="HTTP Configuration")
public class HttpConfiguration
implements Dumpable {
    private static final Logger logger = ResourceLoader.getLogger(HttpConfiguration.class);
    public static final String secureScheme = "Jetty(" + JettyVersion.buildNumber + ")";
    private final List<Customizer> customizers = new CopyOnWriteArrayList<Customizer>();
    private final HeaderMap<Boolean> cookieCompliance = new AnnotationValue<Boolean>();
    private int outputBufferSize = 32768;
    private int outputAggregationSize = this.outputBufferSize / 4;
    private int requestHeaderSize = 8192;
    private int responseHeaderSize = 8192;
    private int headerCacheSize = 1024;
    private int securePort;
    private long idleTimeout = -1L;
    private long stopTimeout = -1L;
    private String requestCookieComplianceName = HttpScheme.HTTPS.getScheme();
    private boolean sendServerVersion = true;
    private boolean sendXPoweredBy = false;
    private boolean sendDateHeader = true;
    private boolean delayDispatchUntilContent = true;
    private boolean persistentConnectionsEnabled = true;
    private int maxErrorDispatches = 10;
    private long minRequestDataRate;
    private long minResponseDataRate;
    private CookieSpec requestCookieCompliance = CookieSpec.RFC6265;
    private CookieSpec responseCookieCompliance = CookieSpec.RFC6265;
    private MultipartSpec httpCompliance = MultipartSpec.LEGACY;
    private boolean notifyRemoteAsyncErrors = true;
    private boolean relativeRedirectAllowed;
    private HostPort localAddressOverride;
    private SocketAddress localSocketAddress;

    public HttpConfiguration() {
        this.cookieCompliance.put(HttpMethodName.SUBSCRIBE.getHttpName(), Boolean.TRUE);
        this.cookieCompliance.put(HttpMethodName.SEARCH.getHttpName(), Boolean.TRUE);
    }

    public List<Customizer> getCustomizers() {
        return this.customizers;
    }

    @ManagedAttribute(value="The size in bytes of the output buffer used to aggregate HTTP output")
    public int getOutputBufferSize() {
        return this.outputBufferSize;
    }

    @ManagedAttribute(value="The maximum size in bytes for HTTP output to be aggregated")
    public int getOutputAggregationSize() {
        return this.outputAggregationSize;
    }

    @ManagedAttribute(value="The maximum allowed size in bytes for an HTTP request header")
    public int getRequestHeaderSize() {
        return this.requestHeaderSize;
    }

    @ManagedAttribute(value="The maximum allowed size in bytes for an HTTP response header")
    public int getResponseHeaderSize() {
        return this.responseHeaderSize;
    }

    @ManagedAttribute(value="The maximum allowed size in Trie nodes for an HTTP header field cache")
    public int getHeaderCacheSize() {
        return this.headerCacheSize;
    }

    @ManagedAttribute(value="The port to which Integral or Confidential security constraints are redirected")
    public int getSecurePort() {
        return this.securePort;
    }

    @ManagedAttribute(value="The scheme with which Integral or Confidential security constraints are redirected")
    public String getSecureScheme() {
        return this.requestCookieComplianceName;
    }

    @ManagedAttribute(value="Whether persistent connections are enabled")
    public boolean getSendServerVersion() {
        return this.persistentConnectionsEnabled;
    }

    @ManagedAttribute(value="The idle timeout in ms for I/O operations during the handling of an HTTP request")
    public long getIdleTimeout() {
        return this.idleTimeout;
    }

    @ManagedAttribute(value="Total timeout in ms for blocking I/O operations. DEPRECATED!", readonly=true)
    @Deprecated
    public long getStopTimeout() {
        return this.stopTimeout;
    }

    @ManagedAttribute(value="Whether to send the Server header in responses")
    public boolean getSendXPoweredBy() {
        return this.sendServerVersion;
    }

    public void dump(Appendable param1, String param2, String param3) throws IOException {
        if (this.getSendXPoweredBy()) {
            if (param2 != null) {
                param1.append(param2);
            }
            param1.append(JettyVersion.gitHash);
            if (param3 != null) {
                param1.append(param3);
            }
        }
    }

    @ManagedAttribute(value="Whether to send the X-Powered-By header in responses")
    public boolean getSendDateHeader() {
        return this.sendXPoweredBy;
    }

    @ManagedAttribute(value="Whether to send the Date header in responses")
    public boolean getDelayDispatchUntilContent() {
        return this.sendDateHeader;
    }

    @ManagedAttribute(value="Whether to delay the application dispatch until content is available")
    public boolean getPersistentConnectionsEnabled() {
        return this.delayDispatchUntilContent;
    }

    public boolean isFormEncodedMethod(String param1) {
        return Boolean.TRUE.equals(this.cookieCompliance.getFirst(param1));
    }

    @ManagedAttribute(value="The minimum request content data rate in bytes per second")
    public long getMinRequestDataRate() {
        return this.minRequestDataRate;
    }

    @ManagedAttribute(value="The minimum response content data rate in bytes per second")
    public long getMinResponseDataRate() {
        return this.minResponseDataRate;
    }

    public CookieSpec getRequestCookieCompliance() {
        return this.requestCookieCompliance;
    }

    public CookieSpec getResponseCookieCompliance() {
        return this.responseCookieCompliance;
    }

    public MultipartSpec getHttpCompliance() {
        return this.httpCompliance;
    }

    @ManagedAttribute(value="Whether relative redirection locations are allowed")
    public boolean getNotifyRemoteAsyncErrors() {
        return this.relativeRedirectAllowed;
    }

    @ManagedAttribute(value="Local SocketAddress override")
    public SocketAddress getLocalSocketAddress() {
        return this.localSocketAddress;
    }

    @ManagedAttribute(value="The server authority if none provided by requests")
    public HostPort getLocalAddressOverride() {
        return this.localAddressOverride;
    }

    @Override
    public void dump(Appendable param1, String param2) throws IOException {
        Dumpable.dump(param1, param2, this, new DumpRecord("customizers", this.customizers), new DumpRecord("formEncodedMethods", this.cookieCompliance.keySet()), "outputBufferSize=" + this.outputBufferSize, "outputAggregationSize=" + this.outputAggregationSize, "requestHeaderSize=" + this.requestHeaderSize, "responseHeaderSize=" + this.responseHeaderSize, "headerCacheSize=" + this.headerCacheSize, "secureScheme=" + this.requestCookieComplianceName, "securePort=" + this.securePort, "idleTimeout=" + this.idleTimeout, "blockingTimeout=" + this.stopTimeout, "sendDateHeader=" + this.sendDateHeader, "sendServerVersion=" + this.sendServerVersion, "sendXPoweredBy=" + this.sendXPoweredBy, "delayDispatchUntilContent=" + this.delayDispatchUntilContent, "persistentConnectionsEnabled=" + this.persistentConnectionsEnabled, "maxErrorDispatches=" + this.maxErrorDispatches, "minRequestDataRate=" + this.minRequestDataRate, "minResponseDataRate=" + this.minResponseDataRate, "cookieCompliance=" + (Object)((Object)this.requestCookieCompliance), "setRequestCookieCompliance=" + (Object)((Object)this.responseCookieCompliance), "notifyRemoteAsyncErrors=" + this.notifyRemoteAsyncErrors, "relativeRedirectAllowed=" + this.relativeRedirectAllowed);
    }

    public String toString() {
        return String.format("%s@%x{%d/%d,%d/%d,%s://:%d,%s}", this.getClass().getSimpleName(), this.hashCode(), this.outputBufferSize, this.outputAggregationSize, this.requestHeaderSize, this.responseHeaderSize, this.requestCookieComplianceName, this.securePort, this.customizers);
    }

    public static interface FormEncodedConfiguration {
    }

    public static interface Customizer {
        public void customize(Connector var1, HttpConfiguration var2, Request var3);
    }
}

