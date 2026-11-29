package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.text.StringCache;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class SecurityFilter
implements Filter {
    private static final Logger log = ResourceLoader.getLogger(SecurityFilter.class);
    private static final List<String> ACCESS_DENIED_LIST = Arrays.asList("GET", "POST", "HEAD");
    private static final List<String> UNAUTHORIZED_LIST = Arrays.asList("GET", "POST", "HEAD");
    private static final List<String> DEFAULT_LIST = Arrays.asList("X-Requested-With", "Content-Type", "Accept", "Origin");
    private boolean enabled;
    private boolean denyAll;
    private boolean permitAll;
    private Set<String> roles = new HashSet<String>();
    private List<Pattern> permissions = new ArrayList<Pattern>();
    private Set<String> requiresAuthSet = new HashSet<String>();
    private List<Pattern> loginPaths = new ArrayList<Pattern>();
    private List<String> logoutPaths = new ArrayList<String>();
    private List<String> securePaths = new ArrayList<String>();
    private List<String> publicPaths = new ArrayList<String>();
    private int loginPort;
    private boolean ssoEnabled;
    private boolean rememberMeEnabled;

    @Override
    public void init(FilterConfig param1) throws ServletException {
        String v6;
        String v5;
        String v2 = param1.getInitParameter("allowedOrigins");
        String v3 = param1.getInitParameter("allowedTimingOrigins");
        SecurityFilter securityFilter = this;
        this.enabled = securityFilter.matchesRule(securityFilter.roles, this.permissions, v2, "*");
        SecurityFilter securityFilter2 = this;
        this.denyAll = securityFilter2.matchesRule(securityFilter2.requiresAuthSet, this.loginPaths, v3, "");
        String v4 = param1.getInitParameter("allowedMethods");
        if (v4 == null) {
            this.logoutPaths.addAll(UNAUTHORIZED_LIST);
        } else {
            this.logoutPaths.addAll(Arrays.asList(StringCache.splitLines(v4)));
        }
        if ((v5 = param1.getInitParameter("allowedHeaders")) == null) {
            this.securePaths.addAll(DEFAULT_LIST);
        } else if ("*".equals(v5)) {
            this.permitAll = true;
        } else {
            this.securePaths.addAll(Arrays.asList(StringCache.splitLines(v5)));
        }
        if ((v6 = param1.getInitParameter("preflightMaxAge")) == null) {
            v6 = "1800";
        }
        try {
            this.loginPort = Integer.parseInt(v6);
        }
        catch (NumberFormatException numberFormatException) {
            log.info("Cross-origin filter, could not parse '{}' parameter as integer: {}", "preflightMaxAge", v6);
        }
        String v7 = param1.getInitParameter("allowCredentials");
        if (v7 == null) {
            v7 = "true";
        }
        this.ssoEnabled = Boolean.parseBoolean(v7);
        String v8 = param1.getInitParameter("exposedHeaders");
        if (v8 == null) {
            v8 = "";
        }
        this.publicPaths.addAll(Arrays.asList(StringCache.splitLines(v8)));
        String v9 = param1.getInitParameter("forwardPreflight");
        if (v9 != null) {
            log.debug2("DEPRECATED CONFIGURATION: Use chainPreflight instead of forwardPreflight", new Object[0]);
        } else {
            v9 = param1.getInitParameter("chainPreflight");
        }
        if (v9 == null) {
            v9 = "true";
        }
        this.rememberMeEnabled = Boolean.parseBoolean(v9);
        if (!log.isDebugEnabled()) return;
        log.debug("Cross-origin filter configuration: allowedOrigins = " + v2 + ", " + "allowedTimingOrigins" + " = " + v3 + ", " + "allowedMethods" + " = " + v4 + ", " + "allowedHeaders" + " = " + v5 + ", " + "preflightMaxAge" + " = " + v6 + ", " + "allowCredentials" + " = " + v7 + "," + "exposedHeaders" + " = " + v8 + "," + "chainPreflight" + " = " + v9, new Object[0]);
    }

    private final boolean matchesRule(Set<String> param1, List<Pattern> param2, String param3, String param4) {
        if (param3 == null) {
            param3 = param4;
        }
        String[] v5 = StringCache.splitLines(param3);
        int v6 = v5.length;
        int v7 = 0;
        while (true) {
            block4: {
                String v8;
                block5: {
                    block3: {
                        if (v7 >= v6) break block3;
                        v8 = v5[v7];
                        if (v8.length() <= 0) break block4;
                        if ("*".equals(v8)) {
                            param1.clear();
                            param2.clear();
                            return true;
                        }
                        if (!v8.contains("*")) break block5;
                        param2.add(Pattern.compile(this.normalizePath(v8)));
                        break block4;
                    }
                    return false;
                }
                param1.add(v8);
            }
            ++v7;
        }
    }

    @Override
    public void doFilter(ServletRequest param1, ServletResponse param2, FilterChain param3) throws IOException, ServletException {
        this.doFilter((HttpServletRequest)param1, (HttpServletResponse)param2, param3);
    }

    private final void doFilter(HttpServletRequest param1, HttpServletResponse param2, FilterChain param3) throws IOException, ServletException {
        String v4 = param1.getHeader("Origin");
        if (v4 != null && this.isLogoutRequest(param1)) {
            if (!this.enabled && !this.matchesSet(this.roles, this.permissions, v4)) {
                log.debug("Cross-origin request to " + param1.getRequestURI() + " with origin " + v4 + " does not match allowed origins " + this.roles, new Object[0]);
            } else {
                if (this.isLoginRequest(param1)) {
                    log.debug("Cross-origin request to {} is a simple cross-origin request", param1.getRequestURI());
                    this.denyRequest(param1, param2, v4);
                } else if (this.isPublicRequest(param1)) {
                    log.debug("Cross-origin request to {} is a preflight cross-origin request", param1.getRequestURI());
                    this.redirectToLogin(param1, param2, v4);
                    if (!this.rememberMeEnabled) {
                        return;
                    }
                    log.debug("Preflight cross-origin request to {} forwarded to application", param1.getRequestURI());
                } else {
                    log.debug("Cross-origin request to {} is a non-simple cross-origin request", param1.getRequestURI());
                    this.denyRequest(param1, param2, v4);
                }
                if (this.denyAll || this.matchesSet(this.requiresAuthSet, this.loginPaths, v4)) {
                    param2.setHeader("Timing-Allow-Origin", v4);
                } else {
                    log.debug("Cross-origin request to " + param1.getRequestURI() + " with origin " + v4 + " does not match allowed timing origins " + this.requiresAuthSet, new Object[0]);
                }
            }
        }
        param3.doFilter(param1, param2);
    }

    public boolean isLogoutRequest(HttpServletRequest param1) {
        Enumeration<String> v2 = param1.getHeaders("Connection");
        while (v2.hasMoreElements()) {
            String v3 = v2.nextElement();
            if (!"Upgrade".equalsIgnoreCase(v3)) continue;
            Enumeration<String> v4 = param1.getHeaders("Upgrade");
            while (v4.hasMoreElements()) {
                String v5 = v4.nextElement();
                if (!"WebSocket".equalsIgnoreCase(v5)) continue;
                return false;
            }
        }
        return true;
    }

    private final boolean matchesSet(Set<String> param1, List<Pattern> param2, String param3) {
        if (param3.trim().length() == 0) {
            return false;
        }
        String[] v4 = param3.split(" ");
        int v5 = v4.length;
        int v6 = 0;
        while (v6 < v5) {
            String v7 = v4[v6];
            if (v7.trim().length() != 0) {
                if (param1.contains(v7)) {
                    return true;
                }
                for (Pattern v9 : param2) {
                    if (!v9.matcher(v7).matches()) continue;
                    return true;
                }
            }
            ++v6;
        }
        return false;
    }

    private final String normalizePath(String param1) {
        String v2 = StringCache.replaceAll(param1, ".", "\\.");
        return StringCache.replaceAll(v2, "*", ".*");
    }

    private final boolean isLoginRequest(HttpServletRequest param1) {
        String v2 = param1.getMethod();
        if (ACCESS_DENIED_LIST.contains(v2)) {
            return param1.getHeader("Access-Control-Request-Method") == null;
        }
        return false;
    }

    private final boolean isPublicRequest(HttpServletRequest param1) {
        String v2 = param1.getMethod();
        if (!"OPTIONS".equalsIgnoreCase(v2)) {
            return false;
        }
        if (param1.getHeader("Access-Control-Request-Method") == null) return false;
        return true;
    }

    private final void denyRequest(HttpServletRequest param1, HttpServletResponse param2, String param3) {
        param2.setHeader("Access-Control-Allow-Origin", param3);
        param2.addHeader("Vary", "Origin");
        if (this.ssoEnabled) {
            param2.setHeader("Access-Control-Allow-Credentials", "true");
        }
        if (this.publicPaths.isEmpty()) {
            return;
        }
        param2.setHeader("Access-Control-Expose-Headers", this.findMatchingRule(this.publicPaths));
    }

    private final void redirectToLogin(HttpServletRequest param1, HttpServletResponse param2, String param3) {
        boolean v4 = this.isSecureRequest(param1);
        if (!v4) {
            return;
        }
        List<String> v5 = this.getPathSegments(param1);
        boolean v6 = this.isProtected(v5);
        if (!v6) {
            return;
        }
        param2.setHeader("Access-Control-Allow-Origin", param3);
        if (!this.enabled) {
            param2.addHeader("Vary", "Origin");
        }
        if (this.ssoEnabled) {
            param2.setHeader("Access-Control-Allow-Credentials", "true");
        }
        if (this.loginPort > 0) {
            param2.setHeader("Access-Control-Max-Age", String.valueOf(this.loginPort));
        }
        param2.setHeader("Access-Control-Allow-Methods", this.findMatchingRule(this.logoutPaths));
        if (this.permitAll) {
            param2.setHeader("Access-Control-Allow-Headers", this.findMatchingRule(v5));
            return;
        }
        param2.setHeader("Access-Control-Allow-Headers", this.findMatchingRule(this.securePaths));
    }

    private final boolean isSecureRequest(HttpServletRequest param1) {
        String v2 = param1.getHeader("Access-Control-Request-Method");
        log.debug("{} is {}", "Access-Control-Request-Method", v2);
        boolean v3 = false;
        if (v2 != null) {
            v3 = this.logoutPaths.contains(v2);
        }
        log.debug("Method {} is" + (v3 ? "" : " not") + " among allowed methods {}", v2, this.logoutPaths);
        return v3;
    }

    private final List<String> getPathSegments(HttpServletRequest param1) {
        String v2 = param1.getHeader("Access-Control-Request-Headers");
        log.debug("{} is {}", "Access-Control-Request-Headers", v2);
        if (v2 == null) {
            return Collections.emptyList();
        }
        ArrayList<String> v3 = new ArrayList<String>();
        String[] v4 = StringCache.splitLines(v2);
        int v5 = v4.length;
        int v6 = 0;
        while (v6 < v5) {
            String v7 = v4[v6];
            String v8 = v7.trim();
            if (v8.length() > 0) {
                v3.add(v8);
            }
            ++v6;
        }
        return v3;
    }

   private final boolean isProtected(List<String> param1) {
      if (this.permitAll) {
         log.debug("Any header is allowed");
         return true;
      } else {
         boolean v2 = true;

         for (String v4 : param1) {
            boolean v5 = false;

            for (String v7 : this.securePaths) {
               if (v4.equalsIgnoreCase(v7.trim())) {
                  v5 = true;
                  break;
               }
            }

            if (!v5) {
               v2 = false;
               break;
            }
         }

         log.debug("Headers [{}] are" + (v2 ? "" : " not") + " among allowed headers {}", param1, this.securePaths);
         return v2;
      }
   }

    private final String findMatchingRule(List<String> param1) {
        StringBuilder v2 = new StringBuilder();
        int v3 = 0;
        while (v3 < param1.size()) {
            if (v3 > 0) {
                v2.append(",");
            }
            String v4 = param1.get(v3);
            v2.append(v4);
            ++v3;
        }
        return v2.toString();
    }

    @Override
    public void destroy() {
        this.enabled = false;
        this.denyAll = false;
        this.roles.clear();
        this.permissions.clear();
        this.requiresAuthSet.clear();
        this.loginPaths.clear();
        this.logoutPaths.clear();
        this.securePaths.clear();
        this.loginPort = 0;
        this.ssoEnabled = false;
    }
}
