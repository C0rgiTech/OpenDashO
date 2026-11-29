package com.preemptive.dasho;

import com.preemptive.dasho.AsyncOperationListener;
import com.preemptive.dasho.CharEscapingWriter;
import com.preemptive.dasho.Cookie;
import com.preemptive.dasho.CookieSpec;
import com.preemptive.dasho.ErrorCatchingPrintWriter;
import com.preemptive.dasho.HttpChannel;
import com.preemptive.dasho.HttpDateFormatter;
import com.preemptive.dasho.HttpFieldHeader;
import com.preemptive.dasho.HttpHeaderValue;
import com.preemptive.dasho.HttpMessageGenerator;
import com.preemptive.dasho.HttpOutput;
import com.preemptive.dasho.HttpScheme;
import com.preemptive.dasho.HttpStatus;
import com.preemptive.dasho.HttpUri;
import com.preemptive.dasho.HttpVersion;
import com.preemptive.dasho.InternalRuntimeException;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.MutableHttpFields;
import com.preemptive.dasho.OptionLookup;
import com.preemptive.dasho.PackedIntCounter;
import com.preemptive.dasho.Request;
import com.preemptive.dasho.Resource;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.ResponseContent;
import com.preemptive.dasho.SessionHandler;
import com.preemptive.dasho.StringCache;
import com.preemptive.dasho.URIUtil;
import com.preemptive.dasho.Utf8Writer;
import com.preemptive.dasho.WriterOutputStream2;
import com.preemptive.dasho.ZipExtraField;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.channels.IllegalSelectorException;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Locale;
import java.util.function.Supplier;
import javax.servlet.ServletOutputStream;
import javax.servlet.ServletResponse;
import javax.servlet.ServletResponseWrapper;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpServletResponseWrapper;
import javax.servlet.http.HttpSession;
import org.eclipse.jetty.http.HttpHeader;

public class HttpResponse2
implements HttpServletResponse {
    private static final Logger LOG = ResourceLoader.getLogger(HttpResponse2.class);
    private static final HttpFieldHeader SET_COOKIE_FIELD = new ZipExtraField(HttpHeader.EXPIRES, HttpDateFormatter.GMT_SUFFIX);
    private final HttpChannel httpChannel;
    private final MutableHttpFields httpFields = new MutableHttpFields();
    private final PackedIntCounter outputState = new PackedIntCounter();
    private final HttpOutput httpOutput;
    private int status = 200;
    private String reason;
    private Locale locale;
    private OptionLookup.OptionKind mimeType;
    private String characterEncoding;
    private EncodingState encodingState = EncodingState.NOT_SET;
    private String contentType;
    private OutputType outputType = OutputType.NONE;
    private ErrorCatchingPrintWriter writer;
    private long contentLength = -1L;
    private Supplier<MutableHttpFields> trailersSupplier;
    private static final EnumSet<EncodingState> NO_ENCODING_STATES = EnumSet.of(EncodingState.NOT_SET, EncodingState.INFERRED);
    private static final EnumSet<EncodingState> CACHING_STATES = EnumSet.of(EncodingState.SET_LOCALE, EncodingState.SET_CHARACTER_ENCODING);

    public HttpResponse2(HttpChannel param1, HttpOutput param2) {
        this.httpChannel = param1;
        this.httpOutput = param2;
    }

    public HttpChannel getHttpChannel() {
        return this.httpChannel;
    }

    public void recycle() {
        this.httpFields.clear();
        this.outputState.set(0L);
        this.httpOutput.closeOutput();
        this.status = 200;
        this.reason = null;
        this.locale = null;
        this.mimeType = null;
        this.characterEncoding = null;
        this.encodingState = EncodingState.NOT_SET;
        this.contentType = null;
        this.outputType = OutputType.NONE;
        this.contentLength = -1L;
        this.trailersSupplier = null;
    }

    public HttpOutput getHttpOutput() {
        return this.httpOutput;
    }

    public void closeOutput() {
        this.setOutputState(false);
        this.httpOutput.reopen();
    }

    public void completeOutput() {
        this.setOutputState(true);
        this.httpOutput.recycle();
    }

    private final boolean isOutputStateClear() {
        if (this.outputState.get() != 0L) return false;
        return true;
    }

    private final void setOutputState(boolean param1) {
        this.outputState.getAndSetHigh(param1 ? 1 : 0);
    }

    public boolean isWritten() {
        return this.outputState.getLow() > 0;
    }

    public void beginInclude() {
        this.outputState.add(0, 1);
    }

    public void endInclude() {
        this.outputState.add(0, -1);
        if (this.outputType == OutputType.WRITER) {
            this.writer.flushQuietly();
        }
        this.httpOutput.reopen();
    }

    public void addCookieField(Cookie param1) {
        if (StringCache.isAscii(param1.getValue())) {
            throw new IllegalArgumentException("Cookie.name cannot be blank/null");
        }
        this.httpFields.addDateField(new Cookie.Builder(this.attachSessionManager(param1), this.getHttpChannel().getHttpConfiguration().getResponseCookieCompliance()));
        this.httpFields.addField(SET_COOKIE_FIELD);
    }

    private final Cookie attachSessionManager(Cookie param1) {
        if (param1 == null || param1.getSameSite() != null) {
            return param1;
        }
        Cookie.SameSite v2 = Cookie.getDefaultSameSite(this.httpChannel.getConnection().getServletContext());
        if (v2 != null) {
            return new Cookie(param1.getValue(), param1.getDomain(), param1.getComment(), param1.getName(), param1.getMaxAge(), param1.isSecure(), param1.isHttpOnly(), param1.getPath(), param1.getVersion(), v2);
        }
        return param1;
    }

    public void replaceCookie(Cookie param1) {
        ListIterator<HttpFieldHeader> v2 = this.httpFields.listIterator();
        while (v2.hasNext()) {
            HttpFieldHeader v3 = v2.next();
            if (v3.getHeader() != HttpHeader.SET_COOKIE) {
                continue;
            }
            CookieSpec v4 = this.getHttpChannel().getHttpConfiguration().getResponseCookieCompliance();
            Cookie v5 = v3 instanceof Cookie.Builder ? ((Cookie.Builder)v3).getCookie() : new Cookie(v3.getName());
            if (param1.getValue().equals(v5.getValue()) && !(param1.getComment() != null ? !param1.getComment().equalsIgnoreCase(v5.getComment()) : v5.getComment() != null) && !(param1.getName() != null ? !param1.getName().equals(v5.getName()) : v5.getName() != null)) {
                v2.set(new Cookie.Builder(this.attachSessionManager(param1), v4));
                return;
            }
        }
        this.addCookieField(param1);
    }

    @Override
    public void addCookie(javax.servlet.http.Cookie param1) {
        if (!this.isOutputStateClear()) return;
        if (StringCache.isAscii(param1.getName())) {
            throw new IllegalArgumentException("Cookie.name cannot be blank/null");
        }
        String v2 = param1.getComment();
        boolean v3 = param1.isHttpOnly() || Cookie.isSameSite(v2);
        Cookie.SameSite v4 = Cookie.parseSameSite(v2);
        v2 = Cookie.stripQuotes(v2);
        this.addCookieField(new Cookie(param1.getName(), param1.getValue(), param1.getDomain(), param1.getPath(), param1.getMaxAge(), v3, param1.getSecure(), v2, param1.getVersion(), v4));
    }

    @Override
    public boolean containsHeader(String param1) {
        return this.httpFields.containsKey(param1);
    }

    @Override
    public String encodeURL(String param1) {
        int v11;
        HttpSession v72;
        String v6;
        if (param1 == null) {
            return null;
        }
        Request v2 = this.httpChannel.getConnection();
        SessionHandler v3 = v2.getSessionHandler();
        if (v3 == null) {
            return param1;
        }
        HttpUri v4 = null;
        boolean v5 = URIUtil.hasScheme(param1);
        if (v3.isSecureCookies() && v5) {
            v4 = new HttpUri(param1);
            v6 = v4.getPath();
            String string = v6 = v6 == null ? "" : v6;
            int v7 = v4.getPort();
            if (v7 < 0) {
                v7 = HttpScheme.HTTPS.getScheme().equalsIgnoreCase(v4.getScheme()) ? 443 : 80;
            }
            if (!v2.getServerName().equalsIgnoreCase(v4.getHost())) {
                return param1;
            }
            if (v2.getServerPort() != v7) {
                return param1;
            }
            if (!v6.startsWith(v2.getContextPath())) {
                return param1;
            }
        }
        if ((v6 = v3.getSessionPathParameter()) == null) {
            return param1;
        }
        if (!(v3.isRenewSessionId() && v2.isRequestedSessionIdFromCookie() || !v3.isCookieTracking())) {
            v72 = v2.getSession(false);
            if (v72 == null) {
                return param1;
            }
        } else {
            int v7 = param1.indexOf(v6);
            if (v7 == -1) {
                return param1;
            }
            int v8 = param1.indexOf("?", v7);
            if (v8 < 0) {
                v8 = param1.indexOf("#", v7);
            }
            if (v8 <= v7) {
                return param1.substring(0, v7);
            }
            return param1.substring(0, v7) + param1.substring(v8);
        }
        if (!v3.isSessionValid(v72)) {
            return param1;
        }
        String v8 = v3.getSessionId(v72);
        int v9 = param1.indexOf(v6);
        if (v9 != -1) {
            int v10 = param1.indexOf("?", v9);
            if (v10 < 0) {
                v10 = param1.indexOf("#", v9);
            }
            if (v10 <= v9) {
                return param1.substring(0, v9 + v6.length()) + v8;
            }
            return param1.substring(0, v9 + v6.length()) + v8 + param1.substring(v10);
        }
        String v10 = "";
        if (v5) {
            if (v4 == null) {
                v4 = new HttpUri(param1);
            }
            if (v4.getPath() == null) {
                v10 = "/";
            }
        }
        if ((v11 = param1.indexOf(63)) < 0) {
            v11 = param1.indexOf(35);
        }
        if (v11 >= 0) {
            return param1.substring(0, v11) + v10 + v6 + v8 + param1.substring(v11);
        }
        return param1 + v10 + v6 + v8;
    }

    @Override
    public String encodeRedirectURL(String param1) {
        return this.encodeURL(param1);
    }

    @Override
    @Deprecated
    public String encodeUrl(String param1) {
        return this.encodeURL(param1);
    }

    @Override
    @Deprecated
    public String encodeRedirectUrl(String param1) {
        return this.encodeRedirectURL(param1);
    }

    @Override
    public void sendError(int param1) throws IOException {
        this.sendError(param1, null);
    }

    @Override
    public void sendError(int param1, String param2) throws IOException {
        if (this.isWritten()) {
            return;
        }
        switch (param1) {
            case 102: {
                this.sendProcessing();
                return;
            }
            default: {
                this.httpChannel.getState().sendError(param1, param2);
                return;
            }
            case -1: 
        }
        this.httpChannel.onCloseFailure(new IOException(param2));
    }

    public void sendProcessing() throws IOException {
        if (this.httpChannel.isTunnelling() && !this.isCommitted()) {
            this.httpChannel.sendResponse(HttpMessageGenerator.HTTP_1_0, null, true);
        }
    }

    public void sendRedirect(int param1, String param2) throws IOException {
        this.sendRedirectWithCode(param1, param2, false);
    }

    public void sendRedirectForVersion(String param1, boolean param2) throws IOException {
        this.sendRedirectWithCode(this.getHttpChannel().getConnection().getHttpURI().getVersionCode() < HttpVersion.HTTP_1_1.getVersionCode() ? 302 : 303, param1, param2);
    }

    public void sendRedirectWithCode(int param1, String param2, boolean param3) throws IOException {
        if (param3) {
            this.getHttpChannel().onRequestBegin();
        }
        if (!HttpStatus.isRedirection(param1)) {
            throw new IllegalArgumentException("Not a 3xx redirect code");
        }
        if (!this.isOutputStateClear()) {
            return;
        }
        if (param2 == null) {
            throw new IllegalArgumentException();
        }
        if (!URIUtil.hasScheme(param2)) {
            StringBuilder v4;
            StringBuilder stringBuilder = v4 = this.httpChannel.getHttpConfiguration().getNotifyRemoteAsyncErrors() ? new StringBuilder() : this.httpChannel.getConnection().buildRequestURL();
            if (param2.startsWith("/")) {
                param2 = URIUtil.canonicalPath(param2);
            } else {
                String v5 = this.httpChannel.getConnection().getRequestURI();
                String v6 = v5.endsWith("/") ? v5 : URIUtil.parentPath(v5);
                param2 = URIUtil.canonicalPath(URIUtil.addPath(v6, param2));
                if (param2 != null && !param2.startsWith("/")) {
                    v4.append('/');
                }
            }
            if (param2 == null) {
                throw new IllegalStateException("path cannot be above root");
            }
            v4.append(param2);
            param2 = v4.toString();
        }
        this.resetBuffer();
        this.setHeaderField(HttpHeader.LOCATION, param2);
        this.setStatus(param1);
        this.closeOutputChannel();
    }

    @Override
    public void sendRedirect(String param1) throws IOException {
        this.sendRedirect(302, param1);
    }

    @Override
    public void setDateHeader(String param1, long param2) {
        if (this.isOutputStateClear()) {
            this.httpFields.addLongField(param1, param2);
        }
    }

    @Override
    public void addDateHeader(String param1, long param2) {
        if (this.isOutputStateClear()) {
            this.httpFields.addDateField(param1, param2);
        }
    }

    public void setHeaderField(HttpHeader param1, String param2) {
        if (!this.isOutputStateClear()) return;
        if (HttpHeader.CONTENT_TYPE == param1) {
            this.setContentType(param2);
            return;
        }
        this.httpFields.put(param1, param2);
        if (HttpHeader.CONTENT_LENGTH != param1) return;
        if (param2 != null) {
            this.contentLength = Long.parseLong(param2);
            return;
        }
        this.contentLength = -1L;
    }

    @Override
    public void setHeader(String param1, String param2) {
        long v3 = this.outputState.get();
        if (v3 != 0L) {
            boolean v5 = PackedIntCounter.highOf(v3) != 0;
            boolean v6 = PackedIntCounter.lowOf(v3) > 0;
            if (v5) return;
            if (!v6) return;
            if (!param1.startsWith("org.eclipse.jetty.server.include.")) return;
            param1 = param1.substring(33);
        }
        if (HttpHeader.CONTENT_TYPE.isNameMatch(param1)) {
            this.setContentType(param2);
            return;
        }
        this.httpFields.add(param1, param2);
        if (!HttpHeader.CONTENT_LENGTH.isNameMatch(param1)) return;
        if (param2 != null) {
            this.contentLength = Long.parseLong(param2);
            return;
        }
        this.contentLength = -1L;
    }

    @Override
    public Collection<String> getHeaderNames() {
        return this.httpFields.getFieldNames();
    }

    @Override
    public String getHeader(String param1) {
        return this.httpFields.getValueByKey(param1);
    }

    @Override
    public Collection<String> getHeaders(String param1) {
        List<String> v2 = this.httpFields.getValuesByKey(param1);
        if (v2 == null) {
            return Collections.emptyList();
        }
        return v2;
    }

    @Override
    public void addHeader(String param1, String param2) {
        long v3 = this.outputState.get();
        if (v3 != 0L) {
            boolean v6;
            boolean v5 = PackedIntCounter.highOf(v3) != 0;
            boolean bl = v6 = PackedIntCounter.lowOf(v3) > 0;
            if (v5 || !v6 || !param1.startsWith("org.eclipse.jetty.server.include.")) {
                return;
            }
            param1 = param1.substring(33);
        }
        if (HttpHeader.CONTENT_TYPE.isNameMatch(param1)) {
            this.setContentType(param2);
            return;
        }
        if (!HttpHeader.CONTENT_LENGTH.isNameMatch(param1)) {
            this.httpFields.putByKey(param1, param2);
            return;
        }
        this.setHeader(param1, param2);
    }

    @Override
    public void setIntHeader(String param1, int param2) {
        if (this.isOutputStateClear()) {
            this.httpFields.putLongFieldByKey(param1, param2);
            if (HttpHeader.CONTENT_LENGTH.isNameMatch(param1)) {
                this.contentLength = param2;
            }
        }
    }

    @Override
    public void addIntHeader(String param1, int param2) {
        if (this.isOutputStateClear()) {
            this.httpFields.putByKey(param1, Integer.toString(param2));
            if (HttpHeader.CONTENT_LENGTH.isNameMatch(param1)) {
                this.contentLength = param2;
            }
        }
    }

    @Override
    public void setStatus(int param1) {
        if (param1 <= 0) {
            throw new IllegalArgumentException();
        }
        if (!this.isOutputStateClear()) return;
        if (this.status != param1) {
            this.reason = null;
        }
        this.status = param1;
    }

    @Override
    @Deprecated
    public void setStatus(int param1, String param2) {
        this.setStatusWithReason(param1, param2);
    }

    public void setStatusWithReason(int param1, String param2) {
        if (param1 <= 0) {
            throw new IllegalArgumentException();
        }
        if (this.isOutputStateClear()) {
            this.status = param1;
            this.reason = param2;
        }
    }

    @Override
    public String getCharacterEncoding() {
        String v1;
        if (this.characterEncoding == null) {
            v1 = OptionLookup.getOptionValue(this.contentType);
            if (v1 != null) {
                return v1;
            }
        } else {
            return this.characterEncoding;
        }
        v1 = OptionLookup.getDescription(this.contentType);
        if (v1 != null) {
            return v1;
        }
        return "iso-8859-1";
    }

    @Override
    public String getContentType() {
        return this.contentType;
    }

    @Override
    public ServletOutputStream getOutputStream() throws IOException {
        if (this.outputType == OutputType.WRITER) {
            throw new IllegalStateException("WRITER");
        }
        this.outputType = OutputType.STREAM;
        return this.httpOutput;
    }

    public boolean isWriterMode() {
        if (this.outputType != OutputType.WRITER) return false;
        return true;
    }

    public boolean isStreamMode() {
        if (this.outputType != OutputType.STREAM) return false;
        return true;
    }

    public boolean isOutputOpened() {
        return this.isWriterMode() || this.isStreamMode();
    }

    @Override
    public PrintWriter getWriter() throws IOException {
        if (this.outputType == OutputType.STREAM) {
            throw new IllegalStateException("STREAM");
        }
        if (this.outputType != OutputType.NONE) return this.writer;
        String v1 = this.characterEncoding;
        if (v1 == null) {
            if (this.mimeType != null && this.mimeType.isCaseSensitive()) {
                v1 = this.mimeType.getText();
            } else {
                v1 = OptionLookup.getOptionValue(this.contentType);
                if (v1 == null) {
                    v1 = OptionLookup.getDescription(this.contentType);
                    if (v1 == null) {
                        v1 = "iso-8859-1";
                    }
                    this.applyCharacterEncoding(v1, EncodingState.INFERRED);
                }
            }
        }
        Locale v2 = this.getLocale();
        if (this.writer != null && this.writer.checkErrorState(v2, v1)) {
            this.writer.flushQuietly();
        } else {
            this.writer = "iso-8859-1".equalsIgnoreCase(v1) ? new ErrorCatchingPrintWriter(new CharEscapingWriter(this.httpOutput), v2, v1) : ("utf-8".equalsIgnoreCase(v1) ? new ErrorCatchingPrintWriter(new Utf8Writer(this.httpOutput), v2, v1) : new ErrorCatchingPrintWriter(new WriterOutputStream2(this.httpOutput, v1), v2, v1));
        }
        this.outputType = OutputType.WRITER;
        return this.writer;
    }

    @Override
    public void setContentLength(int param1) {
        if (this.isCommitted()) return;
        if (!this.isOutputStateClear()) {
            return;
        }
        if (param1 > 0) {
            long v2 = this.httpOutput.getWritten();
            if (v2 > (long)param1) {
                throw new IllegalArgumentException("setContentLength(" + param1 + ") when already written " + v2);
            }
            this.contentLength = param1;
            this.httpFields.putLongField(HttpHeader.CONTENT_LENGTH, param1);
            if (!this.isContentLengthReached(v2)) return;
            try {
                this.closeOutputChannel();
                return;
            }
            catch (IOException v4) {
                throw new InternalRuntimeException(v4);
            }
        }
        if (param1 != 0) {
            this.contentLength = param1;
            this.httpFields.removeField(HttpHeader.CONTENT_LENGTH);
            return;
        }
        long v2 = this.httpOutput.getWritten();
        if (v2 <= 0L) {
            this.contentLength = param1;
            this.httpFields.put(HttpHeader.CONTENT_LENGTH, "0");
            return;
        }
        throw new IllegalArgumentException("setContentLength(0) when already written " + v2);
    }

    public long getContentLengthLong() {
        return this.contentLength;
    }

    public boolean isContentLengthReached(long param1) {
        if (this.contentLength < 0L) return false;
        if (param1 < this.contentLength) return false;
        return true;
    }

    public boolean isContentLengthSufficient(long param1) {
        if (this.contentLength < 0L) return true;
        if (param1 < this.contentLength) return false;
        return true;
    }

    public void closeOutputChannel() throws IOException {
        if (this.outputType == OutputType.WRITER) {
            this.writer.close();
        } else {
            this.httpOutput.close();
        }
    }

    public void onOutputComplete(AsyncOperationListener param1) {
        if (this.outputType == OutputType.WRITER) {
            this.writer.writePromise(param1);
            return;
        }
        this.httpOutput.error(param1);
    }

    public long getContentLength() {
        return this.contentLength;
    }

    public void setContentLengthValue(long param1) {
        if (!this.isCommitted() && this.isOutputStateClear()) {
            this.contentLength = param1;
            this.httpFields.putLongFieldByKey(HttpHeader.CONTENT_LENGTH.toString(), param1);
            return;
        }
    }

    @Override
    public void setContentLengthLong(long param1) {
        this.setContentLengthValue(param1);
    }

    @Override
    public void setCharacterEncoding(String param1) {
        this.applyCharacterEncoding(param1, EncodingState.SET_CHARACTER_ENCODING);
    }

    private final void applyCharacterEncoding(String param1, EncodingState param2) {
        if (!this.isOutputStateClear()) return;
        if (this.isWriterMode()) {
            return;
        }
        if (this.outputType == OutputType.WRITER) return;
        if (this.isCommitted()) return;
        if (param1 == null) {
            this.encodingState = EncodingState.NOT_SET;
            if (this.characterEncoding == null) return;
            this.characterEncoding = null;
            if (this.mimeType != null) {
                this.mimeType = this.mimeType.getFallback();
                this.contentType = this.mimeType.getDescription();
                this.httpFields.addField(this.mimeType.getOptionKind());
                return;
            }
        } else {
            this.encodingState = param2;
            String string = this.characterEncoding = HttpMessageGenerator.DEBUG ? param1 : StringCache.intern(param1);
            if (this.mimeType == null) {
                if (this.contentType == null) return;
                this.contentType = OptionLookup.getOptionKey(this.contentType) + ";charset=" + this.characterEncoding;
                this.httpFields.put(HttpHeader.CONTENT_TYPE, this.contentType);
                return;
            }
            this.contentType = this.mimeType.getFallback().getDescription() + ";charset=" + this.characterEncoding;
            this.mimeType = OptionLookup.valueParser.getFirst(this.contentType);
            if (this.mimeType != null && !HttpMessageGenerator.DEBUG) {
                this.httpFields.addField(this.mimeType.getOptionKind());
                return;
            }
            this.httpFields.put(HttpHeader.CONTENT_TYPE, this.contentType);
            return;
        }
        if (this.contentType == null) return;
        this.contentType = OptionLookup.getOptionKey(this.contentType);
        this.httpFields.put(HttpHeader.CONTENT_TYPE, this.contentType);
    }

    @Override
   public void setContentType(String param1) {
      if (!this.isCommitted() && this.isOutputStateClear()) {
         if (param1 == null) {
            if (this.isWriterMode() && this.characterEncoding != null) {
               throw new IllegalSelectorException();
            }

            if (this.locale == null) {
               this.characterEncoding = null;
            }

            this.mimeType = null;
            this.contentType = null;
            this.httpFields.removeField(HttpHeader.CONTENT_TYPE);
         } else {
            this.contentType = param1;
            this.mimeType = OptionLookup.valueParser.getFirst(param1);
            String v2;
            if (this.mimeType != null && this.mimeType.getCharset() != null && !this.mimeType.isCaseSensitive()) {
               v2 = this.mimeType.getText();
            } else {
               v2 = OptionLookup.getShortName(param1);
            }

            if (v2 == null) {
               switch (this.encodingState) {
                  case NOT_SET:
                  default:
                     break;
                  case INFERRED:
                  case SET_CONTENT_TYPE:
                     if (this.isWriterMode()) {
                        this.mimeType = null;
                        this.contentType = this.contentType + ";charset=" + this.characterEncoding;
                     } else {
                        this.encodingState = HttpResponse2.EncodingState.NOT_SET;
                        this.characterEncoding = null;
                     }
                     break;
                  case SET_LOCALE:
                  case SET_CHARACTER_ENCODING:
                     this.contentType = param1 + ";charset=" + this.characterEncoding;
                     this.mimeType = null;
               }
            } else if (this.isWriterMode() && !v2.equalsIgnoreCase(this.characterEncoding)) {
               this.mimeType = null;
               this.contentType = OptionLookup.getOptionKey(this.contentType);
               if (this.characterEncoding != null) {
                  this.contentType = this.contentType + ";charset=" + this.characterEncoding;
               }
            } else {
               this.characterEncoding = v2;
               this.encodingState = HttpResponse2.EncodingState.SET_CONTENT_TYPE;
            }

            if (!HttpMessageGenerator.DEBUG && this.mimeType != null) {
               this.contentType = this.mimeType.getDescription();
               this.httpFields.addField(this.mimeType.getOptionKind());
            } else {
               this.httpFields.put(HttpHeader.CONTENT_TYPE, this.contentType);
            }
         }
      }
   }

    @Override
    public void setBufferSize(int param1) {
        if (this.isCommitted()) {
            throw new IllegalStateException("cannot set buffer size after response is in committed state");
        }
        if (this.getContentCount() > 0L) {
            throw new IllegalStateException("cannot set buffer size after response has " + this.getContentCount() + " bytes already written");
        }
        if (param1 < 1) {
            param1 = 1;
        }
        this.httpOutput.setBufferPosition(param1);
    }

    @Override
    public int getBufferSize() {
        return this.httpOutput.getBufferLimit();
    }

    @Override
    public void flushBuffer() throws IOException {
        if (!this.httpOutput.isBuffering()) {
            this.httpOutput.flush();
        }
    }

    @Override
    public void reset() {
        this.status = 200;
        this.reason = null;
        this.httpOutput.complete();
        this.outputType = OutputType.NONE;
        this.contentLength = -1L;
        this.contentType = null;
        this.mimeType = null;
        this.characterEncoding = null;
        this.encodingState = EncodingState.NOT_SET;
        this.trailersSupplier = null;
        this.httpFields.clear();
        var v1 = this.httpChannel.getConnection().getChannel().getValuesByHeader(HttpHeader.CONNECTION, false).iterator();
        block5: while (true) {
            if (!v1.hasNext()) {
                Request v6 = this.getHttpChannel().getConnection();
                HttpSession httpSession = v6.getSession(false);
                if (httpSession == null) return;
                if (!httpSession.isNew()) return;
                SessionHandler sessionHandler = v6.getSessionHandler();
                if (sessionHandler == null) return;
                Cookie v4 = sessionHandler.changeSessionId(httpSession, v6.getContextPath(), v6.isSecure());
                if (v4 == null) return;
                this.addCookieField(v4);
                return;
            }
            String string = v1.next();
            HttpHeaderValue httpHeaderValue = HttpHeaderValue.CACHE.getFirst(string);
            if (httpHeaderValue == null) continue;
            switch (httpHeaderValue) {
                case CLOSE: {
                    this.httpFields.put(HttpHeader.CONNECTION, HttpHeaderValue.CLOSE.toString());
                    continue block5;
                }
                case ueiField: {
                    this.httpFields.put(HttpHeader.CONNECTION, HttpHeaderValue.ueiField.toString());
                    continue block5;
                }
                case KEEP_ALIVE: {
                    if (!HttpVersion.HTTP_1_0.isCompatible(this.httpChannel.getConnection().getProtocol())) continue block5;
                    this.httpFields.put(HttpHeader.CONNECTION, HttpHeaderValue.KEEP_ALIVE.toString());
                    continue block5;
                }
            }
        }
    }

    public void removeContentHeaders() {
        this.httpOutput.complete();
        this.outputType = OutputType.NONE;
        this.contentLength = -1L;
        this.contentType = null;
        this.mimeType = null;
        this.characterEncoding = null;
        this.encodingState = EncodingState.NOT_SET;
        Iterator<HttpFieldHeader> v1 = this.getHttpFields().iterator();
        block3: while (true) {
            HttpFieldHeader v2;
            if (v1.hasNext()) {
                v2 = v1.next();
                if (v2.getHeader() == null) {
                    continue;
                }
            } else {
                return;
            }
            switch (v2.getHeader()) {
                case CONTENT_TYPE: 
                case CONTENT_LENGTH: 
                case CONTENT_ENCODING: 
                case CONTENT_LANGUAGE: 
                case CONTENT_RANGE: 
                case CONTENT_MD5: 
                case CONTENT_LOCATION: 
                case TRANSFER_ENCODING: 
                case CACHE_CONTROL: 
                case LAST_MODIFIED: 
                case EXPIRES: 
                case ETAG: 
                case DATE: 
                case VARY: {
                    v1.remove();
                    continue block3;
                }
            }
        }
    }

    public void resetWriter() {
        this.resetBuffer();
        this.outputType = OutputType.NONE;
    }

    @Override
    public void resetBuffer() {
        this.httpOutput.complete();
        this.httpOutput.reopen();
    }

    public Supplier<MutableHttpFields> getTrailersSupplier() {
        return this.trailersSupplier;
    }

    public ResponseContent.FileContent getResponseMetaData() {
        ResponseContent.FileContent v1 = new ResponseContent.FileContent(this.httpChannel.getConnection().getHttpURI(), this.getStatus(), this.getReason(), this.httpFields, this.getContentLength());
        v1.setByteBufferPoolSupplier(this.getTrailersSupplier());
        return v1;
    }

    @Override
    public boolean isCommitted() {
        if (this.httpChannel.isExpecting100Continue()) {
            return true;
        }
        return this.httpChannel.isCommitted();
    }

    @Override
    public void setLocale(Locale param1) {
        if (param1 == null) return;
        if (this.isCommitted()) return;
        if (!this.isOutputStateClear()) {
            return;
        }
        this.locale = param1;
        this.httpFields.put(HttpHeader.CONTENT_LANGUAGE, StringCache.replaceChar(param1.toString(), '_', '-'));
        if (this.outputType != OutputType.NONE) {
            return;
        }
        if (this.httpChannel.getConnection().getRemoteAddress() == null) {
            return;
        }
        String v2 = this.httpChannel.getConnection().getRemoteAddress().getContextHandler().getLocaleEncoding(param1);
        if (v2 == null) return;
        if (v2.length() <= 0) return;
        if (!NO_ENCODING_STATES.contains((Object)this.encodingState)) return;
        this.applyCharacterEncoding(v2, EncodingState.SET_LOCALE);
    }

    @Override
    public Locale getLocale() {
        if (this.locale == null) {
            return Locale.getDefault();
        }
        return this.locale;
    }

    @Override
    public int getStatus() {
        return this.status;
    }

    public String getReason() {
        return this.reason;
    }

    public MutableHttpFields getHttpFields() {
        return this.httpFields;
    }

    public long getContentCount() {
        return this.httpOutput.getWritten();
    }

    public String toString() {
        return String.format("%s %d %s%n%s", new Object[]{this.httpChannel.getConnection().getHttpURI(), this.status, this.reason == null ? "" : this.reason, this.httpFields});
    }

    public void setMetaDataHeaders(Resource param1, long param2, boolean param4) {
        HttpFieldHeader v7;
        HttpFieldHeader v6;
        HttpFieldHeader v5 = param1.getLastModifiedField();
        if (v5 != null) {
            this.httpFields.addField(v5);
        }
        if (param2 == -2L) {
            this.httpFields.addField(param1.getContentLengthLongField());
            this.contentLength = param1.getContentLength();
        } else if (param2 > -1L) {
            this.httpFields.putLongField(HttpHeader.CONTENT_LENGTH, param2);
            this.contentLength = param2;
        }
        if ((v6 = param1.getContentTypeField()) != null) {
            if (this.characterEncoding != null && param1.getMimeType() == null && param1.getContentType() != null && CACHING_STATES.contains((Object)this.encodingState)) {
                this.setContentType(OptionLookup.getOptionKey(param1.getContentType()));
            } else {
                this.httpFields.addField(v6);
                this.contentType = v6.getName();
                this.characterEncoding = param1.getMimeType();
                this.mimeType = param1.getHttpVersion();
            }
        }
        if ((v7 = param1.getETagField()) != null) {
            this.httpFields.addField(v7);
        }
        if (!param4) return;
        HttpFieldHeader v8 = param1.getContentLengthField();
        if (v8 == null) return;
        this.httpFields.addField(v8);
    }

    public static void setResponseHeaders(HttpServletResponse param0, Resource param1, long param2, boolean param4) {
        String v8;
        String v7;
        long v5 = param1.getPath().getSize();
        if (v5 >= 0L) {
            param0.setDateHeader(HttpHeader.LAST_MODIFIED.getHeaderName(), v5);
        }
        if (param2 == -2L) {
            param2 = param1.getContentLength();
        }
        if (param2 > -1L) {
            if (param2 < Integer.MAX_VALUE) {
                param0.setContentLength((int)param2);
            } else {
                param0.setHeader(HttpHeader.CONTENT_LENGTH.getHeaderName(), Long.toString(param2));
            }
        }
        if ((v7 = param1.getContentType()) != null && param0.getContentType() == null) {
            param0.setContentType(v7);
        }
        if ((v8 = param1.getRealPath()) != null) {
            param0.setHeader(HttpHeader.CONTENT_ENCODING.getHeaderName(), v8);
        }
        if (!param4) return;
        String v9 = param1.getContentLengthText();
        if (v9 == null) return;
        param0.setHeader(HttpHeader.ETAG.getHeaderName(), v9);
    }

    public static HttpServletResponse unwrapHttpServletResponse(ServletResponse param0) {
        if (param0 instanceof HttpServletResponseWrapper) {
            return (HttpServletResponseWrapper)param0;
        }
        if (param0 instanceof ServletResponseWrapper) {
            return HttpResponse2.unwrapHttpServletResponse(((ServletResponseWrapper)param0).getResponse());
        }
        return (HttpServletResponse)param0;
    }

    private static enum EncodingState {
        NOT_SET,
        INFERRED,
        SET_LOCALE,
        SET_CONTENT_TYPE,
        SET_CHARACTER_ENCODING;

    }

    public static enum OutputType {
        NONE,
        STREAM,
        WRITER;

    }
}

