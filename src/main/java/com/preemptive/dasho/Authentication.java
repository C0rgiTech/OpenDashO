package com.preemptive.dasho;

import com.preemptive.dasho.ApiRequestHandler;
import java.util.ArrayList;
import com.preemptive.dasho.ContextHandler;
import com.preemptive.dasho.CredentialsProvider2;
import com.preemptive.dasho.DumpRecord;
import com.preemptive.dasho.HandlerWrapper;
import com.preemptive.dasho.HttpResponse2;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.NoOpScope;
import com.preemptive.dasho.Request;
import com.preemptive.dasho.RoleInfo;
import com.preemptive.dasho.ServletAuthenticationException;
import com.preemptive.dasho.SessionManager;
import com.preemptive.dasho.SessionValueAccessor;
import com.preemptive.dasho.SubjectContext;
import com.preemptive.dasho.WebSession;
import java.io.IOException;
import java.security.Principal;
import java.util.Collection;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.ServiceConfigurationError;
import java.util.ServiceLoader;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public abstract class Authentication
extends HandlerWrapper
implements SessionManager.Config {
    private static final Logger logger;
    private static final List<SessionManager.Factory> authMethods;
    private boolean mandatory = false;
    private SessionManager userAuthentication;
    private SessionManager.Factory userInfo;
    private String realmName;
    private String authMethod;
    private final Map<String, String> initParameters = new HashMap<String, String>();
    private WebSession request;
    private SessionValueAccessor session;
    private boolean logout = true;
    public static final Principal principal;
    public static final Principal basePrincipal;

    public Authentication() {
        this.addBean(new DumpRecord("knownAuthenticatorFactories", authMethods));
    }

    @Override
    public SessionValueAccessor getAttributes() {
        return this.session;
    }

    public void setSession(SessionValueAccessor param1) {
        if (this.isStarted()) {
            throw new IllegalStateException("Started");
        }
        this.updateBean(this.session, param1);
        this.session = param1;
    }

    @Override
    public WebSession getSessionCache() {
        return this.request;
    }

    public void setRequest(WebSession param1) {
        if (this.isStarted()) {
            throw new IllegalStateException("Started");
        }
        this.updateBean(this.request, param1);
        this.request = param1;
    }

    public SessionManager getUserAuthentication() {
        return this.userAuthentication;
    }

    public void setUserAuthentication(SessionManager param1) {
        if (this.isStarted()) {
            throw new IllegalStateException("Started");
        }
        this.updateBean(this.userAuthentication, param1);
        this.userAuthentication = param1;
        if (this.userAuthentication != null) {
            this.authMethod = this.userAuthentication.getPathParameterName();
        }
    }

    public List<SessionManager.Factory> getAuthMethodList() {
        return authMethods;
    }

    public String getRealmName() {
        return this.realmName;
    }

    @Override
    public String getAuthMethod() {
        return this.authMethod;
    }

    public boolean isMandatory() {
        return this.mandatory;
    }

    @Override
    public String getInitParameter(String param1) {
        return this.initParameters.get(param1);
    }

    public String getInitParameterOrDefault(String param1, String param2) {
        if (this.isStarted()) {
            throw new IllegalStateException("started");
        }
        return this.initParameters.put(param1, param2);
    }

    public WebSession getBaseRequest() throws Exception {
        Collection v1 = this.getWebSocketHandler().getBeans(WebSession.class);
        WebSession v2 = null;
        String v3 = this.getRealmName();
        if (v3 != null) {
            WebSession v5;
            Iterator v4 = v1.iterator();
            do {
                if (!v4.hasNext()) return v2;
            } while ((v5 = (WebSession)v4.next()).getId() == null || !v5.getId().equals(v3));
            return v5;
        }
        if (v1.size() != 1) return v2;
        return (WebSession)v1.iterator().next();
    }

    public SessionValueAccessor getBaseSession() {
        return this.getWebSocketHandler().getBean(SessionValueAccessor.class);
    }

    @Override
    public void doStart() throws Exception {
        block19: {
            block20: {
                Object v2;
                Enumeration v2e = null;
                ContextHandler.Context v1 = ContextHandler.getCurrentContext();
                if (v1 != null) {
                    v2e = v1.getInitParameterNames();
                    while (v2e != null && v2e.hasMoreElements()) {
                        String v3 = (String)v2e.nextElement();
                        if (!v3.startsWith("org.eclipse.jetty.security.") || this.getInitParameter(v3) != null) continue;
                        this.getInitParameterOrDefault(v3, v1.getInitParameter(v3));
                    }
                }
                if (this.request == null) {
                    this.setRequest(this.getBaseRequest());
                    if (this.request != null) {
                        this.unmanage(this.request);
                    }
                }
                if (this.session == null) {
                    if (this.request != null) {
                        this.setSession(this.request.getAttributes());
                    }
                    if (this.session == null) {
                        this.setSession(this.getBaseSession());
                    }
                    if (this.session == null) {
                        this.setSession(new NoOpScope());
                        this.manage(this.session);
                    } else {
                        this.unmanage(this.session);
                    }
                }
                if (this.request != null) {
                    if (this.request.getAttributes() == null) {
                        this.request.setAttributes(this.session);
                    } else if (this.request.getAttributes() != this.session) {
                        throw new IllegalStateException("LoginService has different IdentityService to " + this);
                    }
                }
                if (this.userAuthentication != null) break block19;
                if (this.userInfo == null) break block20;
                v2 = this.userInfo.createSessionManager(this.getWebSocketHandler(), ContextHandler.getCurrentContext(), this, this.session, this.request);
                if (v2 == null) break block19;
                if (logger.isDebugEnabled()) {
                    logger.debug("Created authenticator {} with {}", v2, this.userInfo);
                }
                this.setUserAuthentication((SessionManager)v2);
                break block19;
            }
            for (SessionManager.Factory v3 : this.getAuthMethodList()) {
                SessionManager v4 = v3.createSessionManager(this.getWebSocketHandler(), ContextHandler.getCurrentContext(), this, this.session, this.request);
                if (v4 == null) continue;
                if (logger.isDebugEnabled()) {
                    logger.debug("Created authenticator {} with {}", v4, v3);
                }
                this.setUserAuthentication(v4);
                break;
            }
        }
        if (this.userAuthentication != null) {
            this.userAuthentication.setSessionIdManager(this);
        } else if (this.realmName != null) {
            logger.debug2("No Authenticator for " + this, new Object[0]);
            throw new IllegalStateException("No Authenticator");
        }
        super.doStart();
    }

    @Override
    public void doStop22() throws Exception {
        if (!this.isManaged(this.session)) {
            this.removeBean(this.session);
            this.session = null;
        }
        if (!this.isManaged(this.request)) {
            this.removeBean(this.request);
            this.request = null;
        }
        super.doStop22();
    }

   public boolean checkLogin(Request param1) {
      switch (param1.getDispatcherType()) {
         case REQUEST:
         case ASYNC:
            return true;
         case FORWARD:
            if (this.isMandatory() && param1.getAttribute("org.eclipse.jetty.server.welcome") != null) {
               param1.removeAttribute("org.eclipse.jetty.server.welcome");
               return true;
            }

            return false;
         default:
            return false;
      }
   }

    @Override
    public boolean isAuthenticated() {
        return this.logout;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
   public void handle(String param1, Request param2, HttpServletRequest param3, HttpServletResponse param4) throws IOException, ServletException {
      var v5 = param2.getHttpVersion();
      var v6 = this.getHandler();
      if (v6 != null) {
         var v7 = this.userAuthentication;
         if (!this.checkLogin(param2)) {
            v6.handle(param1, param2, param3, param4);
         } else {
            if (v7 != null) {
               v7.renewSession(param2);
            }

            var v8 = this.getUserIdentity(param1, param2);
            if (!this.isPermitted(param1, param2, v5, v8)) {
               if (!param2.isInputAvailable()) {
                  param4.sendError(403);
                  param2.setSecure(true);
               }
            } else {
               boolean v9 = this.checkAccess(param2, v5, v8);
               if (v9 && v7 == null) {
                  logger.debug2("No authenticator for: " + v8);
                  if (!param2.isInputAvailable()) {
                     param4.sendError(403);
                     param2.setSecure(true);
                  }
               } else {
                  Object v10 = null;

                  try {
                     try {
                        var v11 = param2.getSubjectContext();
                        if (v11 == null || v11 == null) {
                           v11 = v7 == null ? null : v7.newSession(param3, param4, v9);
                        }

                        if (v11 instanceof SubjectContext.RequestContext) {
                           param3 = ((SubjectContext.RequestContext)v11).getRequest();
                           param4 = ((SubjectContext.RequestContext)v11).getResponse();
                        }

                        if (v11 instanceof SubjectContext.EmptyContext) {
                           param2.setSecure(true);
                           return;
                        }

                        if (!(v11 instanceof SubjectContext.AuthenticatedContext)) {
                           if (v11 instanceof SubjectContext.AuthenticatingContext) {
                              var var25 = (ApiRequestHandler)v11;
                              param2.setSubjectContext(v11);

                              try {
                                 v6.handle(param1, param2, param3, param4);
                              } finally {
                                 v10 = var25.getAuthenticator();
                              }

                              if (v7 != null) {
                                 var var26 = param2.getSubjectContext();
                                 if (var26 instanceof SubjectContext.AuthenticatedContext) {
                                    var v14 = (SubjectContext.AuthenticatedContext)var26;
                                    v7.validateSession(param3, param4, v9, v14);
                                 } else {
                                    v7.validateSession(param3, param4, v9, null);
                                 }

                                 return;
                              }

                              return;
                           } else {
                              if (v9) {
                                 param4.sendError(401, "unauthenticated");
                                 param2.setSecure(true);
                              } else {
                                 param2.setSubjectContext(v11);
                                 if (this.session != null) {
                                    v10 = this.session.resolveValue(null);
                                 }

                                 v6.handle(param1, param2, param3, param4);
                                 if (v7 != null) {
                                    v7.validateSession(param3, param4, v9, null);
                                    return;
                                 }
                              }

                              return;
                           }
                        }

                        var v12 = (SubjectContext.AuthenticatedContext)v11;
                        param2.setSubjectContext(v11);
                        if (this.session != null) {
                           v10 = this.session.resolveValue(v12.getSessionContext());
                        }

                        if (v9) {
                           var v13 = this.checkAccessWithRoles(param1, param2, v5, v8, v12.getSessionContext());
                           if (!v13) {
                              param4.sendError(403, "!role");
                              param2.setSecure(true);
                              return;
                           }
                        }

                        v6.handle(param1, param2, param3, param4);
                        if (v7 != null) {
                           v7.validateSession(param3, param4, v9, v12);
                           return;
                        }
                     } catch (ServletAuthenticationException var23) {
                        param4.sendError(500, var23.getMessage());
                     }
                  } finally {
                     if (this.session != null) {
                        this.session.setCurrentValue(v10);
                     }
                  }
               }
            }
         }
      }
   }

    public static Authentication getAuth() {
        ContextHandler.Context v0 = ContextHandler.getCurrentContext();
        if (v0 == null) {
            return null;
        }
        return (Authentication)v0.getContextHandler().getComponent(Authentication.class);
    }

    public void setConfiguration(SubjectContext.AuthenticatedContext param1) {
        SessionValueAccessor v3;
        logger.debug("logout {}", param1);
        if (param1 == null) {
            return;
        }
        WebSession v2 = this.getSessionCache();
        if (v2 != null) {
            v2.addAttribute(param1.getSessionContext());
        }
        if ((v3 = this.getAttributes()) != null) {
            v3.setCurrentValue(null);
        }
    }

    public abstract RoleInfo getUserIdentity(String var1, Request var2);

    public abstract boolean isPermitted(String var1, Request var2, HttpResponse2 var3, RoleInfo var4) throws IOException;

    public abstract boolean checkAccess(Request var1, HttpResponse2 var2, Object var3);

    public abstract boolean checkAccessWithRoles(String var1, Request var2, HttpResponse2 var3, Object var4, CredentialsProvider2 var5) throws IOException;

    static {
        logger = ResourceLoader.getLogger(Authentication.class);
        authMethods = new ArrayList<SessionManager.Factory>();
        Iterator<SessionManager.Factory> v0 = ServiceLoader.load(SessionManager.Factory.class).iterator();
        while (v0.hasNext()) {
            try {
                authMethods.add(v0.next());
            }
            catch (ServiceConfigurationError v1) {
                logger.warnWithError("Error while loading AuthenticatorFactory with ServiceLoader", v1);
            }
        }
        authMethods.add(new AuthenticationFactory());
        principal = new Principal() {
            @Override
            public String getName() {
                return null;
            }

            @Override
            public String toString() {
                return "No User";
            }
        };
        basePrincipal = new Principal() {
            @Override
            public String getName() {
                return "Nobody";
            }

            @Override
            public String toString() {
                return this.getName();
            }
        };
    }
}
