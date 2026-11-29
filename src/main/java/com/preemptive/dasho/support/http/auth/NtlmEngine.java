package com.preemptive.dasho.support.http.auth;

import com.preemptive.dasho.project.model.ConcreteElement;

public interface NtlmEngine {
    public String generateType1Message(String var1, String var2) throws ConcreteElement;

    public String computeDigestResponse(String var1, String var2, String var3, String var4, String var5) throws ConcreteElement;
}
