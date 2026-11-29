package com.preemptive.dasho;

import com.preemptive.dasho.BlockingAware;
import java.util.function.Consumer;

public interface AsyncOperationListener
extends BlockingAware {
    public static final AsyncOperationListener NO_OP = new AsyncOperationListener(){

        @Override
        public BlockingAware.BlockingBehavior getExecutorMode() {
            return BlockingAware.BlockingBehavior.NON_BLOCKING;
        }
    };

    default public void onComplete() {
    }

    default public void onFailure(Throwable param1) {
    }

    public static AsyncOperationListener create(Runnable param0, Consumer<Throwable> param1) {
        return AsyncOperationListener.createWithMode(BlockingAware.BlockingBehavior.BLOCKING, param0, param1);
    }

    public static AsyncOperationListener createWithMode(final BlockingAware.BlockingBehavior param0, final Runnable param1, final Consumer<Throwable> param2) {
        return new AsyncOperationListener(){

            @Override
            public void onComplete() {
                param1.run();
            }

            @Override
            public void onFailure(Throwable param12) {
                param2.accept(param12);
            }

            @Override
            public BlockingAware.BlockingBehavior getExecutorMode() {
                return param0;
            }
        };
    }

    public static AsyncOperationListener combine(final AsyncOperationListener param0, final AsyncOperationListener param1) {
        if (param0 == null || param0 == param1) {
            return param1;
        }
        if (param1 == null) {
            return param0;
        }
        return new AsyncOperationListener(){

            @Override
            public void onComplete() {
                try {
                    param0.onComplete();
                }
                finally {
                    param1.onComplete();
                }
            }

            @Override
            public void onFailure(Throwable param12) {
                try {
                    param0.onFailure(param12);
                    param1.onFailure(param12);
                    return;
                }
                catch (Throwable v2) {
                    try {
                        if (param12 == v2) return;
                        param12.addSuppressed(v2);
                        return;
                    }
                    catch (Throwable v3) {
                        throw v3;
                    }
                    finally {
                        param1.onFailure(param12);
                        return;
                    }
                }
            }

            @Override
            public BlockingAware.BlockingBehavior getExecutorMode() {
                return BlockingAware.combine(BlockingAware.behaviorOf(param0), BlockingAware.behaviorOf(param1));
            }
        };
    }

    public static class BlockingListenerGroup
    extends AbstractOperationListener {
        private final AsyncOperationListener delegate;

        public BlockingListenerGroup(AsyncOperationListener param1) {
            this.delegate = param1;
        }

        public BlockingListenerGroup(BlockingListenerGroup param1) {
            this.delegate = param1.delegate;
        }

        @Override
        public void onComplete() {
            try {
                this.delegate.onComplete();
            }
            finally {
                this.flush();
            }
        }

        @Override
        public void onFailure(Throwable param1) {
            try {
                this.delegate.onFailure(param1);
            }
            finally {
                this.flush();
            }
        }

        @Override
        public BlockingAware.BlockingBehavior getExecutorMode() {
            return this.delegate.getExecutorMode();
        }
    }

    public static class AbstractOperationListener
    implements AsyncOperationListener {
        @Override
        public void onComplete() {
            this.flush();
        }

        @Override
        public void onFailure(Throwable param1) {
            this.flush();
        }

        public void flush() {
        }
    }
}

