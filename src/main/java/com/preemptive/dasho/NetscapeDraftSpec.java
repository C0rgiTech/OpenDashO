package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.BasicHeader2;
import com.preemptive.dasho.BoundsCounter;
import com.preemptive.dasho.CommentPropertyEditor;
import com.preemptive.dasho.CookieAttributeHandler3;
import com.preemptive.dasho.CookieExpiresHandler;
import com.preemptive.dasho.CookieSpecBase;
import com.preemptive.dasho.DefaultHeaderValueParser;
import com.preemptive.dasho.DomainAttributeHandler2;
import com.preemptive.dasho.EndpointRuleMatcher;
import com.preemptive.dasho.FormattedHeader;
import com.preemptive.dasho.GrowableCharBuffer;
import com.preemptive.dasho.HttpCookie;
import com.preemptive.dasho.HttpEndpoint2;
import com.preemptive.dasho.MalformedCookieException;
import com.preemptive.dasho.NamedItemRegistry;
import com.preemptive.dasho.PathAttributeHandler;
import java.util.ArrayList;
import java.util.List;

public class NetscapeDraftSpec
extends CookieSpecBase {
    public NetscapeDraftSpec(String[] param1) {
        super(createAttributeHandlers(param1));
    }

    private static CookieAttributeHandler3[] createAttributeHandlers(String[] param1) {
        String[] stringArray;
        CookieAttributeHandler3[] cookieAttributeHandler3Array = new CookieAttributeHandler3[5];
        cookieAttributeHandler3Array[0] = new PathAttributeHandler();
        cookieAttributeHandler3Array[1] = new DomainAttributeHandler2();
        cookieAttributeHandler3Array[2] = new EndpointRuleMatcher();
        cookieAttributeHandler3Array[3] = new CommentPropertyEditor();
        if (param1 != null) {
            stringArray = (String[])param1.clone();
        } else {
            String[] stringArray2 = new String[1];
            stringArray = stringArray2;
            stringArray2[0] = "EEE, dd-MMM-yy HH:mm:ss z";
        }
        cookieAttributeHandler3Array[4] = new CookieExpiresHandler(stringArray);
        return cookieAttributeHandler3Array;
    }

    public NetscapeDraftSpec(CookieAttributeHandler3 ... param1) {
        super(param1);
    }

    public NetscapeDraftSpec() {
        this((String[])null);
    }

    @Override
    public List<HttpCookie> parse(AttributeValue param1, HttpEndpoint2 param2) throws MalformedCookieException {
        BoundsCounter v5;
        GrowableCharBuffer v4;
        ArgumentAssertions.checkNotNull(param1, "Header");
        ArgumentAssertions.checkNotNull(param2, "Cookie origin");
        if (!param1.getName().equalsIgnoreCase("Set-Cookie")) {
            throw new MalformedCookieException("Unrecognized cookie header '" + param1.toString() + "'");
        }
        DefaultHeaderValueParser v3 = DefaultHeaderValueParser.elementParser;
        if (param1 instanceof FormattedHeader) {
            v4 = ((FormattedHeader)param1).getBuffer();
            v5 = new BoundsCounter(((FormattedHeader)param1).getValuePos(), v4.length());
            return this.parseCookies(new NamedItemRegistry[]{v3.parseHeader(v4, v5)}, param2);
        } else {
            String v6 = param1.getValue();
            if (v6 == null) {
                throw new MalformedCookieException("Header value is null");
            }
            v4 = new GrowableCharBuffer(v6.length());
            v4.appendString(v6);
            v5 = new BoundsCounter(0, v4.length());
        }
        return this.parseCookies(new NamedItemRegistry[]{v3.parseHeader(v4, v5)}, param2);
    }

    @Override
    public List<AttributeValue> formatCookies(List<HttpCookie> param1) {
        ArgumentAssertions.checkCollectionNotEmpty(param1, "List of cookies");
        GrowableCharBuffer v2 = new GrowableCharBuffer(20 * param1.size());
        v2.appendString("Cookie");
        v2.appendString(": ");
        for (int v32 = 0; v32 < param1.size(); ++v32) {
            HttpCookie v4 = param1.get(v32);
            if (v32 > 0) {
                v2.appendString("; ");
            }
            v2.appendString(v4.getLabel());
            String v5 = v4.getValue();
            if (v5 == null) continue;
            v2.appendString("=");
            v2.appendString(v5);
        }
        ArrayList<AttributeValue> v6 = new ArrayList<AttributeValue>();
        v6.add(new BasicHeader2(v2));
        return v6;
    }

    @Override
    public int getVersion() {
        return 0;
    }

    @Override
    public AttributeValue getVersionHeader() {
        return null;
    }

    public String toString() {
        return "netscape";
    }
}

