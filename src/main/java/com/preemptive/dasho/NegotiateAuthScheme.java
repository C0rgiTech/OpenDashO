package com.preemptive.dasho;

import com.preemptive.dasho.AbstractNamedElement;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.Credentials2;
import com.preemptive.dasho.GgsSchemeBase;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpResponse3;
import org.ietf.jgss.GSSException;
import org.ietf.jgss.Oid;

public class NegotiateAuthScheme
extends GgsSchemeBase {
    public NegotiateAuthScheme(boolean param1, boolean param2) {
        super(param1, param2);
    }

    public NegotiateAuthScheme() {
    }

    @Override
    public String getSchemeName() {
        return "Negotiate";
    }

    @Override
    public AttributeValue authenticateWithContext(Credentials2 param1, HttpResponse3 param2, HttpContext param3) throws AbstractNamedElement {
        return super.authenticateWithContext(param1, param2, param3);
    }

    @Override
    public byte[] encodeToken(byte[] param1, String param2) throws GSSException {
        return super.encodeToken(param1, param2);
    }

    @Override
    public byte[] decodeToken(byte[] param1, String param2, Credentials2 param3) throws GSSException {
        return this.createGssContext(param1, new Oid("1.3.6.1.5.5.2"), param2, param3);
    }

    @Override
    public String getRealm() {
        return null;
    }

    @Override
    public boolean isConnectionBased() {
        return true;
    }
}

