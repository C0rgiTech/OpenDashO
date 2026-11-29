package com.preemptive.dasho;

import com.preemptive.dasho.ConcreteElement;

public interface NtlmEngine {
    public String generateType1Message(String var1, String var2) throws ConcreteElement;

    public String computeDigestResponse(String var1, String var2, String var3, String var4, String var5) throws ConcreteElement;
}

