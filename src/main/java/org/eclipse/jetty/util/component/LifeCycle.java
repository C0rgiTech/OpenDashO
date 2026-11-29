package org.eclipse.jetty.util.component;

import java.util.EventListener;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.annotation.ManagedOperation;

@ManagedObject(value="Lifecycle Interface for startable components")
public interface LifeCycle {
    @ManagedOperation(description="Starts the instance", category="ACTION")
    public void start() throws Exception;

    @ManagedOperation(description="Stops the instance", category="ACTION")
    public void stop() throws Exception;

    public boolean isRunning();

    public boolean isStarted();

    public boolean isStarting();

    public boolean isStopping();

    public boolean isStopped();

    public boolean isFailed();

    public static interface Listener
    extends EventListener {
        default public void lifeCycleStarting(LifeCycle param1) {
        }

        default public void lifeCycleStarted(LifeCycle param1) {
        }

        default public void lifeCycleFailure(LifeCycle param1, Throwable param2) {
        }

        default public void lifeCycleStopping(LifeCycle param1) {
        }

        default public void lifeCycleStopped(LifeCycle param1) {
        }
    }
}

