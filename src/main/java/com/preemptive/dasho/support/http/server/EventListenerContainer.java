package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.http.NetworkAddress;
import com.preemptive.dasho.support.http.SessionData;
import org.eclipse.jetty.util.component.LifeCycle;

public interface EventListenerContainer
extends LifeCycle {
    public void setSessionContext(NetworkAddress var1) throws Exception;

    public SessionData getListener(String var1) throws Exception;

    public void putListener(String var1, SessionData var2) throws Exception;

    public boolean hasListener(String var1) throws Exception;
}
