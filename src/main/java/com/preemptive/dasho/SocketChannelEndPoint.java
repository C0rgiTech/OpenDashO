package com.preemptive.dasho;

import com.preemptive.dasho.AbstractConnection;
import com.preemptive.dasho.BlockingAware;
import com.preemptive.dasho.ByteBufferUtil;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.ScheduledTaskExecutor;
import com.preemptive.dasho.UnexpectedEndOfInputException;
import java.io.Closeable;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.channels.CancelledKeyException;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.SocketChannel;
import org.eclipse.jetty.io.ManagedSelector;
import org.eclipse.jetty.io.Selectable;
import org.eclipse.jetty.io.SelectorUpdate;

public abstract class SocketChannelEndPoint
extends AbstractConnection
implements Selectable {
    private static final Logger LOG = ResourceLoader.getLogger(SocketChannelEndPoint.class);
    private final SocketChannel channel;
    private final ManagedSelector managedSelector;
    private SelectionKey selectionKey;
    private boolean selected;
    private int interestOps;
    private int readyOps;
    private final SelectorUpdate updateListener = this::updateKey;
    private final Runnable fillableTask = new AbstractCloseableTask("runFillable"){

        @Override
        public BlockingAware.BlockingBehavior getExecutorMode() {
            return SocketChannelEndPoint.this.getConnectionListener().getState();
        }

        public void run() {
            SocketChannelEndPoint.this.getConnectionListener().fillable();
        }
    };
    private final Runnable completeWriteTask = new AbstractCloseableTask("runCompleteWrite"){

        @Override
        public BlockingAware.BlockingBehavior getExecutorMode() {
            return SocketChannelEndPoint.this.getWriteFlusher().getFlushState();
        }

        public void run() {
            SocketChannelEndPoint.this.getWriteFlusher().completeWrite();
        }

        @Override
        public String toString() {
            return String.format("CEP:%s:%s:%s->%s", new Object[]{SocketChannelEndPoint.this, this.taskName, this.getExecutorMode(), SocketChannelEndPoint.this.getWriteFlusher()});
        }
    };
    private final Runnable completeWriteFillableTask = new AbstractCloseableTask("runCompleteWriteFillable"){

        @Override
        public BlockingAware.BlockingBehavior getExecutorMode() {
            BlockingAware.BlockingBehavior v2;
            BlockingAware.BlockingBehavior v1 = SocketChannelEndPoint.this.getConnectionListener().getState();
            if (v1 == (v2 = SocketChannelEndPoint.this.getWriteFlusher().getFlushState())) {
                return v1;
            }
            if (v1 == BlockingAware.BlockingBehavior.EITHER && v2 == BlockingAware.BlockingBehavior.NON_BLOCKING) {
                return BlockingAware.BlockingBehavior.EITHER;
            }
            if (v1 == BlockingAware.BlockingBehavior.NON_BLOCKING && v2 == BlockingAware.BlockingBehavior.EITHER) {
                return BlockingAware.BlockingBehavior.EITHER;
            }
            return BlockingAware.BlockingBehavior.BLOCKING;
        }

        public void run() {
            SocketChannelEndPoint.this.getWriteFlusher().completeWrite();
            SocketChannelEndPoint.this.getConnectionListener().fillable();
        }
    };

    public SocketChannelEndPoint(SocketChannel param1, ManagedSelector param2, SelectionKey param3, ScheduledTaskExecutor param4) {
        super(param4);
        this.channel = param1;
        this.managedSelector = param2;
        this.selectionKey = param3;
    }

    @Override
    public InetSocketAddress getRemoteSocketAddress2() {
        return (InetSocketAddress)this.channel.socket().getLocalSocketAddress();
    }

    @Override
    public InetSocketAddress getRemoteSocketAddress() {
        return (InetSocketAddress)this.channel.socket().getRemoteSocketAddress();
    }

    @Override
    public boolean isOptimizedForDirectBuffers() {
        return true;
    }

    @Override
    public boolean isOpen() {
        return this.channel.isOpen();
    }

    @Override
    public void shutdownOutput() {
        try {
            Socket v1 = this.channel.socket();
            if (!v1.isOutputShutdown()) {
                v1.shutdownOutput();
            }
            return;
        }
        catch (IOException v1) {
            LOG.debugThrowable(v1);
            return;
        }
    }

    @Override
    public void onIdleExpired() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("doClose {}", this);
        }
        try {
            this.selectionKey.cancel();
            this.channel.close();
            return;
        }
        catch (IOException v1) {
            LOG.debugThrowable(v1);
            return;
        }
        finally {
            super.onIdleExpired();
        }
    }

    @Override
    public void onClosed() {
        try {
            super.onClosed();
        }
        finally {
            if (this.managedSelector != null) {
                this.managedSelector.destroyEndPoint(this);
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public int fill(ByteBuffer param1) throws IOException {
        int v3;
        int v2;
        if (this.isClosed()) {
            return -1;
        }
        v2 = ByteBufferUtil.remaining(param1);
        try {
            v3 = this.channel.read(param1);
            if (v3 > 0) {
                this.start();
            } else if (v3 == -1) {
                this.internalError();
            }
        }
        catch (IOException v4) {
            LOG.debugThrowable(v4);
            this.internalError();
            v3 = -1;
        }
        ByteBufferUtil.position(param1, v2);
        if (!LOG.isDebugEnabled()) return v3;
        LOG.debug("filled {} {}", v3, ByteBufferUtil.toAsciiString(param1));
        return v3;
    }

    @Override
    public boolean flush(ByteBuffer ... param1) throws IOException {
        ByteBuffer v7;
        long v2;
        try {
            v2 = this.channel.write(param1);
            if (LOG.isDebugEnabled()) {
                LOG.debug("flushed {} {}", v2, this);
            }
        }
        catch (IOException v4) {
            throw new UnexpectedEndOfInputException(v4);
        }
        if (v2 > 0L) {
            this.start();
        }
        ByteBuffer[] v4 = param1;
        int v5 = v4.length;
        int v6 = 0;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v6;
            }
            if (v6 < v5) continue;
            return true;
        } while (ByteBufferUtil.hasArray(v7 = v4[v6]));
        return false;
    }

    @Override
    public void onConnectionClosed() {
        this.updateInterestOps(1);
    }

    @Override
    public void onConnectionOpened() {
        this.updateInterestOps(4);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     * Converted monitor instructions to comments
     * Lifted jumps to return sites
     */
    @Override
    public Runnable onSelected() {
        boolean v522;
        int v4;
        int v1 = this.selectionKey.readyOps();
        // MONITORENTER : this
        this.selected = true;
        int v3 = this.readyOps;
        this.readyOps = v4 = v3 & ~v1;
        // MONITOREXIT : this
        boolean v2 = (v1 & 1) != 0;
        boolean bl = v522 = (v1 & 4) != 0;
        if (LOG.isDebugEnabled()) {
            LOG.debug("onSelected {}->{} r={} w={} for {}", v3, v4, v2, v522, this);
        }
        Runnable v6 = v2 ? (v522 ? this.completeWriteFillableTask : this.fillableTask) : (v522 ? this.completeWriteTask : null);
        if (!LOG.isDebugEnabled()) return v6;
        LOG.debug("task {}", v6);
        return v6;
    }

    private final void updateKey(Selector param1) {
        this.checkKeyState();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void checkKeyState() {
        try {
            int v3;
            int v2;
            SocketChannelEndPoint v1 = this;
            synchronized (v1) {
                this.selected = false;
                v2 = this.interestOps;
                v3 = this.readyOps;
                if (v2 != v3) {
                    this.interestOps = v3;
                    this.selectionKey.interestOps(v3);
                }
            }
            if (LOG.isDebugEnabled()) {
                LOG.debug("Key interests updated {} -> {} on {}", v2, v3, this);
            }
            return;
        }
        catch (CancelledKeyException v4) {
            if (LOG.isDebugEnabled()) {
                LOG.debug("Ignoring key update for cancelled key {}", this, v4);
            }
        }
        catch (Throwable v4) {
            LOG.debug2("Ignoring key update for {}", this, v4);
        }
        this.close();
    }

    @Override
    public void setSelectionKey(SelectionKey param1) {
        this.selectionKey = param1;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private final void updateInterestOps(int param1) {
        boolean v3;
        block4: {
            int v5;
            int v4;
            SocketChannelEndPoint v2 = this;
            synchronized (v2) {
                v3 = this.selected;
                v4 = this.readyOps;
                v5 = v4 | param1;
                if (v5 != v4) {
                    this.readyOps = v5;
                }
                // MONITOREXIT @DISABLED, blocks:[0, 1] lbl9 : MonitorExitStatement: MONITOREXIT : v2
                if (!LOG.isDebugEnabled()) break block4;
            }
            LOG.debug("changeInterests p={} {}->{} for {}", v3, v4, v5, this);
        }
        if (v3) return;
        if (this.managedSelector == null) return;
        this.managedSelector.submit(this.updateListener);
    }

    @Override
    public String getTypeName() {
        return String.format("%s{io=%d/%d,kio=%d,kro=%d}", super.getTypeName(), this.interestOps, this.readyOps, ManagedSelector.getInterestOps(this.selectionKey), ManagedSelector.getReadyOps(this.selectionKey));
    }

    private abstract class AbstractCloseableTask
    extends NamedRunnable2
    implements Closeable {
        public AbstractCloseableTask(String param2) {
            super(param2);
        }

        @Override
        public void close() {
            try {
                SocketChannelEndPoint.this.close();
                return;
            }
            catch (Throwable v1) {
                LOG.debug(v1);
                return;
            }
        }
    }

    private abstract class NamedRunnable2
    implements Runnable,
    BlockingAware {
        public final String taskName;

        public NamedRunnable2(String param2) {
            this.taskName = param2;
        }

        public String toString() {
            return String.format("CEP:%s:%s:%s", new Object[]{SocketChannelEndPoint.this, this.taskName, SocketChannelEndPoint.this.getEndPointDescription()});
        }
    }
}

