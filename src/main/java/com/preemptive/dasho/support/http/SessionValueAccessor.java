package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.http.auth.CredentialsProvider2;
import com.preemptive.dasho.support.logging.MessageRecord;

public interface SessionValueAccessor {
    public static final String[] NO_VALUES = new String[0];

    public Object resolveValue(CredentialsProvider2 var1);

    public void setCurrentValue(Object var1);

    public Object resolveValueForSession(CredentialsProvider2 var1, MessageRecord var2);

    public void clearValue(Object var1);

    public MessageRecord createVariable(String var1);

    public CredentialsProvider2 getCurrentSubject();
}
