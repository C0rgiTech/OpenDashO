package com.preemptive.dasho;

import com.preemptive.dasho.AbstractResourceHandle;
import com.preemptive.dasho.ContextHandler;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.PathResource;
import com.preemptive.dasho.ResourceLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import org.eclipse.jetty.util.component.AbstractLifeCycle;
import org.eclipse.jetty.util.component.LifeCycle;

public class PathResourceCache
extends AbstractLifeCycle
implements ContextHandler.AliasCheck {
    private static final Logger LOGGER = ResourceLoader.getLogger(PathResourceCache.class);
    public static final LinkOption[] NO_FOLLOW_LINKS = new LinkOption[0];
    public static final LinkOption[] FOLLOW_LINKS = new LinkOption[]{LinkOption.NOFOLLOW_LINKS};
    private final ContextHandler cache;
    private final List<Path> listeners = new ArrayList<Path>();
    private final CacheLifeCycleListener lifeCycleListener = new CacheLifeCycleListener();
    public Path rootPath;

    public PathResourceCache(ContextHandler param1) {
        this.cache = Objects.requireNonNull(param1);
    }

    public ContextHandler getCache() {
        return this.cache;
    }

    public void startScanning() {
        PathResourceCache pathResourceCache = this;
        this.rootPath = pathResourceCache.resolvePath(pathResourceCache.cache.getBaseResource());
        if (this.rootPath == null) {
            return;
        }
        try {
            String[] v1;
            if (Files.exists(this.rootPath, FOLLOW_LINKS)) {
                this.rootPath = this.rootPath.toRealPath(NO_FOLLOW_LINKS);
            }
            if ((v1 = this.cache.getProtectedTargets()) == null) return;
            for (String v5 : v1) {
                this.listeners.add(this.rootPath.getFileSystem().getPath(this.rootPath.toString(), v5));
            }
            return;
        }
        catch (IOException v1) {
            LOGGER.debug2("Base resource failure ({} is disabled): {}", this.getClass().getName(), this.rootPath, v1);
        }
        this.rootPath = null;
    }

    @Override
    public void doStart() throws Exception {
        if (this.cache.isStarted()) {
            this.startScanning();
            return;
        }
        this.startScanning();
    }

    @Override
    public void doStop22() throws Exception {
        this.rootPath = null;
        this.listeners.clear();
    }

    @Override
    public boolean containsResource(String param1, AbstractResourceHandle param2) {
        if (this.rootPath == null) {
            return false;
        }
        try {
            if (!param2.exists()) {
                return false;
            }
            Path v3 = this.resolvePath(param2);
            if (v3 != null) return this.hasResourceChanged(param1, v3);
            return false;
        }
        catch (Throwable v3) {
            LOGGER.debugThrowableMessage("Failed to check alias", v3);
            return false;
        }
    }

    public boolean hasResourceChanged(String param1, Path param2) {
        return this.isCacheable(PathResourceCache.resolvePath(param2));
    }

    public boolean isCacheable(Path param1) {
        boolean bl = true;
        do {
            block4: {
                block5: {
                    block3: {
                        if (!bl || (bl = false)) break block3;
                        if (param1 == null || !Files.exists(param1, new LinkOption[0])) break block4;
                        if (true) break block5;
                    }
                    for (Path v3 : this.listeners) {
                        if (!this.copyIfModified(param1, v3)) continue;
                        return false;
                    }
                    param1 = param1.getParent();
                }
                if (param1 != null) continue;
            }
            return false;
        } while (!this.copyIfModified(param1, this.rootPath));
        return true;
    }

    public boolean copyIfModified(Path param1, Path param2) {
        if (Objects.equals(param1, param2)) {
            return true;
        }
        try {
            if (!Files.isSameFile(param1, param2)) return false;
            return true;
        }
        catch (Throwable v3) {
            LOGGER.debugThrowableMessage("ignored", v3);
            return false;
        }
    }

    private static Path resolvePath(Path param0) {
        if (param0 == null) return null;
        if (!Files.exists(param0, new LinkOption[0])) {
            return null;
        }
        try {
            param0 = param0.toRealPath(NO_FOLLOW_LINKS);
            if (!Files.exists(param0, new LinkOption[0])) return null;
            return param0;
        }
        catch (IOException v1) {
            if (!LOGGER.isDebugEnabled()) return null;
            LOGGER.debug("No real path for {}", param0, v1);
            return null;
        }
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public Path resolvePath(AbstractResourceHandle param1) {
        try {
            if (param1 instanceof PathResource) {
                return ((PathResource)param1).getRealPath();
            }
        }
        catch (Throwable v2) {
            LOGGER.fatal(v2);
            return null;
        }
        {
            try {
                if (param1 == null) {
                    return null;
                }
                return param1.getFile().toPath();
            } catch (IOException v6) {
                return null;
            }
        }
    }

    @Override
    public String toString() {
        String[] v1 = this.cache.getProtectedTargets();
        return String.format("%s@%x{base=%s,protected=%s}", this.getClass().getSimpleName(), this.hashCode(), this.rootPath, v1 == null ? null : Arrays.asList(v1));
    }

    private class CacheLifeCycleListener
    implements LifeCycle.Listener {
        private CacheLifeCycleListener() {
        }

        @Override
        public void lifeCycleStarted(LifeCycle param1) {
            PathResourceCache.this.startScanning();
        }

    }
}

