package com.preemptive.dasho;

import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.HeaderArrayIterator;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpResponse;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.HttpTokenParser;
import com.preemptive.dasho.SuccessStrategy;

public class DefaultConnectionReuseStrategy
extends SuccessStrategy {
    public static final DefaultConnectionReuseStrategy INSTANCE = new DefaultConnectionReuseStrategy();

    @Override
    public boolean shouldContinue(HttpResponse param1, HttpContext param2) {
        String v6;
        AttributeValue[] v4;
        HttpResponse3 v3 = (HttpResponse3)param2.getAttribute("http.request");
        if (v3 == null || (v4 = v3.getHeaders("Connection")).length == 0) return super.shouldContinue(param1, param2);
        HttpTokenParser v5 = new HttpTokenParser(new HeaderArrayIterator(v4, null));
        do {
            if (v5.hasNext()) continue;
            return super.shouldContinue(param1, param2);
        } while (!"Close".equalsIgnoreCase(v6 = v5.nextString()));
        return false;
    }
}

