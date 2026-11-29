package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.gui.controls.ListModelAdapter;

public class PropertyEntry
implements Comparable<PropertyEntry> {
    private int orderIndex;
    private ListModelAdapter<String> valueHolder;

    public PropertyEntry(int param1, ListModelAdapter<String> param2) {
        this.orderIndex = param1;
        this.valueHolder = param2;
    }

    public String getValue() {
        return (String)this.valueHolder.get(this.orderIndex);
    }

    public void setValue(String param1) {
        this.valueHolder.set(this.orderIndex, param1);
    }

    @Override
    public int compareTo(PropertyEntry param1) {
        return this.getValue().compareTo(param1.getValue());
    }
}
