package com.preemptive.dasho;

import com.preemptive.dasho.FilterChainHandler;
import org.eclipse.jetty.util.annotation.ManagedAttribute;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.component.LifeCycle;

@ManagedObject(value="Handler of Multiple Handlers")
public interface HandlerContainer
extends LifeCycle {
    @ManagedAttribute(value="handlers in this container")
    public FilterChainHandler[] getHandlers();

    @ManagedAttribute(value="all contained handlers")
    public FilterChainHandler[] getChildHandlers();

    public FilterChainHandler[] getChildHandlersByClass(Class<?> var1);
}

