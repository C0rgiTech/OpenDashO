package com.preemptive.dasho;

import com.preemptive.dasho.AbstractHttpRequest;
import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.CharsetConstants;
import com.preemptive.dasho.CharsetWhitespaceUtil;
import com.preemptive.dasho.ConnectionConfigHolder;
import com.preemptive.dasho.HeaderGroup;
import com.preemptive.dasho.HttpEntityEnclosingRequest;
import com.preemptive.dasho.HttpRequestConfig;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.HttpUriRequest;
import com.preemptive.dasho.MimeType;
import com.preemptive.dasho.NameValuePair2;
import com.preemptive.dasho.ProtocolVersion;
import com.preemptive.dasho.ResourceHandleStub;
import com.preemptive.dasho.URLEncodedUtils;
import com.preemptive.dasho.UriBuilder;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.Charset;
import java.util.List;

public class RequestBuilder {
    private String method;
    private Charset charset = CharsetConstants.UTF_8;
    private ProtocolVersion version;
    private URI uri;
    private HeaderGroup host;
    private ResourceHandleStub entity;
    private List<NameValuePair2> headers;
    private HttpRequestConfig config;

    public RequestBuilder(String param1) {
        this.method = param1;
    }

    public RequestBuilder() {
        this(null);
    }

    public static RequestBuilder copy(HttpResponse3 param0) {
        ArgumentAssertions.checkNotNull(param0, "HTTP request");
        return new RequestBuilder().copyFrom(param0);
    }

    private final RequestBuilder copyFrom(HttpResponse3 param1) {
        if (param1 == null) {
            return this;
        }
        this.method = param1.getRequestLine().getStatusLine();
        this.version = param1.getRequestLine().getProtocolVersion();
        if (this.host == null) {
            this.host = new HeaderGroup();
        }
        this.host.clear();
        this.host.setHeaders(param1.getAllHeaders());
        this.headers = null;
        this.entity = null;
        if (param1 instanceof HttpEntityEnclosingRequest) {
            ResourceHandleStub v2 = ((HttpEntityEnclosingRequest)param1).getEntity();
            MimeType v3 = MimeType.withCharset(v2);
            if (v3 != null && v3.getValue().equals(MimeType.APPLICATION_FORM_URLENCODED.getValue())) {
                try {
                    this.charset = v3.getCharset();
                    List<NameValuePair2> v4 = URLEncodedUtils.parseEntity(v2);
                    if (!v4.isEmpty()) {
                        this.headers = v4;
                    }
                }
                catch (IOException iOException) {}
            } else {
                this.entity = v2;
            }
        }
        this.uri = param1 instanceof HttpUriRequest ? ((HttpUriRequest)param1).getUri() : URI.create(param1.getRequestLine().getReasonPhrase());
        if (!(param1 instanceof ConnectionConfigHolder)) {
            this.config = null;
            return this;
        }
        this.config = ((ConnectionConfigHolder)((Object)param1)).getConfig();
        return this;
    }

    public RequestBuilder setUri(URI param1) {
        this.uri = param1;
        return this;
    }

   public HttpUriRequest build() {
      var v1 = this.uri != null ? this.uri : URI.create("/");
      var v2 = this.entity;
      if (this.headers != null && !this.headers.isEmpty()) {
         if (v2 == null && ("POST".equalsIgnoreCase(this.method) || "PUT".equalsIgnoreCase(this.method))) {
            v2 = new UrlEncodedFormEntity(this.headers, this.charset != null ? this.charset : CharsetWhitespaceUtil.UTF_8);
         } else {
            try {
               v1 = new UriBuilder(v1).setCharset(this.charset).setFragment(this.headers).buildUri();
            } catch (URISyntaxException var5) {
            }
         }
      }

      Object v4;
      if (v2 == null) {
         v4 = new RequestBuilder.BasicRequest(this.method);
      } else {
         var v3 = new RequestBuilder.EntityEnclosingRequest(this.method);
         v3.setEntity((ResourceHandleStub)v2);
         v4 = v3;
      }

      ((AbstractHttpRequest)v4).setVersion(this.version);
      ((AbstractHttpRequest)v4).setUri(v1);
      if (this.host != null) {
         ((AbstractHttpRequest)v4).setHeaders(this.host.getAllHeaders());
      }

      ((AbstractHttpRequest)v4).setConfig(this.config);
      return (HttpUriRequest)v4;
   }

    public String toString() {
        StringBuilder v1 = new StringBuilder();
        v1.append("RequestBuilder [method=");
        v1.append(this.method);
        v1.append(", charset=");
        v1.append(this.charset);
        v1.append(", version=");
        v1.append(this.version);
        v1.append(", uri=");
        v1.append(this.uri);
        v1.append(", headerGroup=");
        v1.append(this.host);
        v1.append(", entity=");
        v1.append(this.entity);
        v1.append(", parameters=");
        v1.append(this.headers);
        v1.append(", config=");
        v1.append(this.config);
        v1.append("]");
        return v1.toString();
    }

    public static class EntityEnclosingRequest
    extends com.preemptive.dasho.EntityEnclosingRequest {
      @Override
      public boolean isAborted() {
         return false;
      }

        private final String method;

        public EntityEnclosingRequest(String param1) {
            this.method = param1;
        }

        @Override
        public String getMethod() {
            return this.method;
        }
    }

    public static class BasicRequest
    extends AbstractHttpRequest {
      @Override
      public boolean isAborted() {
         return false;
      }

        private final String method;

        public BasicRequest(String param1) {
            this.method = param1;
        }

        @Override
        public String getMethod() {
            return this.method;
        }
    }
}

