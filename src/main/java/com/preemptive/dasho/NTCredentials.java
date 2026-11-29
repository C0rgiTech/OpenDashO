package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.Credentials2;
import com.preemptive.dasho.HashCodeHelper;
import com.preemptive.dasho.NtUserPrincipal;
import java.io.Serializable;
import java.security.Principal;
import java.util.Locale;

public class NTCredentials
implements Credentials2,
Serializable {
    private static final long serialVersionUID = -7385699315228907265L;
    private final NtUserPrincipal principal;
    private final String password;
    private final String workstation;

    public NTCredentials(String param1, String param2, String param3, String param4) {
        ArgumentAssertions.checkNotNull(param1, "User name");
        this.principal = new NtUserPrincipal(param4, param1);
        this.password = param2;
        this.workstation = param3 != null ? param3.toUpperCase(Locale.ROOT) : null;
    }

    @Override
    public Principal getUserPrincipal() {
        return this.principal;
    }

    public String getUserName() {
        return this.principal.getUserName();
    }

    @Override
    public String getPassword() {
        return this.password;
    }

    public String getDomain() {
        return this.principal.getDomain();
    }

    public String getWorkstation() {
        return this.workstation;
    }

    public int hashCode() {
        int v1 = HashCodeHelper.hashObject(17, this.principal);
        v1 = HashCodeHelper.hashObject(v1, this.workstation);
        return v1;
    }

    public boolean equals(Object param1) {
        block5: {
            block4: {
                if (this == param1) {
                    return true;
                }
                if (!(param1 instanceof NTCredentials)) break block4;
                NTCredentials v2 = (NTCredentials)param1;
                if (HashCodeHelper.equals(this.principal, v2.principal) && HashCodeHelper.equals(this.workstation, v2.workstation)) break block5;
            }
            return false;
        }
        return true;
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder();
        v1.append("[principal: ");
        v1.append(this.principal);
        v1.append("][workstation: ");
        v1.append(this.workstation);
        v1.append("]");
        return v1.toString();
    }
}

