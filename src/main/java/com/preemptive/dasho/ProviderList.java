package com.preemptive.dasho;

import com.preemptive.dasho.AbstractObjectElement;
import com.preemptive.dasho.ConstantValueFactory;
import com.preemptive.dasho.EncodedValue;
import com.preemptive.dasho.ImmutableList;
import com.preemptive.dasho.ListValue;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
import java.util.Collection;
import java.util.List;

public class ProviderList
extends AbstractObjectElement
implements EncodedValue {
    @NonNull
    public final ImmutableList<? extends EncodedValue> providers;

    public ProviderList(@NonNull Collection<? extends PriorityValue> param1) {
        this.providers = ConstantValueFactory.filterValues(param1);
    }

    public static ProviderList createmx0(@NonNull ListValue param0) {
        if (param0 instanceof ProviderList) {
            return (ProviderList)param0;
        }
        return new ProviderList(param0.getEntries());
    }

    @NonNull
    public ImmutableList<? extends EncodedValue> getProviders() {
        return this.providers;
    }
    @Override
    @NonNull
    public List<? extends PriorityValue> getEntries() {
        return (List<? extends PriorityValue>)(List)this.providers;
    }

}

