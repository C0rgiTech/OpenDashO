package com.preemptive.dasho.bytecode.attributes;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.http.HttpContext;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PropertyBackedAttributes
implements HttpContext {
    private final HttpContext parentAttributes;
    private final Map<String, Object> localAttributes = new ConcurrentHashMap<String, Object>();

    public PropertyBackedAttributes() {
        this(null);
    }

    public PropertyBackedAttributes(HttpContext param1) {
        this.parentAttributes = param1;
    }

    @Override
    public Object getAttribute(String param1) {
        ArgumentAssertions.checkNotNull(param1, "Id");
        var v2 = this.localAttributes.get(param1);
        if (v2 == null && this.parentAttributes != null) {
            v2 = this.parentAttributes.getAttribute(param1);
        }
        return v2;
    }

    @Override
    public void setAttribute(String param1, Object param2) {
        ArgumentAssertions.checkNotNull(param1, "Id");
        if (param2 != null) {
            this.localAttributes.put(param1, param2);
            return;
        }
        this.localAttributes.remove(param1);
    }

    public String toString() {
        return this.localAttributes.toString();
    }
}
