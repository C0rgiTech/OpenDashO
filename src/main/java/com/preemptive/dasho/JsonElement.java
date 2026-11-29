package com.preemptive.dasho;

import com.preemptive.dasho.JsonArray;
import com.preemptive.dasho.JsonObject;
import com.preemptive.dasho.JsonSerializationSupport;
import com.preemptive.dasho.JsonWriter2;
import com.preemptive.dasho.ScalarValueNode;
import com.preemptive.dasho.UnitValue;
import java.io.IOException;
import java.io.StringWriter;

public abstract class JsonElement {
    public boolean isJsonArray() {
        return this instanceof JsonArray;
    }

    public boolean isJsonObject() {
        return this instanceof JsonObject;
    }

    public boolean isJsonPrimitive() {
        return this instanceof ScalarValueNode;
    }

    public boolean isJsonNull() {
        return this instanceof UnitValue;
    }

    public JsonObject getAsJsonObject() {
        if (this.isJsonObject()) {
            return (JsonObject)this;
        }
        throw new IllegalStateException("Not a JSON Object: " + this);
    }

    public JsonArray getAsJsonArray() {
        if (this.isJsonArray()) {
            return (JsonArray)this;
        }
        throw new IllegalStateException("Not a JSON Array: " + this);
    }

    public ScalarValueNode getAsJsonPrimitive() {
        if (this.isJsonPrimitive()) {
            return (ScalarValueNode)this;
        }
        throw new IllegalStateException("Not a JSON Primitive: " + this);
    }

    public boolean asBoolean() {
        throw new UnsupportedOperationException(this.getClass().getSimpleName());
    }

    public String getAsString() {
        throw new UnsupportedOperationException(this.getClass().getSimpleName());
    }

    public int deepHashCode() {
        throw new UnsupportedOperationException(this.getClass().getSimpleName());
    }

    public String toString() {
        try {
            StringWriter v1 = new StringWriter();
            JsonWriter2 v2 = new JsonWriter2(v1);
            v2.setLenient(true);
            JsonSerializationSupport.writeObject(this, v2);
            return v1.toString();
        }
        catch (IOException v1) {
            throw new AssertionError((Object)v1);
        }
    }
}

