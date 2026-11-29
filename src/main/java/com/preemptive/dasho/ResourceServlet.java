package com.preemptive.dasho;

import com.preemptive.dasho.AbstractResourceHandle;
import com.preemptive.dasho.CachedContentFactory;
import com.preemptive.dasho.ContentEncoding;
import com.preemptive.dasho.ContextHandler;
import com.preemptive.dasho.DefaultServlet2;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.OptionLookup;
import com.preemptive.dasho.PathResourceFactory;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.ResourceResolver;
import com.preemptive.dasho.ResourceService;
import com.preemptive.dasho.ServletContextHandler;
import com.preemptive.dasho.URIUtil;
import com.preemptive.dasho.ZipExtraField;
import java.io.IOException;
import java.util.ArrayList;
import java.util.StringTokenizer;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.UnavailableException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.eclipse.jetty.http.HttpHeader;

public class ResourceServlet
extends HttpServlet
implements ResourceResolver,
ResourceService.PathNormalizer {
    private static final Logger LOGGER = ResourceLoader.getLogger(ResourceServlet.class);
    private static final long serialVersionUID = 4930458713846881193L;
    private final ResourceService resourceCache;
    private ServletContext servletContext;
    private ContextHandler configuration;
    private boolean listingsEnabled = false;
    private boolean directoriesEnabled = false;
    private AbstractResourceHandle defaultResource;
    private CachedContentFactory cacheControl;
    private OptionLookup welcomeFiles;
    private String[] pathFilters;
    private AbstractResourceHandle errorResource;
    private boolean gzipEnabled = false;
    private String stylesheet;
    private ServletContextHandler authenticator;

    public ResourceServlet(ResourceService param1) {
        this.resourceCache = param1;
    }

    public ResourceServlet() {
        this(new ResourceService());
    }

    @Override
   public void init() throws UnavailableException {
      this.servletContext = this.getServletContext();
      this.configuration = this.createCache(this.servletContext);
      this.welcomeFiles = this.configuration.getMimeTypes();
      this.pathFilters = this.configuration.getWelcomeFiles();
      if (this.pathFilters == null) {
         this.pathFilters = new String[]{"index.html", "index.jsp"};
      }

      this.resourceCache.setAcceptRanges(this.isAllowed("acceptRanges", this.resourceCache.isAcceptRanges()));
      this.resourceCache.setDirAllowed(this.isAllowed("dirAllowed", this.resourceCache.isDirAllowed()));
      this.resourceCache.setRedirectWelcome(this.isAllowed("redirectWelcome", this.resourceCache.isRedirectWelcome()));
      this.resourceCache.setMimeTypes(this.listResources(this.getInitParameter("precompressed"), this.isAllowed("gzip", false)));
      this.resourceCache.setPathInfoOnly(this.isAllowed("pathInfoOnly", this.resourceCache.isPathInfoOnly()));
      this.resourceCache.setEtags(this.isAllowed("etags", this.resourceCache.isEtags()));
      if ("exact".equals(this.getInitParameter("welcomeServlets"))) {
         this.directoriesEnabled = true;
         this.listingsEnabled = false;
      } else {
         this.listingsEnabled = this.isAllowed("welcomeServlets", this.listingsEnabled);
      }

      this.gzipEnabled = this.isAllowed("useFileMappedBuffer", this.gzipEnabled);
      this.stylesheet = this.getInitParameter("relativeResourceBase");
      var v1 = this.getInitParameter("resourceBase");
      label166:
      if (v1 == null) {
         var v2 = this.getInitParameter("stylesheet");

         try {
            if (v2 != null) {
               this.errorResource = AbstractResourceHandle.fromPath(v2);
               if (!this.errorResource.exists()) {
                  LOGGER.debug2("!" + v2);
                  this.errorResource = null;
               }
            }

            if (this.errorResource == null) {
               this.errorResource = DefaultServlet2.getResourceBase();
            }
         } catch (Exception var14) {
            LOGGER.debug2(var14.toString());
            LOGGER.debugThrowable(var14);
         }

         var v3 = this.getStatus("encodingHeaderCacheSize", -1);
         if (v3 >= 0) {
            this.resourceCache.setCacheSize(v3);
         }

         var v4 = this.getInitParameter("cacheControl");
         if (v4 != null) {
            this.resourceCache.setCacheControl(new ZipExtraField(HttpHeader.CACHE_CONTROL, v4));
         }

         var v5 = this.getInitParameter("resourceCache");
         int v6 = this.getStatus("maxCacheSize", -2);
         int v7 = this.getStatus("maxCachedFileSize", -2);
         int v8 = this.getStatus("maxCachedFiles", -2);
         if (v5 != null) {
            if (v6 != -1 || v7 != -2 || v8 != -2) {
               LOGGER.debug("ignoring resource cache configuration, using resourceCache attribute");
            }

            if (this.stylesheet != null || this.defaultResource != null) {
               throw new UnavailableException("resourceCache specified with resource bases");
            }

            this.cacheControl = (CachedContentFactory)this.servletContext.getAttribute(v5);
         }

         try {
            if (this.cacheControl == null && (v8 != -2 || v6 != -2 || v7 != -2)) {
               this.cacheControl = new CachedContentFactory(
                  null, this, this.welcomeFiles, this.gzipEnabled, this.resourceCache.isEtags(), this.resourceCache.getMimeTypes()
               );
               if (v6 >= 0) {
                  this.cacheControl.setMaxCachedEntries(v6);
               }

               if (v7 >= -1) {
                  this.cacheControl.setCacheSize(v7);
               }

               if (v8 >= -1) {
                  this.cacheControl.setEvictionThreshold(v8);
               }

               this.servletContext.setAttribute(v5 == null ? "resourceCache" : v5, this.cacheControl);
            }
         } catch (Exception var16) {
            LOGGER.warnWithError("EXCEPTION ", var16);
            throw new UnavailableException(var16.toString());
         }

         Resource.Factory v9 = this.cacheControl;
         if (v9 == null) {
            v9 = new PathResourceFactory(this, this.welcomeFiles, this.resourceCache.getMimeTypes());
            if (v5 != null) {
               this.servletContext.setAttribute(v5, v9);
            }
         }

         this.resourceCache.setResourceFactory((Resource.Factory)v9);
         this.resourceCache.setPathNormalizer(this);
         var v10 = new ArrayList();
         var v11 = this.getInitParameter("otherGzipFileExtensions");
         if (v11 != null) {
            var v12 = new StringTokenizer(v11, ",", false);

            while (v12.hasMoreTokens()) {
               var v13 = v12.nextToken().trim();
               v10.add(v13.charAt(0) == '.' ? v13 : "." + v13);
            }
         } else {
            v10.add(".svgz");
         }

         this.resourceCache.setPathSuffixes(v10);
         this.authenticator = this.configuration.getComponent(ServletContextHandler.class);
         if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("resource base = " + this.defaultResource);
         }
      } else if (this.stylesheet != null) {
         throw new UnavailableException("resourceBase & relativeResourceBase");
      } else {
         try {
            this.defaultResource = this.configuration.newResource(v1);
            break label166;
         } catch (Exception var15) {
            LOGGER.warnWithError("EXCEPTION ", var15);
            throw new UnavailableException(var15.toString());
         }
      }
   }

    private final ContentEncoding[] listResources(String param1, boolean param2) {
        ArrayList<ContentEncoding> v3 = new ArrayList<ContentEncoding>();
        if (param1 != null && param1.indexOf(61) > 0) {
            for (String v7 : param1.split(",")) {
                String[] v8 = v7.split("=");
                String v9 = v8[0].trim();
                String v10 = v8[1].trim();
                v3.add(new ContentEncoding(v9, v10));
                if (!param2 || v3.contains(ContentEncoding.GZIP)) continue;
                v3.add(ContentEncoding.GZIP);
            }
        } else if (param1 != null) {
            if (Boolean.parseBoolean(param1)) {
                v3.add(ContentEncoding.BROTLI);
                v3.add(ContentEncoding.GZIP);
            }
        } else if (param2) {
            v3.add(ContentEncoding.GZIP);
        }
        return v3.toArray(new ContentEncoding[v3.size()]);
    }

    public ContextHandler createCache(ServletContext param1) {
        ContextHandler.Context v2 = ContextHandler.getCurrentContext();
        if (v2 == null) {
            if (param1 instanceof ContextHandler.Context) {
                return ((ContextHandler.Context)param1).getContextHandler();
            }
            throw new IllegalArgumentException("The servletContext " + param1 + " " + param1.getClass().getName() + " is not " + ContextHandler.Context.class.getName());
        }
        return v2.getContextHandler();
    }

    public String getInitParameter(String param1) {
        String v2 = this.getServletContext().getInitParameter("org.eclipse.jetty.servlet.Default." + param1);
        if (v2 == null) {
            v2 = super.getInitParameter(param1);
        }
        return v2;
    }

    private final boolean isAllowed(String param1, boolean param2) {
        String v3 = this.getInitParameter(param1);
        if (v3 == null || v3.length() == 0) {
            return param2;
        }
        return v3.startsWith("t") || v3.startsWith("T") || v3.startsWith("y") || v3.startsWith("Y") || v3.startsWith("1");
    }

    private final int getStatus(String param1, int param2) {
        String v3 = this.getInitParameter(param1);
        if (v3 != null && v3.length() > 0) {
            return Integer.parseInt(v3);
        }
        return param2;
    }

    @Override
    public AbstractResourceHandle getResource(String param1) {
        AbstractResourceHandle v2 = null;
        if (this.stylesheet != null) {
            param1 = URIUtil.addPaths(this.stylesheet, param1);
        }
        try {
            if (this.defaultResource != null) {
                v2 = this.defaultResource.resolveChild(param1);
                if (!this.configuration.checkAlias(param1, v2)) {
                    v2 = null;
                }
            } else {
                if (!(this.servletContext instanceof ContextHandler.Context)) {
                    return null;
                }
                v2 = this.configuration.getResource(param1);
            }
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("Resource " + param1 + "=" + v2);
            }
        }
        catch (IOException v4) {
            LOGGER.fatal(v4);
        }
        if ((v2 == null || !v2.exists()) && param1.endsWith("/jetty-dir.css")) {
            v2 = this.errorResource;
        }
        return v2;
    }

    public void doGet(HttpServletRequest param1, HttpServletResponse param2) throws ServletException, IOException {
        if (!this.resourceCache.service(param1, param2)) {
            param2.sendError(404);
        }
    }

    public void doPost(HttpServletRequest param1, HttpServletResponse param2) throws ServletException, IOException {
        this.doGet(param1, param2);
    }

    public void doHead(HttpServletRequest param1, HttpServletResponse param2) throws ServletException, IOException {
        this.doGet(param1, param2);
    }

    public void doTrace(HttpServletRequest param1, HttpServletResponse param2) throws ServletException, IOException {
        param2.sendError(405);
    }

    public void doOptions(HttpServletRequest param1, HttpServletResponse param2) throws ServletException, IOException {
        param2.setHeader("Allow", "GET,HEAD,POST,OPTIONS");
    }

    public void destroy() {
        if (this.cacheControl != null) {
            this.cacheControl.clearCache();
        }
        super.destroy();
    }

    @Override
    public String getWelcomeFile(String param1) {
        if (this.pathFilters == null) {
            return null;
        }
        String v2 = null;
        for (String v6 : this.pathFilters) {
            String v7 = URIUtil.addPaths(param1, v6);
            AbstractResourceHandle v8 = this.getResource(v7);
            if (v8 != null && v8.exists()) {
                return v7;
            }
            if (!(this.listingsEnabled || this.directoriesEnabled) || v2 != null) continue;
            MappedResource<ServletHolder> v9 = this.authenticator.getResourceHolder(v7);
            if (v9 == null || ((ServletHolder)v9.getResource()).newInstance() == this) continue;
            if (!this.listingsEnabled && (!this.directoriesEnabled || !v9.getPathSpec().getDeclaration().equals(v7))) continue;
            v2 = v7;
        }
        return v2;
    }

}
