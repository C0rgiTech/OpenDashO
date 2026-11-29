package org.eclipse.jetty.util;

public class ConstantThrowable
extends Throwable {
    public ConstantThrowable() {
        this((String)null);
    }

    public ConstantThrowable(String param1) {
        super(param1, null, false, false);
    }

    @Override
    public String toString() {
        return String.valueOf(this.getMessage());
    }
}

