package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.bytecode.model.MemberType;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.stream.Collectors;

public class CategorizedTypeReferences {
    private final ClassName type;
    private final Map<MemberType, SortedSet<String>> valuesByCategory;

    public CategorizedTypeReferences(ClassName param1) {
        this.type = param1;
        this.valuesByCategory = new HashMap<MemberType, SortedSet<String>>();
    }

    public final void mergeFrom(CategorizedTypeReferences param1) {
        for (MemberType v3 : param1.valuesByCategory.keySet()) {
            this.getOrCreateCategory(v3).addAll((Collection<String>)param1.valuesByCategory.get((Object)v3));
        }
    }

    public ClassName getType() {
        return this.type;
    }

    public final void addValue(String param1, MemberType param2) {
        SortedSet<String> v3 = this.getOrCreateCategory(param2);
        v3.add(param1);
    }

    public Collection<MemberType> getNonEmptyCategories() {
        return this.valuesByCategory.keySet().stream().filter(param1 -> !this.valuesByCategory.get(param1).isEmpty()).sorted().collect(Collectors.toList());
    }

    public SortedSet<String> getOrCreateCategory(MemberType param1) {
        return this.valuesByCategory.computeIfAbsent(param1, param0 -> new TreeSet());
    }

    public SortedSet<String> getAllValues() {
        TreeSet<String> v1 = new TreeSet<String>();
        for (SortedSet<String> v3 : this.valuesByCategory.values()) {
            v1.addAll(v3);
        }
        return v1;
    }
}
