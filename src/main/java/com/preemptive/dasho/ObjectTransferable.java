package com.preemptive.dasho;

import com.preemptive.dasho.AbstractModelType;
import com.preemptive.dasho.ClassModelInfo;
import com.preemptive.dasho.NonNull;
import java.awt.datatransfer.DataFlavor;
import java.util.Set;

public abstract class ObjectTransferable
extends AbstractModelType {
    private static final long serialVersionUID = 42L;
    public ClassModelInfo transferData;

    public ObjectTransferable(DataFlavor param1) {
        super(param1);
    }

    public ObjectTransferable(DataFlavor param1, @NonNull Set<String> param2, ClassModelInfo param3, short param4, String param5) {
        super(param1, param2, param4, param5);
        this.transferData = param3;
    }

    public ClassModelInfo getTransferData() {
        return this.transferData;
    }
}

