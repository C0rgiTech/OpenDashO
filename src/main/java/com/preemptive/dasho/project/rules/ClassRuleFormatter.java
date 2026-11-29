package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.project.model.AbstractJavaMember;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.support.logging.DashoLogger;
import com.preemptive.dasho.gui.controls.ElementDescription;
import com.preemptive.dasho.support.collections.ElementHolder;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.DashOException;
import java.util.logging.Level;
import javax.annotation.Nullable;

public class ClassRuleFormatter {
    public static boolean isPattern(String param0) {
        if (param0 == null) {
            return false;
        }
        if (param0.indexOf(42) >= 0) return true;
        if (param0.indexOf(63) < 0) return false;
        return true;
    }

    public static String globToRegex(String param0, WildcardPattern param1) {
        StringBuilder v2 = new StringBuilder();
        int v3 = param0.length() - 1;
        for (int v4 = 0; v4 <= v3; ++v4) {
            int v5 = param0.charAt(v4);
            switch (v5) {
                case '*':
                    if (v4 != v3 && param0.charAt(v4 + 1) == '*') {
                        v2.append(".*");
                        ++v4;
                    } else {
                        v2.append(WildcardPattern.accessRegex(param1));
                    }
                    break;
                case '?':
                    v2.append('.');
                    break;
                default:
                    if ("[](){}\\^*?$.+|".indexOf(v5) >= 0) {
                        v2.append('\\');
                    }
                    v2.append((char)v5);
            }
        }
        return v2.toString();
    }

    @NonNull
    public static String formatAmbiguousMessage(@NonNull String param0, @NonNull AbstractJavaMember<?> param1) {
        return String.format("Ambiguous %s class rule: '%s'. Please select the class or add a nested rule.", param0, ClassRuleFormatter.formatRule(param1));
    }

    @NonNull
    public static String formatRule(@NonNull AbstractJavaMember<?> param0) {
        return ClassRuleFormatter.getKindPrefix(param0) + param0.getName() + ClassRuleFormatter.formatMethodSuffix(ClassRuleFormatter.getNestedRuleName(param0)) + ClassRuleFormatter.getSignatureSuffix(param0);
    }

    public static void throwNoMatch(AbstractJavaMember<?> param0) throws DashOException {
        throw new DashOException(ClassRuleFormatter.getKindPrefix(param0) + param0.getName() + ClassRuleFormatter.formatMethodSuffix(ClassRuleFormatter.getNestedRuleName(param0)) + ClassRuleFormatter.getSignatureSuffix(param0) + " did not match any classes.");
    }

    public static void logNoMatch(AbstractJavaMember<?> param0) {
        DashoLogger.getInstance().log(Level.WARNING, ClassRuleFormatter.getKindPrefix(param0) + param0.getName() + ClassRuleFormatter.formatMethodSuffix(ClassRuleFormatter.getNestedRuleName(param0)) + ClassRuleFormatter.getSignatureSuffix(param0) + " did not match any classes.");
    }

    public static void throwMethodNotFound(ClassInfo param0, AbstractJavaMember<?> param1) throws DashOError {
        throw new DashOError("Method " + ClassRuleFormatter.getKindPrefix(param1) + param0.getSimpleName() + "." + param1 + ClassRuleFormatter.getSignatureSuffix(param1) + " not found");
    }

    public static void throwFieldNotFound(ClassInfo param0, AbstractJavaMember<?> param1) throws DashOError {
        throw new DashOError("Field " + ClassRuleFormatter.getKindPrefix(param1) + param0.getSimpleName() + "." + param1 + ClassRuleFormatter.getSignatureSuffix(param1) + " not found");
    }

    public static String getKindPrefix(AbstractJavaMember<?> param0) {
        String v1 = param0.getModifierText();
        return v1 != null && v1.length() != 0 ? v1 + " " : "";
    }

    public static String getSignatureSuffix(AbstractJavaMember<?> param0) {
        return ClassRuleFormatter.formatClassSuffix(param0.getCurrentName());
    }

    public static String formatClassSuffix(String param0) {
        if (StringUtils.isBlank(param0)) {
            return "";
        }
        String string = String.format(", %s", ElementDescription.describeAnnotations(param0));
        return string;
    }

    public static String formatMethodSuffix(String param0) {
        return StringUtils.isBlank(param0) ? "" : String.format(", %s", ElementDescription.describeType(param0));
    }

    @Nullable
    private static String getNestedRuleName(AbstractJavaMember<?> param0) {
        AttributeContainer3 v1;
        if (param0 instanceof ElementHolder && (v1 = ((ElementHolder)((Object)param0)).getRuleKind()) != null) {
            return v1.getSupertype();
        }
        return null;
    }

    public static enum WildcardPattern {
        SINGLE_SEGMENT("[^.]*"),
        SINGLE_TOKEN("[^,]*"),
        ANY(".*"),
        SINGLE_PATH("[^/]*");

        private final String regex;

        private WildcardPattern(String param3) {
            this.regex = param3;
        }

        public static /* synthetic */ String accessRegex(WildcardPattern param0) {
            return param0.regex;
        }
    }
}
