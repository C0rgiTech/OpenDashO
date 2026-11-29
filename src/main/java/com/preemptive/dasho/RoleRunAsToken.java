package com.preemptive.dasho;

import com.preemptive.dasho.MessageRecord;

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

