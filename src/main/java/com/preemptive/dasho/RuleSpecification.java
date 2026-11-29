package com.preemptive.dasho;

import com.preemptive.dasho.AbstractModelTreeNode;
import com.preemptive.dasho.AbstractRuleEditor;
import com.preemptive.dasho.ClassIconRegistry;
import com.preemptive.dasho.ClassNameSetParser;
import com.preemptive.dasho.ClassRuleFormatter;
import com.preemptive.dasho.ElementDescription;
import com.preemptive.dasho.FilterExpressionNode;
import com.preemptive.dasho.InvalidSupertypeExpressionException;
import com.preemptive.dasho.PatternSpec;
import com.preemptive.dasho.RegexFilterItem;
import com.preemptive.dasho.SimplePatternNode;
import com.preemptive.dasho.StringUtils;
import java.util.Enumeration;
import java.util.Set;
import java.util.regex.PatternSyntaxException;
import javax.annotation.Nullable;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.MutableTreeNode;
import javax.swing.tree.TreeNode;

public final class RuleSpecification
extends AbstractRuleEditor {
    private static final ClassNameSetParser pattern = new ClassNameSetParser();
    private final boolean included;
    private final boolean excluded;
    private final boolean matched;
    private final boolean marked;
    private boolean caseSensitive;
    private boolean recursive;
    private String expression = "";
    private Set<PatternSpec> nestedRules = null;

    public RuleSpecification(DefaultTreeModel param1, String param2, boolean param3, boolean param4, boolean param5, boolean param6) {
        super(param1, param2, ClassIconRegistry.getClassIcon());
        this.included = param3;
        this.excluded = param4;
        this.matched = param5;
        this.recursive = param5;
        this.marked = param6;
    }

    public boolean isMatched() {
        return this.getChildCount() != 0;
    }

    public final boolean isIncluded() {
        return this.excluded;
    }

    public final boolean isExcluded() {
        return this.included;
    }

    @Override
    public boolean isLeaf() {
        return this.matched;
    }

    public boolean isMarked() {
        return this.recursive;
    }

    public void setExcluded(boolean param1) {
        if (this.matched && this.recursive != param1) {
            this.recursive = param1;
            this.clearPatternCache();
            this.validate();
            this.fireNodeChanged();
        }
    }

    public String getExpression() {
        return this.expression;
    }

    public void setExpression(String param1) {
        if (!RuleSpecification.nullSafeEquals((String)(param1 = StringUtils.uncapitalize(param1)), (String)this.expression)) {
            this.expression = param1;
            this.nestedRules = null;
            this.clearPatternCache();
            this.validate();
            this.fireNodeChanged();
        }
    }

    public boolean isApplicable() {
        return this.caseSensitive;
    }

    public void setMarked(boolean param1) {
        if (this.caseSensitive != param1) {
            this.caseSensitive = param1;
            this.fireNodeChanged();
        }
    }

    @Nullable
    public Set<PatternSpec> getNestedRules() {
        if (this.nestedRules == null) {
            try {
                this.nestedRules = pattern.parse(this.expression, this.isEnabled());
            }
            catch (PatternSyntaxException v1) {
                this.setSelected(true);
                this.toStringText = v1.getMessage();
            }
            catch (InvalidSupertypeExpressionException invalidSupertypeExpressionException) {
                this.setSelected(true);
                this.toStringText = "Invalid supertype expression.";
            }
        }
        return this.nestedRules;
    }

    @Override
    public void validate() {
        super.validate();
        if (!this.isSelected()) {
            this.getNestedRules();
        }
        if (!this.isSelected()) {
            Enumeration<TreeNode> v1 = this.children();
            while (v1.hasMoreElements()) {
                RegexFilterItem v3;
                TreeNode v2 = v1.nextElement();
                if (!(v2 instanceof RegexFilterItem) || (v3 = (RegexFilterItem)v2).isSelected()) continue;
                v3.validate();
            }
            if (!this.isSelected()) {
                this.reset();
            }
        }
    }

    private final void reset() {
        if (this.matched && !this.recursive && this.getChildCount() == 0) {
            this.setSelected(true);
            this.toStringText = "Ambiguous rule. Please select the class or add a nested rule.";
        }
    }

    @Override
    public void setEnabled(boolean param1) {
        if (this.isEnabled() != param1) {
            this.nestedRules = null;
            Enumeration<TreeNode> v2 = this.children();
            while (v2.hasMoreElements()) {
                TreeNode v3 = v2.nextElement();
                if (!(v3 instanceof RegexFilterItem)) continue;
                ((RegexFilterItem)v3).setEnabled(param1);
            }
            super.setEnabled(param1);
        }
    }

    public FilterExpressionNode createReference(String param1, String param2) {
        Enumeration<TreeNode> v3 = this.children();
        while (v3.hasMoreElements()) {
            AbstractModelTreeNode v4 = (AbstractModelTreeNode)v3.nextElement();
            if (!(v4 instanceof FilterExpressionNode) || !v4.getMessage().equals(param1) || !((FilterExpressionNode)v4).getFilterExpression().equals(param2)) continue;
            return (FilterExpressionNode)v4;
        }
        return null;
    }

    public SimplePatternNode parseName(String param1) {
        Enumeration<TreeNode> v2 = this.children();
        while (v2.hasMoreElements()) {
            RegexFilterItem v3 = (RegexFilterItem)v2.nextElement();
            if (!(v3 instanceof SimplePatternNode) || !v3.getMessage().equals(param1)) continue;
            return (SimplePatternNode)v3;
        }
        return null;
    }

    @Override
    public ClassRuleFormatter.WildcardPattern getPatternSyntax() {
        return ClassRuleFormatter.WildcardPattern.SINGLE_SEGMENT;
    }

    public boolean isAmbiguous() {
        return this.marked;
    }

    @Override
    public ElementDescription buildNodeLabel() {
        ElementDescription v1 = super.buildNodeLabel();
        v1.setType(this.expression);
        return v1;
    }

    private final void updateStatus() {
        if (this.matched) {
            this.clearPatternCache();
            this.validate();
            this.fireNodeChanged();
        }
    }

    @Override
    public void insert(MutableTreeNode param1, int param2) {
        super.insert(param1, param2);
        this.updateStatus();
    }

    @Override
    public void remove(int param1) {
        super.remove(param1);
        this.updateStatus();
    }

    @Override
    public void remove(MutableTreeNode param1) {
        super.remove(param1);
        this.updateStatus();
    }

}

