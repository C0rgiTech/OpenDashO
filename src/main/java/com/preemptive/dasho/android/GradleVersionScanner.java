package com.preemptive.dasho.android;

import com.preemptive.dasho.project.rules.BooleanArgumentMatcher;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.codehaus.groovy.ast.expr.ArgumentListExpression;
import org.codehaus.groovy.ast.expr.ConstantExpression;
import org.codehaus.groovy.ast.expr.Expression;
import org.codehaus.groovy.ast.expr.MethodCallExpression;

public class GradleVersionScanner
extends BooleanArgumentMatcher {
    private static final Pattern GRADLE_PLUGIN_PATTERN = Pattern.compile("com\\.android\\.tools\\.build:gradle:(.*)");
    private static final Pattern DASHO_ANDROID_PATTERN = Pattern.compile("com\\.preemptive\\.dasho:dasho-android:(.*)");
    private static final Pattern DASHO_PATTERN = Pattern.compile("com\\.preemptive:dasho:(.*)");
    private String gradlePluginVersion;
    private String dashoAndroidVersion;
    private String dashoVersion;

    @Override
    public List<String> getTrackedMethodNames() {
        return Arrays.asList("buildscript", "dependencies", "classpath");
    }

    @Override
    public void recordMethodCall(MethodCallExpression param1) {
        if (!(param1.getArguments() instanceof ArgumentListExpression)) {
            return;
        }
        ArgumentListExpression v2 = (ArgumentListExpression)param1.getArguments();
        Iterator<Expression> v3 = v2.getExpressions().iterator();
        while (v3.hasNext()) {
            Expression v4 = v3.next();
            if (!(v4 instanceof ConstantExpression)) continue;
            String v5 = ((ConstantExpression)v4).getValue().toString();
            Matcher v6 = GRADLE_PLUGIN_PATTERN.matcher(v5);
            if (v6.matches()) {
                this.gradlePluginVersion = v6.group(1);
                continue;
            }
            v6 = DASHO_ANDROID_PATTERN.matcher(v5);
            if (v6.matches()) {
                this.dashoAndroidVersion = v6.group(1);
                continue;
            }
            v6 = DASHO_PATTERN.matcher(v5);
            if (!v6.matches()) continue;
            this.dashoVersion = v6.group(1);
        }
        return;
    }

    public String getGradlePluginVersion() {
        return this.gradlePluginVersion;
    }

    public String getDashoAndroidVersion() {
        return this.dashoAndroidVersion;
    }

    public String getDashoVersion() {
        return this.dashoVersion;
    }
}
