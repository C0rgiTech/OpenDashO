package com.preemptive.dasho.android;

import com.preemptive.dasho.bytecode.model.MethodCallRule;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.text.StringUtils;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import org.codehaus.groovy.ast.CodeVisitorSupport;
import org.codehaus.groovy.ast.MethodNode;
import org.codehaus.groovy.ast.expr.ArgumentListExpression;
import org.codehaus.groovy.ast.expr.ClosureExpression;
import org.codehaus.groovy.ast.expr.ConstantExpression;
import org.codehaus.groovy.ast.expr.Expression;
import org.codehaus.groovy.ast.expr.MethodCallExpression;
import org.codehaus.groovy.ast.expr.VariableExpression;
import org.codehaus.groovy.ast.stmt.BlockStatement;
import org.codehaus.groovy.ast.stmt.ExpressionStatement;
import org.codehaus.groovy.control.SourceUnit;

public class GradleProjectCallVisitor
extends CodeVisitorSupport {
    @NonNull
    private final String pluginName;
    @NonNull
    private final MethodCallRule callPattern;
    @Nullable
    private final String targetMethod;
    private String targetProperty;

    public GradleProjectCallVisitor(@NonNull String param1, @NonNull MethodCallRule param2) {
        this(param1, null, param2);
    }

    public GradleProjectCallVisitor(@NonNull String param1, @Nullable String param2, @NonNull MethodCallRule param3) {
        this.pluginName = param1;
        this.targetMethod = param2;
        this.callPattern = param3;
    }

    public void reset() {
        SourceUnit v1 = SourceUnit.create("gradle", this.pluginName);
        v1.parse();
        v1.completePhase();
        v1.convert();
        GradleProjectCallVisitor.visitSourceUnit(v1, this);
    }

    private static void visitSourceUnit(SourceUnit param0, CodeVisitorSupport param1) {
        param0.getAST().getStatementBlock().visit(param1);
        for (MethodNode v3 : param0.getAST().getMethods()) {
            v3.getCode().visit(param1);
        }
    }

    @Override
    public void visitExpressionStatement(ExpressionStatement param1) {
        Expression v3;
        boolean v2 = false;
        if (this.hasMatches() && (v3 = param1.getExpression()) instanceof MethodCallExpression) {
            MethodCallExpression v4 = (MethodCallExpression)v3;
            int v5 = this.callPattern.getTrackedMethodNames().size();
            String v6 = v4.getMethodAsString();
            for (int v7 = 0; v7 < v5; ++v7) {
                if (v6.equals("project")) {
                    v2 = true;
                    this.recordCall(v4);
                    continue;
                }
                if (!v6.equals(this.callPattern.getTrackedMethodNames().get(v7))) continue;
                this.handleProjectCall(v4, v7, v7 > 0);
            }
        }
        super.visitExpressionStatement(param1);
        if (!v2) return;
        this.targetProperty = null;
    }

    private final void handleProjectCall(MethodCallExpression param1, int param2, boolean param3) {
        if (param3 && !this.isProjectCall(param1, param2)) {
            return;
        }
        int v4 = this.callPattern.getTrackedMethodNames().size();
        if (param2 == v4 - 1) {
            this.callPattern.recordMethodCall(param1);
            return;
        }
        String v5 = this.callPattern.getTrackedMethodNames().get(param2 + 1);
        Iterator<MethodCallExpression> v6 = GradleProjectCallVisitor.getProjectNames(GradleProjectCallVisitor.getArguments(param1)).iterator();
        while (v6.hasNext()) {
            MethodCallExpression v7 = v6.next();
            if (!v7.getMethodAsString().equals(v5)) continue;
            this.handleProjectCall(v7, param2 + 1, false);
        }
        return;
    }

    private final boolean isProjectCall(MethodCallExpression param1, int param2) {
        if (param2 == 0) {
            return true;
        }
        String v3 = this.callPattern.getTrackedMethodNames().get(param2 - 1);
        if (!(param1.getObjectExpression() instanceof VariableExpression)) {
            return false;
        }
        VariableExpression v4 = (VariableExpression)param1.getObjectExpression();
        return v4.getName().equals(v3);
    }

    private final boolean hasMatches() {
        if (this.targetProperty == null) return true;
        if (!this.targetProperty.equals(this.targetMethod)) return false;
        return true;
    }

    private final void recordCall(MethodCallExpression param1) {
        Expression v4;
        ArgumentListExpression v2 = GradleProjectCallVisitor.getArguments(param1);
        Iterator<Expression> v3 = v2.getExpressions().iterator();
        do {
            if (v3.hasNext()) continue;
            return;
        } while (!((v4 = v3.next()) instanceof ConstantExpression));
        String v5 = ((ConstantExpression)v4).getText();
        if (v5.startsWith(":")) {
            v5 = v5.substring(1);
        }
        this.targetProperty = StringUtils.reverse(v5);
    }

    public static ArgumentListExpression getArguments(MethodCallExpression param0) {
        Expression v1 = param0.getArguments();
        if (v1 instanceof ArgumentListExpression) {
            return (ArgumentListExpression)v1;
        }
        return null;
    }

   public static List<MethodCallExpression> getProjectNames(ArgumentListExpression param0) {
      var v1 = new ArrayList();
      if (param0 == null) {
         return v1;
      } else {
         for (Object v3 : param0) {
            if (v3 instanceof ClosureExpression) {
               var v4 = (BlockStatement)((ClosureExpression)v3).getCode();

               for (Object v6 : v4.getStatements()) {
                  if (v6 instanceof ExpressionStatement) {
                     var v7 = ((ExpressionStatement)v6).getExpression();
                     if (v7 instanceof MethodCallExpression) {
                        v1.add((MethodCallExpression)v7);
                     }
                  }
               }
            }
         }

         return v1;
      }
   }
}
