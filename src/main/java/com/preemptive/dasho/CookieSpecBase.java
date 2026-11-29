package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.CookieAttributeHandler;
import com.preemptive.dasho.CookieAttributeHandler3;
import com.preemptive.dasho.DateRangeEntry;
import com.preemptive.dasho.HttpCookie;
import com.preemptive.dasho.HttpEndpoint2;
import com.preemptive.dasho.MalformedCookieException;
import com.preemptive.dasho.NamedItemRegistry;
import com.preemptive.dasho.NamedOptionMap;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

public abstract class CookieSpecBase
extends NamedOptionMap {
    public CookieSpecBase() {
    }

    public CookieSpecBase(CookieAttributeHandler3 ... param1) {
        super(param1);
    }

    public static String getDomainAttribute(HttpEndpoint2 param0) {
        String v1 = param0.getPath();
        int v2 = v1.lastIndexOf(47);
        if (v2 < 0) return v1;
        if (v2 != 0) return v1.substring(0, v2);
        v2 = 1;
        return v1.substring(0, v2);
    }

    public static String getPathAttribute(HttpEndpoint2 param0) {
        return param0.getHost();
    }

   public List<HttpCookie> parseCookies(NamedItemRegistry[] param1, HttpEndpoint2 param2) throws MalformedCookieException {
      List<HttpCookie> v3 = new ArrayList<HttpCookie>(param1.length);

      for (NamedItemRegistry v6 : param1) {
         String v7 = v6.getName();
         String v8 = v6.getDescription();
         if (v7 != null && !v7.isEmpty()) {
            DateRangeEntry v9 = new DateRangeEntry(v7, v8);
            v9.setPath(getDomainAttribute(param2));
            v9.setDomain(getPathAttribute(param2));
            NameValuePair2[] v10 = v6.getItems();

            for (int v11 = v10.length - 1; v11 >= 0; v11 += -1) {
               NameValuePair2 v12 = v10[v11];
               String v13 = v12.getName().toLowerCase(Locale.ROOT);
               v9.setLabelAndDescription(v13, v12.getValue());
               CookieAttributeHandler v14 = this.getOption(v13);
               if (v14 != null) {
                  v14.parse(v9, v12.getValue());
               }
            }

            v3.add(v9);
         }
      }

      return v3;
   }

    @Override
    public void validate(HttpCookie param1, HttpEndpoint2 param2) throws MalformedCookieException {
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        ArgumentAssertions.checkNotNull(param2, "Cookie origin");
        Iterator v3 = this.getOptions().iterator();
        while (v3.hasNext()) {
            CookieAttributeHandler v4 = (CookieAttributeHandler)v3.next();
            v4.validate(param1, param2);
        }
        return;
    }

    @Override
    public boolean matchCookie(HttpCookie param1, HttpEndpoint2 param2) {
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        ArgumentAssertions.checkNotNull(param2, "Cookie origin");
        for (CookieAttributeHandler v4 : this.getOptions()) {
            if (v4.match(param1, param2)) continue;
            return false;
        }
        return true;
    }
}

