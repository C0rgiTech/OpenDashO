package com.preemptive.dasho;

import com.preemptive.dasho.AccessFlags;
import com.preemptive.dasho.InfoAnnotationTransferable;
import com.preemptive.dasho.NamedFeature;
import com.preemptive.dasho.NonNull;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

public abstract class AbstractModelType
extends AccessFlags
implements Serializable,
Transferable,
NamedFeature {
    public String name;
    public Set<String> superTypeNames = new HashSet<String>();
    private final DataFlavor dataFlavor;

    public AbstractModelType(DataFlavor param1) {
        super(0);
        this.dataFlavor = param1;
    }

    public AbstractModelType(DataFlavor param1, short param2, String param3) {
        super(param2);
        this.dataFlavor = param1;
        this.name = param3;
    }

    public AbstractModelType(DataFlavor param1, @NonNull Set<String> param2, short param3, String param4) {
        super(param3);
        this.superTypeNames = param2;
        this.dataFlavor = param1;
        this.name = param4;
    }

    public String getName() {
        return this.name;
    }

    @Override
    public String getName2() {
        return this.getName();
    }

    @Override
    @NonNull
    public Set<String> getClassNames() {
        return this.superTypeNames;
    }

    @Override
    public DataFlavor[] getTransferDataFlavors() {
        return new DataFlavor[]{this.dataFlavor};
    }

    @Override
    @NonNull
    public Object getTransferData(DataFlavor param1) throws UnsupportedFlavorException {
        if (this.dataFlavor.equals(param1)) {
            return this;
        }
        throw new UnsupportedFlavorException(param1);
    }

    @Override
    public boolean isDataFlavorSupported(DataFlavor param1) {
        return this.dataFlavor.equals(param1);
    }

    public Iterator<InfoAnnotationTransferable> iterateSuperTypes() {
        return InfoAnnotationTransferable.collectAnnotations(this, this.superTypeNames);
    }
}

