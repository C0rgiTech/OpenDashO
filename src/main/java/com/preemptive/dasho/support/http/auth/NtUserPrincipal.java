package com.preemptive.dasho.support.http.auth;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.collections.HashCodeHelper;
import java.io.Serializable;
import java.security.Principal;
import java.util.Locale;

public class NtUserPrincipal
implements Principal,
Serializable {
    private static final long serialVersionUID = -6870169797924406894L;
    private final String userName;
    private final String domain;
    private final String fullName;

    public NtUserPrincipal(String param1, String param2) {
        ArgumentAssertions.checkNotNull(param2, "User name");
        this.userName = param2;
        this.domain = param1 != null ? param1.toUpperCase(Locale.ROOT) : null;
        if (this.domain != null && !this.domain.isEmpty()) {
            StringBuilder v3 = new StringBuilder();
            v3.append(this.domain);
            v3.append('\\');
            v3.append(this.userName);
            this.fullName = v3.toString();
            return;
        }
        this.fullName = this.userName;
    }

    @Override
    public String getName() {
        return this.fullName;
    }

    public String getDomain() {
        return this.domain;
    }

    public String getUserName() {
        return this.userName;
    }

    @Override
    public int hashCode() {
        int v1 = HashCodeHelper.hashObject(17, this.userName);
        v1 = HashCodeHelper.hashObject(v1, this.domain);
        return v1;
    }

    @Override
    public boolean equals(Object param1) {
        block5: {
            block4: {
                if (this == param1) {
                    return true;
                }
                if (!(param1 instanceof NtUserPrincipal)) break block4;
                NtUserPrincipal v2 = (NtUserPrincipal)param1;
                if (HashCodeHelper.equals(this.userName, v2.userName) && HashCodeHelper.equals(this.domain, v2.domain)) break block5;
            }
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return this.fullName;
    }
}
