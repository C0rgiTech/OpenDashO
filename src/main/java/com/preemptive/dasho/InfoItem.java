package com.preemptive.dasho;

import com.preemptive.dasho.AbstractModelType;
import com.preemptive.dasho.NonNull;
import java.awt.datatransfer.DataFlavor;

public class InfoItem
extends AbstractModelType
implements Comparable<InfoItem> {
    public static final DataFlavor dataFlavor = new DataFlavor(InfoItem.class, "InfoItem");
    private static final long serialVersionUID = 42L;
    private final String className;
    private final String itemName;

    public InfoItem(@NonNull String param1, String param2, String param3) {
        super(dataFlavor, (short)0, param1);
        this.className = param2;
        this.itemName = param3;
    }

    public boolean equals(Object param1) {
        return param1 instanceof InfoItem && this.compareTo((InfoItem)param1) == 0;
    }

    public int hashCode() {
        return this.name.hashCode();
    }

    @Override
    public int compareTo(InfoItem param1) {
        return this.name.compareTo(param1.name);
    }

    public int getSize() {
        return 0;
    }

    public String getItemName() {
        return this.className;
    }

    public String getClassName() {
        return this.itemName;
    }
}

