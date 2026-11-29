package com.preemptive.dasho;

import com.preemptive.dasho.AbstractModelTreeNode;
import com.preemptive.dasho.ClassRuleFormatter;
import com.preemptive.dasho.ElementDescription;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import javax.swing.Icon;
import javax.swing.tree.DefaultTreeModel;

public abstract class RegexFilterItem
extends AbstractModelTreeNode {
    private final Icon icon;
    private String toolTipText;
    private Pattern filterPattern;
    private boolean selected = true;
    private boolean enabled;
    public String toStringText;

    public RegexFilterItem(DefaultTreeModel param1, String param2, Icon param3) {
        super(param1);
        this.toolTipText = param2;
        this.icon = param3;
    }

    @Override
    public String toString() {
        return this.toolTipText;
    }

    public void validate() {
        if (!this.isSelected() && this.isEnabled()) {
            this.getFilterPattern();
        }
    }

    @Override
    public String getMessage() {
        return this.toolTipText;
    }

    public void setMessage(String param1) {
        if (!RegexFilterItem.nullSafeEquals((String)this.toolTipText, (String)param1)) {
            this.toolTipText = param1;
            this.clearPatternCache();
            this.validate();
            this.fireNodeChanged();
        }
    }

    public boolean isEnabled() {
        return this.selected;
    }

    public void setEnabled(boolean param1) {
        if (this.selected != param1) {
            this.selected = param1;
            this.clearPatternCache();
            this.validate();
            this.fireNodeChanged();
        }
    }

    public final Icon getIcon() {
        return this.icon;
    }

    public boolean isSelected() {
        return this.enabled;
    }

    public final String getDescription() {
        return this.toStringText;
    }

    public void clearPatternCache() {
        this.setSelected(false);
        this.filterPattern = null;
    }

    public void setSelected(boolean param1) {
        if (this.enabled != param1) {
            this.enabled = param1;
            if (!this.enabled) {
                this.toStringText = null;
            }
            this.fireNodeChanged();
        }
    }

    public Pattern getFilterPattern() {
        if (this.filterPattern == null) {
            this.filterPattern = this.applyPattern(this.getMessage(), this.getPatternSyntax());
        }
        return this.filterPattern;
    }

    public Pattern applyPattern(String param1, ClassRuleFormatter.WildcardPattern param2) {
        Pattern v3 = null;
        String v4 = null;
        if (this.isEnabled()) {
            v4 = param1;
        } else if (ClassRuleFormatter.isPattern(param1)) {
            v4 = ClassRuleFormatter.globToRegex(param1, param2);
        }
        if (v4 != null) {
            try {
                v3 = Pattern.compile(v4);
            }
            catch (PatternSyntaxException v5) {
                this.toStringText = v5.getMessage();
                this.setSelected(true);
            }
        }
        return v3;
    }

    public ClassRuleFormatter.WildcardPattern getPatternSyntax() {
        return ClassRuleFormatter.WildcardPattern.ANY;
    }

    public ElementDescription buildNodeLabel() {
        ElementDescription v1 = new ElementDescription();
        v1.setElement(this.toolTipText);
        return v1;
    }

    public final String getItemText() {
        return this.buildNodeLabel().toString();
    }
}

