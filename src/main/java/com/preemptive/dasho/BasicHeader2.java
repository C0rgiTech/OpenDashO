package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.BoundsCounter;
import com.preemptive.dasho.FormattedHeader;
import com.preemptive.dasho.GrowableCharBuffer;
import com.preemptive.dasho.NamedItemRegistry;
import com.preemptive.dasho.ScanRuntimeException;
import com.preemptive.dasho.StackFrameTable;
import java.io.Serializable;

public class BasicHeader2
implements FormattedHeader,
Cloneable,
Serializable {
    private static final long serialVersionUID = -2768352615787625448L;
    private final String name;
    private final GrowableCharBuffer buffer;
    private final int valuePos;

    public BasicHeader2(GrowableCharBuffer param1) throws ScanRuntimeException {
        ArgumentAssertions.checkNotNull(param1, "Char array buffer");
        int v2 = param1.lastIndexOf(58);
        if (v2 == -1) {
            throw new ScanRuntimeException("Invalid header: " + param1.toString());
        }
        String v3 = param1.subSequence(0, v2);
        if (v3.isEmpty()) {
            throw new ScanRuntimeException("Invalid header: " + param1.toString());
        }
        this.buffer = param1;
        this.name = v3;
        this.valuePos = v2 + 1;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public String getValue() {
        return this.buffer.subSequence(this.valuePos, this.buffer.length());
    }

    @Override
    public NamedItemRegistry[] getElements() throws ScanRuntimeException {
        BoundsCounter v1 = new BoundsCounter(0, this.buffer.length());
        v1.setCurrent(this.valuePos);
        return StackFrameTable.firstChild.parseHeaders(this.buffer, v1);
    }

    @Override
    public int getValuePos() {
        return this.valuePos;
    }

    @Override
    public GrowableCharBuffer getBuffer() {
        return this.buffer;
    }

    public String toString() {
        return this.buffer.toString();
    }

    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}

