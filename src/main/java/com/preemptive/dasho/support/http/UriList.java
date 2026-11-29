package com.preemptive.dasho.support.http;

import java.net.URI;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class UriList
extends AbstractList<Object> {
    private final Set<URI> knownUris = new HashSet<URI>();
    private final List<URI> uriList = new ArrayList<URI>();

    public boolean contains(URI param1) {
        return this.knownUris.contains(param1);
    }

    public void add(URI param1) {
        this.knownUris.add(param1);
        this.uriList.add(param1);
    }

    public URI get(int param1) {
        return this.uriList.get(param1);
    }

    @Override
    public int size() {
        return this.uriList.size();
    }

    public Object set(int param1, Object param2) {
        URI v3 = this.uriList.set(param1, (URI)param2);
        this.knownUris.remove(v3);
        this.knownUris.add((URI)param2);
        if (this.uriList.size() != this.knownUris.size()) {
            this.knownUris.addAll(this.uriList);
        }
        return v3;
    }

    @Override
    public void add(int param1, Object param2) {
        this.uriList.add(param1, (URI)param2);
        this.knownUris.add((URI)param2);
    }

    @Override
    public URI remove(int param1) {
        URI v2 = this.uriList.remove(param1);
        this.knownUris.remove(v2);
        if (this.uriList.size() != this.knownUris.size()) {
            this.knownUris.addAll(this.uriList);
        }
        return v2;
    }

    @Override
    public boolean contains(Object param1) {
        return this.knownUris.contains(param1);
    }
}
