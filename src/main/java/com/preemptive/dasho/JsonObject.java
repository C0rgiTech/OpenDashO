package com.preemptive.dasho;

import com.preemptive.dasho.JsonElement;
import com.preemptive.dasho.LinkedTreeMap;
import com.preemptive.dasho.UnitValue;
import java.util.Map;
import java.util.Set;

public final class JsonObject
extends JsonElement {
    private final LinkedTreeMap<String, JsonElement> members = new LinkedTreeMap();

    public void add(String param1, JsonElement param2) {
        this.members.put(param1, param2 == null ? UnitValue.INSTANCE : param2);
    }

    public Set<Map.Entry<String, JsonElement>> entrySet() {
        return this.members.entrySet();
    }

    public JsonElement get(String param1) {
        return this.members.get(param1);
    }

    public JsonObject getAsJsonObject(String param1) {
        return (JsonObject)this.members.get(param1);
    }

    public boolean equals(Object param1) {
        if (param1 == this) return true;
        if (!(param1 instanceof JsonObject)) return false;
        if (!((JsonObject)param1).members.equals(this.members)) return false;
        return true;
    }

    public int hashCode() {
        return this.members.hashCode();
    }
}

