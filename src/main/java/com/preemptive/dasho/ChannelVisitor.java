package com.preemptive.dasho;

import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.ParseException;
import java.io.IOException;

public interface ChannelVisitor {
    public void process(HttpResponse3 var1, HttpContext var2) throws ParseException, IOException;
}

