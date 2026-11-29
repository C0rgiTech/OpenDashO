package com.preemptive.dasho;

import com.preemptive.dasho.Credentials2;
import java.io.Serializable;
import java.security.Principal;
import org.ietf.jgss.GSSCredential;

public class KerberosCredentials
implements Credentials2,
Serializable {
    private static final long serialVersionUID = 487421613855550713L;
    private final GSSCredential gssCredential = null;

    public GSSCredential getGssCredential() {
        return this.gssCredential;
    }

    @Override
    public Principal getUserPrincipal() {
        return null;
    }

    @Override
    public String getPassword() {
        return null;
    }
}

