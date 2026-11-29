package com.preemptive.dasho.support.concurrent;

public interface BlockingAware {
    public static final ThreadLocal<Boolean> NON_BLOCKING_CONTEXT = new ThreadLocal();

    public static boolean isNonBlockingContext() {
        return Boolean.TRUE.equals(NON_BLOCKING_CONTEXT.get());
    }

    public static void runNonBlocking(Runnable param0) {
        Boolean v1 = NON_BLOCKING_CONTEXT.get();
        try {
            NON_BLOCKING_CONTEXT.set(Boolean.TRUE);
            param0.run();
        }
        finally {
            NON_BLOCKING_CONTEXT.set(v1);
        }
    }

    public static BlockingBehavior combine(BlockingBehavior param0, BlockingBehavior param1) {
        if (param0 != null && param1 != null) {
            if (param0 == param1) {
                return param0;
            }
            if (param0 == BlockingBehavior.EITHER) {
                return param1;
            }
            if (param1 == BlockingBehavior.EITHER) {
                return param0;
            }
        }
        return BlockingBehavior.BLOCKING;
    }

    public static BlockingBehavior behaviorOf(Object param0) {
        if (param0 instanceof BlockingAware) {
            return ((BlockingAware)param0).getExecutorMode();
        }
        return BlockingBehavior.BLOCKING;
    }

    default public BlockingBehavior getExecutorMode() {
        return BlockingBehavior.BLOCKING;
    }

    public static enum BlockingBehavior {
        BLOCKING,
        NON_BLOCKING,
        EITHER;

    }
}
