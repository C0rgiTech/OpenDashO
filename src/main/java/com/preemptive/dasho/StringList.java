package com.preemptive.dasho;

import com.preemptive.dasho.TextEscaper;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class StringList
extends TextEscaper
implements Iterable<String> {
    public final List<String> values = new ArrayList<String>();

    public StringList(String ... param1) {
        this(true, param1);
    }

    public StringList(boolean param1, String ... param2) {
        super(param1);
        int v3 = param2.length;
        int v4 = 0;
        while (v4 < v3) {
            String v5 = param2[v4];
            this.appendEscaped(v5);
            ++v4;
        }
        return;
    }

    @Override
    public void appendDocumentStart(StringBuffer param1) {
        this.values.add(param1.toString());
    }

    public int size() {
        return this.values.size();
    }

    public boolean isEmpty() {
        return this.values.isEmpty();
    }

    public List<String> getSortedValues() {
        return this.values;
    }

    @Override
    public Iterator<String> iterator() {
        return this.values.iterator();
    }

    public String toString() {
        ArrayList<String> v1 = new ArrayList<String>();
        Iterator<String> v2 = this.iterator();
        while (v2.hasNext()) {
            String v3 = v2.next();
            v1.add(v3);
        }
        return ((Object)v1).toString();
    }
}

