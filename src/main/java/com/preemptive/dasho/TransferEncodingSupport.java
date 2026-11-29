package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.BasicHeader2;
import com.preemptive.dasho.ClientCookie;
import com.preemptive.dasho.CommentPropertyEditor;
import com.preemptive.dasho.CommentUrlAttributeHandler;
import com.preemptive.dasho.CookieAttributeHandler;
import com.preemptive.dasho.CookieAttributeHandler3;
import com.preemptive.dasho.CookieExpiresHandler;
import com.preemptive.dasho.CookiePortsAttributeHandler;
import com.preemptive.dasho.CookieRestrictionViolationException;
import com.preemptive.dasho.CookieSessionRecord;
import com.preemptive.dasho.CookieSpec3;
import com.preemptive.dasho.CookieSpecVersionHandler;
import com.preemptive.dasho.CookieVersionAttributeHandler;
import com.preemptive.dasho.DiscardAttributeHandler;
import com.preemptive.dasho.EndpointRuleMatcher;
import com.preemptive.dasho.GrowableCharBuffer;
import com.preemptive.dasho.HttpCookie;
import com.preemptive.dasho.HttpEndpoint2;
import com.preemptive.dasho.MalformedCookieException;
import com.preemptive.dasho.MaxAgeCookieAttributeHandler;
import com.preemptive.dasho.NameValuePair2;
import com.preemptive.dasho.NamedItemRegistry;
import com.preemptive.dasho.PathAttributeHandler;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Locale;

public class TransferEncodingSupport
extends CookieSpec3 {
    public TransferEncodingSupport() {
        this(null, false);
    }

    public TransferEncodingSupport(String[] param1, boolean param2) {
        super(param2, new CookieVersionAttributeHandler(), new PathAttributeHandler(){

            @Override
            public void validate(HttpCookie param1, HttpEndpoint2 param2) throws MalformedCookieException {
                if (!PathAttributeHandler.isPathMatch(param1.getPath(), param2.getPath())) {
                    throw new CookieRestrictionViolationException("Illegal 'path' attribute \"" + param1.getPath() + "\". Path of origin: \"" + param2.getPath() + "\"");
                }
            }
        }, new CookieSpecVersionHandler(), new CookiePortsAttributeHandler(), new MaxAgeCookieAttributeHandler(), new EndpointRuleMatcher(), new CommentPropertyEditor(), new CookieExpiresHandler(param1 != null ? (String[])param1.clone() : datePatterns), new CommentUrlAttributeHandler(), new DiscardAttributeHandler());
    }

    public TransferEncodingSupport(boolean param1, CookieAttributeHandler3 ... param2) {
        super(param1, param2);
    }

    @Override
    public List<HttpCookie> parse(AttributeValue param1, HttpEndpoint2 param2) throws MalformedCookieException {
        ArgumentAssertions.checkNotNull(param1, "Header");
        ArgumentAssertions.checkNotNull(param2, "Cookie origin");
        if (!param1.getName().equalsIgnoreCase("Set-Cookie2")) {
            throw new MalformedCookieException("Unrecognized cookie header '" + param1.toString() + "'");
        }
        NamedItemRegistry[] v3 = param1.getElements();
        return this.collectEncodings(v3, TransferEncodingSupport.wrapDecoder(param2));
    }

    @Override
    public List<HttpCookie> parseCookies(NamedItemRegistry[] param1, HttpEndpoint2 param2) throws MalformedCookieException {
        return this.collectEncodings(param1, TransferEncodingSupport.wrapDecoder(param2));
    }

    private final List<HttpCookie> collectEncodings(NamedItemRegistry[] param1, HttpEndpoint2 param2) throws MalformedCookieException {
        String v7 = "";
        NamedItemRegistry v6 = null;
        String v8 = null;
        ArrayList<HttpCookie> v3 = new ArrayList<HttpCookie>(param1.length);
        int v4 = param1.length;
        int v5 = 0;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                CookieSessionRecord v9 = new CookieSessionRecord(v7, v8);
                v9.setPath(TransferEncodingSupport.getDomainAttribute((HttpEndpoint2)param2));
                v9.setDomain(TransferEncodingSupport.getPathAttribute((HttpEndpoint2)param2));
                v9.setIdentifierValues(new int[]{param2.getPort()});
                NameValuePair2[] v10 = v6.getItems();
                HashMap<String, NameValuePair2> v11 = new HashMap<String, NameValuePair2>(v10.length);
                for (int v12 = v10.length - 1; v12 >= 0; v12 += -1) {
                    var v13 = v10[v12];
                    v11.put(v13.getName().toLowerCase(Locale.ROOT), (NameValuePair2)v13);
                }
                for (Map.Entry<String, NameValuePair2> v13 : v11.entrySet()) {
                    NameValuePair2 v14 = v13.getValue();
                    String v15 = v14.getName().toLowerCase(Locale.ROOT);
                    v9.setLabelAndDescription(v15, v14.getValue());
                    CookieAttributeHandler v16 = this.getOption(v15);
                    if (v16 == null) continue;
                    v16.parse(v9, v14.getValue());
                }
                v3.add(v9);
                ++v5;
            }
            if (v5 >= v4) return v3;
            v6 = param1[v5];
            v7 = v6.getName();
            v8 = v6.getDescription();
            if (v7 == null) throw new MalformedCookieException("Cookie name may not be empty");
        } while (!v7.isEmpty());
        throw new MalformedCookieException("Cookie name may not be empty");
    }

    @Override
    public void validate(HttpCookie param1, HttpEndpoint2 param2) throws MalformedCookieException {
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        ArgumentAssertions.checkNotNull(param2, "Cookie origin");
        super.validate(param1, TransferEncodingSupport.wrapDecoder(param2));
    }

    @Override
    public boolean matchCookie(HttpCookie param1, HttpEndpoint2 param2) {
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        ArgumentAssertions.checkNotNull(param2, "Cookie origin");
        return super.matchCookie(param1, TransferEncodingSupport.wrapDecoder(param2));
    }

    @Override
    public void decodeIntoBuffer(GrowableCharBuffer param1, HttpCookie param2, int param3) {
        String v4;
        super.decodeIntoBuffer(param1, param2, param3);
        if (param2 instanceof ClientCookie && (v4 = ((ClientCookie)param2).getAttribute("port")) != null) {
            int[] v5;
            param1.appendString("; $Port");
            param1.appendString("=\"");
            if (!v4.trim().isEmpty() && (v5 = param2.getIdentifierValues()) != null) {
                int v6 = v5.length;
                for (int v7 = 0; v7 < v6; ++v7) {
                    if (v7 > 0) {
                        param1.appendString(",");
                    }
                    param1.appendString(Integer.toString(v5[v7]));
                }
            }
            param1.appendString("\"");
        }
    }

    private static HttpEndpoint2 wrapDecoder(HttpEndpoint2 param0) {
        HttpEndpoint2 httpEndpoint2;
        boolean v2;
        String v1;
        block3: {
            char v4;
            v1 = param0.getHost();
            v2 = true;
            int v3 = 0;
            boolean bl = true;
            do {
                if (!bl || (bl = false) || !true) {
                    ++v3;
                }
                if (v3 >= v1.length()) break block3;
            } while ((v4 = v1.charAt(v3)) != '.' && v4 != ':');
            v2 = false;
        }
        if (!v2) {
            httpEndpoint2 = param0;
            return httpEndpoint2;
        }
        httpEndpoint2 = new HttpEndpoint2(v1 + ".local", param0.getPort(), param0.getPath(), param0.isSecure());
        return httpEndpoint2;
    }

    @Override
    public int getVersion() {
        return 1;
    }

    @Override
    public AttributeValue getVersionHeader() {
        GrowableCharBuffer v1 = new GrowableCharBuffer(40);
        v1.appendString("Cookie2");
        v1.appendString(": ");
        v1.appendString("$Version=");
        v1.appendString(Integer.toString(this.getVersion()));
        return new BasicHeader2(v1);
    }

    @Override
    public String toString() {
        return "rfc2965";
    }
}

