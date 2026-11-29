package com.preemptive.dasho;

import com.preemptive.dasho.ChannelVisitor;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpRequestConfig;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.RequestConfig;
import java.io.IOException;
import java.util.List;

public class AcceptEncodingInterceptor
implements ChannelVisitor {
    private final String acceptEncoding;

   public AcceptEncodingInterceptor(List<String> param1) {
      if (param1 != null && !param1.isEmpty()) {
         var v2 = new StringBuilder();

         for (int v3 = 0; v3 < param1.size(); v3++) {
            if (v3 > 0) {
               v2.append(",");
            }

            v2.append((String)param1.get(v3));
         }

         this.acceptEncoding = v2.toString();
      } else {
         this.acceptEncoding = "gzip,deflate";
      }
   }

    public AcceptEncodingInterceptor() {
        this(null);
    }

    @Override
    public void process(HttpResponse3 param1, HttpContext param2) throws ParseException, IOException {
        RequestConfig v3 = RequestConfig.adapt(param2);
        HttpRequestConfig v4 = v3.getUserToken();
        if (!param1.containsHeader("Accept-Encoding") && v4.hasSocketTimeout()) {
            param1.setAttribute("Accept-Encoding", this.acceptEncoding);
        }
    }
}

