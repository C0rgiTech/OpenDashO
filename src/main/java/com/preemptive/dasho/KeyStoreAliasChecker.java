package com.preemptive.dasho;

import com.preemptive.dasho.ContextHandler;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.PathResourceCache;
import com.preemptive.dasho.ResourceLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class KeyStoreAliasChecker
extends PathResourceCache {
    private static final Logger alias = ResourceLoader.getLogger(KeyStoreAliasChecker.class);

    public KeyStoreAliasChecker(ContextHandler param1) {
        super(param1);
    }

    @Override
    public boolean hasResourceChanged(String param1, Path param2) {
        if (this.rootPath == null) {
            return false;
        }
        String[] v3 = param1.substring(1).split("/");
        Path v4 = this.rootPath;
        StringBuilder v5 = new StringBuilder();
        try {
            String[] v6 = v3;
            int v7 = v6.length;
            int v8 = 0;
            boolean bl = true;
            do {
                if (!bl || (bl = false) || !true) {
                    if (!this.isCacheable(v4)) {
                        return false;
                    }
                    ++v8;
                }
                if (v8 >= v7) return this.copyIfModified(v4, param2);
                String v9 = v6[v8];
                v4 = v4.resolve(v9);
                v5.append("/").append(v4.toRealPath(FOLLOW_LINKS).getFileName());
            } while (!Files.isSymbolicLink(v4));
            if (!this.getCache().isProtectedTarget(v5.toString())) return true;
            return false;
        }
        catch (Throwable v6) {
            if (!alias.isDebugEnabled()) return false;
            alias.debugThrowableMessage("Failed to check alias", v6);
            return false;
        }
    }
}

