package com.preemptive.dasho;

import com.preemptive.dasho.AttributeContext;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicReference;
import org.eclipse.jetty.util.component.Dumpable;

public class AttributesMap
implements AttributeContext,
Dumpable {
    private final AtomicReference<ConcurrentMap<String, Object>> attributes = new AtomicReference();

    private final ConcurrentMap<String, Object> getMap() {
        return this.attributes.get();
    }

    private final ConcurrentMap<String, Object> getOrCreateMap() {
        ConcurrentMap<String, Object> v1;
        do {
            if ((v1 = this.getMap()) == null) continue;
            return v1;
        } while (!this.attributes.compareAndSet(null, v1 = new ConcurrentHashMap<String, Object>()));
        return v1;
    }

    @Override
    public void removeAttribute(String param1) {
        ConcurrentMap<String, Object> v2 = this.getMap();
        if (v2 != null) {
            v2.remove(param1);
        }
    }

    @Override
    public void setAttribute(String param1, Object param2) {
        if (param2 == null) {
            this.removeAttribute(param1);
            return;
        }
        this.getOrCreateMap().put(param1, param2);
    }

    @Override
    public Object getAttribute(String param1) {
        ConcurrentMap<String, Object> v2 = this.getMap();
        if (v2 == null) {
            return null;
        }
        var v0 = v2.get(param1);
        return v0;
    }

    @Override
    public Enumeration<String> getAttributeNames() {
        ConcurrentMap<String, Object> v1 = this.getMap();
        return Collections.enumeration(v1 == null ? Collections.<String>emptyList() : v1.keySet());
    }

    public Set<Map.Entry<String, Object>> entrySet() {
        ConcurrentMap<String, Object> v1 = this.getMap();
        return v1 == null ? Collections.emptySet() : v1.entrySet();
    }

    public static Enumeration<String> enumerationOf(AttributeContext param0) {
        if (param0 instanceof AttributesMap) {
            return Collections.enumeration(((AttributesMap)param0).keys());
        }
        ArrayList<String> v1 = new ArrayList<String>(Collections.list(param0.getAttributeNames()));
        return Collections.enumeration(v1);
    }

    @Override
    public void clear() {
        ConcurrentMap<String, Object> v1 = this.getMap();
        if (v1 != null) {
            v1.clear();
        }
    }

    public String toString() {
        ConcurrentMap<String, Object> v1 = this.getMap();
        if (v1 == null) {
            return "{}";
        }
        String string = v1.toString();
        return string;
    }

    private final Set<String> keys() {
        Set<String> set;
        ConcurrentMap<String, Object> v1 = this.getMap();
        if (v1 == null) {
            set = Collections.emptySet();
            return set;
        }
        set = v1.keySet();
        return set;
    }

    @Override
    public void dump(Appendable param1, String param2) throws IOException {
        Dumpable.dump(param1, param2, String.format("%s@%x", this.getClass().getSimpleName(), this.hashCode()), this.getMap());
    }
}

