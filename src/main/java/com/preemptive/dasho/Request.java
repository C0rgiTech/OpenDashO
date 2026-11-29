package com.preemptive.dasho;

import com.preemptive.dasho.AsyncDispatchEvent;
import com.preemptive.dasho.AsyncRequestWrapper;
import com.preemptive.dasho.AttributeContext;
import com.preemptive.dasho.AttributesMap;
import com.preemptive.dasho.ContextHandler;
import com.preemptive.dasho.Cookie;
import com.preemptive.dasho.CookieCache;
import com.preemptive.dasho.CredentialsProvider2;
import com.preemptive.dasho.HostPort;
import com.preemptive.dasho.HostPortHttpField;
import com.preemptive.dasho.HttpChannel;
import com.preemptive.dasho.HttpCompliance;
import com.preemptive.dasho.HttpConnection2;
import com.preemptive.dasho.HttpException;
import com.preemptive.dasho.HttpFieldHeader;
import com.preemptive.dasho.HttpHeaderValue;
import com.preemptive.dasho.HttpInput;
import com.preemptive.dasho.HttpMethodName;
import com.preemptive.dasho.HttpResponse2;
import com.preemptive.dasho.HttpScheme;
import com.preemptive.dasho.HttpUri;
import com.preemptive.dasho.HttpVersion;
import com.preemptive.dasho.InternalRuntimeException;
import com.preemptive.dasho.JettyHttpServer;
import com.preemptive.dasho.JettyRequestState;
import com.preemptive.dasho.LazyAttributes;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.MultiPartFormData;
import com.preemptive.dasho.MultiValueMap;
import com.preemptive.dasho.MultipartSpec;
import com.preemptive.dasho.MutableHttpFields;
import com.preemptive.dasho.OptionLookup;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.ResponseContent;
import com.preemptive.dasho.ServletAsyncContext;
import com.preemptive.dasho.Session;
import com.preemptive.dasho.SessionHandler;
import com.preemptive.dasho.StreamRedirector;
import com.preemptive.dasho.StringCache;
import com.preemptive.dasho.SubjectContext;
import com.preemptive.dasho.URIUtil;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.charset.UnsupportedCharsetException;
import java.security.Principal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Enumeration;
import java.util.EventListener;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import javax.servlet.AsyncContext;
import javax.servlet.AsyncListener;
import javax.servlet.DispatcherType;
import javax.servlet.MultipartConfigElement;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.ServletInputStream;
import javax.servlet.ServletRequest;
import javax.servlet.ServletRequestAttributeEvent;
import javax.servlet.ServletRequestAttributeListener;
import javax.servlet.ServletRequestWrapper;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpUpgradeHandler;
import javax.servlet.http.Part;
import org.eclipse.jetty.http.HttpHeader;
import org.eclipse.jetty.util.UrlEncoded;

public class Request
implements HttpServletRequest {
    private static final Logger LOG = ResourceLoader.getLogger(Request.class);
    private static final Collection<Locale> sessionListeners = Collections.singleton(Locale.getDefault());
    private static final MultiValueMap<String> defaultHeaders = new MultiValueMap();
    private final HttpChannel inputStream;
    private final List<ServletRequestAttributeListener> eventListeners = new ArrayList<ServletRequestAttributeListener>();
    private final HttpInput channel;
    private ResponseContent.StreamContent dispatcherType;
    private String method;
    private String requestURI;
    private String pathInfo;
    private String queryString;
    private Object asyncContext = null;
    private boolean asyncStarted;
    private boolean asyncSupported;
    private boolean secure = false;
    private boolean handled = false;
    private boolean committed;
    private boolean inputClosed = false;
    private AttributeContext context;
    private SubjectContext subjectContext;
    private String servletPath;
    private String serverName;
    private ContextHandler.Context remoteAddress;
    private ContextHandler.Context localAddress;
    private CookieCache httpURI;
    private DispatcherType dispatcherTypeEnum;
    private int inputState = 0;
    private BufferedReader reader;
    private String characterEncoding;
    private MultiValueMap<String> headers;
    private MultiValueMap<String> trailers;
    private MultiValueMap<String> attributes;
    private String protocol;
    private InetSocketAddress remoteSocketAddress;
    private String authType;
    private CredentialsProvider2.AuthScope principal;
    private HttpSession session;
    private SessionHandler sessionHandler;
    private long timeStamp;
    private MultiPartFormData multiPart;
    private ServletAsyncContext sessionManager;
    private List<Session> attributeList;

    private static boolean hasSessionCookie(MultiValueMap<String> param0) {
        if (param0 != defaultHeaders) return false;
        return true;
    }

    public static Request wrapRequest(ServletRequest param0) {
        if (param0 instanceof Request) {
            return (Request)param0;
        }
        var v1 = param0.getAttribute(HttpChannel.class.getName());
        if (v1 instanceof HttpChannel) {
            return ((HttpChannel)v1).getConnection();
        }
        while (param0 instanceof ServletRequestWrapper) {
            param0 = ((ServletRequestWrapper)param0).getRequest();
        }
        if (!(param0 instanceof Request)) {
            return null;
        }
        return (Request)param0;
    }

    public Request(HttpChannel param1, HttpInput param2) {
        this.inputStream = param1;
        this.channel = param2;
    }

    public MutableHttpFields getChannel() {
        ResponseContent.StreamContent v1 = this.dispatcherType;
        return v1 == null ? null : v1.getByteBufferPool();
    }

    public HttpInput getConnector() {
        return this.channel;
    }

    public void addListener(EventListener param1) {
        if (param1 instanceof ServletRequestAttributeListener) {
            this.eventListeners.add((ServletRequestAttributeListener)param1);
        }
        if (!(param1 instanceof AsyncListener)) {
            return;
        }
        throw new IllegalArgumentException(param1.getClass().toString());
    }

    public void setSession(HttpSession param1) {
        if (!(param1 instanceof Session)) {
            return;
        }
        if (this.attributeList == null) {
            this.attributeList = new ArrayList<Session>();
        }
        if (LOG.isDebugEnabled()) {
            LOG.debug("Request {} entering session={}", this, param1);
        }
        this.attributeList.add((Session)param1);
    }

    private final void sessionCreated(Session param1) {
        ServletContext v2;
        ContextHandler v3;
        if (LOG.isDebugEnabled()) {
            LOG.debug("Request {} leaving session {}", this, param1);
        }
        if ((v3 = ContextHandler.getContext(v2 = param1.getServletContext())) == null) {
            param1.getSessionHandler().completeSession(param1);
            return;
        }
        v3.runInContext(this, () -> param1.getSessionHandler().completeSession(param1));
    }

    private final void sessionDestroyed(Session param1) {
        ServletContext v2;
        ContextHandler v3;
        if (LOG.isDebugEnabled()) {
            LOG.debug("Response {} committing for session {}", this, param1);
        }
        if ((v3 = ContextHandler.getContext(v2 = param1.getServletContext())) == null) {
            param1.getSessionHandler().removeSession(param1);
            return;
        }
        v3.runInContext(this, () -> param1.getSessionHandler().removeSession(param1));
    }

   private final MultiValueMap<String> getHeaders() {
      if (!this.committed) {
         this.committed = true;
         if (this.trailers == null) {
            try {
               this.closeInput();
            } catch (IllegalArgumentException | IllegalStateException var3) {
               LOG.debug2(var3.toString());
               throw new HttpException("Unable to parse form content", var3);
            }
         }
      }

      if (this.headers == null) {
         try {
            this.resetAsyncState();
         } catch (IllegalArgumentException | IllegalStateException var2) {
            throw new HttpException("Unable to parse URI query", var2);
         }
      }

      if (hasSessionCookie(this.headers) || this.headers.size() == 0) {
         this.attributes = this.trailers;
      } else if (hasSessionCookie(this.trailers) || this.trailers.size() == 0) {
         this.attributes = this.headers;
      } else if (this.attributes == null) {
         this.attributes = new MultiValueMap<>();
         this.attributes.merge(this.headers);
         this.attributes.merge(this.trailers);
      }

      var v1 = this.attributes;
      return v1 == null ? defaultHeaders : v1;
   }

    private final void resetAsyncState() {
        UnsupportedEncodingException v22;
        block4: {
            ResponseContent.StreamContent v1 = this.dispatcherType;
            if (v1 == null || v1.getInputStream() == null || !v1.getInputStream().hasQuery()) {
                this.headers = defaultHeaders;
                return;
            }
            this.headers = new MultiValueMap();
            if (this.protocol == null) {
                v1.getInputStream().appendDecodedPath(this.headers);
                return;
            }
            try {
                v1.getInputStream().appendPath(this.headers, this.protocol);
                return;
            }
            catch (UnsupportedEncodingException v23) {
                v22 = v23;
                if (!LOG.isDebugEnabled()) break block4;
                LOG.debug(v22);
                return;
            }
        }
        LOG.debug2(v22.toString(), new Object[0]);
    }

    private final boolean isHttp11() {
        String v1 = this.getChannel().getValue(HttpHeader.CONTENT_ENCODING);
        if (v1 == null) {
            return true;
        }
        return HttpHeaderValue.IDENTITY.checkBoolean(v1);
    }

    private final void closeInput() {
        String v3;
        String v1 = this.getContentType();
        if (v1 != null && !v1.isEmpty()) {
            this.trailers = new MultiValueMap();
            int v2 = this.getContentLength();
            if (v2 == 0) return;
            if (this.inputState != 0) return;
            v3 = MutableHttpFields.getStringValue(v1, null);
            if (OptionLookup.OptionKind.UNKNOWN.matches(v3) && this.inputStream.getHttpConfiguration().isFormEncodedMethod(this.getMethod())) {
                if (this.dispatcherType != null && !this.isHttp11()) {
                    throw new HttpException(415, "Unsupported Content-Encoding");
                }
                Request request = this;
                request.setHeaders(request.trailers);
                return;
            }
        } else {
            this.trailers = defaultHeaders;
            return;
        }
        if (!OptionLookup.OptionKind.TRUE.matches(v3)) return;
        if (this.getAttribute("org.eclipse.jetty.multipartConfig") == null) return;
        if (this.multiPart != null) return;
        if (this.dispatcherType != null && !this.isHttp11()) {
            throw new HttpException(415, "Unsupported Content-Encoding");
        }
        try {
            Request request = this;
            request.getHeaderValues(request.trailers);
        }
        catch (IOException v4) {
            LOG.debugThrowable(v4);
            throw new InternalRuntimeException(v4);
        }
    }

    public void setHeaders(MultiValueMap<String> param1) {
        try {
            int v2 = 200000;
            int v3 = 1000;
            if (this.remoteAddress != null) {
                ContextHandler v4 = this.remoteAddress.getContextHandler();
                v2 = v4.getMaxFormContentSize();
                v3 = v4.getMaxFormKeys();
            } else {
                v2 = this.countHeaderValues("org.eclipse.jetty.server.Request.maxFormContentSize", 200000);
                v3 = this.countHeaderValues("org.eclipse.jetty.server.Request.maxFormKeys", 1000);
            }
            int v4 = this.getContentLength();
            if (v2 >= 0 && v4 > v2) {
                throw new IllegalStateException("Form is larger than max length " + v2);
            }
            ServletInputStream v5 = this.getInputStream();
            if (!this.channel.isIdle()) {
                UrlEncoded.decode((InputStream)v5, param1, this.getCharacterEncoding(), v2, v3);
                return;
            }
            throw new IllegalStateException("Cannot extract parameters with async IO");
        }
        catch (IOException v2) {
            LOG.debugThrowable(v2);
            throw new InternalRuntimeException(v2);
        }
    }

    private final int countHeaderValues(String param1, int param2) {
        var v3 = this.inputStream.getServer().getAttribute(param1);
        if (v3 instanceof Number) {
            return ((Number)v3).intValue();
        }
        if (!(v3 instanceof String)) {
            return param2;
        }
        return Integer.parseInt((String)v3);
    }

    @Override
    public AsyncContext getAsyncContext() {
        JettyRequestState v1 = this.getAuthentication();
        if (this.sessionManager == null || !v1.isInitial()) {
            throw new IllegalStateException(v1.getMethod());
        }
        return this.sessionManager;
    }

    public JettyRequestState getAuthentication() {
        return this.inputStream.getState();
    }

    @Override
    public Object getAttribute(String param1) {
        if (param1.startsWith("org.eclipse.jetty")) {
            if (JettyHttpServer.class.getName().equals(param1)) {
                return this.inputStream.getServer();
            }
            if (HttpChannel.class.getName().equals(param1)) {
                return this.inputStream;
            }
            if (HttpConnection2.class.getName().equals(param1) && this.inputStream.getGenerator() instanceof HttpConnection2) {
                return this.inputStream.getGenerator();
            }
        }
        if (this.context == null) return null;
        var object = this.context.getAttribute(param1);
        return object;
    }

    @Override
    public Enumeration<String> getAttributeNames() {
        if (this.context == null) {
            return Collections.enumeration(Collections.emptyList());
        }
        return AttributesMap.enumerationOf(this.context);
    }

    public AttributeContext getContext() {
        if (this.context == null) {
            this.context = new LazyAttributes();
        }
        return this.context;
    }

    public SubjectContext getSubjectContext() {
        return this.subjectContext;
    }

    @Override
    public String getAuthType() {
        if (this.subjectContext instanceof SubjectContext.AuthenticatingContext) {
            this.setSubjectContext(((SubjectContext.AuthenticatingContext)this.subjectContext).handleRequest(this));
        }
        if (!(this.subjectContext instanceof SubjectContext.AuthenticatedContext)) {
            return null;
        }
        return ((SubjectContext.AuthenticatedContext)this.subjectContext).getAuthType();
    }

    @Override
    public String getCharacterEncoding() {
        if (this.serverName != null) return this.serverName;
        String v1 = this.getContentType();
        if (v1 == null) return this.serverName;
        OptionLookup.OptionKind v2 = OptionLookup.valueParser.getFirst(v1);
        String v3 = v2 == null || v2.getCharset() == null ? OptionLookup.getShortName(v1) : v2.getCharset().toString();
        if (v3 == null) return this.serverName;
        this.serverName = v3;
        return this.serverName;
    }

    public HttpChannel getInputStreamWrapper() {
        return this.inputStream;
    }

    @Override
    public int getContentLength() {
        ResponseContent.StreamContent v1 = this.dispatcherType;
        if (v1 == null) {
            return -1;
        }
        long v2 = v1.getContentLength();
        if (v2 == Long.MIN_VALUE) {
            return (int)v1.getByteBufferPool().getLongField(HttpHeader.CONTENT_LENGTH.getHeaderName());
        }
        if (v2 > Integer.MAX_VALUE) {
            return -1;
        }
        return (int)v2;
    }

    @Override
    public long getContentLengthLong() {
        ResponseContent.StreamContent v1 = this.dispatcherType;
        if (v1 == null) {
            return -1L;
        }
        if (v1.getContentLength() != Long.MIN_VALUE) {
            return v1.getContentLength();
        }
        return v1.getByteBufferPool().getLongField(HttpHeader.CONTENT_LENGTH.getHeaderName());
    }

    @Override
    public String getContentType() {
        if (this.servletPath == null) {
            ResponseContent.StreamContent v1 = this.dispatcherType;
            this.servletPath = v1 == null ? null : v1.getByteBufferPool().getValue(HttpHeader.CONTENT_TYPE);
        }
        return this.servletPath;
    }

    public ContextHandler.Context getRemoteAddress() {
        return this.remoteAddress;
    }

    public ContextHandler.Context getLocalAddress() {
        ContextHandler v1;
        if (this.isAsyncStarted() && (v1 = this.inputStream.getState().getAsyncContext()) != null) {
            return v1.getServletContext();
        }
        return this.localAddress;
    }

    @Override
    public String getContextPath() {
        return this.requestURI;
    }

    @Override
   public javax.servlet.http.Cookie[] getCookies() {
      var v1 = this.dispatcherType;
      if (v1 != null && !this.secure) {
         this.secure = true;

         for (HttpFieldHeader v3 : v1.getByteBufferPool()) {
            if (v3.getHeader() == HttpHeader.COOKIE) {
               if (this.httpURI == null) {
                  this.httpURI = new CookieCache(this.getInputStreamWrapper().getHttpConfiguration().getRequestCookieCompliance());
               }

               this.httpURI.addCookieString(v3.getName());
            }
         }

         return this.httpURI != null && this.httpURI.getCookies().length != 0 ? this.httpURI.getCookies() : null;
      } else {
         return this.httpURI != null && this.httpURI.getCookies().length != 0 ? this.httpURI.getCookies() : null;
      }
   }

    @Override
    public long getDateHeader(String param1) {
        ResponseContent.StreamContent v2 = this.dispatcherType;
        if (v2 == null) {
            return -1L;
        }
        long l = v2.getByteBufferPool().getLongFieldByKey(param1);
        return l;
    }

    @Override
    public DispatcherType getDispatcherType() {
        return this.dispatcherTypeEnum;
    }

    @Override
    public String getHeader(String param1) {
        ResponseContent.StreamContent v2 = this.dispatcherType;
        if (v2 == null) {
            return null;
        }
        String string = v2.getByteBufferPool().getValueByKey(param1);
        return string;
    }

    @Override
    public Enumeration<String> getHeaderNames() {
        Enumeration<String> enumeration;
        ResponseContent.StreamContent v1 = this.dispatcherType;
        if (v1 == null) {
            enumeration = Collections.emptyEnumeration();
            return enumeration;
        }
        enumeration = v1.getByteBufferPool().getFieldNamesEnumeration();
        return enumeration;
    }

    @Override
    public Enumeration<String> getHeaders(String param1) {
        ResponseContent.StreamContent v2 = this.dispatcherType;
        if (v2 == null) {
            return Collections.emptyEnumeration();
        }
        Enumeration<String> v3 = v2.getByteBufferPool().getValuesEnumeration(param1);
        if (v3 != null) {
            return v3;
        }
        return Collections.enumeration(Collections.emptyList());
    }

    @Override
    public ServletInputStream getInputStream() throws IOException {
        if (this.inputState != 0 && this.inputState != 1) {
            throw new IllegalStateException("READER");
        }
        this.inputState = 1;
        if (this.inputStream.isSuspended()) {
            this.inputStream.setInputBufferSize(this.channel.available());
        }
        return this.channel;
    }

    @Override
    public int getIntHeader(String param1) {
        ResponseContent.StreamContent v2 = this.dispatcherType;
        if (v2 == null) {
            return -1;
        }
        int n = (int)v2.getByteBufferPool().getLongField(param1);
        return n;
    }

    @Override
    public Locale getLocale() {
        ResponseContent.StreamContent v1 = this.dispatcherType;
        if (v1 == null) {
            return Locale.getDefault();
        }
        List<String> v2 = v1.getByteBufferPool().getValues(HttpHeader.ACCEPT_LANGUAGE);
        if (!v2.isEmpty()) {
            String v3 = v2.get(0);
            v3 = MutableHttpFields.getStringValue(v3);
            String v4 = "";
            int v5 = v3.indexOf(45);
            if (v5 <= -1) return new Locale(v3, v4);
            v4 = v3.substring(v5 + 1).trim();
            v3 = v3.substring(0, v5).trim();
            return new Locale(v3, v4);
        }
        return Locale.getDefault();
    }

    @Override
    public Enumeration<Locale> getLocales() {
        ResponseContent.StreamContent v1 = this.dispatcherType;
        if (v1 == null) {
            return Collections.enumeration(sessionListeners);
        }
        List<String> v2 = v1.getByteBufferPool().getValues(HttpHeader.ACCEPT_LANGUAGE);
        if (v2.isEmpty()) {
            return Collections.enumeration(sessionListeners);
        }
        List v3 = v2.stream().map(param0 -> {
            String v8x = MutableHttpFields.getStringValue(param0);
            String v9x = "";
            int v10x = v8x.indexOf(45);
            if (v10x > -1) {
                v9x = v8x.substring(v10x + 1).trim();
                v8x = v8x.substring(0, v10x).trim();
            }
            return new Locale(v8x, v9x);
        }).collect(Collectors.toList());
        return Collections.enumeration(v3);
    }

    @Override
    public String getLocalAddr() {
        if (this.inputStream == null) {
            return "";
        }
        InetSocketAddress v1 = this.inputStream.getLocalAddress();
        if (v1 == null) {
            return "";
        }
        InetAddress v2 = v1.getAddress();
        String v3 = v2 == null ? v1.getHostString() : v2.getHostAddress();
        return this.getHeaderValue(v3);
    }

    @Override
    public String getLocalName() {
        if (this.inputStream != null) {
            String v1 = this.inputStream.getLocalHost();
            return this.getHeaderValue(v1);
        }
        return "";
    }

    @Override
    public int getLocalPort() {
        int v1;
        if (this.inputStream != null && (v1 = this.inputStream.getLocalPort()) > 0) {
            return v1;
        }
        return 0;
    }

    @Override
    public String getMethod() {
        ResponseContent.StreamContent v1 = this.dispatcherType;
        if (v1 == null) {
            return null;
        }
        String string = v1.getContentType();
        return string;
    }

    @Override
    public String getParameter(String param1) {
        return this.getHeaders().get(param1, 0);
    }

    @Override
    public Map<String, String[]> getParameterMap() {
        return Collections.unmodifiableMap(this.getHeaders().toArrayMap());
    }

    @Override
    public Enumeration<String> getParameterNames() {
        return Collections.enumeration(this.getHeaders().keySet());
    }

    @Override
    public String[] getParameterValues(String param1) {
        List<String> v2 = this.getHeaders().getList(param1);
        if (v2 == null) {
            return null;
        }
        return v2.toArray(new String[v2.size()]);
    }

    public MultiValueMap<String> getTrailers() {
        return this.headers;
    }

    public void setTrailers(MultiValueMap<String> param1) {
        this.headers = param1;
    }

    public void setDefaultHeaders(MultiValueMap<String> param1) {
        this.trailers = param1;
    }

    public void consumeInput() {
        this.attributes = null;
    }

    @Override
    public String getPathInfo() {
        return this.queryString;
    }

    @Override
    public String getPathTranslated() {
        if (this.queryString == null || this.remoteAddress == null) {
            return null;
        }
        return this.remoteAddress.getRealPath(this.queryString);
    }

    @Override
    public String getProtocol() {
        ResponseContent.StreamContent v1 = this.dispatcherType;
        if (v1 == null) {
            return null;
        }
        HttpVersion v2 = v1.getFrame();
        if (v2 != null) {
            return v2.toString();
        }
        return null;
    }

    public HttpVersion getHttpURI() {
        ResponseContent.StreamContent v1 = this.dispatcherType;
        if (v1 == null) {
            return null;
        }
        HttpVersion httpVersion = v1.getFrame();
        return httpVersion;
    }

    public String getQueryString2() {
        return this.protocol;
    }

    @Override
    public String getQueryString() {
        ResponseContent.StreamContent v1 = this.dispatcherType;
        return v1 == null ? null : v1.getInputStream().getQuery();
    }

    @Override
    public BufferedReader getReader() throws IOException {
        if (this.inputState != 0 && this.inputState != 2) {
            throw new IllegalStateException("STREAMED");
        }
        if (this.inputState == 2) {
            return this.reader;
        }
        String v1 = this.getCharacterEncoding();
        if (v1 == null) {
            v1 = "iso-8859-1";
        }
        if (this.reader == null || !v1.equalsIgnoreCase(this.characterEncoding)) {
            final ServletInputStream v2 = this.getInputStream();
            this.characterEncoding = v1;
            this.reader = new BufferedReader(new InputStreamReader((InputStream)v2, v1)){

                @Override
                public void close() throws IOException {
                    v2.close();
                }
            };
        }
        this.inputState = 2;
        return this.reader;
    }

    @Override
    public String getRealPath(String param1) {
        if (this.remoteAddress == null) {
            return null;
        }
        return this.remoteAddress.getRealPath(param1);
    }

    @Override
    public String getRemoteAddr() {
        InetSocketAddress v1 = this.remoteSocketAddress;
        if (v1 == null) {
            v1 = this.inputStream.getRemoteAddress();
        }
        if (v1 == null) {
            return "";
        }
        InetAddress v2 = v1.getAddress();
        String v3 = v2 == null ? v1.getHostString() : v2.getHostAddress();
        return this.getHeaderValue(v3);
    }

    @Override
    public String getRemoteHost() {
        InetSocketAddress v1 = this.remoteSocketAddress;
        if (v1 == null) {
            v1 = this.inputStream.getRemoteAddress();
        }
        if (v1 == null) {
            return "";
        }
        return this.getHeaderValue(v1.getHostString());
    }

    @Override
    public int getRemotePort() {
        InetSocketAddress v1 = this.remoteSocketAddress;
        if (v1 == null) {
            v1 = this.inputStream.getRemoteAddress();
        }
        return v1 != null ? v1.getPort() : 0;
    }

    @Override
    public String getRemoteUser() {
        Principal v1 = this.getUserPrincipal();
        if (v1 == null) {
            return null;
        }
        return v1.getName();
    }

    @Override
    public RequestDispatcher getRequestDispatcher(String param1) {
        if ((param1 = URIUtil.collapseDuplicateSlashes(param1)) == null) return null;
        if (this.remoteAddress == null) {
            return null;
        }
        if (param1.startsWith("/")) return this.remoteAddress.getRequestDispatcher(param1);
        String v2 = URIUtil.addPaths(this.pathInfo, this.queryString);
        int v3 = v2.lastIndexOf("/");
        v2 = v3 > 1 ? v2.substring(0, v3 + 1) : "/";
        param1 = URIUtil.addPaths(v2, param1);
        return this.remoteAddress.getRequestDispatcher(param1);
    }

    @Override
    public String getRequestedSessionId() {
        return this.authType;
    }

    @Override
    public String getRequestURI() {
        ResponseContent.StreamContent v1 = this.dispatcherType;
        if (v1 == null) {
            return null;
        }
        String string = v1.getInputStream().getPath();
        return string;
    }

    @Override
    public StringBuffer getRequestURL() {
        StringBuffer v1 = new StringBuffer(128);
        URIUtil.appendSchemeHostPortToBuffer(v1, this.getScheme(), this.getServerName(), this.getServerPort());
        v1.append(this.getRequestURI());
        return v1;
    }

    public HttpResponse2 getHttpVersion() {
        return this.inputStream.getParser();
    }

    public StringBuilder buildRequestURL() {
        StringBuilder v1 = new StringBuilder(128);
        URIUtil.appendSchemeHostPort(v1, this.getScheme(), this.getServerName(), this.getServerPort());
        return v1;
    }

    @Override
    public String getScheme() {
        String string;
        ResponseContent.StreamContent v1 = this.dispatcherType;
        String v2 = v1 == null ? null : v1.getInputStream().getScheme();
        if (v2 == null) {
            string = HttpScheme.HTTP.getScheme();
            return string;
        }
        string = v2;
        return string;
    }

    @Override
    public String getServerName() {
        ResponseContent.StreamContent v1 = this.dispatcherType;
        String v2 = v1 == null ? null : this.getHeaderValue(v1.getInputStream().getHost());
        if (v2 == null) {
            return this.getOriginalURI();
        }
        return v2;
    }

    private final String getOriginalURI() {
        Object v32;
        ResponseContent.StreamContent v1 = this.dispatcherType;
        HttpFieldHeader v2 = v1 == null ? null : v1.getByteBufferPool().getFieldByHeader(HttpHeader.HOST);
        if (v2 != null) {
            if (!(v2 instanceof HostPortHttpField) && v2.getName() != null && !v2.getName().isEmpty()) {
                v2 = new HostPortHttpField(v2.getName());
            }
            if (v2 instanceof HostPortHttpField) {
                HostPortHttpField v33 = (HostPortHttpField)v2;
                v1.getInputStream().parseAuthority(v33.getHost(), v33.getPort());
                return this.getHeaderValue(v33.getHost());
            }
        }
        if (this.inputStream != null && (v32 = this.inputStream.getHttpURI()) != null) {
            return this.getHeaderValue(((HostPort)v32).getHost());
        }
        v32 = this.getLocalName();
        if (v32 == null) {
            return "";
        }
        return this.getHeaderValue((String)v32);
    }

    @Override
    public int getServerPort() {
        ResponseContent.StreamContent v1 = this.dispatcherType;
        HttpUri v2 = v1 == null ? null : v1.getInputStream();
        int v3 = v2 != null && v2.getHost() != null ? v2.getPort() : this.getInputState();
        if (v3 > 0) {
            return v3;
        }
        if (HttpScheme.HTTPS.matchesName(this.getScheme())) {
            return 443;
        }
        return 80;
    }

    private final int getInputState() {
        Object v3;
        ResponseContent.StreamContent v1 = this.dispatcherType;
        HttpFieldHeader v2 = v1 == null ? null : v1.getByteBufferPool().getFieldByHeader(HttpHeader.HOST);
        if (v2 != null) {
            var object = v3 = v2 instanceof HostPortHttpField ? (HostPortHttpField)v2 : new HostPortHttpField(v2.getName());
            if (((HostPortHttpField)v3).getHostPort().hasHost() && ((HostPortHttpField)v3).getHostPort().hasPort()) {
                v1.getInputStream().parseAuthority(((HostPortHttpField)v3).getHost(), ((HostPortHttpField)v3).getPort());
                return ((HostPortHttpField)v3).getPort();
            }
        }
        if (this.inputStream == null || (v3 = this.inputStream.getHttpURI()) == null) {
            return this.getLocalPort();
        }
        return ((HostPort)v3).getPort();
    }

    @Override
    public ServletContext getServletContext() {
        return this.remoteAddress;
    }

    public String getServletPath2() {
        if (this.principal != null) {
            return this.principal.getScheme();
        }
        return null;
    }

    @Override
    public String getServletPath() {
        if (this.pathInfo == null) {
            this.pathInfo = "";
        }
        return this.pathInfo;
    }

    @Override
    public String changeSessionId() {
        HttpSession v1 = this.getSession(false);
        if (v1 == null) {
            throw new IllegalStateException("No session");
        }
        if (!(v1 instanceof Session)) return v1.getId();
        Session v2 = (Session)v1;
        v2.accessRequest(this);
        if (this.getRemoteUser() != null) {
            v2.setAttribute("org.eclipse.jetty.security.sessionCreatedSecure", Boolean.TRUE);
        }
        if (!v2.isValid()) return v1.getId();
        if (!this.sessionHandler.isRenewSessionId()) return v1.getId();
        this.inputStream.getParser().replaceCookie(this.sessionHandler.changeSessionId(v2, this.getContextPath(), this.isSecure()));
        return v1.getId();
    }

    public void recycleInput() {
        if (this.attributeList != null) {
            for (Session v2 : this.attributeList) {
                this.sessionCreated(v2);
            }
        }
    }

    public void recycleSession() {
        if (this.attributeList != null) {
            for (Session v2 : this.attributeList) {
                this.sessionDestroyed(v2);
            }
        }
    }

    public HttpSession getSession(SessionHandler param1) {
        if (this.attributeList == null) return null;
        if (this.attributeList.size() == 0) return null;
        if (param1 == null) {
            return null;
        }
        HttpSession v2 = null;
        Iterator<Session> v3 = this.attributeList.iterator();
        while (v3.hasNext()) {
            HttpSession v4 = v3.next();
            Session v5 = (Session)Session.class.cast(v4);
            if (param1 != v5.getSessionHandler()) continue;
            v2 = v4;
            if (v5.isIdle()) return v2;
        }
        return v2;
    }

    @Override
    public HttpSession getSession() {
        return this.getSession(true);
    }

    @Override
    public HttpSession getSession(boolean param1) {
        if (this.session != null) {
            if (this.sessionHandler == null) return this.session;
            if (this.sessionHandler.isSessionValid(this.session)) return this.session;
            this.session = null;
        }
        if (!param1) {
            return null;
        }
        if (this.getHttpVersion().isCommitted()) {
            throw new IllegalStateException("Response is committed");
        }
        if (this.sessionHandler == null) {
            throw new IllegalStateException("No SessionManager");
        }
        this.session = this.sessionHandler.getSessionFromRequest(this);
        if (this.session == null) {
            throw new IllegalStateException("Create session failed");
        }
        Cookie v2 = this.sessionHandler.changeSessionId(this.session, this.getContextPath(), this.isSecure());
        if (v2 == null) return this.session;
        this.inputStream.getParser().replaceCookie(v2);
        return this.session;
    }

    public SessionHandler getSessionHandler() {
        return this.sessionHandler;
    }

    public long getTimeStamp() {
        return this.timeStamp;
    }

    public HttpUri getUserIdentity() {
        ResponseContent.StreamContent v1 = this.dispatcherType;
        if (v1 == null) {
            return null;
        }
        HttpUri httpUri = v1.getInputStream();
        return httpUri;
    }

    public void setUserIdentity(HttpUri param1) {
        ResponseContent.StreamContent v2 = this.dispatcherType;
        v2.setInputStream(param1);
    }

    public CredentialsProvider2.AuthScope getRolePrincipal() {
        return this.principal;
    }

    @Override
    public Principal getUserPrincipal() {
        if (this.subjectContext instanceof SubjectContext.AuthenticatingContext) {
            this.setSubjectContext(((SubjectContext.AuthenticatingContext)this.subjectContext).handleRequest(this));
        }
        if (this.subjectContext instanceof SubjectContext.AuthenticatedContext) {
            CredentialsProvider2 v1 = ((SubjectContext.AuthenticatedContext)this.subjectContext).getSessionContext();
            return v1.getUserPrincipal();
        }
        return null;
    }

    public boolean isInputAvailable() {
        return this.handled;
    }

    @Override
    public boolean isAsyncStarted() {
        return this.getAuthentication().isInitial();
    }

    @Override
    public boolean isAsyncSupported() {
        if (this.asyncContext != null) return false;
        return true;
    }

    @Override
    public boolean isRequestedSessionIdFromCookie() {
        if (this.authType == null) return false;
        if (!this.inputClosed) return false;
        return true;
    }

    @Override
    public boolean isRequestedSessionIdFromUrl() {
        if (this.authType == null) return false;
        if (this.inputClosed) return false;
        return true;
    }

    @Override
    public boolean isRequestedSessionIdFromURL() {
        return this.authType != null && !this.inputClosed;
    }

    @Override
    public boolean isRequestedSessionIdValid() {
        if (this.authType == null) {
            return false;
        }
        HttpSession v1 = this.getSession(false);
        return v1 != null && this.sessionHandler.getScheduler().renewSessionId(this.authType).equals(this.sessionHandler.getExtendedId(v1));
    }

    @Override
    public boolean isSecure() {
        return this.asyncStarted;
    }

    public void setAsyncSupported(boolean param1) {
        this.asyncStarted = param1;
    }

    @Override
    public boolean isUserInRole(String param1) {
        if (this.subjectContext instanceof SubjectContext.AuthenticatingContext) {
            this.setSubjectContext(((SubjectContext.AuthenticatingContext)this.subjectContext).handleRequest(this));
        }
        if (this.subjectContext instanceof SubjectContext.AuthenticatedContext) {
            return ((SubjectContext.AuthenticatedContext)this.subjectContext).hasRole(this.principal, param1);
        }
        return false;
    }

    public void setDispatcherType(ResponseContent.StreamContent param1) {
        Object v3;
        Object v4;
        String v5;
        if (this.dispatcherType == null && this.channel != null && this.inputStream != null) {
            this.channel.blockReading();
            this.inputStream.getParser().getHttpOutput().reopen();
        }
        this.dispatcherType = param1;
        this.setQueryString(param1.getContentType());
        HttpUri v2 = param1.getInputStream();
        if (v2.isAbsolute() && (v5 = HttpCompliance.getSectionName((HttpCompliance)((Object)(v4 = (v3 = this.inputStream == null ? null : this.inputStream.getEndPoint()) instanceof HttpConnection2 ? ((HttpConnection2)v3).getConfiguration() : (this.inputStream != null ? (HttpCompliance)((Object)this.inputStream.getConnector().getBean(HttpCompliance.class)) : null))), v2)) != null) {
            throw new HttpException(v5);
        }
        if (HttpMethodName.PATCH.matchesIgnoreCase(param1.getContentType())) {
            this.method = v2.getDecodedPath();
            v3 = "/";
        } else {
            this.method = v2.isEncoded() && param1.getFrame() != HttpVersion.HTTP_2_0 ? v2.toString() : v2.getFragment();
            v3 = v2.getPath();
        }
        if (v3 == null) {
            v4 = v2.isEncoded() ? "/" : null;
            v2.setPath("/");
        } else {
            v4 = ((String)v3).startsWith("/") ? (((String)v3).length() == 1 ? "/" : v2.getParam()) : (!"*".equals(v3) && !HttpMethodName.PATCH.matchesIgnoreCase(this.getMethod()) ? null : v3);
        }
        if (v4 != null && !((String)v4).isEmpty()) {
            this.setPathInfo((String)v4);
            return;
        }
        this.setPathInfo((String)(v3 == null ? "" : v3));
        throw new HttpException(400, "Bad URI");
    }

    public boolean isAsyncSupportedFlag() {
        if (this.dispatcherType == null) return false;
        return true;
    }

    public void recycle() {
        if (this.remoteAddress != null) {
            throw new IllegalStateException("Request in context!");
        }
        if (this.reader != null && this.inputState == 2) {
            try {
                int v1 = this.reader.read();
                while (v1 != -1) {
                    v1 = this.reader.read();
                }
            }
            catch (Exception v1) {
                LOG.fatal(v1);
                this.reader = null;
                this.characterEncoding = null;
            }
        }
        this.getAuthentication().onAsyncComplete();
        this.eventListeners.clear();
        this.dispatcherType = null;
        this.method = null;
        this.requestURI = null;
        this.pathInfo = null;
        this.queryString = null;
        this.asyncContext = null;
        this.asyncStarted = false;
        this.asyncSupported = false;
        this.secure = false;
        this.handled = false;
        this.committed = false;
        this.inputClosed = false;
        this.context = AttributeContext.unwrap(this.context);
        if (this.context != null) {
            if (LazyAttributes.class.equals(this.context.getClass())) {
                this.context.clear();
            } else {
                this.context = null;
            }
        }
        this.setSubjectContext(null);
        this.servletPath = null;
        this.serverName = null;
        this.remoteAddress = null;
        this.localAddress = null;
        if (this.httpURI != null) {
            this.httpURI.reset();
        }
        this.dispatcherTypeEnum = null;
        this.inputState = 0;
        this.headers = null;
        this.trailers = null;
        this.attributes = null;
        this.protocol = null;
        this.remoteSocketAddress = null;
        this.authType = null;
        this.principal = null;
        this.session = null;
        this.sessionHandler = null;
        this.timeStamp = 0L;
        this.multiPart = null;
        if (this.sessionManager != null) {
            this.sessionManager.complete2();
        }
        this.sessionManager = null;
        this.attributeList = null;
    }

    @Override
    public void removeAttribute(String param1) {
        Object v2;
        var object = v2 = this.context == null ? null : this.context.getAttribute(param1);
        if (this.context != null) {
            this.context.removeAttribute(param1);
        }
        if (v2 != null && !this.eventListeners.isEmpty()) {
            ServletRequestAttributeEvent v3 = new ServletRequestAttributeEvent(this.remoteAddress, this, param1, v2);
            for (ServletRequestAttributeListener v5 : this.eventListeners) {
                v5.attributeRemoved(v3);
            }
        }
    }

    public void removeListener(EventListener param1) {
        this.eventListeners.remove(param1);
    }

    public void setAttributeIfAbsent(boolean param1, Object param2) {
        this.asyncContext = param1 ? null : (param2 == null ? "unknown" : param2);
    }

    @Override
   public void setAttribute(String param1, Object param2) {
      var v3 = this.context == null ? null : this.context.getAttribute(param1);
      if ("org.eclipse.jetty.server.Request.queryEncoding".equals(param1)) {
         this.setServletPath(param2 == null ? null : param2.toString());
      } else if ("org.eclipse.jetty.server.sendContent".equals(param1)) {
         LOG.debug2("Deprecated: org.eclipse.jetty.server.sendContent");
      }

      if (this.context == null) {
         this.context = new LazyAttributes();
      }

      this.context.setAttribute(param1, param2);
      if (!this.eventListeners.isEmpty()) {
         var v4 = new ServletRequestAttributeEvent(this.remoteAddress, this, param1, v3 == null ? param2 : v3);

         for (ServletRequestAttributeListener v6 : this.eventListeners) {
            if (v3 == null) {
               v6.attributeAdded(v4);
            } else if (param2 == null) {
               v6.attributeRemoved(v4);
            } else {
               v6.attributeReplaced(v4);
            }
         }
      }
   }

    public void setContext(AttributeContext param1) {
        this.context = param1;
    }

    public void clearAttributes() {
        AttributeContext v6;
        String v5;
        String v4;
        String v3;
        String v2;
        if (this.getAttribute("javax.servlet.async.request_uri") != null) {
            return;
        }
        String v1 = (String)this.getAttribute("javax.servlet.forward.request_uri");
        if (v1 != null) {
            v2 = (String)this.getAttribute("javax.servlet.forward.context_path");
            v3 = (String)this.getAttribute("javax.servlet.forward.servlet_path");
            v4 = (String)this.getAttribute("javax.servlet.forward.path_info");
            v5 = (String)this.getAttribute("javax.servlet.forward.query_string");
        } else {
            v1 = this.getRequestURI();
            v2 = this.getContextPath();
            v3 = this.getServletPath();
            v4 = this.getPathInfo();
            v5 = this.getQueryString();
        }
        if (this.context == null) {
            this.context = v6 = new LazyAttributes();
        } else {
            v6 = AttributeContext.unwrap(this.context);
        }
        if (v6 instanceof LazyAttributes) {
            LazyAttributes v7 = (LazyAttributes)v6;
            v7.initialize(v1, v2, v3, v4, v5);
            return;
        }
        AsyncRequestWrapper.setAsyncAttributes(this.context, v1, v2, v3, v4, v5);
    }

    public void setSubjectContext(SubjectContext param1) {
        this.subjectContext = param1;
    }

    @Override
    public void setCharacterEncoding(String param1) throws UnsupportedEncodingException {
        if (this.inputState != 0) {
            return;
        }
        this.serverName = param1;
        if (StringCache.isIdentifierChar(param1)) return;
        try {
            Charset.forName(param1);
            return;
        }
        catch (UnsupportedCharsetException v2) {
            throw new UnsupportedEncodingException(v2.getMessage());
        }
    }

    public void setRemoteAddress(ContextHandler.Context param1) {
        boolean bl = this.asyncSupported = this.remoteAddress != param1;
        if (param1 != null) {
            this.remoteAddress = param1;
            this.localAddress = param1;
            return;
        }
        this.remoteAddress = null;
    }

    public boolean isSecureFlag() {
        boolean v1 = this.asyncSupported;
        this.asyncSupported = false;
        return v1;
    }

    public void setHttpURI(String param1) {
        this.requestURI = param1;
    }

    public void setDispatcherTypeEnum(DispatcherType param1) {
        this.dispatcherTypeEnum = param1;
    }

    public void setSecure(boolean param1) {
        this.handled = param1;
    }

    public void setQueryString(String param1) {
        ResponseContent.StreamContent v2 = this.dispatcherType;
        if (v2 != null) {
            v2.setContentType(param1);
        }
    }

    public boolean isTrailersReady() {
        ResponseContent.StreamContent v1 = this.dispatcherType;
        if (v1 == null) return false;
        if (!HttpMethodName.PROPFIND.matchesIgnoreCase(v1.getContentType())) return false;
        return true;
    }

    public void setPathInfo(String param1) {
        this.queryString = param1;
    }

    public void setServletPath(String param1) {
        this.protocol = param1;
    }

    public void setRequestURI(String param1) {
        ResponseContent.StreamContent v2 = this.dispatcherType;
        if (v2 != null) {
            v2.getInputStream().setFragment(param1);
        }
        this.protocol = null;
    }

    public void setProtocol(String param1) {
        this.authType = param1;
    }

    public void setHandled(boolean param1) {
        this.inputClosed = param1;
    }

    public void setMethod(String param1) {
        ResponseContent.StreamContent v2 = this.dispatcherType;
        if (v2 != null) {
            v2.getInputStream().setQuery(param1);
        }
    }

    public void setCharacterEncodingName(String param1) {
        this.pathInfo = param1;
    }

    public void setSessionAttribute(HttpSession param1) {
        this.session = param1;
    }

    public void setSessionHandler(SessionHandler param1) {
        this.sessionHandler = param1;
    }

    public void setTimeStamp(long param1) {
        this.timeStamp = param1;
    }

    public void setPrincipal(CredentialsProvider2.AuthScope param1) {
        this.principal = param1;
    }

    @Override
    public AsyncContext startAsync() throws IllegalStateException {
        if (this.asyncContext != null) {
            throw new IllegalStateException("!asyncSupported: " + this.asyncContext);
        }
        JettyRequestState v1 = this.getAuthentication();
        if (this.sessionManager == null) {
            this.sessionManager = new ServletAsyncContext(v1);
        }
        AsyncDispatchEvent v2 = new AsyncDispatchEvent(this.remoteAddress, this.sessionManager, v1, this, this, this.getHttpVersion());
        v1.setAsyncContext(v2);
        return this.sessionManager;
    }

    @Override
    public AsyncContext startAsync(ServletRequest param1, ServletResponse param2) throws IllegalStateException {
        if (this.asyncContext != null) {
            throw new IllegalStateException("!asyncSupported: " + this.asyncContext);
        }
        JettyRequestState v3 = this.getAuthentication();
        if (this.sessionManager == null) {
            this.sessionManager = new ServletAsyncContext(v3);
        }
        AsyncDispatchEvent v4 = new AsyncDispatchEvent(this.remoteAddress, this.sessionManager, v3, this, param1, param2);
        v4.setServletContext(this.getServletContext());
        String v5 = Request.unwrapRequest(param1).getRequestURI();
        v5 = this.requestURI != null && v5.startsWith(this.requestURI) ? v5.substring(this.requestURI.length()) : URIUtil.encodePath(URIUtil.addPaths(this.getServletPath(), this.getPathInfo()));
        v4.setDispatchPath(v5);
        v3.setAsyncContext(v4);
        return this.sessionManager;
    }

    public static HttpServletRequest unwrapRequest(ServletRequest param0) {
        if (param0 instanceof HttpServletRequestWrapper) {
            return (HttpServletRequestWrapper)param0;
        }
        if (param0 instanceof ServletRequestWrapper) {
            return Request.unwrapRequest(((ServletRequestWrapper)param0).getRequest());
        }
        return (HttpServletRequest)param0;
    }

    public String toString() {
        return String.format("%s%s%s %s%s@%x", this.getClass().getSimpleName(), this.handled ? "[" : "(", this.getMethod(), this.getUserIdentity(), this.handled ? "]" : ")", this.hashCode());
    }

    @Override
    public boolean authenticate(HttpServletResponse param1) throws IOException, ServletException {
        if (this.subjectContext instanceof SubjectContext.AuthenticatingContext) {
            this.setSubjectContext(((SubjectContext.AuthenticatingContext)this.subjectContext).authenticate(this, param1));
            if (this.subjectContext instanceof SubjectContext.EmptyContext) return false;
            return true;
        }
        param1.sendError(401);
        return false;
    }

    @Override
    public Part getPart(String param1) throws IOException, ServletException {
        this.getParts();
        return this.multiPart.getPart(param1);
    }

    @Override
    public Collection<Part> getParts() throws IOException, ServletException {
        String v1 = this.getContentType();
        if (v1 != null && OptionLookup.OptionKind.TRUE.matches(MutableHttpFields.getStringValue(v1, null))) {
            return this.getHeaderValues(null);
        }
        throw new ServletException("Unsupported Content-Type [" + v1 + "], expected [multipart/form-data]");
    }

   private final Collection<Part> getHeaderValues(MultiValueMap<String> param1) throws IOException {
      if (this.multiPart == null) {
         this.multiPart = (MultiPartFormData)this.getAttribute("org.eclipse.jetty.multiParts");
      }

      if (this.multiPart == null) {
         var v2 = (MultipartConfigElement)this.getAttribute("org.eclipse.jetty.multipartConfig");
         if (v2 == null) {
            throw new IllegalStateException("No multipart config for servlet");
         }

         this.multiPart = this.getMultiPart(v2);
         this.setAttribute("org.eclipse.jetty.multiParts", this.multiPart);
         Collection<Part> v3 = this.multiPart.getParts();
         String v4 = null;
         Part v5 = this.multiPart.getPart("_charset_");
         if (v5 != null) {
            InputStream v6 = v5.getInputStream();

            try {
               ByteArrayOutputStream v7 = new ByteArrayOutputStream();
               StreamRedirector.copy(v6, v7);
               v4 = new String(v7.toByteArray(), StandardCharsets.UTF_8);
            } catch (Throwable var16) {
               if (v6 != null) {
                  try {
                     v6.close();
                  } catch (Throwable var14) {
                     var16.addSuppressed(var14);
                  }
               }

               throw var16;
            }

            if (v6 != null) {
               v6.close();
            }
         }

         Charset var18;
         if (v4 != null) {
            var18 = Charset.forName(v4);
         } else if (this.getCharacterEncoding() != null) {
            var18 = Charset.forName(this.getCharacterEncoding());
         } else {
            var18 = StandardCharsets.UTF_8;
         }

         ByteArrayOutputStream var19 = null;

         for (Part v9 : v3) {
            if (v9.getSubmittedFileName() == null) {
               String v10 = null;
               if (v9.getContentType() != null) {
                  v10 = OptionLookup.getShortName(v9.getContentType());
               }

               InputStream v11 = v9.getInputStream();

               try {
                  if (var19 == null) {
                     var19 = new ByteArrayOutputStream();
                  }

                  StreamRedirector.copy(v11, var19);
                  String v12 = new String(var19.toByteArray(), v10 == null ? var18 : Charset.forName(v10));
                  if (this.trailers == null) {
                     this.trailers = param1 == null ? new MultiValueMap<>() : param1;
                  }

                  this.trailers.add(v9.getName(), v12);
               } catch (Throwable var17) {
                  if (v11 != null) {
                     try {
                        v11.close();
                     } catch (Throwable var15) {
                        var17.addSuppressed(var15);
                     }
                  }

                  throw var17;
               }

               if (v11 != null) {
                  v11.close();
               }

               var19.reset();
            }
         }
      }

      return this.multiPart.getParts();
   }

    private final MultiPartFormData getMultiPart(MultipartConfigElement param1) throws IOException {
        MultiPartFormData.StreamingMultiPartFormData streamingMultiPartFormData;
        MultipartSpec v2 = this.getInputStreamWrapper().getHttpConfiguration().getHttpCompliance();
        if (LOG.isDebugEnabled()) {
            LOG.debug("newMultiParts {} {}", new Object[]{v2, this});
        }
        switch (v2) {
            default: {
                MultiPartFormData.BufferedMultiPartFormData bufferedMultiPartFormData;
                bufferedMultiPartFormData = new MultiPartFormData.BufferedMultiPartFormData(this.getInputStream(), this.getContentType(), param1, this.remoteAddress != null ? (File)this.remoteAddress.getAttribute("javax.servlet.context.tempdir") : null, this);
                return bufferedMultiPartFormData;
            }
            case RFC7578: 
        }
        streamingMultiPartFormData = new MultiPartFormData.StreamingMultiPartFormData(this.getInputStream(), this.getContentType(), param1, this.remoteAddress != null ? (File)this.remoteAddress.getAttribute("javax.servlet.context.tempdir") : null, this);
        return streamingMultiPartFormData;
    }

    @Override
    public void login(String param1, String param2) throws ServletException {
        SubjectContext v3;
        if (this.subjectContext instanceof SubjectContext.LoginContextProvider) {
            v3 = ((SubjectContext.LoginContextProvider)this.subjectContext).handleWithMessage(param1, param2, this);
            if (v3 == null) {
                throw new SubjectContext.SessionContext("Authentication failed for username '" + param1 + "'");
            }
        } else {
            throw new SubjectContext.SessionContext("Authenticated failed for username '" + param1 + "'. Already authenticated as " + this.subjectContext);
        }
        this.subjectContext = v3;
    }

    @Override
    public void logout() throws ServletException {
        if (this.subjectContext instanceof SubjectContext.LogoutContextProvider) {
            this.subjectContext = ((SubjectContext.LogoutContextProvider)this.subjectContext).handleAuthenticated(this);
        }
    }

   public void setAuthType(String param1, String param2, boolean param3) {
      MultiValueMap v4 = null;
      if (param2 != null) {
         v4 = new MultiValueMap();

         try {
            UrlEncoded.decode(param2, v4, UrlEncoded.DEFAULT_CHARSET);
         } catch (Exception var13) {
            throw new HttpException(500, "Bad query encoding", var13);
         }
      }

      var v5 = this.headers;
      if (v5 == null && param1 != null) {
         v5 = new MultiValueMap();

         try {
            UrlEncoded.decode(param1, v5, this.getQueryString2());
         } catch (Throwable var12) {
            throw new HttpException(400, "Bad query encoding", var12);
         }
      }

      MultiValueMap<String> v6;
      if (v4 == null || v4.size() == 0) {
         v6 = v5 == null ? defaultHeaders : v5;
      } else if (v5 != null && v5.size() != 0) {
         v6 = new MultiValueMap(v4);
         v6.merge(v5);
      } else {
         v6 = v4 == null ? defaultHeaders : v4;
      }

      this.setTrailers(v6);
      this.consumeInput();
      if (param3) {
         if (param2 == null) {
            this.setRequestURI(param1);
         } else if (param1 == null) {
            this.setRequestURI(param2);
         } else {
            var v7 = new StringBuilder();
            if (param2 != null) {
               v7.append(param2);
            }

            for (Map.Entry v9 : v6.entrySet()) {
               if (v4 == null || !v4.containsKey(v9.getKey())) {
                  for (Object v11 : (List)v9.getValue()) {
                     if (v7.length() > 0) {
                        v7.append("&");
                     }

                     URIUtil.encodePath(v7, (String)v9.getKey());
                     v7.append('=');
                     URIUtil.encodePath(v7, (String)v11);
                  }
               }
            }

            this.setRequestURI(v7.toString());
         }
      }
   }

    @Override
    public <T extends HttpUpgradeHandler> T upgrade(Class<T> param1) throws IOException, ServletException {
        throw new ServletException("HttpServletRequest.upgrade() not supported in Jetty");
    }

    private final String getHeaderValue(String param1) {
        return this.inputStream == null ? HostPort.normalizeHost(param1) : this.inputStream.getUriPath(param1);
    }
}

