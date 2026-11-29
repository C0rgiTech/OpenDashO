package com.preemptive.dasho;

import com.preemptive.dasho.AbstractSessionCache;
import com.preemptive.dasho.Authentication;
import com.preemptive.dasho.CredentialsProvider2;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.WebSession;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpSessionActivationListener;
import javax.servlet.http.HttpSessionBindingEvent;
import javax.servlet.http.HttpSessionBindingListener;
import javax.servlet.http.HttpSessionEvent;

public class SessionAccessor
extends AbstractSessionCache
implements Serializable,
HttpSessionActivationListener,
HttpSessionBindingListener {
    private static final Logger logger = ResourceLoader.getLogger(SessionAccessor.class);
    private static final long serialVersionUID = -4643200685888258706L;
    private final String sessionName;
    private final Object sessionValue;
    private transient HttpSession session;

    public SessionAccessor(String param1, CredentialsProvider2 param2, Object param3) {
        super(param1, param2);
        this.sessionName = param2.getUserPrincipal().getName();
        this.sessionValue = param3;
    }

    @Override
    public CredentialsProvider2 getSessionContext() {
        if (this.sessionContext == null) {
            throw new IllegalStateException("!UserIdentity");
        }
        return super.getSessionContext();
    }

    private final void readObject(ObjectInputStream param1) throws IOException, ClassNotFoundException {
        param1.defaultReadObject();
        Authentication v2 = Authentication.getAuth();
        if (v2 == null) {
            if (!logger.isDebugEnabled()) return;
            logger.debug("!SecurityHandler", new Object[0]);
            return;
        }
        WebSession v3 = v2.getSessionCache();
        if (v3 != null) {
            this.sessionContext = v3.createAttribute(this.sessionName, this.sessionValue, null);
            logger.debug("Deserialized and relogged in {}", this);
            return;
        }
        if (!logger.isDebugEnabled()) return;
        logger.debug("!LoginService", new Object[0]);
    }

    public String toString() {
        return String.format("%s@%x{%s,%s}", this.getClass().getSimpleName(), this.hashCode(), this.session == null ? "-" : this.session.getId(), this.sessionContext);
    }

    @Override
    public void sessionWillPassivate(HttpSessionEvent param1) {
    }

    @Override
    public void sessionDidActivate(HttpSessionEvent param1) {
        if (this.session == null) {
            this.session = param1.getSession();
        }
    }

    @Override
    @Deprecated
    public void valueBound(HttpSessionBindingEvent param1) {
    }

    @Override
    @Deprecated
    public void valueUnbound(HttpSessionBindingEvent param1) {
    }
}

