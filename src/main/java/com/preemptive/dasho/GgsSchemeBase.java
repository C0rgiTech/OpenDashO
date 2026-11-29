package com.preemptive.dasho;

import com.preemptive.dasho.AbstractNamedElement;
import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.AuthSchemeHeaderParser;
import com.preemptive.dasho.AuthenticationException;
import com.preemptive.dasho.Base64;
import com.preemptive.dasho.BasicHeader2;
import com.preemptive.dasho.ConfigurationException;
import com.preemptive.dasho.Credentials2;
import com.preemptive.dasho.GrowableCharBuffer;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.HttpRouteImpl;
import com.preemptive.dasho.KerberosCredentials;
import com.preemptive.dasho.ProgressEventListener;
import com.preemptive.dasho.TypeResolverRegistry;
import java.net.InetAddress;
import java.net.UnknownHostException;
import org.ietf.jgss.GSSContext;
import org.ietf.jgss.GSSCredential;
import org.ietf.jgss.GSSException;
import org.ietf.jgss.GSSManager;
import org.ietf.jgss.GSSName;
import org.ietf.jgss.Oid;

public abstract class GgsSchemeBase
extends AuthSchemeHeaderParser {
    private final ProgressEventListener gssManagerProvider = TypeResolverRegistry.getResolver(this.getClass());
    private final Base64 base64 = new Base64(0);
    private final boolean connectionBased;
    private final boolean contextEstablished;
    private GssState state;
    private byte[] token;

    public GgsSchemeBase(boolean param1, boolean param2) {
        this.connectionBased = param1;
        this.contextEstablished = param2;
        this.state = GssState.UNINITIATED;
    }

    public GgsSchemeBase() {
        this(true, true);
    }

    public GSSManager getGssManager() {
        return GSSManager.getInstance();
    }

    public byte[] createGssContext(byte[] param1, Oid param2, String param3, Credentials2 param4) throws GSSException {
        byte[] byArray;
        GSSManager v5 = this.getGssManager();
        GSSName v6 = v5.createName("HTTP@" + param3, GSSName.NT_HOSTBASED_SERVICE);
        GSSCredential v7 = param4 instanceof KerberosCredentials ? ((KerberosCredentials)param4).getGssCredential() : null;
        GSSContext v8 = this.createContext(v5, param2, v6, v7);
        if (param1 == null) {
            byArray = v8.initSecContext(new byte[0], 0, 0);
            return byArray;
        }
        byArray = v8.initSecContext(param1, 0, param1.length);
        return byArray;
    }

    public final GSSContext createContext(GSSManager param1, Oid param2, GSSName param3, GSSCredential param4) throws GSSException {
        GSSContext v5 = param1.createContext(param3.canonicalize(param2), param2, param4, 0);
        v5.requestMutualAuth(true);
        return v5;
    }

    @Deprecated
    public byte[] encodeToken(byte[] param1, String param2) throws GSSException {
        return null;
    }

    public byte[] decodeToken(byte[] param1, String param2, Credentials2 param3) throws GSSException {
        return this.encodeToken(param1, param2);
    }

    @Override
    public boolean isComplete() {
        if (this.state == GssState.TOKEN_GENERATED) return true;
        if (this.state != GssState.FAILED) return false;
        return true;
    }

    @Override
    @Deprecated
    public AttributeValue authenticate(Credentials2 param1, HttpResponse3 param2) throws AbstractNamedElement {
        return this.authenticateWithContext(param1, param2, null);
    }

    @Override
   public AttributeValue authenticateWithContext(Credentials2 param1, HttpResponse3 param2, HttpContext param3) throws AbstractNamedElement {
      ArgumentAssertions.checkNotNull(param2, "HTTP request");
      switch (this.state) {
         case UNINITIATED:
            throw new AbstractNamedElement(this.getSchemeName() + " authentication has not been initiated");
         case FAILED:
            throw new AbstractNamedElement(this.getSchemeName() + " authentication has failed");
         case CHALLENGE_RECEIVED:
            try {
               var v4 = (HttpRouteImpl)param3.getAttribute("http.route");
               if (v4 == null) {
                  throw new AbstractNamedElement("Connection route is not available");
               } else {
                  HostPort2 v5;
                  if (this.isProxy()) {
                     v5 = v4.getLocalHost();
                     if (v5 == null) {
                        v5 = v4.getHost();
                     }
                  } else {
                     v5 = v4.getHost();
                  }

                  var v6 = v5.getHost();
                  if (this.contextEstablished) {
                     try {
                        v6 = this.stripPrefix(v6);
                     } catch (UnknownHostException var8) {
                     }
                  }

                  String v7;
                  if (this.connectionBased) {
                     v7 = v6;
                  } else {
                     v7 = v6 + ":" + v5.getPort();
                  }

                  if (this.gssManagerProvider.isProcessRunning()) {
                     this.gssManagerProvider.processData("init " + v7);
                  }

                  this.token = this.decodeToken(this.token, v7, param1);
                  this.state = GgsSchemeBase.GssState.TOKEN_GENERATED;
               }
            } catch (GSSException var9) {
               this.state = GgsSchemeBase.GssState.FAILED;
               if (var9.getMajor() != 9 && var9.getMajor() != 8) {
                  if (var9.getMajor() == 13) {
                     throw new ConfigurationException(var9.getMessage(), var9);
                  }

                  if (var9.getMajor() != 10 && var9.getMajor() != 19 && var9.getMajor() != 20) {
                     throw new AbstractNamedElement(var9.getMessage());
                  }

                  throw new AbstractNamedElement(var9.getMessage(), var9);
               }

               throw new ConfigurationException(var9.getMessage(), var9);
            }
         case TOKEN_GENERATED:
            var var10 = new String(this.base64.decodeBytes(this.token));
            if (this.gssManagerProvider.isProcessRunning()) {
               this.gssManagerProvider.processData("Sending response '" + var10 + "' back to the auth server");
            }

            var var11 = new GrowableCharBuffer(32);
            if (this.isProxy()) {
               var11.appendString("Proxy-Authorization");
            } else {
               var11.appendString("Authorization");
            }

            var11.appendString(": Negotiate ");
            var11.appendString(var10);
            return new BasicHeader2(var11);
         default:
            throw new IllegalStateException("Illegal state: " + this.state);
      }
   }

    @Override
    public void parseChallengeElement(GrowableCharBuffer param1, int param2, int param3) throws AuthenticationException {
        String v4 = param1.subSequence(param2, param3);
        if (this.gssManagerProvider.isProcessRunning()) {
            this.gssManagerProvider.processData("Received challenge '" + v4 + "' from the auth server");
        }
        if (this.state != GssState.UNINITIATED) {
            this.gssManagerProvider.processData("Authentication already attempted");
            this.state = GssState.FAILED;
            return;
        }
        this.token = Base64.encodeBase64(v4.getBytes());
        this.state = GssState.CHALLENGE_RECEIVED;
    }

   private final String stripPrefix(String param1) throws UnknownHostException {
      var v2 = InetAddress.getByName(param1);
      var v3 = v2.getCanonicalHostName();
      return v2.getHostAddress().contentEquals(v3) ? param1 : v3;
   }

    public static enum GssState {
        UNINITIATED,
        CHALLENGE_RECEIVED,
        TOKEN_GENERATED,
        FAILED;

    }
}

