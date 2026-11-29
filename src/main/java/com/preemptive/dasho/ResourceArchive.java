package com.preemptive.dasho;

import com.preemptive.dasho.AttributeIterator;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.PropertyStore;
import com.preemptive.dasho.ProtocolVersion;

/*
 * Duplicate member names - consider using --renamedupmembers true
 */
public interface ResourceArchive {
    public ProtocolVersion getProtocolVersion();

    public boolean containsHeader(String var1);

    public AttributeValue[] getHeaders(String var1);

    public AttributeValue getFirstHeader(String var1);

    public AttributeValue[] getAllHeaders();

    public void addHeader(AttributeValue var1);

    public void setAttribute(String var1, String var2);

    public void addAttribute(String var1, String var2);

    public void setHeaders(AttributeValue[] var1);

    public void removeHeaders(String var1);

    public AttributeIterator getProtocolVersionByName(String var1);

    @Deprecated
    public PropertyStore getParams();
}

