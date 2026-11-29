package com.preemptive.dasho;

import com.preemptive.dasho.Logger;
import com.preemptive.dasho.ResourceLoader;
import org.eclipse.jetty.util.Decorator;

public class DeprecatedUsageDecorator
implements Decorator {
    private static final Logger LOG = ResourceLoader.getLogger(DeprecatedUsageDecorator.class);

    @Override
    public <T> T decorate(T param1) {
        Deprecated v32;
        Class<?>[] v33;
        if (param1 == null) {
            return null;
        }
        Class<?> v2 = param1.getClass();
        try {
            v32 = v2.getAnnotation(Deprecated.class);
            if (v32 != null) {
                LOG.debug2("Using @Deprecated Class {}", v2.getName());
            }
        }
        catch (Throwable v32x) {
            LOG.fatal(v32x);
        }
        this.checkDeprecated(v2.getSuperclass(), v2, "Class");
        v33 = v2.getInterfaces();
        int v4 = v33.length;
        int v5 = 0;
        while (v5 < v4) {
            Class<?> v6 = v33[v5];
            this.checkDeprecated(v6, v2, "Interface");
            ++v5;
        }
        return param1;
    }

    private final void checkDeprecated(Class<?> param1, Class<?> param2, String param3) {
        try {
            while (param1 != null && param1 != Object.class) {
                Deprecated v4 = param1.getAnnotation(Deprecated.class);
                if (v4 != null) {
                    LOG.debug2("Using indirect @Deprecated {} {} - (seen from {})", param3, param1.getName(), param2);
                }
                param1 = param1.getSuperclass();
            }
            return;
        }
        catch (Throwable v4) {
            LOG.fatal(v4);
        }
    }

    @Override
    public void reportDeprecation(Object param1) {
    }
}

