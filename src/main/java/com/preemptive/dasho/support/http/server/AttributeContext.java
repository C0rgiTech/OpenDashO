package com.preemptive.dasho.support.http.server;

import java.util.Collections;
import java.util.Enumeration;
import java.util.Set;

public interface AttributeContext {
    public void removeAttribute(String var1);

    public void setAttribute(String var1, Object var2);

    public Object getAttribute(String var1);

    public Enumeration<String> getAttributeNames();

    public void clear();

    public static AttributeContext unwrap(AttributeContext param0) {
        while (param0 instanceof Wrapper) {
            param0 = ((Wrapper)param0).getWrapped();
        }
        return param0;
    }

    public static abstract class Wrapper
    implements AttributeContext {
        public final AttributeContext wrapped;

        public Wrapper(AttributeContext param1) {
            this.wrapped = param1;
        }

        public AttributeContext getWrapped() {
            return this.wrapped;
        }

        @Override
        public void removeAttribute(String param1) {
            this.wrapped.removeAttribute(param1);
        }

        @Override
        public void setAttribute(String param1, Object param2) {
            this.wrapped.setAttribute(param1, param2);
        }

        @Override
        public Object getAttribute(String param1) {
            return this.wrapped.getAttribute(param1);
        }

        @Override
        public Enumeration<String> getAttributeNames() {
            return this.wrapped.getAttributeNames();
        }

        @Override
        public void clear() {
            this.wrapped.clear();
        }
    }
}
