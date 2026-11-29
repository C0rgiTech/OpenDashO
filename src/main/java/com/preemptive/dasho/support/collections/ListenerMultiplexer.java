package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.support.http.server.HttpChannel;
import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.http.server.Request;
import com.preemptive.dasho.support.http.server.ResourceLoader;
import java.nio.ByteBuffer;
import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;

public class ListenerMultiplexer
implements HttpChannel.Listener {
    public static final Logger logger = ResourceLoader.getLogger(HttpChannel.class);
    public static HttpChannel.Listener delegate = new HttpChannel.Listener(){};
    private final SimpleListener requestBeginListeners;
    private final SimpleListener beforeDispatchListeners;
    private final FailureListener dispatchFailureListeners;
    private final SimpleListener afterDispatchListeners;
    private final ContentListener requestContentListeners;
    private final SimpleListener requestContentEndListeners;
    private final SimpleListener requestTrailersListeners;
    private final SimpleListener requestEndListeners;
    private final FailureListener requestFailureListeners;
    private final SimpleListener responseBeginListeners;
    private final SimpleListener responseCommitListeners;
    private final ContentListener responseContentListeners;
    private final SimpleListener responseEndListeners;
    private final FailureListener responseFailureListeners;
    private final SimpleListener completeListeners;

    public ListenerMultiplexer(Collection<HttpChannel.Listener> param1) {
        Iterator<HttpChannel.Listener> v17;
        SimpleListener v16;
        FailureListener v15;
        SimpleListener v14;
        ContentListener v13;
        SimpleListener v12;
        SimpleListener v11;
        FailureListener v10;
        SimpleListener v9;
        SimpleListener v8;
        SimpleListener v7;
        ContentListener v6;
        SimpleListener v5;
        FailureListener v4;
        SimpleListener v3;
        SimpleListener v22;
        try {
            v22 = SimpleListener.NOOP;
            v3 = SimpleListener.NOOP;
            v4 = FailureListener.NOOP;
            v5 = SimpleListener.NOOP;
            v6 = ContentListener.NOOP;
            v7 = SimpleListener.NOOP;
            v8 = SimpleListener.NOOP;
            v9 = SimpleListener.NOOP;
            v10 = FailureListener.NOOP;
            v11 = SimpleListener.NOOP;
            v12 = SimpleListener.NOOP;
            v13 = ContentListener.NOOP;
            v14 = SimpleListener.NOOP;
            v15 = FailureListener.NOOP;
            v16 = SimpleListener.NOOP;
            v17 = param1.iterator();
        while (true) {
            if (!v17.hasNext()) {
                this.requestBeginListeners = v22;
                this.beforeDispatchListeners = v3;
                this.dispatchFailureListeners = v4;
                this.afterDispatchListeners = v5;
                this.requestContentListeners = v6;
                this.requestContentEndListeners = v7;
                this.requestTrailersListeners = v8;
                this.requestEndListeners = v9;
                this.requestFailureListeners = v10;
                this.responseBeginListeners = v11;
                this.responseCommitListeners = v12;
                this.responseContentListeners = v13;
                this.responseEndListeners = v14;
                this.responseFailureListeners = v15;
                this.completeListeners = v16;
                return;
            }
            HttpChannel.Listener v18 = v17.next();
            if (!v18.getClass().getMethod("onRequestBegin", Request.class).isDefault()) {
                Objects.requireNonNull(v18);
                v22 = ListenerMultiplexer.composeListeners(v22, v18::onAfterDispatch);
            }
            if (!v18.getClass().getMethod("onBeforeDispatch", Request.class).isDefault()) {
                Objects.requireNonNull(v18);
                v3 = ListenerMultiplexer.composeListeners(v3, v18::onRequestBegin2);
            }
            if (!v18.getClass().getMethod("onDispatchFailure", Request.class, Throwable.class).isDefault()) {
                Objects.requireNonNull(v18);
                v4 = ListenerMultiplexer.composeFailureListeners(v4, v18::onRequestContentFailure);
            }
            if (!v18.getClass().getMethod("onAfterDispatch", Request.class).isDefault()) {
                Objects.requireNonNull(v18);
                v5 = ListenerMultiplexer.composeListeners(v5, v18::onResponseContentFailure);
            }
            if (!v18.getClass().getMethod("onRequestContent", Request.class, ByteBuffer.class).isDefault()) {
                Objects.requireNonNull(v18);
                v6 = ListenerMultiplexer.composeContentListeners(v6, v18::onResponseContent);
            }
            if (!v18.getClass().getMethod("onRequestContentEnd", Request.class).isDefault()) {
                Objects.requireNonNull(v18);
                v7 = ListenerMultiplexer.composeListeners(v7, v18::onRequestContentEnd);
            }
            if (!v18.getClass().getMethod("onRequestTrailers", Request.class).isDefault()) {
                Objects.requireNonNull(v18);
                v8 = ListenerMultiplexer.composeListeners(v8, v18::onResponseBegin);
            }
            if (!v18.getClass().getMethod("onRequestEnd", Request.class).isDefault()) {
                Objects.requireNonNull(v18);
                v9 = ListenerMultiplexer.composeListeners(v9, v18::onResponseCommit);
            }
            if (!v18.getClass().getMethod("onRequestFailure", Request.class, Throwable.class).isDefault()) {
                Objects.requireNonNull(v18);
                v10 = ListenerMultiplexer.composeFailureListeners(v10, v18::onResponseFailure);
            }
            if (!v18.getClass().getMethod("onResponseBegin", Request.class).isDefault()) {
                Objects.requireNonNull(v18);
                v11 = ListenerMultiplexer.composeListeners(v11, v18::onIdleTimeoutExpired);
            }
            if (!v18.getClass().getMethod("onResponseCommit", Request.class).isDefault()) {
                Objects.requireNonNull(v18);
                v12 = ListenerMultiplexer.composeListeners(v12, v18::onRequestTrailers);
            }
            if (!v18.getClass().getMethod("onResponseContent", Request.class, ByteBuffer.class).isDefault()) {
                Objects.requireNonNull(v18);
                v13 = ListenerMultiplexer.composeContentListeners(v13, v18::onResponseContent2);
            }
            if (!v18.getClass().getMethod("onResponseEnd", Request.class).isDefault()) {
                Objects.requireNonNull(v18);
                v14 = ListenerMultiplexer.composeListeners(v14, v18::onRequestBegin);
            }
            if (!v18.getClass().getMethod("onResponseFailure", Request.class, Throwable.class).isDefault()) {
                Objects.requireNonNull(v18);
                v15 = ListenerMultiplexer.composeFailureListeners(v15, v18::onDispatchFailure);
            }
            if (v18.getClass().getMethod("onComplete", Request.class).isDefault()) continue;
            Objects.requireNonNull(v18);
            v16 = ListenerMultiplexer.composeListeners(v16, v18::onResponseEnd);
        }
        }
        catch (Exception v122) {
            throw new RuntimeException(v122);
        }
    }

    @Override
    public void onAfterDispatch(Request param1) {
        this.requestBeginListeners.onStartEvent(param1);
    }

    @Override
    public void onRequestBegin2(Request param1) {
        this.beforeDispatchListeners.onStartEvent(param1);
    }

    @Override
    public void onRequestContentFailure(Request param1, Throwable param2) {
        this.dispatchFailureListeners.onFailure(param1, param2);
    }

    @Override
    public void onResponseContentFailure(Request param1) {
        this.afterDispatchListeners.onStartEvent(param1);
    }

    @Override
    public void onResponseContent(Request param1, ByteBuffer param2) {
        this.requestContentListeners.onContent(param1, param2);
    }

    @Override
    public void onRequestContentEnd(Request param1) {
        this.requestContentEndListeners.onStartEvent(param1);
    }

    @Override
    public void onResponseBegin(Request param1) {
        this.requestTrailersListeners.onStartEvent(param1);
    }

    @Override
    public void onResponseCommit(Request param1) {
        this.requestEndListeners.onStartEvent(param1);
    }

    @Override
    public void onResponseFailure(Request param1, Throwable param2) {
        this.requestFailureListeners.onFailure(param1, param2);
    }

    @Override
    public void onIdleTimeoutExpired(Request param1) {
        this.responseBeginListeners.onStartEvent(param1);
    }

    @Override
    public void onRequestTrailers(Request param1) {
        this.responseCommitListeners.onStartEvent(param1);
    }

    @Override
    public void onResponseContent2(Request param1, ByteBuffer param2) {
        this.responseContentListeners.onContent(param1, param2);
    }

    @Override
    public void onRequestBegin(Request param1) {
        this.responseEndListeners.onStartEvent(param1);
    }

    @Override
    public void onDispatchFailure(Request param1, Throwable param2) {
        this.responseFailureListeners.onFailure(param1, param2);
    }

    @Override
    public void onResponseEnd(Request param1) {
        this.completeListeners.onStartEvent(param1);
    }

    private static SimpleListener composeListeners(SimpleListener param0, SimpleListener param1) {
        if (param0 == SimpleListener.NOOP) {
            return param1;
        }
        if (param1 == SimpleListener.NOOP) {
            return param0;
        }
        return param2 -> {
            param0.onStartEvent(param2);
            param1.onStartEvent(param2);
        };
    }

    private static FailureListener composeFailureListeners(FailureListener param0, FailureListener param1) {
        if (param0 == FailureListener.NOOP) {
            return param1;
        }
        if (param1 == FailureListener.NOOP) {
            return param0;
        }
        return (param2, param3) -> {
            param0.onFailure(param2, param3);
            param1.onFailure(param2, param3);
        };
    }

    private static ContentListener composeContentListeners(ContentListener param0, ContentListener param12) {
        if (param0 == ContentListener.NOOP) {
            return (param1, param2) -> param12.onContent(param1, param2.slice());
        }
        if (param12 == ContentListener.NOOP) {
            return (param1, param2) -> param0.onContent(param1, param2.slice());
        }
        return (param2, param3) -> {
            param3 = param3.slice();
            param0.onContent(param2, param3);
            param12.onContent(param2, param3);
        };
    }

    private static interface ContentListener {
        public static final ContentListener NOOP = (param0, param1) -> {};

        public void onContent(Request var1, ByteBuffer var2);
    }

    private static interface FailureListener {
        public static final FailureListener NOOP = (param0, param1) -> {};

        public void onFailure(Request var1, Throwable var2);
    }

    private static interface SimpleListener {
        public static final SimpleListener NOOP = param0 -> {};

        public void onStartEvent(Request var1);
    }
}
