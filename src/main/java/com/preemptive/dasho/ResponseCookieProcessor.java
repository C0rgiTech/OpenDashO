package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AttributeIterator;
import com.preemptive.dasho.CookieSpec2;
import com.preemptive.dasho.CookieStore;
import com.preemptive.dasho.ElementVisitor;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpCookie;
import com.preemptive.dasho.HttpEndpoint2;
import com.preemptive.dasho.HttpResponse;
import com.preemptive.dasho.MalformedCookieException;
import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.ProgressEventListener;
import com.preemptive.dasho.RequestConfig;
import com.preemptive.dasho.TypeResolverRegistry;
import java.io.IOException;

public class ResponseCookieProcessor
implements ElementVisitor {
    private final ProgressEventListener log = TypeResolverRegistry.getResolver(this.getClass());

    @Override
    public void writeSecondaryAttributes(HttpResponse param1, HttpContext param2) throws ParseException, IOException {
        ArgumentAssertions.checkNotNull(param1, "HTTP request");
        ArgumentAssertions.checkNotNull(param2, "HTTP context");
        RequestConfig v3 = RequestConfig.adapt(param2);
        CookieSpec2 v4 = v3.getCookieSpec();
        if (v4 == null) {
            this.log.processData("Cookie spec not specified in HTTP context");
            return;
        }
        CookieStore v5 = v3.getCookieStore();
        if (v5 == null) {
            this.log.processData("Cookie store not specified in HTTP context");
            return;
        }
        HttpEndpoint2 v6 = v3.getCookieOrigin();
        if (v6 != null) {
            AttributeIterator v7 = param1.getProtocolVersionByName("Set-Cookie");
            this.processCookies(v7, v4, v6, v5);
            if (v4.getVersion() <= 0) return;
            v7 = param1.getProtocolVersionByName("Set-Cookie2");
            this.processCookies(v7, v4, v6, v5);
            return;
        }
        this.log.processData("Cookie origin not specified in HTTP context");
    }

   private final void processCookies(AttributeIterator param1, CookieSpec2 param2, HttpEndpoint2 param3, CookieStore param4) {
      while (param1.hasNext()) {
         var v5 = param1.nextHeader();

         try {
            for (HttpCookie v8 : (java.util.List<HttpCookie>)param2.parse(v5, param3)) {
               try {
                  param2.validate(v8, param3);
                  param4.addCookie(v8);
                  if (this.log.isProcessRunning()) {
                     this.log.processData("Cookie accepted [" + getCookieVersion(v8) + "]");
                  }
               } catch (MalformedCookieException var10) {
                  if (this.log.isProcessCancelled()) {
                     this.log.processSuccess("Cookie rejected [" + getCookieVersion(v8) + "] " + var10.getMessage());
                  }
               }
            }
         } catch (MalformedCookieException var11) {
            if (this.log.isProcessCancelled()) {
               this.log.processSuccess("Invalid cookie header: \"" + v5 + "\". " + var11.getMessage());
            }
         }
      }
   }

    private static String getCookieVersion(HttpCookie param0) {
        StringBuilder v1 = new StringBuilder();
        v1.append(param0.getLabel());
        v1.append("=\"");
        String v2 = param0.getValue();
        if (v2 != null) {
            if (v2.length() > 100) {
                v2 = v2.substring(0, 100) + "...";
            }
            v1.append(v2);
        }
        v1.append("\"");
        v1.append(", version:");
        v1.append(Integer.toString(param0.getOptionCount()));
        v1.append(", domain:");
        v1.append(param0.getDescription());
        v1.append(", path:");
        v1.append(param0.getPath());
        v1.append(", expiry:");
        v1.append(param0.getStartDate());
        return v1.toString();
    }
}

