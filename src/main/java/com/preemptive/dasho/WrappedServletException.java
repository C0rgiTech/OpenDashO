package com.preemptive.dasho;

import com.preemptive.dasho.ProblemReport;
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

