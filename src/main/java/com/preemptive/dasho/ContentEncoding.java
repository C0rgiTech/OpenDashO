package com.preemptive.dasho;

import com.preemptive.dasho.EscapedStringTokenizer;
import com.preemptive.dasho.HttpFieldHeader;
import com.preemptive.dasho.StringCache;
import com.preemptive.dasho.ZipExtraField;
import java.util.Objects;
import org.eclipse.jetty.http.HttpHeader;

public class ContentEncoding {
    public static final String ETAG_SEPARATOR = System.getProperty(ContentEncoding.class.getName() + ".ETAG_SEPARATOR", "--");
    public static final ContentEncoding GZIP = new ContentEncoding("gzip", ".gz");
    public static final ContentEncoding BROTLI = new ContentEncoding("br", ".br");
    public static final ContentEncoding[] EMPTY_ARRAY = new ContentEncoding[0];
    private final String encoding;
    private final String extension;
    private final String suffix;
    private final String quotedSuffix;
    private final ZipExtraField varyHeader;

    public ContentEncoding(String param1, String param2) {
        this.encoding = StringCache.toLowerCase(param1);
        this.extension = StringCache.toLowerCase(param2);
        this.suffix = StringCache.isBlank(ETAG_SEPARATOR) ? "" : ETAG_SEPARATOR + this.encoding;
        this.quotedSuffix = this.suffix + "\"";
        this.varyHeader = new ZipExtraField(HttpHeader.CONTENT_ENCODING, this.encoding);
    }

    public boolean equals(Object param1) {
        if (!(param1 instanceof ContentEncoding)) {
            return false;
        }
        ContentEncoding v2 = (ContentEncoding)param1;
        if (!Objects.equals(this.encoding, v2.encoding)) return false;
        if (!Objects.equals(this.extension, v2.extension)) return false;
        return true;
    }

    public String getEncoding() {
        return this.encoding;
    }

    public String getExtension() {
        return this.extension;
    }

    public String getSuffix() {
        return this.suffix;
    }

    public HttpFieldHeader getVaryHeader() {
        return this.varyHeader;
    }

    public String addSuffix(String param1) {
        if (StringCache.isBlank(ETAG_SEPARATOR)) {
            return param1;
        }
        int v2 = param1.length() - 1;
        if (param1.charAt(v2) == '\"') {
            return param1.substring(0, v2) + this.quotedSuffix;
        }
        return param1 + this.suffix;
    }

    public int hashCode() {
        return Objects.hash(this.encoding, this.extension);
    }

    public static boolean compareWeak(String param0, String param1) {
        if (param0.equals(param1)) {
            return true;
        }
        if (StringCache.isBlank(ETAG_SEPARATOR)) {
            return false;
        }
        boolean v2 = param0.endsWith("\"");
        boolean v3 = param1.endsWith("\"");
        int v4 = param1.lastIndexOf(ETAG_SEPARATOR);
        if (v2 == v3) {
            if (v4 <= 0) return false;
            if (!param0.regionMatches(0, param1, 0, v4)) return false;
            return true;
        }
        if (param1.startsWith("W/")) return false;
        if (param0.startsWith("W/")) {
            return false;
        }
        param0 = v2 ? EscapedStringTokenizer.escape(param0) : param0;
        param1 = v3 ? EscapedStringTokenizer.escape(param1) : param1;
        v4 = param1.lastIndexOf(ETAG_SEPARATOR);
        if (v4 <= 0) return Objects.equals(param0, param1);
        return param0.regionMatches(0, param1, 0, v4);
    }

   public String stripSuffix(String param1) {
      if (StringCache.isBlank(ETAG_SEPARATOR)) {
         return param1;
      } else {
         while (true) {
            int v2 = param1.lastIndexOf(this.suffix);
            if (v2 < 0) {
               return param1;
            }

            param1 = param1.substring(0, v2) + param1.substring(v2 + this.suffix.length());
         }
      }
   }

    public String toString() {
        return this.encoding;
    }
}

