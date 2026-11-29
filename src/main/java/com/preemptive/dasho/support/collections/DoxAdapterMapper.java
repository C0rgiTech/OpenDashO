package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.project.model.AdapterFactory;
import com.preemptive.dasho.engine.ObfuscationStep;
import com.preemptive.dasho.support.collections.ValueProvider2;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class DoxAdapterMapper<TDoxType, TAdapter extends ValueProvider2<TDoxType>> {
    private AdapterFactory<TDoxType, TAdapter> adapterFactory;

    public DoxAdapterMapper(AdapterFactory<TDoxType, TAdapter> param1) {
        this.adapterFactory = param1;
    }

    public List<TAdapter> toAdapters(List<TDoxType> param1, ObfuscationStep param2) {
        ArrayList<TAdapter> v3 = new ArrayList<TAdapter>();
        Iterator<TDoxType> v4 = param1.iterator();
        while (v4.hasNext()) {
            TDoxType v5 = v4.next();
            v3.add(this.adapterFactory.create(v5, param2));
        }
        return v3;
    }

    public List<TDoxType> toDoxTypes(List<TAdapter> param1) {
        ArrayList v2 = new ArrayList();
        for (ValueProvider2 v4 : param1) {
            v2.add(v4.getType());
        }
        return v2;
    }
}
