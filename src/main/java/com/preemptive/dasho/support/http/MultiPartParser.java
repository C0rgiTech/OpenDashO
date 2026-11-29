package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.io.ByteBufferUtil;
import com.preemptive.dasho.project.rules.BytePattern;
import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.http.server.ResourceLoader;
import com.preemptive.dasho.support.io.StringBuilderWriter;
import com.preemptive.dasho.support.collections.TokenTable;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.EnumSet;

public class MultiPartParser {
    public static final Logger LOG = ResourceLoader.getLogger(MultiPartParser.class);
    private static final EnumSet<ParserState> DELIMITER_STATES = EnumSet.of(ParserState.DELIMITER, ParserState.DELIMITER_CLOSE, ParserState.DELIMITER_PADDING);
    private final boolean debug = LOG.isDebugEnabled();
    private final MultiPartHandler handler;
    private final BytePattern contentBuffer;
    private String boundary;
    private String fieldName;
    private ParserState state = ParserState.PREAMBLE;
    private FieldType fieldType = FieldType.FIELD;
    private int maxFieldLength = 2;
    private boolean endOfLine;
    private ByteBuffer buffer;
    private final StringBuilderWriter nameBuilder = new StringBuilderWriter();
    private int stringLength;
    private int contentLength = -1;

    public MultiPartParser(MultiPartHandler param1, String param2) {
        this.handler = param1;
        String v3 = "\r\n--" + param2;
        this.buffer = ByteBuffer.wrap(v3.getBytes(StandardCharsets.US_ASCII));
        this.contentBuffer = BytePattern.compile(this.buffer.array());
    }

    public ParserState getState() {
        return this.state;
    }

    private static boolean hasContent(ByteBuffer param0) {
        return ByteBufferUtil.isEmpty(param0);
    }

   private final TokenTable.TokenInfo parseNextToken(ByteBuffer param1) {
      int v2 = param1.get();
      var v3 = TokenTable.TOKENS[255 & v2];
      switch (v3.getType()) {
         case CNTL:
            throw new MultiPartParser.MultiPartParseException(this.state, v3, param1);
         case bField2:
            this.endOfLine = false;
            break;
         case bField:
            if (this.endOfLine) {
               throw new HttpException("Bad EOL");
            }

            this.endOfLine = true;
            return null;
         case ALPHA:
         case DIGIT:
         case TCHAR:
         case VCHAR:
         case HTAB:
         case SPACE:
         case OTEXT:
         case COLON:
            if (this.endOfLine) {
               throw new HttpException("Bad EOL");
            }
      }

      return v3;
   }

    private final void setString(String param1) {
        this.nameBuilder.reset();
        this.nameBuilder.writeString(param1);
        this.stringLength = param1.length();
    }

    private final String consumeString() {
        String v1 = this.nameBuilder.toString();
        if (v1.length() > this.stringLength) {
            v1 = v1.substring(0, this.stringLength);
        }
        this.nameBuilder.reset();
        this.stringLength = -1;
        return v1;
    }

    public boolean parse(ByteBuffer param1, boolean param2) {
        boolean v3 = false;
        block8: while (true) {
            if (v3 || !ByteBufferUtil.isEmpty(param1)) {
                if (!param2) return v3;
                if (!ByteBufferUtil.hasArray(param1)) return v3;
                if (this.state == ParserState.EPILOGUE) {
                    this.state = ParserState.END;
                    if (!LOG.isDebugEnabled()) return this.handler.isFormField();
                    LOG.debug("messageComplete {}", this);
                    return this.handler.isFormField();
                }
                if (LOG.isDebugEnabled()) {
                    LOG.debug("earlyEOF {}", this);
                }
                this.handler.finishPart();
                return true;
            }
            switch (this.state) {
                case PREAMBLE: {
                    this.fillBuffer(param1);
                    continue block8;
                }
                default: {
                    throw new IllegalStateException();
                }
                case END: {
                    v3 = true;
                    continue block8;
                }
                case FIRST_OCTETS:
                case OCTETS: {
                    v3 = this.parseMultipart(param1);
                    continue block8;
                }
                case EPILOGUE: {
                    ByteBufferUtil.rewind(param1);
                    continue block8;
                }
                case DELIMITER:
                case DELIMITER_PADDING:
                case DELIMITER_CLOSE: {
                    this.compactBuffer(param1);
                    continue block8;
                }
                case BODY_PART:
            }
            v3 = this.parseField(param1);
        }
    }

    private final void fillBuffer(ByteBuffer param1) {
        int v2 = 0;
        if (LOG.isDebugEnabled()) {
            LOG.debug("parsePreamble({})", ByteBufferUtil.toAsciiString(param1));
        }
        if (this.maxFieldLength > 0) {
            v2 = this.contentBuffer.matchPartial(param1.array(), param1.arrayOffset() + param1.position(), param1.remaining(), this.maxFieldLength);
            if (v2 > 0) {
                if (v2 != this.contentBuffer.patternLength()) {
                    this.maxFieldLength = v2;
                    ByteBufferUtil.rewind(param1);
                    return;
                }
                param1.position(param1.position() + v2 - this.maxFieldLength);
                this.maxFieldLength = 0;
                this.setState(ParserState.DELIMITER);
                return;
            }
            this.maxFieldLength = 0;
        }
        if ((v2 = this.contentBuffer.indexOf(param1.array(), param1.arrayOffset() + param1.position(), param1.remaining())) >= 0) {
            param1.position(v2 - param1.arrayOffset() + this.contentBuffer.patternLength());
            this.setState(ParserState.DELIMITER);
            return;
        }
        this.maxFieldLength = this.contentBuffer.lastIndexOf(param1.array(), param1.arrayOffset() + param1.position(), param1.remaining());
        ByteBufferUtil.rewind(param1);
    }

    private final void compactBuffer(ByteBuffer param1) {
        TokenTable.TokenInfo v2 = null;
        boolean bl = true;
        do {
            block11: {
                block10: {
                    if (!bl || (bl = false)) break block10;
                    if (!LOG.isDebugEnabled()) break block11;
                    LOG.debug("parseDelimiter({})", ByteBufferUtil.toAsciiString(param1));
                    if (true) break block11;
                }
                switch (this.state) {
                    default: {
                        break;
                    }
                    case DELIMITER: {
                        if (v2.getChar() == '-') {
                            this.setState(ParserState.DELIMITER_CLOSE);
                            break;
                        }
                        this.setState(ParserState.DELIMITER_PADDING);
                        break;
                    }
                    case DELIMITER_CLOSE: {
                        if (v2.getChar() == '-') {
                            this.setState(ParserState.EPILOGUE);
                            return;
                        }
                        this.setState(ParserState.DELIMITER_PADDING);
                    }
                }
            }
            if (!DELIMITER_STATES.contains((Object)this.state) || !MultiPartParser.hasContent(param1)) {
                return;
            }
            v2 = this.parseNextToken(param1);
            if (v2 != null) continue;
            return;
        } while (v2.getType() != TokenTable.TokenType.bField2);
        this.setState(ParserState.BODY_PART);
        if (LOG.isDebugEnabled()) {
            LOG.debug("startPart {}", this);
        }
        this.handler.closePart();
    }

    /*
     * Exception decompiling
     */
    public boolean parseField(ByteBuffer param1) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         *
         * org.benf.cfr.reader.util.ConfusedCFRException: Extractable last case doesn't follow previous, and can't clone.
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op3rewriters.SwitchReplacer.examineSwitchContiguity(SwitchReplacer.java:611)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op3rewriters.SwitchReplacer.replaceRawSwitches(SwitchReplacer.java:94)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:517)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        // NOTE(deobf): control flow reconstructed from a/bgg.h(ByteBuffer)Z; branch order approximated.
        if (this.debug) {
            LOG.debug("parseMimePartHeaders({})", new Object[]{param1});
        }
        while (this.state == ParserState.BODY_PART) {
            if (!hasContent(param1)) {
                return false;
            }
            TokenTable.TokenInfo v2 = this.parseNextToken(param1);
            if (v2 == null) {
                return false;
            }
            if (this.stringLength > 998) {
                throw new IllegalStateException("Header Line Exceeded Max Length");
            }
            switch (this.fieldType) {
                case FIELD: {
                    if (v2.getType() == TokenTable.TokenType.bField2) {
                        this.reset();
                        break;
                    }
                    if (v2.getType() == TokenTable.TokenType.bField) {
                        throw new MultiPartParseException(this.state, v2, param1);
                    }
                    this.nameBuilder.reset();
                    this.nameBuilder.buffer.append(v2.getChar());
                    this.stringLength = 1;
                    this.setFieldType(FieldType.IN_NAME);
                    break;
                }
                case IN_NAME: {
                    if (v2.getType() == TokenTable.TokenType.COLON) {
                        this.setString(this.consumeString());
                        this.setFieldType(FieldType.AFTER_NAME);
                        break;
                    }
                    if (v2.getType() == TokenTable.TokenType.bField2 || v2.getType() == TokenTable.TokenType.bField) {
                        if (LOG.isDebugEnabled()) {
                            LOG.debug("Line Feed in Name {}", new Object[]{this.nameBuilder});
                        }
                        this.reset();
                        this.setFieldType(FieldType.FIELD);
                        break;
                    }
                    this.nameBuilder.buffer.append(v2.getChar());
                    this.stringLength = this.nameBuilder.length();
                    break;
                }
                case AFTER_NAME: {
                    if (v2.getType() == TokenTable.TokenType.bField2) {
                        this.reset();
                        break;
                    }
                    if (v2.getType() == TokenTable.TokenType.SPACE) {
                        break;
                    }
                    this.nameBuilder.reset();
                    this.nameBuilder.buffer.append(v2.getChar());
                    this.setFieldType(FieldType.VALUE);
                    break;
                }
                case VALUE: {
                    if (v2.getType() == TokenTable.TokenType.bField) {
                        this.setFieldType(FieldType.IN_VALUE);
                        break;
                    }
                    this.nameBuilder.buffer.append(v2.getChar());
                    this.setFieldType(FieldType.IN_VALUE);
                    break;
                }
                case IN_VALUE: {
                    if (v2.getType() != TokenTable.TokenType.bField2) {
                        this.nameBuilder.buffer.append(v2.getChar());
                        break;
                    }
                    this.setString(this.consumeString());
                    this.nameBuilder.reset();
                    this.fieldName = null;
                    this.stringLength = -1;
                    this.contentLength = -1;
                    this.setFieldType(FieldType.FIELD);
                    this.handler.setContentDisposition(this.fieldName, this.boundary);
                    return true;
                }
                default: {
                    throw new IllegalStateException(this.state.toString());
                }
            }
        }
        return false;
    }

    private final void reset() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("parsedField:  _fieldName={} _fieldValue={} {}", this.boundary, this.fieldName, this);
        }
        if (this.boundary != null && this.fieldName != null) {
            this.handler.setContentDisposition(this.boundary, this.fieldName);
        }
        this.fieldName = null;
        this.boundary = null;
    }

    public boolean parseMultipart(ByteBuffer param1) {
        ByteBuffer v3;
        int v2 = 0;
        if (LOG.isDebugEnabled()) {
            LOG.debug("parseOctetContent({})", ByteBufferUtil.toAsciiString(param1));
        }
        if (this.maxFieldLength > 0) {
            v2 = this.contentBuffer.matchPartial(param1.array(), param1.arrayOffset() + param1.position(), param1.remaining(), this.maxFieldLength);
            if (v2 > 0) {
                if (v2 != this.contentBuffer.patternLength()) {
                    this.maxFieldLength = v2;
                    ByteBufferUtil.rewind(param1);
                    return false;
                }
                param1.position(param1.position() + this.contentBuffer.patternLength() - this.maxFieldLength);
                this.setState(ParserState.DELIMITER);
                this.maxFieldLength = 0;
                if (!LOG.isDebugEnabled()) return this.handler.handleContent(ByteBufferUtil.EMPTY_BUFFER, true);
                LOG.debug("Content={}, Last={} {}", ByteBufferUtil.toAsciiString(ByteBufferUtil.EMPTY_BUFFER), true, this);
                return this.handler.handleContent(ByteBufferUtil.EMPTY_BUFFER, true);
            }
            v3 = this.buffer.slice();
            if (this.state == ParserState.FIRST_OCTETS) {
                this.setState(ParserState.OCTETS);
                v3.position(2);
            }
            v3.limit(this.maxFieldLength);
            this.maxFieldLength = 0;
            if (LOG.isDebugEnabled()) {
                LOG.debug("Content={}, Last={} {}", ByteBufferUtil.toAsciiString(v3), false, this);
            }
            if (this.handler.handleContent(v3, false)) {
                return true;
            }
        }
        if ((v2 = this.contentBuffer.indexOf(param1.array(), param1.arrayOffset() + param1.position(), param1.remaining())) >= 0) {
            v3 = param1.slice();
            v3.limit(v2 - param1.arrayOffset() - param1.position());
            param1.position(v2 - param1.arrayOffset() + this.contentBuffer.patternLength());
            this.setState(ParserState.DELIMITER);
            if (!LOG.isDebugEnabled()) return this.handler.handleContent(v3, true);
            LOG.debug("Content={}, Last={} {}", ByteBufferUtil.toAsciiString(v3), true, this);
            return this.handler.handleContent(v3, true);
        }
        this.maxFieldLength = this.contentBuffer.lastIndexOf(param1.array(), param1.arrayOffset() + param1.position(), param1.remaining());
        if (this.maxFieldLength > 0) {
            v3 = param1.slice();
            v3.limit(v3.limit() - this.maxFieldLength);
            if (LOG.isDebugEnabled()) {
                LOG.debug("Content={}, Last={} {}", ByteBufferUtil.toAsciiString(v3), false, this);
            }
            ByteBufferUtil.rewind(param1);
            return this.handler.handleContent(v3, false);
        }
        v3 = param1.slice();
        if (LOG.isDebugEnabled()) {
            LOG.debug("Content={}, Last={} {}", ByteBufferUtil.toAsciiString(v3), false, this);
        }
        ByteBufferUtil.rewind(param1);
        return this.handler.handleContent(v3, false);
    }

    private final void setState(ParserState param1) {
        if (this.debug) {
            LOG.debug("{} --> {}", new Object[]{this.state, param1});
        }
        this.state = param1;
    }

    private final void setFieldType(FieldType param1) {
        if (this.debug) {
            LOG.debug("{}:{} --> {}", new Object[]{this.state, this.fieldType, param1});
        }
        this.fieldType = param1;
    }

    public String toString() {
        return String.format("%s{s=%s}", new Object[]{this.getClass().getSimpleName(), this.state});
    }

    private static class MultiPartParseException
    extends HttpException {
        private MultiPartParseException(ParserState param1, TokenTable.TokenInfo param2, ByteBuffer param3) {
            super(400, String.format("Illegal character %s", param2));
            if (LOG.isDebugEnabled()) {
                LOG.debug(String.format("Illegal character %s in state=%s for buffer %s", new Object[]{param2, param1, ByteBufferUtil.toAsciiString(param3)}), new Object[0]);
            }
        }

    }

    public static interface MultiPartHandler {
        default public void closePart() {
        }

        default public void setContentDisposition(String param1, String param2) {
        }

        default public boolean isEncoded() {
            return false;
        }

        default public boolean handleContent(ByteBuffer param1, boolean param2) {
            return false;
        }

        default public boolean isFormField() {
            return false;
        }

        default public void finishPart() {
        }
    }

    public static enum ParserState {
        PREAMBLE,
        DELIMITER,
        DELIMITER_PADDING,
        DELIMITER_CLOSE,
        BODY_PART,
        FIRST_OCTETS,
        OCTETS,
        EPILOGUE,
        END;

    }

    public static enum FieldType {
        FIELD,
        IN_NAME,
        AFTER_NAME,
        VALUE,
        IN_VALUE;

    }
}
