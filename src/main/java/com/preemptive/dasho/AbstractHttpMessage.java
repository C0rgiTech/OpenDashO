package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AttributeIterator;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.BasicHeader;
import com.preemptive.dasho.BasicHttpParams;
import com.preemptive.dasho.HeaderGroup;
import com.preemptive.dasho.PropertyStore;
import com.preemptive.dasho.ResourceArchive;

public abstract class AbstractHttpMessage
implements ResourceArchive {
    public HeaderGroup headerGroup = new HeaderGroup();
    @Deprecated
    public PropertyStore params;

    @Deprecated
    public AbstractHttpMessage(PropertyStore param1) {
        this.params = param1;
    }

    public AbstractHttpMessage() {
        this(null);
    }

    @Override
    public boolean containsHeader(String param1) {
        return this.headerGroup.containsHeader(param1);
    }

    @Override
    public AttributeValue[] getHeaders(String param1) {
        return this.headerGroup.getHeaders(param1);
    }

    @Override
    public AttributeValue getFirstHeader(String param1) {
        return this.headerGroup.getFirstHeader(param1);
    }

    @Override
    public AttributeValue[] getAllHeaders() {
        return this.headerGroup.getAllHeaders();
    }

    @Override
    public void addHeader(AttributeValue param1) {
        this.headerGroup.addHeader(param1);
    }

    @Override
    public void setAttribute(String param1, String param2) {
        ArgumentAssertions.checkNotNull(param1, "Header name");
        this.headerGroup.addHeader(new BasicHeader(param1, param2));
    }

    @Override
    public void addAttribute(String param1, String param2) {
        ArgumentAssertions.checkNotNull(param1, "Header name");
        this.headerGroup.removeHeader(new BasicHeader(param1, param2));
    }

    @Override
    public void setHeaders(AttributeValue[] param1) {
        this.headerGroup.setHeaders(param1);
    }

    @Override
    public void removeHeaders(String param1) {
        if (param1 == null) {
            return;
        }
        AttributeIterator v2 = this.headerGroup.iterator();
        while (v2.hasNext()) {
            AttributeValue v3 = v2.nextHeader();
            if (!param1.equalsIgnoreCase(v3.getName())) continue;
            v2.remove();
        }
        return;
    }

    public AttributeIterator headerIterator() {
        return this.headerGroup.iterator();
    }

    @Override
    public AttributeIterator getProtocolVersionByName(String param1) {
        return this.headerGroup.getHeaderIterator(param1);
    }

    @Override
    @Deprecated
    public PropertyStore getParams() {
        if (this.params == null) {
            this.params = new BasicHttpParams();
        }
        return this.params;
    }
}

