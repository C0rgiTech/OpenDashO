package com.preemptive.dasho;

import com.preemptive.dasho.BytecodeMethodModel;
import com.preemptive.dasho.ClassInfo;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class MemberReferenceIndex {
    private Map<ClassInfo, Map<String, Set<String>>> references = new HashMap<ClassInfo, Map<String, Set<String>>>();

    public void add(ClassInfo param1, BytecodeMethodModel param2) {
        String v4;
        Set<String> v5;
        Map<String, Set<String>> v3 = this.references.get(param1);
        if (v3 == null) {
            v3 = new HashMap<String, Set<String>>();
            this.references.put(param1, v3);
        }
        if ((v5 = v3.get(v4 = MemberReferenceIndex.toClassName(param2.getDescriptor().getValue()))) == null) {
            v5 = new HashSet<String>();
            v3.put(v4, v5);
        }
        if (param2.getRenamedName() != null) {
            v5.add(param2.getRenamedName());
            return;
        }
        if (param2.isRenamed()) return;
        v5.add(param2.computeOriginalName());
    }

    public Set<String> getReferences(BytecodeMethodModel param1) {
        HashSet<String> v2 = new HashSet<String>();
        this.collect(param1.ownerClass, MemberReferenceIndex.toClassName(param1.getDescriptor().getValue()), v2);
        return v2;
    }

    private final void collect(ClassInfo param1, String param2, Set<String> param3) {
        Object v5;
        Map<String, Set<String>> v4 = this.references.get(param1);
        if (v4 != null && (v5 = v4.get(param2)) != null) {
            param3.addAll((Collection<String>)v5);
        }
        if ((v5 = param1.getSuperclass()) != null) {
            this.collect((ClassInfo)v5, param2, param3);
        }
    }

    private static String toClassName(String param0) {
        int v1 = param0.lastIndexOf(41);
        if (v1 > 0) {
            return param0.substring(0, v1 + 1);
        }
        return param0;
    }
}

