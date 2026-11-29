package com.preemptive.dasho;

import com.preemptive.dasho.DashORuntimeException2;
import com.preemptive.dasho.FileProcessingException;
import com.preemptive.dasho.HttpGeneratorStub;
import com.preemptive.dasho.HttpParserStub;
import com.preemptive.dasho.JsonElement;
import com.preemptive.dasho.JsonReader;
import com.preemptive.dasho.JsonSerializationSupport;
import com.preemptive.dasho.JsonToken;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;

public final class JsonTreeParser {
    @Deprecated
    public JsonTreeParser() {
    }

    public static JsonElement parseString(String param0) throws HttpParserStub {
        return JsonTreeParser.parseReader(new StringReader(param0));
    }

    public static JsonElement parseReader(Reader param0) throws HttpGeneratorStub, HttpParserStub {
        try {
            JsonReader v1 = new JsonReader(param0);
            JsonElement v2 = JsonTreeParser.parse(v1);
            if (!v2.isJsonNull() && v1.peek() != JsonToken.END_DOCUMENT) {
                throw new HttpParserStub("Did not consume the entire document.");
            }
            return v2;
        }
        catch (FileProcessingException v1) {
            throw new HttpParserStub(v1);
        }
        catch (IOException v1) {
            throw new HttpGeneratorStub(v1);
        }
        catch (NumberFormatException exception) {
            throw new HttpParserStub(exception);
        }
    }

    public static JsonElement parse(JsonReader param0) throws HttpGeneratorStub, HttpParserStub {
        JsonElement v22222222;
        boolean v1 = param0.isLenient();
        param0.setLenient(true);
        try {
            v22222222 = JsonSerializationSupport.readObject(param0);
        }
        catch (OutOfMemoryError outOfMemory) {
            throw new DashORuntimeException2("Failed parsing JSON source: " + param0 + " to Json", outOfMemory);
        }
        catch (StackOverflowError stackOverflow) {
            throw new DashORuntimeException2("Failed parsing JSON source: " + param0 + " to Json", stackOverflow);
        }
        param0.setLenient(v1);
        return v22222222;
    }
}

