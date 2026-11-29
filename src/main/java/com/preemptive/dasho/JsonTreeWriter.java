package com.preemptive.dasho;

import com.preemptive.dasho.JsonArray;
import com.preemptive.dasho.JsonElement;
import com.preemptive.dasho.JsonObject;
import com.preemptive.dasho.JsonWriter2;
import com.preemptive.dasho.ScalarValueNode;
import com.preemptive.dasho.UnitValue;
import java.io.IOException;
import java.io.Writer;
import java.util.ArrayList;
import java.util.List;

public final class JsonTreeWriter
extends JsonWriter2 {
    private static final Writer DUMMY_WRITER = new Writer(){

        @Override
        public void write(char[] param1, int param2, int param3) {
            throw new AssertionError();
        }

        @Override
        public void flush() throws IOException {
            throw new AssertionError();
        }

        @Override
        public void close() throws IOException {
            throw new AssertionError();
        }
    };
    private static final ScalarValueNode CLOSED = new ScalarValueNode("closed");
    private final List<JsonElement> stack = new ArrayList<JsonElement>();
    private String name;
    private JsonElement value = UnitValue.INSTANCE;

    public JsonTreeWriter() {
        super(DUMMY_WRITER);
    }

    public JsonElement getValue() {
        if (!this.stack.isEmpty()) {
            throw new IllegalStateException("Expected one JSON element but was " + this.stack);
        }
        return this.value;
    }

    private final JsonElement peek() {
        List<JsonElement> list = this.stack;
        return list.get(list.size() - 1);
    }

    private final void addValue(JsonElement param1) {
        if (this.name != null) {
            if (!param1.isJsonNull() || this.getSerializeNulls()) {
                JsonObject v2 = (JsonObject)this.peek();
                v2.add(this.name, param1);
            }
            this.name = null;
            return;
        }
        if (!this.stack.isEmpty()) {
            JsonElement v2 = this.peek();
            if (!(v2 instanceof JsonArray)) throw new IllegalStateException();
            ((JsonArray)v2).addElement(param1);
            return;
        }
        this.value = param1;
    }

    @Override
    public JsonWriter2 beginArray() throws IOException {
        JsonArray v1 = new JsonArray();
        this.addValue(v1);
        this.stack.add(v1);
        return this;
    }

    @Override
    public JsonWriter2 endArray() throws IOException {
        if (!this.stack.isEmpty() && this.name == null) {
            JsonElement v1 = this.peek();
            if (v1 instanceof JsonArray) {
                List<JsonElement> list = this.stack;
                list.remove(list.size() - 1);
                return this;
            }
        } else {
            throw new IllegalStateException();
        }
        throw new IllegalStateException();
    }

    @Override
    public JsonWriter2 beginObject() throws IOException {
        JsonObject v1 = new JsonObject();
        this.addValue(v1);
        this.stack.add(v1);
        return this;
    }

    @Override
    public JsonWriter2 endObject() throws IOException {
        if (this.stack.isEmpty()) throw new IllegalStateException();
        if (this.name != null) {
            throw new IllegalStateException();
        }
        JsonElement v1 = this.peek();
        if (!(v1 instanceof JsonObject)) throw new IllegalStateException();
        List<JsonElement> list = this.stack;
        list.remove(list.size() - 1);
        return this;
    }

    @Override
    public JsonWriter2 name(String param1) throws IOException {
        if (param1 == null) {
            throw new NullPointerException("name == null");
        }
        if (this.stack.isEmpty()) throw new IllegalStateException();
        if (this.name == null) {
            JsonElement v2 = this.peek();
            if (!(v2 instanceof JsonObject)) throw new IllegalStateException();
            this.name = param1;
            return this;
        }
        throw new IllegalStateException();
    }

    @Override
    public JsonWriter2 valueString(String param1) throws IOException {
        if (param1 == null) {
            return this.nullValue();
        }
        this.addValue(new ScalarValueNode(param1));
        return this;
    }

    @Override
    public JsonWriter2 nullValue() throws IOException {
        this.addValue(UnitValue.INSTANCE);
        return this;
    }

    @Override
    public JsonWriter2 valueBoolean(boolean param1) throws IOException {
        this.addValue(new ScalarValueNode(param1));
        return this;
    }

    @Override
    public JsonWriter2 valueBooleanObject(Boolean param1) throws IOException {
        if (param1 == null) {
            return this.nullValue();
        }
        this.addValue(new ScalarValueNode(param1));
        return this;
    }

    @Override
    public JsonWriter2 valueLong(long param1) throws IOException {
        this.addValue(new ScalarValueNode(param1));
        return this;
    }

    @Override
    public JsonWriter2 valueNumber(Number param1) throws IOException {
        double v2;
        if (param1 == null) {
            return this.nullValue();
        }
        if (!this.isLenient() && (Double.isNaN(v2 = param1.doubleValue()) || Double.isInfinite(v2))) {
            throw new IllegalArgumentException("JSON forbids NaN and infinities: " + param1);
        }
        this.addValue(new ScalarValueNode(param1));
        return this;
    }

    @Override
    public void flush() throws IOException {
    }

    @Override
    public void close() throws IOException {
        if (!this.stack.isEmpty()) {
            throw new IOException("Incomplete document");
        }
        this.stack.add(CLOSED);
    }
}

