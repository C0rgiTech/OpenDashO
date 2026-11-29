package com.preemptive.dasho;

import com.preemptive.dasho.AbstractConnector;
import com.preemptive.dasho.AsyncOperationListener;
import com.preemptive.dasho.ByteBufferPool;
import com.preemptive.dasho.ByteBufferUtil;
import com.preemptive.dasho.ChunkedStream;
import com.preemptive.dasho.Connector;
import com.preemptive.dasho.ContentParseCallback;
import com.preemptive.dasho.ErrorHandler;
import com.preemptive.dasho.HostPort;
import com.preemptive.dasho.HttpConfiguration;
import com.preemptive.dasho.HttpConnection2;
import com.preemptive.dasho.HttpException;
import com.preemptive.dasho.HttpFieldHeader;
import com.preemptive.dasho.HttpHeaderValue;
import com.preemptive.dasho.HttpInput;
import com.preemptive.dasho.HttpMessageGenerator;
import com.preemptive.dasho.HttpOutput;
import com.preemptive.dasho.HttpResponse2;
import com.preemptive.dasho.HttpScheme;
import com.preemptive.dasho.HttpVersion;
import com.preemptive.dasho.JettyHttpServer;
import com.preemptive.dasho.JettyRequestState;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.MutableHttpFields;
import com.preemptive.dasho.NetworkConnection;
import com.preemptive.dasho.ProblemReport;
import com.preemptive.dasho.Request;
import com.preemptive.dasho.RequestResponseHandler;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.ResponseContent;
import com.preemptive.dasho.ScheduledTaskExecutor;
import com.preemptive.dasho.SocketChannelEndPoint;
import com.preemptive.dasho.StringCache;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.EventListener;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.servlet.DispatcherType;
import javax.servlet.ServletException;
import org.eclipse.jetty.http.HttpHeader;

public class HttpChannel
implements Runnable,
HttpOutput.OutputInterceptor {
    public static Listener NULL_LISTENER = new Listener(){};
    private static final Logger LOG = ResourceLoader.getLogger(HttpChannel.class);
    private final AtomicLong requests = new AtomicLong();
    private final Connector connector;
    private final Executor executor;
    private final HttpConfiguration configuration;
    private final NetworkConnection transport;
    private final ContentParseCallback generator;
    private final JettyRequestState state;
    private final Request connection;
    private final HttpResponse2 parser;
    private final Listener listener;
    @Deprecated
    private final List<Listener> eventListeners = new ArrayList<Listener>();
    private MutableHttpFields requestLog;
    private final Supplier<MutableHttpFields> requestLogSupplier = () -> this.requestLog;
    private ResponseContent.FileContent committedMetaData;
    private RequestResponseHandler outputInterceptor;
    private long bytesInAtRequest;
    private long bytesIn;

    public HttpChannel(Connector param1, HttpConfiguration param2, NetworkConnection param3, ContentParseCallback param4) {
        this.connector = param1;
        this.configuration = Objects.requireNonNull(param2);
        this.transport = param3;
        this.generator = param4;
        this.state = new JettyRequestState(this);
        this.connection = new Request(this, this.newConnection(this.state));
        this.parser = new HttpResponse2(this, this.newConnection());
        this.executor = param1.getServer().getThreadPool();
        this.outputInterceptor = param1.getServer().getRequestLog();
        this.listener = param1 instanceof AbstractConnector ? ((AbstractConnector)param1).getConnectionFactory() : NULL_LISTENER;
        if (!LOG.isDebugEnabled()) return;
        LOG.debug("new {} -> {},{},{}", this, this.transport, this.transport == null ? null : this.transport.getEndPoint(), this.state);
    }

    public boolean isExpecting100Continue() {
        return this.state.isAsyncStarted();
    }

    public String getUriPath(String param1) {
        return HostPort.normalizeHost(param1);
    }

    public HttpInput newConnection(JettyRequestState param1) {
        return new HttpInput(param1);
    }

    public HttpOutput newConnection() {
        return new HttpOutput(this);
    }

    public JettyRequestState getState() {
        return this.state;
    }

    public long getBytesIn() {
        return this.bytesIn;
    }

    public Connector getConnector() {
        return this.connector;
    }

    public ContentParseCallback getGenerator() {
        return this.generator;
    }

    public long getBytesOut() {
        return this.transport.getCreatedTimestamp();
    }

    public void setBytesIn(long param1) {
        this.transport.setCreatedTime(param1);
    }

    public ByteBufferPool getRequest() {
        return this.connector.getDefaultConnectionFactory();
    }

    public HttpConfiguration getHttpConfiguration() {
        return this.configuration;
    }

    @Override
    public boolean isOptimizedForFillInterest() {
        return this.getGenerator().isPersistent();
    }

    public JettyHttpServer getServer() {
        return this.connector.getServer();
    }

    public Request getConnection() {
        return this.connection;
    }

    public HttpResponse2 getParser() {
        return this.parser;
    }

    public ChunkedStream getEndPoint() {
        return this.transport.getEndPoint();
    }

    public NetworkConnection getTransport() {
        return this.transport;
    }

    public String getLocalHost() {
        SocketAddress v2;
        HttpConfiguration v1 = this.getHttpConfiguration();
        if (v1 != null && (v2 = v1.getLocalSocketAddress()) instanceof InetSocketAddress) {
            return ((InetSocketAddress)v2).getHostName();
        }
        v2 = this.getLocalAddress();
        if (v2 == null) {
            return null;
        }
        return ((InetSocketAddress)v2).getHostString();
    }

    public int getLocalPort() {
        SocketAddress v2;
        HttpConfiguration v1 = this.getHttpConfiguration();
        if (v1 != null && (v2 = v1.getLocalSocketAddress()) instanceof InetSocketAddress) {
            return ((InetSocketAddress)v2).getPort();
        }
        v2 = this.getLocalAddress();
        return v2 == null ? 0 : ((InetSocketAddress)v2).getPort();
    }

    public InetSocketAddress getLocalAddress() {
        SocketAddress v2;
        HttpConfiguration v1 = this.getHttpConfiguration();
        if (v1 != null && (v2 = v1.getLocalSocketAddress()) instanceof InetSocketAddress) {
            return (InetSocketAddress)v2;
        }
        return this.transport.getRemoteSocketAddress2();
    }

    public InetSocketAddress getRemoteAddress() {
        return this.transport.getRemoteSocketAddress();
    }

    public HostPort getHttpURI() {
        HttpConfiguration v1 = this.getHttpConfiguration();
        if (v1 != null) {
            return v1.getLocalAddressOverride();
        }
        return null;
    }

    public void setInputBufferSize(int param1) throws IOException {
        throw new UnsupportedOperationException();
    }

    public void onClose() {
        this.connection.recycle();
        this.parser.recycle();
        this.committedMetaData = null;
        this.outputInterceptor = this.connector == null ? null : this.connector.getServer().getRequestLog();
        this.bytesIn = 0L;
        this.requestLog = null;
        this.bytesInAtRequest = 0L;
        this.eventListeners.clear();
    }

    public void onIdleTimeout() {
    }

    public void onIdleExpired() {
    }

    public void onFailure(Throwable param1) {
        HttpChannel.this.connection.getConnector().failAndClose(param1);
    }

    public void run() {
        this.handle();
    }

    /*
     * Exception decompiling
     */
    public boolean handle() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("handle {} {}", new Object[]{this.connection.getUserIdentity(), this});
        }
        JettyRequestState.AsyncState v1 = this.state.getAsyncState();
        try {
            switch (v1) {
                case DISPATCH: {
                    if (!this.connection.isAsyncSupportedFlag()) {
                        throw new IllegalStateException("state=" + this.state);
                    }
                    this.handleDispatch(DispatcherType.REQUEST, this::handleRequest);
                    break;
                }
                case ASYNC_DISPATCH: {
                    this.handleDispatch(DispatcherType.ASYNC, this::handleRequest);
                    break;
                }
                case SEND_ERROR: {
                    this.sendErrorResponse();
                    break;
                }
                case ASYNC_ERROR: {
                    throw this.state.getAsyncContextInternal().getThrowable();
                }
                case ASYNC_TIMEOUT: {
                    this.onIdleTimeout();
                    break;
                }
                case WRITE_CALLBACK: {
                    ContextHandler v2 = this.state.getAsyncContext();
                    if (v2 != null) {
                        v2.runInContext(this.connection, this.parser.getHttpOutput());
                    } else {
                        this.parser.getHttpOutput().run();
                    }
                    break;
                }
                case READ_REGISTER: {
                    ContextHandler v2 = this.state.getAsyncContext();
                    if (v2 != null) {
                        v2.runInContext(this.connection, this.connection.getConnector());
                    } else {
                        this.connection.getConnector().run();
                    }
                    break;
                }
                case READ_PRODUCE: {
                    this.state.completeAsync();
                    break;
                }
                case READ_CALLBACK: {
                    this.connection.getConnector().close();
                    break;
                }
                case COMPLETE: {
                    this.onCompleted();
                    break;
                }
                case TERMINATED: {
                    if (!this.parser.isCommitted()) {
                        this.connection.getConnector().close();
                    }
                    break;
                }
                case WAIT: {
                    break;
                }
                default: {
                    throw new IllegalStateException(this.toString());
                }
            }
        } catch (Throwable v3) {
            LOG.debugThrowableMessage("Could not perform dispatch, aborting", v3);
            this.onCloseFailure(v3);
        }
        return v1 == JettyRequestState.AsyncState.WAIT;
    }

    public void onRequestBegin() {
        switch (this.connection.getHttpURI()) {
            case HTTP_1_0: {
                if (this.connection.getConnector().isClosed()) {
                    return;
                }
                this.parser.getHttpFields().computeField(HttpHeader.CONNECTION, (param0, param1) -> {
                    String v2;
                    if (param1 != null && !param1.isEmpty()) {
                        v2 = param1.stream().flatMap(param02 -> Stream.of(param02.getValues()).filter(pl1 -> {
                            if (HttpHeaderValue.KEEP_ALIVE.checkBoolean((String)pl1)) return false;
                            return true;
                        })).collect(Collectors.joining(", "));
                        if (StringCache.isBlank(v2)) {
                            return null;
                        }
                    } else {
                        return null;
                    }
                    return new HttpFieldHeader(HttpHeader.CONNECTION, v2);
                });
                break;
            }
            case HTTP_1_1: {
                if (this.connection.getConnector().isClosed()) {
                    return;
                }
                this.parser.getHttpFields().computeField(HttpHeader.CONNECTION, (param03, param1) -> {
                    if (param1 == null) return HttpConnection2.CONNECTION_FIELD;
                    if (param1.isEmpty()) {
                        return HttpConnection2.CONNECTION_FIELD;
                    }
                    if (!param1.stream().anyMatch(param04 -> param04.containsValue(HttpHeaderValue.CLOSE.asString()))) return new HttpFieldHeader(HttpHeader.CONNECTION, Stream.concat(param1.stream().flatMap(param02 -> Stream.of(param02.getValues()).filter(pl2 -> {
                        if (HttpHeaderValue.KEEP_ALIVE.checkBoolean((String)pl2)) return false;
                        return true;
                    })), Stream.of(HttpHeaderValue.CLOSE.asString())).collect(Collectors.joining(", ")));
                    if (param1.size() != 1) return new HttpFieldHeader(HttpHeader.CONNECTION, param1.stream().flatMap(param02 -> Stream.of(param02.getValues()).filter(pl3 -> {
                        if (HttpHeaderValue.KEEP_ALIVE.checkBoolean((String)pl3)) return false;
                        return true;
                    })).collect(Collectors.joining(", ")));
                    HttpFieldHeader v2 = (HttpFieldHeader)param1.get(0);
                    if (!HttpConnection2.CONNECTION_FIELD.equals((Object)v2)) return new HttpFieldHeader(HttpHeader.CONNECTION, param1.stream().flatMap(param02 -> Stream.of(param02.getValues()).filter(pl4 -> {
                        if (HttpHeaderValue.KEEP_ALIVE.checkBoolean((String)pl4)) return false;
                        return true;
                    })).collect(Collectors.joining(", ")));
                    return v2;
                });
            }
        }
    }

    private final void handleDispatch(DispatcherType param1, Dispatcher param2) throws IOException, ServletException {
        try {
            this.connection.setSecure(false);
            this.parser.closeOutput();
            this.connection.setDispatcherTypeEnum(param1);
            this.listener.onRequestBegin2(this.connection);
            param2.handle();
        }
        catch (Throwable v3) {
            this.listener.onRequestContentFailure(this.connection, v3);
            this.listener.onResponseContentFailure(this.connection);
            this.connection.setDispatcherTypeEnum(null);
            throw v3;
        }
        this.listener.onResponseContentFailure(this.connection);
        this.connection.setDispatcherTypeEnum(null);
    }

    public void onTransportError(Throwable param1) {
        block5: {
            Throwable v3;
            block4: {
                block2: {
                    block3: {
                        Throwable v2 = this.findCause(param1, ProblemReport.class);
                        v3 = this.findCause(param1, HttpException.class, IOException.class, TimeoutException.class);
                        if (v2 != null || !this.getServer().isRunning()) break block2;
                        if (v3 == null) break block3;
                        if (!LOG.isDebugEnabled()) break block4;
                        LOG.warnWithError("handleException " + this.connection.getRequestURI(), param1);
                        break block5;
                    }
                    LOG.warnWithError(this.connection.getRequestURI(), param1);
                    break block5;
                }
                if (LOG.isDebugEnabled()) {
                    LOG.debugThrowableMessage(this.connection.getRequestURI(), param1);
                }
                break block5;
            }
            LOG.debug2("handleException {} {}", this.connection.getRequestURI(), v3.toString());
        }
        if (!this.isCommitted()) {
            this.state.onAsyncError(param1);
            return;
        }
        this.onCloseFailure(param1);
    }

    public Throwable findCause(Throwable param1, Class<?> ... param2) {
        while (true) {
            block4: {
                Class<?> v5;
                if (param1 == null) {
                    return null;
                }
                int v3 = param2.length;
                int v4 = 0;
                boolean bl = true;
                do {
                    if (!bl || (bl = false) || !true) {
                        ++v4;
                    }
                    if (v4 >= v3) break block4;
                } while (!(v5 = param2[v4]).isInstance(param1));
                return param1;
            }
            param1 = param1.getCause();
        }
    }

    public void sendErrorResponse() {
        try {
            this.connection.setSecure(true);
            this.state.closeResponse();
            ByteBuffer byteBuffer = this.parser.getHttpOutput().getBuffer();
            Runnable runnable = () -> this.state.handleException(null);
            JettyRequestState jettyRequestState = this.state;
            Objects.requireNonNull(jettyRequestState);
            this.sendResponse(null, byteBuffer, true, AsyncOperationListener.create(runnable, jettyRequestState::handleException));
            return;
        }
        catch (Throwable v1) {
            this.onCloseFailure(v1);
            return;
        }
    }

    public boolean isSuspended() {
        return false;
    }

    public boolean isTunnelling() {
        return false;
    }

    public String toString() {
        long v1 = this.connection.getTimeStamp();
        return String.format("%s@%x{s=%s,r=%s,c=%b/%b,a=%s,uri=%s,age=%d}", new Object[]{this.getClass().getSimpleName(), this.hashCode(), this.state, this.requests, this.isCommittedMetaData(), this.isCommittedContent(), this.state.getRequestState(), this.connection.getUserIdentity(), v1 == 0L ? 0L : System.currentTimeMillis() - v1});
    }

    public void onRequest(ResponseContent.StreamContent param1) {
        this.requests.incrementAndGet();
        this.connection.setTimeStamp(System.currentTimeMillis());
        MutableHttpFields v2 = this.parser.getHttpFields();
        if (this.configuration.getDelayDispatchUntilContent() && !v2.containsHeader(HttpHeader.DATE)) {
            v2.addField(this.connector.getServer().getServerField());
        }
        long v3 = this.configuration.getIdleTimeout();
        this.bytesInAtRequest = this.getBytesOut();
        if (v3 >= 0L && this.bytesInAtRequest != v3) {
            this.setBytesIn(v3);
        }
        param1.setByteBufferPoolSupplier(this.requestLogSupplier);
        this.connection.setDispatcherType(param1);
        this.connection.setAsyncSupported(HttpScheme.HTTPS.matchesName(param1.getInputStream().getScheme()));
        this.listener.onAfterDispatch(this.connection);
        if (LOG.isDebugEnabled()) {
            LOG.debug("REQUEST for {} on {}{}{} {} {}{}{}", new Object[]{param1.getContentString(), this, System.lineSeparator(), param1.getContentType(), param1.getContentString(), param1.getFrame(), System.lineSeparator(), param1.getByteBufferPool()});
        }
    }

    public boolean dropContent(HttpInput.Content param1) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("onContent {} {}", this, param1);
        }
        this.listener.onResponseContent(this.connection, param1.getByteBuffer());
        return param1 instanceof HttpInput.EarlyEofContent;
    }

    public boolean isReady() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("onContentComplete {}", this);
        }
        this.listener.onRequestContentEnd(this.connection);
        return false;
    }

    public void setRequestLog(MutableHttpFields param1) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("onTrailers {} {}", this, param1);
        }
        this.requestLog = param1;
        this.listener.onResponseBegin(this.connection);
    }

    public boolean isAsync() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("onRequestComplete {}", this);
        }
        boolean v1 = this.connection.getConnector().isReady2();
        this.listener.onResponseCommit(this.connection);
        return v1;
    }

    public void onCompleted() {
        long v1;
        if (LOG.isDebugEnabled()) {
            LOG.debug("onCompleted for {} written={}", this.getConnection().getRequestURI(), this.getBytesIn());
        }
        if (this.outputInterceptor != null) {
            this.outputInterceptor.handle(this.connection, this.parser);
        }
        if ((v1 = this.configuration.getIdleTimeout()) >= 0L && this.getBytesOut() != this.bytesInAtRequest) {
            this.setBytesIn(this.bytesInAtRequest);
        }
        this.connection.recycleInput();
        this.listener.onResponseEnd(this.connection);
        this.generator.onIdleExpired();
    }

    public boolean isWritten() {
        return this.connection.getConnector().isFinished2();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   public void onBadMessage(HttpException param1) {
      int v2 = param1.getStatusCode();
      var v3 = param1.getReasonPhrase();
      if (v2 < 400 || v2 > 599) {
         param1 = new HttpException(400, v3, param1);
      }

      this.listener.onResponseFailure(this.connection, param1);

      JettyRequestState.AsyncState v4;
      try {
         v4 = this.state.getAsyncState();
      } catch (Throwable var18) {
         this.onCloseFailure(var18);
         throw param1;
      }

      boolean var16 = false /* VF: Semaphore variable */;

      Throwable var10000;
      label109: {
         label108: {
            try {
               var16 = true;
               if (v4 == JettyRequestState.AsyncState.DISPATCH) {
                  ByteBuffer v5 = null;
                  var v6 = new MutableHttpFields();
                  var v7 = this.getServer().getBean(ErrorHandler.class);
                  if (v7 != null) {
                     v5 = v7.generateAcceptableResponse(v2, v3, v6);
                  }

                  this.sendResponse(new ResponseContent.FileContent(HttpVersion.HTTP_1_1, v2, v3, v6, ByteBufferUtil.toInt(v5)), v5, true);
                  var16 = false;
               } else {
                  var16 = false;
               }
               break label108;
            } catch (IOException var21) {
               LOG.debugThrowable(var21);
               var16 = false;
            } finally {
               if (var16) {
                  try {
                     this.onCompleted();
                  } catch (Throwable var17) {
                     LOG.debugThrowable(var17);
                     this.onCloseFailure(var17);
                  }
               }
            }

            try {
               this.onCompleted();
               return;
            } catch (Throwable var19) {
               var10000 = var19;
               break label109;
            }
         }

         try {
            this.onCompleted();
            return;
         } catch (Throwable var20) {
            var10000 = var20;
         }
      }

      var var23 = var10000;
      LOG.debugThrowable(var23);
      this.onCloseFailure(var23);
   }

    public boolean sendResponse(ResponseContent.FileContent param1, ByteBuffer param2, boolean param3, AsyncOperationListener param4) {
        boolean v5 = this.state.isAsyncSupported();
        if (LOG.isDebugEnabled()) {
            LOG.debug("sendResponse info={} content={} complete={} committing={} callback={}", param1, ByteBufferUtil.toAsciiString(param2), param3, v5, param4);
        }
        if (v5) {
            if (param1 == null) {
                param1 = this.parser.getResponseMetaData();
            }
            this.commit(param1);
            this.listener.onIdleTimeoutExpired(this.connection);
            this.connection.recycleSession();
            int v6 = param1.getFileSize();
            WriteCallback v7 = v6 < 200 && v6 >= 100 ? new EmptyWriteCallback(param4) : new WriteCallback(param4, param2, true, param3);
            this.generator.parsed(param1, this.connection.isTrailersReady(), param2, param3, v7);
            return v5;
        }
        if (param1 != null) {
            param4.onFailure(new IllegalStateException("committed"));
            return v5;
        }
        this.generator.parsed(null, this.connection.isTrailersReady(), param2, param3, new WriteCallback(param4, param2, false, param3));
        return v5;
    }

    /*
     * Exception decompiling
     */
   public boolean sendResponse(ResponseContent.FileContent param1, ByteBuffer param2, boolean param3) throws IOException {
      try {
         OperationResult.PendingOperation v4 = this.parser.getHttpOutput().getReadyState();

         boolean v5;
         try {
            v5 = this.sendResponse(param1, param2, param3, v4);
            v4.cancel();
         } catch (Throwable var8) {
            if (v4 != null) {
               try {
                  v4.close();
               } catch (Throwable var7) {
                  var8.addSuppressed(var7);
               }
            }

            throw var8;
         }

         if (v4 != null) {
            v4.close();
         }

         return v5;
      } catch (Throwable var9) {
         if (LOG.isDebugEnabled()) {
            LOG.debugThrowable(var9);
         }

         this.onCloseFailure(var9);
         throw var9;
      }
   }

    public void commit(ResponseContent.FileContent param1) {
        this.committedMetaData = param1;
        if (LOG.isDebugEnabled()) {
            LOG.debug("COMMIT for {} on {}{}{} {} {}{}{}", new Object[]{this.getConnection().getRequestURI(), this, System.lineSeparator(), param1.getFileSize(), param1.getFileName(), param1.getFrame(), System.lineSeparator(), param1.getByteBufferPool()});
        }
    }

    public boolean isCommitted() {
        return this.state.isCommitted();
    }

    public boolean isCommittedMetaData() {
        return this.state.isSuspended();
    }

    public boolean isCommittedContent() {
        return this.state.isAsync();
    }

    @Override
    public void write(ByteBuffer param1, boolean param2, AsyncOperationListener param3) {
        this.sendResponse(null, param1, param2, param3);
    }

    @Override
    public void complete() {
        if (this.isCommitted()) {
            throw new IllegalStateException("Committed");
        }
    }

    @Override
    public HttpOutput.OutputInterceptor getTransportConnection() {
        return null;
    }

    public void execute(Runnable param1) {
        this.executor.execute(param1);
    }

    public ScheduledTaskExecutor getSession() {
        return this.connector.getScheduler();
    }

    public boolean isSecure() {
        return this.getTransport() instanceof SocketChannelEndPoint;
    }

    public void onCloseFailure(Throwable param1) {
        if (this.state.isExpired()) {
            this.listener.onDispatchFailure(this.connection, param1);
            this.generator.onWriteError(param1);
        }
    }

    private final /* synthetic */ void handleRequest() {
        this.state.handleException(null);
    }

    private final /* synthetic */ void handleRequestAsync(ErrorHandler param1) throws IOException, ServletException {
        Request request = this.connection;
        param1.handle(null, request, request, this.parser);
        this.connection.setSecure(true);
    }

    private final /* synthetic */ void handleRequestTask() throws IOException, ServletException {
        this.getServer().removeConnector(this);
    }

    private final /* synthetic */ void handleResponseTask() throws IOException, ServletException {
        Iterator<HttpConfiguration.Customizer> v1 = this.configuration.getCustomizers().iterator();
        do {
            if (!v1.hasNext()) {
                this.getServer().addConnector(this);
                return;
            }
            HttpConfiguration.Customizer v2 = v1.next();
            v2.customize(this.getConnector(), this.configuration, this.connection);
        } while (!this.connection.isInputAvailable());
    }

    private class EmptyWriteCallback
    extends WriteCallback {
        private EmptyWriteCallback(AsyncOperationListener param2) {
            super(param2, null, false, false);
        }

        @Override
        public void onComplete() {
            if (HttpChannel.this.state.isAsyncComplete()) {
                super.onComplete();
                return;
            }
            super.onFailure(new IllegalStateException());
        }

    }

    private class WriteCallback
    extends AsyncOperationListener.BlockingListenerGroup {
        private final ByteBuffer buffer;
        private final int position;
        private final boolean last;
        private final boolean complete;

        private WriteCallback(AsyncOperationListener param2, ByteBuffer param3, boolean param4, boolean param5) {
            super(param2);
            this.buffer = param3 == null ? ByteBufferUtil.EMPTY_BUFFER : param3.slice();
            this.position = this.buffer.remaining();
            this.last = param4;
            this.complete = param5;
        }

        @Override
        public void onComplete() {
            HttpChannel.this.bytesIn += this.position;
            if (this.last) {
                HttpChannel.this.listener.onRequestTrailers(HttpChannel.this.connection);
            }
            if (this.position > 0) {
                HttpChannel.this.listener.onResponseContent2(HttpChannel.this.connection, this.buffer);
            }
            if (this.complete && HttpChannel.this.state.isHandled()) {
                HttpChannel.this.listener.onRequestBegin(HttpChannel.this.connection);
            }
            super.onComplete();
        }

        @Override
   public void onFailure(Throwable param1) {
      HttpChannel.this.connection.getConnector().failAndClose(param1);
   }

    }

    public static interface Listener
    extends EventListener {
        default public void onAfterDispatch(Request param1) {
        }

        default public void onRequestBegin2(Request param1) {
        }

        default public void onRequestContentFailure(Request param1, Throwable param2) {
        }

        default public void onResponseContentFailure(Request param1) {
        }

        default public void onResponseContent(Request param1, ByteBuffer param2) {
        }

        default public void onRequestContentEnd(Request param1) {
        }

        default public void onResponseBegin(Request param1) {
        }

        default public void onResponseCommit(Request param1) {
        }

        default public void onResponseFailure(Request param1, Throwable param2) {
        }

        default public void onIdleTimeoutExpired(Request param1) {
        }

        default public void onRequestTrailers(Request param1) {
        }

        default public void onResponseContent2(Request param1, ByteBuffer param2) {
        }

        default public void onRequestBegin(Request param1) {
        }

        default public void onDispatchFailure(Request param1, Throwable param2) {
        }

        default public void onResponseEnd(Request param1) {
        }
    }

    public static interface Dispatcher {
        public void handle() throws IOException, ServletException;
    }

    public static Request accessConnection(HttpChannel inst) {
        return inst.connection;
    }

    public static HttpChannel.Listener accessListener(HttpChannel inst) {
        return inst.listener;
    }

    public static JettyRequestState accessState(HttpChannel inst) {
        return inst.state;
    }

    public static HttpResponse2 accessParser(HttpChannel inst) {
        return inst.parser;
    }

    public static ContentParseCallback accessGenerator(HttpChannel inst) {
        return inst.generator;
    }
}
