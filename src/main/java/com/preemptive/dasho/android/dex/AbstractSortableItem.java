package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.bytecode.model.NamedTypedItem;
import com.preemptive.dasho.annotations.NonNull;
import java.util.Comparator;

public abstract class AbstractSortableItem
implements NamedTypedItem {
    public static final Comparator<NamedTypedItem> SORT_COMPARATOR = new Comparator<NamedTypedItem>(){

        @Override
        public int compare(@NonNull NamedTypedItem param1, @NonNull NamedTypedItem param2) {
            return param1.getName().compareTo(param2.getName());
        }
    };

    @Override
    public int hashCode() {
        int v1 = this.getName().hashCode();
        return v1 * 31 + this.getType().hashCode();
    }

    @Override
    public boolean equals(Object param1) {
        if (param1 == null) return false;
        if (!(param1 instanceof NamedTypedItem)) return false;
        NamedTypedItem v2 = (NamedTypedItem)param1;
        if (!this.getName().equals(v2.getName())) return false;
        if (!this.getType().equals(v2.getType())) return false;
        return true;
    }

    @Override
    public int compareTo(NamedTypedItem param1) {
        int v2 = this.getName().compareTo(param1.getName());
        if (v2 != 0) {
            return v2;
        }
        return this.getType().compareTo(param1.getType());
    }
}
