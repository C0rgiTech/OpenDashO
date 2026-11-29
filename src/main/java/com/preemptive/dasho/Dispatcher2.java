package com.preemptive.dasho;

import com.preemptive.dasho.AsyncRequestWrapper2;
import com.preemptive.dasho.AttributeContext;
import com.preemptive.dasho.ChunkedStream;
import com.preemptive.dasho.ContextHandler;
import com.preemptive.dasho.HttpChannel;
import com.preemptive.dasho.HttpCompliance;
import com.preemptive.dasho.HttpConnection2;
import com.preemptive.dasho.HttpException;
import com.preemptive.dasho.HttpResponse2;
import com.preemptive.dasho.HttpUri;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.MultiValueMap;
import com.preemptive.dasho.NoOpHttpServletResponse;
import com.preemptive.dasho.Request;
import com.preemptive.dasho.ResourceLoader;
import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import javax.servlet.DispatcherType;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class Dispatcher2
implements RequestDispatcher {
    private static final Logger pipeline = ResourceLoader.getLogger(Dispatcher2.class);
    private final ContextHandler contextHandler;
    private final HttpUri request;
    private final String queryString;
    private final String pathInfo;

    public Dispatcher2(ContextHandler param1, HttpUri param2, String param3) {
        this.contextHandler = param1;
        this.request = param2;
        this.queryString = param3;
        this.pathInfo = null;
    }

    public Dispatcher2(ContextHandler param1, String param2) throws IllegalStateException {
        this.contextHandler = param1;
        this.request = null;
        this.queryString = null;
        this.pathInfo = param2;
    }

    @Override
    public void forward(ServletRequest param1, ServletResponse param2) throws ServletException, IOException {
        this.dispatch(param1, param2, DispatcherType.FORWARD);
    }

    public void forward2(ServletRequest param1, ServletResponse param2) throws ServletException, IOException {
        this.dispatch(param1, param2, DispatcherType.ERROR);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void include(ServletRequest param1, ServletResponse param2) throws ServletException, IOException {
        Request v3 = Objects.requireNonNull(Request.wrapRequest(param1));
        if (!(param1 instanceof HttpServletRequest)) {
            param1 = new AsyncRequestWrapper2(param1);
        }
        if (!(param2 instanceof HttpServletResponse)) {
            param2 = new NoOpHttpServletResponse(param2);
        }
        DispatcherType v4 = v3.getDispatcherType();
        AttributeContext v5 = v3.getContext();
        MultiValueMap<String> v6 = v3.getTrailers();
        try {
            v3.setDispatcherTypeEnum(DispatcherType.INCLUDE);
            v3.getHttpVersion().beginInclude();
            if (this.pathInfo != null) {
                this.contextHandler.handle(this.pathInfo, v3, (HttpServletRequest)param1, (HttpServletResponse)param2);
            } else {
                Objects.requireNonNull(this.request);
                Dispatcher2.doDispatch(this.request, v3);
                IncludeAttributes v7 = new IncludeAttributes(v5);
                IncludeAttributes.getAttribute(v7, this.request.getPath());
                IncludeAttributes.getStringAttribute(v7, this.contextHandler.getContextPathOrEmpty());
                IncludeAttributes.getContextPath(v7, null);
                IncludeAttributes.getRequestUri(v7, this.queryString);
                IncludeAttributes.getServletPath(v7, this.request.getQuery());
                if (v7.servletPath != null) {
                    Request request = v3;
                    request.setAuthType(request.getQueryString(), v7.servletPath, false);
                }
                v3.setContext(v7);
                this.contextHandler.handle(this.queryString, v3, (HttpServletRequest)param1, (HttpServletResponse)param2);
            }
        }
        finally {
            v3.setContext(v5);
            v3.getHttpVersion().endInclude();
            v3.setTrailers(v6);
            v3.consumeInput();
            v3.setDispatcherTypeEnum(v4);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void dispatch(ServletRequest param1, ServletResponse param2, DispatcherType param3) throws ServletException, IOException {
        Request v4 = Objects.requireNonNull(Request.wrapRequest(param1));
        HttpResponse2 v5 = v4.getHttpVersion();
        v5.resetWriter();
        if (!(param1 instanceof HttpServletRequest)) {
            param1 = new AsyncRequestWrapper2(param1);
        }
        if (!(param2 instanceof HttpServletResponse)) {
            param2 = new NoOpHttpServletResponse(param2);
        }
        HttpUri v6 = v4.getUserIdentity();
        String v7 = v4.getContextPath();
        String v8 = v4.getServletPath();
        String v9 = v4.getPathInfo();
        MultiValueMap<String> v10 = v4.getTrailers();
        AttributeContext v11 = v4.getContext();
        DispatcherType v12 = v4.getDispatcherType();
        try {
            v4.setDispatcherTypeEnum(param3);
            if (this.pathInfo != null) {
                this.contextHandler.handle(this.pathInfo, v4, (HttpServletRequest)param1, (HttpServletResponse)param2);
            } else {
                Objects.requireNonNull(this.request);
                Dispatcher2.doDispatch(this.request, v4);
                ForwardAttributes v13 = new ForwardAttributes(v11);
                if (v11.getAttribute("javax.servlet.forward.request_uri") != null) {
                    ForwardAttributes.getAttribute(v13, (String)v11.getAttribute("javax.servlet.forward.path_info"));
                    ForwardAttributes.getStringAttribute(v13, (String)v11.getAttribute("javax.servlet.forward.query_string"));
                    ForwardAttributes.getContextPath(v13, (String)v11.getAttribute("javax.servlet.forward.request_uri"));
                    ForwardAttributes.getRequestUri(v13, (String)v11.getAttribute("javax.servlet.forward.context_path"));
                    ForwardAttributes.getServletPath(v13, (String)v11.getAttribute("javax.servlet.forward.servlet_path"));
                } else {
                    ForwardAttributes.getAttribute(v13, v9);
                    ForwardAttributes.getStringAttribute(v13, v6.getQuery());
                    ForwardAttributes.getContextPath(v13, v6.getPath());
                    ForwardAttributes.getRequestUri(v13, v7);
                    ForwardAttributes.getServletPath(v13, v8);
                }
                HttpUri v14 = new HttpUri(v6, this.request);
                v4.setUserIdentity(v14);
                v4.setHttpURI(this.contextHandler.getContextPath());
                v4.setCharacterEncodingName(null);
                v4.setPathInfo(this.queryString);
                if (this.request.getQuery() != null || v6.getQuery() != null) {
                    try {
                        v4.setAuthType(v6.getQuery(), this.request.getQuery(), true);
                    }
                    catch (HttpException v15) {
                        if (param3 != DispatcherType.ERROR) {
                            throw v15;
                        }
                        pipeline.warnWithError("Ignoring Original Bad Request Query String: " + v6, v15);
                    }
                }
                v4.setContext(v13);
                this.contextHandler.handle(this.queryString, v4, (HttpServletRequest)param1, (HttpServletResponse)param2);
                if (!v4.getAuthentication().isReady() && !v5.getHttpOutput().isBuffering()) {
                    try {
                        param2.getOutputStream().close();
                    }
                    catch (IllegalStateException v15) {
                        param2.getWriter().close();
                    }
                }
            }
        }
        finally {
            v4.setUserIdentity(v6);
            v4.setHttpURI(v7);
            v4.setCharacterEncodingName(v8);
            v4.setPathInfo(v9);
            v4.setTrailers(v10);
            v4.consumeInput();
            v4.setContext(v11);
            v4.setDispatcherTypeEnum(v12);
        }
    }

    private static void doDispatch(HttpUri param0, Request param1) {
        HttpChannel v2;
        ChunkedStream v3;
        HttpCompliance v4;
        String v5;
        if (!param0.isAbsolute() || (v5 = HttpCompliance.getSectionName(v4 = (v3 = (v2 = param1.getInputStreamWrapper()) == null ? null : v2.getEndPoint()) instanceof HttpConnection2 ? ((HttpConnection2)v3).getConfiguration() : (v2 != null ? (HttpCompliance)((Object)v2.getConnector().getBean(HttpCompliance.class)) : null), param0)) == null) {
            return;
        }
        throw new IllegalStateException(v5);
    }

    public String toString() {
        return String.format("Dispatcher@0x%x{%s,%s}", this.hashCode(), this.pathInfo, this.request);
    }

    private class IncludeAttributes
    extends AttributeContext.Wrapper {
        private String queryString;
        private String pathInfo;
        private String requestUri;
        private String contextPath;
        private String servletPath;

        public IncludeAttributes(AttributeContext param2) {
            super(param2);
        }

        @Override
      public Object getAttribute(String param1) {
         if (Dispatcher2.this.pathInfo == null) {
            switch (param1) {
               case "javax.servlet.forward.path_info":
                  return this.contextPath;
               case "javax.servlet.forward.request_uri":
                  return this.queryString;
               case "javax.servlet.forward.servlet_path":
                  return this.requestUri;
               case "javax.servlet.forward.context_path":
                  return this.pathInfo;
               case "javax.servlet.forward.query_string":
                  return this.servletPath;
            }
         }

         return param1.startsWith("javax.servlet.include.") ? null : this.wrapped.getAttribute(param1);
      }

        @Override
        public Enumeration<String> getAttributeNames() {
            HashSet<String> v1 = new HashSet<String>();
            Enumeration<String> v2 = this.wrapped.getAttributeNames();
            while (v2.hasMoreElements()) {
                String v3 = v2.nextElement();
                if (!v3.startsWith("javax.servlet.include.")) {
                    v1.add(v3);
                }
            }
            if (Dispatcher2.this.pathInfo != null) {
                return Collections.enumeration(v1);
            }
            if (this.contextPath != null) {
                v1.add("javax.servlet.include.path_info");
            }
            if (this.queryString != null) {
                v1.add("javax.servlet.include.request_uri");
            }
            if (this.requestUri != null) {
                v1.add("javax.servlet.include.servlet_path");
            }
            if (this.pathInfo != null) {
                v1.add("javax.servlet.include.context_path");
            }
            if (this.servletPath != null) {
                v1.add("javax.servlet.include.query_string");
            }
            return Collections.enumeration(v1);
        }

        @Override
      public void setAttribute(String param1, Object param2) {
         if (Dispatcher2.this.pathInfo == null && param1.startsWith("javax.servlet.")) {
            switch (param1) {
               case "javax.servlet.forward.path_info":
                  this.contextPath = (String)param2;
                  break;
               case "javax.servlet.forward.request_uri":
                  this.queryString = (String)param2;
                  break;
               case "javax.servlet.forward.servlet_path":
                  this.requestUri = (String)param2;
                  break;
               case "javax.servlet.forward.context_path":
                  this.pathInfo = (String)param2;
                  break;
               case "javax.servlet.forward.query_string":
                  this.servletPath = (String)param2;
                  break;
               default:
                  if (param2 == null) {
                     this.wrapped.removeAttribute(param1);
                  } else {
                     this.wrapped.setAttribute(param1, param2);
                  }
            }
         } else if (param2 == null) {
            this.wrapped.removeAttribute(param1);
         } else {
            this.wrapped.setAttribute(param1, param2);
         }
      }

        public String toString() {
            return "INCLUDE+" + this.wrapped.toString();
        }

        @Override
        public void clear() {
            throw new IllegalStateException();
        }

        @Override
        public void removeAttribute(String param1) {
            this.setAttribute(param1, null);
        }

        public static /* synthetic */ String getAttribute(IncludeAttributes param0, String param1) {
            param0.queryString = param1;
            return param1;
        }

        public static /* synthetic */ String getStringAttribute(IncludeAttributes param0, String param1) {
            param0.pathInfo = param1;
            return param1;
        }

        public static /* synthetic */ String getContextPath(IncludeAttributes param0, String param1) {
            param0.requestUri = param1;
            return param1;
        }

        public static /* synthetic */ String getRequestUri(IncludeAttributes param0, String param1) {
            param0.contextPath = param1;
            return param1;
        }

        public static /* synthetic */ String getServletPath(IncludeAttributes param0, String param1) {
            param0.servletPath = param1;
            return param1;
        }
    }

    private class ForwardAttributes
    extends AttributeContext.Wrapper {
        private String queryString;
        private String pathInfo;
        private String requestUri;
        private String contextPath;
        private String servletPath;

        public ForwardAttributes(AttributeContext param2) {
            super(param2);
        }

        @Override
      public Object getAttribute(String param1) {
         if (Dispatcher2.this.pathInfo == null) {
            switch (param1) {
               case "javax.servlet.forward.path_info":
                  return this.contextPath;
               case "javax.servlet.forward.request_uri":
                  return this.queryString;
               case "javax.servlet.forward.servlet_path":
                  return this.requestUri;
               case "javax.servlet.forward.context_path":
                  return this.pathInfo;
               case "javax.servlet.forward.query_string":
                  return this.servletPath;
            }
         }

         return param1.startsWith("javax.servlet.include.") ? null : this.wrapped.getAttribute(param1);
      }

        @Override
        public Enumeration<String> getAttributeNames() {
            HashSet<String> v1 = new HashSet<String>();
            Enumeration<String> v2 = this.wrapped.getAttributeNames();
            while (v2.hasMoreElements()) {
                String v3 = v2.nextElement();
                if (v3.startsWith("javax.servlet.include.")) {
                    continue;
                }
                if (v3.startsWith("javax.servlet.forward.")) {
                    continue;
                }
                v1.add(v3);
            }
            if (Dispatcher2.this.pathInfo != null) {
                return Collections.enumeration(v1);
            }
            if (this.contextPath != null) {
                v1.add("javax.servlet.forward.path_info");
            }
            if (this.queryString != null) {
                v1.add("javax.servlet.forward.request_uri");
            }
            if (this.requestUri != null) {
                v1.add("javax.servlet.forward.servlet_path");
            }
            if (this.pathInfo != null) {
                v1.add("javax.servlet.forward.context_path");
            }
            if (this.servletPath != null) {
                v1.add("javax.servlet.forward.query_string");
            }
            return Collections.enumeration(v1);
        }

        @Override
      public void setAttribute(String param1, Object param2) {
         if (Dispatcher2.this.pathInfo == null && param1.startsWith("javax.servlet.")) {
            switch (param1) {
               case "javax.servlet.forward.path_info":
                  this.contextPath = (String)param2;
                  break;
               case "javax.servlet.forward.request_uri":
                  this.queryString = (String)param2;
                  break;
               case "javax.servlet.forward.servlet_path":
                  this.requestUri = (String)param2;
                  break;
               case "javax.servlet.forward.context_path":
                  this.pathInfo = (String)param2;
                  break;
               case "javax.servlet.forward.query_string":
                  this.servletPath = (String)param2;
                  break;
               default:
                  if (param2 == null) {
                     this.wrapped.removeAttribute(param1);
                  } else {
                     this.wrapped.setAttribute(param1, param2);
                  }
            }
         } else if (param2 == null) {
            this.wrapped.removeAttribute(param1);
         } else {
            this.wrapped.setAttribute(param1, param2);
         }
      }

        public String toString() {
            return "FORWARD+" + this.wrapped.toString();
        }

        @Override
        public void clear() {
            throw new IllegalStateException();
        }

        @Override
        public void removeAttribute(String param1) {
            this.setAttribute(param1, null);
        }

        public static /* synthetic */ String getAttribute(ForwardAttributes param0, String param1) {
            param0.contextPath = param1;
            return param1;
        }

        public static /* synthetic */ String getStringAttribute(ForwardAttributes param0, String param1) {
            param0.servletPath = param1;
            return param1;
        }

        public static /* synthetic */ String getContextPath(ForwardAttributes param0, String param1) {
            param0.queryString = param1;
            return param1;
        }

        public static /* synthetic */ String getRequestUri(ForwardAttributes param0, String param1) {
            param0.pathInfo = param1;
            return param1;
        }

        public static /* synthetic */ String getServletPath(ForwardAttributes param0, String param1) {
            param0.requestUri = param1;
            return param1;
        }
    }
}

