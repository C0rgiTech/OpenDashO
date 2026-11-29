package com.preemptive.dasho;

import com.preemptive.dasho.ClassModelInfo;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.ObjectTransferable;
import com.preemptive.dasho.TypeSignatureFormatter;
import java.awt.datatransfer.DataFlavor;
import java.util.Set;

public class InfoFieldTransferable
extends ObjectTransferable
implements Comparable<InfoFieldTransferable> {
    public static final DataFlavor DATA_FLAVOR = new DataFlavor(InfoFieldTransferable.class, "InfoField");
    private static final long serialVersionUID = 42L;
    private String text;

    public InfoFieldTransferable() {
        super(DATA_FLAVOR);
    }

    public InfoFieldTransferable(ClassModelInfo param1, @NonNull Set<String> param2, short param3, String param4, String param5) {
        super(DATA_FLAVOR, param2, param1, param3, param4);
        this.text = TypeSignatureFormatter.getTypeName(param5);
    }

    public boolean equals(Object param1) {
        return param1 instanceof InfoFieldTransferable && this.compareTo((InfoFieldTransferable)param1) == 0;
    }

    public int hashCode() {
        return this.name.hashCode();
    }

    @Override
    public int compareTo(InfoFieldTransferable param1) {
        return this.name.compareTo(param1.name);
    }

    public String getText() {
        return this.text;
    }
    @Override
    public int getSize() {
        return this.name == null ? 0 : this.name.length();
    }
}

