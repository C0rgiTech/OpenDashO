package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.concurrent.AsyncOperationListener;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import org.eclipse.jetty.util.ConstantThrowable;

public class CompletedFuture
implements Future<Void>,
AsyncOperationListener {
    private static final Throwable resultFuture = new ConstantThrowable();
    public static final CompletedFuture EMPTY_RESULT = new CompletedFuture(true);
    private final AtomicBoolean result = new AtomicBoolean(false);
    private final CountDownLatch failure = new CountDownLatch(1);
    private Throwable state;

    public CompletedFuture() {
    }

    public CompletedFuture(boolean param1) {
        if (param1) {
            this.state = resultFuture;
            this.result.set(true);
            this.failure.countDown();
        }
    }

    public CompletedFuture(Throwable param1) {
        this.state = param1;
        this.result.set(true);
        this.failure.countDown();
    }

    @Override
    public void onComplete() {
        if (this.result.compareAndSet(false, true)) {
            this.state = resultFuture;
            this.failure.countDown();
        }
    }

    @Override
    public void onFailure(Throwable param1) {
        if (this.result.compareAndSet(false, true)) {
            this.state = param1;
            this.failure.countDown();
        }
    }

    @Override
    public boolean cancel(boolean param1) {
        if (this.result.compareAndSet(false, true)) {
            this.state = new CancellationException();
            this.failure.countDown();
            return true;
        }
        return false;
    }

    @Override
    public boolean isCancelled() {
        if (!this.result.get()) return false;
        try {
            this.failure.await();
        }
        catch (InterruptedException v1) {
            throw new RuntimeException(v1);
        }
        return this.state instanceof CancellationException;
    }

    @Override
    public boolean isDone() {
        if (!this.result.get()) return false;
        if (this.failure.getCount() != 0L) return false;
        return true;
    }

    public Void get() throws InterruptedException, ExecutionException {
        this.failure.await();
        if (this.state == resultFuture) {
            return null;
        }
        if (this.state instanceof CancellationException) {
            throw (CancellationException)new CancellationException().initCause(this.state);
        }
        throw new ExecutionException(this.state);
    }

    public Void get(long param1, TimeUnit param3) throws InterruptedException, ExecutionException, TimeoutException {
        if (!this.failure.await(param1, param3)) {
            throw new TimeoutException();
        }
        if (this.state == resultFuture) {
            return null;
        }
        if (this.state instanceof TimeoutException) {
            throw (TimeoutException)this.state;
        }
        if (this.state instanceof CancellationException) {
            throw (CancellationException)new CancellationException().initCause(this.state);
        }
        throw new ExecutionException(this.state);
    }

    public String toString() {
        return String.format("FutureCallback@%x{%b,%b}", this.hashCode(), this.result.get(), this.state == resultFuture);
    }
}
