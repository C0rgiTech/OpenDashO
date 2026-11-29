package com.preemptive.dasho.support.http.auth;
import com.preemptive.dasho.support.http.HttpConnectionFactory;


import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.http.AttributeValue;
import com.preemptive.dasho.support.text.CharsetWhitespaceUtil;
import com.preemptive.dasho.support.http.FormattedHeader;
import com.preemptive.dasho.support.io.GrowableCharBuffer;
import com.preemptive.dasho.support.http.HostPort2;
import com.preemptive.dasho.support.http.HttpClientConnection2;
import com.preemptive.dasho.support.http.HttpContext;
import com.preemptive.dasho.support.http.HttpRequestConfig;
import com.preemptive.dasho.support.http.HttpResponse;
import com.preemptive.dasho.bytecode.instructions.InsnVisitCallbacks;
import com.preemptive.dasho.support.logging.ProgressEventListener;
import com.preemptive.dasho.support.http.RequestConfig;
import com.preemptive.dasho.bytecode.analysis.TypeResolverRegistry;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;

public abstract class AuthSchemeSelector
implements InsnVisitCallbacks {
    private final ProgressEventListener authSchemeFactory = TypeResolverRegistry.getResolver(this.getClass());
    private static final List<String> authPreferences = Collections.unmodifiableList(Arrays.asList("Negotiate", "Kerberos", "NTLM", "CredSSP", "Digest", "Basic"));
    private final int maxAuthAttempts;
    private final String challengeHeaderName;

    public AuthSchemeSelector(int param1, String param2) {
        this.maxAuthAttempts = param1;
        this.challengeHeaderName = param2;
    }

    @Override
    public boolean matchesModel(HostPort2 param1, HttpResponse param2, HttpContext param3) {
        ArgumentAssertions.checkNotNull(param2, "HTTP response");
        int v4 = param2.getStatusLine().getStatusCode();
        if (v4 != this.maxAuthAttempts) return false;
        return true;
    }

    @Override
    public Map<String, AttributeValue> createMap(HostPort2 param1, HttpResponse param2, HttpContext param3) throws AuthenticationException {
        ArgumentAssertions.checkNotNull(param2, "HTTP response");
        AttributeValue[] v4 = param2.getHeaders(this.challengeHeaderName);
        HashMap<String, AttributeValue> v5 = new HashMap<String, AttributeValue>(v4.length);
        int v6 = v4.length;
        int v7 = 0;
        boolean bl = true;
        while (true) {
            AttributeValue v8 = null;
            int v112 = 0;
            GrowableCharBuffer v9 = null;
            int v10 = 0;
            if (!bl || (bl = false) || !true) {
                if (v10 < v9.length() && !CharsetWhitespaceUtil.isWhitespace(v9.charAt(v10))) {
                    ++v10;
                    continue;
                }
                String v12 = v9.substring(v112, v10);
                v5.put(v12.toLowerCase(Locale.ROOT), v8);
                ++v7;
            }
            if (v7 >= v6) {
                return v5;
            }
            v8 = v4[v7];
            String v11 = v8.getValue();
            if (v8 instanceof FormattedHeader) {
                v9 = ((FormattedHeader)v8).getBuffer();
                v10 = ((FormattedHeader)v8).getValuePos();
            } else {
                if (v11 == null) {
                    throw new AuthenticationException("Header value is null");
                }
                v9 = new GrowableCharBuffer(v11.length());
                v9.appendString(v11);
                v10 = 0;
            }
            while (v10 < v9.length() && CharsetWhitespaceUtil.isWhitespace(v9.charAt(v10))) {
                ++v10;
            }
            v112 = v10;
        }
    }

    public abstract Collection<String> getHeaderValues(HttpRequestConfig var1);

    @Override
   public Queue<AuthSchemeCredentials> createQueue(Map<String, AttributeValue> param1, HostPort2 param2, HttpResponse param3, HttpContext param4) throws AuthenticationException {
      ArgumentAssertions.checkNotNull(param1, "Map of auth challenges");
      ArgumentAssertions.checkNotNull(param2, "Host");
      ArgumentAssertions.checkNotNull(param3, "HTTP response");
      ArgumentAssertions.checkNotNull(param4, "HTTP context");
      var v5 = RequestConfig.adapt(param4);
      var v6 = new LinkedList();
      var v7 = v5.getAuthCache();
      if (v7 == null) {
         this.authSchemeFactory.processData("Auth scheme registry not set in the context");
         return v6;
      } else {
         var v8 = v5.getSocketConfig();
         if (v8 == null) {
            this.authSchemeFactory.processData("Credentials provider not set in the context");
            return v6;
         } else {
            var v9 = v5.getUserToken();
            var v10 = this.getHeaderValues(v9);
            if (v10 == null) {
               v10 = authPreferences;
            }

            if (this.authSchemeFactory.isProcessRunning()) {
               this.authSchemeFactory.processData("Authentication schemes in the order of preference: " + v10);
            }

            for (String v12 : v10) {
               var v13 = (AttributeValue)param1.get(v12.toLowerCase(Locale.ROOT));
               if (v13 != null) {
                  var v14 = (HttpConnectionFactory)v7.lookup(v12);
                  if (v14 == null) {
                     if (this.authSchemeFactory.isProcessCancelled()) {
                        this.authSchemeFactory.processSuccess("Authentication scheme " + v12 + " not supported");
                     }
                  } else {
                     var v15 = v14.create(param4);
                     v15.processChallenge(v13);
                     var v16 = new AuthScope2(param2, v15.getRealm(), v15.getSchemeName());
                     var v17 = v8.getScope(v16);
                     if (v17 != null) {
                        v6.add(new AuthSchemeCredentials(v15, v17));
                     }
                  }
               } else if (this.authSchemeFactory.isProcessRunning()) {
                  this.authSchemeFactory.processData("Challenge for " + v12 + " authentication scheme not available");
               }
            }

            return v6;
         }
      }
   }

    @Override
    public void visitStart(HostPort2 param1, HttpClientConnection2 param2, HttpContext param3) {
        ArgumentAssertions.checkNotNull(param1, "Host");
        ArgumentAssertions.checkNotNull(param2, "Auth scheme");
        ArgumentAssertions.checkNotNull(param3, "HTTP context");
        RequestConfig v4 = RequestConfig.adapt(param3);
        if (!this.isAuthenticationNeeded(param2)) return;
        AuthCache v5 = v4.getConnectionConfig();
        if (v5 == null) {
            v5 = new AuthSchemeCache();
            v4.setConnectionConfig(v5);
        }
        if (this.authSchemeFactory.isProcessRunning()) {
            this.authSchemeFactory.processData("Caching '" + param2.getSchemeName() + "' auth scheme for " + param1);
        }
        v5.putScheme(param1, param2);
    }

    public boolean isAuthenticationNeeded(HttpClientConnection2 param1) {
        if (param1 == null || !param1.isComplete()) {
            return false;
        }
        String v2 = param1.getSchemeName();
        return v2.equalsIgnoreCase("Basic");
    }

    @Override
    public void visitEnd(HostPort2 param1, HttpClientConnection2 param2, HttpContext param3) {
        ArgumentAssertions.checkNotNull(param1, "Host");
        ArgumentAssertions.checkNotNull(param3, "HTTP context");
        RequestConfig v4 = RequestConfig.adapt(param3);
        AuthCache v5 = v4.getConnectionConfig();
        if (v5 != null) {
            if (this.authSchemeFactory.isProcessRunning()) {
                this.authSchemeFactory.processData("Clearing cached auth scheme for " + param1);
            }
            v5.evictScheme(param1);
        }
    }
}
