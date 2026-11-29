package com.preemptive.dasho;

import com.preemptive.dasho.AbstractElement;
import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.DefaultPortResolver;
import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.HttpRouteImpl;
import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.RequestConfig;
import com.preemptive.dasho.RouteExecutor;
import com.preemptive.dasho.SchemePortResolver;
import com.preemptive.dasho.UnsupportedSchemeException;

public class DefaultRoutePlanner
implements RouteExecutor {
    private final SchemePortResolver schemePortResolver;

    public DefaultRoutePlanner(SchemePortResolver param1) {
        this.schemePortResolver = param1 != null ? param1 : DefaultPortResolver.INSTANCE;
    }

    @Override
   public HttpRouteImpl determineRoute(HostPort2 param1, HttpResponse3 param2, HttpContext param3) throws ParseException {
      ArgumentAssertions.checkNotNull(param2, "Request");
      if (param1 == null) {
         throw new AbstractElement("Target host is not specified");
      } else {
         var v4 = RequestConfig.adapt(param3);
         var v5 = v4.getUserToken();
         var v6 = v5.getLocalAddress();
         var v7 = v5.getProxy();
         if (v7 == null) {
            v7 = this.determineProxy(param1, param2, param3);
         }

         HostPort2 v8;
         if (param1.getPort() <= 0) {
            try {
               v8 = new HostPort2(param1.getHost(), this.schemePortResolver.getPort(param1), param1.getScheme());
            } catch (UnsupportedSchemeException var10) {
               throw new ParseException(var10.getMessage());
            }
         } else {
            v8 = param1;
         }

         boolean v9 = v8.getScheme().equalsIgnoreCase("https");
         return v7 == null ? new HttpRouteImpl(v8, v6, v9) : new HttpRouteImpl(v8, v6, v7, v9);
      }
   }

    public HostPort2 determineProxy(HostPort2 param1, HttpResponse3 param2, HttpContext param3) throws ParseException {
        return null;
    }
}

