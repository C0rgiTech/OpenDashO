package com.preemptive.dasho.bytecode.model;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

public final class TypeKeyedList<E> {
    private final LinkedList<E> entries = new LinkedList();
    private final Map<Class<?>, E> instancesByType = new HashMap();

    private final void replaceSameType(E param1) {
        E v2 = this.instancesByType.remove(param1.getClass());
        if (v2 != null) {
            this.entries.remove(v2);
        }
        this.instancesByType.put(param1.getClass(), param1);
    }

    public TypeKeyedList<E> addFirst(E param1) {
        if (param1 == null) {
            return this;
        }
        this.replaceSameType(param1);
        this.entries.addFirst(param1);
        return this;
    }

    public TypeKeyedList<E> addLast(E param1) {
        if (param1 == null) {
            return this;
        }
        this.replaceSameType(param1);
        this.entries.addLast(param1);
        return this;
    }

    public TypeKeyedList<E> addAll(E ... param1) {
        if (param1 == null) {
            return this;
        }
        int v2 = param1.length;
        int v3 = 0;
        while (v3 < v2) {
            E v4 = param1[v3];
            this.addLast(v4);
            ++v3;
        }
        return this;
    }

    public LinkedList<E> snapshot() {
        return new LinkedList<E>(this.entries);
    }
}
