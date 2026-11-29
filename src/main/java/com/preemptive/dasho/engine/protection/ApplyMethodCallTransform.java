package com.preemptive.dasho.engine.protection;

import com.preemptive.dasho.project.rules.BooleanArgumentMatcher;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.codehaus.groovy.ast.expr.ConstantExpression;
import org.codehaus.groovy.ast.expr.Expression;
import org.codehaus.groovy.ast.expr.MapEntryExpression;
import org.codehaus.groovy.ast.expr.MethodCallExpression;
import org.codehaus.groovy.ast.expr.NamedArgumentListExpression;
import org.codehaus.groovy.ast.expr.TupleExpression;

public class ApplyMethodCallTransform
extends BooleanArgumentMatcher {
    private static final Pattern methodCalls = Pattern.compile("com\\.android\\.(application|library)");
    private boolean expressions;
    private boolean targetPackage;
    private boolean applyAnnotation;

    @Override
    public List<String> getTrackedMethodNames() {
        return Collections.singletonList("apply");
    }

    @Override
    public void recordMethodCall(MethodCallExpression param1) {
        if (!(param1.getArguments() instanceof TupleExpression)) {
            return;
        }
        TupleExpression v2 = (TupleExpression)param1.getArguments();
        List<Expression> v3 = v2.getExpressions();
        Iterator<Expression> v4 = v3.iterator();
        while (v4.hasNext()) {
            Expression v5 = v4.next();
            this.collectExpressions(v5);
        }
        return;
    }

    public void collectExpressions(Expression param1) {
        if (!(param1 instanceof NamedArgumentListExpression)) {
            return;
        }
        List<MapEntryExpression> v2 = ((NamedArgumentListExpression)param1).getMapEntryExpressions();
        Iterator<MapEntryExpression> v3 = v2.iterator();
        while (v3.hasNext()) {
            MapEntryExpression v4 = v3.next();
            if (!(v4.getKeyExpression() instanceof ConstantExpression)) continue;
            this.setTargetPackage(((ConstantExpression)v4.getValueExpression()).getValue().toString());
        }
        return;
    }

    public void setTargetPackage(String param1) {
        Matcher v2 = methodCalls.matcher(param1);
        if (v2.matches()) {
            if (v2.group(1).equals("library")) {
                this.targetPackage = true;
                return;
            }
        } else {
            if (!"com.preemptive.dasho.android".equals(param1)) {
                if (!"android".equals(param1)) return;
                this.expressions = true;
                return;
            }
            this.applyAnnotation = true;
            return;
        }
        this.expressions = true;
    }

    public boolean isApplicable() {
        return this.expressions;
    }

    public boolean isAndroidApply() {
        return this.targetPackage;
    }
}
