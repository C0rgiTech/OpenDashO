package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.logging.BoundsCounter;
import com.preemptive.dasho.support.io.GrowableCharBuffer;
import com.preemptive.dasho.support.http.HeaderValueParser;
import com.preemptive.dasho.support.http.NameValuePair2;
import com.preemptive.dasho.support.http.NameValuePair3;
import com.preemptive.dasho.support.http.NamedItemRegistry;
import com.preemptive.dasho.support.http.NamedRuleSet;
import com.preemptive.dasho.support.logging.ScanRuntimeException;
import java.util.ArrayList;
import java.util.BitSet;

public class DefaultHeaderValueParser {
    public static final DefaultHeaderValueParser elementParser = new DefaultHeaderValueParser();
    private static final BitSet headerDelimiters = HeaderValueParser.toBitSet(61, 59);
    private static final BitSet elementDelimiters = HeaderValueParser.toBitSet(59);
    private final HeaderValueParser lineParser = HeaderValueParser.INSTANCE;

    public NamedItemRegistry parseHeader(GrowableCharBuffer param1, BoundsCounter param2) throws ScanRuntimeException {
        ArgumentAssertions.checkNotNull(param1, "Char array buffer");
        ArgumentAssertions.checkNotNull(param2, "Parser cursor");
        NameValuePair2 v3 = this.parseHeaderElement(param1, param2);
        ArrayList<NameValuePair2> v4 = new ArrayList<NameValuePair2>();
        while (!param2.hasNext()) {
            NameValuePair2 v5 = this.parseHeaderElement(param1, param2);
            v4.add(v5);
        }
        return new NamedRuleSet(v3.getName(), v3.getValue(), v4.toArray(new NameValuePair2[v4.size()]));
    }

    private final NameValuePair2 parseHeaderElement(GrowableCharBuffer param1, BoundsCounter param2) {
        String v3 = this.lineParser.parseValue(param1, param2, headerDelimiters);
        if (param2.hasNext()) {
            return new NameValuePair3(v3, null);
        }
        char v4 = param1.charAt(param2.getLowerBound());
        param2.setCurrent(param2.getLowerBound() + 1);
        if (v4 != '=') {
            return new NameValuePair3(v3, null);
        }
        String v5 = this.lineParser.parseValue(param1, param2, elementDelimiters);
        if (!param2.hasNext()) {
            param2.setCurrent(param2.getLowerBound() + 1);
        }
        return new NameValuePair3(v3, v5);
    }
}
