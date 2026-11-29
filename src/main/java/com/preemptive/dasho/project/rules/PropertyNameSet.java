package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.support.http.server.MappedResource;
import com.preemptive.dasho.support.http.server.PathMappings;
import com.preemptive.dasho.support.io.PathSpec2;
import java.util.AbstractSet;
import java.util.Iterator;
import java.util.Objects;
import java.util.function.Predicate;

public class PropertyNameSet
extends AbstractSet<String>
implements Predicate<String> {
    private final PathMappings<Boolean> nameMatcher = new PathMappings();

    @Override
    public boolean test(String param1) {
        if (this.nameMatcher.getMatch(param1) == null) return false;
        return true;
    }

    @Override
    public int size() {
        return this.nameMatcher.size();
    }

    private final PathSpec2 lookup(Object param1) {
        if (param1 == null) {
            return null;
        }
        if (param1 instanceof PathSpec2) {
            return (PathSpec2)param1;
        }
        return PathSpec2.from(Objects.toString(param1));
    }

    public boolean containsName(String param1) {
        return this.nameMatcher.addMapping(PathSpec2.from(param1), Boolean.TRUE);
    }

    @Override
    public boolean remove(Object param1) {
        return this.nameMatcher.removeMapping(this.lookup(param1));
    }

    @Override
    public void clear() {
        this.nameMatcher.clear();
    }

    @Override
    public Iterator<String> iterator() {
        final Iterator<MappedResource<Boolean>> v1 = this.nameMatcher.iterator();
        return new Iterator<String>(){

            @Override
            public boolean hasNext() {
                return v1.hasNext();
            }

            @Override
            public String next() {
                return ((MappedResource)v1.next()).getPathSpec().getDeclaration();
            }
        };
    }
}
