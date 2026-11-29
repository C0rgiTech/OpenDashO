package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AttributeIterator;
import com.preemptive.dasho.AttributeValue;
import java.util.NoSuchElementException;

public class HeaderArrayIterator
implements AttributeIterator {
    public final AttributeValue[] headers;
    public int index;
    public String currentHeader;

    public HeaderArrayIterator(AttributeValue[] param1, String param2) {
        this.headers = ArgumentAssertions.checkNotNull(param1, "Header array");
        this.currentHeader = param2;
        this.index = this.findNextHeader(-1);
    }

    public int findNextHeader(int param1) {
        int n;
        int v2 = param1;
        if (v2 < -1) {
            return -1;
        }
        int v3 = this.headers.length - 1;
        boolean v4 = false;
        while (true) {
            if (v4 || v2 >= v3) {
                if (v4) {
                    n = v2;
                    break;
                }
                n = -1;
                break;
            }
            v4 = this.isDelimiter(++v2);
        }
        return n;
    }

    public boolean isDelimiter(int param1) {
        if (this.currentHeader == null) return true;
        if (!this.currentHeader.equalsIgnoreCase(this.headers[param1].getName())) return false;
        return true;
    }

    @Override
    public boolean hasNext() {
        return this.index >= 0;
    }

    @Override
    public AttributeValue nextHeader() throws NoSuchElementException {
        int v1 = this.index;
        if (v1 < 0) {
            throw new NoSuchElementException("Iteration already finished.");
        }
        this.index = this.findNextHeader(v1);
        return this.headers[v1];
    }

    @Override
    public final Object next() throws NoSuchElementException {
        return this.nextHeader();
    }

    @Override
    public void remove() throws UnsupportedOperationException {
        throw new UnsupportedOperationException("Removing headers is not supported.");
    }
}

