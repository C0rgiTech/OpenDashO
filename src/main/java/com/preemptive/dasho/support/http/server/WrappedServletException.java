package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.logging.ProblemReport;
import javax.servlet.ServletException;

public class WrappedServletException
extends ServletException
implements ProblemReport {
    public WrappedServletException() {
    }

    public WrappedServletException(String param1) {
        super(param1);
    }
}
