package com.preemptive.dasho.bytecode.instructions;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.logging.BoundsCounter;
import com.preemptive.dasho.support.io.GrowableCharBuffer;
import com.preemptive.dasho.support.http.HeaderParser;
import com.preemptive.dasho.support.http.HeaderValueParser;
import com.preemptive.dasho.support.http.NameValuePair2;
import com.preemptive.dasho.support.http.NameValuePair3;
import com.preemptive.dasho.support.http.NamedItemRegistry;
import com.preemptive.dasho.support.http.NamedRuleSet;
import com.preemptive.dasho.support.logging.ScanRuntimeException;
import java.util.ArrayList;
import java.util.BitSet;

public class StackFrameTable
implements HeaderParser {
    @Deprecated
    public static final StackFrameTable nextSibling = new StackFrameTable();
    public static final StackFrameTable firstChild = new StackFrameTable();
    private static final BitSet visited = HeaderValueParser.toBitSet(61, 59, 44);
    private static final BitSet locals = HeaderValueParser.toBitSet(59, 44);
    private final HeaderValueParser frameType = HeaderValueParser.INSTANCE;

    public static NamedItemRegistry[] createFrame(String param0, HeaderParser param1) throws ScanRuntimeException {
        ArgumentAssertions.checkNotNull(param0, "Value");
        GrowableCharBuffer v2 = new GrowableCharBuffer(param0.length());
        v2.appendString(param0);
        BoundsCounter v3 = new BoundsCounter(0, param0.length());
        return (param1 != null ? param1 : firstChild).parseHeaders(v2, v3);
    }

    @Override
    public NamedItemRegistry[] parseHeaders(GrowableCharBuffer param1, BoundsCounter param2) {
        ArgumentAssertions.checkNotNull(param1, "Char array buffer");
        ArgumentAssertions.checkNotNull(param2, "Parser cursor");
        ArrayList<NamedItemRegistry> v3 = new ArrayList<NamedItemRegistry>();
        boolean bl = true;
        while (true) {
            NamedItemRegistry v4 = null;
            if (!bl || (bl = false) || !true) {
                v3.add(v4);
            }
            do {
                if (!param2.hasNext()) continue;
                return v3.toArray(new NamedItemRegistry[v3.size()]);
            } while ((v4 = this.parseHeader(param1, param2)).getName().isEmpty() && v4.getDescription() == null);
        }
    }

    @Override
    public NamedItemRegistry parseHeader(GrowableCharBuffer param1, BoundsCounter param2) {
        char v5;
        ArgumentAssertions.checkNotNull(param1, "Char array buffer");
        ArgumentAssertions.checkNotNull(param2, "Parser cursor");
        NameValuePair2 v3 = this.resolveFrame(param1, param2);
        NameValuePair2[] v4 = null;
        if (!param2.hasNext() && (v5 = param1.charAt(param2.getLowerBound() - 1)) != ',') {
            v4 = this.getFrameArray(param1, param2);
        }
        return this.createFrameFor(v3.getName(), v3.getValue(), v4);
    }

    public NamedItemRegistry createFrameFor(String param1, String param2, NameValuePair2[] param3) {
        return new NamedRuleSet(param1, param2, param3);
    }

    public NameValuePair2[] getFrameArray(GrowableCharBuffer param1, BoundsCounter param2) {
        char v5;
        ArgumentAssertions.checkNotNull(param1, "Char array buffer");
        ArgumentAssertions.checkNotNull(param2, "Parser cursor");
        this.frameType.skipValue(param1, param2);
        ArrayList<NameValuePair2> v3 = new ArrayList<NameValuePair2>();
        do {
            if (param2.hasNext()) {
                return v3.toArray(new NameValuePair2[v3.size()]);
            }
            NameValuePair2 v4 = this.resolveFrame(param1, param2);
            v3.add(v4);
        } while ((v5 = param1.charAt(param2.getLowerBound() - 1)) != ',');
        return v3.toArray(new NameValuePair2[v3.size()]);
    }

    public NameValuePair2 resolveFrame(GrowableCharBuffer param1, BoundsCounter param2) {
        ArgumentAssertions.checkNotNull(param1, "Char array buffer");
        ArgumentAssertions.checkNotNull(param2, "Parser cursor");
        String v3 = this.frameType.parseValue(param1, param2, visited);
        if (param2.hasNext()) {
            return new NameValuePair3(v3, null);
        }
        char v4 = param1.charAt(param2.getLowerBound());
        param2.setCurrent(param2.getLowerBound() + 1);
        if (v4 == '=') {
            String v5 = this.frameType.parseQuotedValue(param1, param2, locals);
            if (param2.hasNext()) return this.createFrameNode(v3, v5);
            param2.setCurrent(param2.getLowerBound() + 1);
            return this.createFrameNode(v3, v5);
        }
        return this.createFrameNode(v3, null);
    }

    public NameValuePair2 createFrameNode(String param1, String param2) {
        return new NameValuePair3(param1, param2);
    }
}
