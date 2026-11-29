package com.preemptive.dasho;

import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpResponse;
import com.preemptive.dasho.ParseException;
import java.io.IOException;

public interface ElementVisitor {
    public void writeSecondaryAttributes(HttpResponse var1, HttpContext var2) throws ParseException, IOException;
}

