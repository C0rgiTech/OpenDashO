package com.preemptive.dasho;

import com.preemptive.dasho.AbstractResourceHandle;
import com.preemptive.dasho.ContextHandler;
import com.preemptive.dasho.HandlerWrapper;
import com.preemptive.dasho.HttpMethodName;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.OptionLookup;
import com.preemptive.dasho.PathResourceFactory;
import com.preemptive.dasho.Request;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.ResourceResolver;
import com.preemptive.dasho.ResourceService;
import com.preemptive.dasho.URIUtil;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class DefaultServlet2
extends HandlerWrapper
implements ResourceResolver,
ResourceService.PathNormalizer {
    private static final Logger logger = ResourceLoader.getLogger(DefaultServlet2.class);
    public AbstractResourceHandle baseResource;
    public ContextHandler mimeTypes;
    public AbstractResourceHandle resourceBase;
    public OptionLookup cacheControl;
    private final ResourceService servletContext;
    public AbstractResourceHandle contextHandler;
    public String[] welcomeFiles = new String[]{"index.html"};

    public DefaultServlet2(ResourceService param1) {
        this.servletContext = param1;
    }

    public DefaultServlet2() {
        this(new ResourceService(){

            @Override
            public void sendNotFound(HttpServletRequest param1, HttpServletResponse param2) throws IOException {
            }
        });
        this.servletContext.setPathSuffixes(new ArrayList<String>(Arrays.asList(".svgz")));
    }

    @Override
    public String getWelcomeFile(String param1) {
        if (this.welcomeFiles == null) {
            return null;
        }
        int v2 = 0;
        while (v2 < this.welcomeFiles.length) {
            String v3 = URIUtil.addPaths(param1, this.welcomeFiles[v2]);
            AbstractResourceHandle v4 = this.getResource(v3);
            if (v4 != null && v4.exists()) {
                return v3;
            }
            ++v2;
        }
        return null;
    }

    @Override
    public void doStart() throws Exception {
        ContextHandler.Context v1 = ContextHandler.getCurrentContext();
        ContextHandler contextHandler = this.mimeTypes = v1 == null ? null : v1.getContextHandler();
        if (this.cacheControl == null) {
            this.cacheControl = this.mimeTypes == null ? new OptionLookup() : this.mimeTypes.getMimeTypes();
        }
        this.servletContext.setResourceFactory(new PathResourceFactory(this, this.cacheControl, this.servletContext.getMimeTypes()));
        this.servletContext.setPathNormalizer(this);
        super.doStart();
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
   public AbstractResourceHandle getResource(String param1) {
      if (logger.isDebugEnabled()) {
         logger.debug("{} getResource({})", this.mimeTypes == null ? this.baseResource : this.mimeTypes, this.baseResource, param1);
      }

      if (param1 != null && param1.startsWith("/")) {
         try {
            AbstractResourceHandle v2 = null;
            if (this.baseResource != null) {
               v2 = this.baseResource.resolveChild(param1);
               if (v2 != null && v2.isFilesystemOnly() && (this.mimeTypes == null || !this.mimeTypes.checkAlias(param1, v2))) {
                  if (logger.isDebugEnabled()) {
                     logger.debug("resource={} alias={}", v2, v2.getBaseUri());
                  }

                  return null;
               }
            } else if (this.mimeTypes != null) {
               v2 = this.mimeTypes.getResource(param1);
            }

            if ((v2 == null || !v2.exists()) && param1.endsWith("/jetty-dir.css")) {
               v2 = this.getBaseResource();
            }

            return v2;
         } catch (Exception var3) {
            logger.debugThrowable(var3);
            return null;
         }
      } else {
         return null;
      }
   }

    public AbstractResourceHandle getBaseResource() {
        if (this.contextHandler != null) {
            return this.contextHandler;
        }
        if (this.resourceBase != null) return this.resourceBase;
        this.resourceBase = DefaultServlet2.getResourceBase();
        return this.resourceBase;
    }

    public static AbstractResourceHandle getResourceBase() {
        return AbstractResourceHandle.fromUrl(DefaultServlet2.class.getResource("/jetty-dir.css"));
    }

    @Override
    public void handle(String param1, Request param2, HttpServletRequest param3, HttpServletResponse param4) throws IOException, ServletException {
        if (param2.isInputAvailable()) {
            return;
        }
        if (!HttpMethodName.CONNECT.matchesIgnoreCase(param3.getMethod()) && !HttpMethodName.PROPFIND.matchesIgnoreCase(param3.getMethod())) {
            super.handle(param1, param2, param3, param4);
            return;
        }
        if (this.servletContext.service(param3, param4)) {
            param2.setSecure(true);
            return;
        }
        super.handle(param1, param2, param3, param4);
    }
}

