package com.preemptive.dasho;

import com.preemptive.dasho.AbstractModelType;
import java.awt.datatransfer.DataFlavor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.Set;

public class InfoAnnotationTransferable
extends AbstractModelType
implements Comparable<InfoAnnotationTransferable> {
    public AbstractModelType source;
    public static final DataFlavor FLAVOR = new DataFlavor(InfoAnnotationTransferable.class, "InfoAnnotation");

    public InfoAnnotationTransferable() {
        super(FLAVOR);
    }

    public InfoAnnotationTransferable(AbstractModelType param1, String param2) {
        super(FLAVOR);
        this.source = param1;
        this.name = param2;
    }

    public AbstractModelType getSource() {
        return this.source;
    }

    @Override
    public int compareTo(InfoAnnotationTransferable param1) {
        return this.name.compareTo(param1.name);
    }

    public static Iterator<InfoAnnotationTransferable> collectAnnotations(AbstractModelType param0, Set<String> param1) {
        ArrayList v2 = new ArrayList();
        if (param1 == null || param1.isEmpty()) {
            return v2.listIterator();
        }
        ArrayList<String> v3 = new ArrayList<String>();
        v3.addAll(param1);
        Collections.sort(v3);
        v3.stream().forEach(param2 -> v2.add(new InfoAnnotationTransferable(param0, (String)param2)));
        return v2.listIterator();
    }

    @Override
    public int getSize() {
        return this.name == null ? 0 : this.name.length();
    }
}

