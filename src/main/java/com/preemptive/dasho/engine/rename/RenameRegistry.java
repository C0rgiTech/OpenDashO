package com.preemptive.dasho.engine.rename;

import com.preemptive.dasho.bytecode.model.ClassName;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class RenameRegistry {
    private Map<ClassName, String> names = new HashMap<ClassName, String>();
    private Set<String> assignedNames = new HashSet<String>();

    public void put(String param1, ClassName param2) {
        if (param1 != null && param2 != null) {
            this.names.put(param2, param1);
            this.assignedNames.add(param1);
            return;
        }
    }

    public String lookup(ClassName param1) {
        ClassName v3;
        if (param1 == null) {
            return null;
        }
        String v2 = this.names.get(param1);
        if (v2 != null || (v3 = param1.getOuterClass()) == null) {
            return v2;
        }
        return this.lookup(v3);
    }

    public Set<String> keySet() {
        return this.assignedNames;
    }
}
