package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.bytecode.model.MethodCallRule;
import java.util.List;
import org.codehaus.groovy.ast.expr.ArgumentListExpression;
import org.codehaus.groovy.ast.expr.ConstantExpression;
import org.codehaus.groovy.ast.expr.Expression;

public abstract class BooleanArgumentMatcher
implements MethodCallRule {
    public boolean matchesBoolean(ArgumentListExpression param1) {
        if (param1 == null) {
            return false;
        }
        List<Expression> v2 = param1.getExpressions();
        if (v2.size() != 1) {
            return false;
        }
        Expression v3 = v2.get(0);
        if (v3 instanceof ConstantExpression && v3.getType().getName().equals("boolean")) {
            return (Boolean)((ConstantExpression)v3).getValue();
        }
        return false;
    }
}
