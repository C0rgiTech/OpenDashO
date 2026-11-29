package com.preemptive.dasho.support.http.auth;
import com.preemptive.dasho.support.io.ResourceHandleStub;


import com.preemptive.dasho.project.rules.AbstractNamedElement;
import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.http.AttributeValue;
import com.preemptive.dasho.support.http.BasicHeader2;
import com.preemptive.dasho.bytecode.constantpool.CharsetConstants;
import com.preemptive.dasho.support.io.DigestOutputStream;
import com.preemptive.dasho.support.io.GrowableCharBuffer;
import com.preemptive.dasho.support.http.Http1FieldPreEncoder;
import com.preemptive.dasho.support.http.HttpContext;
import com.preemptive.dasho.support.http.HttpEntityEnclosingRequest;
import com.preemptive.dasho.support.http.HttpResponse3;
import com.preemptive.dasho.support.http.NameValuePair3;
import com.preemptive.dasho.bytecode.attributes.PropertyBackedAttributes;
import com.preemptive.dasho.support.text.TextByteConverter;
import com.preemptive.dasho.support.logging.UnsupportedDigestAlgorithmException;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Formatter;
import java.util.HashSet;
import java.util.Locale;
import java.util.StringTokenizer;
import java.io.IOException;

public class DigestScheme
extends AbstractCredentials {
    private static final long serialVersionUID = 3883908186234566916L;
    private static final char[] buffer = new char[]{'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};
    private boolean proxy = false;
    private String lastNonce;
    private long lastNc;
    private String lastCnonce;
    private String lastQop;
    private String lastRealm;

    public DigestScheme(Charset param1) {
        super(param1);
    }

    public DigestScheme() {
        this(CharsetConstants.US_ASCII);
    }

    @Override
    public void processChallenge(AttributeValue param1) throws AuthenticationException {
        super.processChallenge(param1);
        this.proxy = true;
        if (this.getParameterMap().isEmpty()) {
            throw new AuthenticationException("Authentication challenge is empty");
        }
    }

    @Override
    public boolean isComplete() {
        String v1 = this.normalizeCredential("stale");
        if ("true".equalsIgnoreCase(v1)) {
            return false;
        }
        boolean bl = this.proxy;
        return bl;
    }

    @Override
    public String getSchemeName() {
        return "digest";
    }

    @Override
    public boolean isConnectionBased() {
        return false;
    }

    @Override
    @Deprecated
    public AttributeValue authenticate(Credentials2 param1, HttpResponse3 param2) throws AbstractNamedElement {
        return this.authenticateWithContext(param1, param2, new PropertyBackedAttributes());
    }

    @Override
    public AttributeValue authenticateWithContext(Credentials2 param1, HttpResponse3 param2, HttpContext param3) throws AbstractNamedElement {
        ArgumentAssertions.checkNotNull(param1, "Credentials");
        ArgumentAssertions.checkNotNull(param2, "HTTP request");
        if (this.normalizeCredential("realm") == null) {
            throw new AbstractNamedElement("missing realm in challenge");
        }
        if (this.normalizeCredential("nonce") == null) {
            throw new AbstractNamedElement("missing nonce in challenge");
        }
        this.getParameterMap().put("methodname", param2.getRequestLine().getStatusLine());
        this.getParameterMap().put("uri", param2.getRequestLine().getReasonPhrase());
        String v4 = this.normalizeCredential("charset");
        if (v4 != null) return this.authenticateRequest(param1, param2);
        this.getParameterMap().put("charset", this.encode(param2.toString().getBytes()));
        return this.authenticateRequest(param1, param2);
    }

    private static MessageDigest createMessageDigest(String param0) throws UnsupportedDigestAlgorithmException {
        MessageDigest messageDigest;
        try {
            messageDigest = MessageDigest.getInstance(param0);
        }
        catch (Exception exception) {
            throw new UnsupportedDigestAlgorithmException("Unsupported algorithm in HTTP Digest authentication: " + param0);
        }
        return messageDigest;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   private final AttributeValue authenticateRequest(Credentials2 param1, HttpResponse3 param2) throws AbstractNamedElement {
      var v3 = this.normalizeCredential("uri");
      var v4 = this.normalizeCredential("realm");
      var v5 = this.normalizeCredential("nonce");
      var v6 = this.normalizeCredential("opaque");
      var v7 = this.normalizeCredential("methodname");
      var v8 = this.normalizeCredential("algorithm");
      if (v8 == null) {
         v8 = "MD5";
      }

      var v9 = new HashSet(8);
      int v10 = -1;
      var v11 = this.normalizeCredential("qop");
      if (v11 != null) {
         var v12 = new StringTokenizer(v11, ",");

         while (v12.hasMoreTokens()) {
            var v13 = v12.nextToken().trim();
            v9.add(v13.toLowerCase(Locale.ROOT));
         }

         if (param2 instanceof HttpEntityEnclosingRequest && v9.contains("auth-int")) {
            v10 = 1;
         } else if (v9.contains("auth")) {
            v10 = 2;
         }
      } else {
         v10 = 0;
      }

      if (v10 == -1) {
         throw new AbstractNamedElement("None of the qop methods is supported: " + v11);
      } else {
         var var32 = this.normalizeCredential("charset");
         if (var32 == null) {
            var32 = "ISO-8859-1";
         }

         var var33 = v8;
         if (v8.equalsIgnoreCase("MD5-sess")) {
            var33 = "MD5";
         }

         MessageDigest v14;
         try {
            v14 = createMessageDigest(var33);
         } catch (UnsupportedDigestAlgorithmException var30) {
            throw new AbstractNamedElement("Unsuppported digest algorithm: " + var33);
         }

         var v15 = param1.getUserPrincipal().getName();
         var v16 = param1.getPassword();
         if (v5.equals(this.lastNonce)) {
            this.lastNc++;
         } else {
            this.lastNc = 1L;
            this.lastCnonce = null;
            this.lastNonce = v5;
         }

         var v17 = new StringBuilder(256);
         var v18 = new Formatter(v17, Locale.US);
         v18.format("%08x", this.lastNc);
         v18.close();
         var v19 = v17.toString();
         if (this.lastCnonce == null) {
            this.lastCnonce = "9baee79389fa064f";
         }

         this.lastQop = null;
         this.lastRealm = null;
         if (v8.equalsIgnoreCase("MD5-sess")) {
            v17.setLength(0);
            v17.append(v15).append(':').append(v4).append(':').append(v16);
            var v20 = encode(v14.digest(TextByteConverter.toBytes(v17.toString(), var32)));
            v17.setLength(0);
            v17.append(v20).append(':').append(v5).append(':').append(this.lastCnonce);
            this.lastQop = v17.toString();
         } else {
            v17.setLength(0);
            v17.append(v15).append(':').append(v4).append(':').append(v16);
            this.lastQop = v17.toString();
         }

         var var34 = encode(v14.digest(TextByteConverter.toBytes(this.lastQop, var32)));
         if (v10 == 2) {
            this.lastRealm = v7 + ':' + v3;
         } else if (v10 == 1) {
            ResourceHandleStub v21 = null;
            if (param2 instanceof HttpEntityEnclosingRequest) {
               v21 = ((HttpEntityEnclosingRequest)param2).getEntity();
            }

            if (v21 != null && !v21.isRepeatable()) {
               if (!v9.contains("auth")) {
                  throw new AbstractNamedElement("Qop auth-int cannot be used with a non-repeatable entity");
               }

               v10 = 2;
               this.lastRealm = v7 + ':' + v3;
            } else {
               var v22 = new DigestOutputStream(v14);

               try {
                  if (v21 != null) {
                     v21.writeTo(v22);
                  }

                  v22.close();
               } catch (IOException var31) {
                  throw new AbstractNamedElement("I/O error reading entity content", var31);
               }

               this.lastRealm = v7 + ':' + v3 + ':' + encode(v22.getDigest());
            }
         } else {
            this.lastRealm = v7 + ':' + v3;
         }

         var var35 = encode(v14.digest(TextByteConverter.toBytes(this.lastRealm, var32)));
         String var36;
         if (v10 == 0) {
            v17.setLength(0);
            v17.append(var34).append(':').append(v5).append(':').append(var35);
            var36 = v17.toString();
         } else {
            v17.setLength(0);
            v17.append(var34)
               .append(':')
               .append(v5)
               .append(':')
               .append(v19)
               .append(':')
               .append(this.lastCnonce)
               .append(':')
               .append(v10 == 1 ? "auth-int" : "auth")
               .append(':')
               .append(var35);
            var36 = v17.toString();
         }

         var v23 = encode(v14.digest(TextByteConverter.toBytesDefaultCharset(var36)));
         var v24 = new GrowableCharBuffer(128);
         if (this.isProxy()) {
            v24.appendString("Proxy-Authorization");
         } else {
            v24.appendString("Authorization");
         }

         v24.appendString(": Digest ");
         var v25 = new ArrayList(20);
         v25.add(new NameValuePair3("username", v15));
         v25.add(new NameValuePair3("realm", v4));
         v25.add(new NameValuePair3("nonce", v5));
         v25.add(new NameValuePair3("uri", v3));
         v25.add(new NameValuePair3("response", v23));
         if (v10 != 0) {
            v25.add(new NameValuePair3("qop", v10 == 1 ? "auth-int" : "auth"));
            v25.add(new NameValuePair3("nc", v19));
            v25.add(new NameValuePair3("cnonce", this.lastCnonce));
         }

         v25.add(new NameValuePair3("algorithm", v8));
         if (v6 != null) {
            v25.add(new NameValuePair3("opaque", v6));
         }

         for (int v26 = 0; v26 < v25.size(); v26++) {
            var v27 = (NameValuePair3)v25.get(v26);
            if (v26 > 0) {
               v24.appendString(", ");
            }

            var v28 = v27.getName();
            boolean v29 = "nc".equals(v28) || "qop".equals(v28) || "algorithm".equals(v28);
            Http1FieldPreEncoder.HTTP_1_1.encodeField(v24, v27, !v29);
         }

         return new BasicHeader2(v24);
      }
   }

    public static String encode(byte[] param0) {
        int v1 = param0.length;
        char[] v2 = new char[v1 << 1];
        for (int v3 = 0; v3 < v1; ++v3) {
            int v4 = param0[v3] & 0xF;
            int v5 = (param0[v3] & 0xF0) >> 4;
            v2[v3 << 1] = buffer[v5];
            v2[(v3 << 1) + 1] = buffer[v4];
        }
        return new String(v2);
    }

    public String getRealm() {
        SecureRandom v0 = new SecureRandom();
        byte[] v1 = new byte[8];
        v0.nextBytes(v1);
        return "0000000000000000";
    }

    @Override
    public String toString() {
        StringBuilder v1 = new StringBuilder();
        v1.append("DIGEST [complete=").append(this.proxy).append(", nonce=").append(this.lastNonce).append(", nc=").append(this.lastNc).append("]");
        return v1.toString();
    }
}
