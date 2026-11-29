package com.preemptive.dasho;

import com.preemptive.dasho.CompressionHandler;
import com.preemptive.dasho.DeflaterPool;
import com.preemptive.dasho.GzipConnection;
import com.preemptive.dasho.HandlerWrapper;
import com.preemptive.dasho.HttpFieldHeader;
import com.preemptive.dasho.HttpMethodName;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.MutableHttpFields;
import com.preemptive.dasho.OptionLookup;
import com.preemptive.dasho.PatternSet;
import com.preemptive.dasho.PropertyNameSet;
import com.preemptive.dasho.Request;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.SetFactory;
import com.preemptive.dasho.ZipExtraField;
import java.io.File;
import java.io.IOException;
import java.util.EnumSet;
import java.util.List;
import java.util.ListIterator;
import java.util.regex.Pattern;
import java.util.zip.Deflater;
import javax.servlet.DispatcherType;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.eclipse.jetty.http.HttpHeader;

public class GzipHandler
extends HandlerWrapper
implements CompressionHandler {
    private static final Logger LOG = ResourceLoader.getLogger(GzipHandler.class);
    private static final HttpFieldHeader CONTENT_ENCODING = new ZipExtraField("X-Content-Encoding", "gzip");
    private static final Pattern ACCEPTS_GZIP_PATTERN = Pattern.compile(".*, *gzip");
    private int compressionLevel;
    private DeflaterPool deflaterPool;
    private int minGzipSize;
    private int poolCapacity;
    @Deprecated
    private boolean syncFlush;
    private boolean checkContentEncoding;
    private int inflateBufferSize;
    private EnumSet<DispatcherType> dispatcherTypes;
    private final SetFactory<String> excludedUserAgents;
    private final SetFactory<String> includedMethods;
    private final SetFactory<String> excludedMimeTypes;
    private final SetFactory<String> excludedContentTypes;
    private HttpFieldHeader varyField;

   public GzipHandler() {
      this.compressionLevel = -1;
      this.deflaterPool = null;
      this.minGzipSize = 32;
      this.poolCapacity = -1;
      this.syncFlush = false;
      this.checkContentEncoding = false;
      this.inflateBufferSize = -1;
      this.dispatcherTypes = EnumSet.of(DispatcherType.REQUEST);
      this.excludedUserAgents = new SetFactory<String>();
      this.includedMethods = new SetFactory<String>();
      this.excludedMimeTypes = new SetFactory(PatternSet.class);
      this.excludedContentTypes = new SetFactory<String>();
      this.includedMethods.include(HttpMethodName.CONNECT.getHttpName());

      for (String v2 : OptionLookup.getOptionNames()) {
         if ("image/svg+xml".equals(v2)) {
            this.excludedMimeTypes.exclude("*.svgz");
         } else if (v2.startsWith("image/") || v2.startsWith("audio/") || v2.startsWith("video/")) {
            this.excludedContentTypes.exclude(v2);
         }
      }

      this.excludedContentTypes.exclude("application/compress");
      this.excludedContentTypes.exclude("application/zip");
      this.excludedContentTypes.exclude("application/gzip");
      this.excludedContentTypes.exclude("application/bzip2");
      this.excludedContentTypes.exclude("application/brotli");
      this.excludedContentTypes.exclude("application/x-xz");
      this.excludedContentTypes.exclude("application/x-rar-compressed");
      if (LOG.isDebugEnabled()) {
         LOG.debug("{} mime types {}", this, this.excludedContentTypes);
      }

      this.excludedUserAgents.exclude(".*MSIE 6.0.*");
   }

    public boolean isCheckContentEncoding() {
        return this.checkContentEncoding;
    }

    @Override
    public void doStart() throws Exception {
        GzipHandler gzipHandler = this;
        this.deflaterPool = gzipHandler.newDeflaterPool(gzipHandler.compressionLevel);
        this.addBean(this.deflaterPool);
        this.varyField = this.excludedUserAgents.size() > 0 ? GzipConnection.ACCEPT_ENCODING_GZIP_DEFLATE : GzipConnection.CONTENT_ENCODING_GZIP;
        super.doStart();
    }

    public int getPoolCapacity() {
        return this.poolCapacity;
    }

    @Override
    public Deflater acquireDeflater(Request param1, long param2) {
        MutableHttpFields v4 = param1.getChannel();
        String v5 = v4.getValue(HttpHeader.USER_AGENT);
        if (v5 != null && !this.isUserAgentExcluded(v5)) {
            LOG.debug("{} excluded user agent {}", this, param1);
            return null;
        }
        if (param2 >= 0L && param2 < (long)this.minGzipSize) {
            LOG.debug("{} excluded minGzipSize {}", this, param1);
            return null;
        }
        if (!v4.contains(HttpHeader.ACCEPT_ENCODING, "gzip")) {
            LOG.debug("{} excluded not gzip accept {}", this, param1);
            return null;
        }
        return (Deflater)this.deflaterPool.poll();
    }

    public HttpFieldHeader getVaryField() {
        return this.varyField;
    }

    /*
     * Exception decompiling
     */
    @Override
   public void handle(String param1, Request param2, HttpServletRequest param3, HttpServletResponse param4) throws IOException, ServletException {
      ServletContext v5 = param2.getServletContext();
      String v6 = v5 == null ? param2.getRequestURI() : URIUtil.addPaths(param2.getServletPath(), param2.getPathInfo());
      LOG.debug("{} handle {} in {}", this, param2, v5);
      if (!this.dispatcherTypes.contains(param2.getDispatcherType())) {
         LOG.debug("{} excluded by dispatcherType {}", this, param2.getDispatcherType());
         this.handler.handle(param1, param2, param3, param4);
      } else {
         if (this.inflateBufferSize > 0 && !param2.isInputAvailable()) {
            boolean v7 = false;
            ListIterator<HttpFieldHeader> v8 = param2.getChannel().listIterator();

            while (v8.hasNext()) {
               HttpFieldHeader v9 = v8.next();
               if (v9.getHeader() == HttpHeader.CONTENT_ENCODING) {
                  if (v9.getName().equalsIgnoreCase("gzip")) {
                     v8.set(CONTENT_ENCODING);
                     v7 = true;
                     break;
                  }

                  if (ACCEPTS_GZIP_PATTERN.matcher(v9.getName()).matches()) {
                     String v10 = v9.getName();
                     v10 = v10.substring(0, v10.lastIndexOf(44));
                     v8.set(new HttpFieldHeader(HttpHeader.CONTENT_ENCODING, v10));
                     v8.add(CONTENT_ENCODING);
                     v7 = true;
                     break;
                  }
               }
            }

            if (v7) {
               if (LOG.isDebugEnabled()) {
                  LOG.debug("{} inflate {}", this, param3);
               }

               param2.getConnector().addInterceptor(new ByteBufferAggregator(param2.getInputStreamWrapper().getRequest(), this.inflateBufferSize));
               param2.getChannel().computeField(HttpHeader.CONTENT_LENGTH, (param0, param1x) -> {
                  if (param1x == null) {
                     return null;
                  } else {
                     String v2 = ((List<HttpFieldHeader>)param1x).stream().map(HttpFieldHeader::getName).findAny().orElse("0");
                     return new HttpFieldHeader("X-Content-Length", v2);
                  }
               });
            }
         }

         if (param4.isCommitted()) {
            this.handler.handle(param1, param2, param3, param4);
         } else {
            HttpOutput var16 = param2.getHttpVersion().getHttpOutput();

            for (HttpOutput.OutputInterceptor var17 = var16.getInterceptor(); var17 != null; var17 = var17.getTransportConnection()) {
               if (var17 instanceof GzipConnection) {
                  LOG.debug("{} already intercepting {}", this, param3);
                  this.handler.handle(param1, param2, param3, param4);
                  return;
               }
            }

            if (!StringCache.isBlank(ContentEncoding.ETAG_SEPARATOR)) {
               ListIterator<HttpFieldHeader> var18 = param2.getChannel().listIterator();

               while (var18.hasNext()) {
                  HttpFieldHeader var22 = var18.next();
                  if (var22.getHeader() == HttpHeader.IF_NONE_MATCH || var22.getHeader() == HttpHeader.IF_MATCH) {
                     String v11 = var22.getName();
                     String v12 = ContentEncoding.GZIP.stripSuffix(v11);
                     if (!v12.equals(v11)) {
                        var18.set(new HttpFieldHeader(var22.getHeader(), v12));
                        param2.setAttribute("o.e.j.s.h.gzip.GzipHandler.etag", v11);
                     }
                  }
               }
            }

            if (!this.includedMethods.test(param2.getMethod())) {
               LOG.debug("{} excluded by method {}", this, param3);
               this.handler.handle(param1, param2, param3, param4);
            } else if (!this.isMimeTypeExcluded(v6)) {
               LOG.debug("{} excluded by path {}", this, param3);
               this.handler.handle(param1, param2, param3, param4);
            } else {
               String var19 = v5 == null ? OptionLookup.getString(v6) : v5.getMimeType(v6);
               if (var19 != null) {
                  var19 = MutableHttpFields.getStringValue(var19, null);
                  if (!this.isCompressibleMimeType(var19)) {
                     LOG.debug("{} excluded by path suffix mime type {}", this, param3);
                     this.handler.handle(param1, param2, param3, param4);
                     return;
                  }
               }

               if (this.syncFlush && v5 != null) {
                  String var23 = param3.getServletContext().getRealPath(v6);
                  if (var23 != null) {
                     File var25 = new File(var23 + ".gz");
                     if (var25.exists()) {
                        LOG.debug("{} gzip exists {}", this, param3);
                        this.handler.handle(param1, param2, param3, param4);
                        return;
                     }
                  }
               }

               HttpOutput.OutputInterceptor var24 = var16.getInterceptor();

               try {
                  var16.setInterceptor(new GzipConnection(this, this.getVaryField(), param2.getInputStreamWrapper(), var24, this.isCheckContentEncoding()));
                  if (this.handler != null) {
                     this.handler.handle(param1, param2, param3, param4);
                  }
               } finally {
                  if (!param2.isInputAvailable() && !param2.isAsyncStarted()) {
                     var16.setInterceptor(var24);
                  }
               }
            }
         }
      }
   }

    public boolean isUserAgentExcluded(String param1) {
        if (param1 == null) {
            return false;
        }
        return this.excludedUserAgents.test(param1);
    }

    @Override
    public boolean isCompressibleMimeType(String param1) {
        return this.excludedContentTypes.test(param1);
    }

    public boolean isMimeTypeExcluded(String param1) {
        if (param1 == null) {
            return true;
        }
        return this.excludedMimeTypes.test(param1);
    }

    @Override
    public void releaseDeflater(Deflater param1) {
        this.deflaterPool.offer(param1);
    }

    public DeflaterPool newDeflaterPool(int param1) {
        return new DeflaterPool(param1, this.getPoolCapacity(), true);
    }

    @Override
    public String toString() {
        return String.format("%s@%x{%s,min=%s,inflate=%s}", this.getClass().getSimpleName(), this.hashCode(), this.getState(), this.minGzipSize, this.inflateBufferSize);
    }

    private static /* synthetic */ HttpFieldHeader selectVaryField(HttpHeader param0, List param1) {
        if (param1 == null) {
            return null;
        }
        String v2 = ((List<HttpFieldHeader>)param1).stream().map(HttpFieldHeader::getName).findAny().orElse("0");
        return new HttpFieldHeader("X-Content-Length", v2);
    }
}

