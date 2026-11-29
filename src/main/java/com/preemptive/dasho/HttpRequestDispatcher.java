package com.preemptive.dasho;

import com.preemptive.dasho.AbstractTypeElement;
import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.ArtifactException;
import com.preemptive.dasho.AuthState;
import com.preemptive.dasho.AuthenticatingRequestExecutor;
import com.preemptive.dasho.BasicHttpRequest;
import com.preemptive.dasho.BufferedResourceEntry;
import com.preemptive.dasho.ChallengeState;
import com.preemptive.dasho.CheckedFuture;
import com.preemptive.dasho.ClientConnectionManager;
import com.preemptive.dasho.ConnectTimeoutException2;
import com.preemptive.dasho.ConnectionPool;
import com.preemptive.dasho.ContentLengthReader;
import com.preemptive.dasho.ContinueExpectationChecker;
import com.preemptive.dasho.DexBuffer;
import com.preemptive.dasho.EntityContentUtils;
import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.HttpAddress;
import com.preemptive.dasho.HttpEntityEnclosingRequest;
import com.preemptive.dasho.HttpExchangeWrapper;
import com.preemptive.dasho.HttpExecutionAware;
import com.preemptive.dasho.HttpMessageExchange;
import com.preemptive.dasho.HttpRequestConfig;
import com.preemptive.dasho.HttpRequestExecutor;
import com.preemptive.dasho.HttpResponse;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.HttpResponseProxy;
import com.preemptive.dasho.HttpRouteImpl;
import com.preemptive.dasho.InsnVisitCallbacks;
import com.preemptive.dasho.InstructionEmitter;
import com.preemptive.dasho.InvalidStateException;
import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.PlannedRouteComparator;
import com.preemptive.dasho.ProgressEventListener;
import com.preemptive.dasho.PropertyValueResolver;
import com.preemptive.dasho.RequestConfig;
import com.preemptive.dasho.RequestEntityProxy;
import com.preemptive.dasho.RequestWrapper;
import com.preemptive.dasho.ResourceHandleStub;
import com.preemptive.dasho.RouteInfoComparator;
import com.preemptive.dasho.TypeResolverRegistry;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

public class HttpRequestDispatcher
implements HttpRequestExecutor {
    private final ProgressEventListener request = TypeResolverRegistry.getResolver(this.getClass());
    private final ConnectionPool response;
    private final ClientConnectionManager redirectCount;
    private final ContinueExpectationChecker retryCount;
    private final ContentLengthReader httpClient;
    private final InstructionEmitter connection;
    private final InsnVisitCallbacks context;
    private final InsnVisitCallbacks executor;
    private final AuthenticatingRequestExecutor handler;
    private final PropertyValueResolver credentials;
    private final RouteInfoComparator config;

    public HttpRequestDispatcher(ConnectionPool param1, ClientConnectionManager param2, ContinueExpectationChecker param3, ContentLengthReader param4, InstructionEmitter param5, InsnVisitCallbacks param6, InsnVisitCallbacks param7, PropertyValueResolver param8) {
        ArgumentAssertions.checkNotNull(param1, "HTTP request executor");
        ArgumentAssertions.checkNotNull(param2, "Client connection manager");
        ArgumentAssertions.checkNotNull(param3, "Connection reuse strategy");
        ArgumentAssertions.checkNotNull(param4, "Connection keep alive strategy");
        ArgumentAssertions.checkNotNull(param5, "Proxy HTTP processor");
        ArgumentAssertions.checkNotNull(param6, "Target authentication strategy");
        ArgumentAssertions.checkNotNull(param7, "Proxy authentication strategy");
        ArgumentAssertions.checkNotNull(param8, "User token handler");
        this.handler = new AuthenticatingRequestExecutor();
        this.config = new PlannedRouteComparator();
        this.response = param1;
        this.redirectCount = param2;
        this.retryCount = param3;
        this.httpClient = param4;
        this.connection = param5;
        this.context = param6;
        this.executor = param7;
        this.credentials = param8;
    }

    @Override
   public DexBuffer execute(HttpRouteImpl param1, RequestWrapper param2, RequestConfig param3, HttpExecutionAware param4) throws IOException, ParseException {
      ArgumentAssertions.checkNotNull(param1, "HTTP route");
      ArgumentAssertions.checkNotNull(param2, "HTTP request");
      ArgumentAssertions.checkNotNull(param3, "HTTP context");
      var v5 = param3.getSchemeRegistry();
      if (v5 == null) {
         v5 = new AuthState();
         param3.setAttribute("http.auth.target-scope", v5);
      }

      var v6 = param3.getAuthSchemeRegistry();
      if (v6 == null) {
         v6 = new AuthState();
         param3.setAttribute("http.auth.proxy-scope", v6);
      }

      if (param2 instanceof HttpEntityEnclosingRequest) {
         RequestEntityProxy.enhance((HttpEntityEnclosingRequest)param2);
      }

      var v7 = param3.getParameter();
      var v8 = this.redirectCount.createPoolEntryFuture(param1, v7);
      if (param4 != null) {
         if (param4.isCommitted()) {
            v8.isCancelled();
            throw new ConnectTimeoutException2("Request aborted");
         }

         param4.setCancellable(v8);
      }

      var v9 = param3.getUserToken();

      HttpMessageExchange v11;
      try {
         var v10 = v9.getConnectionRequestTimeout();
         v11 = v8.get(v10 > 0 ? v10 : 0L, TimeUnit.MILLISECONDS);
      } catch (InterruptedException var20) {
         Thread.currentThread().interrupt();
         throw new ConnectTimeoutException2("Request aborted", var20);
      } catch (ExecutionException var21) {
         var v12 = var21.getCause();
         if (v12 == null) {
            v12 = var21;
         }

         throw new ConnectTimeoutException2("Request execution failed", (Throwable)v12);
      }

      param3.setAttribute("http.connection", v11);
      if (v9.isStaleConnectionCheckEnabled() && v11.hasRemaining()) {
         this.request.processData("Stale connection check");
         if (v11.isClosed()) {
            this.request.processData("Stale connection detected");
            v11.close();
         }
      }

      HttpExchangeWrapper var28 = new HttpExchangeWrapper(this.request, this.redirectCount, v11);

      try {
         if (param4 != null) {
            param4.setCancellable(var28);
         }

         var var30 = 1;

         HttpResponse var29;
         while (true) {
            if (var30 > 1 && !RequestEntityProxy.isEnhanced(param2)) {
               throw new AbstractTypeElement("Cannot retry request with a non-repeatable request entity.");
            }

            if (param4 != null && param4.isCommitted()) {
               throw new ConnectTimeoutException2("Request aborted");
            }

            if (!v11.hasRemaining()) {
               this.request.processData("Opening connection " + param1);

               try {
                  this.processResponse(v6, v11, param1, param2, param3);
               } catch (ArtifactException var22) {
                  if (this.request.isProcessRunning()) {
                     this.request.processData(var22.getMessage());
                  }

                  var29 = var22.getArtifact();
                  break;
               }
            }

            var v14 = v9.getSocketTimeout();
            if (v14 >= 0) {
               v11.setReadTimeout(v14);
            }

            if (param4 != null && param4.isCommitted()) {
               throw new ConnectTimeoutException2("Request aborted");
            }

            if (this.request.isProcessRunning()) {
               this.request.processData("Executing request " + param2.getRequestLine());
            }

            if (!param2.containsHeader("Authorization")) {
               if (this.request.isProcessRunning()) {
                  this.request.processData("Target auth state: " + v5.getState());
               }

               this.handler.processResponse(param2, v5, param3);
            }

            if (!param2.containsHeader("Proxy-Authorization") && !param1.isSecure()) {
               if (this.request.isProcessRunning()) {
                  this.request.processData("Proxy auth state: " + v6.getState());
               }

               this.handler.processResponse(param2, v6, param3);
            }

            param3.setAttribute("http.request", param2);
            var29 = this.response.createConnection(param2, v11, param3);
            if (this.retryCount.shouldContinue(var29, param3)) {
               long v15 = this.httpClient.getKeepAliveDuration(var29, param3);
               if (this.request.isProcessRunning()) {
                  String v17;
                  if (v15 > 0L) {
                     v17 = "for " + v15 + " " + TimeUnit.MILLISECONDS;
                  } else {
                     v17 = "indefinitely";
                  }

                  this.request.processData("Connection can be kept alive " + v17);
               }

               var28.setTimeout(v15, TimeUnit.MILLISECONDS);
               var28.close2();
            } else {
               var28.shutdown();
            }

            if (!this.handleRedirect(v5, v6, param1, var29, param3)) {
               break;
            }

            var v18 = var29.getEntity();
            if (var28.isDone()) {
               EntityContentUtils.closeQuietly(v18);
            } else {
               v11.close();
               if (v6.getState() == ChallengeState.SUCCESS && v6.isValid()) {
                  this.request.processData("Resetting proxy auth state");
                  v6.reset();
               }

               if (v5.getState() == ChallengeState.SUCCESS && v5.isValid()) {
                  this.request.processData("Resetting target auth state");
                  v5.reset();
               }
            }

            var v19 = param2.getRequest();
            if (!v19.containsHeader("Authorization")) {
               /* auth header is applied by the auth scheme handler */
            }

            if (!v19.containsHeader("Proxy-Authorization")) {
               /* auth header is applied by the auth scheme handler */
            }

            var30++;
         }

         if (v7 == null) {
            v7 = this.credentials.getUserToken(param3);
            param3.setAttribute("http.user-token", v7);
         }

         if (v7 != null) {
            var28.setAttribute(v7);
         }

         var var31 = var29.getEntity();
         if (var31 != null && var31.isStreaming()) {
            return new HttpResponseProxy(var29, var28);
         } else {
            var28.start();
            return new HttpResponseProxy(var29, null);
         }
      } catch (InvalidStateException var23) {
         InterruptedIOException v13 = new InterruptedIOException("Connection has been shut down");
         v13.initCause(var23);
         throw v13;
      } catch (ParseException var24) {
         var28.abort();
         throw var24;
      } catch (IOException var25) {
         var28.abort();
         if (v6.isValid()) {
            v6.reset();
         }

         if (v5.isValid()) {
            v5.reset();
         }

         throw var25;
      } catch (RuntimeException var26) {
         var28.abort();
         if (v6.isValid()) {
            v6.reset();
         }

         if (v5.isValid()) {
            v5.reset();
         }

         throw var26;
      } catch (Error var27) {
         this.redirectCount.closeExpiredConnections2();
         throw var27;
      }
   }

   public final void processResponse(AuthState param1, HttpMessageExchange param2, HttpRouteImpl param3, HttpResponse3 param4, RequestConfig param5) throws ParseException, IOException {
      var v6 = param5.getUserToken();
      int v7 = v6.getConnectTimeout();
      HttpAddress v8 = new HttpAddress(param3);

      int v10;
      do {
         var v9 = v8.getProtocol();
         v10 = this.config.compare(param3, v9);
         switch (v10) {
            case -1:
               throw new ParseException("Unable to establish route: planned = " + param3 + "; current = " + v9);
            case 0:
               this.redirectCount.tunnelEstablished(param2, param3, param5);
               break;
            case 1:
               this.redirectCount.releasePoolEntry(param2, param3, v7 > 0 ? v7 : 0, param5);
               v8.setSecure(param3.isUnixDomain());
               break;
            case 2:
               this.redirectCount.releasePoolEntry(param2, param3, v7 > 0 ? v7 : 0, param5);
               var v11 = param3.getLocalHost();
               v8.setHost(v11, param3.isUnixDomain() && !param3.isSecure());
               break;
            case 3:
               boolean var14 = this.retryRequest(param1, param2, param3, param4, param5);
               this.request.processData("Tunnel to target created.");
               v8.setLocal(var14);
               break;
            case 4:
               int v12 = v9.getPort() - 1;
               boolean v13 = this.handleStatus(param3, v12, param5);
               this.request.processData("Tunnel to proxy created.");
               v8.setForeign(param3.getHostByPort(v12), v13);
               break;
            case 5:
               this.redirectCount.routeComplete(param2, param3, param5);
               v8.setResolved(param3.isUnixDomain());
               break;
            default:
               throw new IllegalStateException("Unknown step indicator " + v10 + " from RouteDirector.");
         }
      } while (v10 > 0);
   }

    private final boolean retryRequest(AuthState param1, HttpMessageExchange param2, HttpRouteImpl param3, HttpResponse3 param4, RequestConfig param5) throws ParseException, IOException {
        HttpRequestConfig v6 = param5.getUserToken();
        int v7 = v6.getConnectTimeout();
        HostPort2 v8 = param3.getHost();
        HostPort2 v9 = param3.getLocalHost();
        HttpResponse v10 = null;
        String v11 = v8.asAuthority();
        BasicHttpRequest v12 = new BasicHttpRequest("CONNECT", v11, param4.getProtocolVersion());
        this.response.shutdownConnection(v12, this.connection, param5);
        boolean bl = true;
        while (true) {
            ResourceHandleStub v14;
            if (!bl || (bl = false) || !true) {
                v10 = null;
            }
            do {
                int v13;
                if (v10 != null) {
                    v13 = v10.getStatusLine().getStatusCode();
                    if (v13 <= 299) {
                        return false;
                    }
                    v14 = v10.getEntity();
                    if (v14 != null) {
                        v10.setEntity(new BufferedResourceEntry(v14));
                    }
                    param2.close();
                    throw new ArtifactException("CONNECT refused by proxy: " + v10.getStatusLine(), v10);
                }
                if (!param2.hasRemaining()) {
                    this.redirectCount.releasePoolEntry(param2, param3, v7 > 0 ? v7 : 0, param5);
                }
                v12.removeHeaders("Proxy-Authorization");
                this.handler.processResponse(v12, param1, param5);
                v10 = this.response.createConnection(v12, param2, param5);
                this.response.closeConnection(v10, this.connection, param5);
                v13 = v10.getStatusLine().getStatusCode();
                if (v13 >= 200) continue;
                throw new ParseException("Unexpected response to CONNECT request: " + v10.getStatusLine());
            } while (!v6.isCircularRedirectsAllowed() || !this.handler.authenticateAndRetry(v9, v10, this.executor, param1, param5) || !this.handler.execute(v9, v10, this.executor, param1, param5));
            if (this.retryCount.shouldContinue(v10, param5)) {
                this.request.processData("Connection kept alive");
                v14 = v10.getEntity();
                EntityContentUtils.closeQuietly(v14);
                continue;
            }
            param2.close();
        }
    }

    private final boolean handleStatus(HttpRouteImpl param1, int param2, RequestConfig param3) throws ParseException {
        throw new ParseException("Proxy chains are not supported.");
    }

    private final boolean handleRedirect(AuthState param1, AuthState param2, HttpRouteImpl param3, HttpResponse param4, RequestConfig param5) {
        HostPort2 v9;
        block8: {
            block7: {
                HttpRequestConfig v6 = param5.getUserToken();
                if (!v6.isCircularRedirectsAllowed()) break block7;
                HostPort2 v7 = param5.getTargetHost();
                if (v7 == null) {
                    v7 = param3.getHost();
                }
                if (v7.getPort() < 0) {
                    v7 = new HostPort2(v7.getHost(), param3.getHost().getPort(), v7.getScheme());
                }
                boolean v8 = this.handler.authenticateAndRetry(v7, param4, this.context, param1, param5);
                v9 = param3.getLocalHost();
                if (v9 == null) {
                    v9 = param3.getHost();
                }
                boolean v10 = this.handler.authenticateAndRetry(v9, param4, this.executor, param2, param5);
                if (v8) {
                    return this.handler.execute(v7, param4, this.context, param1, param5);
                }
                if (v10) break block8;
            }
            return false;
        }
        return this.handler.execute(v9, param4, this.executor, param2, param5);
    }
}

