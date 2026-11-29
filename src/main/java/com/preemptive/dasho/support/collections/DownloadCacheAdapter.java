package com.preemptive.dasho.support.collections;

import java.io.InputStream;

public interface DownloadCacheAdapter {
    public int deleteMatching(HashCodeHolder var1);

    public boolean storeEntry(String var1, long var2, InputStream var4);

    public boolean deleteExpired(long var1);

    public static interface HashCodeHolder {
        public boolean isFailed(Object var1);
    }
}
