package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.CharsetConstants;
import com.preemptive.dasho.GrowableCharBuffer;
import com.preemptive.dasho.Http1FieldPreEncoder;
import com.preemptive.dasho.NameValuePair2;
import com.preemptive.dasho.NamedItemRegistry;
import com.preemptive.dasho.ResourceHandleStub;
import com.preemptive.dasho.ScanRuntimeException;
import java.io.Serializable;
import java.nio.charset.Charset;
import java.nio.charset.UnsupportedCharsetException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class MimeType
implements Serializable {
    private static final long serialVersionUID = -7768694718232371896L;
    public static final MimeType APPLICATION_ATOM_XML = MimeType.createWithCharset("application/atom+xml", CharsetConstants.ISO_8859_1);
    public static final MimeType APPLICATION_FORM_URLENCODED = MimeType.createWithCharset("application/x-www-form-urlencoded", CharsetConstants.ISO_8859_1);
    public static final MimeType APPLICATION_JSON = MimeType.createWithCharset("application/json", CharsetConstants.UTF_8);
    public static final MimeType APPLICATION_OCTET_STREAM = MimeType.createWithCharset("application/octet-stream", null);
    public static final MimeType APPLICATION_SOAP_XML = MimeType.createWithCharset("application/soap+xml", CharsetConstants.UTF_8);
    public static final MimeType APPLICATION_SVG_XML = MimeType.createWithCharset("application/svg+xml", CharsetConstants.ISO_8859_1);
    public static final MimeType APPLICATION_XHTML_XML = MimeType.createWithCharset("application/xhtml+xml", CharsetConstants.ISO_8859_1);
    public static final MimeType APPLICATION_XML = MimeType.createWithCharset("application/xml", CharsetConstants.ISO_8859_1);
    public static final MimeType IMAGE_BMP = MimeType.create("image/bmp");
    public static final MimeType IMAGE_GIF = MimeType.create("image/gif");
    public static final MimeType IMAGE_JPEG = MimeType.create("image/jpeg");
    public static final MimeType IMAGE_PNG = MimeType.create("image/png");
    public static final MimeType IMAGE_SVG_XML = MimeType.create("image/svg+xml");
    public static final MimeType IMAGE_TIFF = MimeType.create("image/tiff");
    public static final MimeType IMAGE_WEBP = MimeType.create("image/webp");
    public static final MimeType MULTIPART_FORM_DATA = MimeType.createWithCharset("multipart/form-data", CharsetConstants.ISO_8859_1);
    public static final MimeType TEXT_HTML = MimeType.createWithCharset("text/html", CharsetConstants.ISO_8859_1);
    public static final MimeType TEXT_PLAIN = MimeType.createWithCharset("text/plain", CharsetConstants.ISO_8859_1);
    public static final MimeType TEXT_XML = MimeType.createWithCharset("text/xml", CharsetConstants.ISO_8859_1);
    public static final MimeType WILDCARD = MimeType.createWithCharset("*/*", null);
    private static final Map<String, MimeType> BY_NAME;
    public static final MimeType TEXT_PLAIN_UTF8;
    public static final MimeType FORM_URLENCODED_UTF8;
    private final String value;
    private final Charset charset;
    private final NameValuePair2[] encodings;

    public MimeType(String param1, Charset param2) {
        this.value = param1;
        this.charset = param2;
        this.encodings = null;
    }

    public MimeType(String param1, Charset param2, NameValuePair2[] param3) {
        this.value = param1;
        this.charset = param2;
        this.encodings = param3;
    }

    public String getValue() {
        return this.value;
    }

    public Charset getCharset() {
        return this.charset;
    }

    public String toString() {
        GrowableCharBuffer v1 = new GrowableCharBuffer(64);
        v1.appendString(this.value);
        if (this.encodings != null) {
            v1.appendString("; ");
            Http1FieldPreEncoder.HTTP_1_1.encodeFields(v1, this.encodings, false);
            return v1.toString();
        }
        if (this.charset == null) return v1.toString();
        v1.appendString("; charset=");
        v1.appendString(this.charset.name());
        return v1.toString();
    }

    private static boolean isCharsetAssumed(String param0) {
        block2: {
            for (int v1 = 0; v1 < param0.length(); ++v1) {
                char v2 = param0.charAt(v1);
                if (v2 != '\"' && v2 != ',' && v2 != ';') {
                    continue;
                }
                break block2;
            }
            return true;
        }
        return false;
    }

    public static MimeType createWithCharset(String param0, Charset param1) {
        String v2 = ArgumentAssertions.checkNotBlank(param0, "MIME type").toLowerCase(Locale.ROOT);
        ArgumentAssertions.checkState(MimeType.isCharsetAssumed(v2), "MIME type may not contain reserved characters");
        return new MimeType(v2, param1);
    }

    public static MimeType create(String param0) {
        return MimeType.createWithCharset(param0, null);
    }

    private static MimeType createFromEncoding(NamedItemRegistry param0, boolean param1) {
        return MimeType.createWithEncodings(param0.getName(), param0.getItems(), param1);
    }

    /*
     * Exception decompiling
     */
   private static MimeType createWithEncodings(String param0, NameValuePair2[] param1, boolean param2) {
      Charset v3 = null;

      for (NameValuePair2 v6 : param1) {
         if (v6.getName().equalsIgnoreCase("charset")) {
            String v7 = v6.getValue();
            if (TextPredicates.isNumeric(v7)) {
               break;
            }

            try {
               v3 = Charset.forName(v7);
               break;
            } catch (UnsupportedCharsetException var9) {
               if (!param2) {
                  break;
               }

               throw var9;
            }
         }
      }

      return new MimeType(param0, v3, param1 != null && param1.length > 0 ? param1 : null);
   }

    public static MimeType withCharset(ResourceHandleStub param0) throws ScanRuntimeException, UnsupportedCharsetException {
        NamedItemRegistry[] v2;
        if (param0 == null) {
            return null;
        }
        AttributeValue v1 = param0.getContentType();
        if (v1 != null && (v2 = v1.getElements()).length > 0) {
            return MimeType.createFromEncoding(v2[0], true);
        }
        return null;
    }

    public static MimeType fromName(String param0) {
        if (param0 == null) {
            return null;
        }
        return BY_NAME.get(param0);
    }

    static {
        MimeType[] v0 = new MimeType[]{APPLICATION_ATOM_XML, APPLICATION_FORM_URLENCODED, APPLICATION_JSON, APPLICATION_SVG_XML, APPLICATION_XHTML_XML, APPLICATION_XML, IMAGE_BMP, IMAGE_GIF, IMAGE_JPEG, IMAGE_PNG, IMAGE_SVG_XML, IMAGE_TIFF, IMAGE_WEBP, MULTIPART_FORM_DATA, TEXT_HTML, TEXT_PLAIN, TEXT_XML};
        HashMap<String, MimeType> v1 = new HashMap<String, MimeType>();
        int v2 = 0;
        while (true) {
            if (v2 >= 17) {
                BY_NAME = Collections.unmodifiableMap(v1);
                TEXT_PLAIN_UTF8 = TEXT_PLAIN;
                FORM_URLENCODED_UTF8 = APPLICATION_OCTET_STREAM;
                break;
            }
            MimeType v3 = v0[v2];
            v1.put(v3.getValue(), v3);
            ++v2;
        }
    }
}

