package com.preemptive.dasho;

import com.preemptive.dasho.ClassModel;
import com.preemptive.dasho.ElementHolder;
import com.preemptive.dasho.JavaTypeProperty;
import com.preemptive.dasho.PatternMatcher;
import com.preemptive.dasho.SupertypeExpressionFilter;
import com.preemptive.exception.DashOError;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Collectors;

public class ProviderRegistry
extends SupertypeExpressionFilter {
    private final Supplier<Collection<? extends ClassModel<?>>>[] providerSuppliers;

    @SafeVarargs
    public ProviderRegistry(String param1, BooleanSupplier param2, Supplier<Collection<? extends ClassModel<?>>> ... param3) {
        super(param1, param2);
        this.providerSuppliers = param3;
    }

    @Override
    public void loadProviders() {
        Supplier<Collection<? extends ClassModel<?>>>[] v1 = this.providerSuppliers;
        int v2 = v1.length;
        int v3 = 0;
        while (v3 < v2) {
            Supplier<Collection<? extends ClassModel<?>>> v4 = v1[v3];
            this.setProviders(v4.get());
            ++v3;
        }
        return;
    }

    public List<ClassModel<?>> getProviders() {
        ArrayList<ClassModel<?>> v1 = new ArrayList<ClassModel<?>>();
        for (Supplier<Collection<? extends ClassModel<?>>> supplier : this.providerSuppliers) {
            v1.addAll(supplier.get());
        }
        return v1;
    }

    @Override
    public Collection<Collection<? extends ElementHolder>> getProviderCollection() {
        return Arrays.stream(this.providerSuppliers).map(Supplier::get).collect(Collectors.toList());
    }

    private final void setProviders(Collection<? extends ClassModel<?>> param1) {
        for (ClassModel<?> v3 : param1) {
            v3.getSimpleName();
        }
    }
}

