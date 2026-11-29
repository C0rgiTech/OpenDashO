package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.logging.ParseException;
import java.io.IOException;

public interface ElementVisitor {
    public void writeSecondaryAttributes(HttpResponse var1, HttpContext var2) throws ParseException, IOException;
}
