package com.preemptive.dasho.support.concurrent;

import com.preemptive.dasho.support.http.server.ResponseContent;
import java.nio.ByteBuffer;

public interface ContentParseCallback {
    public void parsed(ResponseContent.FileContent var1, boolean var2, ByteBuffer var3, boolean var4, AsyncOperationListener var5);

    public void onIdleExpired();

    public void onWriteError(Throwable var1);

    public boolean isPersistent();
}
