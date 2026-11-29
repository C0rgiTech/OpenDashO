package org.eclipse.jetty.util.component;

import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.annotation.ManagedOperation;

@ManagedObject
public interface Destroyable {
    @ManagedOperation(description="Destroys this component", category="ACTION")
    public void destroy();
}

