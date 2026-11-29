package com.preemptive.dasho.support.logging;

public class InvalidSupertypeExpressionException
extends RuntimeException {
    private final String expression;

    public InvalidSupertypeExpressionException(String param1) {
        super("Invalid supertype expression: \"" + param1 + "\"");
        this.expression = param1;
    }

    public String getExpression() {
        return this.expression;
    }
}
