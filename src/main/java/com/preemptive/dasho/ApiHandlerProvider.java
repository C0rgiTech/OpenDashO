package com.preemptive.dasho;

import com.preemptive.dasho.AbstractSessionHandler;
import com.preemptive.dasho.CredentialsProvider2;
import com.preemptive.dasho.SessionValueAccessor;
import com.preemptive.dasho.SubjectContext;
import com.preemptive.dasho.UserPrincipalFormatter;
import javax.servlet.ServletRequest;

public class ApiHandlerProvider
implements SubjectContext.LoginContext {
    private AbstractSessionHandler apiContext;

    public ApiHandlerProvider(AbstractSessionHandler param1) {
        this.apiContext = param1;
    }

    @Override
    public SubjectContext handleWithMessage(String param1, Object param2, ServletRequest param3) {
        if (param1 == null) {
            return null;
        }
        CredentialsProvider2 v4 = this.apiContext.createSession(param1, param2, param3);
        if (v4 != null) {
            SessionValueAccessor v5 = this.apiContext.getSessionManager().getAttributes();
            UserPrincipalFormatter v6 = new UserPrincipalFormatter("API", v4);
            if (v5 != null) {
                v5.resolveValue(v4);
            }
            return v6;
        }
        return null;
    }
}

