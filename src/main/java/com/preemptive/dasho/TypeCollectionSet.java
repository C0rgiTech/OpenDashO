package com.preemptive.dasho;

import com.preemptive.dasho.ImmutableList;
import com.preemptive.dasho.KeyIndexConverter;
import com.preemptive.dasho.MutableDexPool;
import com.preemptive.dasho.MutableStringIndex;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.TypeMultimap;
import java.util.Collection;
import java.util.Iterator;
import javax.annotation.Nullable;

public class TypeCollectionSet
extends KeyIndexConverter<TypeCollectionSet.TypeCollectionKey<? extends Collection<? extends CharSequence>>>
implements TypeMultimap<CharSequence, TypeCollectionSet.TypeCollectionKey<? extends Collection<? extends CharSequence>>> {
    public TypeCollectionSet(@NonNull MutableDexPool param1) {
        super(param1);
    }

    public void addCollection(@NonNull Collection<? extends CharSequence> param1) {
        TypeCollectionKey<Collection<? extends CharSequence>> v2;
        Integer v3;
        if (param1.size() <= 0 || (v3 = this.values.put(v2 = new TypeCollectionKey<Collection<? extends CharSequence>>(param1), 0)) != null) return;
        Iterator<? extends CharSequence> v4 = param1.iterator();
        while (v4.hasNext()) {
            CharSequence v5 = v4.next();
            ((MutableStringIndex)this.owner.typePool).add(v5);
        }
        return;
    }

    @Override
    @NonNull
    public Collection<? extends CharSequence> getCollection(TypeCollectionKey<? extends Collection<? extends CharSequence>> param1) {
        if (param1 == null) {
            return ImmutableList.asList2();
        }
        return param1.types;
    }

    public int compareTo(@Nullable TypeCollectionKey<? extends Collection<? extends CharSequence>> param1) {
        if (param1 == null || param1.types.size() == 0) {
            return 0;
        }
        return super.getItemIndex(param1);
    }

    public static class TypeCollectionKey<TypeCollection extends Collection<? extends CharSequence>>
    implements Comparable<TypeCollectionKey<? extends Collection<? extends CharSequence>>> {
        @NonNull
        public TypeCollection types;

        public TypeCollectionKey(@NonNull TypeCollection param1) {
            this.types = param1;
        }

        public int hashCode() {
            int v1 = 1;
            Iterator v2 = this.types.iterator();
            while (v2.hasNext()) {
                CharSequence v3 = (CharSequence)v2.next();
                v1 = v1 * 31 + v3.toString().hashCode();
            }
            return v1;
        }

        public boolean equals(Object param1) {
            CharSequence v5;
            if (!(param1 instanceof TypeCollectionKey)) {
                return false;
            }
            TypeCollectionKey v2 = (TypeCollectionKey)param1;
            if (this.types.size() != v2.types.size()) {
                return false;
            }
            Iterator v3 = v2.types.iterator();
            Iterator v4 = this.types.iterator();
            do {
                if (v4.hasNext()) continue;
                return true;
            } while ((v5 = (CharSequence)v4.next()).toString().equals(((CharSequence)v3.next()).toString()));
            return false;
        }

        public String toString() {
            StringBuilder v1 = new StringBuilder();
            Iterator v2 = this.types.iterator();
            while (v2.hasNext()) {
                CharSequence v3 = (CharSequence)v2.next();
                v1.append(v3.toString());
            }
            return v1.toString();
        }

        @Override
        public int compareTo(TypeCollectionKey<? extends Collection<? extends CharSequence>> param1) {
            Iterator v2 = param1.types.iterator();
            Iterator v3 = this.types.iterator();
            while (v3.hasNext()) {
                CharSequence v4 = (CharSequence)v3.next();
                if (!v2.hasNext()) {
                    return 1;
                }
                int v5 = v4.toString().compareTo(((CharSequence)v2.next()).toString());
                if (v5 != 0) {
                    return v5;
                }
            }
            if (v2.hasNext()) {
                return -1;
            }
            return 0;
        }
    }
}

