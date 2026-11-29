package com.preemptive.dasho;

import com.preemptive.dasho.DeprecatedNameProvider;
import com.preemptive.dasho.PropertyStore;
import java.util.Set;

@Deprecated
public abstract class DefaultingPropertyReader
implements PropertyStore,
DeprecatedNameProvider {
    @Override
    public long getLong(String param1, long param2) {
        var v4 = this.getParameter(param1);
        if (v4 == null) {
            return param2;
        }
        return (Long)v4;
    }

    @Override
    public int getInt(String param1, int param2) {
        var v3 = this.getParameter(param1);
        if (v3 == null) {
            return param2;
        }
        return (Integer)v3;
    }

    @Override
    public boolean getBoolean(String param1, boolean param2) {
        var v3 = this.getParameter(param1);
        if (v3 == null) {
            return param2;
        }
        return (Boolean)v3;
    }

    @Override
    public Set<String> getParameterNames() {
        throw new UnsupportedOperationException();
    }
}

