package com.preemptive.dasho.bytecode.analysis;

import java.util.ArrayList;

public class ObjectArrayStack<T> {
    private ArrayList<T> elements;

    public ObjectArrayStack(int param1) {
        this.elements = new ArrayList(param1);
    }

    public void push(T param1) {
        this.elements.add(param1);
    }

    public T pop() {
        ArrayList<T> arrayList = this.elements;
        return arrayList.remove(arrayList.size() - 1);
    }

    public boolean isEmpty() {
        return this.elements.isEmpty();
    }
}
