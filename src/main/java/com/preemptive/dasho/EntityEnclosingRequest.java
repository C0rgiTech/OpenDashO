package com.preemptive.dasho;

import com.preemptive.dasho.AbstractHttpRequest;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.CloneUtils;
import com.preemptive.dasho.HttpEntityEnclosingRequest;
import com.preemptive.dasho.ResourceHandleStub;

public abstract class EntityEnclosingRequest
extends AbstractHttpRequest
implements HttpEntityEnclosingRequest {
    private ResourceHandleStub entity;

    @Override
    public ResourceHandleStub getEntity() {
        return this.entity;
    }

    @Override
    public void setEntity(ResourceHandleStub param1) {
        this.entity = param1;
    }

    @Override
    public boolean expectContinue() {
        AttributeValue v1 = this.getFirstHeader("Expect");
        return v1 != null && "100-continue".equalsIgnoreCase(v1.getValue());
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        EntityEnclosingRequest v1 = (EntityEnclosingRequest)super.clone();
        if (this.entity != null) {
            v1.entity = CloneUtils.clone(this.entity);
        }
        return v1;
    }
}

