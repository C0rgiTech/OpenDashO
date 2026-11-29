package com.preemptive.dasho.app;

import com.preemptive.dasho.engine.protection.ApplyMethodCallTransform;
import java.util.Arrays;
import java.util.List;
import org.codehaus.groovy.ast.expr.Expression;
import org.codehaus.groovy.ast.expr.PropertyExpression;
import org.codehaus.groovy.ast.expr.VariableExpression;

public class GroovyPluginDetector
extends ApplyMethodCallTransform {
    @Override
    public List<String> getTrackedMethodNames() {
        return Arrays.asList("plugins", "alias");
    }

    @Override
    public void collectExpressions(Expression param1) {
        if (!(param1 instanceof PropertyExpression)) {
            return;
        }
        String v2 = GroovyPluginDetector.resolveModuleType(param1);
        if (v2 == null) {
            return;
        }
        if (v2.endsWith(".android.application") || v2.endsWith(".androidApplication")) {
            this.setTargetPackage("com.android.application");
            return;
        }
        if (!v2.endsWith(".android.library")) {
            if (!v2.endsWith(".androidLibrary")) return;
        }
        this.setTargetPackage("com.android.library");
    }

    private static String resolveModuleType(Expression param0) {
        if (param0 instanceof VariableExpression) {
            return ((VariableExpression)param0).getName();
        }
        if (!(param0 instanceof PropertyExpression)) {
            return null;
        }
        PropertyExpression v1 = (PropertyExpression)param0;
        String v2 = GroovyPluginDetector.resolveModuleType(v1.getObjectExpression());
        if (v2 != null) {
            return v2 + "." + v1.getPropertyAsString();
        }
        return null;
    }
}
