package com.preemptive.dasho;

import com.preemptive.dasho.CredentialsProvider2;
import com.preemptive.dasho.MessageRecord;
import com.preemptive.dasho.RoleRunAsToken;
import com.preemptive.dasho.SessionValueAccessor;

public class NoOpScope
implements SessionValueAccessor {
    @Override
    public Object resolveValue(CredentialsProvider2 param1) {
        return null;
    }

    @Override
    public void setCurrentValue(Object param1) {
    }

    @Override
    public Object resolveValueForSession(CredentialsProvider2 param1, MessageRecord param2) {
        return param2;
    }

    @Override
    public void clearValue(Object param1) {
    }

    @Override
    public MessageRecord createVariable(String param1) {
        return new RoleRunAsToken(param1);
    }

    @Override
    public CredentialsProvider2 getCurrentSubject() {
        return null;
    }
}

