package com.preemptive.dasho;

import com.preemptive.dasho.AttributeContext;
import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.eclipse.jetty.util.component.ContainerLifeCycle;
import org.eclipse.jetty.util.component.Dumpable;

public class SessionCache2
extends ContainerLifeCycle
implements AttributeContext {
    private final Map<String, Object> sessions = new HashMap<String, Object>();

    @Override
    public synchronized void setAttribute(String param1, Object param2) {
        var v3 = this.sessions.put(param1, param2);
        this.updateBean(v3, param2);
    }

    @Override
    public synchronized void removeAttribute(String param1) {
        var v2 = this.sessions.remove(param1);
        if (v2 != null) {
            this.removeBean(v2);
        }
    }

    @Override
    public synchronized Object getAttribute(String param1) {
        return this.sessions.get(param1);
    }

    @Override
    public synchronized java.util.Enumeration<String> getAttributeNames() {
        return java.util.Collections.enumeration(this.sessions.keySet());
    }

    @Override
    public synchronized void clear() {
        this.sessions.clear();
        this.removeBeans();
    }

    @Override
    public void dump(Appendable param1, String param2) throws IOException {
        Dumpable.dumpObject(param1, this);
        Dumpable.dumpMap(param1, param2, this.sessions, true);
    }

    @Override
    public String toString() {
        return String.format("%s@%x{size=%d}", this.getClass().getSimpleName(), this.hashCode(), this.sessions.size());
    }
}

