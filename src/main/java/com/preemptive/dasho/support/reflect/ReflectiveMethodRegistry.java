package com.preemptive.dasho.support.reflect;

import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.attributes.MethodParameters;
import com.preemptive.dasho.project.rules.PropertyAccessorDescriptor;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

public class ReflectiveMethodRegistry {
    private final String className;
    private Map<String, MethodSet> methodSets = new HashMap<String, MethodSet>();
    private Map<String, String> getterIndex = new HashMap<String, String>();
    private Map<String, String> setterIndex = new HashMap<String, String>();

    public ReflectiveMethodRegistry(String param1) {
        this.className = param1;
    }

    public void setGetter(String param1, Method param2) {
        this.getMethodSet((String)param1).getter = param2;
        if (param2 != null) {
            this.getterIndex.put(param2.getName(), param1);
        }
    }

    public void setSetter(String param1, Method param2) {
        this.getMethodSet((String)param1).setter = param2;
        if (param2 != null) {
            this.setterIndex.put(param2.getName(), param1);
        }
    }

    public void addGetter(String param1, Method param2) {
        this.getMethodSet((String)param1).isGetter = param2;
        if (param2 != null) {
            this.getterIndex.put(param2.getName(), param1);
        }
    }

    public void addSetter(String param1, Method param2) {
        this.getMethodSet((String)param1).isSetter = param2;
        if (param2 != null) {
            this.setterIndex.put(param2.getName(), param1);
        }
    }

    private final String resolvePropertyName(String param1) {
        String v2 = this.getterIndex.get(param1);
        String v3 = this.setterIndex.get(param1);
        if (v2 == null || v3 == null) {
            if (v3 == null) {
                return v2;
            }
        } else {
            if (!v2.equals(v3)) {
                return null;
            }
            return v2;
        }
        return v3;
    }

    public PropertyAccessorDescriptor findAccessor(BytecodeMethodModel param1) {
        int v6;
        String v4;
        String v2;
        block2: {
            MethodSet v5;
            block3: {
                block1: {
                    v2 = param1.getOriginalName();
                    PropertyAccessorDescriptor v3 = null;
                    v4 = this.resolvePropertyName(v2);
                    if (v4 == null) return v3;
                    v5 = this.getMethodSet(v4);
                    if (!this.matchesSignature(v5.getter, param1)) break block1;
                    break block2;
                }
                if (this.matchesSignature(v5.isGetter, param1)) {
                    v6 = 1;
                    return new PropertyAccessorDescriptor(v6, v4);
                }
                if (!this.matchesSignature(v5.setter, param1)) break block3;
            }
            if (!this.matchesSignature(v5.isSetter, param1)) return null;
            v6 = 1;
            return new PropertyAccessorDescriptor(v6, v4);
        }
        v6 = v2.startsWith("is") ? 3 : 0;
        return new PropertyAccessorDescriptor(v6, v4);
    }

    private final boolean matchesSignature(Method param1, BytecodeMethodModel param2) {
        boolean v3 = false;
        if (param1 != null && param2 != null) {
            String v5;
            String v4 = param2.getOriginalName();
            if (param1.getName().equals(v4) && (v5 = param2.getOwnerName()).equals(MethodParameters.formatParameters(param1))) {
                v3 = true;
            }
        }
        return v3;
    }

    private final MethodSet getMethodSet(String param1) {
        MethodSet v2 = this.methodSets.get(param1);
        if (v2 == null) {
            v2 = new MethodSet();
            v2.propertyName = param1;
            this.methodSets.put(param1, v2);
        }
        return v2;
    }

    public int hashCode() {
        return this.className.hashCode();
    }

    public boolean equals(Object param1) {
        return this.className.equals(((ReflectiveMethodRegistry)param1).className);
    }

    private class MethodSet {
        public String propertyName;
        public Method getter;
        public Method isGetter;
        public Method setter;
        public Method isSetter;

        private MethodSet() {
        }

        public int hashCode() {
            return this.propertyName.hashCode();
        }

        public boolean equals(Object param1) {
            return this.propertyName.equals(((MethodSet)param1).propertyName);
        }

    }
}
