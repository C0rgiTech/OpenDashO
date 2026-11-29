package com.preemptive.dasho;

import com.preemptive.dasho.AdapterFactory;
import com.preemptive.dasho.DoxClassEntry;
import com.preemptive.dasho.ObfuscationStep;
import com.preemptive.dasho.dox.model.EntryClassesType;
import com.preemptive.dasho.dox.model.ObjectFactory;

public class EntryClassesAdapterFactory
implements AdapterFactory<EntryClassesType, DoxClassEntry> {
    private final ObjectFactory objectFactory;

    public EntryClassesAdapterFactory(ObjectFactory param1) {
        this.objectFactory = param1;
    }

    public DoxClassEntry create(EntryClassesType param1, ObfuscationStep param2) {
        return new DoxClassEntry(param1, this.objectFactory);
    }

    public DoxClassEntry create(ObfuscationStep param1) {
        return new DoxClassEntry(this.objectFactory.createEntryClassesType(), this.objectFactory);
    }
}

