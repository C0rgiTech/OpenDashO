package com.preemptive.dasho;

import com.preemptive.dasho.ProblemReport;
import java.io.EOFException;

public class UnexpectedEndOfInputException
extends EOFException
implements ProblemReport {
    public UnexpectedEndOfInputException() {
    }

    public UnexpectedEndOfInputException(String param1) {
        super(param1);
    }

    public UnexpectedEndOfInputException(Throwable param1) {
        if (param1 != null) {
            this.initCause(param1);
        }
    }
}

