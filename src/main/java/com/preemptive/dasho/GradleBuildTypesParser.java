package com.preemptive.dasho;

import com.preemptive.dasho.BooleanArgumentMatcher;
import com.preemptive.dasho.GradleProjectCallVisitor;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import org.codehaus.groovy.ast.expr.MethodCallExpression;

public class GradleBuildTypesParser
extends BooleanArgumentMatcher {
    private final String buildTypesName;
    private Boolean minifyEnabled;
    private boolean proguardFileFound;

    public GradleBuildTypesParser(String param1) {
        this.buildTypesName = param1;
    }

    @Override
    public List<String> getTrackedMethodNames() {
        return Arrays.asList("android", "buildTypes", this.buildTypesName);
    }

    @Override
    public void recordMethodCall(MethodCallExpression param1) {
        Iterator<MethodCallExpression> v2 = GradleProjectCallVisitor.getProjectNames(GradleProjectCallVisitor.getArguments(param1)).iterator();
        boolean bl = true;
        block0: while (true) {
            MethodCallExpression v3 = null;
            if (!bl || (bl = false) || !true) {
                if (v3.getMethodAsString().startsWith("proguardFile")) {
                    this.proguardFileFound = true;
                }
            }
            while (true) {
                if (!v2.hasNext()) {
                    return;
                }
                v3 = v2.next();
                if (!v3.getMethodAsString().equals("minifyEnabled")) continue block0;
                this.minifyEnabled = this.matchesBoolean(GradleProjectCallVisitor.getArguments(v3));
            }
        }
    }

    public boolean hasMinifyEnabled() {
        if (this.minifyEnabled == null) {
            return false;
        }
        boolean bl = this.minifyEnabled;
        return bl;
    }
}

