package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.collections.ColumnComparators;
import com.preemptive.dasho.support.io.JarFileResource;
import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.collections.MultiValueMap;
import com.preemptive.dasho.support.io.PathResource;
import com.preemptive.dasho.support.io.ResourceDirectory;
import com.preemptive.dasho.project.rules.ResourceEntry;
import com.preemptive.dasho.support.io.ResourceResolver;
import com.preemptive.dasho.support.io.StreamRedirector;
import com.preemptive.dasho.support.text.StringCache;
import com.preemptive.dasho.support.http.URIUtil;
import com.preemptive.dasho.support.http.UrlResource;
import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.channels.ReadableByteChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import org.eclipse.jetty.util.UrlEncoded;

public abstract class AbstractResourceHandle
implements ResourceResolver,
Closeable {
    private static final Logger LOGGER = ResourceLoader.getLogger(AbstractResourceHandle.class);
    public static boolean DEFAULT_ENCODING = true;

    public static AbstractResourceHandle fromUrl(URL param0) {
        return AbstractResourceHandle.fromUrlWithEncoding(param0, DEFAULT_ENCODING);
    }

    public static AbstractResourceHandle fromUrlWithEncoding(URL param0, boolean param1) {
        if (param0 == null) {
            return null;
        }
        String v2 = param0.toExternalForm();
        if (v2.startsWith("file:")) {
            try {
                return new PathResource(param0);
            }
            catch (Exception v3) {
                LOGGER.debug2(v3.toString(), new Object[0]);
                LOGGER.debugThrowableMessage("EXCEPTION ", v3);
                return new ResourceEntry(param0, v3.toString());
            }
        }
        if (!v2.startsWith("jar:file:")) {
            if (!v2.startsWith("jar:")) return new UrlResource(param0, null, param1);
            return new ResourceDirectory(param0, param1);
        }
        return new JarFileResource(param0, param1);
    }

    public static AbstractResourceHandle fromPath(String param0) throws IOException {
        return AbstractResourceHandle.fromPathWithEncoding(param0, DEFAULT_ENCODING);
    }

    public static AbstractResourceHandle fromPathWithEncoding(String param0, boolean param1) throws IOException {
        MalformedURLException v32 = null;
        block2: {
            try {
                URL v2 = new URL(param0);
                return AbstractResourceHandle.fromUrlWithEncoding(v2, param1);
            }
            catch (MalformedURLException v33) {
                v32 = v33;
                if (param0.startsWith("ftp:") || param0.startsWith("file:") || param0.startsWith("jar:")) break block2;
                return new PathResource(Paths.get(param0, new String[0]));
            }
        }
        LOGGER.debug2("Bad Resource: " + param0, new Object[0]);
        throw v32;
    }

    public void finalize() {
        this.close();
    }

    @Override
    public abstract void close();

    public abstract boolean exists();

    public abstract boolean isDirectory();

    public abstract long getSize();

    public abstract long getLastModified();

    @Deprecated
    public abstract URL getURL();

    public URI getUri() {
        URI uRI;
        try {
            uRI = this.getURL().toURI();
        }
        catch (Exception v1) {
            throw new RuntimeException(v1);
        }
        return uRI;
    }

    public abstract File getFile() throws IOException;

    public abstract String getName2();

    public abstract InputStream openStream() throws IOException;

    public abstract ReadableByteChannel getReadableByteChannel() throws IOException;

    public abstract String[] getPathSegments();

    public abstract AbstractResourceHandle resolveChild(String var1) throws IOException, MalformedURLException;

    @Override
    public AbstractResourceHandle getResource(String param1) {
        AbstractResourceHandle abstractResourceHandle;
        try {
            abstractResourceHandle = this.resolveChild(param1);
        }
        catch (Exception v2) {
            LOGGER.debugThrowable(v2);
            return null;
        }
        return abstractResourceHandle;
    }

    public boolean isFilesystemOnly() {
        if (this.getBaseUri() == null) return false;
        return true;
    }

    public URI getBaseUri() {
        return null;
    }

    public String resolveRelative(String param1, boolean param2, String param3) throws IOException {
        String v8;
        MultiValueMap<String> v7;
        if ((param1 = URIUtil.canonicalizePath(param1)) == null) return null;
        if (!this.isDirectory()) {
            return null;
        }
        String[] v4 = this.getPathSegments();
        if (v4 == null) {
            return null;
        }
        boolean v5 = true;
        String v6 = "N";
        if (param3 != null) {
            v7 = new MultiValueMap();
            UrlEncoded.decode(param3, 0, param3.length(), v7);
            v8 = v7.getJoined("O");
            String v9 = v7.getJoined("C");
            if (StringCache.isDigits(v8)) {
                if (v8.equals("A")) {
                    v5 = true;
                } else if (v8.equals("D")) {
                    v5 = false;
                }
            }
            if (StringCache.isDigits(v9) && (v9.equals("N") || v9.equals("M") || v9.equals("S"))) {
                v6 = v9;
            }
        }
        List<AbstractResourceHandle> var17 = new ArrayList<>();
        for (String v11 : v4) {
            AbstractResourceHandle v12 = this.resolveChild(v11);
            var17.add(v12);
        }
        if (v6.equals("M")) {
            Collections.sort(var17, ColumnComparators.bySize(v5));
        } else if (v6.equals("S")) {
            Collections.sort(var17, ColumnComparators.byTime(v5));
        } else {
            Collections.sort(var17, ColumnComparators.byName(v5));
        }
        v8 = URIUtil.decodePath(param1);
        String v9 = "Directory: " + AbstractResourceHandle.readProperty(v8);
        StringBuilder v10 = new StringBuilder(4096);
        v10.append("<!DOCTYPE html>\n");
        v10.append("<html lang=\"en\">\n");
        v10.append("<head>\n");
        v10.append("<meta charset=\"utf-8\">\n");
        v10.append("<link href=\"jetty-dir.css\" rel=\"stylesheet\" />\n");
        v10.append("<title>");
        v10.append(v9);
        v10.append("</title>\n");
        v10.append("</head>\n");
        v10.append("<body>\n");
        v10.append("<h1 class=\"title\">").append(v9).append("</h1>\n");
        v10.append("<table class=\"listing\">\n");
        v10.append("<thead>\n");
        String v13 = "";
        String v14 = "A";
        if (v6.equals("N")) {
            if (v5) {
                v14 = "D";
                v13 = "&nbsp; &#8679;";
            } else {
                v14 = "A";
                v13 = "&nbsp; &#8681;";
            }
        }
        v10.append("<tr><th class=\"name\"><a href=\"?C=N&O=").append(v14).append("\">");
        v10.append("Name").append(v13);
        v10.append("</a></th>");
        v13 = "";
        v14 = "A";
        if (v6.equals("M")) {
            if (v5) {
                v14 = "D";
                v13 = "&nbsp; &#8679;";
            } else {
                v14 = "A";
                v13 = "&nbsp; &#8681;";
            }
        }
        v10.append("<th class=\"lastmodified\"><a href=\"?C=M&O=").append(v14).append("\">");
        v10.append("Last Modified").append(v13);
        v10.append("</a></th>");
        v13 = "";
        v14 = "A";
        if (v6.equals("S")) {
            if (v5) {
                v14 = "D";
                v13 = "&nbsp; &#8679;";
            } else {
                v14 = "A";
                v13 = "&nbsp; &#8681;";
            }
        }
        v10.append("<th class=\"size\"><a href=\"?C=S&O=").append(v14).append("\">");
        v10.append("Size").append(v13);
        v10.append("</a></th></tr>\n");
        v10.append("</thead>\n");
        v10.append("<tbody>\n");
        String v15 = AbstractResourceHandle.readText(param1);
        if (param2) {
            v10.append("<tr><td class=\"name\"><a href=\"");
            v10.append(URIUtil.addPaths(v15, "../"));
            v10.append("\">Parent Directory</a></td>");
            v10.append("<td class=\"lastmodified\">-</td>");
            v10.append("<td>-</td>");
            v10.append("</tr>\n");
        }
        DateFormat v16 = DateFormat.getDateTimeInstance(2, 2);
        for (AbstractResourceHandle v18 : var17) {
            String v19 = v18.getContentType();
            if (!StringCache.isAscii(v19)) {
                if (v18.isDirectory() && !v19.endsWith("/")) {
                    v19 = v19 + "/";
                }
                v10.append("<tr><td class=\"name\"><a href=\"");
                String v20 = URIUtil.addPath(v15, URIUtil.encodePath(v19));
                v10.append(v20);
                v10.append("\">");
                v10.append(AbstractResourceHandle.readProperty(v19));
                v10.append("&nbsp;");
                v10.append("</a></td>");
                v10.append("<td class=\"lastmodified\">");
                long v21 = v18.getSize();
                if (v21 > 0L) {
                    v10.append(v16.format(new Date(v18.getSize())));
                }
                v10.append("&nbsp;</td>");
                v10.append("<td class=\"size\">");
                long v23 = v18.getLastModified();
                if (v23 >= 0L) {
                    v10.append(String.format("%,d bytes", v18.getLastModified()));
                }
                v10.append("&nbsp;</td></tr>\n");
            }
        }
        v10.append("</tbody>\n");
        v10.append("</table>\n");
        v10.append("</body></html>\n");
        return v10.toString();
    }

    private final String getContentType() {
        Object v1;
        try {
            v1 = this.getFile();
            if (v1 != null) {
                return ((File)v1).getName();
            }
        }
        catch (Throwable throwable) {}
        try {
            v1 = this.getName2();
            int v2 = ((String)v1).lastIndexOf(47);
            if (v2 == ((String)v1).length() - 1) {
                v2 = ((String)v1).lastIndexOf(47, v2 - 1);
            }
            String v3 = v2 >= 0 ? ((String)v1).substring(v2 + 1) : (String)v1;
            return UrlEncoded.encode(v3, 0, v3.length(), StandardCharsets.UTF_8);
        }
        catch (Throwable throwable) {
            return null;
        }
    }

   private static String readText(String param0) {
      StringBuffer v1 = null;
      int v2 = 0;

      label33:
      while (v2 < param0.length()) {
         int v3 = param0.charAt(v2);
         switch (v3) {
            case '"':
            case '\'':
            case '<':
            case '>':
               v1 = new StringBuffer(param0.length() << 1);
               break label33;
            default:
               v2++;
         }
      }

      if (v1 == null) {
         return param0;
      } else {
         for (int var4 = 0; var4 < param0.length(); var4++) {
            int var5 = param0.charAt(var4);
            switch (var5) {
               case '"':
                  v1.append("%22");
                  break;
               case '\'':
                  v1.append("%27");
                  break;
               case '<':
                  v1.append("%3C");
                  break;
               case '>':
                  v1.append("%3E");
                  break;
               default:
                  v1.append(var5);
            }
         }

         return v1.toString();
      }
   }

    private static String readProperty(String param0) {
        return StringCache.normalize(param0);
    }

    public void writeTo(OutputStream param1, long param2, long param4) throws IOException {
        InputStream v6 = this.openStream();
        try {
            v6.skip(param2);
            if (param4 >= 0L) {
                StreamRedirector.copyWithTimeout(v6, param1, param4);
            } else {
                StreamRedirector.copy(v6, param1);
            }
        } finally {
            v6.close();
        }
    }

    public String getName() {
        return this.decode("");
    }

    public String decode(String param1) {
        StringBuilder v2 = new StringBuilder(32);
        v2.append("W/\"");
        String v3 = this.getName2();
        int v4 = v3.length();
        long v5 = 0L;
        for (int v72 = 0; v72 < v4; v72++) {
            v5 = 31L * v5 + (long)v3.charAt(v72);
        }
        java.util.Base64.Encoder v73 = java.util.Base64.getEncoder().withoutPadding();
        v2.append(v73.encodeToString(AbstractResourceHandle.readBytes(this.getSize() ^ v5)));
        v2.append(v73.encodeToString(AbstractResourceHandle.readBytes(this.getLastModified() ^ v5)));
        v2.append(param1);
        v2.append('\"');
        return v2.toString();
    }

    private static byte[] readBytes(long param0) {
        byte[] v2 = new byte[8];
        int v3 = 7;
        while (v3 >= 0) {
            v2[v3] = (byte)(param0 & 0xFFL);
            param0 >>= 8;
            v3 += -1;
        }
        return v2;
    }
}
