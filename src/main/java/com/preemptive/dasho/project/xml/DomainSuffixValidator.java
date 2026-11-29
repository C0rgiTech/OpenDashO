package com.preemptive.dasho.project.xml;

import com.preemptive.dasho.support.http.DefaultHostnameVerifier;
import com.preemptive.dasho.support.text.IpAddressFormat;
import com.preemptive.dasho.support.logging.ProgressEventListener;
import com.preemptive.dasho.bytecode.analysis.TypeResolverRegistry;
import com.preemptive.dasho.bytecode.model.TypedStringValue;
import com.preemptive.dasho.support.http.X509HostnameVerifier;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLSession;
import javax.security.auth.x500.X500Principal;

@Deprecated
public abstract class DomainSuffixValidator
implements X509HostnameVerifier {
    private final ProgressEventListener publicSuffixList = TypeResolverRegistry.getResolver(this.getClass());
    public static final String[] LOCAL_TLDS = new String[]{"ac", "co", "com", "ed", "edu", "go", "gouv", "gov", "info", "lg", "ne", "net", "or", "org"};

    @Override
    public final boolean verify(String param1, SSLSession param2) {
        try {
            Certificate[] v3 = param2.getPeerCertificates();
            X509Certificate v4 = (X509Certificate)v3[0];
            this.matchCertificateDomain(param1, v4);
            return true;
        }
        catch (SSLException v3) {
            if (!this.publicSuffixList.isProcessRunning()) return false;
            this.publicSuffixList.processFailure(v3.getMessage(), v3);
            return false;
        }
    }

    public final void matchCertificateDomain(String param1, X509Certificate param2) throws SSLException {
        String[] stringArray;
        String v6;
        java.util.Iterator<TypedStringValue> v5;
        List<TypedStringValue> v3 = DefaultHostnameVerifier.getSubjectAltNames(param2);
        ArrayList<String> v4 = new ArrayList<String>();
        if (!IpAddressFormat.isIPv4Address(param1) && !IpAddressFormat.isIPv6Address(param1)) {
            v5 = v3.iterator();
            while (v5.hasNext()) {
                TypedStringValue v6t = v5.next();
                if (v6t.getTypeCode() != 2) continue;
                v4.add(v6t.getValue());
            }
        } else {
            v5 = v3.iterator();
            while (v5.hasNext()) {
                TypedStringValue v6t = v5.next();
                if (v6t.getTypeCode() != 7) continue;
                v4.add(v6t.getValue());
            }
        }
        if ((v6 = DefaultHostnameVerifier.extractCommonName(param2.getSubjectX500Principal().getName("RFC2253"))) != null) {
            String[] stringArray2 = new String[1];
            stringArray = stringArray2;
            stringArray2[0] = v6;
        } else {
            stringArray = null;
        }
        this.verify(param1, stringArray, v4 != null && !v4.isEmpty() ? v4.toArray(new String[v4.size()]) : null);
    }

   public final void match(String param1, String[] param2, String[] param3, boolean param4) throws SSLException {
      var v5 = param2 != null && param2.length > 0 ? param2[0] : null;
      var v6 = param3 != null && param3.length > 0 ? Arrays.asList(param3) : null;
      var v7 = IpAddressFormat.isIPv6Address(param1) ? DefaultHostnameVerifier.normalizeAddress(param1.toLowerCase(Locale.ROOT)) : param1;
      if (v6 != null) {
         for (String v9 : v6) {
            String v10 = IpAddressFormat.isIPv6Address(v9) ? DefaultHostnameVerifier.normalizeAddress(v9) : v9;
            if (matches(v7, v10, param4)) {
               return;
            }
         }

         throw new SSLException("Certificate for <" + param1 + "> doesn't match any " + "of the subject alternative names: " + v6);
      } else if (v5 != null) {
         var v8 = IpAddressFormat.isIPv6Address(v5) ? DefaultHostnameVerifier.normalizeAddress(v5) : v5;
         if (!matches(v7, v8, param4)) {
            throw new SSLException("Certificate for <" + param1 + "> doesn't match " + "common name of the certificate subject: " + v5);
         }
      } else {
         throw new SSLException("Certificate subject for <" + param1 + "> doesn't contain " + "a common name and does not have alternative names");
      }
   }

    private static boolean matches(String param0, String param1, boolean param2) {
        boolean v11;
        if (param0 == null) {
            return false;
        }
        String v3 = param0.toLowerCase(Locale.ROOT);
        String v4 = param1.toLowerCase(Locale.ROOT);
        String[] v5 = v4.split("\\.");
        boolean v6 = v5.length >= 3 && v5[0].endsWith("*") && (!param2 || DomainSuffixValidator.matchesAnyDomain(v5));
        if (!v6) return v3.equals(v4);
        String v7 = v5[0];
        if (v7.length() <= 1) {
            v11 = v3.endsWith(v4.substring(1));
        } else {
            String v8 = v7.substring(0, v7.length() - 1);
            String v9 = v4.substring(v7.length());
            String v10 = v3.substring(v8.length());
            if (!v3.startsWith(v8)) return false;
            if (!v10.endsWith(v9)) return false;
            boolean bl = true;
            v11 = bl;
        }
        if (!v11) return false;
        if (!param2) return true;
        if (DomainSuffixValidator.getRuleIndex(v3) == DomainSuffixValidator.getRuleIndex(v4)) return true;
        return false;
    }

    private static boolean matchesAnyDomain(String[] param0) {
        if (param0.length != 3) return true;
        if (param0[2].length() != 2) {
            return true;
        }
        if (Arrays.binarySearch(LOCAL_TLDS, param0[1]) >= 0) return false;
        return true;
    }

    public static int getRuleIndex(String param0) {
        int v1 = 0;
        int v2 = 0;
        while (true) {
            if (v2 < param0.length()) {
                if (param0.charAt(v2) == '.') {
                    ++v1;
                }
            } else {
                return v1;
            }
            ++v2;
        }
    }

    static {
        Arrays.sort(LOCAL_TLDS);
    }
}
