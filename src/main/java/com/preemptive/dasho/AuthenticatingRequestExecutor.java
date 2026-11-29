package com.preemptive.dasho;

import com.preemptive.dasho.AbstractNamedElement;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.AuthSchemeCredentials;
import com.preemptive.dasho.AuthState;
import com.preemptive.dasho.AuthenticationException;
import com.preemptive.dasho.ChallengeState;
import com.preemptive.dasho.Credentials2;
import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.HttpClientConnection2;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpResponse;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.InsnVisitCallbacks;
import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.Preconditions3;
import com.preemptive.dasho.ProgressEventListener;
import com.preemptive.dasho.SessionTransport;
import com.preemptive.dasho.TypeResolverRegistry;
import java.io.IOException;
import java.util.Locale;
import java.util.Queue;

public class AuthenticatingRequestExecutor {
    private final ProgressEventListener execChain;

    public AuthenticatingRequestExecutor(ProgressEventListener param1) {
        this.execChain = param1 != null ? param1 : TypeResolverRegistry.getResolver(this.getClass());
    }

    public AuthenticatingRequestExecutor() {
        this(null);
    }

    public boolean authenticateAndRetry(HostPort2 param1, HttpResponse param2, InsnVisitCallbacks param3, AuthState param4, HttpContext param5) {
        if (param3.matchesModel(param1, param2, param5)) {
            this.execChain.processData("Authentication required");
            if (param4.getState() != ChallengeState.SUCCESS) return true;
            param3.visitEnd(param1, param4.getAuthScheme(), param5);
            return true;
        }
        switch (param4.getState()) {
            case SUCCESS: {
                return false;
            }
            case CHALLENGED: 
            case HANDSHAKE: {
                this.execChain.processData("Authentication succeeded");
                param4.setState(ChallengeState.SUCCESS);
                param3.visitStart(param1, param4.getAuthScheme(), param5);
                return false;
            }
        }
        param4.setState(ChallengeState.UNCHALLENGED);
        return false;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   public boolean execute(HostPort2 param1, HttpResponse param2, InsnVisitCallbacks param3, AuthState param4, HttpContext param5) {
      try {
         if (this.execChain.isProcessRunning()) {
            this.execChain.processData(param1.asAuthority() + " requested authentication");
         }

         var v6 = param3.createMap(param1, param2, param5);
         if (v6.isEmpty()) {
            this.execChain.processData("Response contains no authentication challenges");
            return false;
         } else {
            var v7 = param4.getAuthScheme();
            switch (param4.getState()) {
               case CHALLENGED:
               case HANDSHAKE:
                  if (v7 == null) {
                     this.execChain.processData("Auth scheme is null");
                     param3.visitEnd(param1, null, param5);
                     param4.reset();
                     param4.setState(ChallengeState.FAILURE);
                     return false;
                  }
               case UNCHALLENGED:
                  if (v7 != null) {
                     var v8 = v7.getSchemeName();
                     var v9 = (AttributeValue)v6.get(v8.toLowerCase(Locale.ROOT));
                     if (v9 != null) {
                        this.execChain.processData("Authorization challenge processed");
                        v7.processChallenge(v9);
                        if (v7.isComplete()) {
                           this.execChain.processData("Authentication failed");
                           param3.visitEnd(param1, param4.getAuthScheme(), param5);
                           param4.reset();
                           param4.setState(ChallengeState.FAILURE);
                           return false;
                        }

                        param4.setState(ChallengeState.HANDSHAKE);
                        return true;
                     }

                     param4.reset();
                  }
                  break;
               case SUCCESS:
                  param4.reset();
                  break;
               case FAILURE:
                  return false;
            }

            var var11 = param3.createQueue(v6, param1, param2, param5);
            if (var11 != null && !var11.isEmpty()) {
               if (this.execChain.isProcessRunning()) {
                  this.execChain.processData("Selected authentication options: " + var11);
               }

               param4.setState(ChallengeState.CHALLENGED);
               param4.setAuthOptions(var11);
               return true;
            } else {
               return false;
            }
         }
      } catch (AuthenticationException var10) {
         if (this.execChain.isProcessCancelled()) {
            this.execChain.processSuccess("Malformed challenge: " + var10.getMessage());
         }

         param4.reset();
         return false;
      }
   }

   public void processResponse(HttpResponse3 param1, AuthState param2, HttpContext param3) throws ParseException, IOException {
      var v4 = param2.getAuthScheme();
      var v5 = param2.getCredentials();
      switch (param2.getState()) {
         case CHALLENGED:
            var v6 = param2.getAuthOptions();
            if (v6 != null) {
               while (!v6.isEmpty()) {
                  var v7 = (AuthSchemeCredentials)v6.remove();
                  v4 = v7.getAuthScheme();
                  v5 = v7.getCredentials();
                  param2.update(v4, v5);
                  if (this.execChain.isProcessRunning()) {
                     this.execChain.processData("Generating response to an authentication challenge using " + v4.getSchemeName() + " scheme");
                  }

                  try {
                     var v8 = this.createAuthHeader(v4, v5, param1, param3);
                     param1.addHeader(v8);
                     break;
                  } catch (AbstractNamedElement var9) {
                     if (this.execChain.isProcessCancelled()) {
                        this.execChain.processSuccess(v4 + " authentication error: " + var9.getMessage());
                     }
                  }
               }

               return;
            }

            this.setConnection(v4);
         case HANDSHAKE:
         default:
            break;
         case SUCCESS:
            this.setConnection(v4);
            if (v4.isConnectionBased()) {
               return;
            }
            break;
         case FAILURE:
            return;
      }

      if (v4 != null) {
         try {
            var var13 = this.createAuthHeader(v4, v5, param1, param3);
            param1.addHeader(var13);
         } catch (AbstractNamedElement var10) {
            if (this.execChain.isRequestTransmitted()) {
               this.execChain.processResponse(v4 + " authentication error: " + var10.getMessage());
            }
         }
      }
   }

    private final void setConnection(HttpClientConnection2 param1) {
        Preconditions3.checkNotNull(param1, "Auth scheme");
    }

    private final AttributeValue createAuthHeader(HttpClientConnection2 param1, Credentials2 param2, HttpResponse3 param3, HttpContext param4) throws AbstractNamedElement {
        AttributeValue attributeValue;
        if (param1 instanceof SessionTransport) {
            attributeValue = ((SessionTransport)param1).authenticateWithContext(param2, param3, param4);
            return attributeValue;
        }
        attributeValue = param1.authenticate(param2, param3);
        return attributeValue;
    }
}

