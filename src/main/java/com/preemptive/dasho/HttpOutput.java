package com.preemptive.dasho;

import com.preemptive.dasho.AbstractLifeCycle;
import com.preemptive.dasho.AsyncOperationListener;
import com.preemptive.dasho.BlockingAware;
import com.preemptive.dasho.ByteBufferPool;
import com.preemptive.dasho.ByteBufferUtil;
import com.preemptive.dasho.HttpChannel;
import com.preemptive.dasho.HttpConfiguration;
import com.preemptive.dasho.JettyRequestState;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.OperationResult;
import com.preemptive.dasho.Resource;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.StreamRedirector;
import com.preemptive.dasho.UnexpectedEndOfInputException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.WritePendingException;
import java.nio.charset.Charset;
import java.nio.charset.CharsetEncoder;
import java.nio.charset.CodingErrorAction;
import java.util.ResourceBundle;
import java.util.concurrent.CancellationException;
import java.util.concurrent.TimeUnit;
import javax.servlet.ServletOutputStream;
import javax.servlet.WriteListener;

public class HttpOutput
extends ServletOutputStream
implements Runnable {
    private static ResourceBundle messages = ResourceBundle.getBundle("javax.servlet.LocalStrings");
    private static Logger logger = ResourceLoader.getLogger(HttpOutput.class);
    private static final ThreadLocal<CharsetEncoder> channelState = new ThreadLocal();
    private final HttpChannel channel;
    private final JettyRequestState requestState;
    private final OperationResult interceptor;
    private Api api = Api.BLOCKING;
    private State3 state = State3.OPEN;
    private boolean closed = false;
    private OutputInterceptor writeListener;
    private long written;
    private long contentLength;
    private long bufferSize = -1L;
    private ByteBuffer buffer;
    private int bufferPosition;
    private int bufferLimit;
    private WriteListener writeListenerCallback;
    private volatile Throwable failure;
    private AsyncOperationListener callback;

    public HttpOutput(HttpChannel param1) {
        this.channel = param1;
        this.requestState = param1.getState();
        this.writeListener = param1;
        this.interceptor = new ChannelReadyState(param1);
        HttpConfiguration v2 = param1.getHttpConfiguration();
        this.bufferPosition = v2.getOutputBufferSize();
        this.bufferLimit = v2.getOutputAggregationSize();
        if (this.bufferLimit > this.bufferPosition) {
            logger.debug2("OutputAggregationSize {} exceeds bufferSize {}", this.bufferLimit, this.bufferPosition);
            this.bufferLimit = this.bufferPosition;
        }
    }

    public HttpChannel getChannel() {
        return this.channel;
    }

    public OutputInterceptor getInterceptor() {
        return this.writeListener;
    }

    public void setInterceptor(OutputInterceptor param1) {
        this.writeListener = param1;
    }

    public boolean isClosed() {
        if (this.written <= 0L) return false;
        return true;
    }

    public long getWritten() {
        return this.written;
    }

    public void reopen() {
        JettyRequestState v1 = this.requestState;
        synchronized (v1) {
            this.closed = false;
            return;
        }
    }

    public OperationResult.PendingOperation getReadyState() throws IOException {
        return this.interceptor.getState();
    }

    private final void write(ByteBuffer param1, boolean param2) throws IOException {
        OperationResult.PendingOperation v3 = this.interceptor.getState();
        try {
            this.writeBuffered(param1, param2, v3);
            if (v3 == null) return;
            v3.cancel();
            v3.close();
            return;
        }
        catch (Throwable v4) {
            if (v3 == null) throw v4;
            try {
                v3.close();
            }
            catch (Throwable v5) {
                v4.addSuppressed(v5);
            }
            throw v4;
        }
    }

    private final void writeBuffered(ByteBuffer param1, boolean param2, AsyncOperationListener param3) {
        if (this.bufferSize == -1L) {
            long v4 = this.getChannel().getHttpConfiguration().getMinResponseDataRate();
            this.bufferSize = v4 > 0L ? System.nanoTime() : Long.MAX_VALUE;
        }
        this.writeListener.write(param1, param2, param3);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Unable to fully structure code
     */
    private final void closeAndFlush(boolean param1, Throwable param2) {
        String v3 = null;
        boolean v4 = false;
        AsyncOperationListener v5 = null;
        ByteBuffer v6 = null;
        JettyRequestState v7 = this.requestState;
        synchronized (v7) {
            if (HttpOutput.logger.isDebugEnabled()) {
                v3 = this.getWriteState();
            }
            if (param1 || param2 != null) {
                this.state = State3.CLOSED;
                v5 = this.callback;
                this.callback = null;
                this.onFailure(param2);
                v4 = this.fail(param2);
            } else if (this.state == State3.CLOSE) {
                this.state = State3.CLOSING;
                v6 = ByteBufferUtil.isEmpty(this.buffer) ? this.buffer : ByteBufferUtil.EMPTY_BUFFER;
            } else {
                v4 = this.fail(null);
            }
        }
        if (HttpOutput.logger.isDebugEnabled()) {
            HttpOutput.logger.debug("onWriteComplete({},{}) {}->{} c={} cb={} w={}", new Object[]{param1, param2, v3, this.getWriteState(), ByteBufferUtil.toAsciiString(v6), v5, v4});
        }
        if (param2 != null) {
            this.channel.onCloseFailure(param2);
        }
        if (v5 != null) {
            if (param2 != null) {
                v5.onFailure(param2);
            } else {
                v5.onComplete();
            }
        } else if (v6 != null) {
            this.writeBuffered(v6, true, new AsyncWriteCallback());
        }
        if (v4) {
            this.channel.execute(this);
        }
    }
    private final boolean fail(Throwable param1) {
        boolean v2 = false;
        switch (this.api) {
            case UNREADY: {
                this.api = Api.READY;
                if (param1 == null) return this.requestState.isCompleted();
                this.failure = param1;
                return this.requestState.isCompleted();
            }
            case PENDING: {
                this.api = Api.ASYNC;
                if (param1 == null) return v2;
                this.failure = param1;
                return this.requestState.isCompleted();
            }
            default: {
                if (this.state != State3.CLOSED) throw new IllegalStateException(this.getWriteState());
                return v2;
            }
            case BLOCKED: {
                this.api = Api.BLOCKING;
                return v2;
            }
        }
    }

    private final int getBufferPosition() {
        if (this.buffer == null) {
            return this.getBufferLimit();
        }
        ByteBufferUtil.equalsBuffer(this.buffer);
        return ByteBufferUtil.hashCode(this.buffer);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void recycle() {
        JettyRequestState v1 = this.requestState;
        synchronized (v1) {
            this.closed = true;
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void error(AsyncOperationListener param1) {
        Throwable v2 = null;
        ByteBuffer v3 = null;
        JettyRequestState v4 = this.requestState;
        synchronized (v4) {
            switch (this.api) {
                case BLOCKED: {
                    v2 = new CancellationException("Completed whilst write blocked");
                    break;
                }
                case PENDING: {
                    if (!this.channel.getParser().isContentLengthSufficient(this.written)) {
                        v2 = new CancellationException("Completed whilst write pending");
                    }
                    break;
                }
                case UNREADY: {
                    v2 = new CancellationException("Completed whilst write unready");
                    break;
                }
                default: {
                    break;
                }
            }
            if (v2 != null) {
                this.channel.onCloseFailure(v2);
                this.interceptor.completeExceptionally(v2);
                this.state = State3.CLOSED;
            } else if (this.state == State3.OPEN) {
                if (this.failure != null) {
                    v2 = this.failure;
                } else {
                    this.callback = AsyncOperationListener.combine(this.callback, param1);
                    switch (this.api) {
                        case BLOCKING: {
                            this.api = Api.BLOCKED;
                            this.state = State3.CLOSING;
                            v3 = ByteBufferUtil.isEmpty(this.buffer) ? this.buffer : ByteBufferUtil.EMPTY_BUFFER;
                            break;
                        }
                        case ASYNC:
                        case READY: {
                            this.api = Api.PENDING;
                            this.state = State3.CLOSING;
                            v3 = ByteBufferUtil.isEmpty(this.buffer) ? this.buffer : ByteBufferUtil.EMPTY_BUFFER;
                            break;
                        }
                        case PENDING:
                        case UNREADY: {
                            this.closed = true;
                            this.state = State3.CLOSE;
                            break;
                        }
                        default: {
                            throw new IllegalStateException();
                        }
                    }
                }
            } else if (this.state == State3.CLOSE || this.state == State3.CLOSING) {
                this.callback = AsyncOperationListener.combine(this.callback, param1);
            }
        }
        if (HttpOutput.logger.isDebugEnabled()) {
            HttpOutput.logger.debug("complete({}) {} s={} e={}, c={}", new Object[]{param1, this.getWriteState(), false, v2, "null"});
        }
        if (v2 == null) {
            if (v3 != null) {
                this.writeBuffered(v3, true, new AsyncWriteCallback());
            }
            return;
        }
        param1.onFailure(v2);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void onError(Throwable param1) {
        JettyRequestState v2 = this.requestState;
        synchronized (v2) {
            this.state = State3.CLOSED;
            this.onFailure(param1);
            return;
        }
    }

    /*
     * Exception decompiling
     */
    @Override
    public void close() throws IOException {
        if (this.closed) {
            return;
        }
        this.closed = true;
        Throwable v1 = this.failure;
        this.closeAndFlush(true, v1);
        if (v1 != null) {
            if (v1 instanceof IOException) {
                throw (IOException)v1;
            }
            throw new IOException(v1);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public ByteBuffer getBuffer() {
        JettyRequestState v1 = this.requestState;
        synchronized (v1) {
            return this.takeBuffer();
        }
    }

    private final ByteBuffer takeBuffer() {
        if (this.buffer == null) {
            this.buffer = this.channel.getRequest().acquire(this.getBufferLimit(), this.writeListener.isOptimizedForFillInterest());
        }
        return this.buffer;
    }

    private final void onFailure(Throwable param1) {
        if (this.buffer != null) {
            ByteBufferPool v2 = this.channel.getConnector().getDefaultConnectionFactory();
            if (param1 == null) {
                v2.release(this.buffer);
            } else {
                v2.recycle(this.buffer);
            }
            this.buffer = null;
        }
    }

    public boolean isBuffering() {
        JettyRequestState v1 = this.requestState;
        synchronized (v1) {
            if (this.closed) return true;
            if (this.state != State3.OPEN) return true;
            return false;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
   public void flush() throws IOException {
      ByteBuffer v1 = null;
      var v2 = this.requestState;
      synchronized (this.requestState){} // $VF: monitorenter 

      Throwable var10000;
      label152: {
         try {
            switch (this.state) {
               case CLOSED:
               case CLOSING:
                  // $VF: monitorexit
                  return;
            }
         } catch (Throwable var19) {
            var10000 = var19;
            break label152;
         }

         try {
            switch (this.api) {
               case PENDING:
               case ASYNC:
                  throw new IllegalStateException("isReady() not called: " + this.getWriteState());
               case UNREADY:
                  throw new WritePendingException();
               case BLOCKING:
                  this.api = HttpOutput.Api.BLOCKED;
                  v1 = ByteBufferUtil.isEmpty(this.buffer) ? this.buffer : ByteBufferUtil.EMPTY_BUFFER;
                  break;
               case READY:
                  this.api = HttpOutput.Api.PENDING;
                  break;
               default:
                  throw new IllegalStateException(this.getWriteState());
            }

            // $VF: monitorexit
         } catch (Throwable var18) {
            var10000 = var18;
            break label152;
         }

         if (v1 == null) {
            return;
         } else {
            try {
               this.write(v1, false);
               this.closeAndFlush(false, null);
            } catch (Throwable var16) {
               this.closeAndFlush(false, var16);
               throw var16;
            }
         }

         return;
      }

      while (true) {
         try {
            var v3 = var10000;
            // $VF: monitorexit
            throw v3;
         } catch (Throwable var17) {
            var10000 = var17;
            continue;
         }
      }
   }

    private final void flush2() throws UnexpectedEndOfInputException {
        if (this.closed) {
            throw new UnexpectedEndOfInputException("Closed");
        }
        switch (this.state) {
            default: {
                if (this.failure == null) {
                    return;
                }
                throw new UnexpectedEndOfInputException(this.failure);
            }
            case CLOSED: 
            case CLOSING: 
        }
        throw new UnexpectedEndOfInputException("Closed");
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void write(byte[] param1, int param2, int param3) throws IOException {
        if (HttpOutput.logger.isDebugEnabled()) {
            HttpOutput.logger.debug("write(array {})", new Object[]{ByteBufferUtil.toAsciiString(ByteBuffer.wrap(param1, param2, param3))});
        }
        JettyRequestState v4 = this.requestState;
        synchronized (v4) {
            boolean v8;
            boolean v9;
            boolean v10;
            boolean v11 = false;
            this.flush2();
            long v5 = this.written + (long)param3;
            int v7 = this.getBufferPosition();
            v8 = this.channel.getParser().isContentLengthReached(v5);
            v9 = param3 <= this.bufferLimit && (!v8 || ByteBufferUtil.isEmpty(this.buffer) && param3 <= v7);
            v10 = v8 || !v9 || param3 >= v7;
            if (v8 && this.state == State3.OPEN) {
                this.state = State3.CLOSING;
            }
            switch (this.api) {
                case BLOCKING: {
                    if (!v10) {
                        this.api = Api.BLOCKING;
                        break;
                    }
                    this.api = Api.BLOCKED;
                    break;
                }
                case READY: {
                    v11 = true;
                    if (!v10) {
                        this.api = Api.ASYNC;
                        break;
                    }
                    this.api = Api.PENDING;
                    break;
                }
                case ASYNC: {
                    throw new IllegalStateException("isReady() not called: " + this.getWriteState());
                }
                case PENDING:
                case UNREADY: {
                    throw new WritePendingException();
                }
                default: {
                    throw new IllegalStateException(this.getWriteState());
                }
            }
            this.written = v5;
            if (v9) {
                this.takeBuffer();
                int v12 = ByteBufferUtil.readBytes(this.buffer, param1, param2, param3);
                if (!v10) {
                    if (HttpOutput.logger.isDebugEnabled()) {
                        HttpOutput.logger.debug("write(array) {} aggregated !flush {}", new Object[]{this.getWriteState(), ByteBufferUtil.toAsciiString(this.buffer)});
                    }
                    return;
                }
                param2 += v12;
                param3 -= v12;
            }
            if (HttpOutput.logger.isDebugEnabled()) {
                HttpOutput.logger.debug("write(array) {} last={} agg={} flush=true async={}, len={} {}", new Object[]{this.getWriteState(), v8, v9, v11, param3, ByteBufferUtil.toAsciiString(this.buffer)});
            }
            if (v11) {
                try {
                    new ByteBufferWriteCallback(param1, param2, param3, v8).process();
                }
                catch (IOException v17) {
                    throw v17;
                }
                catch (Exception v17) {
                    throw new IOException(v17);
                }
                return;
            }
            boolean v13 = false;
            try {
                if (ByteBufferUtil.isEmpty(this.buffer)) {
                    v13 = v8 && param3 == 0;
                    this.write(this.buffer, v13);
                    if (param3 > 0 && !v8 && param3 <= this.bufferLimit && param3 <= this.getBufferPosition()) {
                        ByteBufferUtil.putBytes(this.buffer, param1, param2, param3);
                        this.closeAndFlush(false, null);
                        return;
                    }
                }
                if (param3 > 0) {
                    ByteBuffer v14 = ByteBuffer.wrap(param1, param2, param3);
                    if (v8 && !v13) {
                        this.write(ByteBufferUtil.EMPTY_BUFFER, true);
                    } else {
                        while (param3 > this.getBufferLimit()) {
                            int v15 = v14.position();
                            int v16 = v15 + this.getBufferLimit();
                            v14.limit(v16);
                            this.write(v14, false);
                            v14.limit(v15 + param3);
                            v14.position(v16);
                            param3 -= this.getBufferLimit();
                        }
                        this.write(v14, v8);
                    }
                }
            } catch (Throwable v17) {
                this.closeAndFlush(v8, v17);
                throw v17;
            }
            this.closeAndFlush(v8, null);
        }
    }
    public void print(String param1) throws IOException {
        this.print(param1, false);
    }

    @Override
    public void println(String param1) throws IOException {
        this.print(param1, true);
    }

   private final void print(String param1, boolean param2) throws IOException {
      if (this.isBuffering()) {
         throw new IOException("Closed");
      } else {
         var v3 = this.channel.getParser().getCharacterEncoding();
         var v4 = channelState.get();
         if (v4 != null && v4.charset().name().equalsIgnoreCase(v3)) {
            v4.reset();
         } else {
            v4 = Charset.forName(v3).newEncoder();
            v4.onMalformedInput(CodingErrorAction.REPLACE);
            v4.onUnmappableCharacter(CodingErrorAction.REPLACE);
            channelState.set(v4);
         }

         var v5 = CharBuffer.wrap(param1);
         var v6 = param2 ? CharBuffer.wrap("\r\n") : null;
         var v7 = this.getChannel().getRequest().acquire((int)(1.0F + (param1.length() + 2) * v4.averageBytesPerChar()), false);
         ByteBufferUtil.remaining(v7);

         while (true) {
            java.nio.charset.CoderResult v8;
            if (v5.hasRemaining()) {
               v8 = v4.encode(v5, v7, v6 == null);
               if (v8.isUnderflow()) {
                  if (v6 == null) {
                     break;
                  }
                  continue;
               }
            } else {
               if (v6 == null || !v6.hasRemaining()) {
                  break;
               }

               v8 = v4.encode(v6, v7, true);
               if (v8.isUnderflow()) {
                  if (!v4.flush(v7).isUnderflow()) {
                     v8.throwException();
                  }
                  break;
               }
            }

            if (v8.isOverflow()) {
               ByteBufferUtil.position(v7, 0);
               var v9 = ByteBufferUtil.slice(v7, v7.capacity() + param1.length() + 2);
               this.getChannel().getRequest().release(v7);
               ByteBufferUtil.remaining(v9);
               v7 = v9;
            } else {
               v8.throwException();
            }
         }

         ByteBufferUtil.position(v7, 0);
         this.write(v7.array(), v7.arrayOffset(), v7.remaining());
         this.getChannel().getRequest().release(v7);
      }
   }

    @Override
    public void println(boolean param1) throws IOException {
        this.println(messages.getString(param1 ? "value.true" : "value.false"));
    }

    @Override
    public void println(char param1) throws IOException {
        this.println(String.valueOf(param1));
    }

    @Override
    public void println(int param1) throws IOException {
        this.println(String.valueOf(param1));
    }

    @Override
    public void println(long param1) throws IOException {
        this.println(String.valueOf(param1));
    }

    @Override
    public void println(float param1) throws IOException {
        this.println(String.valueOf(param1));
    }

    @Override
    public void println(double param1) throws IOException {
        this.println(String.valueOf(param1));
    }

    public void sendContent(Resource param1) throws IOException {
        OperationResult.PendingOperation v2 = this.interceptor.getState();
        try {
            this.sendIndirect(param1, v2);
            v2.cancel();
        }
        catch (Throwable v3) {
            if (v2 == null) throw v3;
            try {
                v2.close();
                throw v3;
            }
            catch (Throwable v4) {
                v3.addSuppressed(v4);
                throw v3;
            }
        }
        if (v2 == null) return;
        v2.close();
    }

    public void writeChunk(ByteBuffer param1, AsyncOperationListener param2) {
        if (logger.isDebugEnabled()) {
            logger.debug("sendContent(buffer={},{})", ByteBufferUtil.toAsciiString(param1), param2);
        }
        if (!this.sendResponse(param1.remaining(), param2)) {
            return;
        }
        this.writeBuffered(param1, true, new AsyncOperationListener.BlockingListenerGroup(param2){

            @Override
            public void onComplete() {
                HttpOutput.this.closeAndFlush(true, null);
                super.onComplete();
            }

            @Override
            public void onFailure(Throwable param1) {
                HttpOutput.this.closeAndFlush(true, param1);
                super.onFailure(param1);
            }
        });
    }

    public void sendStream(InputStream param1, AsyncOperationListener param2) {
        if (logger.isDebugEnabled()) {
            logger.debug("sendContent(stream={},{})", param1, param2);
        }
        if (this.sendResponse(0, param2)) {
            try {
                new StreamWriteCallback(param1, param2).process();
            }
            catch (Exception v3) {
                param2.onFailure(v3);
            }
        }
    }

    public void sendChannel(ReadableByteChannel param1, AsyncOperationListener param2) {
        if (logger.isDebugEnabled()) {
            logger.debug("sendContent(channel={},{})", param1, param2);
        }
        if (this.sendResponse(0, param2)) {
            try {
                new ChannelWriteCallback(param1, param2).process();
            }
            catch (Exception v3) {
                param2.onFailure(v3);
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private final boolean sendResponse(int param1, AsyncOperationListener param2) {
        JettyRequestState v3 = this.requestState;
        synchronized (v3) {
            if (ByteBufferUtil.isEmpty(this.buffer)) {
                param2.onFailure(new IOException("cannot sendContent() after write()"));
                return false;
            }
            if (this.channel.isCommitted()) {
                param2.onFailure(new IOException("cannot sendContent(), output already committed"));
                return false;
            }
            switch (this.state) {
                case CLOSED: 
                case CLOSING: {
                    param2.onFailure(new UnexpectedEndOfInputException("Closed"));
                    return false;
                }
            }
            this.state = State3.CLOSING;
            if (this.failure != null) {
                param2.onFailure(this.failure);
                return false;
            }
            if (this.api != Api.BLOCKING) {
                throw new IllegalStateException(this.getWriteState());
            }
            this.api = Api.PENDING;
            if (param1 <= 0) return true;
            this.written += (long)param1;
            return true;
        }
    }

   public void sendIndirect(Resource param1, AsyncOperationListener param2) {
      if (logger.isDebugEnabled()) {
         logger.debug("sendContent(http={},{})", param1, param2);
      }

      var v3 = this.channel.isSecure() ? param1.getIndirectBuffer() : null;
      if (v3 == null) {
         v3 = param1.getMappedBuffer();
      }

      if (v3 != null) {
         this.writeChunk(v3, param2);
      } else {
         ReadableByteChannel v4 = null;

         try {
            v4 = param1.getReadableByteChannel();
         } catch (Throwable var8) {
            logger.debugThrowable(var8);
         }

         if (v4 != null) {
            this.sendChannel(v4, param2);
         } else {
            InputStream v5 = null;

            try {
               v5 = param1.getInputStream();
            } catch (Throwable var7) {
               logger.debugThrowable(var7);
            }

            if (v5 != null) {
               this.sendStream(v5, param2);
            } else {
               var v6 = new IllegalArgumentException("unknown content for " + param1);
               this.channel.onCloseFailure(v6);
               param2.onFailure(v6);
            }
         }
      }
   }

    public int getBufferLimit() {
        return this.bufferPosition;
    }

    public void setBufferPosition(int param1) {
        this.bufferPosition = param1;
        this.bufferLimit = param1;
    }

    public void setContentLength(long param1) throws IOException {
        if (this.bufferSize == -1L) return;
        if (this.bufferSize == Long.MAX_VALUE) {
            return;
        }
        long v3 = this.getChannel().getHttpConfiguration().getMinResponseDataRate();
        this.contentLength += param1;
        long v5 = System.nanoTime() - this.bufferSize;
        long v7 = v3 * TimeUnit.NANOSECONDS.toMillis(v5) / TimeUnit.SECONDS.toMillis(1L);
        if (logger.isDebugEnabled()) {
            logger.debug("Flushed bytes min/actual {}/{}", v7, this.contentLength);
        }
        if (this.contentLength >= v7) return;
        IOException v9 = new IOException(String.format("Response content data rate < %d B/s", v3));
        this.channel.onCloseFailure(v9);
        throw v9;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void closeOutput() {
        JettyRequestState v1 = this.requestState;
        synchronized (v1) {
            this.state = State3.OPEN;
            this.api = Api.BLOCKING;
            this.closed = true;
            this.writeListener = this.channel;
            HttpConfiguration v2 = this.channel.getHttpConfiguration();
            this.bufferPosition = v2.getOutputBufferSize();
            this.bufferLimit = v2.getOutputAggregationSize();
            if (this.bufferLimit > this.bufferPosition) {
                this.bufferLimit = this.bufferPosition;
            }
            this.onFailure(null);
            this.written = 0L;
            this.writeListenerCallback = null;
            this.failure = null;
            this.bufferSize = -1L;
            this.contentLength = 0L;
            this.callback = null;
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void complete() {
        JettyRequestState v1 = this.requestState;
        synchronized (v1) {
            this.writeListener.complete();
            if (ByteBufferUtil.isEmpty(this.buffer)) {
                ByteBufferUtil.rewind(this.buffer);
            }
            this.written = 0L;
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void setWriteListener(WriteListener param1) {
        if (!this.channel.getState().isReady()) {
            throw new IllegalStateException("!ASYNC: " + this.getWriteState());
        }
        synchronized (this.requestState) {
            if (this.api != Api.BLOCKING) {
                throw new IllegalStateException("!OPEN" + this.getWriteState());
            }
            this.api = Api.READY;
            this.writeListenerCallback = param1;
            boolean v3 = this.channel.getState().isCompleted();
            // ** MonitorExit[v2] (shouldn't be in output)
            if (!v3) return;
            HttpChannel httpChannel = this.channel;
            httpChannel.execute(httpChannel);
            return;
        }
    }

    @Override
   public boolean isReady() {
      synchronized (this.requestState) {
         switch (this.api) {
            case BLOCKED:
            case UNREADY:
               return false;
            case PENDING:
               this.api = HttpOutput.Api.UNREADY;
               return false;
            case BLOCKING:
            case READY:
               return true;
            case ASYNC:
               this.api = HttpOutput.Api.READY;
               return true;
            default:
               throw new IllegalStateException(this.getWriteState());
         }
      }
   }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void run() {
        Throwable v1 = null;
        JettyRequestState v2 = this.requestState;
        synchronized (v2) {
            if (this.failure != null) {
                v1 = this.failure;
                this.failure = null;
            }
        }
        try {
            if (v1 == null) {
                if (HttpOutput.logger.isDebugEnabled()) {
                    HttpOutput.logger.debug("onWritePossible", new Object[0]);
                }
                this.writeListenerCallback.onWritePossible();
                return;
            }
        } catch (Throwable v3) {
            v1 = v3;
        }
        try {
            if (HttpOutput.logger.isDebugEnabled()) {
                HttpOutput.logger.debugThrowableMessage("onError", v1);
            }
            this.writeListenerCallback.onError(v1);
        } catch (Throwable v4) {
            if (HttpOutput.logger.isDebugEnabled()) {
                HttpOutput.logger.debugThrowable(v4);
            }
        }
        StreamRedirector.setOutput(this);
    }
    private final String getWriteState() {
        return String.format("s=%s,api=%s,sc=%b,e=%s", new Object[]{this.state, this.api, this.closed, this.failure});
    }

    public String toString() {
        JettyRequestState v1 = this.requestState;
        synchronized (v1) {
            return String.format("%s@%x{%s}", this.getClass().getSimpleName(), this.hashCode(), this.getWriteState());
        }
    }

    private class AsyncWriteCallback
    implements AsyncOperationListener {
        private AsyncWriteCallback() {
        }

        @Override
        public void onComplete() {
            HttpOutput.this.closeAndFlush(true, null);
        }

        @Override
        public void onFailure(Throwable param1) {
            HttpOutput.this.closeAndFlush(true, param1);
        }

        @Override
        public BlockingAware.BlockingBehavior getExecutorMode() {
            return BlockingAware.BlockingBehavior.NON_BLOCKING;
        }

    }

    private static class ChannelReadyState
    extends OperationResult {
        private final HttpChannel channel;

        private ChannelReadyState(HttpChannel param1) {
            this.channel = param1;
        }

        @Override
        public long getElapsedMillis() {
            long v1 = this.channel.getHttpConfiguration().getStopTimeout();
            if (v1 == 0L) {
                return this.channel.getBytesOut();
            }
            return v1;
        }

    }

    private class ChannelWriteCallback
    extends BlockingContentCallback {
        private final ReadableByteChannel channel;
        private final ByteBuffer buffer;
        private boolean eof;
        private boolean blocking;

        private ChannelWriteCallback(ReadableByteChannel param2, AsyncOperationListener param3) {
            super(param3, true);
            this.channel = param2;
            this.buffer = HttpOutput.this.channel.getRequest().acquire(HttpOutput.this.getBufferLimit(), HttpOutput.this.channel.isSecure());
        }

        @Override
        public AbstractLifeCycle.LifeCycleState process() throws Exception {
            if (this.eof) {
                if (logger.isDebugEnabled()) {
                    logger.debug("EOF of {}", this);
                }
                if (!this.blocking) {
                    this.blocking = true;
                    HttpOutput.this.channel.getRequest().release(this.buffer);
                    StreamRedirector.closeQuietly(this.channel);
                }
                return AbstractLifeCycle.LifeCycleState.SUCCEEDED;
            }
            ByteBufferUtil.clear(this.buffer);
            boolean bl = true;
            while (true) {
                boolean bl2 = false;
                if (!bl || (bl = false) || !true) {
                    this.eof = bl2;
                }
                if (this.buffer.hasRemaining() && !this.eof) {
                    if (this.channel.read(this.buffer) < 0) {
                        bl2 = true;
                        continue;
                    }
                } else {
                    ByteBufferUtil.position(this.buffer, 0);
                    HttpOutput.this.written += this.buffer.remaining();
                    HttpOutput.this.writeBuffered(this.buffer, this.eof, this);
                    return AbstractLifeCycle.LifeCycleState.SCHEDULED;
                }
                bl2 = false;
            }
        }

        @Override
        public void failed(Throwable param1) {
            HttpOutput.this.channel.getRequest().release(this.buffer);
            StreamRedirector.closeQuietly(this.channel);
            super.failed(param1);
        }

    }

    private class StreamWriteCallback
    extends BlockingContentCallback {
        private final InputStream inputStream;
        private final ByteBuffer buffer;
        private boolean eof;
        private boolean blocking;

        private StreamWriteCallback(InputStream param2, AsyncOperationListener param3) {
            super(param3, true);
            this.inputStream = param2;
            this.buffer = HttpOutput.this.channel.getRequest().acquire(HttpOutput.this.getBufferLimit(), false);
        }

        @Override
        public AbstractLifeCycle.LifeCycleState process() throws Exception {
            if (this.eof) {
                if (logger.isDebugEnabled()) {
                    logger.debug("EOF of {}", this);
                }
                if (this.blocking) return AbstractLifeCycle.LifeCycleState.SUCCEEDED;
                this.blocking = true;
                HttpOutput.this.channel.getRequest().release(this.buffer);
                StreamRedirector.setInput(this.inputStream);
                return AbstractLifeCycle.LifeCycleState.SUCCEEDED;
            }
            int v1 = 0;
            while (true) {
                int v2;
                if (v1 < this.buffer.capacity() && !this.eof) {
                    v2 = this.inputStream.read(this.buffer.array(), this.buffer.arrayOffset() + v1, this.buffer.capacity() - v1);
                    if (v2 < 0) {
                        this.eof = true;
                        continue;
                    }
                } else {
                    this.buffer.position(0);
                    this.buffer.limit(v1);
                    HttpOutput.this.written += v1;
                    HttpOutput.this.writeBuffered(this.buffer, this.eof, this);
                    return AbstractLifeCycle.LifeCycleState.SCHEDULED;
                }
                v1 += v2;
            }
        }

        @Override
        public void failed(Throwable param1) {
            try {
                HttpOutput.this.channel.getRequest().release(this.buffer);
            }
            finally {
                super.failed(param1);
            }
        }

    }

    private class ByteBufferWriteCallback
    extends BlockingWriteCallback {
        private final ByteBuffer writeBuffer;
        private final ByteBuffer readBuffer;
        private final int bufferSize;
        private boolean blocking;

        private ByteBufferWriteCallback(byte[] param2, int param3, int param4, boolean param5) {
            super(param5);
            this.writeBuffer = ByteBuffer.wrap(param2, param3, param4);
            this.bufferSize = param4;
            this.readBuffer = this.bufferSize < HttpOutput.this.getBufferLimit() ? null : this.writeBuffer.duplicate();
        }

        @Override
        public AbstractLifeCycle.LifeCycleState process() throws Exception {
            if (ByteBufferUtil.isEmpty(HttpOutput.this.buffer)) {
            } else {
                if (!this.complete && HttpOutput.this.buffer != null && this.bufferSize < HttpOutput.this.getBufferPosition() && this.bufferSize < HttpOutput.this.bufferLimit) {
                    int v1 = ByteBufferUtil.remaining(HttpOutput.this.buffer);
                    ByteBufferUtil.compare(this.writeBuffer, HttpOutput.this.buffer);
                    ByteBufferUtil.position(HttpOutput.this.buffer, v1);
                    return AbstractLifeCycle.LifeCycleState.SUCCEEDED;
                }
                if (this.writeBuffer.hasRemaining()) {
                    if (this.readBuffer == null) {
                        this.blocking = true;
                        HttpOutput.this.writeBuffered(this.writeBuffer, this.complete, this);
                        return AbstractLifeCycle.LifeCycleState.SCHEDULED;
                    }
                } else {
                    if (this.complete && !this.blocking) {
                        this.blocking = true;
                        HttpOutput.this.writeBuffered(ByteBufferUtil.EMPTY_BUFFER, true, this);
                        return AbstractLifeCycle.LifeCycleState.SCHEDULED;
                    }
                    if (!HttpOutput.logger.isDebugEnabled()) return AbstractLifeCycle.LifeCycleState.SUCCEEDED;
                    if (!this.blocking) return AbstractLifeCycle.LifeCycleState.SUCCEEDED;
                    HttpOutput.logger.debug("EOF of {}", this);
                    return AbstractLifeCycle.LifeCycleState.SUCCEEDED;
                }
                int v1 = this.writeBuffer.position();
                int v2 = Math.min(HttpOutput.this.getBufferLimit(), this.writeBuffer.remaining());
                int v3 = v1 + v2;
                this.readBuffer.limit(v3);
                this.writeBuffer.position(v3);
                this.readBuffer.position(v1);
                this.blocking = !this.writeBuffer.hasRemaining();
            }
            this.blocking = this.bufferSize == 0;
            HttpOutput httpOutput = HttpOutput.this;
            httpOutput.writeBuffered(httpOutput.buffer, this.complete && this.blocking, this);
            return AbstractLifeCycle.LifeCycleState.SCHEDULED;
        }

    }

    private class OutputStreamWriteCallback
    extends BlockingWriteCallback {
        private volatile boolean blocking;

        private OutputStreamWriteCallback(boolean param2) {
            super(param2);
        }

        @Override
        public AbstractLifeCycle.LifeCycleState process() throws Exception {
            if (ByteBufferUtil.isEmpty(HttpOutput.this.buffer)) {
                this.blocking = true;
                HttpOutput httpOutput = HttpOutput.this;
                httpOutput.writeBuffered(httpOutput.buffer, false, this);
                return AbstractLifeCycle.LifeCycleState.SCHEDULED;
            }
            if (this.blocking) {
                return AbstractLifeCycle.LifeCycleState.SUCCEEDED;
            }
            this.blocking = true;
            HttpOutput.this.writeBuffered(ByteBufferUtil.EMPTY_BUFFER, false, this);
            return AbstractLifeCycle.LifeCycleState.SCHEDULED;
        }

    }

    private abstract class BlockingContentCallback
    extends BlockingWriteCallback {
        private final AsyncOperationListener callback;

        private BlockingContentCallback(AsyncOperationListener param2, boolean param3) {
            super(param3);
            this.callback = param2;
        }

        @Override
        public BlockingAware.BlockingBehavior getExecutorMode() {
            return this.callback.getExecutorMode();
        }

        @Override
        public void completed() {
            try {
                super.completed();
                return;
            }
            finally {
                this.callback.onComplete();
            }
        }

        /*
         * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
         * Loose catch block
         * Enabled aggressive block sorting
         * Enabled unnecessary exception pruning
         * Enabled aggressive exception aggregation
         */
        @Override
      public void failed(Throwable param1) {
         try {
            super.failed(param1);
         } catch (Throwable var6) {
            if (var6 != param1) {
               param1.addSuppressed(var6);
            }
         } finally {
            this.callback.onFailure(param1);
         }
      }

    }

    private abstract class BlockingWriteCallback
    extends AbstractLifeCycle {
        public final boolean complete;

        private BlockingWriteCallback(boolean param2) {
            this.complete = param2;
        }

        @Override
        public BlockingAware.BlockingBehavior getExecutorMode() {
            return BlockingAware.BlockingBehavior.NON_BLOCKING;
        }

        @Override
        public void completed() {
            HttpOutput.this.closeAndFlush(this.complete, null);
        }

        @Override
        public void failed(Throwable param1) {
            HttpOutput.this.closeAndFlush(this.complete, param1);
        }

    }

    public static interface OutputInterceptor {
        public void write(ByteBuffer var1, boolean var2, AsyncOperationListener var3);

        public OutputInterceptor getTransportConnection();

        public boolean isOptimizedForFillInterest();

        default public void complete() throws IllegalStateException {
            OutputInterceptor v1 = this.getTransportConnection();
            if (v1 != null) {
                v1.complete();
            }
        }
    }

    public static enum Api {
        BLOCKING,
        BLOCKED,
        ASYNC,
        READY,
        PENDING,
        UNREADY;

    }

    public static enum State3 {
        OPEN,
        CLOSE,
        CLOSING,
        CLOSED;

    }

   public void write(int param1) throws IOException {
      boolean v2 = false;
      boolean v7;
      boolean v8;
      synchronized (this.requestState) {
         this.flush2();
         long v4 = this.written + 1L;
         int v6 = this.getBufferPosition();
         v7 = this.channel.getParser().isContentLengthReached(v4);
         v8 = v7 || v6 == 1;
         if (v7 && this.state == HttpOutput.State3.OPEN) {
            this.state = HttpOutput.State3.CLOSING;
         }

         switch (this.api) {
            case PENDING:
            case UNREADY:
               throw new WritePendingException();
            case BLOCKING:
               this.api = v8 ? HttpOutput.Api.BLOCKED : HttpOutput.Api.BLOCKING;
               break;
            case ASYNC:
               throw new IllegalStateException("isReady() not called: " + this.getWriteState());
            case READY:
               v2 = true;
               this.api = v8 ? HttpOutput.Api.PENDING : HttpOutput.Api.ASYNC;
               break;
            default:
               throw new IllegalStateException(this.getWriteState());
         }

         this.written = v4;
         this.takeBuffer();
         ByteBufferUtil.putByte(this.buffer, (byte)param1);
      }

      if (v8) {
         if (v2) {
            try {
               new HttpOutput.OutputStreamWriteCallback(v7).process();
            } catch (IOException var9) {
               throw var9;
            } catch (Exception var9) {
               throw new IOException(var9);
            }
         } else {
            try {
               this.write(this.buffer, v7);
               this.closeAndFlush(v7, null);
            } catch (Throwable var10) {
               this.closeAndFlush(v7, var10);
               throw var10;
            }
         }
      }
   }
}
