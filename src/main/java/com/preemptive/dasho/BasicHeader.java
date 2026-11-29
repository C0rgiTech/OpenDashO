package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.HttpLineGenerator;
import com.preemptive.dasho.NamedItemRegistry;
import com.preemptive.dasho.ScanRuntimeException;
import com.preemptive.dasho.StackFrameTable;
import java.io.Serializable;

public class BasicHeader
implements AttributeValue,
Cloneable,
Serializable {
    private static final NamedItemRegistry[] elements = new NamedItemRegistry[0];
    private static final long serialVersionUID = -5427236326487562174L;
    private final String name;
    private final String value;

    public BasicHeader(String param1, String param2) {
        this.name = ArgumentAssertions.checkNotNull(param1, "Name");
        this.value = param2;
    }

    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    @Override
    public NamedItemRegistry[] getElements() throws ScanRuntimeException {
        if (this.getValue() != null) {
            return StackFrameTable.createFrame(this.getValue(), null);
        }
        return elements;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public String getValue() {
        return this.value;
    }

    public String toString() {
        return HttpLineGenerator.INSTANCE.generateHeader(null, this).toString();
    }
}

