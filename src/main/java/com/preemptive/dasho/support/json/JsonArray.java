package com.preemptive.dasho.support.json;

import com.preemptive.dasho.support.collections.ScalarValueNode;
import com.preemptive.dasho.support.collections.UnitValue;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class JsonArray
extends JsonElement
implements Iterable<JsonElement> {
    private final List<JsonElement> elements = new ArrayList<JsonElement>();

    public void addString(String param1) {
        this.elements.add(param1 == null ? UnitValue.INSTANCE : new ScalarValueNode(param1));
    }

    public void addElement(JsonElement param1) {
        if (param1 == null) {
            param1 = UnitValue.INSTANCE;
        }
        this.elements.add(param1);
    }

    @Override
    public Iterator<JsonElement> iterator() {
        return this.elements.iterator();
    }

    @Override
    public String getAsString() {
        if (this.elements.size() == 1) {
            return this.elements.get(0).getAsString();
        }
        throw new IllegalStateException();
    }

    @Override
    public int deepHashCode() {
        if (this.elements.size() == 1) {
            return this.elements.get(0).deepHashCode();
        }
        throw new IllegalStateException();
    }

    @Override
    public boolean asBoolean() {
        if (this.elements.size() == 1) {
            return this.elements.get(0).asBoolean();
        }
        throw new IllegalStateException();
    }

    public boolean equals(Object param1) {
        if (param1 == this) return true;
        if (!(param1 instanceof JsonArray)) return false;
        if (!((JsonArray)param1).elements.equals(this.elements)) return false;
        return true;
    }

    public int hashCode() {
        return this.elements.hashCode();
    }
}
