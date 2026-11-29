package com.preemptive.dasho;

import com.preemptive.dasho.AsyncOperationListener;
import com.preemptive.dasho.ResponseContent;
import java.nio.ByteBuffer;

public interface ContentParseCallback {
    public void parsed(ResponseContent.FileContent var1, boolean var2, ByteBuffer var3, boolean var4, AsyncOperationListener var5);

    public void onIdleExpired();

    public void onWriteError(Throwable var1);

    public boolean isPersistent();
}

