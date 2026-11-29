package com.preemptive.dasho;

import com.preemptive.dasho.AbstractSessionHandler;
import com.preemptive.dasho.ApiRequestHandler;
import com.preemptive.dasho.CredentialsProvider2;
import com.preemptive.dasho.EscapedStringTokenizer;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.Request;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.ServletAuthenticationException;
import com.preemptive.dasho.SessionManager;
import com.preemptive.dasho.SubjectContext;
import com.preemptive.dasho.UserPrincipalFormatter;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.BitSet;
import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ConcurrentMap;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.eclipse.jetty.http.HttpHeader;
import org.eclipse.jetty.util.security.Credential;

public class DigestAuthenticator
extends AbstractSessionHandler {
    private static final Logger logger = ResourceLoader.getLogger(DigestAuthenticator.class);
    private final SecureRandom random = new SecureRandom();
    private long maxNonceAge = 60000L;
    private int maxNonceCount = 1024;
    private ConcurrentMap<String, NonceEntry> nonceMap = new ConcurrentHashMap<String, NonceEntry>();
    private Queue<NonceEntry> nonceQueue = new ConcurrentLinkedQueue<NonceEntry>();

    @Override
    public void setSessionIdManager(SessionManager.Config param1) {
        String v3;
        super.setSessionIdManager(param1);
        String v2 = param1.getInitParameter("maxNonceAge");
        if (v2 != null) {
            this.setMaxNonceAge(Long.parseLong(v2));
        }
        if ((v3 = param1.getInitParameter("maxNonceCount")) == null) {
            return;
        }
        this.setMaxNonceCount(Integer.parseInt(v3));
    }

    public int getMaxNonceCount() {
        return this.maxNonceCount;
    }

    public void setMaxNonceCount(int param1) {
        this.maxNonceCount = param1;
    }

    public long getMaxNonceAge() {
        return this.maxNonceAge;
    }

    public void setMaxNonceAge(long param1) {
        this.maxNonceAge = param1;
    }

    @Override
    public String getPathParameterName() {
        return "DIGEST";
    }

    @Override
    public boolean validateSession(ServletRequest param1, ServletResponse param2, boolean param3, SubjectContext.AuthenticatedContext param4) throws ServletAuthenticationException {
        return true;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
   public SubjectContext newSession(ServletRequest param1, ServletResponse param2, boolean param3) throws ServletAuthenticationException {
      if (!param3) {
         return new ApiRequestHandler(this);
      } else {
         var v4 = (HttpServletRequest)param1;
         var v5 = (HttpServletResponse)param2;
         var v6 = v4.getHeader(HttpHeader.AUTHORIZATION.getHeaderName());

         try {
            var v7 = Request.wrapRequest(v4);
            boolean v8 = false;
            if (v6 != null) {
               if (logger.isDebugEnabled()) {
                  logger.debug("Credentials: " + v6);
               }

               EscapedStringTokenizer v9 = new EscapedStringTokenizer(v6, "=, ", true, false);
               DigestAuthenticator.DigestCredential v10 = new DigestAuthenticator.DigestCredential(v4.getMethod());
               String v11 = null;
               String v12 = null;

               while (v9.hasMoreTokens()) {
                  String v13 = v9.nextToken();
                  char v14 = v13.length() == 1 ? v13.charAt(0) : (char)0;
                  switch (v14) {
                     case ' ':
                        break;
                     case ',':
                        v12 = null;
                        break;
                     case '=':
                        v12 = v11;
                        v11 = v13;
                        break;
                     default:
                        v11 = v13;
                        if (v12 != null) {
                           if ("username".equalsIgnoreCase(v12)) {
                              v10.realm = v13;
                           } else if ("realm".equalsIgnoreCase(v12)) {
                              v10.nonce = v13;
                           } else if ("nonce".equalsIgnoreCase(v12)) {
                              v10.uri = v13;
                           } else if ("nc".equalsIgnoreCase(v12)) {
                              v10.qop = v13;
                           } else if ("cnonce".equalsIgnoreCase(v12)) {
                              v10.stringField = v13;
                           } else if ("qop".equalsIgnoreCase(v12)) {
                              v10.cnonce = v13;
                           } else if ("uri".equalsIgnoreCase(v12)) {
                              v10.response = v13;
                           } else if ("response".equalsIgnoreCase(v12)) {
                              v10.algorithm = v13;
                           }

                           v12 = null;
                        }
                  }
               }

               int var17 = this.validateNonce(v10, v7);
               if (var17 > 0) {
                  var var18 = this.createSession(v10.realm, v10, param1);
                  if (var18 != null) {
                     return new UserPrincipalFormatter(this.getPathParameterName(), var18);
                  }
               } else if (var17 == 0) {
                  v8 = true;
               }
            }

            if (!ApiRequestHandler.isOutputAllowed(v5)) {
               var var16 = v4.getContextPath();
               if (var16 == null) {
                  var16 = "/";
               }

               v5.setHeader(
                  HttpHeader.WWW_AUTHENTICATE.getHeaderName(),
                  "Digest realm=\""
                     + this.loginService.getId()
                     + "\", domain=\""
                     + var16
                     + "\", nonce=\""
                     + this.createNonce(v7)
                     + "\", algorithm=MD5, qop=\"auth\", stale="
                     + v8
               );
               v5.sendError(401);
               return null;
            } else {
               return null;
            }
         } catch (IOException var15) {
            throw new ServletAuthenticationException(var15);
         }
      }
   }

    @Override
    public CredentialsProvider2 createSession(String param1, Object param2, ServletRequest param3) {
        DigestCredential v4 = (DigestCredential)param2;
        return !Objects.equals(v4.nonce, this.loginService.getId()) ? null : super.createSession(param1, param2, param3);
    }

    public String createNonce(Request param1) {
        NonceEntry v3;
        do {
            byte[] v2 = new byte[24];
            this.random.nextBytes(v2);
            v3 = new NonceEntry(Base64.getEncoder().encodeToString(v2), param1.getTimeStamp(), this.getMaxNonceCount());
        } while (this.nonceMap.putIfAbsent(v3.nonce, v3) != null);
        this.nonceQueue.add(v3);
        return v3.nonce;
    }

    private final int validateNonce(DigestCredential param1, Request param2) {
        long v3 = param2.getTimeStamp() - this.getMaxNonceAge();
        NonceEntry v5 = this.nonceQueue.peek();
        while (v5 != null && v5.timestamp < v3) {
            this.nonceQueue.remove(v5);
            this.nonceMap.remove(v5.nonce);
            v5 = this.nonceQueue.peek();
        }
        try {
            NonceEntry var10 = this.nonceMap.get(param1.uri);
            if (var10 == null) {
                return 0;
            }
            long v6 = Long.parseLong(param1.qop, 16);
            if (v6 >= (long)this.maxNonceCount) {
                return 0;
            }
            return var10.markNonceUsed((int)v6) ? -1 : 1;
        }
        catch (Exception var9) {
            logger.fatal(var9);
            return -1;
        }
    }

    private static class DigestCredential
    extends Credential {
        private static final long serialVersionUID = -2484639019549527724L;
        public final String userName;
        public String realm = "";
        public String nonce = "";
        public String uri = "";
        public String qop = "";
        public String stringField = "";
        public String cnonce = "";
        public String response = "";
        public String algorithm = "";

        public DigestCredential(String param1) {
            this.userName = param1;
        }

        @Override
        public String toString() {
            return this.realm + "," + this.algorithm;
        }
    }

    private static class NonceEntry {
        public final String nonce;
        public final long timestamp;
        public final BitSet usedSlots;

        public NonceEntry(String param1, long param2, int param4) {
            this.nonce = param1;
            this.timestamp = param2;
            this.usedSlots = new BitSet(param4);
        }

        public boolean markNonceUsed(int param1) {
            synchronized (this) {
                if (param1 >= this.usedSlots.size()) {
                    return true;
                }
                boolean v3 = this.usedSlots.get(param1);
                this.usedSlots.set(param1);
                return v3;
            }
        }
    }
}
