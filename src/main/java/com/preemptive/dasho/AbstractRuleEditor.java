package com.preemptive.dasho;

import com.preemptive.dasho.ClassRuleFormatter;
import com.preemptive.dasho.ElementDescription;
import com.preemptive.dasho.RegexFilterItem;
import com.preemptive.dasho.ResourceBundleHelper;
import com.preemptive.dasho.StringUtils;
import java.util.regex.Pattern;
import javax.swing.Icon;
import javax.swing.tree.DefaultTreeModel;

public abstract class AbstractRuleEditor
extends RegexFilterItem {
    private static final String ANNOTATION_ERROR_MESSAGE = ResourceBundleHelper.getString("RuleEditor.Error.AnnotationMessageWithContext");
    private Pattern pattern;
    private boolean valid;
    private String annotation = "";
    private String message = "";

    public AbstractRuleEditor(DefaultTreeModel param1, String param2, Icon param3) {
        super(param1, param2, param3);
    }

    @Override
    public void validate() {
        super.validate();
        if (!this.isSelected()) {
            this.getPattern();
        }
    }

    public String getAnnotation() {
        return this.annotation;
    }

    public void setAnnotation(String param1) {
        if (!AbstractRuleEditor.nullSafeEquals((String)this.annotation, (String)(param1 = StringUtils.uncapitalize(param1)))) {
            this.annotation = param1;
            this.fireNodeChanged();
        }
    }

    @Override
    public String getMessage() {
        return this.message;
    }

    @Override
    public void setMessage(String param1) {
        if (!AbstractRuleEditor.nullSafeEquals((String)this.message, (String)(param1 = StringUtils.uncapitalize(param1)))) {
            this.message = param1;
            this.fireNodeChanged();
        }
    }

    public void setValid(boolean param1) {
        if (this.valid != param1) {
            this.valid = param1;
            this.fireNodeChanged();
        }
    }

    public boolean isValid() {
        return this.valid;
    }

    @Override
    public void clearPatternCache() {
        super.clearPatternCache();
        this.pattern = null;
    }

    public Pattern getPattern() {
        if (this.pattern == null) {
            String v1 = this.getMessage();
            if (v1 != null && v1.contains("@")) {
                this.toStringText = ANNOTATION_ERROR_MESSAGE;
                this.setValid(true);
                return null;
            }
            this.pattern = Pattern.compile(ClassRuleFormatter.globToRegex(this.getMessage(), ClassRuleFormatter.WildcardPattern.SINGLE_SEGMENT));
        }
        return this.pattern;
    }

    @Override
    public ElementDescription buildNodeLabel() {
        ElementDescription v1 = super.buildNodeLabel();
        v1.setAnnotations(this.message);
        v1.setModifiers(this.annotation);
        return v1;
    }
}

