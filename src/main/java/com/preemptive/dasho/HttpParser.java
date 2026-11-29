package com.preemptive.dasho;

import com.preemptive.dasho.ByteBufferUtil;
import com.preemptive.dasho.CharArrayTrieMap;
import com.preemptive.dasho.DexConstantPool;
import com.preemptive.dasho.HeaderMap;
import com.preemptive.dasho.HostPortHttpField;
import com.preemptive.dasho.HttpCompliance;
import com.preemptive.dasho.HttpComplianceOption;
import com.preemptive.dasho.HttpException;
import com.preemptive.dasho.HttpFieldHeader;
import com.preemptive.dasho.HttpHeaderValue;
import com.preemptive.dasho.HttpMethodName;
import com.preemptive.dasho.HttpVersion;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.StringBuilderWriter;
import com.preemptive.dasho.StringList;
import com.preemptive.dasho.TokenTable;
import com.preemptive.dasho.ZipExtraField;
import java.nio.ByteBuffer;
import java.util.EnumSet;
import java.util.Locale;
import org.eclipse.jetty.http.HttpHeader;

public class HttpParser {
    public static final Logger LOG;
    public static final HeaderMap<HttpFieldHeader> EMPTY_FIELDS;
    private static final HeaderMap<HttpFieldHeader> NO_FIELDS;
    private static final EnumSet<State4> CONTENT_STATES;
    private static final EnumSet<State4> HEADER_STATES;
    private static final EnumSet<State4> CHUNK_STATES;
    private final boolean debugEnabled = LOG.isDebugEnabled();
    private final Action handler;
    private final RequestHandler requestHandler;
    private final ContentHandler contentHandler;
    private final ResponseHandler responseHandler;
    private final int maxHeaderBytes;
    private final HttpCompliance complianceValue;
    private final EnumSet<HttpComplianceOption> violations;
    private final StringBuilderWriter headerBuffer = new StringBuilderWriter(256);
    private HttpFieldHeader field;
    private HttpHeader header;
    private String headerString;
    private String valueString;
    private int state;
    private int fieldState;
    private boolean complete;
    private boolean idle;
    private volatile State4 stateValue = State4.START;
    private volatile FieldState fieldStateValue = FieldState.FIELD;
    private volatile boolean response;
    private HttpMethodName metaData;
    private String uri;
    private HttpVersion badMessage;
    private TokenTable.ContentState contentState;
    private boolean eof;
    private boolean started;
    private long contentLength = -1L;
    private long contentRead;
    private int headerLength;
    private int chunkLength;
    private boolean trailers;
    private boolean expect100Continue;
    private ByteBuffer contentBuffer;
    private HeaderMap<HttpFieldHeader> trailerFields;
    private int stateChangeCount;
    private final StringBuilder stringBuilder = new StringBuilder();

    private static HttpCompliance getDefaultCompliance() {
        return HttpCompliance.RFC7230;
    }

    public HttpParser(RequestHandler param1, int param2, HttpCompliance param3) {
        this(param1, null, param2, param3 == null ? HttpParser.getDefaultCompliance() : param3);
    }

    private HttpParser(RequestHandler param1, ContentHandler param2, int param3, HttpCompliance param4) {
        this.handler = param1 != null ? param1 : param2;
        this.requestHandler = param1;
        this.contentHandler = param2;
        this.maxHeaderBytes = param3;
        this.complianceValue = param4;
        this.violations = param4.getAllowed();
        this.responseHandler = (ResponseHandler)(this.handler instanceof ResponseHandler ? this.handler : null);
    }

    public HttpCompliance getCompliance() {
        return this.complianceValue;
    }

    public boolean isComplianceEnabled(HttpComplianceOption param1) {
        return this.onViolation(param1, null);
    }

    public boolean onViolation(HttpComplianceOption param1, String param2) {
        if (this.violations.contains((Object)param1)) {
            return true;
        }
        if (param2 == null) {
            param2 = param1.description;
        }
        if (this.responseHandler != null) {
            this.responseHandler.sendProtocolViolation(this.complianceValue, param1, param2);
        }
        return false;
    }

    public void addViolation(HttpComplianceOption param1, String param2) {
        if (this.responseHandler != null) {
            this.responseHandler.sendProtocolViolation(this.complianceValue, param1, param2);
        }
    }

    public String combineMessages(String param1, String param2) {
        if (this.violations.contains((Object)HttpComplianceOption.FIELD_NAME_CASE_INSENSITIVE)) {
            return param2;
        }
        if (!param1.equals(param2)) {
            this.addViolation(HttpComplianceOption.FIELD_NAME_CASE_INSENSITIVE, param1);
        }
        return param1;
    }

    public long getHeaderLength() {
        return this.contentLength;
    }

    public long getContentLength() {
        return this.contentRead;
    }

    public void setHeaderLength(int param1) {
        this.state = param1;
    }

    public boolean isComplete() {
        return this.stateValue.ordinal() >= State4.CONTENT.ordinal() && this.stateValue.ordinal() < State4.END.ordinal();
    }

    public boolean isChunked() {
        if (this.contentState != TokenTable.ContentState.CHUNKED_CONTENT) return false;
        return true;
    }

    public boolean isIdle() {
        return this.isState(State4.START);
    }

    public boolean isHeaderComplete() {
        return this.isState(State4.CLOSED);
    }

    public boolean isResponse() {
        return CHUNK_STATES.contains((Object)this.stateValue);
    }

    public boolean isState(State4 param1) {
        return this.stateValue == param1;
    }

   private final TokenTable.TokenInfo nextToken(ByteBuffer param1) {
      int v2 = param1.get();
      var v3 = TokenTable.TOKENS[255 & v2];
      switch (v3.getType()) {
         case CNTL:
            throw new HttpParser.ParserMetaData(this.stateValue, v3, param1);
         case bField2:
            this.expect100Continue = false;
            break;
         case bField:
            if (this.expect100Continue) {
               throw new HttpException("Bad EOL");
            }

            this.expect100Continue = true;
            if (!param1.hasRemaining()) {
               return null;
            }

            if (this.maxHeaderBytes > 0 && (this.stateValue == HttpParser.State4.HEADER || this.stateValue == HttpParser.State4.TRAILER)) {
               this.fieldState++;
            }

            return this.nextToken(param1);
         case ALPHA:
         case DIGIT:
         case TCHAR:
         case VCHAR:
         case HTAB:
         case SPACE:
         case OTEXT:
         case COLON:
            if (this.expect100Continue) {
               throw new HttpException("Bad EOL");
            }
      }

      return v3;
   }

   private final boolean parseNext(ByteBuffer param1) {
      if (this.requestHandler != null) {
         this.metaData = HttpMethodName.parse(param1);
         if (this.metaData != null) {
            this.uri = this.metaData.getHttpName();
            param1.position(param1.position() + this.uri.length() + 1);
            this.setState(HttpParser.State4.SPACE1);
            return false;
         }
      } else if (this.contentHandler != null) {
         this.badMessage = HttpVersion.parseBuffer(param1);
         if (this.badMessage != null) {
            param1.position(param1.position() + this.badMessage.asString().length() + 1);
            this.setState(HttpParser.State4.SPACE1);
            return false;
         }
      }

      while (this.stateValue == HttpParser.State4.START && param1.hasRemaining()) {
         var v2 = this.nextToken(param1);
         if (v2 == null) {
            break;
         }

         switch (v2.getType()) {
            case ALPHA:
            case DIGIT:
            case TCHAR:
            case VCHAR:
               this.stringBuilder.setLength(0);
               this.stringBuilder.append(v2.getChar());
               this.setState(this.requestHandler != null ? HttpParser.State4.METHOD : HttpParser.State4.RESPONSE_VERSION);
               return false;
            case HTAB:
            case SPACE:
            case OTEXT:
               throw new HttpParser.ParserMetaData(this.stateValue, v2, param1);
            default:
               if (this.maxHeaderBytes > 0 && ++this.fieldState > this.maxHeaderBytes) {
                  LOG.debug2("padding is too large >" + this.maxHeaderBytes);
                  throw new HttpException(400);
               }
         }
      }

      return false;
   }

    private final void setUri(String param1) {
        this.stringBuilder.setLength(0);
        this.stringBuilder.append(param1);
        this.stateChangeCount = param1.length();
    }

    private final String getUri() {
        this.stringBuilder.setLength(this.stateChangeCount);
        String v1 = this.stringBuilder.toString();
        this.stringBuilder.setLength(0);
        this.stateChangeCount = -1;
        return v1;
    }

    private final boolean isMoreContent() {
        boolean v1 = this.handler.isExpect100Continue();
        this.idle = true;
        if (v1) {
            return true;
        }
        this.setState(State4.CONTENT_END);
        return this.isUpgrade();
    }

    private final boolean isUpgrade() {
        boolean v1 = this.handler.isFillInterested();
        if (v1) {
            return true;
        }
        this.setState(State4.END);
        return this.handler.messageComplete();
    }

    /*
     * Exception decompiling
     */
    private final boolean parseRequestLine(ByteBuffer param1) {
        while (param1.hasRemaining()) {
            TokenTable.TokenInfo v1 = this.nextToken(param1);
            if (v1 == null) {
                return false;
            }
            switch (this.stateValue) {
                case START: {
                    if (v1.getType() == TokenTable.TokenType.SPACE || v1.getType() == TokenTable.TokenType.HTAB) {
                        continue;
                    }
                    this.stringBuilder.setLength(0);
                    this.stringBuilder.append(v1.getChar());
                    this.setState(State4.METHOD);
                    continue;
                }
                case METHOD: {
                    if (v1.getType() == TokenTable.TokenType.bField) {
                        throw new HttpException(400, "No URI");
                    }
                    if (v1.getType() != TokenTable.TokenType.SPACE) {
                        this.stringBuilder.append(v1.getChar());
                        continue;
                    }
                    this.uri = this.stringBuilder.toString();
                    this.setState(State4.SPACE1);
                    continue;
                }
                case SPACE1: {
                    if (v1.getType() == TokenTable.TokenType.SPACE || v1.getType() == TokenTable.TokenType.HTAB) {
                        continue;
                    }
                    this.stringBuilder.setLength(0);
                    this.stringBuilder.append(v1.getChar());
                    this.setState(State4.URI);
                    continue;
                }
                case URI: {
                    if (v1.getType() != TokenTable.TokenType.SPACE) {
                        this.stringBuilder.append(v1.getChar());
                        if (this.maxHeaderBytes > 0 && this.stringBuilder.length() > this.maxHeaderBytes) {
                            LOG.debug("URI is too large >" + this.maxHeaderBytes);
                            throw new HttpException(414);
                        }
                        continue;
                    }
                    this.headerString = this.stringBuilder.toString();
                    this.setState(State4.SPACE2);
                    continue;
                }
                case SPACE2: {
                    if (v1.getType() == TokenTable.TokenType.SPACE || v1.getType() == TokenTable.TokenType.HTAB) {
                        continue;
                    }
                    this.stringBuilder.setLength(0);
                    this.stringBuilder.append(v1.getChar());
                    this.setState(State4.REQUEST_VERSION);
                    continue;
                }
                case REQUEST_VERSION: {
                    if (v1.getType() != TokenTable.TokenType.bField) {
                        this.stringBuilder.append(v1.getChar());
                        continue;
                    }
                    if (this.stringBuilder.length() == 0) {
                        continue;
                    }
                    String v2 = this.stringBuilder.toString();
                    byte[] v3 = v2.getBytes(java.nio.charset.StandardCharsets.ISO_8859_1);
                    this.badMessage = HttpVersion.parse(v3, 0, v3.length);
                    this.onStart();
                    this.stringBuilder.setLength(0);
                    this.setState(State4.HEADER);
                    return this.requestHandler != null && this.requestHandler.startRequest(this.uri, this.headerString, this.badMessage);
                }
                default: {
                    return false;
                }
            }
        }
        return false;
    }

    private final void onStart() {
        if (this.badMessage == null) {
            throw new HttpException(505, "Unknown Version");
        }
        if (this.badMessage.getVersionCode() >= 10 && this.badMessage.getVersionCode() <= 20) {
            return;
        }
        throw new HttpException(505, "Unsupported Version");
    }

   private final void onEnd() {
      if (this.headerString != null || this.valueString != null) {
         if (this.header != null) {
            boolean v1 = false;
            switch (this.header) {
               case CONTENT_LENGTH:
                  if (this.started && this.isComplianceEnabled(HttpComplianceOption.TRANSFER_ENCODING_AND_CONTENT_LENGTH)) {
                     throw new HttpException(400, "Transfer-Encoding and Content-Length");
                  }

                  if (this.eof) {
                     if (this.isComplianceEnabled(HttpComplianceOption.MULTIPLE_CONTENT_LENGTHS)) {
                        throw new HttpException(400, HttpComplianceOption.MULTIPLE_CONTENT_LENGTHS.description);
                     }

                     if (this.getContentLengthOf(this.valueString) != this.contentLength) {
                        throw new HttpException(400, HttpComplianceOption.MULTIPLE_CONTENT_LENGTHS.description);
                     }
                  }

                  this.eof = true;
                  if (this.contentState != TokenTable.ContentState.CHUNKED_CONTENT) {
                     this.contentLength = this.getContentLengthOf(this.valueString);
                     if (this.contentLength <= 0L) {
                        this.contentState = TokenTable.ContentState.NO_CONTENT;
                     } else {
                        this.contentState = TokenTable.ContentState.CONTENT_LENGTH;
                     }
                  }
                  break;
               case TRANSFER_ENCODING:
                  this.started = true;
                  if (this.eof && this.isComplianceEnabled(HttpComplianceOption.TRANSFER_ENCODING_AND_CONTENT_LENGTH)) {
                     throw new HttpException(400, "Transfer-Encoding and Content-Length");
                  }

                  if (this.contentState == TokenTable.ContentState.CHUNKED_CONTENT) {
                     throw new HttpException(400, "Bad Transfer-Encoding, chunked not last");
                  }

                  if (HttpHeaderValue.CHUNKED.checkBoolean(this.valueString)) {
                     this.contentState = TokenTable.ContentState.CHUNKED_CONTENT;
                     this.contentLength = -1L;
                  } else {
                     var v2 = new StringList(this.valueString).getSortedValues();
                     int v3 = -1;
                     int v4 = v2.size();

                     for (int v5 = 0; v5 < v4; v5++) {
                        if (HttpHeaderValue.CHUNKED.checkBoolean((String)v2.get(v5))) {
                           if (v3 != -1) {
                              throw new HttpException(400, "Bad Transfer-Encoding, multiple chunked tokens");
                           }

                           v3 = v5;
                           this.contentState = TokenTable.ContentState.CHUNKED_CONTENT;
                           this.contentLength = -1L;
                        } else if (this.contentState == TokenTable.ContentState.CHUNKED_CONTENT) {
                           throw new HttpException(400, "Bad Transfer-Encoding, chunked not last");
                        }
                     }
                  }
                  break;
               case HOST:
                  this.complete = true;
                  if (!(this.field instanceof HostPortHttpField) && this.valueString != null && !this.valueString.isEmpty()) {
                     this.field = new HostPortHttpField(
                        this.header,
                        this.violations.contains(HttpComplianceOption.FIELD_NAME_CASE_INSENSITIVE) ? this.header.getHeaderName() : this.headerString,
                        this.valueString
                     );
                     v1 = true;
                  }
                  break;
               case CONNECTION:
                  if (this.field == null) {
                     this.field = new HttpFieldHeader(this.header, this.combineMessages(this.headerString, this.header.getHeaderName()), this.valueString);
                  }

                  if (this.handler.getInputBufferSize() > 0 && this.field.containsValue(HttpHeaderValue.CLOSE.asString())) {
                     this.trailerFields = NO_FIELDS;
                  }
                  break;
               case AUTHORIZATION:
               case ACCEPT:
               case ACCEPT_CHARSET:
               case ACCEPT_ENCODING:
               case ACCEPT_LANGUAGE:
               case COOKIE:
               case CACHE_CONTROL:
               case USER_AGENT:
                  v1 = this.field == null;
            }

            if (v1 && this.header != null && this.valueString != null) {
               if (this.trailerFields == null) {
                  this.trailerFields = (HeaderMap<HttpFieldHeader>)(this.handler.getInputBufferSize() > 0
                        && this.badMessage != null
                        && this.badMessage == HttpVersion.HTTP_1_1
                     ? new DexConstantPool<>(this.handler.getInputBufferSize())
                     : NO_FIELDS);
               }

               if (!this.trailerFields.isEmpty()) {
                  if (this.field == null) {
                     this.field = new HttpFieldHeader(this.header, this.combineMessages(this.headerString, this.header.getHeaderName()), this.valueString);
                  }

                  this.trailerFields.contains(this.field);
               }
            }
         }

         this.handler.setRequestMethod(this.field != null ? this.field : new HttpFieldHeader(this.header, this.headerString, this.valueString));
      }

      this.headerString = this.valueString = null;
      this.header = null;
      this.field = null;
   }

    private final void onHeaderComplete() {
        if (this.headerString != null || this.valueString != null) {
            this.handler.setUpgradeHeader(this.field != null ? this.field : new HttpFieldHeader(this.header, this.headerString, this.valueString));
        }
        this.valueString = null;
        this.headerString = null;
        this.header = null;
        this.field = null;
    }

    private final long getContentLengthOf(String param1) {
        long l;
        try {
            l = Long.parseLong(param1);
        }
        catch (NumberFormatException v2) {
            LOG.fatal(v2);
            throw new HttpException(400, "Invalid Content-Length Value", v2);
        }
        return l;
    }

    /*
     * Exception decompiling
     */
    public boolean parseResponseLine(ByteBuffer param1) {
        while (param1.hasRemaining()) {
            TokenTable.TokenInfo v1 = this.nextToken(param1);
            if (v1 == null) {
                return false;
            }
            switch (this.stateValue) {
                case START: {
                    if (v1.getType() == TokenTable.TokenType.SPACE || v1.getType() == TokenTable.TokenType.HTAB) {
                        continue;
                    }
                    this.stringBuilder.setLength(0);
                    this.stringBuilder.append(v1.getChar());
                    this.setState(State4.RESPONSE_VERSION);
                    continue;
                }
                case RESPONSE_VERSION: {
                    if (v1.getType() != TokenTable.TokenType.SPACE) {
                        this.stringBuilder.append(v1.getChar());
                        continue;
                    }
                    String v2 = this.stringBuilder.toString();
                    byte[] v3 = v2.getBytes(java.nio.charset.StandardCharsets.ISO_8859_1);
                    this.badMessage = HttpVersion.parse(v3, 0, v3.length);
                    this.onStart();
                    this.stringBuilder.setLength(0);
                    this.state = 0;
                    this.setState(State4.STATUS);
                    continue;
                }
                case STATUS: {
                    if (v1.getType() == TokenTable.TokenType.SPACE) {
                        this.setState(State4.SPACE2);
                        continue;
                    }
                    if (v1.getType() == TokenTable.TokenType.bField) {
                        this.setState(State4.REASON);
                        continue;
                    }
                    this.state = this.state * 10 + (v1.getChar() - '0');
                    if (this.state >= 1000) {
                        throw new HttpException(400, "Bad status");
                    }
                }
                case REASON: {
                    if (v1.getType() != TokenTable.TokenType.bField) {
                        this.stringBuilder.append(v1.getChar());
                        continue;
                    }
                    this.headerString = this.stringBuilder.toString();
                    this.stringBuilder.setLength(0);
                    if (this.responseHandler != null) {
                        this.responseHandler.startResponse();
                    }
                    this.setState(State4.HEADER);
                    return true;
                }
                default: {
                    return false;
                }
            }
        }
        return false;
    }

    /*
     * Exception decompiling
     */
    public boolean parseContent(ByteBuffer param1) {
        try {
            if (this.stateValue.ordinal() < State4.HEADER.ordinal()) {
                boolean v1 = this.stateValue == State4.RESPONSE_VERSION
                    ? this.parseResponseLine(param1)
                    : this.parseRequestLine(param1);
                if (v1) {
                    return true;
                }
            }
            if (this.stateValue == State4.HEADER && this.parseHeaders(param1)) {
                return true;
            }
            if (this.contentState == TokenTable.ContentState.CONTENT_LENGTH) {
                if (param1.hasRemaining() && this.contentHandler != null) {
                    int v2 = (int)Math.min((long)param1.remaining(), this.contentLength);
                    this.contentBuffer = param1.slice();
                    this.contentBuffer.limit(v2);
                    param1.position(param1.position() + v2);
                    this.contentLength -= (long)v2;
                    this.contentRead += (long)v2;
                    this.contentHandler.content(this.badMessage, v2, null);
                }
                if (this.contentLength <= 0L) {
                    this.contentState = TokenTable.ContentState.NO_CONTENT;
                    return this.isMoreContent();
                }
                return false;
            }
            if (this.contentState == TokenTable.ContentState.NO_CONTENT) {
                return this.isMoreContent();
            }
        }
        catch (HttpException v3) {
            this.onBadMessage();
            throw v3;
        }
        return false;
    }

    public void setMetaData(HttpException param1) {
        if (this.debugEnabled) {
            LOG.debugThrowableMessage("Parse exception: " + this + " for " + this.handler, param1);
        }
        this.setState(State4.CLOSE);
        if (!this.idle) {
            this.handler.onRequestCommitted(param1);
            return;
        }
        this.handler.startResponse();
    }

    /*
     * Exception decompiling
     */
    public boolean parseHeaders(ByteBuffer param1) {
        while (param1.hasRemaining()) {
            TokenTable.TokenInfo v1 = this.nextToken(param1);
            if (v1 == null) {
                return false;
            }
            switch (this.fieldStateValue) {
                case FIELD: {
                    if (v1.getType() == TokenTable.TokenType.bField) {
                        this.onHeaderComplete();
                        this.setState(State4.CONTENT);
                        this.complete = true;
                        return true;
                    }
                    this.stringBuilder.setLength(0);
                    this.stringBuilder.append(v1.getChar());
                    this.setFieldState(FieldState.IN_NAME);
                    continue;
                }
                case IN_NAME: {
                    if (v1.getType() == TokenTable.TokenType.COLON) {
                        this.headerString = this.stringBuilder.toString();
                        this.stringBuilder.setLength(0);
                        this.setFieldState(FieldState.VALUE);
                        continue;
                    }
                    if (v1.getType() == TokenTable.TokenType.bField) {
                        this.headerString = this.stringBuilder.toString();
                        this.valueString = null;
                        this.onEnd();
                        this.setFieldState(FieldState.FIELD);
                        continue;
                    }
                    this.stringBuilder.append(v1.getChar());
                    continue;
                }
                case VALUE: {
                    if (v1.getType() == TokenTable.TokenType.SPACE || v1.getType() == TokenTable.TokenType.HTAB) {
                        continue;
                    }
                    this.stringBuilder.append(v1.getChar());
                    this.setFieldState(FieldState.IN_VALUE);
                    continue;
                }
                case IN_VALUE: {
                    if (v1.getType() != TokenTable.TokenType.bField) {
                        this.stringBuilder.append(v1.getChar());
                        continue;
                    }
                    this.valueString = this.stringBuilder.toString();
                    this.stringBuilder.setLength(0);
                    this.onEnd();
                    this.setFieldState(FieldState.FIELD);
                    continue;
                }
                default: {
                    continue;
                }
            }
        }
        return false;
    }

    public boolean isStart() {
        return this.response;
    }

    public void reset() {
        if (this.debugEnabled) {
            LOG.debug("atEOF {}", this);
        }
        this.response = true;
    }

    public void onClose() {
        if (this.debugEnabled) {
            LOG.debug("close {}", this);
        }
        this.setState(State4.CLOSE);
    }

    public void onBadMessage() {
        if (this.debugEnabled) {
            LOG.debug("reset {}", this);
        }
        if (this.stateValue != State4.CLOSE && this.stateValue != State4.CLOSED) {
            this.setState(State4.START);
            this.contentState = TokenTable.ContentState.UNKNOWN_CONTENT;
            this.contentLength = -1L;
            this.eof = false;
            this.started = false;
            this.contentRead = 0L;
            this.state = 0;
            this.contentBuffer = null;
            this.fieldState = 0;
            this.complete = false;
            this.idle = false;
            return;
        }
    }

    public void setState(State4 param1) {
        if (this.debugEnabled) {
            LOG.debug("{} --> {}", new Object[]{this.stateValue, param1});
        }
        this.stateValue = param1;
    }

    public void setFieldState(FieldState param1) {
        if (this.debugEnabled) {
            LOG.debug("{}:{} --> {}", new Object[]{this.stateValue, this.field != null ? this.field : (this.headerString != null ? this.headerString : this.stringBuilder), param1});
        }
        this.fieldStateValue = param1;
    }

    public String toString() {
        return String.format("%s{s=%s,%d of %d}", new Object[]{this.getClass().getSimpleName(), this.stateValue, this.getContentLength(), this.getHeaderLength()});
    }

    static {
        LOG = ResourceLoader.getLogger(HttpParser.class);
        EMPTY_FIELDS = new CharArrayTrieMap<HttpFieldHeader>(2048);
        NO_FIELDS = HeaderMap.create(true);
        CONTENT_STATES = EnumSet.of(State4.START, State4.END, State4.CLOSE, State4.CLOSED);
        HEADER_STATES = EnumSet.of(State4.END, State4.CLOSE, State4.CLOSED);
        CHUNK_STATES = EnumSet.of(State4.CLOSE, State4.CLOSED);
        EMPTY_FIELDS.contains(new HttpFieldHeader(HttpHeader.CONNECTION, HttpHeaderValue.CLOSE));
        EMPTY_FIELDS.contains(new HttpFieldHeader(HttpHeader.CONNECTION, HttpHeaderValue.KEEP_ALIVE));
        EMPTY_FIELDS.contains(new HttpFieldHeader(HttpHeader.CONNECTION, HttpHeaderValue.UPGRADE));
        EMPTY_FIELDS.contains(new HttpFieldHeader(HttpHeader.ACCEPT_ENCODING, "gzip"));
        EMPTY_FIELDS.contains(new HttpFieldHeader(HttpHeader.ACCEPT_ENCODING, "gzip, deflate"));
        EMPTY_FIELDS.contains(new HttpFieldHeader(HttpHeader.ACCEPT_ENCODING, "gzip, deflate, br"));
        EMPTY_FIELDS.contains(new HttpFieldHeader(HttpHeader.ACCEPT_ENCODING, "gzip,deflate,sdch"));
        EMPTY_FIELDS.contains(new HttpFieldHeader(HttpHeader.ACCEPT_LANGUAGE, "en-US,en;q=0.5"));
        EMPTY_FIELDS.contains(new HttpFieldHeader(HttpHeader.ACCEPT_LANGUAGE, "en-GB,en-US;q=0.8,en;q=0.6"));
        EMPTY_FIELDS.contains(new HttpFieldHeader(HttpHeader.ACCEPT_LANGUAGE, "en-AU,en;q=0.9,it-IT;q=0.8,it;q=0.7,en-GB;q=0.6,en-US;q=0.5"));
        EMPTY_FIELDS.contains(new HttpFieldHeader(HttpHeader.ACCEPT_CHARSET, "ISO-8859-1,utf-8;q=0.7,*;q=0.3"));
        EMPTY_FIELDS.contains(new HttpFieldHeader(HttpHeader.ACCEPT, "*/*"));
        EMPTY_FIELDS.contains(new HttpFieldHeader(HttpHeader.ACCEPT, "image/png,image/*;q=0.8,*/*;q=0.5"));
        EMPTY_FIELDS.contains(new HttpFieldHeader(HttpHeader.ACCEPT, "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8"));
        EMPTY_FIELDS.contains(new HttpFieldHeader(HttpHeader.ACCEPT, "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,image/apng,*/*;q=0.8"));
        EMPTY_FIELDS.contains(new HttpFieldHeader(HttpHeader.ACCEPT_RANGES, HttpHeaderValue.BYTES));
        EMPTY_FIELDS.contains(new HttpFieldHeader(HttpHeader.PRAGMA, "no-cache"));
        EMPTY_FIELDS.contains(new HttpFieldHeader(HttpHeader.CACHE_CONTROL, "private, no-cache, no-cache=Set-Cookie, proxy-revalidate"));
        EMPTY_FIELDS.contains(new HttpFieldHeader(HttpHeader.CACHE_CONTROL, "no-cache"));
        EMPTY_FIELDS.contains(new HttpFieldHeader(HttpHeader.CACHE_CONTROL, "max-age=0"));
        EMPTY_FIELDS.contains(new HttpFieldHeader(HttpHeader.CONTENT_LENGTH, "0"));
        EMPTY_FIELDS.contains(new HttpFieldHeader(HttpHeader.CONTENT_ENCODING, "gzip"));
        EMPTY_FIELDS.contains(new HttpFieldHeader(HttpHeader.CONTENT_ENCODING, "deflate"));
        EMPTY_FIELDS.contains(new HttpFieldHeader(HttpHeader.TRANSFER_ENCODING, "chunked"));
        EMPTY_FIELDS.contains(new HttpFieldHeader(HttpHeader.EXPIRES, "Fri, 01 Jan 1990 00:00:00 GMT"));

        for (String v3 : new String[]{"text/plain", "text/html", "text/xml", "text/json", "application/json", "application/x-www-form-urlencoded"}) {
            EMPTY_FIELDS.contains(new ZipExtraField(HttpHeader.CONTENT_TYPE, v3));
            for (String v7 : new String[]{"utf-8", "iso-8859-1"}) {
                EMPTY_FIELDS.contains(new ZipExtraField(HttpHeader.CONTENT_TYPE, v3 + ";charset=" + v7));
                EMPTY_FIELDS.contains(new ZipExtraField(HttpHeader.CONTENT_TYPE, v3 + "; charset=" + v7));
                EMPTY_FIELDS.contains(new ZipExtraField(HttpHeader.CONTENT_TYPE, v3 + ";charset=" + v7.toUpperCase(Locale.ENGLISH)));
                EMPTY_FIELDS.contains(new ZipExtraField(HttpHeader.CONTENT_TYPE, v3 + "; charset=" + v7.toUpperCase(Locale.ENGLISH)));
            }
        }

        for (HttpHeader v3 : HttpHeader.values()) {
            if (v3.isPseudoHeader()) {
                continue;
            }

            if (!EMPTY_FIELDS.contains(new HttpFieldHeader(v3, (String)null))) {
                throw new IllegalStateException("CACHE FULL");
            }
        }
    }

    private static class ParserMetaData
    extends HttpException {
        private ParserMetaData(State4 param1, TokenTable.TokenInfo param2, ByteBuffer param3) {
            super(400, String.format("Illegal character %s", param2));
            if (LOG.isDebugEnabled()) {
                LOG.debug(String.format("Illegal character %s in state=%s for buffer %s", new Object[]{param2, param1, ByteBufferUtil.toAsciiString(param3)}), new Object[0]);
            }
        }

    }

    public static interface ResponseHandler
    extends Action {
        @Deprecated
        default public void complianceViolation(HttpCompliance param1, HttpCompliance param2, String param3) {
        }

        default public void sendProtocolViolation(HttpCompliance param1, HttpComplianceOption param2, String param3) {
            this.complianceViolation(param1, HttpCompliance.ofViolation(param2), param3);
        }
    }

    public static interface ContentHandler
    extends Action {
        public boolean content(HttpVersion var1, int var2, String var3);
    }

    public static interface RequestHandler
    extends Action {
        public boolean startRequest(String var1, String var2, HttpVersion var3);
    }

    public static interface Action {
        public boolean onFillable(ByteBuffer var1);

        public boolean isExpect100Continue();

        public boolean isFillInterested();

        public boolean messageComplete();

        public void setRequestMethod(HttpFieldHeader var1);

        default public void setUpgradeHeader(HttpFieldHeader param1) {
        }

        public void startResponse();

        default public void onRequestCommitted(HttpException param1) {
            this.badMessage(param1.getStatusCode(), param1.getReasonPhrase());
        }

        @Deprecated
        default public void badMessage(int param1, String param2) {
        }

        public int getInputBufferSize();
    }

    public static enum State4 {
        START,
        METHOD,
        RESPONSE_VERSION,
        SPACE1,
        STATUS,
        URI,
        SPACE2,
        REQUEST_VERSION,
        REASON,
        PROXY,
        HEADER,
        CONTENT,
        EOF_CONTENT,
        CHUNKED_CONTENT,
        CHUNK_SIZE,
        CHUNK_PARAMS,
        CHUNK,
        CONTENT_END,
        TRAILER,
        END,
        CLOSE,
        CLOSED;

    }

    public static enum FieldState {
        FIELD,
        IN_NAME,
        VALUE,
        IN_VALUE,
        WS_AFTER_NAME;

    }
}

