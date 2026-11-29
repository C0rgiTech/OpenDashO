package com.preemptive.dasho;

import com.preemptive.dasho.NameLookupResult;
import com.preemptive.dasho.ResourceBundleHelper;
import com.preemptive.dasho.StringInputValidator;

public class AnnotationRuleValidator
implements StringInputValidator<String> {
    private static final String ANNOTATION_ERROR_MESSAGE = ResourceBundleHelper.getString("RuleEditor.Error.AnnotationMessage");

    @Override
    public NameLookupResult validate(String param1, boolean param2) {
        if (param1.contains("@")) {
            return NameLookupResult.missing(ANNOTATION_ERROR_MESSAGE);
        }
        return NameLookupResult.FOUND;
    }
}

