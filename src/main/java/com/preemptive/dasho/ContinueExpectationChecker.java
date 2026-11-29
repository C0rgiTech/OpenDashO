package com.preemptive.dasho;

import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpResponse;

public interface ContinueExpectationChecker {
    public boolean shouldContinue(HttpResponse var1, HttpContext var2);
}

