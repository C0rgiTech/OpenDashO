package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.concurrent.Cancellable;
import com.preemptive.dasho.support.reflect.CloneUtils;
import com.preemptive.dasho.support.concurrent.DeprecatedListener;
import java.util.concurrent.atomic.AtomicMarkableReference;

public abstract class MarkableHttpResponse
extends AbstractHttpMessage
implements HttpExecutionAware,
DeprecatedListener,
Cloneable,
HttpResponse3 {
    private final AtomicMarkableReference<Cancellable> statusLine = new AtomicMarkableReference<Cancellable>(null, false);

    @Override
    public boolean isCommitted() {
        return this.statusLine.isMarked();
    }

    @Override
    public void setCancellable(Cancellable param1) {
        Cancellable v2 = this.statusLine.getReference();
        if (!this.statusLine.compareAndSet(v2, param1, false, false)) {
            param1.isCancelled();
        }
    }

    public Object clone() throws CloneNotSupportedException {
        MarkableHttpResponse v1 = (MarkableHttpResponse)super.clone();
        v1.headerGroup = CloneUtils.clone(this.headerGroup);
        v1.params = CloneUtils.clone(this.params);
        return v1;
    }
}
