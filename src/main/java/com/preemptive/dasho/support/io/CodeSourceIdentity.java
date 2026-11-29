package com.preemptive.dasho.support.io;

import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.http.server.ResourceLoader;
import com.preemptive.dasho.support.text.StringCache;
import java.net.InetAddress;
import java.security.cert.X509Certificate;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.naming.ldap.LdapName;
import javax.naming.ldap.Rdn;

public class CodeSourceIdentity {
    private static final Logger log = ResourceLoader.getLogger(CodeSourceIdentity.class);
    private final X509Certificate certificate;
    private final String hostName;
    private final Set<String> addresses = new LinkedHashSet<String>();
    private final Set<String> permissions = new LinkedHashSet<String>();
    private final Set<InetAddress> roles = new LinkedHashSet<InetAddress>();

    public static boolean matchesCertificate(X509Certificate param0) {
        boolean[] v1 = param0.getKeyUsage();
        if (v1 == null || v1.length <= 5) {
            return false;
        }
        return v1[5];
    }

   public CodeSourceIdentity(String param1, X509Certificate param2) {
      this.hostName = param1;
      this.certificate = param2;

      try {
         var v3 = param2.getSubjectAlternativeNames();
         if (v3 != null) {
            for (List<?> v5 : v3) {
               var v6 = ((Number)v5.get(0)).intValue();
               switch (v6) {
                  case 2:
                     var var12 = v5.get(1).toString();
                     if (log.isDebugEnabled()) {
                        log.debug("Certificate alias={} SAN dns={} in {}", param1, var12, this);
                     }

                     this.setHostName(var12);
                     break;
                  case 7:
                     var v7 = v5.get(1).toString();
                     if (log.isDebugEnabled()) {
                        log.debug("Certificate alias={} SAN ip={} in {}", param1, v7, this);
                     }

                     this.addPermission(v7);
               }
            }
         }

         var var9 = new LdapName(param2.getSubjectX500Principal().getName("RFC2253"));

         for (Rdn var11 : var9.getRdns()) {
            if (var11.getType().equalsIgnoreCase("CN")) {
               var var13 = var11.getValue().toString();
               if (log.isDebugEnabled()) {
                  log.debug("Certificate CN alias={} CN={} in {}", param1, var13, this);
               }

               this.setHostName(var13);
            }
         }
      } catch (Exception var8) {
         throw new IllegalArgumentException(var8);
      }
   }

    public void setHostName(String param1) {
        if (param1 != null) {
            if (!(param1 = StringCache.toLowerCase(param1)).startsWith("*.")) {
                this.addresses.add(param1);
            } else {
                this.permissions.add(param1.substring(2));
            }
        }
    }

    private final void addPermission(String param1) {
        InetAddress v2 = this.resolveAddress(param1);
        if (v2 != null) {
            this.roles.add(v2);
        }
    }

    private final InetAddress resolveAddress(String param1) {
        InetAddress inetAddress;
        try {
            inetAddress = InetAddress.getByName(param1);
        }
        catch (Throwable v2) {
            log.fatal(v2);
            return null;
        }
        return inetAddress;
    }

    public String getHostName() {
        return this.hostName;
    }

    public Set<String> getPermissions() {
        return Collections.unmodifiableSet(this.addresses);
    }

    public Set<String> getRoles() {
        return Collections.unmodifiableSet(this.permissions);
    }

    public boolean hasPermission(String param1) {
        if (!this.addresses.contains(param1 = StringCache.toLowerCase(param1)) && !this.permissions.contains(param1)) {
            Object v3;
            int v2 = param1.indexOf(46);
            if (v2 >= 0 && this.permissions.contains(v3 = param1.substring(v2 + 1))) {
                return true;
            }
            if (CodeSourceIdentity.matchesRole(param1) && (v3 = this.resolveAddress(param1)) != null) {
                return this.roles.contains(v3);
            }
        } else {
            return true;
        }
        return false;
    }

    private static boolean matchesRole(String param0) {
        return param0.matches("[0-9\\.]+") || param0.matches("[0-9a-fA-F:\\[\\]]+") && CodeSourceIdentity.matchesAddress(param0);
    }

    private static boolean matchesAddress(String param0) {
        int v1 = param0.indexOf(58);
        if (v1 >= 0) {
            v1 = param0.indexOf(58, v1 + 1);
        }
        if (v1 <= 0) return false;
        return true;
    }

    public String toString() {
        return String.format("%s@%x(%s,h=%s,a=%s,w=%s)", this.getClass().getSimpleName(), this.hashCode(), this.hostName, this.addresses, this.roles, this.permissions);
    }
}
