package com.preemptive.dasho.support.json;

import java.io.IOException;

public abstract class JsonReaderHelper {
    public static JsonReaderHelper INSTANCE;

    public abstract void promoteNameToValue(JsonReader var1) throws IOException;
}
