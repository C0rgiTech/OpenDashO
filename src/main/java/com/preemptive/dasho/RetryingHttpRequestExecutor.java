package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.DexBuffer;
import com.preemptive.dasho.HttpExecutionAware;
import com.preemptive.dasho.HttpRequestExecutor;
import com.preemptive.dasho.HttpRouteImpl;
import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.ProgressEventListener;
import com.preemptive.dasho.RequestConfig;
import com.preemptive.dasho.RequestEntityProxy;
import com.preemptive.dasho.RequestWrapper;
import com.preemptive.dasho.ServiceUnavailableRetryStrategy;
import com.preemptive.dasho.TypeResolverRegistry;
import java.io.IOException;
import java.io.InterruptedIOException;

public class RetryingHttpRequestExecutor
implements HttpRequestExecutor {
    private final ProgressEventListener LOG = TypeResolverRegistry.getResolver(this.getClass());
    private final HttpRequestExecutor requestExecutor;
    private final ServiceUnavailableRetryStrategy retryStrategy;

    public RetryingHttpRequestExecutor(HttpRequestExecutor param1, ServiceUnavailableRetryStrategy param2) {
        ArgumentAssertions.checkNotNull(param1, "HTTP request executor");
        ArgumentAssertions.checkNotNull(param2, "Retry strategy");
        this.requestExecutor = param1;
        this.retryStrategy = param2;
    }

    @Override
   public DexBuffer execute(HttpRouteImpl param1, RequestWrapper param2, RequestConfig param3, HttpExecutionAware param4) throws IOException, ParseException {
      var v5 = param2.getAllHeaders();
      int v6 = 1;

      while (true) {
         var v7 = this.requestExecutor.execute(param1, param2, param3, param4);

         try {
            if (!this.retryStrategy.retryRequest(v7, v6, param3) || !RequestEntityProxy.isEnhanced(param2)) {
               return v7;
            }

            v7.close();
            long v8 = this.retryStrategy.getRetryInterval();
            if (v8 > 0L) {
               try {
                  this.LOG.processStart("Wait for " + v8);
                  Thread.sleep(v8);
               } catch (InterruptedException var11) {
                  Thread.currentThread().interrupt();
                  throw new InterruptedIOException();
               }
            }

            param2.setHeaders(v5);
         } catch (RuntimeException var12) {
            v7.close();
            throw var12;
         }

         v6++;
      }
   }
}

