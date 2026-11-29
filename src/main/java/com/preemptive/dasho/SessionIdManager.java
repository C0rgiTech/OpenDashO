package com.preemptive.dasho;

import com.preemptive.dasho.SessionHandler;
import com.preemptive.dasho.SessionHouseKeeper;
import java.util.Set;
import javax.servlet.http.HttpServletRequest;
import org.eclipse.jetty.util.component.LifeCycle;

public interface SessionIdManager
extends LifeCycle {
    public void addInvalidSessionId(String var1);

    public void removeInvalidSessionId(String var1);

    public String getClusterSessionId(HttpServletRequest var1, long var2);

    public String getWorkerName();

    public String renewSessionId(String var1);

    public String renewSessionId(String var1, HttpServletRequest var2);

    public String renewCompositeSessionId(String var1, String var2, HttpServletRequest var3);

    public Set<SessionHandler> getContexts();

    public SessionHouseKeeper getSessionIdFactory();
}

