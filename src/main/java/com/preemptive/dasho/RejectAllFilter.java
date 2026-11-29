package com.preemptive.dasho;

import com.preemptive.dasho.ContinueExpectationChecker;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpResponse;

public class RejectAllFilter
implements ContinueExpectationChecker {
    public static final RejectAllFilter INSTANCE = new RejectAllFilter();

    @Override
    public boolean shouldContinue(HttpResponse param1, HttpContext param2) {
        return false;
    }
}

