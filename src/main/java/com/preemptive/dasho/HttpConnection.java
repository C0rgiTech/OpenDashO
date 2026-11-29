package com.preemptive.dasho;

import com.preemptive.dasho.CommitCommand;
import com.preemptive.dasho.ConnectionFactory;
import com.preemptive.dasho.Connector;
import com.preemptive.dasho.ContentParseCallback;
import com.preemptive.dasho.HttpChannel;
import com.preemptive.dasho.HttpCompliance;
import com.preemptive.dasho.HttpComplianceOption;
import com.preemptive.dasho.HttpConfiguration;
import com.preemptive.dasho.HttpConnection2;
import com.preemptive.dasho.HttpException;
import com.preemptive.dasho.HttpFieldHeader;
import com.preemptive.dasho.HttpHeaderValue;
import com.preemptive.dasho.HttpInput;
import com.preemptive.dasho.HttpMessageGenerator;
import com.preemptive.dasho.HttpMethodName;
import com.preemptive.dasho.HttpParser;
import com.preemptive.dasho.HttpUri;
import com.preemptive.dasho.HttpVersion;
import com.preemptive.dasho.JettyRequestState;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.MutableHttpFields;
import com.preemptive.dasho.NetworkConnection;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.ResponseContent;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import org.eclipse.jetty.http.HttpHeader;

public class HttpConnection
extends HttpChannel
implements HttpParser.RequestHandler,
HttpParser.ResponseHandler {
    private static final Logger LOG = ResourceLoader.getLogger(HttpConnection.class);
    private static final HttpFieldHeader H2C_UPGRADE = new HttpFieldHeader(HttpHeader.UPGRADE, "h2c");
    private final MutableHttpFields generator = new MutableHttpFields();
    private final ResponseContent.StreamContent parser = new ResponseContent.StreamContent(this.generator);
    private final HttpConnection2 bufferPool;
    private HttpFieldHeader requestMethod;
    private HttpFieldHeader upgradeHeader = null;
    private boolean expect100Continue;
    private boolean suspended = false;
    private boolean upgraded = false;
    private boolean aborted = false;
    private List<String> extensions;
    private MutableHttpFields transport;

    public HttpConnection(HttpConnection2 param1, Connector param2, HttpConfiguration param3, NetworkConnection param4, ContentParseCallback param5) {
        super(param2, param3, param4, param5);
        this.bufferPool = param1;
        this.parser.setInputStream(new HttpUri());
    }

    @Override
    public HttpInput newConnection(JettyRequestState param1) {
        return new CommitCommand(param1);
    }

    @Override
    public void onClose() {
        super.onClose();
        this.suspended = false;
        this.upgraded = false;
        this.aborted = false;
        this.parser.reset();
        this.requestMethod = null;
        this.generator.clear();
        this.upgradeHeader = null;
        this.transport = null;
    }

    @Override
    public boolean isSuspended() {
        return this.upgraded;
    }

    @Override
    public boolean isTunnelling() {
        return this.aborted;
    }

    @Override
    public boolean startRequest(String param1, String param2, HttpVersion param3) {
        this.parser.setContentType(param1);
        this.parser.getInputStream().setSchemeAndAuthority(param1, param2);
        this.parser.setFrame(param3);
        this.suspended = false;
        this.upgraded = false;
        this.aborted = false;
        return false;
    }

    /*
     * Exception decompiling
     */
    @Override
    public void setRequestMethod(HttpFieldHeader param1) {
        try {
            HttpHeader v1 = param1.getHeader();
            if (v1 == HttpHeader.CONNECTION) {
                String[] v3 = param1.getValues();
                if (v3 != null) {
                    for (int v4 = 0; v4 < v3.length; ++v4) {
                        String v5 = v3[v4] == null ? null : v3[v4].trim();
                        if (v5 == null || v5.isEmpty()) {
                            this.suspended = true;
                            continue;
                        }
                        if (v5.equalsIgnoreCase("upgrade")) {
                            this.upgraded = true;
                            continue;
                        }
                        if (v5.equalsIgnoreCase("close")) {
                            this.aborted = true;
                            continue;
                        }
                        this.suspended = true;
                    }
                }
            } else if (v1 == HttpHeader.UPGRADE) {
                if (H2C_UPGRADE.equals(param1)) {
                    this.upgraded = true;
                } else {
                    this.upgradeHeader = param1;
                }
            } else if (v1 == HttpHeader.EXPECT) {
                this.expect100Continue = param1.hasValue("100-continue");
            }
            this.generator.addField(param1);
        }
        catch (Throwable v6) {
            return;
        }
    }

    @Override
    public void setUpgradeHeader(HttpFieldHeader param1) {
        if (this.transport == null) {
            this.transport = new MutableHttpFields();
        }
        this.transport.addDateField(param1);
    }

    @Override
    public void setInputBufferSize(int param1) throws IOException {
        if (this.isSuspended()) {
            this.upgraded = false;
            if (param1 == 0) {
                if (this.getParser().isCommitted()) {
                    throw new IOException("Committed before 100 Continues");
                }
                boolean v2 = this.sendResponse(HttpMessageGenerator.HTTP_1_1, null, false);
                if (!v2) {
                    throw new IOException("Concurrent commit while trying to send 100-Continue");
                }
            }
        }
    }

    @Override
    public void startResponse() {
        this.bufferPool.getResponseGenerator().setComplete(false);
        if (this.parser.getContentType() == null) {
            this.bufferPool.close();
        } else if (this.isWritten() || this.expect100Continue) {
            this.expect100Continue = false;
            this.handle();
        }
    }

    @Override
    public boolean onFillable(ByteBuffer param1) {
        HttpInput.Content v2 = this.bufferPool.parseNext(param1);
        boolean v3 = v2 instanceof HttpInput.ErrorContent || this.expect100Continue;
        this.expect100Continue = false;
        return v3;
    }

    @Override
    public void onIdleTimeout() {
        this.bufferPool.onFlushed();
    }

    @Override
    public void onIdleExpired() {
        this.bufferPool.onCompleted();
    }

    @Override
    public void onFailure(Throwable param1) {
        this.bufferPool.onError(param1);
    }

    @Override
    public void onRequestCommitted(HttpException param1) {
        this.bufferPool.getResponseGenerator().setComplete(false);
        try {
            this.parser.reset();
            this.getConnection().getConnector().isFinished2();
        }
        catch (Exception v2) {
            LOG.fatal(v2);
        }
        this.onBadMessage(param1);
    }

    @Override
   public boolean isExpect100Continue() {
      if (this.extensions != null && !this.extensions.isEmpty()) {
         this.getConnection().setAttribute("org.eclipse.jetty.http.compliance.violations", this.extensions);
         this.extensions = null;
      }

      boolean v1;
      switch (this.parser.getFrame()) {
         case HTTP_0_9:
            v1 = false;
            break;
         case HTTP_1_0:
            if (this.getHttpConfiguration().getSendServerVersion()) {
               if (this.requestMethod != null) {
                  if (this.requestMethod.containsValue(HttpHeaderValue.KEEP_ALIVE.asString())) {
                     v1 = true;
                  } else {
                     v1 = this.generator.contains(HttpHeader.CONNECTION, HttpHeaderValue.KEEP_ALIVE.asString());
                  }
               } else {
                  v1 = false;
               }
            } else {
               v1 = false;
            }

            if (!v1) {
               v1 = HttpMethodName.PATCH.matchesIgnoreCase(this.parser.getContentType());
            }

            if (v1) {
               this.getParser().getHttpFields().addQuoted(HttpHeader.CONNECTION, HttpHeaderValue.KEEP_ALIVE);
            }
            break;
         case HTTP_1_1:
            if (this.suspended) {
               this.onRequestCommitted(new HttpException(417));
               return false;
            }

            if (this.getHttpConfiguration().getSendServerVersion()) {
               if (this.requestMethod != null) {
                  if (this.requestMethod.containsValue(HttpHeaderValue.CLOSE.asString())) {
                     v1 = false;
                  } else {
                     v1 = !this.generator.contains(HttpHeader.CONNECTION, HttpHeaderValue.CLOSE.asString());
                  }
               } else {
                  v1 = true;
               }
            } else {
               v1 = false;
            }

            if (!v1) {
               v1 = HttpMethodName.PATCH.matchesIgnoreCase(this.parser.getContentType());
            }

            if (!v1) {
               this.getParser().getHttpFields().addQuoted(HttpHeader.CONNECTION, HttpHeaderValue.CLOSE);
            }

            if (this.upgradeHeader != null && this.isPersistent()) {
               return true;
            }
            break;
         case HTTP_2_0:
            this.upgradeHeader = H2C_UPGRADE;
            if (HttpMethodName.UNSUBSCRIBE.matchesIgnoreCase(this.parser.getContentType())
               && "*".equals(this.parser.getInputStream().toString())
               && this.generator.size() == 0
               && this.isPersistent()) {
               return true;
            }

            this.onRequestCommitted(new HttpException(426));
            this.bufferPool.getTransport().onClose();
            return false;
         default:
            throw new IllegalStateException("unsupported version " + this.parser.getFrame());
      }

      if (!v1) {
         this.bufferPool.getResponseGenerator().setComplete(false);
      }

      this.parser.reset();
      this.expect100Continue = this.getHttpConfiguration().getPersistentConnectionsEnabled()
         && (this.bufferPool.getTransport().getHeaderLength() > 0L || this.bufferPool.getTransport().isChunked())
         && !this.isSuspended()
         && !this.isCommitted()
         && this.bufferPool.isRequestComplete();
      return !this.expect100Continue;
   }

    public final boolean onFail(Throwable param1) {
        if (this.expect100Continue) {
            this.expect100Continue = false;
            this.getConnection().getConnector().fail(param1);
            this.execute(this);
            return false;
        }
        return true;
    }

    private final boolean isPersistent() throws HttpException {
        Object upgradeResult;
        boolean v1;
        if (LOG.isDebugEnabled()) {
            LOG.debug("upgrade {} {}", this, this.upgradeHeader);
        }
        if (!(v1 = this.upgradeHeader == H2C_UPGRADE)) {
            if (this.requestMethod == null) throw new HttpException(400);
            if (!this.requestMethod.containsValue("upgrade")) {
                throw new HttpException(400);
            }
        }
        ConnectionFactory.Upgrading v2 = null;
        for (Object v42 : this.getConnector().getConnectionFactories()) {
            if (!(v42 instanceof ConnectionFactory.Upgrading) || !((ConnectionFactory.Upgrading)v42).getAcceptors().contains(this.upgradeHeader.getName())) continue;
            v2 = (ConnectionFactory.Upgrading)v42;
            break;
        }
        if (v2 == null) {
            if (!LOG.isDebugEnabled()) return false;
            LOG.debug("No factory for {} in {}", this.upgradeHeader, this.getConnector());
            return false;
        }
        MutableHttpFields v3 = new MutableHttpFields();
        upgradeResult = v2.upgradeConnection(this.getConnector(), this.getTransport(), this.parser, v3);
        if (upgradeResult == null) {
            if (!LOG.isDebugEnabled()) return false;
            LOG.debug("Upgrade ignored for {} by {}", this.upgradeHeader, v2);
            return false;
        }
        try {
            if (!v1) {
                this.sendResponse(new ResponseContent.FileContent(HttpVersion.HTTP_1_1, 101, v3, 0L), null, true);
            }
        }
        catch (IOException v5) {
            throw new HttpException(500, null, v5);
        }
        if (LOG.isDebugEnabled()) {
            LOG.debug("Upgrade from {} to {}", this.getTransport().getEndPoint(), upgradeResult);
        }
        this.getConnection().setAttribute("org.eclipse.jetty.server.HttpConnection.UPGRADE", upgradeResult);
        this.getParser().setStatus(101);
        this.getGenerator().onIdleExpired();
        return true;
    }

    @Override
    public void onTransportError(Throwable param1) {
        this.bufferPool.getResponseGenerator().setComplete(false);
        super.onTransportError(param1);
    }

    @Override
    public void onCloseFailure(Throwable param1) {
        super.onCloseFailure(param1);
        this.bufferPool.getResponseGenerator().setComplete(false);
    }

    @Override
    public boolean isFillInterested() {
        boolean v1 = this.isReady() || this.expect100Continue;
        this.expect100Continue = false;
        return v1;
    }

    @Override
    public boolean messageComplete() {
        if (this.transport != null) {
            this.transport.clear();
        }
        return this.isAsync();
    }

    @Override
    public int getInputBufferSize() {
        return this.getHttpConfiguration().getHeaderCacheSize();
    }

    @Override
    public void sendProtocolViolation(HttpCompliance param1, HttpComplianceOption param2, String param3) {
        if (!this.bufferPool.isOpen()) return;
        if (this.extensions == null) {
            this.extensions = new ArrayList<String>();
        }
        String v4 = String.format("%s (see %s) in mode %s for %s in %s", new Object[]{param2.getDescription(), param2.getSpecUrl(), param1, param3, this.getGenerator()});
        this.extensions.add(v4);
        if (!LOG.isDebugEnabled()) return;
        LOG.debug(v4, new Object[0]);
    }
}

