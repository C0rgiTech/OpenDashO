package com.preemptive.dasho;

import com.preemptive.dasho.ChecksummedEntity;
import com.preemptive.dasho.ElementVisitor;
import com.preemptive.dasho.GzipStreamDecorator;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpResponse;
import com.preemptive.dasho.InputStreamDecorator;
import com.preemptive.dasho.ItemRegistryBuilder;
import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.RequestConfig;
import com.preemptive.dasho.StringFunction;
import com.preemptive.dasho.ZipStreamDecorator;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class ContentDecoderRegistry
implements ElementVisitor {
    private final StringFunction<InputStreamDecorator> decoderRegistry;
    private final boolean gzipEnabled;

    public ContentDecoderRegistry(StringFunction<InputStreamDecorator> param1, boolean param2) {
        this.decoderRegistry = param1 != null ? param1 : (StringFunction<InputStreamDecorator>)(StringFunction<?>)ItemRegistryBuilder.create().put("gzip", GzipStreamDecorator.getInstance()).put("x-gzip", GzipStreamDecorator.getInstance()).put("deflate", (GzipStreamDecorator)((Object)ZipStreamDecorator.getInstance())).build();
        this.gzipEnabled = param2;
    }

    public ContentDecoderRegistry(StringFunction<InputStreamDecorator> param1) {
        this(param1, true);
    }

    public ContentDecoderRegistry() {
        this(null);
    }

    @Override
   public void writeSecondaryAttributes(HttpResponse param1, HttpContext param2) throws ParseException, IOException {
      var v3 = param1.getEntity();
      var v4 = RequestConfig.adapt(param2);
      var v5 = v4.getUserToken();
      if (v5.hasSocketTimeout() && v3 != null && v3.getContentLength() != 0L) {
         var v6 = v3.getContentEncoding();
         if (v6 != null) {
            for (NamedItemRegistry v10 : v6.getElements()) {
               var v11 = v10.getName().toLowerCase(Locale.ROOT);
               var v12 = this.decoderRegistry.lookup(v11);
               if (v12 != null) {
                  param1.setEntity(new ChecksummedEntity(param1.getEntity(), v12));
                  param1.removeHeaders("Content-Length");
                  param1.removeHeaders("Content-Encoding");
                  param1.removeHeaders("Content-MD5");
               } else if (!"identity".equals(v11) && !this.gzipEnabled) {
                  throw new ParseException("Unsupported Content-Encoding: " + v10.getName());
               }
            }
         }
      }
   }
}

