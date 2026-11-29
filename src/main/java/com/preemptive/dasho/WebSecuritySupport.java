package com.preemptive.dasho;

import com.preemptive.dasho.Authentication;
import com.preemptive.dasho.ContextHandler;
import com.preemptive.dasho.CredentialsProvider2;
import com.preemptive.dasho.DumpRecord;
import com.preemptive.dasho.HttpConfiguration;
import com.preemptive.dasho.HttpResponse2;
import com.preemptive.dasho.JettyHttpServer;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.PropertyMap;
import com.preemptive.dasho.ProtectionLevel;
import com.preemptive.dasho.Request;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.RoleInfo;
import com.preemptive.dasho.SecurityConstraint;
import com.preemptive.dasho.ServletMappingRegistry;
import com.preemptive.dasho.ServletSecurityInfo;
import com.preemptive.dasho.URIUtil;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CopyOnWriteArraySet;
import javax.servlet.HttpConstraintElement;
import javax.servlet.HttpMethodConstraintElement;
import javax.servlet.ServletSecurityElement;
import javax.servlet.annotation.ServletSecurity;

public class WebSecuritySupport
extends Authentication
implements ServletMappingRegistry {
    private static final Logger log = ResourceLoader.getLogger(Authentication.class);
    private final List<ServletSecurityInfo> servletNames = new CopyOnWriteArrayList<ServletSecurityInfo>();
    private final List<ServletSecurityInfo> urlPatterns = new CopyOnWriteArrayList<ServletSecurityInfo>();
    private final Set<String> roleSet = new CopyOnWriteArraySet<String>();
    private final PropertyMap<Map<String, RoleInfo>> securityConfig = new PropertyMap();
    private boolean initialized = false;

    public static SecurityConstraint getServletSecurity() {
        return new SecurityConstraint();
    }

    public static SecurityConstraint createConstraint(String param0, HttpConstraintElement param1) {
        return WebSecuritySupport.createConstraintFromAnnotation(param0, param1.getRolesAllowed(), param1.getEmptyRoleSemantic(), param1.getTransportGuarantee());
    }

    public static SecurityConstraint createConstraintFromAnnotation(String param0, String[] param1, ServletSecurity.EmptyRoleSemantic param2, ServletSecurity.TransportGuarantee param3) {
        SecurityConstraint v4 = WebSecuritySupport.getServletSecurity();
        if (param1 == null || param1.length == 0) {
            if (param2.equals((Object)ServletSecurity.EmptyRoleSemantic.DENY)) {
                v4.setName(param0 + "-Deny");
                v4.setConstrained(true);
            } else {
                v4.setName(param0 + "-Permit");
                v4.setConstrained(false);
            }
        } else {
            v4.setConstrained(true);
            v4.setRoles(param1);
            v4.setName(param0 + "-RolesAllowed");
        }
        v4.setDataConstraint(param3.equals((Object)ServletSecurity.TransportGuarantee.CONFIDENTIAL) ? 2 : 0);
        return v4;
    }

    public static List<ServletSecurityInfo> createConstraints(String param0, String param1, ServletSecurityElement param2) {
        ArrayList<ServletSecurityInfo> v3 = new ArrayList<ServletSecurityInfo>();
        ServletSecurityInfo v4 = null;
        if (param2.getEmptyRoleSemantic() != ServletSecurity.EmptyRoleSemantic.PERMIT || param2.getRolesAllowed().length != 0 || param2.getTransportGuarantee() != ServletSecurity.TransportGuarantee.NONE) {
            SecurityConstraint v5 = WebSecuritySupport.createConstraint(param0, param2);
            v4 = new ServletSecurityInfo();
            v4.setTransportGuarantee(param1);
            v4.setEmptyRoleSemantic(v5);
            v3.add(v4);
        }
        ArrayList<String> v6 = new ArrayList<String>();
        Collection<HttpMethodConstraintElement> v7 = param2.getHttpMethodConstraints();
        if (v7 != null) {
            for (HttpMethodConstraintElement v9 : v7) {
                SecurityConstraint v10 = WebSecuritySupport.createConstraint(param0, v9);
                ServletSecurityInfo v11 = new ServletSecurityInfo();
                v11.setEmptyRoleSemantic(v10);
                v11.setTransportGuarantee(param1);
                if (v9.getMethodName() != null) {
                    v11.setUrlPattern(v9.getMethodName());
                    v6.add(v9.getMethodName());
                }
                v3.add(v11);
            }
        }
        if (v6.size() <= 0) return v3;
        if (v4 == null) return v3;
        v4.setRolesAllowed(v6.toArray(new String[0]));
        return v3;
    }

    @Override
    public Set<String> getMappedPaths() {
        return this.roleSet;
    }

    public void setRoleNames(Set<String> param1) {
        this.roleSet.clear();
        this.roleSet.addAll(param1);
    }

    @Override
    public void addServletMapping(ServletSecurityInfo param1) {
        this.servletNames.add(param1);
        if (this.isDirty()) {
            this.urlPatterns.add(param1);
        }
        if (param1.getEmptyRoleSemantic() != null && param1.getEmptyRoleSemantic().getRoles() != null) {
            String[] v2 = param1.getEmptyRoleSemantic().getRoles();
            int v3 = v2.length;
            int v4 = 0;
            boolean bl = true;
            while (true) {
                if (!bl || (bl = false) || !true) {
                    ++v4;
                }
                if (v4 >= v3) break;
                String v5 = v2[v4];
                if ("*".equals(v5) || "**".equals(v5)) continue;
                this.setName(v5);
            }
        }
        if (!this.isStarted()) return;
        this.removeMapping(param1);
    }

    public void setName(String param1) {
        boolean v2 = this.roleSet.add(param1);
        if (!this.isStarted() || !v2) return;
        Iterator v3 = this.securityConfig.values().iterator();
        while (v3.hasNext()) {
            Map v4 = (Map)v3.next();
            Iterator v5 = v4.values().iterator();
            while (v5.hasNext()) {
                RoleInfo v6 = (RoleInfo)v5.next();
                if (!v6.isAnyAuth()) continue;
                v6.addRole(param1);
            }
        }
        return;
    }

    @Override
    public void doStart() throws Exception {
        this.servletNames.stream().forEach(param1 -> this.removeMapping((ServletSecurityInfo)param1));
        this.hasConstraints();
        super.doStart();
    }

    @Override
    public void doStop22() throws Exception {
        super.doStop22();
        this.securityConfig.clear();
        this.servletNames.clear();
        this.servletNames.addAll(this.urlPatterns);
    }

    public void removeMapping(ServletSecurityInfo param1) {
        RoleInfo v5;
        RoleInfo v3;
        HashMap<String, RoleInfo> v2 = (HashMap<String, RoleInfo>)this.securityConfig.get((Object)param1.getTransportGuarantee());
        if (v2 == null) {
            v2 = new HashMap<String, RoleInfo>();
            this.securityConfig.put(param1.getTransportGuarantee(), (Map<String, RoleInfo>)v2);
        }
        if ((v3 = (RoleInfo)v2.get("*")) != null && v3.isForbidden()) {
            return;
        }
        if (param1.getRolesAllowed() != null && param1.getRolesAllowed().length > 0) {
            this.mergeMappings(param1, v2);
            return;
        }
        String v4 = param1.getUrlPattern();
        if (v4 == null) {
            v4 = "*";
        }
        if ((v5 = (RoleInfo)v2.get(v4)) == null) {
            v5 = new RoleInfo();
            v2.put(v4, v5);
            if (v3 != null) {
                v5.combine(v3);
            }
        }
        if (!v5.isForbidden()) {
            this.registerConstraint(v5, param1);
            if (!v5.isForbidden()) return;
            if (!v4.equals("*")) return;
            v2.clear();
            v2.put("*", v5);
            return;
        }
    }

    public void mergeMappings(ServletSecurityInfo param1, Map<String, RoleInfo> param2) {
        String[] v3 = param1.getRolesAllowed();
        StringBuilder v4 = new StringBuilder();
        int v52 = 0;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                v4.append(v3[v52]);
                ++v52;
            }
            if (v52 >= v3.length) {
                v4.append(".omission");
                RoleInfo v53 = new RoleInfo();
                param2.put(v4.toString(), v53);
                this.registerConstraint(v53, param1);
                return;
            }
            if (v52 <= 0) continue;
            v4.append(".");
        }
    }

    public void registerConstraint(RoleInfo param1, ServletSecurityInfo param2) {
        SecurityConstraint v3 = param2.getEmptyRoleSemantic();
        boolean v4 = v3.requiresAuthentication();
        param1.setForbidden(v4);
        ProtectionLevel v5 = ProtectionLevel.fromCode(param2.getEmptyRoleSemantic().getDataConstraint());
        param1.setUserDataConstraint(v5);
        if (param1.isForbidden()) return;
        boolean v6 = param2.getEmptyRoleSemantic().isConstrained();
        param1.setChecked(v6);
        if (!param1.isChecked()) return;
        if (!param2.getEmptyRoleSemantic().hasWildcardRole()) {
            if (param2.getEmptyRoleSemantic().hasEveryoneRole()) {
                param1.setAnyUser(true);
                return;
            }
        } else {
            Iterator<String> v7 = this.roleSet.iterator();
            while (true) {
                if (!v7.hasNext()) {
                    param1.setAnyAuth(true);
                    return;
                }
                String v8 = v7.next();
                param1.addRole(v8);
            }
        }
        String[] v7 = param2.getEmptyRoleSemantic().getRoles();
        int v9 = v7.length;
        int v10 = 0;
        while (v10 < v9) {
            String v11 = v7[v10];
            if (!this.roleSet.contains(v11)) {
                throw new IllegalArgumentException("Attempt to use undeclared role: " + v11 + ", known roles: " + this.roleSet);
            }
            param1.addRole(v11);
            ++v10;
        }
    }

    @Override
    public RoleInfo getUserIdentity(String param1, Request param2) {
        Map<String, RoleInfo> v3 = this.securityConfig.get(param1);
        if (v3 == null) return null;
        String v4 = param2.getMethod();
        RoleInfo v5 = v3.get(v4);
        if (v5 != null) return v5;
        ArrayList<RoleInfo> v6 = new ArrayList<RoleInfo>();
        RoleInfo v7 = v3.get("*");
        if (v7 != null) {
            v6.add(v7);
        }
        for (Map.Entry<String, RoleInfo> v9 : v3.entrySet()) {
            if (v9.getKey() == null || !v9.getKey().endsWith(".omission") || v9.getKey().contains(v4)) continue;
            v6.add(v9.getValue());
        }
        if (v6.size() == 0 && this.isEnabled()) {
            v5 = new RoleInfo();
            v5.setForbidden(true);
            return v5;
        }
        if (v6.size() == 1) {
            return (RoleInfo)v6.get(0);
        }
        v5 = new RoleInfo();
        v5.setUserDataConstraint(ProtectionLevel.None);
        Iterator<RoleInfo> v8 = v6.iterator();
        while (v8.hasNext()) {
            RoleInfo v9 = v8.next();
            v5.combine(v9);
        }
        return v5;
    }

    @Override
    public boolean isPermitted(String param1, Request param2, HttpResponse2 param3, RoleInfo param4) throws IOException {
        if (param4 == null) {
            return true;
        }
        if (param4.isForbidden()) {
            return false;
        }
        ProtectionLevel v5 = param4.getUserDataConstraint();
        if (v5 == null) return true;
        if (v5 == ProtectionLevel.None) {
            return true;
        }
        Request v6 = Request.wrapRequest(param2);
        HttpConfiguration v7 = v6.getInputStreamWrapper().getHttpConfiguration();
        if (v5 != ProtectionLevel.Confidential) {
            if (v5 != ProtectionLevel.Integral) throw new IllegalArgumentException("Invalid dataConstraint value: " + (Object)((Object)v5));
        }
        if (param2.isSecure()) {
            return true;
        }
        if (v7.getSecurePort() > 0) {
            String v8 = v7.getSecureScheme();
            int v9 = v7.getSecurePort();
            String v10 = URIUtil.newUriString(v8, param2.getServerName(), v9, param2.getRequestURI(), param2.getQueryString());
            param3.setContentLength(0);
            param3.sendRedirectForVersion(v10, true);
        } else {
            param3.sendError(403, "!Secure");
        }
        param2.setSecure(true);
        return false;
    }

    @Override
    public boolean checkAccess(Request param1, HttpResponse2 param2, Object param3) {
        if (param3 == null) return false;
        if (!((RoleInfo)param3).isChecked()) return false;
        return true;
    }

    @Override
    public boolean checkAccessWithRoles(String param1, Request param2, HttpResponse2 param3, Object param4, CredentialsProvider2 param5) throws IOException {
        if (param4 == null) {
            return true;
        }
        RoleInfo v6 = (RoleInfo)param4;
        if (!v6.isChecked()) {
            return true;
        }
        if (v6.isAnyUser() && param2.getUserPrincipal() != null) {
            return true;
        }
        boolean v7 = false;
        for (String v9 : v6.getRoles()) {
            if (!param5.isCredentialsProvided(v9, null)) continue;
            v7 = true;
            break;
        }
        if (!v6.isAnyAuth() || param2.getUserPrincipal() == null || !v7) {
            return v7;
        }
        return true;
    }

    @Override
    public void dump(Appendable param1, String param2) throws IOException {
        this.dumpObjects(param1, param2, new Object[]{DumpRecord.withArguments("roles", this.roleSet), DumpRecord.withArguments("constraints", this.securityConfig.entrySet())});
    }

    public boolean isEnabled() {
        return this.initialized;
    }

    public boolean hasConstraints() {
        Set<String> v1 = this.getConstraints();
        if (v1 == null) return false;
        if (v1.isEmpty()) return false;
        Iterator<String> v2 = v1.iterator();
        while (true) {
            if (!v2.hasNext()) {
                if (!log.isDebugEnabled()) return true;
                log.debugThrowable(new Throwable());
                return true;
            }
            String v3 = v2.next();
            log.debug2("{} has uncovered http methods for path: {}", ContextHandler.getCurrentContext(), v3);
        }
    }

   public Set<String> getConstraints() {
      if (this.initialized) {
         return Collections.emptySet();
      } else {
         HashSet v1 = new HashSet();

         for (Object v3o : this.securityConfig.entrySet()) {
            Map.Entry<String, Map<String, RoleInfo>> v3 = (Map.Entry<String, Map<String, RoleInfo>>)v3o;
            Map<String, RoleInfo> v4 = v3.getValue();
            if (v4.get("*") == null) {
               boolean v5 = this.isPathProtected((String)v3.getKey(), v4);

               for (String v7 : v4.keySet()) {
                  if (v7.endsWith(".omission")) {
                     for (Object v10 : this.getRolesForPath(v7)) {
                        if (!v4.containsKey(v10)) {
                           v1.add((String)v3.getKey());
                        }
                     }
                  } else if (!v5) {
                     v1.add((String)v3.getKey());
                  }
               }
            }
         }

         return v1;
      }
   }

    public boolean isPathProtected(String param1, Map<String, RoleInfo> param2) {
        if (param2 == null) {
            return false;
        }
        boolean v3 = false;
        Iterator<String> v4 = param2.keySet().iterator();
        while (v4.hasNext()) {
            String v5 = v4.next();
            if (!v5.endsWith(".omission")) continue;
            v3 = true;
        }
        return v3;
    }

    public Set<String> getRolesForPath(String param1) {
        if (param1 == null) return Collections.emptySet();
        if (!param1.endsWith(".omission")) {
            return Collections.emptySet();
        }
        String[] v2 = param1.split("\\.");
        HashSet<String> v3 = new HashSet<String>();
        int v4 = 0;
        while (v4 < v2.length - 1) {
            v3.add(v2[v4]);
            ++v4;
        }
        return v3;
    }

    private final boolean isDirty() {
        ContextHandler v1 = ContextHandler.getContext(null);
        JettyHttpServer v2 = this.getWebSocketHandler();
        return v1 == null && v2 == null || v1 != null && !v1.isRunning() || v1 == null && v2 != null && !v2.isRunning();
    }
}

