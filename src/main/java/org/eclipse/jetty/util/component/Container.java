package org.eclipse.jetty.util.component;

import java.util.Collection;

public interface Container {
    public boolean addBean(Object var1);

    public Collection<Object> getBeans();

    public <T> T getBean(Class<T> var1);

    public boolean removeBean(Object var1);

    public boolean isManaged(Object var1);
}

