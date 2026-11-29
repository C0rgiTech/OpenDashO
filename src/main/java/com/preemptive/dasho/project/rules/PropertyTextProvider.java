package com.preemptive.dasho.project.rules;

import com.preemptive.exception.UnsupportedPropertyException;

public interface PropertyTextProvider {
    public String getText() throws UnsupportedPropertyException;
}
