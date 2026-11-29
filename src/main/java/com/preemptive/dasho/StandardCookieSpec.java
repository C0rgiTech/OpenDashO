package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.BasicHeader2;
import com.preemptive.dasho.BoundsCounter;
import com.preemptive.dasho.CookieAttributeHandler;
import com.preemptive.dasho.CookieAttributeHandler3;
import com.preemptive.dasho.CookieNameComparator;
import com.preemptive.dasho.CookieSpec2;
import com.preemptive.dasho.DateRangeEntry;
import com.preemptive.dasho.FormattedHeader;
import com.preemptive.dasho.GrowableCharBuffer;
import com.preemptive.dasho.HeaderValueParser;
import com.preemptive.dasho.HttpCookie;
import com.preemptive.dasho.HttpEndpoint2;
import com.preemptive.dasho.MalformedCookieException;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class StandardCookieSpec
implements CookieSpec2 {
    private static final BitSet TERMINATORS = HeaderValueParser.toBitSet(61, 59);
    private static final BitSet VALUE_TERMINATORS = HeaderValueParser.toBitSet(59);
    private static final BitSet SPECIAL_CHARS = HeaderValueParser.toBitSet(32, 34, 44, 59, 92);
    private final CookieAttributeHandler[] attributeHandlers;
    private final Map<String, CookieAttributeHandler> handlersByAttribute;
    private final HeaderValueParser tokenizer;

    public StandardCookieSpec(CookieAttributeHandler3 ... param1) {
        this.attributeHandlers = (CookieAttributeHandler[])param1.clone();
        this.handlersByAttribute = new ConcurrentHashMap<String, CookieAttributeHandler>(param1.length);
        int v2 = param1.length;
        int v3 = 0;
        while (true) {
            if (v3 >= v2) {
                this.tokenizer = HeaderValueParser.INSTANCE;
                return;
            }
            CookieAttributeHandler3 v4 = param1[v3];
            this.handlersByAttribute.put(v4.getAttributeName().toLowerCase(Locale.ROOT), v4);
            ++v3;
        }
    }

    public static String getEffectiveDomain(HttpEndpoint2 param0) {
        String v1 = param0.getPath();
        int v2 = v1.lastIndexOf(47);
        if (v2 < 0) return v1;
        if (v2 != 0) return v1.substring(0, v2);
        v2 = 1;
        return v1.substring(0, v2);
    }

    public static String getPath(HttpEndpoint2 param0) {
        return param0.getHost();
    }

    @Override
    public final List<HttpCookie> parse(AttributeValue param1, HttpEndpoint2 param2) throws MalformedCookieException {
        Object v11;
        Object v10;
        String v5;
        BoundsCounter v4;
        GrowableCharBuffer v3;
        ArgumentAssertions.checkNotNull(param1, "Header");
        ArgumentAssertions.checkNotNull(param2, "Cookie origin");
        if (!param1.getName().equalsIgnoreCase("Set-Cookie")) {
            throw new MalformedCookieException("Unrecognized cookie header: '" + param1.toString() + "'");
        }
        if (param1 instanceof FormattedHeader) {
            v3 = ((FormattedHeader)param1).getBuffer();
            v4 = new BoundsCounter(((FormattedHeader)param1).getValuePos(), v3.length());
        } else {
            v5 = param1.getValue();
            if (v5 == null) {
                throw new MalformedCookieException("Header value is null");
            }
            v3 = new GrowableCharBuffer(v5.length());
            v3.appendString(v5);
            v4 = new BoundsCounter(0, v3.length());
        }
        if ((v5 = this.tokenizer.parseValue(v3, v4, TERMINATORS)).isEmpty()) {
            return Collections.emptyList();
        }
        if (v4.hasNext()) {
            return Collections.emptyList();
        }
        char v6 = v3.charAt(v4.getLowerBound());
        v4.setCurrent(v4.getLowerBound() + 1);
        if (v6 != '=') {
            throw new MalformedCookieException("Cookie value is invalid: '" + param1.toString() + "'");
        }
        String v7 = this.tokenizer.parseQuotedValue(v3, v4, VALUE_TERMINATORS);
        if (!v4.hasNext()) {
            v4.setCurrent(v4.getLowerBound() + 1);
        }
        DateRangeEntry v8 = new DateRangeEntry(v5, v7);
        v8.setPath(StandardCookieSpec.getEffectiveDomain(param2));
        v8.setDomain(StandardCookieSpec.getPath(param2));
        v8.setEndDate(new Date());
        Map<String, String> v9 = new LinkedHashMap<String, String>();
        while (!v4.hasNext()) {
            v10 = this.tokenizer.parseValue(v3, v4, TERMINATORS).toLowerCase(Locale.ROOT);
            v11 = null;
            if (!v4.hasNext()) {
                char v12 = v3.charAt(v4.getLowerBound());
                v4.setCurrent(v4.getLowerBound() + 1);
                if (v12 == '=') {
                    v11 = this.tokenizer.parseValue(v3, v4, VALUE_TERMINATORS);
                    if (!v4.hasNext()) {
                        v4.setCurrent(v4.getLowerBound() + 1);
                    }
                }
            }
            v8.setLabelAndDescription((String)v10, (String)v11);
            v9.put((String)v10, (String)v11);
        }
        if (v9.containsKey("max-age")) {
            v9.remove("expires");
        }
        for (Map.Entry<String, String> v12e : v9.entrySet()) {
            String v12 = v12e.getKey();
            String v13 = v12e.getValue();
            CookieAttributeHandler v14 = this.handlersByAttribute.get(v12);
            if (v14 == null) continue;
            v14.parse(v8, v13);
        }
        return Collections.singletonList(v8);
    }

    @Override
    public final void validate(HttpCookie param1, HttpEndpoint2 param2) throws MalformedCookieException {
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        ArgumentAssertions.checkNotNull(param2, "Cookie origin");
        for (CookieAttributeHandler v6 : this.attributeHandlers) {
            v6.validate(param1, param2);
        }
    }

    @Override
    public final boolean matchCookie(HttpCookie param1, HttpEndpoint2 param2) {
        CookieAttributeHandler v6;
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        ArgumentAssertions.checkNotNull(param2, "Cookie origin");
        CookieAttributeHandler[] v3 = this.attributeHandlers;
        int v4 = v3.length;
        int v5 = 0;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v5;
            }
            if (v5 < v4) continue;
            return true;
        } while ((v6 = v3[v5]).match(param1, param2));
        return false;
    }

    @Override
   public List<AttributeValue> formatCookies(List<HttpCookie> param1) {
      ArgumentAssertions.checkCollectionNotEmpty(param1, "List of cookies");
      List<HttpCookie> v2;
      if (param1.size() > 1) {
         v2 = new ArrayList(param1);
         Collections.sort(v2, CookieNameComparator.INSTANCE);
      } else {
         v2 = param1;
      }

      var v3 = new GrowableCharBuffer(20 * v2.size());
      v3.appendString("Cookie");
      v3.appendString(": ");

      for (int v4 = 0; v4 < v2.size(); v4++) {
         var v5 = (HttpCookie)v2.get(v4);
         if (v4 > 0) {
            v3.appendChar(';');
            v3.appendChar(' ');
         }

         v3.appendString(v5.getLabel());
         var v6 = v5.getValue();
         if (v6 != null) {
            v3.appendChar('=');
            if (!this.isQuoteRequired(v6)) {
               v3.appendString(v6);
            } else {
               v3.appendChar('"');

               for (int v7 = 0; v7 < v6.length(); v7++) {
                  char v8 = v6.charAt(v7);
                  if (v8 == '"' || v8 == '\\') {
                     v3.appendChar('\\');
                  }

                  v3.appendChar(v8);
               }

               v3.appendChar('"');
            }
         }
      }

      List var9 = new ArrayList(1);
      var9.add(new BasicHeader2(v3));
      return var9;
   }

    public final boolean isQuoteRequired(CharSequence param1) {
        return this.containsAny(param1, SPECIAL_CHARS);
    }

    public final boolean containsAny(CharSequence param1, BitSet param2) {
        char v4;
        int v3 = 0;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v3;
            }
            if (v3 < param1.length()) continue;
            return false;
        } while (!param2.get(v4 = param1.charAt(v3)));
        return true;
    }

    @Override
    public final int getVersion() {
        return 0;
    }

    @Override
    public final AttributeValue getVersionHeader() {
        return null;
    }
}

