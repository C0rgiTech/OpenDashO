package com.preemptive.dasho.support.reflect;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Iterator;
import java.util.Map;

public final class SerializationUtils {
    public static int readHeader(ObjectInputStream param0) throws IOException {
        return param0.readInt();
    }

    public static <K, V> void writeMap(Map<K, V> param0, ObjectOutputStream param1) throws IOException {
        param1.writeInt(param0.size());
        Iterator<Map.Entry<K, V>> v2 = param0.entrySet().iterator();
        while (v2.hasNext()) {
            Map.Entry<K, V> v3 = v2.next();
            param1.writeObject(v3.getKey());
            param1.writeObject(v3.getValue());
        }
        return;
    }

    public static <K, V> void readMap(Map<K, V> param0, ObjectInputStream param1, int param2) throws IOException, ClassNotFoundException {
        int v3 = 0;
        while (v3 < param2) {
            var v4 = param1.readObject();
            var v5 = param1.readObject();
            param0.put((K)v4, (V)v5);
            ++v3;
        }
        return;
    }
}
