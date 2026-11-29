package com.preemptive.dasho;

import com.preemptive.dasho.AbstractRuleEditor;
import com.preemptive.dasho.ClassIconRegistry;
import com.preemptive.dasho.ClassRuleFormatter;
import com.preemptive.dasho.ElementDescription;
import com.preemptive.dasho.StringUtils;
import java.util.regex.Pattern;
import javax.swing.tree.DefaultTreeModel;

public final class FilterExpressionNode
extends AbstractRuleEditor {
    private String filterExpression;
    private Pattern compiledPattern;

    public FilterExpressionNode(DefaultTreeModel param1, String param2, String param3) {
        super(param1, param2, ClassIconRegistry.getPublicMethodIcon());
        this.setFilterExpression(param3);
    }

    @Override
    public final void validate() {
        super.validate();
        if (!this.isSelected() && this.isEnabled()) {
            this.getCompiledPattern();
        }
    }

    @Override
    public void setEnabled(boolean param1) {
        if (this.isEnabled() != param1) {
            this.compiledPattern = null;
            super.setEnabled(param1);
        }
    }

    @Override
    public final void clearPatternCache() {
        super.clearPatternCache();
        this.compiledPattern = null;
    }

    public String getFilterExpression() {
        return this.filterExpression;
    }

    public void setFilterExpression(String param1) {
        if (!FilterExpressionNode.nullSafeEquals((String)this.filterExpression, (String)param1)) {
            this.filterExpression = param1;
            this.compiledPattern = null;
            this.clearPatternCache();
            this.validate();
            this.fireNodeChanged();
        }
    }

    public Pattern getCompiledPattern() {
        if (this.compiledPattern == null) {
            this.compiledPattern = Pattern.compile(ClassRuleFormatter.globToRegex(this.getFilterExpression(), ClassRuleFormatter.WildcardPattern.SINGLE_TOKEN));
        }
        return this.compiledPattern;
    }

    @Override
    public ElementDescription buildNodeLabel() {
        ElementDescription v1 = super.buildNodeLabel();
        String v2 = String.format("(%s)", StringUtils.uncapitalize(this.filterExpression));
        v1.setName(v2);
        return v1;
    }
}

