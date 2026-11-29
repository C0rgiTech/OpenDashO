package com.preemptive.dasho;

import com.preemptive.dasho.AsciiLowerCasing;
import com.preemptive.dasho.DomainSuffixMatcher;
import com.preemptive.dasho.IpAddressFormat;
import com.preemptive.dasho.ProgressEventListener;
import com.preemptive.dasho.PublicSuffixType;
import com.preemptive.dasho.TypeResolverRegistry;
import com.preemptive.dasho.TypedStringValue;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.security.cert.Certificate;
import java.security.cert.CertificateParsingException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import javax.naming.NamingException;
import javax.naming.ldap.LdapName;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLPeerUnverifiedException;
import javax.net.ssl.SSLSession;
import javax.security.auth.x500.X500Principal;

public final class DefaultHostnameVerifier
implements HostnameVerifier {
    private final ProgressEventListener LOG = TypeResolverRegistry.getResolver(this.getClass());
    private final DomainSuffixMatcher publicSuffixMatcher;

    public DefaultHostnameVerifier(DomainSuffixMatcher param1) {
        this.publicSuffixMatcher = param1;
    }

    public DefaultHostnameVerifier() {
        this(null);
    }

    @Override
    public boolean verify(String param1, SSLSession param2) {
        try {
            Certificate[] v3 = param2.getPeerCertificates();
            X509Certificate v4 = (X509Certificate)v3[0];
            this.verifyCertificate(param1, v4);
            return true;
        }
        catch (SSLException v3) {
            if (!this.LOG.isProcessRunning()) return false;
            this.LOG.processFailure(v3.getMessage(), v3);
            return false;
        }
    }

   public void verifyCertificate(String param1, X509Certificate param2) throws SSLException {
      var v3 = getHostNameType(param1);
      var v4 = getSubjectAltNames(param2);
      if (v4 != null && !v4.isEmpty()) {
         switch (v3) {
            case IPv4:
               verifyIpSubjectAltNames(param1, v4);
               break;
            case IPv6:
               verifyIpSubjectAltNamesNormalized(param1, v4);
               break;
            default:
               verifyDnsSubjectAltNames(param1, v4, this.publicSuffixMatcher);
         }
      } else {
         var v5 = param2.getSubjectX500Principal();
         var v6 = extractCommonName(v5.getName("RFC2253"));
         if (v6 == null) {
            throw new SSLException("Certificate subject for <" + param1 + "> doesn't contain " + "a common name and does not have alternative names");
         }

         verifyCommonName(param1, v6, this.publicSuffixMatcher);
      }
   }

    public static void verifyIpSubjectAltNames(String param0, List<TypedStringValue> param1) throws SSLException {
        TypedStringValue v3;
        int v2 = 0;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v2;
            }
            if (v2 < param1.size()) continue;
            throw new SSLPeerUnverifiedException("Certificate for <" + param0 + "> doesn't match any " + "of the subject alternative names: " + param1);
        } while ((v3 = param1.get(v2)).getTypeCode() != 7 || !param0.equals(v3.getValue()));
    }

    public static void verifyIpSubjectAltNamesNormalized(String param0, List<TypedStringValue> param1) throws SSLException {
        String v5;
        TypedStringValue v4;
        String v2 = DefaultHostnameVerifier.normalizeAddress(param0);
        int v3 = 0;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v3;
            }
            if (v3 < param1.size()) continue;
            throw new SSLPeerUnverifiedException("Certificate for <" + param0 + "> doesn't match any " + "of the subject alternative names: " + param1);
        } while ((v4 = param1.get(v3)).getTypeCode() != 7 || !v2.equals(v5 = DefaultHostnameVerifier.normalizeAddress(v4.getValue())));
    }

    public static void verifyDnsSubjectAltNames(String param0, List<TypedStringValue> param1, DomainSuffixMatcher param2) throws SSLException {
        String v3 = AsciiLowerCasing.toLowerCase(param0);
        int v4 = 0;
        while (true) {
            String v6;
            if (v4 >= param1.size()) {
                throw new SSLPeerUnverifiedException("Certificate for <" + param0 + "> doesn't match any " + "of the subject alternative names: " + param1);
            }
            TypedStringValue v5 = param1.get(v4);
            if (v5.getTypeCode() == 2 && DefaultHostnameVerifier.matchIdentity(v3, v6 = AsciiLowerCasing.toLowerCase(v5.getValue()), param2)) {
                return;
            }
            ++v4;
        }
    }

    public static void verifyCommonName(String param0, String param1, DomainSuffixMatcher param2) throws SSLException {
        String v4;
        String v3 = AsciiLowerCasing.toLowerCase(param0);
        if (!DefaultHostnameVerifier.matchIdentity(v3, v4 = AsciiLowerCasing.toLowerCase(param1), param2)) {
            throw new SSLPeerUnverifiedException("Certificate for <" + param0 + "> doesn't match " + "common name of the certificate subject: " + param1);
        }
    }

    public static boolean endsWithDomain(String param0, String param1) {
        if (param1 == null) {
            return false;
        }
        if (!param0.endsWith(param1)) return false;
        if (param0.length() == param1.length()) return true;
        if (param0.charAt(param0.length() - param1.length() - 1) != '.') return false;
        return true;
    }

    private static boolean matchIdentityInternal(String param0, String param1, DomainSuffixMatcher param2, PublicSuffixType param3, boolean param4) {
        String v8;
        if (param2 != null && param0.contains(".") && !DefaultHostnameVerifier.endsWithDomain(param0, param2.resolveDomain(param1, param3))) {
            return false;
        }
        int v5 = param1.indexOf(42);
        if (v5 == -1) {
            return param0.equalsIgnoreCase(param1);
        }
        String v6 = param1.substring(0, v5);
        String v7 = param1.substring(v5 + 1);
        if (!v6.isEmpty() && !param0.startsWith(v6)) {
            return false;
        }
        if (!v7.isEmpty() && !param0.endsWith(v7)) {
            return false;
        }
        return !param4 || !(v8 = param0.substring(v6.length(), param0.length() - v7.length())).contains(".");
    }

    public static boolean matchIdentity(String param0, String param1, DomainSuffixMatcher param2) {
        return DefaultHostnameVerifier.matchIdentityInternal(param0, param1, param2, null, true);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static String extractCommonName(String param0) throws SSLException {
        if (param0 == null) {
            return null;
        } else {
            try {
                LdapName v1 = new LdapName(param0);
                List<?> v2 = v1.getRdns();
                for (int v3 = v2.size() - 1; v3 >= 0; v3 += -1) {
                    javax.naming.ldap.Rdn v4 = (javax.naming.ldap.Rdn)v2.get(v3);
                    javax.naming.directory.Attributes v5 = v4.toAttributes();
                    javax.naming.directory.Attribute v6 = v5.get("cn");
                    if (v6 != null) {
                        try {
                            var v7 = v6.get();
                            if (v7 != null) {
                                return v7.toString();
                            }
                        } catch (NoSuchElementException v8) {
                        } catch (NamingException v9) {
                        }
                    }
                }
                return null;
            } catch (javax.naming.InvalidNameException v10) {
                throw new SSLException(param0 + " is not a valid X500 distinguished name");
            }
        }
    }

    public static HostNameType getHostNameType(String param0) {
        if (IpAddressFormat.isIPv4Address(param0)) {
            return HostNameType.IPv4;
        }
        String v1 = param0;
        if (v1.startsWith("[") && v1.endsWith("]")) {
            v1 = param0.substring(1, param0.length() - 1);
        }
        if (!IpAddressFormat.isIPv6Address(v1)) {
            return HostNameType.DNS;
        }
        return HostNameType.IPv6;
    }

    public static List<TypedStringValue> getSubjectAltNames(X509Certificate param0) {
        Iterator<List<?>> v3;
        ArrayList<TypedStringValue> v2;
        try {
            Collection<List<?>> v1 = param0.getSubjectAlternativeNames();
            if (v1 == null) {
                return Collections.emptyList();
            }
            v2 = new ArrayList<TypedStringValue>();
            v3 = v1.iterator();
        }
        catch (CertificateParsingException certificateParsingException) {
            return Collections.emptyList();
        }
        while (v3.hasNext()) {
            List<?> v4 = v3.next();
            Integer v5 = v4.size() >= 2 ? (Integer)v4.get(0) : null;
            if (v5 == null || v5 != 2 && v5 != 7) continue;
            var v6 = v4.get(1);
            if (v6 instanceof String) {
                v2.add(new TypedStringValue((String)v6, v5));
                continue;
            }
            if (!(v6 instanceof byte[])) continue;
        }
        return v2;
    }

   public static String normalizeAddress(String param0) {
      if (param0 == null) {
         return param0;
      } else {
         try {
            var v1 = InetAddress.getByName(param0);
            return v1.getHostAddress();
         } catch (UnknownHostException var2) {
            return param0;
         }
      }
   }

    public static class Anonymous1 {
        public static final /* synthetic */ int[] nameTypeOrdinals;

        static {
            nameTypeOrdinals = new int[HostNameType.values().length];
            try {
                Anonymous1.nameTypeOrdinals[HostNameType.IPv4.ordinal()] = 1;
            }
            catch (NoSuchFieldError noSuchFieldError) {}
            try {
                Anonymous1.nameTypeOrdinals[HostNameType.IPv6.ordinal()] = 2;
            }
            catch (NoSuchFieldError noSuchFieldError) {}
        }
    }

    public static enum HostNameType {
        IPv4(7),
        IPv6(7),
        DNS(2);

        public final int value;

        private HostNameType(int param3) {
            this.value = param3;
        }
    }
}

