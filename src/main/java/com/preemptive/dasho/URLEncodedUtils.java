package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.BoundsCounter;
import com.preemptive.dasho.CharsetConstants;
import com.preemptive.dasho.CharsetWhitespaceUtil;
import com.preemptive.dasho.GrowableCharBuffer;
import com.preemptive.dasho.HeaderValueParser;
import com.preemptive.dasho.MimeType;
import com.preemptive.dasho.NameValuePair2;
import com.preemptive.dasho.NameValuePair3;
import com.preemptive.dasho.ResourceHandleStub;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class URLEncodedUtils {
    private static final BitSet PATH_SEPARATOR;
    private static final BitSet UNRESERVED;
    private static final BitSet PUNCT;
    private static final BitSet USERINFO;
    private static final BitSet PATHSEGMENT;
    private static final BitSet URIC;
    private static final BitSet RESERVED;
    private static final BitSet FORM_URLENCODED;
    private static final BitSet PATHSAFE;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static List<NameValuePair2> parseEntity(ResourceHandleStub param0) throws IOException {
        int v9;
        int n;
        Charset v4;
        ArgumentAssertions.checkNotNull(param0, "HTTP entity");
        MimeType v1 = MimeType.withCharset(param0);
        if (v1 == null) return URLEncodedUtils.emptyList();
        if (!v1.getValue().equalsIgnoreCase("application/x-www-form-urlencoded")) {
            return URLEncodedUtils.emptyList();
        }
        long v2 = param0.getContentLength();
        ArgumentAssertions.checkState(v2 <= Integer.MAX_VALUE, "HTTP entity is too large");
        Charset charset = v4 = v1.getCharset() != null ? v1.getCharset() : CharsetWhitespaceUtil.UTF_8;
        InputStream v5 = param0.getContent();
        if (v5 == null) {
            return URLEncodedUtils.emptyList();
        }
        try {
            n = v2 > 0L ? (int)v2 : 1024;
        } catch (Throwable v10) {
            try {
                v5.close();
            } catch (Throwable v11) {
                v10.addSuppressed(v11);
            }
            throw v10;
        }
        GrowableCharBuffer v6 = new GrowableCharBuffer(n);
        InputStreamReader v7 = new InputStreamReader(v5, v4);
        char[] v8 = new char[1024];
        while ((v9 = v7.read(v8)) != -1) {
            v6.appendChars(v8, 0, v9);
        }
        v5.close();
        if (v6.isEmpty()) {
            return URLEncodedUtils.emptyList();
        }
        return URLEncodedUtils.parseParams(v6, v4, '&');
    }

    public static List<NameValuePair2> parse(String param0, Charset param1) {
        if (param0 == null) {
            return URLEncodedUtils.emptyList();
        }
        GrowableCharBuffer v2 = new GrowableCharBuffer(param0.length());
        v2.appendString(param0);
        return URLEncodedUtils.parseParams(v2, param1, '&', ';');
    }

    public static List<NameValuePair2> parseParams(GrowableCharBuffer param0, Charset param1, char ... param2) {
        ArgumentAssertions.checkNotNull(param0, "Char array buffer");
        HeaderValueParser v3 = HeaderValueParser.INSTANCE;
        BitSet v4 = new BitSet();
        for (char v8 : param2) {
            v4.set(v8);
        }
        BoundsCounter v5 = new BoundsCounter(0, param0.length());
        ArrayList<NameValuePair2> v6 = new ArrayList<NameValuePair2>();
        boolean bl = true;
        while (true) {
            String v8 = null;
            String v7 = null;
            if (!bl || (bl = false) || !true) {
                if (!v7.isEmpty()) {
                    v6.add(new NameValuePair3(URLEncodedUtils.decodeFormValue(v7, param1), URLEncodedUtils.decodeFormValue(v8, param1)));
                }
            }
            if (v5.hasNext()) {
                return v6;
            }
            v4.set(61);
            v7 = v3.parseValue(param0, v5, v4);
            v8 = null;
            if (v5.hasNext()) continue;
            char v9 = param0.charAt(v5.getLowerBound());
            v5.setCurrent(v5.getLowerBound() + 1);
            if (v9 != '=') continue;
            v4.clear(61);
            v8 = v3.parseValue(param0, v5, v4);
            if (v5.hasNext()) continue;
            v5.setCurrent(v5.getLowerBound() + 1);
        }
    }

   public static List<String> split(CharSequence param0, BitSet param1) {
      var v2 = new BoundsCounter(0, param0.length());
      if (v2.hasNext()) {
         return Collections.emptyList();
      } else {
         if (param1.get(param0.charAt(v2.getLowerBound()))) {
            v2.setCurrent(v2.getLowerBound() + 1);
         }

         var v3 = new ArrayList();

         StringBuilder v4;
         for (v4 = new StringBuilder(); !v2.hasNext(); v2.setCurrent(v2.getLowerBound() + 1)) {
            int v5 = param0.charAt(v2.getLowerBound());
            if (param1.get(v5)) {
               v3.add(v4.toString());
               v4.setLength(0);
            } else {
               v4.append(v5);
            }
         }

         v3.add(v4.toString());
         return v3;
      }
   }

    public static List<String> splitPathSegments(CharSequence param0) {
        return URLEncodedUtils.split(param0, PATH_SEPARATOR);
    }

   public static List<String> parsePathSegments(CharSequence param0, Charset param1) {
      ArgumentAssertions.checkNotNull(param0, "Char sequence");
      var v2 = splitPathSegments(param0);

      for (int v3 = 0; v3 < v2.size(); v3++) {
         v2.set(v3, urlDecode((String)v2.get(v3), param1 != null ? param1 : CharsetConstants.UTF_8, false));
      }

      return v2;
   }

    public static String formatSegments(Iterable<String> param0, Charset param1) {
        ArgumentAssertions.checkNotNull(param0, "Segments");
        StringBuilder v2 = new StringBuilder();
        Iterator<String> v3 = param0.iterator();
        while (v3.hasNext()) {
            String v4 = v3.next();
            v2.append('/').append(URLEncodedUtils.urlEncode(v4, param1, PATHSEGMENT, false));
        }
        return v2.toString();
    }

    public static String format(Iterable<? extends NameValuePair2> param0, Charset param1) {
        return URLEncodedUtils.formatWithSeparator(param0, '&', param1);
    }

    public static String formatWithSeparator(Iterable<? extends NameValuePair2> param0, char param1, Charset param2) {
        ArgumentAssertions.checkNotNull(param0, "Parameters");
        StringBuilder v3 = new StringBuilder();
        Iterator<? extends NameValuePair2> v4 = param0.iterator();
        boolean bl = true;
        while (true) {
            String v7 = null;
            String v6 = null;
            if (!bl || (bl = false) || !true) {
                v3.append(v6);
                if (v7 != null) {
                    v3.append("=");
                    v3.append(v7);
                }
            }
            if (!v4.hasNext()) {
                return v3.toString();
            }
            NameValuePair2 v5 = v4.next();
            v6 = URLEncodedUtils.encodeFormValue(v5.getName(), param2);
            v7 = URLEncodedUtils.encodeFormValue(v5.getValue(), param2);
            if (v3.length() <= 0) continue;
            v3.append(param1);
        }
    }

    private static List<NameValuePair2> emptyList() {
        return new ArrayList<NameValuePair2>(0);
    }

    private static String urlEncode(String param0, Charset param1, BitSet param2, boolean param3) {
        if (param0 == null) {
            return null;
        }
        StringBuilder v4 = new StringBuilder();
        ByteBuffer v5 = param1.encode(param0);
        while (v5.hasRemaining()) {
            int v6 = v5.get() & 0xFF;
            if (param2.get(v6)) {
                v4.append((char)v6);
                continue;
            }
            if (param3 && v6 == 32) {
                v4.append('+');
                continue;
            }
            v4.append("%");
            char v7 = Character.toUpperCase(Character.forDigit(v6 >> 4 & 0xF, 16));
            char v8 = Character.toUpperCase(Character.forDigit(v6 & 0xF, 16));
            v4.append(v7);
            v4.append(v8);
        }
        return v4.toString();
    }

    private static String urlDecode(String param0, Charset param1, boolean param2) {
        if (param0 == null) {
            return null;
        }
        ByteBuffer v3 = ByteBuffer.allocate(param0.length());
        CharBuffer v4 = CharBuffer.wrap(param0);
        boolean bl = true;
            char v7 = (char)0;
            char v6 = (char)0;
            if (!bl || (bl = false) || !true) {
                v3.put((byte)37);
                v3.put((byte)v6);
                v3.put((byte)v7);
            }
            while (true) {
                if (!v4.hasRemaining()) {
                    v3.flip();
                    return param1.decode(v3).toString();
                }
                char v5 = v4.get();
                if (v5 == '%' && v4.remaining() >= 2) {
                    v6 = v4.get();
                    v7 = v4.get();
                    int v8 = Character.digit(v6, 16);
                    int v9 = Character.digit(v7, 16);
                    if (v8 == -1 || v9 == -1) continue;
                    v3.put((byte)((v8 << 4) + v9));
                    continue;
                }
                if (param2 && v5 == '+') {
                    v3.put((byte)32);
                    continue;
                }
                v3.put((byte)v5);
            }
    }

    private static String decodeFormValue(String param0, Charset param1) {
        Charset charset;
        if (param0 == null) {
            return null;
        }
        if (param1 != null) {
            charset = param1;
            return URLEncodedUtils.urlDecode(param0, charset, true);
        }
        charset = CharsetConstants.UTF_8;
        return URLEncodedUtils.urlDecode(param0, charset, true);
    }

    private static String encodeFormValue(String param0, Charset param1) {
        Charset charset;
        if (param0 == null) {
            return null;
        }
        if (param1 != null) {
            charset = param1;
            return URLEncodedUtils.urlEncode(param0, charset, FORM_URLENCODED, true);
        }
        charset = CharsetConstants.UTF_8;
        return URLEncodedUtils.urlEncode(param0, charset, FORM_URLENCODED, true);
    }

    public static String encUserInfo(String param0, Charset param1) {
        return URLEncodedUtils.urlEncode(param0, param1, USERINFO, false);
    }

    public static String encUric(String param0, Charset param1) {
        return URLEncodedUtils.urlEncode(param0, param1, URIC, false);
    }

    static {
        int v0;
        PATH_SEPARATOR = new BitSet(256);
        PATH_SEPARATOR.set(47);
        UNRESERVED = new BitSet(256);
        PUNCT = new BitSet(256);
        USERINFO = new BitSet(256);
        PATHSEGMENT = new BitSet(256);
        URIC = new BitSet(256);
        RESERVED = new BitSet(256);
        FORM_URLENCODED = new BitSet(256);
        PATHSAFE = new BitSet(256);
        for (v0 = 97; v0 <= 122; ++v0) {
            UNRESERVED.set(v0);
        }
        for (v0 = 65; v0 <= 90; ++v0) {
            UNRESERVED.set(v0);
        }
        v0 = 48;
        while (true) {
            if (v0 > 57) {
                UNRESERVED.set(95);
                UNRESERVED.set(45);
                UNRESERVED.set(46);
                UNRESERVED.set(42);
                FORM_URLENCODED.or(UNRESERVED);
                UNRESERVED.set(33);
                UNRESERVED.set(126);
                UNRESERVED.set(39);
                UNRESERVED.set(40);
                UNRESERVED.set(41);
                PUNCT.set(44);
                PUNCT.set(59);
                PUNCT.set(58);
                PUNCT.set(36);
                PUNCT.set(38);
                PUNCT.set(43);
                PUNCT.set(61);
                USERINFO.or(UNRESERVED);
                USERINFO.or(PUNCT);
                PATHSEGMENT.or(UNRESERVED);
                PATHSEGMENT.set(59);
                PATHSEGMENT.set(58);
                PATHSEGMENT.set(64);
                PATHSEGMENT.set(38);
                PATHSEGMENT.set(61);
                PATHSEGMENT.set(43);
                PATHSEGMENT.set(36);
                PATHSEGMENT.set(44);
                PATHSAFE.or(PATHSEGMENT);
                PATHSAFE.set(47);
                RESERVED.set(59);
                RESERVED.set(47);
                RESERVED.set(63);
                RESERVED.set(58);
                RESERVED.set(64);
                RESERVED.set(38);
                RESERVED.set(61);
                RESERVED.set(43);
                RESERVED.set(36);
                RESERVED.set(44);
                RESERVED.set(91);
                RESERVED.set(93);
                URIC.or(RESERVED);
                URIC.or(UNRESERVED);
                break;
            }
            UNRESERVED.set(v0);
            ++v0;
        }
    }
}

