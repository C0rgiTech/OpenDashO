package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.BasicUserPrincipal;
import com.preemptive.dasho.Credentials2;
import com.preemptive.dasho.HashCodeHelper;
import java.io.Serializable;
import java.security.Principal;

public class UsernamePasswordCredentials
implements Credentials2,
Serializable {
    private static final long serialVersionUID = 243343858802739403L;
    private final BasicUserPrincipal principal;
    private final String password;

    @Deprecated
    public UsernamePasswordCredentials(String param1) {
        ArgumentAssertions.checkNotNull(param1, "Username:password string");
        int v2 = param1.indexOf(58);
        if (v2 >= 0) {
            this.principal = new BasicUserPrincipal(param1.substring(0, v2));
            this.password = param1.substring(v2 + 1);
            return;
        }
        this.principal = new BasicUserPrincipal(param1);
        this.password = null;
    }

    public UsernamePasswordCredentials(String param1, String param2) {
        ArgumentAssertions.checkNotNull(param1, "Username");
        this.principal = new BasicUserPrincipal(param1);
        this.password = param2;
    }

    @Override
    public Principal getUserPrincipal() {
        return this.principal;
    }

    @Override
    public String getPassword() {
        return this.password;
    }

    public int hashCode() {
        return this.principal.hashCode();
    }

    public boolean equals(Object param1) {
        if (this == param1) {
            return true;
        }
        if (param1 instanceof UsernamePasswordCredentials) {
            UsernamePasswordCredentials v2 = (UsernamePasswordCredentials)param1;
            if (HashCodeHelper.equals(this.principal, v2.principal)) {
                return true;
            }
        }
        return false;
    }

    public String toString() {
        return this.principal.toString();
    }
}

