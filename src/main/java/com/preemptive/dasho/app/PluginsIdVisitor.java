package com.preemptive.dasho.app;

import com.preemptive.dasho.engine.protection.ApplyMethodCallTransform;
import java.util.Arrays;
import java.util.List;
import org.codehaus.groovy.ast.expr.ConstantExpression;
import org.codehaus.groovy.ast.expr.Expression;

public class PluginsIdVisitor
extends ApplyMethodCallTransform {
    @Override
    public List<String> getTrackedMethodNames() {
        return Arrays.asList("plugins", "id");
    }

    @Override
    public void collectExpressions(Expression param1) {
        if (!(param1 instanceof ConstantExpression)) {
            return;
        }
        this.setTargetPackage(((ConstantExpression)param1).getValue().toString());
    }
}
