package com.preemptive.dasho.bytecode.analysis;

import com.preemptive.dasho.support.logging.JdkLoggerAdapter;
import com.preemptive.dasho.support.logging.ProgressEventListener;
import java.util.HashMap;

public final class TypeResolverRegistry {
    private static final String[] EMPTY_ARGS = new String[0];
    private final HashMap<String, JdkLoggerAdapter> resolverCache = new HashMap();
    private static TypeResolverRegistry sharedInstance;

    private TypeResolverRegistry() {
    }

    public ProgressEventListener resolveClass(Class param1) {
        return this.resolveName(param1.getCanonicalName());
    }

    public ProgressEventListener resolveName(String param1) {
        JdkLoggerAdapter v2 = this.resolverCache.get(param1);
        if (v2 == null) {
            v2 = new JdkLoggerAdapter(param1);
            this.resolverCache.put(param1, v2);
        }
        return v2;
    }

    public static synchronized TypeResolverRegistry getInstance() {
        if (sharedInstance == null) {
            sharedInstance = new TypeResolverRegistry();
        }
        return sharedInstance;
    }

    public static ProgressEventListener getResolver(Class param0) {
        return TypeResolverRegistry.getInstance().resolveClass(param0);
    }

    public static ProgressEventListener lookup(String param0) {
        return TypeResolverRegistry.getInstance().resolveName(param0);
    }
}
