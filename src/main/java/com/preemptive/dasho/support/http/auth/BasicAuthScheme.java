package com.preemptive.dasho.support.http.auth;

import com.preemptive.dasho.project.rules.AbstractNamedElement;
import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.http.AttributeValue;
import com.preemptive.dasho.support.crypto.Base64;
import com.preemptive.dasho.support.http.BasicHeader2;
import com.preemptive.dasho.bytecode.constantpool.CharsetConstants;
import com.preemptive.dasho.support.io.GrowableCharBuffer;
import com.preemptive.dasho.support.http.HttpContext;
import com.preemptive.dasho.support.http.HttpResponse3;
import com.preemptive.dasho.bytecode.attributes.PropertyBackedAttributes;
import com.preemptive.dasho.support.text.TextByteConverter;
import java.nio.charset.Charset;

public class BasicAuthScheme
extends AbstractCredentials {
    private static final long serialVersionUID = -1931571557597830536L;
    private boolean complete = false;

    public BasicAuthScheme(Charset param1) {
        super(param1);
    }

    public BasicAuthScheme() {
        this(CharsetConstants.US_ASCII);
    }

    @Override
    public String getSchemeName() {
        return "basic";
    }

    @Override
    public void processChallenge(AttributeValue param1) throws AuthenticationException {
        super.processChallenge(param1);
        this.complete = true;
    }

    @Override
    public boolean isComplete() {
        return this.complete;
    }

    @Override
    public boolean isConnectionBased() {
        return false;
    }

    @Override
    @Deprecated
    public AttributeValue authenticate(Credentials2 param1, HttpResponse3 param2) throws AbstractNamedElement {
        return this.authenticateWithContext(param1, param2, new PropertyBackedAttributes());
    }

    @Override
    public AttributeValue authenticateWithContext(Credentials2 param1, HttpResponse3 param2, HttpContext param3) throws AbstractNamedElement {
        ArgumentAssertions.checkNotNull(param1, "Credentials");
        ArgumentAssertions.checkNotNull(param2, "HTTP request");
        StringBuilder v4 = new StringBuilder();
        v4.append(param1.getUserPrincipal().getName());
        v4.append(":");
        v4.append(param1.getPassword() == null ? "null" : param1.getPassword());
        Base64 v5 = new Base64(0);
        byte[] v6 = v5.encode(TextByteConverter.toBytes(v4.toString(), this.getCredentials(param2)));
        GrowableCharBuffer v7 = new GrowableCharBuffer(32);
        if (this.isProxy()) {
            v7.appendString("Proxy-Authorization");
        } else {
            v7.appendString("Authorization");
        }
        v7.appendString(": Basic ");
        v7.appendBytes(v6, 0, v6.length);
        return new BasicHeader2(v7);
    }

    @Override
    public String toString() {
        StringBuilder v1 = new StringBuilder();
        v1.append("BASIC [complete=").append(this.complete).append("]");
        return v1.toString();
    }
}
