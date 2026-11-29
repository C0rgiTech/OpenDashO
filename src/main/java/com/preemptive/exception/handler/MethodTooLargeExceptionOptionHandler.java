package com.preemptive.exception.handler;

import com.preemptive.dasho.support.logging.InvalidInputException;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.exception.DashOError;

public class MethodTooLargeExceptionOptionHandler {
    private final LogPrintStream printStream;

    public MethodTooLargeExceptionOptionHandler(LogPrintStream param1) {
        this.printStream = param1;
    }

    public void logMessage(String param1, boolean param2) {
        if (!param2) {
            this.printStream.printMessage(new InvalidInputException("Detected classes with tooLargeMethods. Please split them on smaller or add them manually to the 'Global Processing Exclusions' list'. You can also turn on checkbox 'Exclude classes having a method larger than 64K' available at Options tab to add such classes to the exclusion lists automatically."));
        }
        throw new DashOError(param1);
    }
}

