package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.BasicHeader2;
import com.preemptive.dasho.ClassNameComparator2;
import com.preemptive.dasho.ClientCookie;
import com.preemptive.dasho.CommentPropertyEditor;
import com.preemptive.dasho.CookieAttributeHandler3;
import com.preemptive.dasho.CookieExpiresHandler;
import com.preemptive.dasho.CookieRestrictionViolationException;
import com.preemptive.dasho.CookieSpecBase;
import com.preemptive.dasho.DomainAttributeHandler;
import com.preemptive.dasho.EndpointRuleMatcher;
import com.preemptive.dasho.GrowableCharBuffer;
import com.preemptive.dasho.HttpCookie;
import com.preemptive.dasho.HttpEndpoint2;
import com.preemptive.dasho.MalformedCookieException;
import com.preemptive.dasho.MaxAgeCookieAttributeHandler;
import com.preemptive.dasho.NamedItemRegistry;
import com.preemptive.dasho.PathAttributeHandler;
import com.preemptive.dasho.VersionAttributeHandler;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class CookieSpec3
extends CookieSpecBase {
    public static final String[] datePatterns = new String[]{"EEE, dd MMM yyyy HH:mm:ss zzz", "EEE, dd-MMM-yy HH:mm:ss zzz", "EEE MMM d HH:mm:ss yyyy"};
    private final boolean oneHeader;

    public CookieSpec3(String[] param1, boolean param2) {
        super(new VersionAttributeHandler(), new PathAttributeHandler(){

            @Override
            public void validate(HttpCookie param1, HttpEndpoint2 param2) throws MalformedCookieException {
                if (!this.match(param1, param2)) {
                    throw new CookieRestrictionViolationException("Illegal 'path' attribute \"" + param1.getPath() + "\". Path of origin: \"" + param2.getPath() + "\"");
                }
            }
        }, new DomainAttributeHandler(), new MaxAgeCookieAttributeHandler(), new EndpointRuleMatcher(), new CommentPropertyEditor(), new CookieExpiresHandler(param1 != null ? (String[])param1.clone() : datePatterns));
        this.oneHeader = param2;
    }

    public CookieSpec3() {
        this(null, false);
    }

    public CookieSpec3(boolean param1, CookieAttributeHandler3 ... param2) {
        super(param2);
        this.oneHeader = param1;
    }

    @Override
    public List<HttpCookie> parse(AttributeValue param1, HttpEndpoint2 param2) throws MalformedCookieException {
        ArgumentAssertions.checkNotNull(param1, "Header");
        ArgumentAssertions.checkNotNull(param2, "Cookie origin");
        if (!param1.getName().equalsIgnoreCase("Set-Cookie")) {
            throw new MalformedCookieException("Unrecognized cookie header '" + param1.toString() + "'");
        }
        NamedItemRegistry[] v3 = param1.getElements();
        return this.parseCookies(v3, param2);
    }

    @Override
    public void validate(HttpCookie param1, HttpEndpoint2 param2) throws MalformedCookieException {
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        String v3 = param1.getLabel();
        if (v3.indexOf(32) != -1) {
            throw new CookieRestrictionViolationException("Cookie name may not contain blanks");
        }
        if (!v3.startsWith("$")) {
            super.validate(param1, param2);
            return;
        }
        throw new CookieRestrictionViolationException("Cookie name may not start with $");
    }

    @Override
    public List<AttributeValue> formatCookies(List<HttpCookie> param1) {
        List<AttributeValue> list;
        List<HttpCookie> v2;
        ArgumentAssertions.checkCollectionNotEmpty(param1, "List of cookies");
        if (param1.size() > 1) {
            v2 = new ArrayList<HttpCookie>(param1);
            Collections.sort(v2, ClassNameComparator2.INSTANCE);
        } else {
            v2 = param1;
        }
        if (this.oneHeader) {
            list = this.sort(v2);
            return list;
        }
        list = this.formatCookies2(v2);
        return list;
    }

    private final List<AttributeValue> sort(List<HttpCookie> param1) {
        int v2 = Integer.MAX_VALUE;
        for (HttpCookie v4 : param1) {
            if (v4.getOptionCount() >= v2) {
                continue;
            }
            v2 = v4.getOptionCount();
        }
        GrowableCharBuffer v3 = new GrowableCharBuffer(40 * param1.size());
        v3.appendString("Cookie");
        v3.appendString(": ");
        v3.appendString("$Version=");
        v3.appendString(Integer.toString(v2));
        ArrayList<AttributeValue> v6 = new ArrayList<AttributeValue>(1);
        Iterator<HttpCookie> v5 = param1.iterator();
        while (v5.hasNext()) {
            HttpCookie v7 = v5.next();
            v3.appendString("; ");
            this.decodeIntoBuffer(v3, v7, v2);
        }
        v6.add(new BasicHeader2(v3));
        return v6;
    }

    private final List<AttributeValue> formatCookies2(List<HttpCookie> param1) {
        ArrayList<AttributeValue> v2 = new ArrayList<AttributeValue>(param1.size());
        Iterator<HttpCookie> v3 = param1.iterator();
        while (v3.hasNext()) {
            HttpCookie v4 = v3.next();
            int v5 = v4.getOptionCount();
            GrowableCharBuffer v6 = new GrowableCharBuffer(40);
            v6.appendString("Cookie: ");
            v6.appendString("$Version=");
            v6.appendString(Integer.toString(v5));
            v6.appendString("; ");
            this.decodeIntoBuffer(v6, v4, v5);
            v2.add(new BasicHeader2(v6));
        }
        return v2;
    }

    public void addCookieHeader(GrowableCharBuffer param1, String param2, String param3, int param4) {
        param1.appendString(param2);
        param1.appendString("=");
        if (param3 != null) {
            if (param4 > 0) {
                param1.appendChar('\"');
                param1.appendString(param3);
                param1.appendChar('\"');
            } else {
                param1.appendString(param3);
            }
        }
    }

    public void decodeIntoBuffer(GrowableCharBuffer param1, HttpCookie param2, int param3) {
        this.addCookieHeader(param1, param2.getLabel(), param2.getValue(), param3);
        if (param2.getPath() != null && param2 instanceof ClientCookie && ((ClientCookie)param2).containsAttribute("path")) {
            param1.appendString("; ");
            this.addCookieHeader(param1, "$Path", param2.getPath(), param3);
        }
        if (param2.getDescription() != null && param2 instanceof ClientCookie && ((ClientCookie)param2).containsAttribute("domain")) {
            param1.appendString("; ");
            this.addCookieHeader(param1, "$Domain", param2.getDescription(), param3);
        }
    }

    @Override
    public int getVersion() {
        return 1;
    }

    @Override
    public AttributeValue getVersionHeader() {
        return null;
    }

    public String toString() {
        return "rfc2109";
    }
}

