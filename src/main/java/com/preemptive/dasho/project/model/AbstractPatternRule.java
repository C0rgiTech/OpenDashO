package com.preemptive.dasho.project.model;

import com.preemptive.dasho.bytecode.model.AnnotationExpression;
import com.preemptive.dasho.project.rules.AttributeContainer3;
import com.preemptive.dasho.project.rules.BooleanOption;
import com.preemptive.dasho.project.rules.ClassRuleFormatter;
import com.preemptive.dasho.support.collections.ElementHolder;
import com.preemptive.dasho.bytecode.model.MemberSource;
import com.preemptive.dasho.engine.rename.NameMatchRule;
import com.preemptive.dasho.project.rules.NamedCheckable;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.project.rules.ProjectItemVisitor;
import com.preemptive.dasho.bytecode.analysis.ReferencedTypeEntry;
import com.preemptive.dasho.project.rules.SingleTypeEntry;
import com.preemptive.dasho.project.rules.SupertypeAware;
import com.preemptive.dasho.dox.model.JavaType;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public abstract class AbstractPatternRule<T extends JavaType>
extends AbstractJavaMember<T>
implements ElementHolder {
    private Pattern pattern;

    public AbstractPatternRule(T param1) {
        super(param1);
    }

    @Override
    public String toString() {
        String string;
        String v1;
        block1: {
            v1 = this.getModifierText();
            if (v1 != null && v1.length() != 0) break block1;
            string = super.toString();
            return string;
        }
        string = v1 + " " + super.toString();
        return string;
    }

    public abstract boolean isInterface();

    public abstract boolean isEnabled();

    public abstract List<? extends PatternMatcher<? extends JavaType>> getEntries();

    @Override
    public final boolean hasPattern() {
        if (this.isInterface()) return false;
        if (!super.hasPattern()) return false;
        return true;
    }

    public final Pattern getPattern() throws PatternSyntaxException {
        if (this.pattern != null) return this.pattern;
        if (this.isInterface()) {
            this.pattern = Pattern.compile(this.getName());
            return this.pattern;
        }
        if (!this.hasPattern()) return this.pattern;
        this.pattern = Pattern.compile(ClassRuleFormatter.globToRegex(this.getName(), ClassRuleFormatter.WildcardPattern.SINGLE_SEGMENT));
        return this.pattern;
    }

    public boolean isExcludedFromOptimization() {
        return this.getEntries().isEmpty();
    }

    public static void addMatches(List<? extends AbstractPatternRule> param0, SupertypeAware param1, ProjectItemVisitor param2) {
        if (param0 == null || param0.isEmpty()) return;
        Iterator<? extends AbstractPatternRule> v3 = param0.iterator();
        while (v3.hasNext()) {
            AbstractPatternRule v4 = v3.next();
            if (!v4.matchesType(param1)) continue;
            param2.addTransformContext(v4);
        }
        return;
    }

    public static boolean matchesAnyEntry(List<? extends AbstractPatternRule<?>> param0, List<? extends AbstractPatternRule<?>> param1, NamedCheckable param2) {
        if (!param0.isEmpty()) {
            if (!AbstractPatternRule.matchesEntryList(param0, param2)) return false;
        }
        if (AbstractPatternRule.matchesEntryList(param1, param2)) return false;
        return true;
    }

    public static boolean matchesEntryList(List<? extends AbstractPatternRule<?>> param0, NamedCheckable param1) {
        AbstractPatternRule<?> v3;
        if (param0 == null || param0.isEmpty()) return false;
        Iterator<? extends AbstractPatternRule<?>> v2 = param0.iterator();
        do {
            if (v2.hasNext()) continue;
            return false;
        } while (!(v3 = v2.next()).isMethodExcluded(param1));
        return true;
    }

    public static boolean matchesTypeList(List<? extends AbstractPatternRule<?>> param0, SupertypeAware param1) {
        return AbstractPatternRule.matchesTypes(param0, param1, true);
    }

    public static boolean matchesTypes(List<? extends AbstractPatternRule<?>> param0, SupertypeAware param1, boolean param2) {
        AbstractPatternRule<?> v4;
        if (param0 == null) {
            return false;
        }
        Iterator<? extends AbstractPatternRule<?>> v3 = param0.iterator();
        do {
            if (v3.hasNext()) continue;
            return false;
        } while (!(v4 = v3.next()).matchesTypeRule(param1, param2));
        return true;
    }

    @NonNull
    public static List<AbstractPatternRule<?>> filterTypes(List<? extends AbstractPatternRule<?>> param0, SupertypeAware param1, boolean param2) {
        ArrayList v3 = new ArrayList();
        if (param0 == null) {
            return v3;
        }
        Iterator<? extends AbstractPatternRule<?>> v4 = param0.iterator();
        while (v4.hasNext()) {
            AbstractPatternRule<?> v5 = v4.next();
            if (!v5.matchesTypeRule(param1, param2)) continue;
            v3.add(v5);
        }
        return v3;
    }

    public static boolean matchesMembers(List<? extends AbstractPatternRule<?>> param0, MemberSource param1) {
        if (param0 != null && !param0.isEmpty()) {
            for (AbstractPatternRule<?> v3 : param0) {
                if (!v3.matchesFieldRule(param1)) continue;
                return true;
            }
        }
        return false;
    }

    public boolean matchesType(SupertypeAware param1) {
        return this.matchesTypeRule(param1, true);
    }

    public boolean matchesTypeRule(SupertypeAware param1, boolean param2) {
        if (!this.isInterface() && !this.hasPattern() ? !this.getName().equals(param1.getName2()) : !this.getPattern().matcher(param1.getName2()).matches()) {
            return false;
        }
        if (!this.getModifiers().accept(param1.getSize())) {
            return false;
        }
        AnnotationExpression v3 = this.getJavaType();
        if (v3 != null && !v3.createMatcher(this.isInterface()).matches(param1)) {
            return false;
        }
        AttributeContainer3 v4 = this.getRuleKind();
        if (v4 == null) {
            return true;
        }
        if (param1.hasResolvedSupertypes()) {
            return v4.containsAttribute(param1);
        }
        if (param2) {
            throw new IllegalStateException();
        }
        return true;
    }

    public boolean isMethodExcluded(NamedCheckable param1) {
        PatternMatcher<? extends JavaType> v4;
        if (!this.matchesType(param1.getClassDefinition())) {
            return false;
        }
        if (this.isExcludedFromOptimization()) {
            return this.isEnabled();
        }
        boolean v2 = this.isInterface();
        Iterator<? extends PatternMatcher<? extends JavaType>> v3 = this.getEntries().iterator();
        do {
            if (v3.hasNext()) continue;
            return false;
        } while (!((v4 = v3.next()) instanceof AbstractRenameRule) || !((AbstractRenameRule)v4).matchesMethod(v2, param1));
        return true;
    }

    public boolean matchesFieldRule(MemberSource param1) {
        PatternMatcher<? extends JavaType> v4;
        if (!this.matchesType(param1.getClassDefinition())) {
            return false;
        }
        if (this.isExcludedFromOptimization()) {
            return this.isEnabled();
        }
        boolean v2 = this.isInterface();
        Iterator<? extends PatternMatcher<? extends JavaType>> v3 = this.getEntries().iterator();
        do {
            if (v3.hasNext()) continue;
            return false;
        } while (!((v4 = v3.next()) instanceof NameMatchRule) || !((NameMatchRule)v4).matches(v2, param1));
        return true;
    }

    public static boolean matchesCombined(List<? extends AbstractPatternRule<?>> param0, List<? extends AbstractPatternRule<?>> param1, boolean param2) {
        if (param0.isEmpty() && param2) {
            return true;
        }
        if (param1.isEmpty()) {
            return false;
        }
        for (AbstractPatternRule<?> v4 : param1) {
            if (v4.isInterface() || v4.hasPattern()) continue;
            SingleTypeEntry v5 = new SingleTypeEntry(v4);
            List<? extends PatternMatcher<? extends JavaType>> v6 = v4.getEntries();
            if (v6.isEmpty()) {
                if (!AbstractPatternRule.matchesTypeList(param0, v5)) {
                    return false;
                }
                continue;
            }
            for (PatternMatcher<? extends JavaType> v8 : v6) {
                if (!(v8 instanceof AbstractRenameRule)) continue;
                AbstractRenameRule v9 = (AbstractRenameRule)v8;
                if (v9.hasPattern() || v9.isEnabled()) continue;
                if (!AbstractPatternRule.matchesEntryList(param0, new ReferencedTypeEntry(v5, v9))) {
                    return false;
                }
            }
        }
        return true;
    }

    public static boolean matchesBoth(List<? extends AbstractPatternRule<?>> param0, List<? extends AbstractPatternRule<?>> param1) {
        if (param0.isEmpty()) {
            return false;
        }
        if (param1.isEmpty()) {
            return false;
        }
        for (AbstractPatternRule<?> v3 : param1) {
            if (v3.isInterface() || v3.hasPattern()) continue;
            SingleTypeEntry v4 = new SingleTypeEntry(v3);
            List<? extends PatternMatcher<? extends JavaType>> v5 = v3.getEntries();
            if (v5.isEmpty()) {
                if (AbstractPatternRule.matchesTypeList(param0, v4)) {
                    return true;
                }
                continue;
            }
            for (PatternMatcher<? extends JavaType> v7 : v5) {
                if (!(v7 instanceof AbstractRenameRule)) continue;
                AbstractRenameRule v8 = (AbstractRenameRule)v7;
                if (v8.hasPattern() || v8.isEnabled()) continue;
                if (AbstractPatternRule.matchesEntryList(param0, new ReferencedTypeEntry(v4, v8))) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void invalidateIgnoredCache() {
        super.invalidateIgnoredCache();
        this.pattern = null;
    }

    @Override
    public abstract AttributeContainer3 getRuleKind();

    public BooleanOption asBooleanOption() {
        return null;
    }
}
