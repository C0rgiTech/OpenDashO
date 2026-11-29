package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AttributeIterator;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.BoundsCounter;
import com.preemptive.dasho.FormattedHeader;
import com.preemptive.dasho.GrowableCharBuffer;
import com.preemptive.dasho.HeaderParser;
import com.preemptive.dasho.NamedItemRegistry;
import com.preemptive.dasho.StackFrameTable;
import com.preemptive.dasho.ValueIterator;
import java.util.NoSuchElementException;

public class HeaderElementIterator
implements ValueIterator {
    private final AttributeIterator headerIterator;
    private final HeaderParser currentHeader;
    private NamedItemRegistry elementIterator = null;
    private GrowableCharBuffer currentElement = null;
    private BoundsCounter hasNextElement = null;

    public HeaderElementIterator(AttributeIterator param1, HeaderParser param2) {
        this.headerIterator = ArgumentAssertions.checkNotNull(param1, "Header iterator");
        this.currentHeader = ArgumentAssertions.checkNotNull(param2, "Parser");
    }

    public HeaderElementIterator(AttributeIterator param1) {
        this(param1, StackFrameTable.firstChild);
    }

    private final void advanceHeader() {
        this.hasNextElement = null;
        this.currentElement = null;
        while (this.headerIterator.hasNext()) {
            AttributeValue v1 = this.headerIterator.nextHeader();
            if (!(v1 instanceof FormattedHeader)) {
                String v2 = v1.getValue();
                if (v2 == null) continue;
                this.currentElement = new GrowableCharBuffer(v2.length());
                this.currentElement.appendString(v2);
                this.hasNextElement = new BoundsCounter(0, this.currentElement.length());
                break;
            }
            this.currentElement = ((FormattedHeader)v1).getBuffer();
            this.hasNextElement = new BoundsCounter(0, this.currentElement.length());
            this.hasNextElement.setCurrent(((FormattedHeader)v1).getValuePos());
            break;
        }
    }

    private final void remove2() {
        while (this.headerIterator.hasNext() || this.hasNextElement != null) {
            if (this.hasNextElement == null || this.hasNextElement.hasNext()) {
                this.advanceHeader();
            }
            if (this.hasNextElement == null) continue;
            while (!this.hasNextElement.hasNext()) {
                NamedItemRegistry v1 = this.currentHeader.parseHeader(this.currentElement, this.hasNextElement);
                if (v1.getName().isEmpty() && v1.getDescription() == null) continue;
                this.elementIterator = v1;
                return;
            }
            if (!this.hasNextElement.hasNext()) continue;
            this.hasNextElement = null;
            this.currentElement = null;
        }
        return;
    }

    @Override
    public boolean hasNext() {
        if (this.elementIterator == null) {
            this.remove2();
        }
        if (this.elementIterator == null) return false;
        return true;
    }

    @Override
    public NamedItemRegistry nextHeader() throws NoSuchElementException {
        if (this.elementIterator == null) {
            this.remove2();
        }
        if (this.elementIterator == null) {
            throw new NoSuchElementException("No more header elements available");
        }
        NamedItemRegistry v1 = this.elementIterator;
        this.elementIterator = null;
        return v1;
    }

    @Override
    public final Object next() throws NoSuchElementException {
        return this.nextHeader();
    }

    @Override
    public void remove() throws UnsupportedOperationException {
        throw new UnsupportedOperationException("Remove not supported");
    }
}

