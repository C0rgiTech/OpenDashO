package com.preemptive.dasho;

import com.preemptive.dasho.AsyncOperationListener;
import com.preemptive.dasho.BlockingAware;
import com.preemptive.dasho.ByteBufferUtil;
import com.preemptive.dasho.HttpChannel;
import com.preemptive.dasho.HttpConnection2;
import com.preemptive.dasho.HttpException;
import com.preemptive.dasho.HttpResponse2;
import com.preemptive.dasho.InternalRuntimeException;
import com.preemptive.dasho.JettyRequestState;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.UnexpectedEndOfInputException;
import java.io.EOFException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import javax.servlet.ReadListener;
import javax.servlet.ServletInputStream;
import org.eclipse.jetty.util.component.Destroyable;
import org.eclipse.jetty.util.thread.ThreadPool;

public class HttpInput
extends ServletInputStream
implements Runnable {
    private static final Logger logger = ResourceLoader.getLogger(HttpInput.class);
    public static final Content EOF_CONTENT = new EarlyEofContent("EOF");
    public static final Content EARLY_EOF_CONTENT = new EarlyEofContent("EARLY_EOF");
    private final byte[] singleByteBuffer = new byte[1];
    private Content currentContent;
    private Content nextContent;
    private final Deque<Content> contentQueue = new ArrayDeque<Content>();
    private final JettyRequestState requestState;
    private ReadListener readListener;
    private ReadState readState = STREAM_STATE;
    private long idleTimeout = -1L;
    private long contentReceived;
    private long contentConsumed;
    private long contentArrived;
    private boolean blockedOnRead;
    private ContentInterceptor interceptors;
    public static final ReadState STREAM_STATE = new ReadState(){

        @Override
        public boolean isBlocking(HttpInput param1) throws IOException {
            param1.reopen();
            return true;
        }

        public String toString() {
            return "STREAM";
        }
    };
    public static final ReadState ASYNC_STATE = new ReadState(){

        @Override
        public int getStateCode() {
            return 0;
        }

        public String toString() {
            return "ASYNC";
        }
    };
    public static final ReadState BLOCKED_STATE = new BlockingReadState(){

        @Override
        public int getStateCode() throws IOException {
            throw this.getException();
        }

        public String toString() {
            return "EARLY_EOF";
        }

        @Override
        public IOException getException() {
            return new UnexpectedEndOfInputException("Early EOF");
        }
    };
    public static final ReadState UNREADY_STATE = new BlockingReadState(){

        public String toString() {
            return "EOF";
        }
    };
    public static final ReadState EOF_STATE = new BlockingReadState(){

        public String toString() {
            return "AEOF";
        }
    };

    public HttpInput(JettyRequestState param1) {
        this.requestState = param1;
    }

    public JettyRequestState getRequestState() {
        return this.requestState;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void blockReading() {
        Deque<Content> v1 = this.contentQueue;
        synchronized (v1) {
            Throwable v2 = this.wrapFailure(this.nextContent, null);
            this.nextContent = null;
            v2 = this.wrapFailure(this.currentContent, v2);
            this.currentContent = null;
            Content v3 = this.contentQueue.poll();
            while (v3 != null) {
                v2 = this.wrapFailure(v3, v2);
                v3 = this.contentQueue.poll();
            }
            this.readListener = null;
            this.readState = STREAM_STATE;
            this.contentReceived = 0L;
            this.contentConsumed = 0L;
            this.idleTimeout = -1L;
            this.contentArrived = 0L;
            this.blockedOnRead = false;
            if (this.interceptors instanceof Destroyable) {
                ((Destroyable)((Object)this.interceptors)).destroy();
            }
            this.interceptors = null;
            return;
        }
    }

    private final Throwable wrapFailure(Content param1, Throwable param2) {
        if (param1 != null) {
            if (param2 == null) {
                param2 = new IOException("unconsumed input");
            }
            param1.onFailure(param2);
        }
        return param2;
    }

    public void addInterceptor(ContentInterceptor param1) {
        if (this.interceptors == null) {
            this.interceptors = param1;
            return;
        }
        this.interceptors = new ContentInterceptorChain(this.interceptors, param1);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public int available() {
        int v1 = 0;
        boolean v2 = false;
        Deque<Content> v3 = this.contentQueue;
        synchronized (v3) {
            if (this.currentContent == null) {
                this.currentContent = this.contentQueue.poll();
            }
            if (this.currentContent == null) {
                try {
                    this.interrupt();
                }
                catch (Throwable v4) {
                    v2 = this.failAndClose(v4);
                }
                if (this.currentContent == null) {
                    this.currentContent = this.contentQueue.poll();
                }
            }
            if (this.currentContent != null) {
                v1 = this.currentContent.remaining();
            }
        }
        if (!v2) return v1;
        this.unblockReading();
        return v1;
    }

    public void unblockReading() {
        HttpChannel v1 = this.requestState.getHttpChannel();
        ThreadPool v2 = v1.getConnector().getServer().getThreadPool();
        v2.execute(v1);
    }

    private final long getIdleTimeout() {
        return this.getRequestState().getHttpChannel().getHttpConfiguration().getStopTimeout();
    }

    @Override
    public int read() throws IOException {
        int v1 = this.read(this.singleByteBuffer, 0, 1);
        if (v1 == 0) {
            throw new IllegalStateException("unready read=0");
        }
        return v1 < 0 ? -1 : this.singleByteBuffer[0] & 0xFF;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public int read(byte[] param1, int param2, int param3) throws IOException {
        boolean v4 = false;
        int v14 = 0;
        Deque<Content> v5 = this.contentQueue;
        synchronized (v5) {
            long v6;
            if (!this.isIdle() && this.contentArrived == 0L && (v6 = this.getIdleTimeout()) > 0L) {
                this.contentArrived = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(v6);
            }
            long v8;
            long v10;
            if ((v6 = this.requestState.getHttpChannel().getHttpConfiguration().getMinRequestDataRate()) > 0L && this.idleTimeout != -1L && (v8 = System.nanoTime() - this.idleTimeout) > 0L && this.contentReceived < (v10 = v6 * TimeUnit.NANOSECONDS.toMillis(v8) / TimeUnit.SECONDS.toMillis(1L))) {
                HttpException v12 = new HttpException(408, String.format("Request content data rate < %d B/s", new Object[]{v6}));
                if (!this.requestState.isCommitted()) throw v12;
                this.requestState.getHttpChannel().onCloseFailure(v12);
                throw v12;
            }
            Content v13 = this.getAsyncContent();
            if (v13 == null) {
                v14 = this.readState.getStateCode();
            }
            else {
                v14 = this.consumeContent(v13, param1, param2, param3);
                if (HttpInput.logger.isDebugEnabled()) {
                    HttpInput.logger.debug("{} read {} from {}", new Object[]{this, v14, v13});
                }
                if (v13.isEmpty()) {
                    this.pollContent();
                }
            }
            v4 = this.requestState.isWaiting();
        }
        if (!v4) return v14;
        this.unblockReading();
        return v14;
    }

    public void interrupt() throws IOException {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void close() throws IOException {
        Deque<Content> v1 = this.contentQueue;
        synchronized (v1) {
            this.interrupt();
            return;
        }
    }

    public Content getAsyncContent() throws IOException {
        Content v1 = this.getNextContent();
        if (v1 == null && !this.isFinished()) {
            this.interrupt();
            v1 = this.getNextContent();
        }
        return v1;
    }

    public Content getNextContent() throws IOException {
        Content v1;
        while ((v1 = this.pollContent()) instanceof ErrorContent) {
            this.addContent(v1);
        }
        return v1;
    }

    public Content peekContent() throws IOException {
        Content v1 = this.pollContent();
        if (v1 == null && !this.isFinished()) {
            this.interrupt();
            v1 = this.pollContent();
        }
        return v1;
    }

    public Content pollContent() throws IOException {
        if (this.nextContent != null) {
            if (this.nextContent.isEof()) {
                return this.nextContent;
            }
            this.nextContent.onComplete();
            this.nextContent = null;
        }
        while (true) {
            if (this.currentContent == null) {
                this.currentContent = this.contentQueue.poll();
                if (this.currentContent == null) {
                    return null;
                }
                if (this.interceptors != null) {
                    this.nextContent = this.pushContent(this.currentContent);
                    if (this.nextContent == null || this.nextContent == this.currentContent) {
                        this.nextContent = null;
                    }
                    else if (this.nextContent.isEof()) {
                        return this.nextContent;
                    }
                    else {
                        this.currentContent.onComplete();
                    }
                }
            }
            if (this.currentContent.isEof() || this.currentContent instanceof ErrorContent) {
                this.currentContent.onComplete();
                this.currentContent = this.contentQueue.poll();
                if (this.currentContent == null) {
                    return null;
                }
                continue;
            }
            return this.currentContent;
        }
    }

    private final Content pushContent(Content param1) throws IOException {
        IOException v3;
        try {
            return this.interceptors.intercept(param1);
        }
        catch (Throwable v2) {
            v3 = new IOException("Bad content", v2);
        }
        param1.onFailure(v3);
        HttpChannel v4 = this.requestState.getHttpChannel();
        HttpResponse2 v5 = v4.getParser();
        if (!v5.isCommitted()) throw v3;
        v4.onCloseFailure(v3);
        throw v3;
    }

    private final void addContent(Content param1) {
        if (!this.isError() && param1 instanceof EarlyEofContent) {
            this.readState = param1 == EARLY_EOF_CONTENT ? BLOCKED_STATE : (this.readListener == null ? UNREADY_STATE : EOF_STATE);
        }
        param1.onComplete();
        if (this.currentContent != param1) {
            if (this.nextContent != param1) return;
            this.nextContent = null;
            return;
        }
        this.currentContent = null;
    }

    public int consumeContent(Content param1, byte[] param2, int param3, int param4) {
        int v5 = param1.read(param2, param3, param4);
        this.contentConsumed += (long)v5;
        return v5;
    }

    public void reopen() throws IOException {
        try {
            this.blockedOnRead = true;
            this.requestState.getHttpChannel().onIdleExpired();
            boolean v1 = false;
            long v2 = 0L;
            while (true) {
                if (this.contentArrived != 0L && (v2 = TimeUnit.NANOSECONDS.toMillis(this.contentArrived - System.nanoTime())) <= 0L) {
                    throw new TimeoutException(String.format("Blocking timeout %d ms", this.getIdleTimeout()));
                }
                if (v1) {
                    return;
                }
                if (logger.isDebugEnabled()) {
                    logger.debug("{} blocking for content timeout={}", this, v2);
                }
                if (v2 > 0L) {
                    this.contentQueue.wait(v2);
                } else {
                    this.contentQueue.wait();
                }
                v1 = true;
            }
        }
        catch (Throwable v1) {
            this.requestState.getHttpChannel().onFailure(v1);
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public boolean onFailure(Content param1) {
        Deque<Content> v2 = this.contentQueue;
        synchronized (v2) {
            block12: {
                this.blockedOnRead = false;
                if (this.idleTimeout == -1L) {
                    this.idleTimeout = System.nanoTime();
                }
                if (this.isFinished()) {
                    Throwable v3 = this.isError() ? this.readState.getException() : new EOFException("Content after EOF");
                    param1.onFailure(v3);
                    return false;
                }
                this.contentReceived += (long)param1.remaining();
                if (this.currentContent != null || !this.contentQueue.isEmpty()) {
                    this.contentQueue.offer(param1);
                } else {
                    this.currentContent = param1;
                }
                if (logger.isDebugEnabled()) {
                    logger.debug("{} addContent {}", this, param1);
                }
                try {
                    if (this.pollContent() == null) {
                        break block12;
                    }
                } catch (IOException v4) {
                    throw new InternalRuntimeException(v4);
                }
                boolean bl = this.isEof();
                return bl;
            }
            try {
                return false;
            }
            catch (Throwable v3) {
                if (logger.isDebugEnabled()) {
                    logger.debugThrowableMessage("", v3);
                }
                return this.failAndClose(v3);
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public boolean isAsync() {
        Deque<Content> v1 = this.contentQueue;
        synchronized (v1) {
            if (this.currentContent != null) return true;
            if (this.contentQueue.size() <= 0) return false;
            return true;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void cancel() {
        Deque<Content> v1 = this.contentQueue;
        synchronized (v1) {
            this.contentQueue.notify();
            return;
        }
    }

    public boolean isFinished2() {
        return this.onFailure(EARLY_EOF_CONTENT);
    }

    public boolean isReady2() {
        return this.onFailure(EOF_CONTENT);
    }

    /*
     * Exception decompiling
     */
   public boolean isClosed() {
      while (true) {
         synchronized (this.contentQueue) {
            if (this.nextContent != null) {
               this.nextContent.skip(this.nextContent.remaining());
               this.addContent(this.nextContent);
            }

            if (this.currentContent != null) {
               this.currentContent.skip(this.currentContent.remaining());
               this.addContent(this.currentContent);
            }

            for (Content v2 = this.contentQueue.poll(); v2 != null; v2 = this.contentQueue.poll()) {
               this.addContent(v2);
            }

            if (this.readState instanceof HttpInput.BlockingReadState) {
               return !(this.readState instanceof HttpInput.FailureReadState);
            }

            boolean var10000;
            try {
               this.interrupt();
               if (this.currentContent != null || this.nextContent != null || !this.contentQueue.isEmpty()) {
                  continue;
               }

               this.readState = BLOCKED_STATE;
               this.contentQueue.notify();
               var10000 = false;
            } catch (Throwable var5) {
               logger.debugThrowable(var5);
               this.readState = new HttpInput.FailureReadState(var5);
               this.contentQueue.notify();
               return false;
            }

            return var10000;
         }
      }
   }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public boolean isError() {
        Deque<Content> v1 = this.contentQueue;
        synchronized (v1) {
            return this.readState instanceof FailureReadState;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public boolean isIdle() {
        Deque<Content> v1 = this.contentQueue;
        synchronized (v1) {
            if (this.readState != ASYNC_STATE) return false;
            return true;
        }
    }

    @Override
    public boolean isFinished() {
        Deque<Content> v1 = this.contentQueue;
        synchronized (v1) {
            return this.readState instanceof BlockingReadState;
        }
    }

    @Override
   public boolean isReady() {
      synchronized (this.contentQueue) {
         boolean var10000;
         try {
            if (this.readListener != null) {
               if (this.readState instanceof HttpInput.BlockingReadState) {
                  return true;
               }

               if (this.blockedOnRead) {
                  return false;
               }

               if (this.peekContent() != null) {
                  return true;
               }

               this.requestState.wakeup();
               this.blockedOnRead = true;
               return false;
            }

            var10000 = true;
         } catch (Throwable var4) {
            if (logger.isDebugEnabled()) {
               logger.debugThrowableMessage("", var4);
            }

            this.failAndClose(var4);
            return true;
         }

         return var10000;
      }
   }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void setReadListener(ReadListener param1) {
        boolean v2 = false;
        Deque<Content> v3 = this.contentQueue;
        synchronized (v3) {
            try {
                if (this.readListener != null) {
                    throw new IllegalStateException("ReadListener already set");
                }
                this.readListener = Objects.requireNonNull(param1);
                if (this.isError()) {
                    v2 = this.requestState.isDone();
                }
                else {
                    Content v4 = this.peekContent();
                    if (v4 != null) {
                        this.readState = HttpInput.ASYNC_STATE;
                        v2 = this.requestState.isDone();
                    }
                    else if (this.readState == HttpInput.UNREADY_STATE) {
                        this.readState = HttpInput.EOF_STATE;
                        v2 = this.requestState.isWaiting();
                    }
                    else {
                        this.readState = HttpInput.ASYNC_STATE;
                        this.requestState.wakeup();
                        this.blockedOnRead = true;
                    }
                }
            }
            catch (Throwable v4) {
                if (HttpInput.logger.isDebugEnabled()) {
                    HttpInput.logger.debugThrowableMessage("", v4);
                }
                this.failAndClose(v4);
                v2 = this.requestState.isDone();
            }
        }
        if (!v2) {
            return;
        }
        this.unblockReading();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     * Converted monitor instructions to comments
     * Lifted jumps to return sites
     */
    public boolean fail(Throwable param1) {
        Deque<Content> v2 = this.contentQueue;
        // MONITORENTER : v2
        {
            boolean v3 = this.getRequestState().isInDispatch();
            if (!this.blockedOnRead && !v3 || this.isError()) {
                // MONITOREXIT : v2
                return false;
            }
            param1.addSuppressed(new Throwable("HttpInput idle timeout"));
            this.readState = new FailureReadState(param1);
            // MONITOREXIT : v2
            return this.isEof();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public boolean failAndClose(Throwable param1) {
        Deque<Content> v2 = this.contentQueue;
        synchronized (v2) {
            if (this.isError()) {
                if (!logger.isDebugEnabled()) return this.isEof();
                Throwable v3 = new Throwable(this.readState.getException());
                v3.addSuppressed(param1);
                logger.debugThrowable(v3);
            } else {
                param1.addSuppressed(new Throwable("HttpInput failure"));
                this.readState = new FailureReadState(param1);
            }
            return this.isEof();
        }
    }

    private final boolean isEof() {
        if (this.readListener != null) {
            return this.requestState.isDispatchable();
        }
        this.contentQueue.notify();
        return false;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void run() {
        ReadListener v1 = null;
        Throwable v2 = null;
        boolean v3 = false;
        Deque<Content> v4 = this.contentQueue;
        synchronized (v4) {
            try {
                v1 = this.readListener;
                if (this.readState == HttpInput.UNREADY_STATE) {
                    return;
                }
                if (this.readState == HttpInput.EOF_STATE) {
                    this.readState = HttpInput.UNREADY_STATE;
                    v3 = true;
                }
                v2 = this.readState.getException();
                if (!v3 && v2 == null) {
                    Content v5 = this.pollContent();
                    if (v5 == null) {
                        return;
                    }
                    if (v5 instanceof EarlyEofContent) {
                        this.addContent(v5);
                        if (this.readState == HttpInput.BLOCKED_STATE) {
                            v2 = this.readState.getException();
                        }
                        else if (this.readState == HttpInput.EOF_STATE) {
                            v3 = true;
                            this.readState = HttpInput.UNREADY_STATE;
                        }
                    }
                }
            }
            catch (Throwable v6) {
                HttpInput.logger.debug2(v6.toString(), new Object[0]);
                if (HttpInput.logger.isDebugEnabled()) {
                    HttpInput.logger.debugThrowableMessage("", v6);
                }
                v2 = v6;
            }
        }
        if (v2 != null) {
            this.requestState.getHttpChannel().getParser().getHttpFields().addDateField(HttpConnection2.CONNECTION_FIELD);
            v1.onError(v2);
            return;
        }
        if (v3) {
            try {
                v1.onAllDataRead();
            } catch (IOException v5) {
                this.failAndClose(v5);
            }
            return;
        }
        try {
            v1.onDataAvailable();
        } catch (IOException v5) {
            this.failAndClose(v5);
        }
    }

    public String toString() {
        Deque<Content> v1 = this.contentQueue;
        synchronized (v1) {
            ReadState v2 = this.readState;
            long v3 = this.contentConsumed;
            int v5 = this.contentQueue.size();
            Content v6 = this.contentQueue.peekFirst();
            return String.format("%s@%x[c=%d,q=%d,[0]=%s,s=%s]", this.getClass().getSimpleName(), this.hashCode(), v3, v5, v6, v2);
        }
    }

    protected static class FailureReadState
    extends BlockingReadState {
        public final Throwable failureCause;

        public FailureReadState(Throwable param1) {
            this.failureCause = param1;
        }

        @Override
        public Throwable getException() {
            return this.failureCause;
        }

        @Override
        public int getStateCode() throws IOException {
            if (this.failureCause instanceof IOException) {
                throw (IOException)this.failureCause;
            }
            throw new IOException(this.failureCause);
        }

        public String toString() {
            return "ERROR:" + this.failureCause;
        }
    }

    protected static class BlockingReadState
    extends ReadState {
    }

    protected static abstract class ReadState {
        public boolean isBlocking(HttpInput param1) throws IOException {
            return false;
        }

        public int getStateCode() throws IOException {
            return -1;
        }

        public Throwable getException() {
            return null;
        }
    }

    public static class Content
    implements AsyncOperationListener {
        public final ByteBuffer byteBuffer;

        public Content(ByteBuffer param1) {
            this.byteBuffer = param1;
        }

        public ByteBuffer getByteBuffer() {
            return this.byteBuffer;
        }

        @Override
        public BlockingAware.BlockingBehavior getExecutorMode() {
            return BlockingAware.BlockingBehavior.NON_BLOCKING;
        }

        public int read(byte[] param1, int param2, int param3) {
            param3 = Math.min(this.byteBuffer.remaining(), param3);
            this.byteBuffer.get(param1, param2, param3);
            return param3;
        }

        public int skip(int param1) {
            param1 = Math.min(this.byteBuffer.remaining(), param1);
            ByteBuffer byteBuffer = this.byteBuffer;
            byteBuffer.position(byteBuffer.position() + param1);
            return param1;
        }

        public boolean isEof() {
            return this.byteBuffer.hasRemaining();
        }

        public int remaining() {
            return this.byteBuffer.remaining();
        }

        public boolean isEmpty() {
            if (this.byteBuffer.hasRemaining()) return false;
            return true;
        }

        public String toString() {
            return String.format("Content@%x{%s}", this.hashCode(), ByteBufferUtil.toAsciiString(this.byteBuffer));
        }
    }

    public static class EarlyEofContent
    extends ErrorContent {
        public EarlyEofContent(String param1) {
            super(param1);
        }
    }

    public static class ErrorContent
    extends Content {
        private final String errorMessage;

        public ErrorContent(String param1) {
            super(ByteBufferUtil.EMPTY_BUFFER);
            this.errorMessage = param1;
        }

        @Override
        public String toString() {
            return this.errorMessage;
        }
    }

    public static class ContentInterceptorChain
    implements ContentInterceptor,
    Destroyable {
        private final ContentInterceptor interceptor;
        private final ContentInterceptor interceptorList;

        public ContentInterceptorChain(ContentInterceptor param1, ContentInterceptor param2) {
            this.interceptor = param1;
            this.interceptorList = param2;
        }

        public ContentInterceptor getInterceptor() {
            return this.interceptor;
        }

        public ContentInterceptor getNextInterceptor() {
            return this.interceptorList;
        }

        @Override
        public Content intercept(Content param1) {
            return this.getNextInterceptor().intercept(this.getInterceptor().intercept(param1));
        }

        @Override
        public void destroy() {
            if (this.interceptor instanceof Destroyable) {
                ((Destroyable)((Object)this.interceptor)).destroy();
            }
            if (this.interceptorList instanceof Destroyable) {
                ((Destroyable)((Object)this.interceptorList)).destroy();
            }
        }
    }

    public static interface ContentInterceptor {
        public Content intercept(Content var1);
    }
}

