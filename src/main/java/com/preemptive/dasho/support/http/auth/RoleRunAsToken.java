package com.preemptive.dasho.support.http.auth;

import com.preemptive.dasho.support.logging.MessageRecord;

public class RoleRunAsToken
implements MessageRecord {
    private final String roleName;

    public RoleRunAsToken(String param1) {
        this.roleName = param1;
    }

    public String toString() {
        return "RoleRunAsToken(" + this.roleName + ")";
    }
}
