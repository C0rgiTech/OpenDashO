package com.preemptive.dasho;

import com.preemptive.dasho.AttributeIterator;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.BasicHeaderIterator;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HeaderGroup
implements Cloneable,
Serializable {
    private static final long serialVersionUID = 2608834160639271617L;
    private static final AttributeValue[] headers = new AttributeValue[0];
    private final List<AttributeValue> headerList = new ArrayList<AttributeValue>(16);

    public void clear() {
        this.headerList.clear();
    }

    public void addHeader(AttributeValue param1) {
        if (param1 == null) {
            return;
        }
        this.headerList.add(param1);
    }

    public void removeHeader(AttributeValue param1) {
        if (param1 == null) {
            return;
        }
        int v2 = 0;
        while (true) {
            if (v2 >= this.headerList.size()) {
                this.headerList.add(param1);
                return;
            }
            AttributeValue v3 = this.headerList.get(v2);
            if (v3.getName().equalsIgnoreCase(param1.getName())) {
                this.headerList.set(v2, param1);
                return;
            }
            ++v2;
        }
    }

    public void setHeaders(AttributeValue[] param1) {
        this.clear();
        if (param1 == null) {
            return;
        }
        Collections.addAll(this.headerList, param1);
    }

    public AttributeValue[] getHeaders(String param1) {
        ArrayList<AttributeValue> v2 = null;
        int v3 = 0;
        while (true) {
            if (v3 >= this.headerList.size()) {
                AttributeValue[] attributeValueArray;
                if (v2 != null) {
                    attributeValueArray = v2.toArray(new AttributeValue[v2.size()]);
                    return attributeValueArray;
                }
                attributeValueArray = headers;
                return attributeValueArray;
            }
            AttributeValue v4 = this.headerList.get(v3);
            if (v4.getName().equalsIgnoreCase(param1)) {
                if (v2 == null) {
                    v2 = new ArrayList<AttributeValue>();
                }
                v2.add(v4);
            }
            ++v3;
        }
    }

    public AttributeValue getFirstHeader(String param1) {
        AttributeValue v3;
        int v2 = 0;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v2;
            }
            if (v2 < this.headerList.size()) continue;
            return null;
        } while (!(v3 = this.headerList.get(v2)).getName().equalsIgnoreCase(param1));
        return v3;
    }

    public AttributeValue[] getAllHeaders() {
        List<AttributeValue> list = this.headerList;
        return list.toArray(new AttributeValue[list.size()]);
    }

    public boolean containsHeader(String param1) {
        int v2 = 0;
        while (v2 < this.headerList.size()) {
            AttributeValue v3 = this.headerList.get(v2);
            if (v3.getName().equalsIgnoreCase(param1)) {
                return true;
            }
            ++v2;
        }
        return false;
    }

    public AttributeIterator iterator() {
        return new BasicHeaderIterator(this.headerList, null);
    }

    public AttributeIterator getHeaderIterator(String param1) {
        return new BasicHeaderIterator(this.headerList, param1);
    }

    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    public String toString() {
        return this.headerList.toString();
    }
}

