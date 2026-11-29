package com.preemptive.dasho;

import com.preemptive.exception.UnsupportedPropertyException;

public interface PropertyTextProvider {
    public String getText() throws UnsupportedPropertyException;
}

