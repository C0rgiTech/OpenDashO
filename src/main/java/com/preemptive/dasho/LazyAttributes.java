package com.preemptive.dasho;

import com.preemptive.dasho.AsyncRequestWrapper;
import com.preemptive.dasho.AttributeContext;
import com.preemptive.dasho.AttributesMap;
import java.util.Set;

public class LazyAttributes
implements AttributeContext {
    private final AttributeContext defaultAttributes = new AttributesMap();
    private AsyncRequestWrapper attributes;

    public void initialize(String param1, String param2, String param3, String param4, String param5) {
        this.attributes = new AsyncRequestWrapper(this.defaultAttributes, param1, param2, param3, param4, param5);
    }

    private final AttributeContext current() {
        AttributeContext attributeContext;
        if (this.attributes == null) {
            attributeContext = this.defaultAttributes;
            return attributeContext;
        }
        attributeContext = this.attributes;
        return attributeContext;
    }

    @Override
    public void removeAttribute(String param1) {
        this.current().removeAttribute(param1);
    }

    @Override
    public void setAttribute(String param1, Object param2) {
        this.current().setAttribute(param1, param2);
    }

    @Override
    public Object getAttribute(String param1) {
        return this.current().getAttribute(param1);
    }

    @Override
    public java.util.Enumeration<String> getAttributeNames() {
        return this.current().getAttributeNames();
    }

    @Override
    public void clear() {
        this.current().clear();
        this.attributes = null;
    }
}

