package com.preemptive.dasho;

import com.preemptive.dasho.DefaultingPropertyReader;
import com.preemptive.dasho.PropertyStore;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Deprecated
public class BasicHttpParams
extends DefaultingPropertyReader
implements Serializable,
Cloneable {
    private static final long serialVersionUID = -7086398485908701455L;
    private final Map<String, Object> parameters = new ConcurrentHashMap<String, Object>();

    @Override
    public Object getParameter(String param1) {
        return this.parameters.get(param1);
    }

    @Override
    public PropertyStore setParameter(String param1, Object param2) {
        if (param1 == null) {
            return this;
        }
        if (param2 == null) {
            this.parameters.remove(param1);
            return this;
        }
        this.parameters.put(param1, param2);
        return this;
    }

    @Override
    public PropertyStore copy() {
        PropertyStore propertyStore;
        try {
            propertyStore = (PropertyStore)this.clone();
        }
        catch (CloneNotSupportedException cloneNotSupportedException) {
            throw new UnsupportedOperationException("Cloning not supported");
        }
        return propertyStore;
    }

    public Object clone() throws CloneNotSupportedException {
        BasicHttpParams v1 = (BasicHttpParams)super.clone();
        this.setDefaults(v1);
        return v1;
    }

    public void setDefaults(PropertyStore param1) {
        for (Map.Entry<String, Object> v3 : this.parameters.entrySet()) {
            param1.setParameter(v3.getKey(), v3.getValue());
        }
    }

    @Override
    public Set<String> getParameterNames() {
        return new HashSet<String>(this.parameters.keySet());
    }

    public String toString() {
        return "[parameters=" + this.parameters + "]";
    }
}

