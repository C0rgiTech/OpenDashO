package com.preemptive.dasho;

import com.preemptive.dasho.CommentPropertyEditor;
import com.preemptive.dasho.CommentUrlAttributeHandler;
import com.preemptive.dasho.CompositeCookieSpec;
import com.preemptive.dasho.CookieAttributeHandler2;
import com.preemptive.dasho.CookieAttributeHandler3;
import com.preemptive.dasho.CookieDomainPolicy;
import com.preemptive.dasho.CookieExpiresHandler;
import com.preemptive.dasho.CookiePortsAttributeHandler;
import com.preemptive.dasho.CookieSpec2;
import com.preemptive.dasho.CookieSpec3;
import com.preemptive.dasho.CookieSpecProvider;
import com.preemptive.dasho.CookieSpecVersionHandler;
import com.preemptive.dasho.CookieVersionAttributeHandler;
import com.preemptive.dasho.DiscardAttributeHandler;
import com.preemptive.dasho.DomainAttributeHandler;
import com.preemptive.dasho.DomainSuffixMatcher;
import com.preemptive.dasho.EndpointRuleMatcher;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpCookie;
import com.preemptive.dasho.HttpEndpoint2;
import com.preemptive.dasho.MalformedCookieException;
import com.preemptive.dasho.MaxAgeCookieAttributeHandler;
import com.preemptive.dasho.NetscapeDraftSpec;
import com.preemptive.dasho.PathAttributeHandler;
import com.preemptive.dasho.TransferEncodingSupport;
import com.preemptive.dasho.VersionAttributeHandler;

public class DefaultCookieSpecProvider
implements CookieSpecProvider {
    private final PolicyMode policyMode;
    private final DomainSuffixMatcher entryPointFilter;
    private final String[] datePatterns;
    private final boolean strict;
    private volatile CookieSpec2 cookieSpec;

    public DefaultCookieSpecProvider(PolicyMode param1, DomainSuffixMatcher param2, String[] param3, boolean param4) {
        this.policyMode = param1 != null ? param1 : PolicyMode.DEFAULT;
        this.entryPointFilter = param2;
        this.datePatterns = param3;
        this.strict = param4;
    }

    public DefaultCookieSpecProvider(DomainSuffixMatcher param1) {
        this(PolicyMode.DEFAULT, param1, null, false);
    }

    public DefaultCookieSpecProvider() {
        this(PolicyMode.DEFAULT, null, null, false);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public CookieSpec2 createCookieSpec(HttpContext param1) {
        if (this.cookieSpec != null) return this.cookieSpec;
        DefaultCookieSpecProvider v2 = this;
        synchronized (v2) {
            NetscapeDraftSpec netscapeDraftSpec;
            CookieExpiresHandler cookieExpiresHandler;
            String[] stringArray = null;
            if (this.cookieSpec != null) return this.cookieSpec;
            TransferEncodingSupport v3 = new TransferEncodingSupport(this.strict, new CookieVersionAttributeHandler(), new PathAttributeHandler(), CookieDomainPolicy.createHandler(new CookieSpecVersionHandler(), this.entryPointFilter), new CookiePortsAttributeHandler(), new MaxAgeCookieAttributeHandler(), new EndpointRuleMatcher(), new CommentPropertyEditor(), new CommentUrlAttributeHandler(), new DiscardAttributeHandler());
            CookieSpec3 v4 = new CookieSpec3(this.strict, new VersionAttributeHandler(), new PathAttributeHandler(), CookieDomainPolicy.createHandler(new DomainAttributeHandler(), this.entryPointFilter), new MaxAgeCookieAttributeHandler(), new EndpointRuleMatcher(), new CommentPropertyEditor());
            CookieAttributeHandler3[] cookieAttributeHandler3Array = new CookieAttributeHandler3[5];
            cookieAttributeHandler3Array[0] = CookieDomainPolicy.createHandler(new CookieAttributeHandler2(), this.entryPointFilter);
            cookieAttributeHandler3Array[1] = this.policyMode == PolicyMode.IE_MEDIUM_SECURITY ? new PathAttributeHandler(){

                @Override
                public void validate(HttpCookie param1, HttpEndpoint2 param2) throws MalformedCookieException {
                }
            } : new PathAttributeHandler();
            cookieAttributeHandler3Array[2] = new EndpointRuleMatcher();
            cookieAttributeHandler3Array[3] = new CommentPropertyEditor();
            cookieAttributeHandler3Array[4] = new CookieExpiresHandler(stringArray);
            if (this.datePatterns != null) {
                stringArray = (String[])this.datePatterns.clone();
            } else {
                String[] stringArray2 = new String[1];
                stringArray = stringArray2;
                stringArray2[0] = "EEE, dd-MMM-yy HH:mm:ss z";
            }
            NetscapeDraftSpec v5 = new NetscapeDraftSpec(cookieAttributeHandler3Array);
            this.cookieSpec = new CompositeCookieSpec(v3, v4, v5);
            return this.cookieSpec;
        }
    }

    public static enum PolicyMode {
        DEFAULT,
        IE_MEDIUM_SECURITY;

    }
}

