package com.preemptive.dasho;

import com.preemptive.dasho.HttpResponseInfo;
import java.io.IOException;

public interface RemoteArtifactFetcher {
    public HttpResponseInfo fetchArtifact(String var1, String var2, String var3, String var4, String var5) throws IOException;
}

