package com.preemptive.dasho;

import java.net.URI;
import java.util.List;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.DexBuffer;
import com.preemptive.dasho.HttpExecutionAware;
import com.preemptive.dasho.HttpRequestExecutor;
import com.preemptive.dasho.HttpRouteImpl;
import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.ProgressEventListener;
import com.preemptive.dasho.RequestConfig;
import com.preemptive.dasho.RequestWrapper;
import com.preemptive.dasho.ResourceUriResolver;
import com.preemptive.dasho.RouteExecutor;
import com.preemptive.dasho.TypeResolverRegistry;
import java.io.IOException;

public class ClientRequestExecutor
implements HttpRequestExecutor {
    private final ProgressEventListener executorService = TypeResolverRegistry.getResolver(this.getClass());
    private final HttpRequestExecutor requestExecutor;
    private final ResourceUriResolver connectionReuseStrategy;
    private final RouteExecutor routePlanner;

    public ClientRequestExecutor(HttpRequestExecutor param1, RouteExecutor param2, ResourceUriResolver param3) {
        ArgumentAssertions.checkNotNull(param1, "HTTP client request executor");
        ArgumentAssertions.checkNotNull(param2, "HTTP route planner");
        ArgumentAssertions.checkNotNull(param3, "HTTP redirect strategy");
        this.requestExecutor = param1;
        this.routePlanner = param2;
        this.connectionReuseStrategy = param3;
    }

    /*
     * Exception decompiling
     */
    @Override
   public DexBuffer execute(HttpRouteImpl param1, RequestWrapper param2, RequestConfig param3, HttpExecutionAware param4) throws IOException, ParseException {
      ArgumentAssertions.checkNotNull(param1, "HTTP route");
      ArgumentAssertions.checkNotNull(param2, "HTTP request");
      ArgumentAssertions.checkNotNull(param3, "HTTP context");
      List<URI> v5 = param3.getRedirectLocations();
      if (v5 != null) {
         v5.clear();
      }

      HttpRequestConfig v6 = param3.getUserToken();
      int v7 = v6.getMaxRedirects() > 0 ? v6.getMaxRedirects() : 50;
      HttpRouteImpl v8 = param1;
      RequestWrapper v9 = param2;
      int v10 = 0;

      while (true) {
         DexBuffer v11 = this.requestExecutor.execute(v8, v9, param3, param4);

         try {
            if (v6.isRedirectsEnabled() && this.connectionReuseStrategy.isRedirected(v9.getRequest(), v11, param3)) {
               if (!RequestEntityProxy.isEnhanced(v9)) {
                  if (this.executorService.isProcessRunning()) {
                     this.executorService.processData("Cannot redirect non-repeatable request");
                  }

                  return v11;
               }

               if (v10 >= v7) {
                  throw new RedirectException("Maximum redirects (" + v7 + ") exceeded");
               }

               v10++;
               HttpUriRequest var28 = this.connectionReuseStrategy.createRedirectRequest(v9.getRequest(), v11, param3);
               if (((ResourceArchive)var28).getAllHeaders().length == 0) {
                  HttpResponse3 v13 = param2.getRequest();
                  ((ResourceArchive)var28).setHeaders(v13.getAllHeaders());
               }

               v9 = RequestWrapper.wrap(var28);
               if (v9 instanceof HttpEntityEnclosingRequest) {
                  RequestEntityProxy.enhance((HttpEntityEnclosingRequest)v9);
               }

               var var29 = v9.getUri();
               var v14 = UriUtils.extractHost(var29);
               if (v14 == null) {
                  throw new AbstractElement("Redirect URI does not specify a valid host name: " + var29);
               }

               if (!v8.getHost().equals(v14)) {
                  var v15 = param3.getSchemeRegistry();
                  if (v15 != null) {
                     this.executorService.processData("Resetting target auth state");
                     v15.reset();
                  }

                  var v16 = param3.getAuthSchemeRegistry();
                  if (v16 != null && v16.isValid()) {
                     this.executorService.processData("Resetting proxy auth state");
                     v16.reset();
                  }
               }

               v8 = this.routePlanner.determineRoute(v14, v9, param3);
               if (this.executorService.isProcessRunning()) {
                  this.executorService.processData("Redirecting to '" + var29 + "' via " + v8);
               }

               EntityContentUtils.closeQuietly(v11.getEntity());
               v11.close();
               continue;
            }

            return v11;
         } catch (RuntimeException var25) {
            try {
               EntityContentUtils.closeQuietly(v11.getEntity());
            } catch (IOException var23) {
               this.executorService.processFailure("I/O error while releasing connection", var23);
            } finally {
               v11.close();
            }

            throw var25;
         } catch (IOException var26) {
            try {
               EntityContentUtils.closeQuietly(v11.getEntity());
            } catch (IOException var23) {
               this.executorService.processFailure("I/O error while releasing connection", var23);
            } finally {
               v11.close();
            }

            throw var26;
         } catch (ParseException var27) {
            try {
               EntityContentUtils.closeQuietly(v11.getEntity());
            } catch (IOException var23) {
               this.executorService.processFailure("I/O error while releasing connection", var23);
            } finally {
               v11.close();
            }

            throw var27;
         }
      }
   }
}

