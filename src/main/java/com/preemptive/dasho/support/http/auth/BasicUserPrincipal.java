package com.preemptive.dasho.support.http.auth;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.collections.HashCodeHelper;
import java.io.Serializable;
import java.security.Principal;

public final class BasicUserPrincipal
implements Principal,
Serializable {
    private static final long serialVersionUID = -2266305184969850467L;
    private final String name;

    public BasicUserPrincipal(String param1) {
        ArgumentAssertions.checkNotNull(param1, "User name");
        this.name = param1;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public int hashCode() {
        int v1 = HashCodeHelper.hashObject(17, this.name);
        return v1;
    }

    @Override
    public boolean equals(Object param1) {
        block5: {
            block4: {
                if (this == param1) {
                    return true;
                }
                if (!(param1 instanceof BasicUserPrincipal)) break block4;
                BasicUserPrincipal v2 = (BasicUserPrincipal)param1;
                if (HashCodeHelper.equals(this.name, v2.name)) break block5;
            }
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        StringBuilder v1 = new StringBuilder();
        v1.append("[principal: ");
        v1.append(this.name);
        v1.append("]");
        return v1.toString();
    }
}
