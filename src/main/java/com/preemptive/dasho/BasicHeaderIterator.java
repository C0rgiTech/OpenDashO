package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AttributeIterator;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.Preconditions3;
import java.util.List;
import java.util.NoSuchElementException;

public class BasicHeaderIterator
implements AttributeIterator {
    public final List<AttributeValue> headers;
    public int nextIndex;
    public int currentIndex;
    public String headerName;

    public BasicHeaderIterator(List<AttributeValue> param1, String param2) {
        this.headers = ArgumentAssertions.checkNotNull(param1, "Header list");
        this.headerName = param2;
        this.nextIndex = this.findNextIndex(-1);
        this.currentIndex = -1;
    }

    public int findNextIndex(int param1) {
        int v2 = param1;
        if (v2 < -1) {
            return -1;
        }
        int v3 = this.headers.size() - 1;
        boolean v4 = false;
        while (!v4 && v2 < v3) {
            v4 = this.hasHeaderAtIndex(++v2);
        }
        if (!v4) return -1;
        int n = v2;
        return n;
    }

    public boolean hasHeaderAtIndex(int param1) {
        if (this.headerName == null) {
            return true;
        }
        String v2 = this.headers.get(param1).getName();
        return this.headerName.equalsIgnoreCase(v2);
    }

    @Override
    public boolean hasNext() {
        if (this.nextIndex < 0) return false;
        return true;
    }

    @Override
    public AttributeValue nextHeader() throws NoSuchElementException {
        int v1 = this.nextIndex;
        if (v1 < 0) {
            throw new NoSuchElementException("Iteration already finished.");
        }
        this.currentIndex = v1;
        this.nextIndex = this.findNextIndex(v1);
        return this.headers.get(v1);
    }

    @Override
    public final Object next() throws NoSuchElementException {
        return this.nextHeader();
    }

    @Override
    public void remove() throws UnsupportedOperationException {
        Preconditions3.checkState(this.currentIndex >= 0, "No header to remove");
        this.headers.remove(this.currentIndex);
        this.currentIndex = -1;
        --this.nextIndex;
    }
}

