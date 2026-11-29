package com.preemptive.dasho;

import com.preemptive.dasho.AbstractResourceHandle;
import com.preemptive.dasho.AsyncOperationListener;
import com.preemptive.dasho.BlockingAware;
import com.preemptive.dasho.ByteBufferUtil;
import com.preemptive.dasho.ByteRange2;
import com.preemptive.dasho.ContentEncoding;
import com.preemptive.dasho.ContentSourceFactory;
import com.preemptive.dasho.DateParser;
import com.preemptive.dasho.HttpFieldHeader;
import com.preemptive.dasho.HttpHeaderValue;
import com.preemptive.dasho.HttpOutput;
import com.preemptive.dasho.HttpResponse2;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.MediaTypePreferences;
import com.preemptive.dasho.MultiPartOutputStream;
import com.preemptive.dasho.MutableHttpFields;
import com.preemptive.dasho.Request;
import com.preemptive.dasho.Resource;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.StringList;
import com.preemptive.dasho.URIUtil;
import com.preemptive.dasho.WriterOutputStream;
import com.preemptive.dasho.ZipExtraField;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.invoke.LambdaMetafactory;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import javax.servlet.AsyncContext;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.eclipse.jetty.http.HttpHeader;

public class ResourceService {
    private static final Logger LOG = ResourceLoader.getLogger(ResourceService.class);
    private static final ZipExtraField ACCEPT_RANGES_HEADER = new ZipExtraField(HttpHeader.ACCEPT_RANGES, "bytes");
    private Resource.Factory resourceFactory;
    private PathNormalizer pathNormalizer;
    private boolean acceptRanges = true;
    private boolean dirAllowed = true;
    private boolean redirectWelcome = false;
    private ContentEncoding[] mimeTypes = new ContentEncoding[0];
    private String[] welcomeFiles = new String[0];
    private final Map<String, List<String>> acceptCache = new ConcurrentHashMap<String, List<String>>();
    private int cacheSize = 100;
    private boolean pathInfoOnly = false;
    private boolean etags = false;
    private HttpFieldHeader cacheControl;
    private List<String> pathSuffixes;

    public void setResourceFactory(Resource.Factory param1) {
        this.resourceFactory = param1;
    }

    public void setPathNormalizer(PathNormalizer param1) {
        this.pathNormalizer = param1;
    }

    public boolean isAcceptRanges() {
        return this.acceptRanges;
    }

    public void setAcceptRanges(boolean param1) {
        this.acceptRanges = param1;
    }

    public boolean isDirAllowed() {
        return this.dirAllowed;
    }

    public void setDirAllowed(boolean param1) {
        this.dirAllowed = param1;
    }

    public boolean isRedirectWelcome() {
        return this.redirectWelcome;
    }

    public void setRedirectWelcome(boolean param1) {
        this.redirectWelcome = param1;
    }

    public ContentEncoding[] getMimeTypes() {
        return this.mimeTypes;
    }

    public void setMimeTypes(ContentEncoding[] param1) {
        this.mimeTypes = param1;
        this.welcomeFiles = (String[])Arrays.stream(this.mimeTypes).map(param0 -> param0.getEncoding()).toArray(String[]::new);
    }

    public void setCacheSize(int param1) {
        this.cacheSize = param1;
    }

    public boolean isPathInfoOnly() {
        return this.pathInfoOnly;
    }

    public void setPathInfoOnly(boolean param1) {
        this.pathInfoOnly = param1;
    }

    public boolean isEtags() {
        return this.etags;
    }

    public void setEtags(boolean param1) {
        this.etags = param1;
    }

    public void setCacheControl(HttpFieldHeader param1) {
        if (param1 == null) {
            this.cacheControl = null;
        }
        if (param1.getHeader() != HttpHeader.CACHE_CONTROL) {
            throw new IllegalArgumentException("!Cache-Control");
        }
        this.cacheControl = param1 instanceof ZipExtraField ? param1 : new ZipExtraField(param1.getHeader(), param1.getName());
    }

    public void setPathSuffixes(List<String> param1) {
        this.pathSuffixes = param1;
    }

    /*
     * Exception decompiling
     */
   public boolean service(HttpServletRequest param1, HttpServletResponse param2) throws ServletException, IOException {
      Enumeration<String> v5 = null;
      boolean v6 = param1.getAttribute("javax.servlet.include.request_uri") != null;
      String v3;
      String v4;
      if (v6) {
         v3 = this.pathInfoOnly ? "/" : (String)param1.getAttribute("javax.servlet.include.servlet_path");
         v4 = (String)param1.getAttribute("javax.servlet.include.path_info");
         if (v3 == null) {
            v3 = param1.getServletPath();
            v4 = param1.getPathInfo();
         }
      } else {
         v3 = this.pathInfoOnly ? "/" : param1.getServletPath();
         v4 = param1.getPathInfo();
         v5 = param1.getHeaders(HttpHeader.RANGE.getHeaderName());
         if (!this.hasMoreElements(v5)) {
            v5 = null;
         }
      }

      String v7 = URIUtil.addPaths(v3, v4);
      boolean v8 = (v4 == null ? (this.pathInfoOnly ? "" : v3) : v4).endsWith("/");
      boolean v9 = this.mimeTypes.length > 0 && !v8 && !v6 && v5 == null;
      Resource v10 = null;
      boolean v11 = true;
      boolean var19 = false /* VF: Semaphore variable */;

      label350: {
         label351: {
            label370: {
               label371: {
                  label352: {
                     boolean v12;
                     try {
                        var19 = true;
                        v10 = this.resourceFactory.createResource(v7, param2.getBufferSize());
                        if (LOG.isDebugEnabled()) {
                           LOG.debug("content={}", v10);
                        }

                        if (v10 != null && v10.getPath().exists()) {
                           if (v10.getPath().isDirectory()) {
                              this.sendWelcome(v10, v7, v8, v6, param1, param2);
                              v12 = true;
                              var19 = false;
                              break label350;
                           }

                           if (!v6 && v8 && v7.length() > 1) {
                              String var25 = param1.getQueryString();
                              v7 = v7.substring(0, v7.length() - 1);
                              if (var25 != null && var25.length() != 0) {
                                 v7 = v7 + "?" + var25;
                              }

                              param2.sendRedirect(param2.encodeRedirectURL(URIUtil.addPaths(param1.getContextPath(), v7)));
                              var19 = false;
                              break label351;
                           }

                           if (!v6 && !this.checkConditionalHeaders(param1, param2, v10)) {
                              v12 = true;
                              var19 = false;
                              break label370;
                           }

                           Map<ContentEncoding, ? extends Resource> var23 = v9 ? v10.getChildren() : null;
                           if (var23 != null && var23.size() > 0) {
                              param2.addHeader(HttpHeader.VARY.getHeaderName(), HttpHeader.ACCEPT_ENCODING.getHeaderName());
                              List<String> v13 = this.getAcceptedMimeTypes(param1);
                              ContentEncoding v14 = this.findMimeType(v13, var23.keySet());
                              if (v14 != null) {
                                 Resource v15 = (Resource)var23.get(v14);
                                 if (LOG.isDebugEnabled()) {
                                    LOG.debug("precompressed={}", v15);
                                 }

                                 v10 = v15;
                                 param2.setHeader(HttpHeader.CONTENT_ENCODING.getHeaderName(), v14.getEncoding());
                              }
                           }

                           if (this.matchesPathSuffix(v7)) {
                              param2.setHeader(HttpHeader.CONTENT_ENCODING.getHeaderName(), "gzip");
                           }

                           v11 = this.sendData(param1, param2, v6, v10, v5);
                           var19 = false;
                           break label371;
                        }

                        if (v6) {
                           throw new FileNotFoundException("!" + v7);
                        }

                        this.sendNotFound(param1, param2);
                        v12 = param2.isCommitted();
                        var19 = false;
                     } catch (IllegalArgumentException var20) {
                        LOG.warnWithError("EXCEPTION ", var20);
                        if (!param2.isCommitted()) {
                           param2.sendError(500, var20.getMessage());
                           var19 = false;
                        } else {
                           var19 = false;
                        }
                        break label352;
                     } finally {
                        if (var19) {
                           if (v11 && v10 != null) {
                              v10.release();
                           }
                        }
                     }

                     if (v10 != null) {
                        v10.release();
                     }

                     return v12;
                  }

                  if (v11 && v10 != null) {
                     v10.release();
                  }

                  return true;
               }

               if (v11 && v10 != null) {
                  v10.release();
               }

               return true;
            }

            if (v10 != null) {
               v10.release();
            }

            return true;
         }

         if (v10 != null) {
            v10.release();
         }

         return true;
      }

      if (v10 != null) {
         v10.release();
      }

      return true;
   }

    private final List<String> getAcceptedMimeTypes(HttpServletRequest param1) {
        List<String> v4;
        Enumeration<String> v2 = param1.getHeaders(HttpHeader.ACCEPT_ENCODING.getHeaderName());
        if (!v2.hasMoreElements()) {
            return Collections.emptyList();
        }
        String v3 = v2.nextElement();
        if (v2.hasMoreElements()) {
            StringBuilder v6 = new StringBuilder(v3.length() << 1);
            v6.append(v3);
            do {
                v6.append(',').append(v2.nextElement());
            } while (v2.hasMoreElements());
            v3 = v6.toString();
        }
        if ((v4 = this.acceptCache.get(v3)) != null) return v4;
        MediaTypePreferences v5 = new MediaTypePreferences(this.welcomeFiles);
        v5.appendEscaped(v3);
        v4 = v5.getSortedValues();
        if (this.acceptCache.size() > this.cacheSize) {
            this.acceptCache.clear();
        }
        this.acceptCache.put(v3, v4);
        return v4;
    }

    private final ContentEncoding findMimeType(List<String> param1, Collection<ContentEncoding> param2) {
        if (param2.isEmpty()) {
            return null;
        }

        for (String v4 : param1) {
            if ("*".equals(v4)) {
                return param2.iterator().next();
            }

            if (HttpHeaderValue.IDENTITY.asString().equals(v4)) {
                return null;
            }

            for (ContentEncoding v6 : param2) {
                if (v6.getEncoding().equals(v4)) {
                    return v6;
                }
            }
        }

        return null;
    }

    public void sendWelcome(Resource param1, String param2, boolean param3, boolean param4, HttpServletRequest param5, HttpServletResponse param6) throws ServletException, IOException {
        if (!param3) {
            StringBuilder v12 = new StringBuilder(param5.getRequestURI());
            int v13 = v12.lastIndexOf(";");
            if (v13 >= 0 && v12.lastIndexOf("/", v13) <= 0) {
                v12.insert(v13, '/');
            } else {
                v12.append('/');
            }

            String v14 = param5.getQueryString();
            if (v14 != null && v14.length() != 0) {
                v12.append('?');
                v12.append(v14);
            }

            param6.setContentLength(0);
            param6.sendRedirect(param6.encodeRedirectURL(v12.toString()));
            return;
        }

        String v7 = this.pathNormalizer == null ? null : this.pathNormalizer.getWelcomeFile(param2);
        if (v7 != null) {
            String v8 = param4 ? (String)param5.getAttribute("javax.servlet.include.servlet_path") : param5.getServletPath();
            if (this.pathInfoOnly) {
                v7 = URIUtil.addPaths(v8, v7);
            }

            if (LOG.isDebugEnabled()) {
                LOG.debug("welcome={}", v7);
            }

            ServletContext v9 = param5.getServletContext();
            if (!this.redirectWelcome && v9 != null) {
                RequestDispatcher v15 = v9.getRequestDispatcher(URIUtil.encodePath(v7));
                if (v15 != null) {
                    if (param4) {
                        v15.include(param5, param6);
                    } else {
                        param5.setAttribute("org.eclipse.jetty.server.welcome", v7);
                        v15.forward(param5, param6);
                    }
                }
            } else {
                param6.setContentLength(0);
                String v10 = URIUtil.encodePath(URIUtil.addPaths(param5.getContextPath(), v7));
                String v11 = param5.getQueryString();
                if (v11 != null && !v11.isEmpty()) {
                    v10 = v10 + "?" + v11;
                }

                param6.sendRedirect(param6.encodeRedirectURL(v10));
            }
        } else if (param4 || this.checkConditionalHeaders(param5, param6, param1)) {
            this.sendDirectory(param5, param6, param1.getPath(), param2);
        }
    }

    public boolean matchesPathSuffix(String param1) {
        String v3;
        if (param1 == null) return false;
        if (this.pathSuffixes == null) {
            return false;
        }
        Iterator<String> v2 = this.pathSuffixes.iterator();
        do {
            if (!v2.hasNext()) return false;
        } while (!param1.endsWith(v3 = v2.next()));
        return true;
    }

    private final boolean hasMoreElements(Enumeration<String> param1) {
        if (param1 == null) return false;
        if (!param1.hasMoreElements()) return false;
        return true;
    }

    public void sendNotFound(HttpServletRequest param1, HttpServletResponse param2) throws IOException {
        param2.sendError(404);
    }

    public void sendError(HttpServletResponse param1, int param2, Supplier<String> param3) throws IOException {
        param1.setStatus(param2);
        if (this.etags && param3 != null) {
            param1.setHeader(HttpHeader.ETAG.getHeaderName(), param3.get());
        }
        param1.flushBuffer();
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   public boolean checkConditionalHeaders(HttpServletRequest param1, HttpServletResponse param2, Resource param3) throws IOException {
      try {
         String v4 = null;
         String v5 = null;
         String v6 = null;
         long v7 = -1L;
         if (param1 instanceof Request) {
            var v9 = ((Request)param1).getChannel();
            int v10 = v9.size();

            while (true) {
               int var10000 = v10;
               v10 += -1;
               if (var10000 <= 0) {
                  break;
               }

               var v11 = v9.getFieldByIndex(v10);
               if (v11.getHeader() != null) {
                  switch (v11.getHeader()) {
                     case IF_MATCH:
                        v4 = v11.getName();
                        break;
                     case IF_NONE_MATCH:
                        v5 = v11.getName();
                        break;
                     case IF_MODIFIED_SINCE:
                        v6 = v11.getName();
                        break;
                     case IF_UNMODIFIED_SINCE:
                        v7 = DateParser.parseMillis(v11.getName());
                  }
               }
            }
         } else {
            v4 = param1.getHeader(HttpHeader.IF_MATCH.getHeaderName());
            v5 = param1.getHeader(HttpHeader.IF_NONE_MATCH.getHeaderName());
            v6 = param1.getHeader(HttpHeader.IF_MODIFIED_SINCE.getHeaderName());
            v7 = param1.getDateHeader(HttpHeader.IF_UNMODIFIED_SINCE.getHeaderName());
         }

         if (this.etags) {
            String var17 = param3.getContentLengthText();
            if (v4 != null) {
               boolean var19 = false;
               if (var17 != null) {
                  for (String v13 : new StringList(true, v4)) {
                     if (ContentEncoding.compareWeak(var17, v13)) {
                        var19 = true;
                        break;
                     }
                  }
               }

               if (!var19) {
                  this.sendError(param2, 412, null);
                  return false;
               }
            }

            if (v5 != null && var17 != null) {
               if (ContentEncoding.compareWeak(var17, v5) && v5.indexOf(44) < 0) {
                  this.sendError(param2, 304, v5::toString);
                  return false;
               }

               for (String var23 : new StringList(true, v5)) {
                  if (ContentEncoding.compareWeak(var17, var23)) {
                     this.sendError(param2, 304, var23::toString);
                     return false;
                  }
               }

               return true;
            }
         }

         if (v6 != null) {
            var var18 = param3.getLastModified();
            if (v6.equals(var18)) {
               this.sendError(param2, 304, param3::getContentLengthText);
               return false;
            }

            long v14 = param1.getDateHeader(HttpHeader.IF_MODIFIED_SINCE.getHeaderName());
            if (v14 != -1L && param3.getPath().getSize() / 1000L <= v14 / 1000L) {
               this.sendError(param2, 304, param3::getContentLengthText);
               return false;
            }
         }

         if (v7 != -1L && param3.getPath().getSize() / 1000L > v7 / 1000L) {
            param2.sendError(412);
            return false;
         } else {
            return true;
         }
      } catch (IllegalArgumentException var16) {
         if (!param2.isCommitted()) {
            param2.sendError(400, var16.getMessage());
         }

         throw var16;
      }
   }

    public void sendDirectory(HttpServletRequest param1, HttpServletResponse param2, AbstractResourceHandle param3, String param4) throws IOException {
        if (!this.dirAllowed) {
            param2.sendError(403);
            return;
        }
        byte[] v5 = null;
        String v6 = URIUtil.addPath(param1.getRequestURI(), "/");
        String v7 = param3.resolveRelative(v6, param4.length() > 1, param1.getQueryString());
        if (v7 == null) {
            param2.sendError(403, "No directory");
            return;
        }
        v5 = v7.getBytes(StandardCharsets.UTF_8);
        param2.setContentType("text/html;charset=utf-8");
        param2.setContentLength(v5.length);
        param2.getOutputStream().write(v5);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Handled impossible loop by adding 'first' condition
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public boolean sendData(HttpServletRequest param1, HttpServletResponse param2, boolean param3, final Resource param4, Enumeration<String> param5) throws IOException {
        long v6 = param4.getContentLength();
        OutputStream v8;
        boolean v9;
        try {
            v8 = param2.getOutputStream();
            v9 = !(v8 instanceof HttpOutput) || ((HttpOutput)v8).isClosed();
        }
        catch (IllegalStateException illegalStateException) {
            v8 = new WriterOutputStream(param2.getWriter());
            v9 = true;
        }

        if (LOG.isDebugEnabled()) {
            LOG.debug(String.format("sendData content=%s out=%s async=%b", param4, v8, param1.isAsyncSupported()), new Object[0]);
        }

        if (param5 != null && param5.hasMoreElements() && v6 >= 0L) {
            List<ByteRange2> var30 = ByteRange2.parseRanges(param5, v6);
            if (var30 == null || var30.size() == 0) {
                this.setResponseHeaders(param2, param4, -2L);
                param2.setHeader(HttpHeader.CONTENT_RANGE.getHeaderName(), ByteRange2.formatHeaderValue(v6));
                this.sendError(param2, 416, null);
                return true;
            }

            if (var30.size() == 1) {
                ByteRange2 var31 = var30.iterator().next();
                long v12 = var31.getLength();
                this.setResponseHeaders(param2, param4, v12);
                param2.setStatus(206);
                if (!param2.containsHeader(HttpHeader.DATE.getHeaderName())) {
                    param2.addDateHeader(HttpHeader.DATE.getHeaderName(), System.currentTimeMillis());
                }

                param2.setHeader(HttpHeader.CONTENT_RANGE.getHeaderName(), var31.formatRange(v6));
                param4.getPath().writeTo(v8, var31.getBegin(), v12);
                return true;
            }

            this.setResponseHeaders(param2, param4, -1L);
            String v11 = param4.getContentType();
            if (v11 == null) {
                LOG.debug2("Unknown mimetype for " + param1.getRequestURI(), new Object[0]);
            }

            MultiPartOutputStream v14 = new MultiPartOutputStream(v8);
            param2.setStatus(206);
            if (!param2.containsHeader(HttpHeader.DATE.getHeaderName())) {
                param2.addDateHeader(HttpHeader.DATE.getHeaderName(), System.currentTimeMillis());
            }

            String v15 = param1.getHeader(HttpHeader.REQUEST_RANGE.getHeaderName()) != null ? "multipart/x-byteranges; boundary=" : "multipart/byteranges; boundary=";
            param2.setContentType(v15 + v14.getBoundary());
            int v16 = 0;
            String[] v17 = new String[var30.size()];
            int v18 = 0;
            int v19 = 2;
            int v20 = 2;
            int v21 = v14.getBoundary().length();
            int v22 = 2;

            for (ByteRange2 v24 : var30) {
                v17[v18] = v24.formatRange(v6);
                if (v18 > 0) {
                    v16 += v19;
                }

                v16 += v20 + v21 + v19;
                if (v11 != null) {
                    v16 += HttpHeader.CONTENT_TYPE.getHeaderName().length() + v22 + v11.length() + v19;
                }

                v16 += HttpHeader.CONTENT_RANGE.getHeaderName().length() + v22 + v17[v18].length() + v19;
                v16 += v19;
                v16 = (int)((long)v16 + v24.getLength());
                ++v18;
            }

            v16 += 4 + v21 + v20 + v19;
            param2.setContentLength(v16);

            try (ByteRangeCopier var37 = ContentSourceFactory.asSource(param4)) {
                v18 = 0;
                for (ByteRange2 v25 : var30) {
                    v14.startPart(v11, new String[]{HttpHeader.CONTENT_RANGE + ": " + v17[v18]});
                    var37.writeRangeTo(v14, v25.getBegin(), v25.getLength());
                    ++v18;
                }
            }

            v14.close();
            return true;
        }

        if (param3) {
            param4.getPath().writeTo(v8, 0L, v6);
        } else if (v9) {
            this.setResponseHeaders(param2, param4, -1L);
            ByteBuffer v10 = param4.getMappedBuffer();
            if (v10 != null) {
                ByteBufferUtil.writeTo(v10, v8);
            } else {
                param4.getPath().writeTo(v8, 0L, v6);
            }
        } else {
            this.setResponseHeaders(param2, param4, -2L);
            if (param1.isAsyncSupported()) {
                AsyncContext v29 = param1.startAsync();
                v29.setTimeout(0L);
                ((HttpOutput)v8).sendIndirect(param4, new AsyncOperationListener(){

                    @Override
                    public void onComplete() {
                        v29.complete();
                        param4.release();
                    }

                    @Override
                    public void onFailure(Throwable param1) {
                        if (param1 instanceof IOException) {
                            LOG.debugThrowable(param1);
                        } else {
                            LOG.debug(param1);
                        }

                        v29.complete();
                        param4.release();
                    }

                    @Override
                    public BlockingAware.BlockingBehavior getExecutorMode() {
                        return BlockingAware.BlockingBehavior.NON_BLOCKING;
                    }

                    public String toString() {
                        return String.format("ResourceService@%x$CB", ResourceService.this.hashCode());
                    }
                });
                return false;
            }

            ((HttpOutput)v8).sendContent(param4);
        }

        return true;
    }

    public void setResponseHeaders(HttpServletResponse param1, Resource param2, long param3) {
        if (param1 instanceof HttpResponse2) {
            HttpResponse2 v5 = (HttpResponse2)param1;
            v5.setMetaDataHeaders(param2, param3, this.etags);
            MutableHttpFields v6 = v5.getHttpFields();
            if (this.acceptRanges && !v6.containsHeader(HttpHeader.ACCEPT_RANGES)) {
                v6.addDateField(ACCEPT_RANGES_HEADER);
            }
            if (this.cacheControl == null) return;
            if (v6.containsHeader(HttpHeader.CACHE_CONTROL)) return;
            v6.addDateField(this.cacheControl);
            return;
        }
        HttpResponse2.setResponseHeaders(param1, param2, param3, this.etags);
        if (this.acceptRanges && !param1.containsHeader(HttpHeader.ACCEPT_RANGES.getHeaderName())) {
            param1.setHeader(ACCEPT_RANGES_HEADER.getValue(), ACCEPT_RANGES_HEADER.getName());
        }
        if (this.cacheControl == null) return;
        if (param1.containsHeader(HttpHeader.CACHE_CONTROL.getHeaderName())) return;
        param1.setHeader(this.cacheControl.getValue(), this.cacheControl.getName());
    }

    public static interface PathNormalizer {
        public String getWelcomeFile(String var1);
    }

}
