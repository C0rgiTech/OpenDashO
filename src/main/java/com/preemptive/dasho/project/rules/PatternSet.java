package com.preemptive.dasho.project.rules;

import java.util.AbstractSet;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Pattern;

public class PatternSet
extends AbstractSet<String>
implements Predicate<String> {
    private final Set<String> includes = new HashSet<String>();
    private final Set<String> excludes = Collections.unmodifiableSet(this.includes);
    private Pattern pattern;

    @Override
    public Iterator<String> iterator() {
        return this.excludes.iterator();
    }

    @Override
    public int size() {
        return this.includes.size();
    }

    @Override
    public boolean test(String param1) {
        boolean v2 = this.includes.add(param1);
        if (v2) {
            this.clear2();
        }
        return v2;
    }

    @Override
    public boolean remove(Object param1) {
        boolean v2 = this.includes.remove(param1);
        if (v2) {
            this.clear2();
        }
        return v2;
    }

    @Override
    public boolean isEmpty() {
        return this.includes.isEmpty();
    }

    @Override
    public void clear() {
        this.includes.clear();
        this.pattern = null;
    }

    private final void clear2() {
        StringBuilder v1 = new StringBuilder();
        v1.append("^(");
        Iterator<String> v2 = this.includes.iterator();
        boolean bl = true;
        while (true) {
            String v3 = null;
            if (!bl || (bl = false) || !true) {
                v1.append('(');
                v1.append(v3);
                v1.append(')');
            }
            if (!v2.hasNext()) {
                v1.append(")$");
                this.pattern = Pattern.compile(v1.toString());
                return;
            }
            v3 = v2.next();
            if (v1.length() <= 2) continue;
            v1.append('|');
        }
    }

    public boolean addPattern(String param1) {
        if (this.pattern == null) return false;
        if (!this.pattern.matcher(param1).matches()) return false;
        return true;
    }
}
