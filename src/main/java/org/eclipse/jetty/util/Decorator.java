package org.eclipse.jetty.util;

public interface Decorator {
    public <T> T decorate(T var1);

    public void reportDeprecation(Object var1);
}

