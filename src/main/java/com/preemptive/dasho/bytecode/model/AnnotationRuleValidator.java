package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.engine.rename.NameLookupResult;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.support.io.StringInputValidator;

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
