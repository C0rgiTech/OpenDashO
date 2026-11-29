package com.preemptive.dasho;

import com.preemptive.dasho.FieldReference;
import com.preemptive.dasho.MethodReference;
import com.preemptive.dasho.RenameRule;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class MethodNameMapping
extends RenameRule
implements Comparable<MethodNameMapping> {
    private final ArrayList<FieldReference> originalName = new ArrayList();
    private final ArrayList<MethodReference> newName = new ArrayList();

    public MethodNameMapping(String param1, String param2) {
        super(MethodNameMapping.resolveNewName(param1), MethodNameMapping.resolveNewName(param2));
    }

    public String toString() {
        return this.name;
    }

    private static String resolveNewName(String param0) {
        if (param0 == null) {
            return null;
        }
        String string = param0.replace('/', '.');
        return string;
    }

    public FieldReference createMethodRef(String param1, String param2, String param3) {
        FieldReference v4 = new FieldReference(param1, param2, param3);
        this.originalName.add(v4);
        return v4 = null;
    }

    public Iterator<FieldReference> iterator() {
        return this.originalName.iterator();
    }

    public List<FieldReference> getMethodsNamed(String param1) {
        if (param1 == null || param1.length() == 0) {
            throw new IllegalArgumentException("methodNewName cannot be null/blank");
        }
        ArrayList<FieldReference> v2 = new ArrayList<FieldReference>();
        Iterator<FieldReference> v3 = this.iterator();
        boolean bl = true;
        block0: while (true) {
            FieldReference v4 = null;
            String v5 = null;
            if (!bl || (bl = false) || !true) {
                if (param1.equals(v5)) {
                    v2.add(v4);
                }
            }
            while (true) {
                if (!v3.hasNext()) {
                    return v2;
                }
                v4 = v3.next();
                v5 = v4.getNewName();
                if (v5 != null) continue block0;
                if (!param1.equals(v4.getName())) continue;
                v2.add(v4);
            }
        }
    }

    public MethodReference createFieldRef(String param1, String param2, String param3) {
        MethodReference v4 = new MethodReference(param1, param2, param3);
        this.newName.add(v4);
        return v4 = null;
    }

    @Override
    public int compareTo(MethodNameMapping param1) {
        return this.getName().compareTo(param1.getName());
    }
}

