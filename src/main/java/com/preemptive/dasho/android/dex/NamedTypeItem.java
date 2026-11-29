package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.bytecode.constantpool.ConstantValueFactory;
import com.preemptive.dasho.support.collections.FunctionConverter;
import com.preemptive.dasho.bytecode.model.NamedTypedItem;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.PriorityValue;
import javax.annotation.Nullable;

public class NamedTypeItem
extends AbstractSortableItem {
    @NonNull
    public final String name;
    @NonNull
    public final EncodedValue type;
    private static final FunctionConverter<NamedTypeItem, NamedTypedItem> INSTANCES = new FunctionConverter<NamedTypeItem, NamedTypedItem>(){

        public boolean test(@NonNull NamedTypedItem param1) {
            return param1 instanceof NamedTypeItem;
        }

        @NonNull
        public NamedTypeItem apply(@NonNull NamedTypedItem param1) {
            return NamedTypeItem.createyyi(param1);
        }
    };

    public NamedTypeItem(@NonNull String param1, @NonNull PriorityValue param2) {
        this.name = param1;
        this.type = ConstantValueFactory.toTypedValue(param2);
    }

    public static NamedTypeItem createyyi(NamedTypedItem param0) {
        if (param0 instanceof NamedTypeItem) {
            return (NamedTypeItem)param0;
        }
        return new NamedTypeItem(param0.getName(), param0.getType());
    }

    @Override
    @NonNull
    public String getName() {
        return this.name;
    }

    @Override
    @NonNull
    public PriorityValue getType() {
        return this.type;
    }

    @NonNull
    public static ImmutableHashSet<NamedTypeItem> listOf(@Nullable Iterable<? extends NamedTypedItem> param0) {
        return INSTANCES.transform(param0);
    }
}
