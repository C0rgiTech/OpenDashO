package com.preemptive.dasho.support.http.server;

import org.eclipse.jetty.util.Attachable;

public interface TestAndSetAttachable<T>
extends Attachable<T> {
    public boolean bridge$isValid(T var1);
}
