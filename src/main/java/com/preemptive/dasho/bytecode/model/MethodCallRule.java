package com.preemptive.dasho.bytecode.model;

import java.util.List;
import org.codehaus.groovy.ast.expr.MethodCallExpression;

public interface MethodCallRule {
    public List<String> getTrackedMethodNames();

    public void recordMethodCall(MethodCallExpression var1);
}
