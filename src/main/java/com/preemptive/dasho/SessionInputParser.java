package com.preemptive.dasho;

import com.preemptive.dasho.AbstractElement;
import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.GrowableCharBuffer;
import com.preemptive.dasho.HttpVersionParser;
import com.preemptive.dasho.MessageConstraints;
import com.preemptive.dasho.MessageReader;
import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.ResourceArchive;
import com.preemptive.dasho.ScanRuntimeException;
import com.preemptive.dasho.SessionInputBuffer;
import com.preemptive.dasho.TextFragmentParser;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public abstract class SessionInputParser<T extends ResourceArchive>
implements MessageReader<T> {
    private final SessionInputBuffer buffer;
    private final MessageConstraints selector;
    private final List<GrowableCharBuffer> queue;
    public final TextFragmentParser endPoint;
    private int state;
    private T currentState;

    public SessionInputParser(SessionInputBuffer param1, TextFragmentParser param2, MessageConstraints param3) {
        this.buffer = ArgumentAssertions.checkNotNull(param1, "Session input buffer");
        this.endPoint = param2 != null ? param2 : HttpVersionParser.INSTANCE;
        this.selector = param3 != null ? param3 : MessageConstraints.DEFAULT;
        this.queue = new ArrayList<GrowableCharBuffer>();
        this.state = 0;
    }

    public static AttributeValue[] parse(SessionInputBuffer param0, int param1, int param2, TextFragmentParser param3) throws ParseException, IOException {
        ArrayList<GrowableCharBuffer> v4 = new ArrayList<GrowableCharBuffer>();
        return SessionInputParser.parseChunk(param0, param1, param2, param3 != null ? param3 : HttpVersionParser.INSTANCE, v4);
    }

    /*
     * Exception decompiling
     */
    public static AttributeValue[] parseChunk(SessionInputBuffer param0, int param1, int param2, TextFragmentParser param3, List<GrowableCharBuffer> param4) throws ParseException, IOException {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: CONTINUE without a while class org.benf.cfr.reader.bytecode.analysis.parse.statement.AnonBreakTarget
         *     at org.benf.cfr.reader.bytecode.analysis.parse.statement.GotoStatement.getTargetStartBlock(GotoStatement.java:102)
         *     at org.benf.cfr.reader.bytecode.analysis.parse.statement.GotoStatement.getStructuredStatement(GotoStatement.java:116)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op03SimpleStatement.getStructuredStatementPlaceHolder(Op03SimpleStatement.java:550)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op03SimpleStatement.createInitialStructuredBlock(Op03SimpleStatement.java:727)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:850)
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
        // NOTE(deobf): control flow reconstructed from a/wnn.i; branch order approximated.
        ArgumentAssertions.checkNotNull(param0, "Session input buffer");
        int v5 = param2 - param1;
        AttributeValue[] v6 = new AttributeValue[v5];
        for (int v7 = 0; v7 < v5; ++v7) {
            GrowableCharBuffer v8 = param4.get(v7);
            if (v8.length() > param1) {
                throw new ParseException("Maximum line length limit exceeded");
            }
            v6[v7] = param3.getVersionCharSequence(v8);
        }
        return v6;
    }

    public abstract T retryRequestBridge(SessionInputBuffer var1) throws IOException, ParseException, ScanRuntimeException;

    @Override
    public T getCurrentState() throws IOException, ParseException {
        int v1 = this.state;
        switch (v1) {
            default: {
                throw new IllegalStateException("Inconsistent parser state");
            }
            case 0: {
                try {
                    SessionInputParser sessionInputParser = this;
                    sessionInputParser.currentState = sessionInputParser.retryRequestBridge(sessionInputParser.buffer);
                }
                catch (ScanRuntimeException v2) {
                    throw new AbstractElement(v2.getMessage(), v2);
                }
                this.state = 1;
                break;
            }
            case 1: 
        }
        AttributeValue[] v2 = SessionInputParser.parseChunk(this.buffer, this.selector.getMaxHeaderCount(), this.selector.getMaxLineLength(), this.endPoint, this.queue);
        this.currentState.setHeaders(v2);
        T v3 = this.currentState;
        this.currentState = null;
        this.queue.clear();
        this.state = 0;
        return v3;
    }
}

