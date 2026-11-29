package com.preemptive.dasho;

import com.preemptive.dasho.NetworkAddress;
import com.preemptive.dasho.SessionData;
import org.eclipse.jetty.util.component.LifeCycle;

public interface EventListenerContainer
extends LifeCycle {
    public void setSessionContext(NetworkAddress var1) throws Exception;

    public SessionData getListener(String var1) throws Exception;

    public void putListener(String var1, SessionData var2) throws Exception;

    public boolean hasListener(String var1) throws Exception;
}

