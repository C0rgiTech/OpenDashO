package com.preemptive.dasho;

import com.preemptive.dasho.JsonArray;
import com.preemptive.dasho.JsonElement;
import com.preemptive.dasho.JsonObject;
import com.preemptive.dasho.JsonReader;
import com.preemptive.dasho.JsonToken;
import com.preemptive.dasho.ScalarValueNode;
import com.preemptive.dasho.UnitValue;
import java.io.IOException;
import java.io.Reader;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Map;

public final class JsonTreeReader
extends JsonReader {
    private static final Reader UNREADABLE_READER = new Reader(){

        @Override
        public int read(char[] param1, int param2, int param3) throws IOException {
            throw new AssertionError();
        }

        @Override
        public void close() throws IOException {
            throw new AssertionError();
        }
    };
    private static final Object SENTINEL = new Object();
    private Object[] stack = new Object[32];
    private int stackSize = 0;
    private String[] pathNames = new String[32];
    private int[] pathIndices = new int[32];

    public JsonTreeReader(JsonElement param1) {
        super(UNREADABLE_READER);
        this.push(param1);
    }

    @Override
    public void beginArray() throws IOException {
        this.expect(JsonToken.BEGIN_ARRAY);
        JsonArray v1 = (JsonArray)this.peekStack();
        this.push(v1.iterator());
        this.pathIndices[this.stackSize - 1] = 0;
    }

    @Override
    public void endArray() throws IOException {
        this.expect(JsonToken.END_ARRAY);
        this.popStack();
        this.popStack();
        if (this.stackSize > 0) {
            int n = this.stackSize - 1;
            this.pathIndices[n] = this.pathIndices[n] + 1;
        }
    }

    @Override
    public void beginObject() throws IOException {
        this.expect(JsonToken.BEGIN_OBJECT);
        JsonObject v1 = (JsonObject)this.peekStack();
        this.push(v1.entrySet().iterator());
    }

    @Override
    public void endObject() throws IOException {
        this.expect(JsonToken.END_OBJECT);
        this.popStack();
        this.popStack();
        if (this.stackSize > 0) {
            int n = this.stackSize - 1;
            this.pathIndices[n] = this.pathIndices[n] + 1;
        }
    }

    @Override
    public boolean hasNext() throws IOException {
        JsonToken v1 = this.peek();
        return v1 != JsonToken.END_OBJECT && v1 != JsonToken.END_ARRAY;
    }

    @Override
    public JsonToken peek() throws IOException {
        if (this.stackSize == 0) {
            return JsonToken.END_DOCUMENT;
        }
        var v1 = this.peekStack();
        if (v1 instanceof Iterator) {
            JsonToken jsonToken;
            Iterator v3 = (Iterator)v1;
            boolean v4 = this.stack[this.stackSize - 2] instanceof JsonObject;
            if (v3.hasNext()) {
                if (!v4) {
                    this.push(v3.next());
                    return this.peek();
                }
                return JsonToken.NAME;
            }
            if (v4) {
                jsonToken = JsonToken.END_OBJECT;
                return jsonToken;
            }
            jsonToken = JsonToken.END_ARRAY;
            return jsonToken;
        }
        if (v1 instanceof JsonObject) {
            return JsonToken.BEGIN_OBJECT;
        }
        if (v1 instanceof JsonArray) {
            return JsonToken.BEGIN_ARRAY;
        }
        ScalarValueNode v22 = null;
        if (v1 instanceof ScalarValueNode) {
            v22 = (ScalarValueNode)v1;
            if (v22.isString()) {
                return JsonToken.STRING;
            }
        } else {
            if (!(v1 instanceof UnitValue)) {
                if (v1 != SENTINEL) throw new AssertionError();
                throw new IllegalStateException("JsonReader is closed");
            }
            return JsonToken.NULL;
        }
        if (v22.isBoolean()) {
            return JsonToken.BOOLEAN;
        }
        if (!v22.isNumber()) throw new AssertionError();
        return JsonToken.NUMBER;
    }

    private final Object peekStack() {
        return this.stack[this.stackSize - 1];
    }

    private final Object popStack() {
        var v1 = this.stack[--this.stackSize];
        this.stack[this.stackSize] = null;
        return v1;
    }

    private final void expect(JsonToken param1) throws IOException {
        if (this.peek() != param1) {
            throw new IllegalStateException("Expected " + (Object)((Object)param1) + " but was " + (Object)((Object)this.peek()) + this.locationString());
        }
    }

    @Override
    public String nextName() throws IOException {
        String v3;
        this.expect(JsonToken.NAME);
        Iterator v1 = (Iterator)this.peekStack();
        Map.Entry v2 = (Map.Entry)v1.next();
        this.pathNames[this.stackSize - 1] = v3 = (String)v2.getKey();
        this.push(v2.getValue());
        return v3;
    }

    @Override
    public String nextString() throws IOException {
        JsonToken v1 = this.peek();
        if (v1 != JsonToken.STRING && v1 != JsonToken.NUMBER) {
            throw new IllegalStateException("Expected " + (Object)((Object)JsonToken.STRING) + " but was " + (Object)((Object)v1) + this.locationString());
        }
        String v2 = ((ScalarValueNode)this.popStack()).getAsString();
        if (this.stackSize <= 0) return v2;
        int n = this.stackSize - 1;
        this.pathIndices[n] = this.pathIndices[n] + 1;
        return v2;
    }

    @Override
    public boolean nextBoolean() throws IOException {
        this.expect(JsonToken.BOOLEAN);
        boolean v1 = ((ScalarValueNode)this.popStack()).asBoolean();
        if (this.stackSize > 0) {
            int n = this.stackSize - 1;
            this.pathIndices[n] = this.pathIndices[n] + 1;
        }
        return v1;
    }

    @Override
    public void nextNull() throws IOException {
        this.expect(JsonToken.NULL);
        this.popStack();
        if (this.stackSize > 0) {
            int n = this.stackSize - 1;
            this.pathIndices[n] = this.pathIndices[n] + 1;
        }
    }

    @Override
    public double nextDouble() throws IOException {
        JsonToken v1 = this.peek();
        if (v1 != JsonToken.NUMBER && v1 != JsonToken.STRING) {
            throw new IllegalStateException("Expected " + (Object)((Object)JsonToken.NUMBER) + " but was " + (Object)((Object)v1) + this.locationString());
        }
        double v2 = ((ScalarValueNode)this.peekStack()).asDouble();
        if (!this.isLenient()) {
            if (Double.isNaN(v2)) throw new NumberFormatException("JSON forbids NaN and infinities: " + v2);
            if (Double.isInfinite(v2)) {
                throw new NumberFormatException("JSON forbids NaN and infinities: " + v2);
            }
        }
        this.popStack();
        if (this.stackSize <= 0) return v2;
        int n = this.stackSize - 1;
        this.pathIndices[n] = this.pathIndices[n] + 1;
        return v2;
    }

    @Override
    public long nextLong() throws IOException {
        JsonToken v1 = this.peek();
        if (v1 != JsonToken.NUMBER && v1 != JsonToken.STRING) {
            throw new IllegalStateException("Expected " + (Object)((Object)JsonToken.NUMBER) + " but was " + (Object)((Object)v1) + this.locationString());
        }
        long v2 = ((ScalarValueNode)this.peekStack()).asLong();
        this.popStack();
        if (this.stackSize <= 0) return v2;
        int n = this.stackSize - 1;
        this.pathIndices[n] = this.pathIndices[n] + 1;
        return v2;
    }

    @Override
    public int nextInt() throws IOException {
        JsonToken v1 = this.peek();
        if (v1 != JsonToken.NUMBER && v1 != JsonToken.STRING) {
            throw new IllegalStateException("Expected " + (Object)((Object)JsonToken.NUMBER) + " but was " + (Object)((Object)v1) + this.locationString());
        }
        int v2 = ((ScalarValueNode)this.peekStack()).deepHashCode();
        this.popStack();
        if (this.stackSize <= 0) return v2;
        int n = this.stackSize - 1;
        this.pathIndices[n] = this.pathIndices[n] + 1;
        return v2;
    }

    public final JsonElement nextJsonElement() throws IOException {
        JsonToken v1 = this.peek();
        if (v1 == JsonToken.NAME || v1 == JsonToken.END_ARRAY || v1 == JsonToken.END_OBJECT || v1 == JsonToken.END_DOCUMENT) {
            throw new IllegalStateException("Unexpected " + (Object)((Object)v1) + " when reading a JsonElement.");
        }
        JsonElement v2 = (JsonElement)this.peekStack();
        this.skipValue();
        return v2;
    }

    @Override
    public void close() throws IOException {
        this.stack = new Object[]{SENTINEL};
        this.stackSize = 1;
    }

    @Override
    public void skipValue() throws IOException {
        if (this.peek() == JsonToken.NAME) {
            this.nextName();
            this.pathNames[this.stackSize - 2] = "null";
        } else {
            this.popStack();
            if (this.stackSize > 0) {
                this.pathNames[this.stackSize - 1] = "null";
            }
        }
        if (this.stackSize <= 0) return;
        int n = this.stackSize - 1;
        this.pathIndices[n] = this.pathIndices[n] + 1;
    }

    @Override
    public String toString() {
        return this.getClass().getSimpleName() + this.locationString();
    }

    public void promoteNameToValue() throws IOException {
        this.expect(JsonToken.NAME);
        Iterator v1 = (Iterator)this.peekStack();
        Map.Entry v2 = (Map.Entry)v1.next();
        this.push(v2.getValue());
        this.push(new ScalarValueNode((String)v2.getKey()));
    }

    private final void push(Object param1) {
        if (this.stackSize == this.stack.length) {
            int v2 = this.stackSize << 1;
            this.stack = Arrays.copyOf(this.stack, v2);
            this.pathIndices = Arrays.copyOf(this.pathIndices, v2);
            this.pathNames = Arrays.copyOf(this.pathNames, v2);
        }
        this.stack[this.stackSize++] = param1;
    }

    @Override
    public String getPath() {
        StringBuilder v1 = new StringBuilder().append('$');
        int v2 = 0;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                ++v2;
            }
            if (v2 >= this.stackSize) {
                return v1.toString();
            }
            if (this.stack[v2] instanceof JsonArray) {
                if (++v2 >= this.stackSize || !(this.stack[v2] instanceof Iterator)) continue;
                v1.append('[').append(this.pathIndices[v2]).append(']');
                continue;
            }
            if (!(this.stack[v2] instanceof JsonObject) || ++v2 >= this.stackSize || !(this.stack[v2] instanceof Iterator)) continue;
            v1.append('.');
            if (this.pathNames[v2] == null) continue;
            v1.append(this.pathNames[v2]);
        }
    }

    private final String locationString() {
        return " at path " + this.getPath();
    }
}

