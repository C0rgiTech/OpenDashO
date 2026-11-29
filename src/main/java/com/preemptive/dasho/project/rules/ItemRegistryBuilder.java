package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.collections.CaseInsensitiveLookup;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class ItemRegistryBuilder<I> {
    private final Map<String, I> items = new HashMap<String, I>();

    public static <I> ItemRegistryBuilder<I> create() {
        return new ItemRegistryBuilder<I>();
    }

    public ItemRegistryBuilder<I> put(String param1, I param2) {
        ArgumentAssertions.checkNotEmpty(param1, "ID");
        ArgumentAssertions.checkNotNull(param2, "Item");
        this.items.put(param1.toLowerCase(Locale.ROOT), param2);
        return this;
    }

    public CaseInsensitiveLookup<I> build() {
        return new CaseInsensitiveLookup<I>(this.items);
    }

    public String toString() {
        return this.items.toString();
    }
}
