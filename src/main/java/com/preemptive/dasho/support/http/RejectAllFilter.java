package com.preemptive.dasho.support.http;


public class RejectAllFilter
implements ContinueExpectationChecker {
    public static final RejectAllFilter INSTANCE = new RejectAllFilter();

    @Override
    public boolean shouldContinue(HttpResponse param1, HttpContext param2) {
        return false;
    }
}
