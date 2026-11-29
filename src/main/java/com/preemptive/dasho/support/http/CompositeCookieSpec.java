package com.preemptive.dasho.support.http;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.logging.BoundsCounter;
import com.preemptive.dasho.support.collections.DefaultHeaderValueParser;
import com.preemptive.dasho.support.io.GrowableCharBuffer;
import com.preemptive.dasho.support.logging.MalformedCookieException;
import java.util.Iterator;
import java.util.List;

public class CompositeCookieSpec
implements CookieSpec2 {
    private final TransferEncodingSupport rfc2109Spec;
    private final CookieSpec3 rfc6265Spec;
    private final NetscapeDraftSpec netscapeDraftSpec;

    public CompositeCookieSpec(TransferEncodingSupport param1, CookieSpec3 param2, NetscapeDraftSpec param3) {
        this.rfc2109Spec = param1;
        this.rfc6265Spec = param2;
        this.netscapeDraftSpec = param3;
    }

    public CompositeCookieSpec(String[] param1, boolean param2) {
        String[] stringArray;
        this.rfc2109Spec = new TransferEncodingSupport(param2, new CookieVersionAttributeHandler(), new PathAttributeHandler(), new CookieSpecVersionHandler(), new CookiePortsAttributeHandler(), new MaxAgeCookieAttributeHandler(), new EndpointRuleMatcher(), new CommentPropertyEditor(), new CommentUrlAttributeHandler(), new DiscardAttributeHandler());
        this.rfc6265Spec = new CookieSpec3(param2, new VersionAttributeHandler(), new PathAttributeHandler(), new DomainAttributeHandler(), new MaxAgeCookieAttributeHandler(), new EndpointRuleMatcher(), new CommentPropertyEditor());
        CookieAttributeHandler3[] cookieAttributeHandler3Array = new CookieAttributeHandler3[5];
        cookieAttributeHandler3Array[0] = new CookieAttributeHandler2();
        cookieAttributeHandler3Array[1] = new PathAttributeHandler();
        cookieAttributeHandler3Array[2] = new EndpointRuleMatcher();
        cookieAttributeHandler3Array[3] = new CommentPropertyEditor();
        if (param1 != null) {
            stringArray = (String[])param1.clone();
        } else {
            String[] stringArray2 = new String[1];
            stringArray = stringArray2;
            stringArray2[0] = "EEE, dd-MMM-yy HH:mm:ss z";
        }
        cookieAttributeHandler3Array[4] = new CookieExpiresHandler(stringArray);
        this.netscapeDraftSpec = new NetscapeDraftSpec(cookieAttributeHandler3Array);
    }

    public CompositeCookieSpec() {
        this(null, false);
    }

    @Override
   public List<HttpCookie> parse(AttributeValue param1, HttpEndpoint2 param2) throws MalformedCookieException {
      ArgumentAssertions.checkNotNull(param1, "Header");
      ArgumentAssertions.checkNotNull(param2, "Cookie origin");
      var v3 = param1.getElements();
      boolean v4 = false;
      boolean v5 = false;

      for (NamedItemRegistry v9 : v3) {
         if (v9.findRule("version") != null) {
            v4 = true;
         }

         if (v9.findRule("expires") != null) {
            v5 = true;
         }
      }

      if (!v5 && v4) {
         return "Set-Cookie2".equals(param1.getName()) ? this.rfc2109Spec.parseCookies(v3, param2) : this.rfc6265Spec.parseCookies(v3, param2);
      } else {
         var v6 = DefaultHeaderValueParser.elementParser;
         GrowableCharBuffer var11;
         BoundsCounter var12;
         if (param1 instanceof FormattedHeader) {
            var11 = ((FormattedHeader)param1).getBuffer();
            var12 = new BoundsCounter(((FormattedHeader)param1).getValuePos(), var11.length());
         } else {
            var var13 = param1.getValue();
            if (var13 == null) {
               throw new MalformedCookieException("Header value is null");
            }

            var11 = new GrowableCharBuffer(var13.length());
            var11.appendString(var13);
            var12 = new BoundsCounter(0, var11.length());
         }

         v3 = new NamedItemRegistry[]{v6.parseHeader(var11, var12)};
         return this.netscapeDraftSpec.parseCookies(v3, param2);
      }
   }

    @Override
    public void validate(HttpCookie param1, HttpEndpoint2 param2) throws MalformedCookieException {
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        ArgumentAssertions.checkNotNull(param2, "Cookie origin");
        if (param1.getOptionCount() > 0) {
            if (param1 instanceof SettableCookie) {
                this.rfc2109Spec.validate(param1, param2);
                return;
            }
            this.rfc6265Spec.validate(param1, param2);
            return;
        }
        this.netscapeDraftSpec.validate(param1, param2);
    }

    @Override
    public boolean matchCookie(HttpCookie param1, HttpEndpoint2 param2) {
        boolean bl;
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        ArgumentAssertions.checkNotNull(param2, "Cookie origin");
        if (param1.getOptionCount() <= 0) return this.netscapeDraftSpec.matchCookie(param1, param2);
        if (param1 instanceof SettableCookie) {
            bl = this.rfc2109Spec.matchCookie(param1, param2);
            return bl;
        }
        bl = this.rfc6265Spec.matchCookie(param1, param2);
        return bl;
    }

    @Override
    public List<AttributeValue> formatCookies(List<HttpCookie> param1) {
        List<AttributeValue> list;
        ArgumentAssertions.checkNotNull(param1, "List of cookies");
        int v2 = Integer.MAX_VALUE;
        boolean v3 = true;
        Iterator<HttpCookie> v4 = param1.iterator();
        while (v4.hasNext()) {
            HttpCookie v5 = v4.next();
            if (v5 instanceof SettableCookie) {
                continue;
            }
            v3 = false;
            if (v5.getOptionCount() < v2) {
                v2 = v5.getOptionCount();
            }
        }
        if (v2 <= 0) return this.netscapeDraftSpec.formatCookies(param1);
        if (!v3) {
            list = this.rfc6265Spec.formatCookies(param1);
            return list;
        }
        list = this.rfc2109Spec.formatCookies(param1);
        return list;
    }

    @Override
    public int getVersion() {
        return this.rfc2109Spec.getVersion();
    }

    @Override
    public AttributeValue getVersionHeader() {
        return null;
    }

    public String toString() {
        return "default";
    }
}
