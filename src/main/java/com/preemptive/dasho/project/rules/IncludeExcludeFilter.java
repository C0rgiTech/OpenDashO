package com.preemptive.dasho.project.rules;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;

public class IncludeExcludeFilter<T, P>
implements Predicate<P> {
    private final Set<T> included;
    private final Predicate<P> includePredicate;
    private final Set<T> excluded;
    private final Predicate<P> excludePredicate;

    public IncludeExcludeFilter() {
        this(HashSet.class);
    }

    public <SET extends Set<T>> IncludeExcludeFilter(Class<SET> param1) {
        try {
            this.included = (Set)param1.getDeclaredConstructor(new Class[0]).newInstance(new Object[0]);
            this.excluded = (Set)param1.getDeclaredConstructor(new Class[0]).newInstance(new Object[0]);
            this.includePredicate = this.included instanceof Predicate ? (Predicate<P>)(Predicate)this.included : new ContainsPredicate<P>((Set<P>)(Set)this.included);
            if (this.excluded instanceof Predicate) {
                this.excludePredicate = (Predicate)((Object)this.excluded);
                return;
            }
            this.excludePredicate = new ContainsPredicate<P>((Set<P>)(Set)this.excluded);
            return;
        }
        catch (RuntimeException v2) {
            throw v2;
        }
        catch (Exception v2) {
            throw new RuntimeException(v2);
        }
    }

    public void include(T param1) {
        this.included.add(param1);
    }

    public void exclude(T param1) {
        this.excluded.add(param1);
    }

    @Override
    public boolean test(P param1) {
        if (!this.included.isEmpty() && !this.includePredicate.test(param1)) {
            return false;
        }
        if (this.excludePredicate.test(param1)) return false;
        return true;
    }

    public int size() {
        return this.included.size() + this.excluded.size();
    }

    public String toString() {
        return String.format("%s@%x{i=%s,ip=%s,e=%s,ep=%s}", this.getClass().getSimpleName(), this.hashCode(), this.included, this.includePredicate == this.included ? "SELF" : this.includePredicate, this.excluded, this.excludePredicate == this.excluded ? "SELF" : this.excludePredicate);
    }

    private static class ContainsPredicate<T>
    implements Predicate<T> {
        private final Set<T> set;

        public ContainsPredicate(Set<T> param1) {
            this.set = param1;
        }

        @Override
        public boolean test(T param1) {
            return this.set.contains(param1);
        }

        public String toString() {
            return "CONTAINS";
        }
    }
}
